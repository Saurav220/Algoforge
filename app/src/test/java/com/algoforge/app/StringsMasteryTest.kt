package com.algoforge.app

import com.algoforge.app.StringMode.*
import java.io.File
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class StringsMasteryTest {
    private val start = 1_800_000_000_000L
    private val ready = start + DELAYED_WAIT_MS
    private val fresh = Progress(name="Learner")
    private val lessons by lazy {
        listOf("arrays","strings","advanced_strings").flatMap {
            Json.decodeFromString<List<Lesson>>(File("src/main/assets/$it.json").readText())
        }
    }
    private val ids = (stringModes + AdvancedTopic.byId.keys).toSet()

    private fun Progress.respond(mode: StringMode, correct: Boolean = true, time: Long = start): Progress {
        val record = strings[mode]
        val i = record.pending.size
        val q = stringQuestions(mode,record.run)[i]
        val answer = if (correct) q.answer else q.choices.firstOrNull { !q.accepts(it) } ?: "wrong"
        return submitString(mode,record.run,i,answer,time)
    }

    private fun Progress.finish(mode: StringMode, score: Int, time: Long = start): Progress {
        var p = this
        for (i in strings[mode].pending.size until mode.size) p = p.respond(mode,i<score,time)
        return p
    }

    @Test fun v12ArchiveHonorsPriorStarsAndStringsVerifications() {
        val raw=checkNotNull(javaClass.getResource("/progress-v12.json")).readText()
        val p=restore(raw,lessons)
        assertEquals(590,p.xp)
        assertEquals(3,p.mastery.stars)
        assertEquals(1,p.stringExplained.size)
        assertEquals(0,p.stringStars)
        assertEquals(0L,p.strings.firstPassAt)
        assertFalse(p.strings.ready(Long.MAX_VALUE))
        assertEquals(raw,export(p))
        val withStrings=stringModels.take(5).fold(p) { acc,m -> acc.explainModel(m.id) }
        assertEquals(1,withStrings.stringStars)
        assertEquals(p.mastery,withStrings.mastery)
        assertEquals(7,withStrings.verifiedModels.size)
        assertEquals(withStrings,restore(export(withStrings),lessons))
    }

    @Test fun questionBanksHaveValidStableChoicesAndMixedCoverage() {
        val prompts=lessons.flatMap { it.tasks }.map { it.prompt }.toSet()
        val hidden=Regex("(?i)\\b(kmp|rabin|knuth|z-box|z-algorithm|rolling hash|foundations|advanced strings|strings\\.)\\b")
        for (mode in StringMode.entries) {
            val versions=mutableSetOf<List<String>>()
            repeat(100) { run ->
                val qs=stringQuestions(mode,run)
                assertEquals(qs,stringQuestions(mode,run))
                assertEquals(mode.size,qs.size)
                assertEquals(qs.size,qs.distinctBy { it.lesson }.size)
                assertTrue(qs.any { it.lesson in stringModes })
                assertTrue(qs.any { it.lesson in AdvancedTopic.byId })
                if (mode==MIXED) assertEquals(5,qs.count { it.lesson in stringModes })
                assertEquals(if (mode==PATTERNS) 0 else 2,qs.count { it.typed })
                versions += qs.map { it.prompt+it.code }
                qs.forEach { q ->
                    assertTrue(q.lesson in ids)
                    assertTrue(q.prompt !in prompts)
                    assertTrue(q.why.isNotBlank() && q.prompt.isNotBlank() && q.answer.isNotBlank())
                    assertTrue(q.accepts(q.answer))
                    assertFalse(q.accepts(" "))
                    if (mode!=PATTERNS) assertFalse(q.prompt,hidden.containsMatchIn(q.prompt+" "+q.code))
                    if (q.typed) assertTrue(q.choices.isEmpty()) else {
                        assertEquals(3,q.choices.distinct().size)
                        assertEquals(1,q.choices.count { q.accepts(it) })
                    }
                }
            }
            assertTrue(versions.size>20)
        }
        for (mode in listOf(MIXED,PATTERNS)) {
            for (block in 0..5) {
                val size=20/mode.size
                val seen=(0 until size).flatMap { stringQuestions(mode,block*size+it) }.map { it.lesson }
                assertEquals(ids,seen.toSet())
            }
        }
        val examPrompts=(0..20).flatMap { stringQuestions(MIXED,it) }.map { it.prompt }.toSet()
        assertTrue((0..20).flatMap { stringQuestions(RETENTION,it) }.none { it.prompt in examPrompts })
    }

    @Test fun typedAnswersCheckOnlySpecifiedFragments() {
        val fragments=(0..12).flatMap { stringQuestions(MIXED,it) }.filter { it.typed }
        assertTrue(fragments.map { it.lesson }.distinct().size>=4)
        for (item in fragments) {
            assertTrue(item.accepts("  ${item.answer} "))
            assertFalse(item.accepts(item.answer+"()"))
            assertFalse(item.accepts("print(${item.answer})"))
            assertFalse(item.accepts("unrelated"))
        }
        val offset = fragments.first { it.answer=="pi[j-1]" }
        assertTrue(offset.accepts("pi[ j - 1 ]"))
        assertFalse(offset.accepts("p i[j-1]"))
        assertFalse(offset.accepts("PI[j-1]"))
    }

    @Test fun partialSubmissionRestartsAndOnlyLastAnswerScores() {
        var p=fresh
        assertEquals(p,p.submitString(MIXED,0,0," ",start))
        assertEquals(p,p.submitString(MIXED,0,0,"not an option".repeat(10),start))
        repeat(9) { i ->
            val next=p.respond(MIXED)
            assertEquals(next,next.submitString(MIXED,0,i,stringQuestions(MIXED,0)[i].answer,start))
            p=restore(export(next),lessons)
            assertEquals(i+1,p.strings.mixed.pending.size)
            assertEquals(0,p.strings.mixed.run)
            assertEquals(0,p.stringStars)
            assertEquals(0L,p.strings.firstPassAt)
        }
        val done=p.respond(MIXED)
        assertEquals(listOf(10),done.strings.mixed.scores)
        assertEquals(10,done.strings.mixed.last.size)
        assertTrue(done.strings.mixed.pending.isEmpty())
        assertEquals(done,done.submitString(MIXED,0,9,stringQuestions(MIXED,0).last().answer,start))
        assertEquals(done,restore(export(done),lessons))
        assertEquals(fresh.mastery,done.mastery)
        assertEquals(fresh.reviews,done.reviews)
        assertEquals(0,done.xp)
    }

    @Test fun mixedPassStartsOneExactSevenDayWaitAndOnlyRetentionCanClearIt() {
        val failed=fresh.finish(MIXED,7)
        assertEquals(0L,failed.strings.firstPassAt)
        assertEquals(failed,failed.respond(RETENTION,true,ready))
        val pass=failed.finish(MIXED,8)
        assertEquals(start,pass.strings.firstPassAt)
        assertFalse(pass.strings.ready(ready-1))
        assertEquals(1L,pass.strings.remaining(ready-1))
        assertEquals(pass,pass.respond(RETENTION,true,ready-1))
        assertTrue(pass.strings.ready(ready))
        val again=pass.finish(MIXED,10,start+12345)
        assertEquals(start,again.strings.firstPassAt)
        assertEquals(10,again.strings.mixed.best)
        assertEquals(25,again.strings.mixed.hits)
        val missed=again.finish(RETENTION,3,ready)
        assertFalse(missed.strings.retained)
        assertEquals(1,missed.strings.retention.run)
        assertNotEquals(stringQuestions(RETENTION,0).map { it.code },stringQuestions(RETENTION,1).map { it.code })
        val won=missed.finish(RETENTION,4,ready+1)
        assertTrue(won.strings.retained)
        assertEquals(won,won.respond(RETENTION,true,ready+2))
        assertFalse(won.mastery.delayedPassed)
        assertEquals(won,restore(export(won),lessons))
    }

    @Test fun fiveStarsNeedIndependentEvidence() {
        var p=fresh.copy(completed=ids,bard=Boss(stage=5),phantom=Boss(stage=5))
        assertEquals(1400,p.xp)
        assertEquals(0,p.stringStars)
        stringModels.take(5).forEach { p=p.explainModel(it.id) }
        assertEquals(1,p.stringStars)
        assertEquals(0,p.mastery.stars)
        p=p.finish(PATTERNS,4)
        repeat(2) { p=p.finish(PATTERNS,5) }
        assertEquals(1,p.stringStars)
        p=p.finish(PATTERNS,5)
        assertEquals(2,p.stringStars)
        assertEquals(0L,p.strings.firstPassAt)
        for (q in stringQuestions(MIXED,0)) p=p.respond(MIXED,!q.typed)
        assertEquals(3,p.stringStars)
        assertTrue(p.strings.implemented.isEmpty())
        p=p.finish(MIXED,10)
        assertEquals(4,p.stringStars)
        p=p.finish(RETENTION,4,ready)
        assertEquals(5,p.stringStars)
        assertEquals(1400,p.xp)
        assertEquals(0,p.mastery.stars)
        assertEquals(p,restore(export(p),lessons))
    }

    @Test fun mergePreservesIndependentProofNoSyntheticPassOrDuplicateRound() {
        val a=fresh.finish(MIXED,7).finish(PATTERNS,5).respond(PATTERNS)
        val b=fresh.finish(MIXED,6).finish(MIXED,9,start+100)
        val merged=a.merge(b)
        assertEquals(merged.strings,b.merge(a).strings)
        assertEquals(merged.strings,merged.merge(merged).strings)
        assertEquals(listOf(7,9),merged.strings.mixed.scores)
        assertEquals(start+100,merged.strings.firstPassAt)
        assertEquals(1,merged.strings.patterns.pending.size)
        assertEquals(merged,restore(export(merged),lessons))
        val old=fresh.finish(MIXED,8).finish(RETENTION,5,ready)
        val union=merged.merge(old)
        assertEquals(start,union.strings.firstPassAt)
        assertTrue(union.strings.retained)
        assertEquals(union,restore(export(union),lessons))
    }

    @Test fun twelveImplementationTasksRotateBeforeReuseAndRejectBlankOrInvalidCode() {
        val tasks=(0..5).flatMap { stringQuestions(MIXED,it) }.filter { it.typed }
        assertEquals(12,tasks.distinctBy { it.lesson }.size)
        assertEquals(12,tasks.distinctBy { it.answer }.size)
        tasks.forEach { question ->
            assertTrue(question.code.contains("___"))
            assertTrue(question.alternatives.all { question.accepts(it) })
            assertTrue(question.accepts("(${question.answer})"))
            assertFalse(question.accepts("(${question.answer}"))
            assertFalse(question.accepts("${question.answer} # ignore"))
        }
        val p=fresh.finish(MIXED,10)
        assertThrows(Exception::class.java) {
            restore(export(p.copy(strings=p.strings.copy(implemented=p.strings.implemented+"strings.runs"))),lessons)
        }
    }

    @Test fun fullySolvedAndSplitDeviceMergesStayRestorable() {
        var a=fresh
        var b=fresh
        repeat(12) { i ->
            a=a.finish(MIXED,10-i%4,start+i)
            b=b.finish(MIXED,6+i%5,start+2*i)
            a=a.finish(PATTERNS,5-i%2)
            if (i%2==0) b=b.finish(PATTERNS,3)
            val c=a.merge(b)
            assertEquals(c.strings,b.merge(a).strings)
            assertEquals(c,restore(export(c),lessons))
            assertEquals(1+i,c.strings.mixed.run)
        }
        val left=a.respond(MIXED).respond(MIXED)
        val right=a.respond(MIXED,false)
        assertEquals(left.strings,left.merge(right).strings)
        val ok=left.finish(RETENTION,5,ready+5)
        val retry=right.finish(RETENTION,3,ready+1).respond(RETENTION,true,ready+2)
        val done=ok.merge(retry)
        assertEquals(done.strings,retry.merge(ok).strings)
        assertTrue(done.strings.retained)
        assertEquals(done,restore(export(done),lessons))
    }

    @Test fun exportQuestionCasesForIndependentChecks() {
        val cases = StringMode.entries.flatMap { mode ->
            (0 until 100).flatMap { run ->
                stringQuestions(mode,run).map { q -> listOf(
                    mode.name,run.toString(),q.lesson.removePrefix("strings."),q.code,
                    q.prompt,q.answer,q.choices.indexOf(q.answer).toString()
                ) + q.choices }
            }
        }
        assertEquals(2000,cases.size)
        File("build/string-assessment-cases.json").writeText(Json.encodeToString(cases))
    }

    @Test fun exactCountdownAndUnearnedProofAreSafe() {
        assertEquals("Pass the mixed exam first",retentionTime(-1))
        assertEquals("Ready now",retentionTime(0))
        assertEquals("Under a minute",retentionTime(1))
        assertEquals("1m",retentionTime(60_000))
        assertEquals("7d",retentionTime(DELAYED_WAIT_MS))
        val barely=fresh.finish(MIXED,8)
        val paused=barely.respond(RETENTION,true,ready)
        assertEquals(paused,paused.respond(RETENTION,true,ready-1))
        assertEquals(paused,restore(export(paused),lessons))
        val bad=barely.copy(strings=barely.strings.copy(
            retention=StringRecord(pending=listOf("invalid"),scores=listOf(5))))
        assertThrows(Exception::class.java) { restore(export(bad),lessons) }
    }

    @Test fun complementaryCodeProofFromOneRoundKeepsTheBestRealScore() {
        fun oneBlank(n:Int): Progress {
            val qs=stringQuestions(MIXED,0)
            val slot=qs.indices.filter { qs[it].typed }[n]
            var p=fresh
            for (i in qs.indices) p=p.respond(MIXED,i==slot)
            return p
        }
        val a=oneBlank(0)
        val b=oneBlank(1)
        val merged=a.merge(b)
        assertEquals(merged.strings,b.merge(a).strings)
        assertEquals(listOf(1),merged.strings.mixed.scores)
        assertFalse(merged.strings.passed)
        assertEquals(2,merged.strings.implemented.size)
        assertEquals(merged,restore(export(merged),lessons))
        val zero=fresh.finish(MIXED,0)
        assertThrows(Exception::class.java) {
            restore(export(zero.copy(strings=zero.strings.copy(implemented=a.strings.implemented))),lessons)
        }
    }

    @Test fun independentlyPausedProfilesMergeSymmetricallyAndRestore() {
        fun profile(seed:Int):Progress {
            val rng=kotlin.random.Random(seed)
            var p=fresh
            for (mode in StringMode.entries) {
                val steps=rng.nextInt(mode.size*4)
                repeat(steps) { i ->
                    val now=if(mode==RETENTION) ready+1000+i else start+i
                    p=p.respond(mode,rng.nextInt(10)<8,now)
                }
            }
            return p
        }
        repeat(45) { seed ->
            val a=profile(seed)
            val b=profile(seed+45)
            val merged=a.merge(b)
            assertEquals(merged.strings,b.merge(a).strings)
            assertEquals(merged.strings,merged.merge(merged).strings)
            assertEquals(a.strings.passed || b.strings.passed,merged.strings.passed)
            assertEquals(a.strings.retained || b.strings.retained,merged.strings.retained)
            assertEquals(merged,restore(export(merged),lessons))
        }
    }

    @Test fun malformedBackupCannotSkipCheckOrAwardStars() {
        val s=fresh.strings
        val p=fresh.finish(MIXED,10).strings
        for (bad in listOf(
            s.copy(firstPassAt=1),p.copy(firstPassAt=0),p.copy(firstPassAt=Long.MAX_VALUE),
            s.copy(verified=setOf("model.indexing")),s.copy(implemented=setOf("strings.fake")),
            s.copy(retention=StringRecord(scores=listOf(5))),
            s.copy(mixed=StringRecord(pending=List(10){"bad"})),
            s.copy(patterns=StringRecord(pending=listOf("invalid"))),
            p.copy(mixed=p.mixed.copy(scores=listOf(11))),
            p.copy(mixed=p.mixed.copy(scores=listOf(8))),
            p.copy(mixed=p.mixed.copy(last=emptyList()))
        )) assertThrows(Exception::class.java) { restore(export(fresh.copy(strings=bad)),lessons) }
    }
}
