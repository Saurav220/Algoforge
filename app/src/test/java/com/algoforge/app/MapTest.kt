package com.algoforge.app

import java.io.File
import kotlin.random.Random
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class MapTest {
    private val lessons=Json.decodeFromString<List<Lesson>>(File("src/main/assets/arrays.json").readText())

    private fun bruteLongestAtMost(a:List<Int>,limit:Int):Int {
        var best=0
        for(l in a.indices) {
            var total=0
            for(r in l until a.size) {
                total+=a[r]
                if(total<=limit) best=maxOf(best,r-l+1)
            }
        }
        return best
    }

    private fun bruteLongestDistinct(a:List<Int>):Int {
        var best=0
        for(l in a.indices) {
            val seen=mutableSetOf<Int>()
            for(r in l until a.size) {
                if(!seen.add(a[r])) break
                best=maxOf(best,r-l+1)
            }
        }
        return best
    }

    private fun bruteCountSum(a:List<Int>,k:Int):Int {
        var hits=0
        for(l in a.indices) {
            var total=0
            for(r in l until a.size) {
                total+=a[r]
                if(total==k) hits++
            }
        }
        return hits
    }

    @Test fun mapLessonsAndDrills() {
        assertEquals(10,lessons.count { it.id in mapModes })
        assertEquals(3,mapDrills.map { it.answer }.distinct().size)
        assertTrue(mapDrills.all { it.reason.isNotBlank() })
    }

    @Test fun hashSetAndFreqMatchExactCounts() {
        assertEquals(listOf(1,3),hashSetTrace(listOf(4,2,7,2,9)).last().found)
        assertTrue(hashSetTrace(listOf(1,2,3)).last().found.isEmpty())
        assertTrue(hashSetTrace(emptyList()).last().found.isEmpty())
        assertTrue(linearDuplicateChecks(listOf(4,2,7,2,9))>=hashDuplicateChecks(listOf(4,2,7,2,9)))
        assertEquals(mapOf(4 to 3,2 to 1,1 to 1),freqTrace(listOf(4,2,4,1,4)).last().seen)
    }

    @Test fun complementMatchesBruteForceWithoutSelfPairing() {
        assertTrue(complementTrace(listOf(3,5,2),6,false).last().found.isEmpty())
        assertTrue(complementTrace(listOf(3,5,2),6,true).last().found.isEmpty())
        assertEquals(listOf(0,2),complementTrace(listOf(3,5,3),6,false).last().found)
        assertEquals(listOf(0,2),complementTrace(listOf(3,5,3),6,true).last().found)
        val a=listOf(-4,7,2,9,-2)
        for(target in -8..18) {
            val hash=complementTrace(a,target,false).last()
            val brute=complementTrace(a,target,true).last()
            assertEquals(brute.found.isNotEmpty(),hash.found.isNotEmpty())
            assertTrue(hash.checks<=a.size)
            assertTrue(brute.checks<=a.size*(a.size-1)/2)
            if(hash.found.isNotEmpty()) {
                assertEquals(2,hash.found.size)
                assertTrue(hash.found[0]<hash.found[1])
                assertEquals(target,a[hash.found[0]]+a[hash.found[1]])
            }
        }
    }

    @Test fun groupingAndSlidingWindowsMatchBruteForce() {
        assertEquals(mapOf(0 to listOf(3,6),2 to listOf(-1,5,2)),groupBuckets(listOf(3,-1,5,2,6),3))
        assertThrows(IllegalArgumentException::class.java){ groupBuckets(listOf(1,2),1) }
        val sample=listOf(2,1,4,2,1)
        for(limit in 0..12) {
            assertEquals(bruteLongestAtMost(sample,limit),growWindowTrace(sample,limit).last().best)
        }
        assertEquals(0,growWindowTrace(listOf(5,5),3).last().best)
        assertEquals(3,growWindowTrace(listOf(0,0,0),0).last().best)
        assertThrows(IllegalArgumentException::class.java){ growWindowTrace(listOf(2,-1,3),4) }
        assertEquals(4,longestDistinct(listOf(2,5,2,3,4)))
        assertEquals(4,distinctWindowTrace(listOf(2,5,2,3,4)).last().best)
        val rng=Random(42)
        repeat(50) {
            val a=List(rng.nextInt(0,8)){ rng.nextInt(1,6) }
            val expected=bruteLongestDistinct(a)
            assertEquals(expected,longestDistinct(a))
            assertEquals(expected,distinctWindowTrace(a).last().best)
        }
    }

    @Test fun windowTrapShowsFailureWhilePrefixHashIsExact() {
        val trap=listOf(4,2,-3,2)
        assertEquals(0,naivePositiveWindowTrace(trap,5).last().hits)
        assertEquals(1,countSubarraysWithSum(trap,5))
        assertEquals(1,prefixHashTrace(trap,5,true).last().hits)
        val seedCase=listOf(3,2,-1,4)
        assertEquals(2,prefixHashTrace(seedCase,5,true).last().hits)
        assertEquals(1,prefixHashTrace(seedCase,5,false).last().hits)
        val rng=Random(77)
        repeat(50) {
            val a=List(rng.nextInt(0,7)){ rng.nextInt(-4,5) }
            for(k in -5..5) {
                assertEquals(bruteCountSum(a,k),countSubarraysWithSum(a,k))
            }
        }
    }

    @Test fun generatedArbiterBattlesAreDeterministicAndUnambiguous() {
        repeat(50) { seed ->
            val b=arbiterBattle(seed)
            assertEquals(5,b.size)
            assertEquals(b,arbiterBattle(seed))
            b.forEach { q ->
                assertTrue(q.lesson in mapModes)
                assertEquals(q.options.size,q.options.distinct().size)
                assertEquals(1,q.options.count { it==q.answer })
                assertTrue(q.why.isNotBlank())
            }
            assertTrue(b[3].typed && b[4].typed)
            assertTrue(b[3].answer.toInt() in 1..5 && b[4].answer.toInt()>=0)
        }
    }

    @Test fun fourthVictorySurvivesRestartMergeAndRematch() {
        val start=Progress(name="Me",boss=Boss(stage=5),sentinel=Boss(run=1),warden=Boss(stage=5))
        var p=start.strike("wrong",Opponent.ARBITER)
        assertEquals(1,p.arbiter.misses)
        assertEquals(0,p.arbiter.stage)
        assertEquals(750,p.xp)
        repeat(3) {
            val questions=arbiterBattle(p.arbiter.run)
            assertEquals(5,questions.size)
            for(q in questions) {
                assertTrue(q.lesson in mapModes)
                assertEquals(1,q.options.count { it==q.answer })
                p=restore(export(p.strike(q.answer,Opponent.ARBITER)),lessons)
            }
            assertEquals(1000,p.xp)
            assertEquals(start.boss,p.boss)
            assertEquals(start.sentinel,p.sentinel)
            assertEquals(start.warden,p.warden)
            assertEquals(p,start.merge(p))
            assertEquals(p,p.merge(start))
            p=p.rematch(Opponent.ARBITER)
            assertEquals(1000,p.xp)
        }
        assertThrows(Exception::class.java){ restore(export(start.copy(arbiter=Boss(stage=8))),lessons) }
    }

    @Test fun importsV06BackupWithoutArbiterField() {
        val v06="""{"app":"AlgoForge","version":1,"progress":{"name":"Saurav","completed":["arrays.index"],"boss":{"stage":5},"sentinel":{"stage":5},"warden":{"stage":5}},"checksum":"4472fc67dcb9d904808e81c9ce8dfa3fd14209498600d50a401b013131a7986a"}"""
        assertFalse(v06.contains("arbiter"))
        val p=restore(v06,lessons)
        assertEquals(795,p.xp)
        assertTrue(p.boss.cleared)
        assertTrue(p.sentinel.cleared)
        assertTrue(p.warden.cleared)
        assertEquals(Boss(),p.arbiter)
        assertFalse(p.arbiter.cleared)
    }
}
