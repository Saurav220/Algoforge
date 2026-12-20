package com.algoforge.app

import com.algoforge.app.AdvancedLinkTopic.*
import java.io.File
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class AdvancedLinkedTest {
    private fun load(asset: String) =
        Json.decodeFromString<List<Lesson>>(File("src/main/assets/$asset.json").readText())
    private val advanced by lazy { load("advanced_linked_lists") }
    private val lessons by lazy {
        listOf("arrays", "strings", "advanced_strings", "linked_lists", "advanced_linked_lists").flatMap { load(it) }
    }

    @Test fun fullCatalogHas110Lessons443QuestionsAnd54Models() {
        assertEquals(110, lessons.size)
        assertEquals(110, lessons.distinctBy { it.id }.size)
        assertEquals(443, lessons.flatMap { it.tasks }.distinctBy { it.id }.size)
        assertEquals(54, mentalModelIds.size)
        assertEquals(AdvancedLinkTopic.entries.map { it.id }, advanced.map { it.id })
        assertEquals(AdvancedLinkTopic.entries.map { "model.${it.id}" }, advancedLinkModels.map { it.id })
        advanced.forEachIndexed { i, lesson ->
            assertEquals("LINKED LISTS", topic(lesson))
            assertEquals(i + 11, lessonNumber(lesson, lessons))
            assertEquals(4, lesson.tasks.size)
            val model = mentalModels.single { it.id == "model.${lesson.id}" }
            assertEquals("Advanced Linked Lists", model.chapter)
            assertTrue(model.template.contains("def ") || model.template.contains("class "))
            assertTrue(lesson.title.isNotBlank() && lesson.intro.isNotBlank())
            for (q in lesson.tasks) {
                assertTrue(q.id.startsWith(lesson.id + "."))
                assertTrue(listOf(q.code, q.guide, q.hint, q.prompt, q.why).all { it.isNotBlank() })
                assertNotEquals(q.guide, q.hint)
                assertNotEquals(q.prompt, model.checkPrompt)
                assertEquals(3, q.options.size)
                assertEquals(3, q.options.distinct().size)
                assertEquals(1, q.options.count { it == q.answer })
            }
        }
    }

    @Test fun recommendContinuesFromFoundationsToAdvancedLinkedLists() {
        val lastFound = lessons[99]
        val firstAdv = lessons[100]
        val secondAdv = lessons[101]
        val p = Progress(current = lastFound.id, completed = (90..99).map { lessons[it].id }.toSet())
        assertEquals(firstAdv, p.recommend(lessons))
        val p2 = p.copy(current = firstAdv.id, completed = p.completed + firstAdv.id)
        assertEquals(secondAdv, p2.recommend(lessons))
        val p3 = p2.copy(current = secondAdv.id, positions = mapOf(lessons[0].id to 1))
        assertEquals(secondAdv, p3.recommend(lessons))
    }

    @Test fun advancedTracesRespectNodeSafetyImmutabilityAndRows() {
        for (topic in AdvancedLinkTopic.entries) {
            assertNotEquals(topic.sample, topic.trap)
            for (input in listOf(topic.sample, topic.trap)) {
                val t = advancedLinkTrace(topic, input)
                assertTrue("${topic.name} steps", t.steps.size >= 2)
                assertTrue("${topic.name} result", t.resultText.isNotBlank())
                assertNull(t.steps.first().move)
                assertTrue(t.values.size <= 18) // never collide with DUMMY ("S")
                assertTrue(t.steps.any { it.move != null })
                for (frame in t.steps) {
                    assertTrue(frame.note.isNotBlank() && frame.code.isNotBlank())
                    assertTrue(frame.next.keys.none { it >= 18 })
                    assertTrue((frame.pointers.values + frame.next.values).all { it == null || it in frame.next.keys })
                    for (cap in 1..5) {
                        val rows = frame.rows(cap)
                        assertEquals(frame.next.keys.sorted(), rows.flatten().sorted())
                        rows.forEach { r -> assertTrue(r.size in 1..cap) }
                    }
                    val move = frame.move ?: continue
                    if (move.name.endsWith(".next")) {
                        val src = frame.next.keys.single { nodeName(it) == move.name.substringBefore(".") }
                        assertEquals(frame.next[src], move.target)
                    } else {
                        assertTrue(frame.pointers.containsKey(move.name))
                        assertEquals(frame.pointers[move.name], move.target)
                    }
                }
            }
        }
    }

    @Test fun advancedTracesMatchIndependentOperationsOnEdgeCases() {
        // Sublist reversal
        val sub = advancedLinkTrace(SUBLIST, LinkInput(listOf(1, 2, 3, 4, 5), k = 2, value = 4))
        assertEquals("1 → 4 → 3 → 2 → 5", sub.resultText)
        assertEquals("7 → 3 → 9", advancedLinkTrace(SUBLIST, LinkInput(listOf(9, 3, 7), k = 1, value = 3)).resultText)
        assertEquals("5", advancedLinkTrace(SUBLIST, LinkInput(listOf(5), k = 1, value = 1)).resultText)

        // Reverse in k-groups
        assertEquals("2 → 1 → 4 → 3 → 5", advancedLinkTrace(KGROUP, LinkInput(listOf(1, 2, 3, 4, 5), k = 2)).resultText)
        assertEquals("3 → 2 → 1 → 4 → 5", advancedLinkTrace(KGROUP, LinkInput(listOf(1, 2, 3, 4, 5), k = 3)).resultText)
        assertEquals("1 → 2", advancedLinkTrace(KGROUP, LinkInput(listOf(1, 2), k = 3)).resultText)

        // Palindrome
        assertEquals("True", advancedLinkTrace(PALINDROME, LinkInput(listOf(1, 2, 2, 1))).resultText)
        assertEquals("True", advancedLinkTrace(PALINDROME, LinkInput(listOf(1, 2, 1))).resultText)
        assertEquals("False", advancedLinkTrace(PALINDROME, LinkInput(listOf(1, 2, 3, 1))).resultText)
        assertEquals("True", advancedLinkTrace(PALINDROME, LinkInput(emptyList())).resultText)

        // Reorder / fold
        assertEquals("1 → 5 → 2 → 4 → 3", advancedLinkTrace(REORDER, LinkInput(listOf(1, 2, 3, 4, 5))).resultText)
        assertEquals("1 → 4 → 2 → 3", advancedLinkTrace(REORDER, LinkInput(listOf(1, 2, 3, 4))).resultText)
        assertEquals("9", advancedLinkTrace(REORDER, LinkInput(listOf(9))).resultText)

        // Partition (stable, high tail terminated)
        assertEquals("1 → 2 → 2 → 4 → 3 → 5", advancedLinkTrace(PARTITION, LinkInput(listOf(1, 4, 3, 2, 5, 2), value = 3)).resultText)
        assertEquals("5 → 4", advancedLinkTrace(PARTITION, LinkInput(listOf(5, 4), value = 3)).resultText)
        assertEquals("Empty list", advancedLinkTrace(PARTITION, LinkInput(emptyList(), value = 3)).resultText)

        // Odd-even position grouping (position parity, not value parity)
        assertEquals("2 → 8 → 4 → 7 → 3", advancedLinkTrace(ODDEVEN, LinkInput(listOf(2, 7, 8, 3, 4))).resultText)
        assertEquals("10 → 30 → 20 → 40", advancedLinkTrace(ODDEVEN, LinkInput(listOf(10, 20, 30, 40))).resultText)

        // Add reverse-digit lists with carry overflow
        assertEquals("7 → 0 → 8", advancedLinkTrace(ADD, LinkInput(listOf(2, 4, 3), listOf(5, 6, 4))).resultText)
        assertEquals("0 → 0 → 0 → 1", advancedLinkTrace(ADD, LinkInput(listOf(9, 9, 9), listOf(1))).resultText)
        assertEquals("0", advancedLinkTrace(ADD, LinkInput(emptyList(), emptyList())).resultText)

        // Rotate right by k % n
        assertEquals("4 → 5 → 1 → 2 → 3", advancedLinkTrace(ROTATE, LinkInput(listOf(1, 2, 3, 4, 5), k = 2)).resultText)
        assertEquals("2 → 3 → 1", advancedLinkTrace(ROTATE, LinkInput(listOf(1, 2, 3), k = 5)).resultText)
        assertEquals("1 → 2", advancedLinkTrace(ROTATE, LinkInput(listOf(1, 2), k = 6)).resultText)

        // Merge sort (stable)
        assertEquals("-1 → 0 → 3 → 4 → 4", advancedLinkTrace(SORT, LinkInput(listOf(4, -1, 4, 3, 0))).resultText)
        assertEquals("Empty list", advancedLinkTrace(SORT, LinkInput(emptyList())).resultText)

        // LRU cache (promote on hit, evict least recent; displayed MRU -> LRU)
        val lruCap2 = advancedLinkTrace(LRU, LinkInput(listOf(1, 2, 1, 3), k = 2))
        assertEquals("3 → 1 • evicted 1", lruCap2.resultText)
    }

    @Test fun advancedEditorRejectsInvalidInputs() {
        for ((topic, input) in listOf(
            SUBLIST to LinkInput(listOf(1, 2), k = 2, value = 1),
            SUBLIST to LinkInput(listOf(1, 2), k = 0, value = 1),
            SUBLIST to LinkInput(listOf(1, 2), k = 1, value = 3),
            KGROUP to LinkInput(listOf(1, 2), k = 0),
            KGROUP to LinkInput(listOf(1, 2), k = 9),
            ROTATE to LinkInput(listOf(1, 2), k = -1),
            ROTATE to LinkInput(listOf(1, 2), k = 1000),
            ADD to LinkInput(listOf(10), listOf(1)),
            ADD to LinkInput(listOf(-1), listOf(1)),
            ADD to LinkInput(listOf(1, 2, 3, 4, 5, 6), listOf(1)),
            LRU to LinkInput(emptyList(), k = 2),
            LRU to LinkInput(listOf(1, 2), k = 0),
            LRU to LinkInput(listOf(1, 2), k = 5),
            LRU to LinkInput(listOf(0, 1), k = 2)
        )) {
            assertNotNull("${topic.name} $input", topic.issue(input))
            assertThrows(IllegalArgumentException::class.java) { advancedLinkTrace(topic, input) }
        }
    }

    @Test fun advancedSprintCoversAllTenTopicsInTwoDisjointRounds() {
        repeat(24) { block ->
            val first = advancedLinkSprint(2 * block)
            val second = advancedLinkSprint(2 * block + 1)
            assertEquals(first, advancedLinkSprint(2 * block))
            assertEquals(5, first.size)
            assertEquals(5, second.size)
            assertEquals(AdvancedLinkTopic.entries.toSet(), (first + second).map { it.topic }.toSet())
            for (q in first + second) {
                assertTrue(q.reason.isNotBlank() && q.prompt.isNotBlank())
                assertEquals(3, q.choices.distinct().size)
                assertEquals(1, q.choices.count { it == q.topic })
            }
        }
    }

    @Test fun weaverQuestionsAreReproducibleSolvableAndNeverFarmXp() {
        val foe = Opponent.entries.single { it.title == "Link Weaver" }
        assertEquals("Weaver", foe.nickname)
        var p = Progress(name = "Byte", hydra = Boss(stage = 5))
        // run 0 must be solvable directly from prompts
        for (ans in listOf("head-insertion", "high.next = None", "2", "carry", "2")) {
            val next = p.strike(ans, foe)
            assertEquals("Failed stage ${p.encounter(foe).stage} with '$ans'", p.encounter(foe).stage + 1, next.encounter(foe).stage)
            p = next
        }
        assertEquals(Boss(stage = 5), p.weaver)
        assertEquals(500, p.xp)

        // Check 64 deterministic runs
        var loopP = Progress(name = "Byte", hydra = Boss(stage = 5))
        val decks = mutableSetOf<List<String>>()
        val topics = mutableSetOf<String>()
        repeat(64) { run ->
            val qs = challenges(foe, run)
            assertEquals(qs, challenges(foe, run))
            assertEquals(5, qs.size)
            assertEquals(2, qs.count { it.typed })
            decks += qs.map { it.code }
            loopP = loopP.strike("?", foe)
            assertEquals(Boss(run, 0, 1), loopP.encounter(foe))
            assertEquals(loopP, loopP.rematch(foe))
            qs.forEachIndexed { i, q ->
                topics += q.lesson
                assertTrue(q.why.isNotBlank() && q.code.isNotBlank())
                assertEquals(if (q.typed) 1 else 3, q.options.distinct().size)
                assertEquals(1, q.options.count { it == q.answer })
                loopP = loopP.strike(" " + q.answer + " ", foe)
                if (run < 2) loopP = restore(export(loopP), lessons)
                assertEquals(i + 1, loopP.encounter(foe).stage)
                if (i < 4 && run == 0) assertEquals(250, loopP.xp)
            }
            assertEquals(500, loopP.xp)
            assertEquals(loopP, loopP.strike("extra", foe))
            loopP = loopP.rematch(foe)
            assertEquals(500, loopP.xp)
        }
        assertEquals(AdvancedLinkTopic.entries.map { it.id }.toSet(), topics)
        assertTrue(decks.size > 20)

        for (bad in listOf(Progress(name = "Byte", weaver = Boss(misses = -1)),
            Progress(name = "Byte", weaver = Boss(stage = 6)),
            Progress(name = "Byte", weaver = Boss(run = -1)))) {
            assertThrows(IllegalArgumentException::class.java) { restore(export(bad), lessons) }
        }
        val other = Progress(name = "Byte", phantom = Boss(stage = 5))
        for (merged in listOf(other.merge(loopP), loopP.merge(other))) {
            assertEquals(750, merged.xp)
            assertEquals(loopP.weaver, merged.weaver)
            assertEquals(merged, restore(export(merged), lessons))
        }
    }

    @Test fun exportRunnableAdvancedExamplesForPythonCrossCheck() {
        val out = File("build/adv-link-examples").apply { mkdirs() }
        for (topic in AdvancedLinkTopic.entries) {
            val edge = when (topic) {
                SUBLIST -> LinkInput(listOf(4, -2), k = 1, value = 2)
                KGROUP -> LinkInput(listOf(1, 2, 3), k = 2)
                ROTATE -> LinkInput(listOf(7, 8, 9), k = 5)
                ADD -> LinkInput(listOf(9, 9), listOf(1))
                LRU -> LinkInput(listOf(4, 5, 4, 6, 7), k = 2)
                PARTITION -> LinkInput(listOf(5, 1, 5), value = 5)
                else -> LinkInput(listOf(6))
            }
            listOf(topic.sample, topic.trap, edge).forEachIndexed { i, input ->
                val trace = advancedLinkTrace(topic, input)
                File(out, "${topic.name}$i.py").writeText(advancedLinkPython(topic, input))
                File(out, "${topic.name}$i.expected").writeText(trace.resultText)
                File(out, "${topic.name}$i.meta").writeText(Json.encodeToString(mapOf(
                    "topic" to topic.name,
                    "steps" to trace.steps.size.toString(),
                    "result" to trace.resultText
                )))
            }
        }
    }
}
