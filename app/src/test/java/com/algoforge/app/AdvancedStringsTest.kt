package com.algoforge.app

import com.algoforge.app.AdvancedTopic.*
import java.io.File
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class AdvancedStringsTest {
    private fun load(asset: String) =
        Json.decodeFromString<List<Lesson>>(File("src/main/assets/$asset.json").readText())
    private val advanced by lazy { load("advanced_strings") }
    private val lessons by lazy { load("arrays") + load("strings") + advanced }

    @Test fun stableCatalogAndModelChecks() {
        assertEquals(90, lessons.size)
        assertEquals(90, lessons.distinctBy { it.id }.size)
        assertEquals(363, lessons.flatMap { it.tasks }.distinctBy { it.id }.size)
        assertEquals(AdvancedTopic.entries.map { it.id }, advanced.map { it.id })
        assertEquals(34, mentalModels.count { it.chapter != "Linked Lists" && it.chapter != "Advanced Linked Lists" })
        advanced.forEachIndexed { i,l ->
            assertEquals("STRINGS",topic(l))
            assertEquals(i+11,lessonNumber(l,lessons))
            assertEquals(4,l.tasks.size)
            val model = mentalModels.single { it.id == "model.${l.id}" }
            assertEquals("Advanced Strings",model.chapter)
            assertTrue(model.template.contains("def "))
            assertFalse(model.checkPrompt in l.tasks.map { it.prompt })
            for (q in l.tasks) {
                assertTrue(q.id.startsWith(l.id+"."))
                assertTrue(listOf(q.code,q.guide,q.hint,q.prompt,q.why).all { it.isNotBlank() })
                assertNotEquals(q.guide,q.hint)
                assertEquals(3,q.options.distinct().size)
                assertEquals(1,q.options.count { it == q.answer })
            }
        }
    }

    @Test fun v11BackupKeepsStringCursorReviewAndBoss() {
        val json = checkNotNull(javaClass.getResource("/progress-v11.json")).readText()
        val p = restore(json,lessons)
        assertEquals(Boss(),p.phantom)
        assertEquals(295,p.xp)
        assertEquals(2,p.step)
        assertEquals("strings.unique.width",p.cursors[p.current])
        assertEquals(1750274147199L,p.reviews.getValue("strings.slice.last").dueAt)
        assertTrue(p.bard.cleared)
        assertTrue("model.strings.slice" in p.mastery.explained)
        assertEquals(p,restore(export(p),lessons))
    }

    @Test fun progressionStaysInAdvancedAndSchedulesRealCards() {
        var p = Progress(name="Byte").submit(load("strings").first(),true)
        val lesson = advanced.first()
        p = p.submit(lesson,false)
        assertEquals(1,p.missed[lesson.tasks.first().id])
        repeat(4) { p=p.submit(lesson,true) }
        assertEquals(advanced[1],p.recommend(lessons))
        assertEquals(45,p.xp)
        val deck = cards(p,lessons)
        assertEquals(lesson.tasks.map { it.id },deck.map { it.first })
        val key=deck.first().first
        val record=ReviewScheduler().schedule(null,Rating.GOOD,1750000000000,id=key)
        p=p.copy(reviews=mapOf(key to record)).explainModel("model.${lesson.id}")
        assertEquals(p,restore(export(p),lessons))
        repeat(4) { p=p.submit(lesson,true) }
        assertEquals(45,p.xp)
        assertEquals(4,cards(p,lessons).size)
        assertEquals(advanced.first(),Progress(current=load("strings").last().id,
            completed=stringModes.toSet()).recommend(lessons))
    }

    @Test fun phantomHasIndependentRetryResumeRematchAndMerge() {
        val foe=Opponent.PHANTOM
        val base=Progress(name="Byte",bard=Boss(stage=5))
        var p=base.strike("?",foe)
        assertEquals(1,p.phantom.misses)
        assertEquals(250,p.xp)
        val scripts=mutableSetOf<List<String>>()
        repeat(60) { seed ->
            val qs=challenges(foe,seed)
            assertEquals(qs,challenges(foe,seed))
            assertEquals(5,qs.size)
            assertEquals(2,qs.count { it.typed })
            scripts += qs.map { it.code }
            qs.forEachIndexed { i,q ->
                assertTrue(q.lesson in advanced.map { it.id })
                assertEquals(if (q.typed) 1 else 3,q.options.distinct().size)
                assertEquals(1,q.options.count { it==q.answer })
                if (q.typed) assertNotNull(q.answer.toIntOrNull())
                assertEquals(i,p.phantom.stage)
                p=p.strike(q.answer,foe)
                if (i==2) p=restore(export(p),lessons)
                if (seed==0 && i<4) assertEquals(250,p.xp)
            }
            assertEquals(500,p.xp)
            assertEquals(p,p.strike("extra",foe))
            p=p.rematch(foe)
            assertEquals(500,p.xp)
        }
        assertTrue(scripts.size>10)
        val newer=Progress(name="Other",phantom=p.phantom)
        assertEquals(500,base.merge(newer).xp)
        assertEquals(500,newer.merge(base).xp)
        for (invalid in listOf(Boss(stage=6),Boss(run=-1),Boss(misses=-1))) {
            assertThrows(Exception::class.java) { restore(export(base.copy(phantom=invalid)),lessons) }
        }
    }

    private fun run(topic:AdvancedTopic,s:String,p:String="",k:Int=2) =
        advancedTrace(topic,AdvancedInput(s,p,k))

    @Test fun prefixZAndPeriodAgreeWithDirectComparison() {
        for (s in words(8)) {
            val borders=s.indices.map { i ->
                val prefix=s.take(i+1)
                (i downTo 0).first { prefix.take(it)==prefix.takeLast(it) }
            }
            val z=s.indices.map { i -> if(i==0) 0 else s.commonPrefixWith(s.drop(i)).length }
            val unit=(1..s.length/2).firstOrNull { s.length%it==0 && s.take(it).repeat(s.length/it)==s } ?: 0
            assertEquals(borders,run(BORDERS,s).steps.last().table)
            assertEquals(z,run(Z,s).steps.last().table)
            assertEquals(unit,run(PERIOD,s).answer)
        }
    }

    @Test fun overlappingSearchAndHashVerification() {
        for (s in words(6)+listOf("baad","a#a#a","  a a","AaAa")) {
            for (p in words(3).drop(1)+listOf("ad","#a"," a","Aa")) {
                val hits=s.indices.filter { s.startsWith(p,it) }
                for (topic in listOf(KMP,Z_MATCH,RABIN)) {
                    val trace=run(topic,s,p)
                    assertEquals("$topic $s $p",hits,trace.hits)
                    assertEquals(hits.size,trace.answer)
                }
            }
        }
        val collision=run(RABIN,"baad","ad")
        assertTrue(collision.steps.any { it.title.contains("collision",ignoreCase=true) })
        assertEquals(listOf(2),collision.hits)
        assertTrue(run(KMP,"abababac","ababac").steps.any { it.title.contains("fallback",true) })
    }

    @Test fun rollingUpdatesMatchFreshEvaluation() {
        for (s in words(6)+listOf(" A#z1","baad")) {
            for (k in 1..5) {
                val direct=s.windowed(k).map { word -> word.fold(0) { h,c -> (3*h+c.code)%11 } }
                assertEquals(direct,run(ROLL,s,k=k).hashes)
            }
        }
    }

    @Test fun threeWindowRulesMatchEnumeration() {
        repeat(240) { seed ->
            val rng=Random(seed)
            fun text(n:Int) = List(n) { "abC".random(rng) }.joinToString("")
            val s=text(seed%11)
            val pattern=text(1+seed%4)
            val parts=s.indices.flatMap { i -> (i+1..s.length).map { j -> s.substring(i,j) } }
            val need=pattern.groupingBy { it }.eachCount()
            val best=parts.filter { w -> need.all { (c,n) -> w.count { it==c }>=n } }.minByOrNull { it.length }
            val cover=run(COVER,s,pattern)
            assertEquals(best.orEmpty().length,cover.answer)
            assertEquals(best.orEmpty(),s.slice(cover.best))
            for (k in 0..4) {
                assertEquals(parts.count { it.toSet().size==k },run(EXACT,s,k=k).answer)
                val longest=parts.filter { w -> w.length-w.groupingBy { it }.eachCount().values.max()<=k }
                    .maxOfOrNull { it.length } ?: 0
                assertEquals(longest,run(REPLACE,s,k=k).answer)
            }
        }
    }

    @Test fun tracesHaveSafeFramesAndDifferentExamples() {
        for (topic in AdvancedTopic.entries) {
            assertNotEquals(topic.sample,topic.trap)
            for (input in listOf(topic.sample,topic.trap,topic.sample.copy(text=""))) {
                val trace=advancedTrace(topic,input)
                assertTrue(trace.steps.isNotEmpty())
                assertTrue(trace.summary.isNotBlank())
                assertTrue(trace.question.isNotBlank())
                for (f in trace.steps) {
                    assertTrue(f.active.all { it in trace.tape.indices })
                    assertTrue(f.cursor==null || f.cursor in trace.tape.indices)
                    assertTrue(f.title.isNotBlank() && f.note.isNotBlank())
                }
            }
            if (topic.sample.pattern.isNotEmpty()) {
                assertThrows(IllegalArgumentException::class.java) {
                    advancedTrace(topic,topic.sample.copy(pattern=""))
                }
            }
        }
    }

    @Test fun openingFightRequiresDifferentNumericAnswers() {
        val qs=challenges(Opponent.PHANTOM,0)
        val numbers=qs.mapNotNull { it.answer.toIntOrNull() }
        assertEquals(4,numbers.size)
        assertEquals(4,numbers.distinct().size)
    }

    @Test fun predictionChoicesAndPythonExamplesUseTheEditedInputs() {
        val edited=AdvancedInput("a'\\b","'b",3)
        for (topic in AdvancedTopic.entries) {
            for (input in listOf(topic.sample,topic.trap,edited)) {
                val trace=advancedTrace(topic,input)
                val options=trace.predictions()
                assertEquals(options,trace.predictions())
                assertTrue(options.all { it>=0 })
                assertEquals(3,options.distinct().size)
                assertTrue(trace.answer in options)
                val source=pythonExample(topic,input)
                assertTrue(source.startsWith(advancedModels.first { it.id=="model.${topic.id}" }.template))
                val call=source.lines().last()
                assertTrue(call.startsWith("print("))
                if (input==edited) {
                    assertTrue(call.contains("a\\'\\\\b"))
                    if (topic.usesPattern) assertTrue(call.contains("\\'b"))
                    if (topic.parameter!=null) assertTrue(call.contains(", 3"))
                }
            }
        }
    }

    @Test fun comparisonsKeepAllStartsAndExplainFalseHits() {
        for ((text,pattern) in listOf("baad" to "ad", "aaaaa" to "aaa", "" to "a", "abc" to "def")) {
            val data = compareSearches(AdvancedInput(text,pattern))
            val expected = text.indices.filter { text.startsWith(pattern,it) }
            assertEquals(listOf(KMP,Z_MATCH,RABIN),data.map { it.topic })
            assertTrue(data.all { it.starts == expected && it.detail.isNotBlank() })
            if (text=="baad") {
                assertTrue(data.last().detail.contains("[0, 2]"))
                assertTrue(data.last().detail.contains("1 rejected"))
                assertTrue(data[1].detail.contains("[5]"))
            }
        }
    }

    @Test fun defaultResultsAreConsistentWithLessons() {
        val expected = listOf(1,3,3,3,2,1,1,3,6,4)
        assertEquals(expected,AdvancedTopic.entries.map { advancedTrace(it,it.sample).answer })
        assertEquals(listOf(0,2,4),advancedTrace(KMP,KMP.sample).hits)
        assertEquals(listOf(1,3),advancedTrace(Z_MATCH,Z_MATCH.sample).hits)
        assertEquals(listOf(2),advancedTrace(RABIN,RABIN.sample).hits)
    }

    @Test fun twoPracticeRoundsCoverAllTenPatternsWithoutRepeats() {
        repeat(20) { seed ->
            val first = patternSprint(seed*2)
            val second = patternSprint(seed*2+1)
            assertEquals(5,first.size)
            assertEquals(5,second.size)
            assertEquals(first,patternSprint(seed*2))
            assertEquals(AdvancedTopic.entries.toSet(),(first+second).map { it.topic }.toSet())
            for (q in first+second) {
                assertTrue(q.prompt.isNotBlank() && q.reason.isNotBlank())
                assertEquals(3,q.choices.distinct().size)
                assertEquals(1,q.choices.count { it==q.topic })
            }
        }
    }

    // Supply the exact examples shown to learners to tools/check_string_examples.py.
    @Test fun exportPythonCasesForIndependentValidation() {
        val folder=File("build/advanced-examples").apply { mkdirs() }
        val quoted=AdvancedInput("a'\\a'#","'\\",2)
        for (topic in AdvancedTopic.entries) {
            listOf(topic.sample,topic.trap,quoted).forEachIndexed { i,input ->
                val trace=advancedTrace(topic,input)
                val expected=when(topic) {
                    BORDERS, Z -> trace.steps.last().table.toString()
                    KMP, Z_MATCH, RABIN -> trace.hits.toString()
                    COVER -> Json.encodeToString(input.text.slice(trace.best))
                    ROLL -> trace.hashes.toString()
                    else -> trace.answer.toString()
                }
                val source=pythonExample(topic,input)
                assertTrue(source.lines().last().startsWith("print("))
                val stem="${topic.name}$i"
                File(folder,"$stem.py").writeText(source)
                File(folder,"$stem.expected").writeText(expected)
            }
        }
    }

    private fun words(max:Int) = (0..max).flatMap { n ->
        (0 until (1 shl n)).map { bits ->
            (0 until n).joinToString("") { if (bits and (1 shl it)==0) "a" else "b" }
        }
    }
}
