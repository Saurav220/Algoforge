package com.algoforge.app

import com.algoforge.app.LinkMode.*
import java.io.File
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class LinkedMasteryTest {
    private val start = 1_800_000_000_000L
    private val ready = start + DELAYED_WAIT_MS
    private val fresh = Progress(name = "Learner")
    private val lessons by lazy {
        listOf("arrays", "strings", "advanced_strings", "linked_lists", "advanced_linked_lists").flatMap {
            Json.decodeFromString<List<Lesson>>(File("src/main/assets/$it.json").readText())
        }
    }
    private val basicIds = LinkTopic.entries.map { it.id }.toSet()
    private val advIds = AdvancedLinkTopic.entries.map { it.id }.toSet()
    private val ids = basicIds + advIds

    private fun Progress.respond(mode: LinkMode, correct: Boolean = true, time: Long = start): Progress {
        val record = linked[mode]
        val i = record.pending.size
        val q = linkQuestions(mode, record.run)[i]
        val answer = if (correct) q.answer else q.choices.firstOrNull { !q.accepts(it) } ?: "wrong"
        return submitLinked(mode, record.run, i, answer, time)
    }

    private fun Progress.finish(mode: LinkMode, score: Int, time: Long = start): Progress {
        var p = this
        for (i in linked[mode].pending.size until mode.size) p = p.respond(mode, i < score, time)
        return p
    }

    @Test fun v14ArchiveHonorsHydraAndLegacyLinkedVerification() {
        val raw = checkNotNull(javaClass.getResource("/progress-v14.json")).readText()
        val p = restore(raw, lessons)
        assertEquals(raw, export(p))
        assertEquals(Boss(), p.weaver)
        assertEquals(LinkedMastery(), p.linked)
        assertEquals(295, p.xp)
        assertEquals(1, p.mastery.stars)
        assertEquals(1, p.linkedExplained.size)
        assertEquals(0, p.linkedStars)
        assertFalse(p.linked.ready(Long.MAX_VALUE))
        val withModels = linkModels.take(5).fold(p) { acc, m -> acc.explainModel(m.id) }
        assertEquals(6, withModels.linkedExplained.size)
        assertEquals(1, withModels.linkedStars)
        assertEquals(p.mastery, withModels.mastery)
        assertEquals(p.stringStars, withModels.stringStars)
        assertEquals(withModels, restore(export(withModels), lessons))
    }

    @Test fun questionBanksHaveValidUnlabelledDeterministicCoverage() {
        val prompts = lessons.flatMap { it.tasks }.map { it.prompt }.toSet()
        val hidden = Regex("(?i)\\b(floyd|k-group|kgroup|linked\\.|advanced linked|foundations|lru cache)\\b")
        for (mode in LinkMode.entries) {
            val versions = mutableSetOf<List<String>>()
            repeat(100) { run ->
                val qs = linkQuestions(mode, run)
                assertEquals(qs, linkQuestions(mode, run))
                assertEquals(mode.size, qs.size)
                assertEquals(qs.size, qs.distinctBy { it.lesson }.size)
                assertTrue(qs.any { it.lesson in basicIds })
                assertTrue(qs.any { it.lesson in advIds })
                if (mode == MIXED) assertEquals(5, qs.count { it.lesson in basicIds })
                assertEquals(if (mode == PATTERNS) 0 else 2, qs.count { it.typed })
                versions += qs.map { it.prompt + it.code }
                qs.forEach { q ->
                    assertTrue(q.lesson in ids)
                    assertTrue(q.prompt !in prompts)
                    assertTrue(q.why.isNotBlank() && q.prompt.isNotBlank() && q.answer.isNotBlank())
                    assertTrue(q.accepts(q.answer))
                    assertFalse(q.accepts(" "))
                    if (mode == MIXED) assertFalse(q.prompt, hidden.containsMatchIn(q.prompt + " " + q.code))
                    if (q.typed) assertTrue(q.choices.isEmpty()) else {
                        assertEquals(3, q.choices.distinct().size)
                        assertEquals(1, q.choices.count { q.accepts(it) })
                    }
                }
            }
            assertTrue(versions.size > 20)
        }
        for (mode in listOf(MIXED, PATTERNS)) {
            for (block in 0..5) {
                val size = 20 / mode.size
                val seen = (0 until size).flatMap { linkQuestions(mode, block * size + it) }.map { it.lesson }
                assertEquals(ids, seen.toSet())
            }
        }
        val examPrompts = (0..20).flatMap { linkQuestions(MIXED, it) }.map { it.prompt }.toSet()
        assertTrue((0..20).flatMap { linkQuestions(RETENTION, it) }.none { it.prompt in examPrompts })
    }

    @Test fun twelveDistinctPythonBlanksAcceptTokenEquivalents() {
        val blanks = (0 until 6).flatMap { linkQuestions(MIXED, it) }.filter { it.typed }
        assertEquals(12, blanks.size)
        assertEquals(12, blanks.map { it.lesson }.distinct().size)
        assertEquals(6, blanks.count { it.lesson in basicIds })
        assertEquals(6, blanks.count { it.lesson in advIds })
        for (item in blanks) {
            assertTrue(item.accepts("  ${item.answer}  "))
            assertFalse(item.accepts(item.answer + "()"))
            assertFalse(item.accepts("print(${item.answer})"))
            assertFalse(item.accepts("unrelated"))
        }
    }

    @Test fun partialSubmissionRestartsAndOnlyFinalAnswerScores() {
        var p = fresh
        assertEquals(p, p.submitLinked(MIXED, 0, 0, " ", start))
        assertEquals(p, p.submitLinked(MIXED, 0, 0, "bad".repeat(20), start))
        repeat(9) { i ->
            val next = p.respond(MIXED)
            assertEquals(next, next.submitLinked(MIXED, 0, i, linkQuestions(MIXED, 0)[i].answer, start))
            p = restore(export(next), lessons)
            assertEquals(i + 1, p.linked.mixed.pending.size)
            assertEquals(0, p.linked.mixed.run)
            assertEquals(0, p.linkedStars)
            assertEquals(0L, p.linked.firstPassAt)
        }
        val done = p.respond(MIXED)
        assertEquals(1, done.linked.mixed.run)
        assertEquals(10, done.linked.mixed.scores.single())
        assertEquals(2, done.linked.implemented.size)
        assertEquals(start, done.linked.firstPassAt)
        assertEquals(2, done.linkedStars) // exam + code
        assertEquals(0, done.mastery.stars)
        assertEquals(0, done.stringStars)
        assertEquals(0, done.xp)
    }

    @Test fun fiveStarsAreIndependentAndRetentionGateIsExactToMillisecond() {
        // High XP grants 0 stars
        val xpRich = fresh.copy(
            completed = lessons.map { it.id }.toSet(),
            hydra = Boss(stage = 5),
            weaver = Boss(stage = 5)
        )
        assertEquals(0, xpRich.linkedStars)
        assertEquals(0, xpRich.mastery.stars)
        assertEquals(0, xpRich.stringStars)

        // Explain star
        var p = (linkModels + advancedLinkModels).take(5).fold(fresh) { acc, m -> acc.explainModel(m.id) }
        assertEquals(1, p.linkedStars)
        // Recognition star (3 perfect rounds)
        p = p.finish(PATTERNS, 4).finish(PATTERNS, 5).finish(PATTERNS, 5)
        assertEquals(1, p.linkedStars)
        p = p.finish(PATTERNS, 5)
        assertEquals(2, p.linkedStars)
        // Exam + Code stars (first pass at 8/10)
        p = p.finish(MIXED, 7, start)
        assertEquals(0L, p.linked.firstPassAt)
        p = p.finish(MIXED, 8, start)
        assertEquals(start, p.linked.firstPassAt)
        assertEquals(4, p.linkedStars)
        // Retake preserves earliest pass time
        p = p.finish(MIXED, 9, start + 1000)
        assertEquals(start, p.linked.firstPassAt)
        // Retention gate exact millisecond boundary
        assertFalse(p.linked.ready(ready - 1))
        assertEquals(p, p.respond(RETENTION, time = ready - 1))
        assertTrue(p.linked.ready(ready))
        // Failed retention rotates to next round without resetting clock
        p = p.finish(RETENTION, 3, ready)
        assertFalse(p.linked.retained)
        assertEquals(1, p.linked.retention.run)
        assertEquals(start, p.linked.firstPassAt)
        assertTrue(p.linked.ready(ready + 1))
        // Passing retention grants 5th star and locks further attempts
        p = p.finish(RETENTION, 4, ready + 2)
        assertTrue(p.linked.retained)
        assertEquals(5, p.linkedStars)
        assertFalse(p.linked.ready(ready + 1000))
        assertEquals(p, p.respond(RETENTION, time = ready + 1000))
        assertEquals(p, restore(export(p), lessons))
    }

    @Test fun mergeIsSymmetricIdempotentAndHandlesDifferentBlanksInSameRound() {
        val qs = linkQuestions(MIXED, 0)
        val blankIndices = qs.indices.filter { qs[it].typed }
        assertEquals(2, blankIndices.size)
        fun solveOnly(keepIdx: Int): Progress {
            var p = fresh
            for (i in qs.indices) {
                val ok = !qs[i].typed || i == keepIdx
                val ans = if (ok) qs[i].answer else "wrong"
                p = p.submitLinked(MIXED, 0, i, ans, start)
            }
            return p
        }
        val a = solveOnly(blankIndices[0])
        val b = solveOnly(blankIndices[1])
        for (merged in listOf(a.merge(b), b.merge(a))) {
            assertEquals(merged, restore(export(merged), lessons))
            assertEquals(setOf(qs[blankIndices[0]].lesson, qs[blankIndices[1]].lesson), merged.linked.implemented)
            assertEquals(merged, merged.merge(merged))
        }
        // Reject corrupted state
        val bad = a.copy(linked = a.linked.copy(verified = setOf("model.strings.slice")))
        assertThrows(IllegalArgumentException::class.java) { restore(export(bad), lessons) }
        val badPass = fresh.copy(linked = LinkedMastery(firstPassAt = start))
        assertThrows(IllegalArgumentException::class.java) { restore(export(badPass), lessons) }
    }

    @Test fun exportGeneratedLinkedAssessmentCasesForPythonCheck() {
        val rows = LinkMode.entries.flatMap { mode ->
            (0 until 100).flatMap { run ->
                linkQuestions(mode, run).mapIndexed { i, q ->
                    listOf(mode.name, "$run", "$i", q.lesson, q.prompt, q.code, q.answer,
                        "${q.choices.indexOf(q.answer)}") + q.choices
                }
            }
        }
        File("build/linked-assessment-cases.json").writeText(Json.encodeToString(rows))
    }
}
