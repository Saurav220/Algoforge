package com.algoforge.app

import java.io.File
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class StringTrackTest {
    private fun load(name:String) = Json.decodeFromString<List<Lesson>>(File("src/main/assets/$name.json").readText())
    private val all = load("arrays") + load("strings")

    @Test fun courseAndCards() {
        assertEquals(stringModes,load("strings").map { it.id })
        assertEquals(80,all.distinctBy { it.id }.size)
        assertEquals(323,all.flatMap { it.tasks }.distinctBy { it.id }.size)
        load("strings").forEach { l ->
            assertEquals(4,l.tasks.size)
            l.tasks.forEach { q ->
                assertTrue(q.id.startsWith(l.id+"."))
                assertEquals(3,q.options.distinct().size)
                assertTrue(q.answer in q.options)
                assertTrue(listOf(q.hint,q.why,q.code,q.guide,q.prompt).all { it.isNotBlank() })
            }
        }
        assertEquals(10,mentalModels.count { it.chapter=="Strings" })
    }

    @Test fun tracesMatchBruteForce() {
        repeat(100) { seed ->
            val rng=kotlin.random.Random(seed)
            val s=List(seed%9) { "abc".random(rng) }.joinToString("")
            val parts=s.indices.flatMap { i -> (i+1..s.length).map { s.substring(i,it) } }
            val longest=parts.filter { it.toSet().size==it.length }.maxOfOrNull { it.length } ?: 0
            assertEquals(longest.toString(),stringTrace("strings.unique",s,"ab").last().result)
            assertEquals(s.windowed(2).count { it.toSet()==setOf('a','b') }.toString(),stringTrace("strings.matches",s,"ab").last().result)
            assertEquals((s==s.reversed()).toString(),stringTrace("strings.mirror",s,"ab").last().result)
            stringModes.forEach { id -> stringTrace(id,s,"ab").forEach { frame ->
                assertTrue(frame.active.all { it in s.indices })
            } }
        }
    }

    @Test fun bardProgressAndUpgrade() {
        val old=Progress(name="Byte",sovereign=Boss(stage=5))
        var p=restore(export(old),all)
        assertEquals(old,p)
        val foe=Opponent.BARD
        p=p.strike("?",foe)
        assertEquals(1,p.bard.misses)
        repeat(30) { run ->
            val stages=challenges(foe,run)
            assertEquals(5,stages.size)
            stages.forEach { q ->
                assertTrue(q.lesson in stringModes)
                p=p.strike(q.answer,foe)
            }
            assertEquals(500,p.xp)
            p=p.rematch(foe)
        }
        assertEquals(p,restore(export(p),all))
        assertThrows(Exception::class.java) { restore(export(p.copy(bard=Boss(stage=6))),all) }
    }
    @Test fun continueWithinTrackAndMerge() {
        val array = all.first()
        val first = load("strings").first()
        var p = Progress(name="Byte").submit(array,true)
        repeat(4) { p=p.submit(first,true) }
        assertEquals("strings.build",p.recommend(all).id)
        assertEquals(4,cards(p,all).size)
        assertEquals(45,p.xp)
        assertEquals(p,restore(export(p),all))
        assertEquals(array,p.copy(current=array.id).recommend(all))
        val both=p.merge(Progress(name="Byte",bard=Boss(stage=5)))
        assertEquals(295,both.xp)
        assertEquals(1,both.positions[array.id])
    }

    @Test fun edgeCases() {
        fun result(mode:String,s:String,t:String="") = stringTrace("strings.$mode",s,t).last().result
        assertEquals("lan",result("slice","planet"))
        assertEquals("",result("slice",""))
        assertEquals("AB",result("build","aB"))
        assertEquals("a7",result("clean","!A_7"))
        assertEquals("1",result("counts","swiss"))
        assertEquals("-1",result("counts","aabb"))
        assertEquals("false",result("anagram","abb","aab"))
        assertEquals("true",result("anagram","eat","tea"))
        assertEquals("true",result("subseq","anything",""))
        assertEquals("false",result("subseq","abc","cc"))
        assertEquals("a2b1a2",result("runs","aabaa"))
        assertEquals("3",result("matches","aaaa","aa"))
    }

}
