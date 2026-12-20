package com.algoforge.app

import java.io.File
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class PointerTest {
    val lessons=Json.decodeFromString<List<Lesson>>(File("src/main/assets/arrays.json").readText())
    @Test fun chapterIncludesOriginalPairLesson() {
        assertEquals(10,lessons.count { it.id in pointerModes })
        assertEquals("arrays.pairs:0",lessons.single { it.id=="arrays.pairs" }.tasks.first().id)
    }
    @Test fun rotationsAndStableCompaction() {
        for(n in 0..6) repeat(50) { k ->
            val a=List(n){ kotlin.random.Random.nextInt(-2,3) }
            val split=n-k%n.coerceAtLeast(1)
            fun end(mode:String,nums:List<Int> = a)=pointerTrace("arrays.$mode",nums,k).last()
            assertEquals(a.drop(split)+a.take(split),end("rotate").row)
            assertEquals(a.reversed(),end("flip").row)
            assertEquals(a.filter{it!=0}+a.filter{it==0},end("zeros").row)
            val unique=end("dedup",a.sorted())
            assertEquals(a.distinct().sorted(),unique.row.take(unique.kept!!))
            val removed=end("remove")
            assertEquals(a.filter{it!=k},removed.row.take(removed.kept!!))
            val positives=end("compact")
            assertEquals(a.filter{it>0},positives.row.take(positives.kept!!))
        }
    }
    @Test fun pairScanAgreesWithEnumeration() {
        val a=listOf(-5,-2,0,3,3,9)
        for(target in -10..19) {
            val scan=pointerTrace("arrays.pairs",a,target).last()
            val brute=pointerTrace("arrays.brute",a,target).last()
            assertEquals(brute.found,scan.found)
            assertTrue(scan.checks<=5)
            if(scan.found) {
                assertTrue(scan.i<scan.j)
                assertEquals(target,a[scan.i]+a[scan.j])
            }
        }
        assertFalse(pointerTrace("arrays.pairs",listOf(3),6).last().found)
        assertThrows(IllegalArgumentException::class.java){pointerTrace("arrays.pairs",listOf(5,1),6)}
    }
    @Test fun independentBossProgressAndRewards() {
        val old=Progress(name="Me",boss=Boss(stage=5))
        var p=old.strike("wrong",Opponent.SENTINEL)
        assertEquals(0,p.sentinel.stage)
        assertEquals(1,p.sentinel.misses)
        assertEquals(250,p.xp)
        repeat(2) {
            for(q in sentinelBattle(p.sentinel.run)) {
                assertTrue(q.lesson in pointerModes)
                assertEquals(1,q.options.count{it==q.answer})
                p=restore(export(p.strike(q.answer,Opponent.SENTINEL)),lessons)
                assertEquals(old.boss,p.boss)
            }
            assertEquals(500,p.xp)
            assertEquals(500,p.merge(old).xp)
            assertEquals(500,old.merge(p).xp)
            p=p.rematch(Opponent.SENTINEL)
            assertEquals(0,p.sentinel.stage)
        }
        assertThrows(Exception::class.java){restore(export(old.copy(sentinel=Boss(stage=7))),lessons)}
    }
}
