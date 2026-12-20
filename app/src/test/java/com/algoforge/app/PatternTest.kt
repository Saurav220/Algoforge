package com.algoforge.app

import java.io.File
import kotlin.random.Random
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class PatternTest {
    private val lessons=Json.decodeFromString<List<Lesson>>(File("src/main/assets/arrays.json").readText())

    @Test fun patternLessonsAndDrills() {
        assertEquals(10,lessons.count { it.id in patternModes })
        assertEquals(4,patternDrills.map { it.answer }.distinct().size)
        assertTrue(patternDrills.all { it.reason.isNotBlank() })
    }

    @Test fun dutchFlagSortsZeroOneTwoInSinglePass() {
        assertEquals(listOf(0,0,1,1,2,2),dutchFlagTrace(listOf(2,0,2,1,1,0)).last().row)
        val rng=Random(17)
        repeat(50) {
            val a=List(rng.nextInt(0,9)){ rng.nextInt(0,3) }
            assertEquals(a.sorted(),dutchFlagTrace(a).last().row)
        }
        assertThrows(IllegalArgumentException::class.java){ dutchFlagTrace(listOf(0,3,1)) }
    }

    @Test fun cyclicPlacementAndMissingFindHomeAndDuplicate() {
        assertEquals(listOf(1,2,3,4,5),cyclicTrace(listOf(3,1,5,4,2)).last().row)
        assertEquals(listOf(1,2,3,4,3),cyclicTrace(listOf(3,1,3,4,2)).last().row)
        assertEquals(5 to 3,findMissingAndDuplicate(listOf(3,1,3,4,2)))
        assertNull(findMissingAndDuplicate(listOf(1,2,3,4)))
        assertThrows(IllegalArgumentException::class.java){ cyclicTrace(listOf(0,2)) }
    }

    @Test fun intervalsMergeAndGreedyEndBeatsStart() {
        assertEquals(
            listOf(Interval(1,6),Interval(8,12)),
            mergeIntervals(listOf(Interval(8,10),Interval(1,3),Interval(2,6),Interval(9,12)))
        )
        assertEquals(
            listOf(Interval(1,6)),
            mergeIntervals(listOf(Interval(1,6),Interval(2,4)))
        )
        assertEquals(
            listOf(Interval(1,6),Interval(8,12)),
            mergeIntervalsTrace(listOf(Interval(1,3),Interval(2,6),Interval(8,10),Interval(9,12))).last().merged
        )
        val trap=listOf(Interval(1,10),Interval(2,3),Interval(4,5),Interval(6,7))
        assertEquals(3,greedyMaxNonOverlapping(trap,byEnd=true).size)
        assertEquals(1,greedyMaxNonOverlapping(trap,byEnd=false).size)
    }

    @Test fun diffArrayMatchesBruteForceRangeUpdates() {
        val updates=listOf(RangeUpdate(1,3,2),RangeUpdate(2,4,3),RangeUpdate(0,2,-1))
        assertEquals(listOf(-1,1,4,5,3),applyDiff(5,updates))
        assertEquals(listOf(-1,1,4,5,3),diffTrace(5,updates).last().values)
        val rng=Random(51)
        repeat(30) {
            val n=6
            val us=List(rng.nextInt(1,6)) {
                val l=rng.nextInt(0,n)
                val r=rng.nextInt(l,n)
                RangeUpdate(l,r,rng.nextInt(-5,6))
            }
            val brute=MutableList(n){ 0 }
            for(u in us) for(i in u.l..u.r) brute[i]+=u.delta
            assertEquals(brute,applyDiff(n,us))
        }
        assertThrows(IllegalArgumentException::class.java){ applyDiff(4,listOf(RangeUpdate(3,1,2))) }
    }

    @Test fun matrixNeighboursSpiralAndRotate90() {
        val g=listOf(listOf(1,2,3),listOf(4,5,6),listOf(7,8,9))
        assertEquals(listOf(1 to 0,0 to 1),matrixNeighbours(3,3,0,0))
        assertEquals(4,matrixNeighbours(3,3,1,1).size)
        assertEquals(listOf(1,2,3,6,9,8,7,4,5),spiralOrder(g))
        assertEquals(listOf(1,2,3,4,8,7,6,5),spiralOrder(listOf(listOf(1,2,3,4),listOf(5,6,7,8))))
        assertEquals(listOf(listOf(7,4,1),listOf(8,5,2),listOf(9,6,3)),rotate90CW(g))
        var rot=g
        repeat(4){ rot=rotate90CW(rot) }
        assertEquals(g,rot)
    }

    @Test fun xorAndBoyerMooreFindUniqueAndMajority() {
        assertEquals(4,xorUnique(listOf(4,1,2,1,2)))
        assertEquals(4,xorTrace(listOf(4,1,2,1,2)).last().acc)
        assertEquals(2,majorityVote(listOf(2,2,1,1,2)))
        assertEquals(3,majorityTrace(listOf(3,1,3,2,3)).last().candidate)
    }

    @Test fun generatedSovereignBattlesAreDeterministicAndUnambiguous() {
        repeat(50) { seed ->
            val b=sovereignBattle(seed)
            assertEquals(5,b.size)
            assertEquals(b,sovereignBattle(seed))
            b.forEach { q ->
                assertTrue(q.lesson in patternModes)
                assertEquals(q.options.size,q.options.distinct().size)
                assertEquals(1,q.options.count { it==q.answer })
                assertTrue(q.why.isNotBlank())
            }
            assertTrue(b[3].typed && b[4].typed)
            assertNotNull(b[3].answer.toIntOrNull())
            assertNotNull(b[4].answer.toIntOrNull())
        }
    }

    @Test fun sixthVictorySurvivesRestartMergeRematchAndV08Backup() {
        val start=Progress(
            name="Me",
            boss=Boss(stage=5),
            sentinel=Boss(run=1),
            warden=Boss(stage=5),
            arbiter=Boss(stage=5),
            breaker=Boss(stage=5)
        )
        var p=start.strike("wrong",Opponent.SOVEREIGN)
        assertEquals(1,p.sovereign.misses)
        assertEquals(0,p.sovereign.stage)
        assertEquals(1250,p.xp)
        repeat(3) {
            val questions=sovereignBattle(p.sovereign.run)
            assertEquals(5,questions.size)
            for(q in questions) {
                assertTrue(q.lesson in patternModes)
                assertEquals(1,q.options.count { it==q.answer })
                p=restore(export(p.strike(q.answer,Opponent.SOVEREIGN)),lessons)
            }
            assertEquals(1500,p.xp)
            assertEquals(start.boss,p.boss)
            assertEquals(start.sentinel,p.sentinel)
            assertEquals(start.warden,p.warden)
            assertEquals(start.arbiter,p.arbiter)
            assertEquals(start.breaker,p.breaker)
            assertEquals(p,start.merge(p))
            assertEquals(p,p.merge(start))
            p=p.rematch(Opponent.SOVEREIGN)
            assertEquals(1500,p.xp)
        }
        assertThrows(Exception::class.java){ restore(export(start.copy(sovereign=Boss(stage=8))),lessons) }

        val v08="""{"app":"AlgoForge","version":1,"progress":{"name":"Saurav","completed":["arrays.index"],"boss":{"stage":5},"sentinel":{"stage":5},"warden":{"stage":5},"arbiter":{"stage":5},"breaker":{"stage":5}},"checksum":"1a5100664475b3145f5a48d3902ad30d5f5aa6c83de9acd03be2b5c039fd76d7"}"""
        assertFalse(v08.contains("sovereign"))
        val loaded=restore(v08,lessons)
        assertEquals(1295,loaded.xp)
        assertTrue(loaded.boss.cleared)
        assertTrue(loaded.sentinel.cleared)
        assertTrue(loaded.warden.cleared)
        assertTrue(loaded.arbiter.cleared)
        assertTrue(loaded.breaker.cleared)
        assertEquals(Boss(),loaded.sovereign)
        assertFalse(loaded.sovereign.cleared)
    }
}
