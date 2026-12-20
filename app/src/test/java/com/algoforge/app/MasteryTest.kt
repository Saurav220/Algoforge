package com.algoforge.app

import java.io.File
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class MasteryTest {
    private val lessons=Json.decodeFromString<List<Lesson>>(File("src/main/assets/arrays.json").readText())
    private val dayMs=24L*60L*60L*1000L

    @Test fun mentalModelsCoverAllTracksAndHaveValidChecks() {
        assertTrue(mentalModels.size>=14)
        assertEquals(mentalModels.size,mentalModels.distinctBy { it.id }.size)
        val expectedChapters=setOf("Basics","Traversal","Pointers","Ranges","Maps","Search","Patterns","Strings","Advanced Strings","Linked Lists","Advanced Linked Lists")
        assertEquals(expectedChapters,mentalModels.map { it.chapter }.toSet())
        mentalModels.forEach { m ->
            assertTrue(m.title.isNotBlank() && m.cue.isNotBlank() && m.assumption.isNotBlank())
            assertTrue(m.counterexample.isNotBlank() && m.complexity.isNotBlank() && m.template.isNotBlank())
            assertTrue(m.checkPrompt.isNotBlank() && m.checkWhy.isNotBlank())
            assertEquals(m.checkChoices.size,m.checkChoices.distinct().size)
            assertEquals(1,m.checkChoices.count { it==m.checkAnswer })
        }
    }

    @Test fun mixedExamIsUnlabelledDeterministicAndCoversAllSevenChapters() {
        repeat(50) { seed ->
            val items=mixedExam(seed)
            assertEquals(10,items.size)
            assertEquals(items,mixedExam(seed))
            assertEquals(7,items.map { it.chapter }.distinct().size)
            assertTrue(items[8].typed && items[9].typed)
            items.forEach { q ->
                assertFalse(q.typed && q.options.size!=1)
                assertEquals(q.options.size,q.options.distinct().size)
                assertEquals(1,q.options.count { it==q.answer })
                assertTrue(q.why.isNotBlank())
                assertFalse(q.prompt.contains("Chapter",ignoreCase=true))
                assertFalse(q.prompt.contains("Patterns:"))
            }
        }
    }

    @Test fun masteryStarsAreNeverInferredFromLessonXp() {
        var p=Progress(
            name="Me",
            boss=Boss(stage=5),
            sentinel=Boss(stage=5),
            warden=Boss(stage=5),
            arbiter=Boss(stage=5),
            breaker=Boss(stage=5),
            sovereign=Boss(stage=5)
        )
        for(l in lessons) {
            for(ignored in l.tasks) {
                p=p.submit(l,true)
            }
        }
        assertEquals(4650,p.xp)
        assertEquals(0,p.mastery.stars)
        assertFalse(p.mastery.starExplain)
        assertFalse(p.mastery.starSimulate)
        assertFalse(p.mastery.starExam)
        assertFalse(p.mastery.starImplement)
        assertFalse(p.mastery.starDelayed)
    }

    @Test fun eachMasteryStarRequiresItsOwnRealEvidence() {
        val t0=1_800_000_000_000L
        var p=Progress(name="Me")
        mentalModels.take(5).forEach { p=p.explainModel(it.id) }
        assertEquals(1,p.mastery.stars)
        assertTrue(p.mastery.starExplain)

        repeat(3) { p=p.recordSimulation(clean=true) }
        assertEquals(2,p.mastery.stars)
        assertTrue(p.mastery.starSimulate)

        p=p.recordExam(score=7,total=10,typedCorrect=1,now=t0)
        assertEquals(2,p.mastery.stars)
        assertEquals(0L,p.mastery.firstExamPassedAt)

        p=p.recordExam(score=8,total=10,typedCorrect=2,now=t0)
        assertEquals(4,p.mastery.stars)
        assertTrue(p.mastery.starExam)
        assertTrue(p.mastery.starImplement)
        assertEquals(t0,p.mastery.firstExamPassedAt)
        assertFalse(p.mastery.delayedReady(t0+6*dayMs))
        assertTrue(p.mastery.delayedReady(t0+7*dayMs))

        p=p.recordDelayed(score=4,total=5,now=t0+7*dayMs)
        assertEquals(5,p.mastery.stars)
        assertTrue(p.mastery.starDelayed)
    }

    @Test fun delayedTransferExamRejectsEarlyCompletionAndRequires80Percent() {
        val t0=1_800_000_000_000L
        val passed=Progress(name="Me").recordExam(score=9,total=10,typedCorrect=2,now=t0)
        assertFalse(passed.recordDelayed(5,5,t0+6*dayMs).mastery.delayedPassed)
        assertFalse(passed.recordDelayed(3,5,t0+7*dayMs).mastery.delayedPassed)
        assertTrue(passed.recordDelayed(4,5,t0+7*dayMs).mastery.delayedPassed)
    }

    @Test fun delayedTransferExamIsDeterministicAndValidAcross50Seeds() {
        repeat(50) { seed ->
            val items=delayedTransferExam(seed)
            assertEquals(5,items.size)
            assertEquals(items,delayedTransferExam(seed))
            assertTrue(items[3].typed && items[4].typed)
            assertNotNull(items[3].answer.toIntOrNull())
            assertNotNull(items[4].answer.toIntOrNull())
            items.forEach { q ->
                assertEquals(q.options.size,q.options.distinct().size)
                assertEquals(1,q.options.count { it==q.answer })
                assertTrue(q.why.isNotBlank())
            }
        }
    }

    @Test fun pointerPilotTracksZeroMistakeSimulationsSeparatelyFromTotalPairs() {
        var p=Progress(name="Me")
        p=p.recordSimulation(clean=false)
        assertEquals(1,p.best)
        assertEquals(0,p.mastery.simulations)
        p=p.recordSimulation(clean=true)
        assertEquals(2,p.best)
        assertEquals(1,p.mastery.simulations)
    }

    @Test fun masteryPersistsMergesSymmetricallyAndRejectsCorruption() {
        val t1=1_800_000_000_000L
        val t2=t1+10*dayMs
        val a=Progress(name="A")
            .explainModel(mentalModels[0].id)
            .recordSimulation(true)
            .recordExam(8,10,1,t2)
        val b=Progress(name="B")
            .explainModel(mentalModels[1].id)
            .recordSimulation(true)
            .recordSimulation(true)
            .recordExam(9,10,2,t1)
            .recordDelayed(5,5,t1+8*dayMs)
        val ab=a.merge(b)
        val ba=b.merge(a)
        assertEquals(ab.mastery,ba.mastery)
        assertEquals(2,ab.mastery.explained.size)
        assertEquals(2,ab.mastery.simulations)
        assertEquals(9,ab.mastery.examBest)
        assertEquals(t1,ab.mastery.firstExamPassedAt)
        assertTrue(ab.mastery.delayedPassed)
        assertEquals(ab,restore(export(ab),lessons))

        assertThrows(Exception::class.java){ restore(export(Progress(name="X",mastery=Mastery(examBest=11))),lessons) }
        assertThrows(Exception::class.java){ restore(export(Progress(name="X",mastery=Mastery(examHits=6,examTotal=5))),lessons) }
        assertThrows(Exception::class.java){ restore(export(Progress(name="X",mastery=Mastery(explained=setOf("unknown.model")))),lessons) }
        assertThrows(Exception::class.java){ restore(export(Progress(name="X",mastery=Mastery(delayedPassed=true))),lessons) }
    }

    @Test fun importsV09BackupWithoutMasteryField() {
        val v09="""{"app":"AlgoForge","version":1,"progress":{"name":"Saurav","completed":["arrays.index"],"boss":{"stage":5},"sentinel":{"stage":5},"warden":{"stage":5},"arbiter":{"stage":5},"breaker":{"stage":5},"sovereign":{"stage":5}},"checksum":"ca9caebc4137ef1b4523a24da9e909b379d3b49e1e805992d97c53e19dedd944"}"""
        assertFalse(v09.contains("mastery"))
        val p=restore(v09,lessons)
        assertEquals(1545,p.xp)
        assertTrue(p.boss.cleared && p.sentinel.cleared && p.warden.cleared && p.arbiter.cleared && p.breaker.cleared && p.sovereign.cleared)
        assertEquals(Mastery(),p.mastery)
        assertEquals(0,p.mastery.stars)
    }
}
