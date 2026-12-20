package com.algoforge.app

import org.junit.Assert.*
import org.junit.Test
import java.io.File
import kotlinx.serialization.json.Json

class RangeTest {
    private val lessons=Json.decodeFromString<List<Lesson>>(File("src/main/assets/arrays.json").readText())
    @Test fun rangeLessonsAndDrills() {
        assertEquals(10,lessons.count { it.id in rangeModes })
        assertEquals(3,drills.map { it.answer }.distinct().size)
        assertTrue(drills.all { it.reason.isNotBlank() })
    }
    @Test fun intervalsAreNonemptyAndUnique() {
        for(n in 0..8) {
            val ranges=intervals(n)
            assertEquals(n*(n+1)/2,ranges.distinct().size)
            assertEquals(ranges.distinct(),ranges)
            assertTrue(ranges.all { it.first>=0 && it.last<n && !it.isEmpty() })
            for(k in 1..n) assertEquals(n-k+1,intervals(n,k).size)
        }
    }
    @Test fun repeatedValuesRepresentSeparateChoices() {
        val a=listOf(2,2,4)
        assertEquals(listOf(0,2),selected(3,5))
        assertEquals(8,(0..7).map{selected(3,it)}.distinct().size)
        assertEquals(6,(0..7).map{selected(3,it).map(a::get)}.distinct().size)
        assertEquals(emptyList<Int>(),selected(3,0))
    }
    @Test fun prefixAndCostMatchDirectSummation() {
        val a=listOf(-2,5,0,-4,3)
        assertEquals(listOf(0,-2,3,3,-1,2),prefix(a))
        for(i in 0..a.size) for(j in i..a.size)
            assertEquals(a.subList(i,j).sum(),query(prefix(a),i,j))
        for(n in 0..20) assertEquals(intervals(n).sumOf{it.count()}.toLong(),directCost(n))
        assertThrows(IllegalArgumentException::class.java){ query(prefix(a),3,1) }
    }
    @Test fun thirdVictorySurvivesRestartMergeAndRematch() {
        val start=Progress(name="Me",boss=Boss(stage=5),sentinel=Boss(run=1))
        var p=start.strike("wrong",Opponent.WARDEN)
        assertEquals(1,p.warden.misses)
        assertEquals(0,p.warden.stage)
        assertEquals(500,p.xp)
        repeat(3) {
            val questions=wardenBattle(p.warden.run)
            assertEquals(5,questions.size)
            for(q in questions) {
                assertTrue(q.lesson in rangeModes)
                assertEquals(1,q.options.count {it==q.answer})
                p=restore(export(p.strike(q.answer,Opponent.WARDEN)),lessons)
            }
            assertEquals(750,p.xp)
            assertEquals(start.boss,p.boss)
            assertEquals(start.sentinel,p.sentinel)
            assertEquals(p,start.merge(p))
            assertEquals(p,p.merge(start))
            p=p.rematch(Opponent.WARDEN)
            assertEquals(750,p.xp)
        }
        assertThrows(Exception::class.java){restore(export(start.copy(warden=Boss(stage=9))),lessons)}
    }
    @Test fun invalidIntervalsAndPrefixBounds() {
        assertEquals(emptyList<IntRange>(),intervals(4,0))
        assertEquals(emptyList<IntRange>(),intervals(4,-2))
        assertEquals(emptyList<IntRange>(),intervals(3,4))
        val p=prefix(listOf(3,-2))
        assertThrows(IllegalArgumentException::class.java){ query(p,-1,1) }
        assertThrows(IllegalArgumentException::class.java){ query(p,0,3) }
    }
    @Test fun generatedWardenBattlesAreDeterministicAndUnambiguous() {
        repeat(50) { seed ->
            val b=wardenBattle(seed)
            assertEquals(5,b.size)
            assertEquals(b,wardenBattle(seed))
            b.forEach { q ->
                assertTrue(q.lesson in rangeModes)
                assertEquals(q.options.size,q.options.distinct().size)
                assertEquals(1,q.options.count { it==q.answer })
                assertTrue(q.why.isNotBlank())
            }
            assertTrue(b[3].typed && b[4].typed)
            assertTrue(b[3].answer.toInt()>0 && b[4].answer.toInt() in 1..4)
        }
    }
    @Test fun importsV05BackupWithoutWardenField() {
        val v05="""{"app":"AlgoForge","version":1,"progress":{"name":"Saurav","completed":["arrays.index"],"boss":{"stage":5},"sentinel":{"stage":5}},"checksum":"9861171c92ba45a31953db06f9574e4d91b4424aad1e7ab19d4ea6f9e9fea6b2"}"""
        assertFalse(v05.contains("warden"))
        val p=restore(v05,lessons)
        assertEquals(545,p.xp)
        assertTrue(p.boss.cleared)
        assertTrue(p.sentinel.cleared)
        assertEquals(Boss(),p.warden)
        assertFalse(p.warden.cleared)
    }
}
