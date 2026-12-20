package com.algoforge.app

import com.algoforge.app.LinkTopic.*
import java.io.File
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class LinkTraceTest {
    @Test fun diagramKeepsEveryObjectVisibleOnceEvenForLoopsOrSharedTails() {
        for (topic in LinkTopic.entries) for (input in listOf(topic.sample,topic.trap)) {
            val t = linkTrace(topic,input)
            for (frame in t.steps) for (capacity in 1..5) {
                val paths = frame.rows(capacity)
                assertEquals(frame.next.keys.sorted(),paths.flatten().sorted())
                for (path in paths) {
                    assertTrue(path.size in 1..capacity)
                    path.zipWithNext().forEach { (a,b) -> assertEquals(b,frame.next[a]) }
                }
            }
        }
        val shared = trace(INTERSECTION,listOf(4,6,9),k=1,second=listOf(3)).steps.first()
        assertEquals(listOf(listOf(0,1,2),listOf(3)),shared.rows(5))
        assertEquals(1,shared.next[3])
        val reversed = linkTrace(REVERSE,REVERSE.sample).steps.last()
        assertEquals(listOf(listOf(3,2,1,0)),reversed.rows(5))
    }

    @Test fun defaultIntersectionShowsBothSwitchesBeforeTheFirstSharedNode() {
        val t = linkTrace(INTERSECTION,INTERSECTION.sample)
        val frames = t.steps
        assertTrue(frames.zipWithNext().any { (before,after) ->
            before.pointers["p"]==null && after.pointers["p"]==before.pointers["b"]
        })
        assertTrue(frames.zipWithNext().any { (before,after) ->
            before.pointers["q"]==null && after.pointers["q"]==before.pointers["a"]
        })
        assertEquals(1,t.answer)
        assertEquals(6,t.values[t.answer!!])
        assertEquals(t.answer,frames.last().pointers["p"])
        assertEquals(t.answer,frames.last().pointers["q"])
    }

    private fun trace(t: LinkTopic, values: List<Int>, k: Int = 0, value: Int = 0, second: List<Int> = emptyList()) =
        linkTrace(t,LinkInput(values,second,k,value))

    // Walk from the returned node, rejecting a cycle or invalid edge in a list result.
    private fun chain(trace: LinkTrace): List<Int> {
        val order = mutableListOf<Int>()
        var node = trace.answer
        while (node!=null) {
            require(node in trace.values.indices && node !in order)
            order += node
            node = trace.steps.last().next.getValue(node)
        }
        return order
    }

    @Test fun realLessonIdsMatchTheLabsAndEveryPracticeTarget() {
        val lessons = Json.decodeFromString<List<Lesson>>(File("src/main/assets/linked_lists.json").readText())
        assertEquals(lessons.map { it.id },LinkTopic.entries.map { it.id })
        assertEquals(lessons.map { "model."+it.id },linkModels.map { it.id })
        repeat(24) { block ->
            val first = linkSprint(2*block)
            val second = linkSprint(2*block+1)
            assertEquals(first,linkSprint(2*block))
            assertEquals(5,first.size)
            assertEquals(5,second.size)
            assertEquals(LinkTopic.entries.toSet(),(first+second).map { it.topic }.toSet())
            for (q in first+second) {
                assertTrue(q.reason.isNotBlank() && q.prompt.isNotBlank())
                assertEquals(3,q.choices.distinct().size)
                assertEquals(1,q.choices.count { it==q.topic })
            }
        }
    }

    @Test fun reversalSavesTheSuffixBeforeRewiringAndNeverMutatesPastSteps() {
        val t = trace(REVERSE,listOf(4,4,9))
        assertEquals(listOf(2,1,0),chain(t))
        val firstFlip = t.steps.indexOfFirst { it.next[0]==null }
        assertTrue(firstFlip>0)
        val before = t.steps[firstFlip-1]
        assertEquals(1,before.pointers["nxt"])
        assertEquals(1,before.next[0])
        assertNull(t.steps[firstFlip].next[0])
        assertEquals(2,t.steps[firstFlip].next[1])
        assertEquals("A.next",t.steps[firstFlip].move!!.name)
        assertNull(t.steps[firstFlip].move!!.target)
        assertEquals(listOf(0,1,2),t.steps.mapNotNull { s ->
            s.move?.name?.takeIf { it.endsWith(".next") }?.let { it.first()-'A' }
        })
    }

    @Test fun nodeIdentityAndFirstMatchSurviveDuplicateValues() {
        val a = listOf(7,7,7,7)
        assertEquals(2,trace(NODES,a,k=2).answer)
        assertNull(trace(NODES,a,k=4).answer)
        assertEquals(0,trace(SEARCH,a,value=7).answer)
        assertEquals(listOf(1,2,3),chain(trace(DELETE,a,value=7)))
        assertEquals(listOf(0,1,2,3),chain(trace(DELETE,a,value=8)))
        assertEquals(2,trace(MIDDLE,a).answer)
        assertNull(trace(INTERSECTION,a,k=-1,second=a).answer)
        assertEquals(1,trace(INTERSECTION,a,k=1,second=listOf(7)).answer)
    }

    @Test fun editsMatchIndependentArrayOperationsForEveryRankAndGap() {
        for (n in 0..7) repeat(10) { seed ->
            val rng = Random(n*100+seed)
            val xs = List(n) { rng.nextInt(-2,3) }
            val ids = xs.indices.toList()
            assertEquals(ids.asReversed(),chain(trace(REVERSE,xs)))
            assertEquals(ids.getOrNull(n/2),trace(MIDDLE,xs).answer)
            for (i in 0..n) {
                assertEquals(ids.getOrNull(i),trace(NODES,xs,k=i).answer)
                val inserted = trace(INSERT,xs,k=i,value=-4)
                assertEquals(ids.take(i)+n+ids.drop(i),chain(inserted))
                assertEquals(-4,inserted.values.last())
            }
            for (k in 1..n) {
                assertEquals(ids.filter { it!=n-k },chain(trace(NTH,xs,k=k)))
            }
            for (v in -3..3) {
                val first = ids.firstOrNull { xs[it]==v }
                assertEquals(first,trace(SEARCH,xs,value=v).answer)
                assertEquals(ids.filter { it!=first },chain(trace(DELETE,xs,value=v)))
            }
        }
    }

    @Test fun floydReturnsEntryRatherThanFirstMeetingEvenOnSelfLoops() {
        for (n in 0..8) for (k in -1 until n) {
            val t = trace(CYCLE,List(n) { 7 },k=k)
            assertEquals(k.takeIf { it>=0 },t.answer)
            assertTrue(t.steps.size<=3*n+5)
            if (n>0) assertEquals(t.answer,t.steps.first().next[n-1])
        }
        val example = trace(CYCLE,listOf(5,5,5,5),k=1)
        assertTrue(example.steps.any { it.pointers["slow"]==3 && it.pointers["fast"]==3 })
        assertEquals(1,example.answer)
    }

    @Test fun switchingTerminatesWithUnequalLengthsSharedHeadsOrNoCommonTail() {
        for (n in 0..5) for (m in 0..4) for (k in -1 until n) {
            val t = trace(INTERSECTION,List(n) { 3 },k=k,second=List(m) { 3 })
            assertEquals(k.takeIf { it>=0 },t.answer)
            assertEquals(n+m,t.values.size)
            assertTrue(t.steps.size<=2*n+m+5)
            if (m>0) assertEquals(t.answer,t.steps.first().next[n+m-1])
        }
    }

    @Test fun mergeReusesEveryOriginalNodeInStableLeftFirstOrder() {
        for (n in 0..5) for (m in 0..5) repeat(12) { seed ->
            val rng = Random(seed)
            fun row(len: Int) = List(len) { rng.nextInt(-2,3) }.sorted()
            val a = row(n)
            val b = row(m)
            val t = trace(MERGE,a,second=b)
            assertEquals((a+b).indices.sortedBy { (a+b)[it] },chain(t))
        }
    }

    @Test fun labEditorNeverTracesInvalidPositionsOrSilentlySorts() {
        assertEquals(emptyList<Int>(),parseNodes("  "))
        assertEquals(listOf(1,-2,0),parseNodes(" 1, -2, 0 "))
        for (bad in listOf("1,,2","x","1,","1.5","-100","100","1,2,3,4,5,6,7,8,9")) {
            assertNull(bad,parseNodes(bad))
        }
        val a = LinkInput(listOf(1,2))
        for ((topic,input) in listOf(
            NTH to a, NTH to a.copy(k=3), NTH to LinkInput(emptyList(),k=1),
            NODES to a.copy(k=-1), INSERT to a.copy(k=3), CYCLE to a.copy(k=2),
            INTERSECTION to a.copy(k=-2), MERGE to a.copy(values=listOf(2,1)),
            MERGE to a.copy(other=listOf(2,1))
        )) {
            assertNotNull(topic.issue(input))
            assertThrows(IllegalArgumentException::class.java) { linkTrace(topic,input) }
        }
    }

    @Test fun eachPredictionMatchesTheActualNextSnapshotAndHasSafeDestinations() {
        for (topic in LinkTopic.entries) {
            assertNotEquals(topic.sample,topic.trap)
            assertTrue(linkTrace(topic,topic.sample).steps.any { it.move!=null })
            for (input in listOf(topic.sample,topic.trap)) {
                val t = linkTrace(topic,input)
                assertTrue(t.steps.size>=2)
                assertNull(t.steps.first().move)
                for (s in t.steps) {
                    assertTrue(s.note.isNotBlank() && s.code.isNotBlank())
                    assertTrue(s.next.keys.containsAll(t.values.indices.toList()))
                    assertTrue((s.pointers.values+s.next.values).all { it==null || it in s.next.keys })
                    val move = s.move ?: continue
                    if (move.name.endsWith(".next")) {
                        val src = s.next.keys.single { nodeName(it)==move.name.substringBefore(".") }
                        assertEquals(s.next[src],move.target)
                    } else {
                        assertTrue(s.pointers.containsKey(move.name))
                        assertEquals(s.pointers[move.name],move.target)
                    }
                }
            }
        }
    }

    @Test fun exportRunnableLabExamplesForPythonCrossCheck() {
        val out = File("build/link-examples").apply { mkdirs() }
        for (topic in LinkTopic.entries) {
            val edge = when(topic) {
                NTH -> LinkInput(listOf(-2),k=1)
                CYCLE, INTERSECTION -> LinkInput(emptyList(),k=-1)
                else -> LinkInput(emptyList(),value=-1)
            }
            listOf(topic.sample,topic.trap,edge).forEachIndexed { i,input ->
                val trace = linkTrace(topic,input)
                val expected = if (topic.edits) chain(trace).map { trace.values[it] }.toString()
                               else nodeName(trace.answer)
                File(out,"${topic.name}$i.py").writeText(linkPython(topic,input))
                File(out,"${topic.name}$i.expected").writeText(expected)
                val steps = trace.steps.map { frame ->
                    val state = frame.pointers.mapValues { nodeName(it.value) }
                    val edges = frame.next.entries.associate { (node,dest) ->
                        nodeName(node)+".next" to nodeName(dest)
                    }
                    state+edges+("code" to frame.code)
                }
                File(out,"${topic.name}$i.steps").writeText(Json.encodeToString(steps))
            }
        }
    }
}
