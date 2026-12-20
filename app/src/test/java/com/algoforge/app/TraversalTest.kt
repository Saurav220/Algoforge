package com.algoforge.app

import org.junit.Test
import org.junit.Assert.*
import kotlinx.serialization.json.Json
import java.io.File

class TraversalTest {
    val lessons=Json.decodeFromString<List<Lesson>>(File("src/main/assets/arrays.json").readText())
    @Test fun importsV03EmulatorBackupWithoutRewritingChecksum() {
        val old="""{"app":"AlgoForge","version":1,"progress":{"name":"Saurav","current":"arrays.insert","cursors":{"arrays.index":"arrays.index:0","arrays.reverse":"arrays.reverse:1"},"help":{"arrays.insert.shift":3},"positions":{"arrays.index":0,"arrays.reverse":1},"completed":["arrays.index"],"missed":{"arrays.index:0":1},"reviews":{"arrays.index:0":{"type":"CARD","id":"arrays.index:0","repetitions":1,"intervalDays":3.172999999999999,"dueAt":1798027524561,"lastReviewedAt":1797753377362,"firstReviewedAt":1797753377362,"lastRating":"GOOD","stability":3.173,"difficulty":5.282434422319005}},"dates":["2026-12-20"]},"checksum":"bc1cb04938705f0a4efe7222769dec7425b57aa788b056dc8fdafdb74ee44eec"}"""
        val p=restore(old,lessons)
        assertEquals(45,p.xp)
        assertEquals(1,p.positions["arrays.reverse"])
        assertEquals(1,p.reviews.size)
        assertEquals(Boss(),p.boss)
    }
    @Test fun tenLessonsWithTraces() {
        assertEquals(10,lessons.count{it.id in modes})
        assertTrue(lessons.flatMap{it.tasks}.all{it.choices.isEmpty() || it.choices.distinct().size==it.choices.size})
    }
    @Test fun reverseVisitsZeroAndSearchStopsOnFirstMatch() {
        val a=listOf(3,1,3)
        assertEquals(listOf(2,1,0),trace("arrays.backward",a).map{it.index})
        assertEquals(1,trace("arrays.search",a,3).size)
        assertEquals(-1,trace("arrays.search",a,8).last().found)
        assertEquals(listOf(3,4,7),trace("arrays.traversal",a).map{it.sum})
        assertEquals(2,trace("arrays.count",a,3).last().count)
    }
    @Test fun extremaAndDistinctRunnerUpAcrossPrefixes() {
        for(a in listOf(listOf(-8,-3,-3,-5),listOf(1,1,1),listOf(4,2,8,8,9), listOf(0))) {
            trace("arrays.second",a).forEach { s ->
                val ranked=a.take(s.index+1).distinct().sortedDescending()
                assertEquals(ranked.first(),s.high)
                assertEquals(ranked.last(),s.low)
                assertEquals(ranked.getOrNull(1),s.second)
            }
        }
    }
    @Test fun generatedBattlesHaveUnambiguousAnswers() {
        repeat(50) { seed ->
            val battle=battle(seed)
            assertEquals(5,battle.size)
            battle.forEach { q ->
                assertEquals(1,q.options.count{it==q.answer})
                assertTrue(lessons.any { it.id==q.lesson })
            }
            assertEquals(battle,battle(seed))
        }
    }
    @Test fun missedStageCannotDamageBossAndSaveResumes() {
        val p=Progress(name="Me")
        val failed=p.strike("wrong")
        assertEquals(0,failed.boss.stage)
        assertEquals(1,failed.boss.misses)
        assertEquals(0,failed.xp)
        val next=failed.strike(battle(0).first().answer)
        assertEquals(1,next.boss.stage)
        assertEquals(next,restore(export(next),lessons))
        assertThrows(Exception::class.java){ restore(export(p.copy(boss=Boss(stage=6))),lessons) }
    }
    @Test fun victoryPaysOnceAcrossRematchesAndMerge() {
        var p=Progress(name="Me")
        repeat(2) {
            battle(p.boss.run).forEach { p=p.strike(it.answer) }
            assertEquals(5,p.boss.stage)
            assertEquals(250,p.xp)
            assertEquals(250,p.merge(p).xp)
            p=p.rematch()
            assertEquals(0,p.boss.stage)
            assertEquals(250,restore(export(p),lessons).xp)
        }
    }
}
