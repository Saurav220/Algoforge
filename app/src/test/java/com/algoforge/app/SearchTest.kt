package com.algoforge.app

import java.io.File
import kotlin.random.Random
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class SearchTest {
    private val lessons=Json.decodeFromString<List<Lesson>>(File("src/main/assets/arrays.json").readText())

    private fun bruteKadane(a:List<Int>):Int {
        var best=a.first()
        for(l in a.indices) {
            var total=0
            for(r in l until a.size) {
                total+=a[r]
                best=maxOf(best,total)
            }
        }
        return best
    }

    @Test fun searchLessonsAndDrills() {
        assertEquals(10,lessons.count { it.id in searchModes })
        assertEquals(4,searchDrills.map { it.answer }.distinct().size)
        assertTrue(searchDrills.all { it.reason.isNotBlank() })
    }

    @Test fun prefixSuffixHandlesNonZeroOneZeroAndMultipleZeroes() {
        assertEquals(listOf(60,40,30,24),productExceptSelf(listOf(2,3,4,5)))
        assertEquals(listOf(0,40,0,0),productExceptSelf(listOf(2,0,4,5)))
        assertEquals(listOf(0,0,0,0),productExceptSelf(listOf(0,3,0,5)))
        assertEquals(listOf(1),productExceptSelf(listOf(7)))
        assertEquals(emptyList<Int>(),productExceptSelf(emptyList()))
        assertEquals(listOf(60,40,30,24),prefixSuffixTrace(listOf(2,3,4,5)).last().out)
        assertEquals(listOf(0,40,0,0),prefixSuffixTrace(listOf(2,0,4,5)).last().out)
    }

    @Test fun kadaneMatchesBruteForceIncludingAllNegativeArrays() {
        assertEquals(6,kadaneMax(listOf(-2,4,-1,3,-5)))
        assertEquals(-2,kadaneMax(listOf(-5,-2,-8,-3)))
        assertEquals(-2,kadaneTrace(listOf(-5,-2,-8,-3),startAtZeroBug=false).last().best)
        assertEquals(0,kadaneTrace(listOf(-5,-2,-8,-3),startAtZeroBug=true).last().best)
        val rng=Random(88)
        repeat(50) {
            val a=List(rng.nextInt(1,8)){ rng.nextInt(-6,7) }
            val expected=bruteKadane(a)
            assertEquals(expected,kadaneMax(a))
            assertEquals(expected,kadaneTrace(a).last().best)
        }
    }

    @Test fun stableKeySortPreservesRelativeTieOrder() {
        val items=stableSortByKey(listOf(-4,2,-2,1,-1),SortKeyMode.ABS)
        assertEquals(listOf(1,-1,2,-2,-4),items.map { it.value })
        assertEquals(listOf(3,4,1,2,0),items.map { it.origin })
        assertEquals(listOf(-1,1,-2,2,-4),stableSortByKey(listOf(-4,2,-2,1,-1),SortKeyMode.ABS_THEN_VALUE).map { it.value })
        assertEquals(listOf(-4,-2,-1,1,2),stableSortByKey(listOf(-4,2,-2,1,-1),SortKeyMode.VALUE).map { it.value })
    }

    @Test fun binarySearchAndBoundsMatchLinearScan() {
        val a=listOf(1,3,5,7,9,11,13)
        for(target in 0..15) {
            val end=binarySearchTrace(a,target).last()
            assertEquals(a.indexOf(target),end.found)
            assertTrue(end.checks<=4)
        }
        assertThrows(IllegalArgumentException::class.java){ binarySearchTrace(listOf(5,1,3),3) }
        assertThrows(IllegalArgumentException::class.java){ lowerBound(listOf(5,1,3),3) }
        val b=listOf(1,3,3,3,5,7)
        for(target in 0..9) {
            val expectLo=b.indexOfFirst { it>=target }.let { if(it<0) b.size else it }
            val expectHi=b.indexOfFirst { it>target }.let { if(it<0) b.size else it }
            assertEquals(expectLo,lowerBound(b,target))
            assertEquals(expectLo,boundTrace(b,target,upper=false).last().lo)
            assertEquals(expectHi,upperBound(b,target))
            assertEquals(expectHi,boundTrace(b,target,upper=true).last().lo)
        }
        assertEquals(3,upperBound(b,3)-lowerBound(b,3))
    }

    @Test fun binarySearchOnAnswerFindsMinimumCapacity() {
        val weights=listOf(3,2,2,4,1)
        assertEquals(4,daysNeeded(weights,4))
        assertEquals(3,daysNeeded(weights,5))
        assertEquals(5,minCapacity(weights,3))
        assertEquals(5,answerTrace(weights,3).last().lo)
        val rng=Random(123)
        repeat(30) {
            val w=List(rng.nextInt(1,6)){ rng.nextInt(1,10) }
            val d=rng.nextInt(1,6)
            val expected=(w.max()..w.sum()).first { daysNeeded(w,it)<=d }
            assertEquals(expected,minCapacity(w,d))
        }
        assertThrows(IllegalArgumentException::class.java){ minCapacity(listOf(0,2),2) }
        assertThrows(IllegalArgumentException::class.java){ minCapacity(listOf(2,3),0) }
    }

    @Test fun generatedBreakerBattlesAreDeterministicAndUnambiguous() {
        repeat(50) { seed ->
            val b=breakerBattle(seed)
            assertEquals(5,b.size)
            assertEquals(b,breakerBattle(seed))
            b.forEach { q ->
                assertTrue(q.lesson in searchModes)
                assertEquals(q.options.size,q.options.distinct().size)
                assertEquals(1,q.options.count { it==q.answer })
                assertTrue(q.why.isNotBlank())
            }
            assertTrue(b[3].typed && b[4].typed)
            assertNotNull(b[3].answer.toIntOrNull())
            assertTrue(b[4].answer.toInt() in 0..6)
        }
    }

    @Test fun fifthVictorySurvivesRestartMergeAndRematch() {
        val start=Progress(name="Me",boss=Boss(stage=5),sentinel=Boss(run=1),warden=Boss(stage=5),arbiter=Boss(stage=5))
        var p=start.strike("wrong",Opponent.BREAKER)
        assertEquals(1,p.breaker.misses)
        assertEquals(0,p.breaker.stage)
        assertEquals(1000,p.xp)
        repeat(3) {
            val questions=breakerBattle(p.breaker.run)
            assertEquals(5,questions.size)
            for(q in questions) {
                assertTrue(q.lesson in searchModes)
                assertEquals(1,q.options.count { it==q.answer })
                p=restore(export(p.strike(q.answer,Opponent.BREAKER)),lessons)
            }
            assertEquals(1250,p.xp)
            assertEquals(start.boss,p.boss)
            assertEquals(start.sentinel,p.sentinel)
            assertEquals(start.warden,p.warden)
            assertEquals(start.arbiter,p.arbiter)
            assertEquals(p,start.merge(p))
            assertEquals(p,p.merge(start))
            p=p.rematch(Opponent.BREAKER)
            assertEquals(1250,p.xp)
        }
        assertThrows(Exception::class.java){ restore(export(start.copy(breaker=Boss(stage=7))),lessons) }
    }

    @Test fun importsV07BackupWithoutBreakerField() {
        val v07="""{"app":"AlgoForge","version":1,"progress":{"name":"Saurav","completed":["arrays.index"],"boss":{"stage":5},"sentinel":{"stage":5},"warden":{"stage":5},"arbiter":{"stage":5}},"checksum":"6c4a350a77c72efdb7b0a69f1126755476917a2ed624998e7b35bce1cc982fe0"}"""
        assertFalse(v07.contains("breaker"))
        val p=restore(v07,lessons)
        assertEquals(1045,p.xp)
        assertTrue(p.boss.cleared)
        assertTrue(p.sentinel.cleared)
        assertTrue(p.warden.cleared)
        assertTrue(p.arbiter.cleared)
        assertEquals(Boss(),p.breaker)
        assertFalse(p.breaker.cleared)
    }
}
