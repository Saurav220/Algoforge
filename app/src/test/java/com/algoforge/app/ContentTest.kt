package com.algoforge.app

import java.io.File
import org.junit.Assert.*
import org.junit.Test
import kotlinx.serialization.json.Json

class ContentTest {
    @Test fun catalogueHasSolvableQuestionsAndUniqueIds() {
        val lessons=Json.decodeFromString<List<Lesson>>(File("src/main/assets/arrays.json").readText())
        assertTrue(lessons.size >= 3)
        assertEquals(lessons.size,lessons.distinctBy { it.id }.size)
        lessons.forEach { l ->
            assertTrue(l.tasks.isNotEmpty())
            l.tasks.forEach { q ->
                assertEquals(1,q.options.count { it==q.answer })
                assertTrue(q.hint.isNotBlank() && q.why.isNotBlank())
            }
        }
    }
    @Test fun sortedPairMovesEliminateOnlyImpossibleEndpoints() {
        val round=PairRound(listOf(1,2,4,6,7),8)
        assertEquals("Found pair",round.move)
        val harder=PairRound(listOf(1,2,4,6,11),8)
        assertEquals("Move R left",harder.move)
        assertEquals("Move L right",harder.next().move)
        assertEquals("Found pair",harder.next().next().move)
        repeat(80) {
            var r=PairRound.generate()
            while(r.move!="Found pair") {
                assertTrue(r.left<r.right)
                r=r.next()
            }
            assertTrue(r.left<r.right)
        }
    }
}
