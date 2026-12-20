package com.algoforge.app
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import kotlinx.serialization.json.Json

class UpgradeTest {
    val lessons=Json.decodeFromString<List<Lesson>>(File("src/main/assets/arrays.json").readText())
    @Test fun allNewLessonsAwardOnlyOnceAndEnrollEveryCard() {
        var progress=Progress(name="Me")
        repeat(2) {
            for(l in lessons) {
                for(q in l.tasks) {
                    assertTrue(q.guide.isNotBlank())
                    progress=progress.submit(l,true)
                }
            }
            assertEquals(2700,progress.xp)
            assertEquals(243,cards(progress,lessons).size)
            assertEquals(progress,restore(export(progress),lessons))
        }
    }
    @Test fun impossibleDatesCannotReplaceProgress() {
        val invalid=Progress(name="Me",dates=setOf("2026-02-30"))
        assertThrows(Exception::class.java){restore(export(invalid),lessons)}
    }
    @Test fun canonicalReviewIdsBeforeAndAfterMigration() {
        val key="arrays.index:0"
        val state=Progress(name="Me",completed=setOf("arrays.index"),missed=mapOf(key to 2),
            reviews=mapOf(key to ReviewScheduler().schedule(null,Rating.GOOD,300L,id=key)))
        val deck=cards(state.migrate(lessons),lessons)
        assertEquals(key,deck.last().first)
        assertEquals("71",deck.last().second.answer)
        assertEquals(2,state.missed[deck.last().first])
    }
    @Test fun foundationIsComplete() {
        assertEquals(60,lessons.size)
        assertTrue(lessons.all { it.tasks.size>=4 })
    }
    @Test fun legacyAnswersKeepTheirKeys() {
        val l=lessons.first()
        assertEquals("arrays.index:1",l.tasks[1].id)
        val p=Progress(name="Me",current=l.id,positions=mapOf(l.id to 1))
        val restored=p.migrate(lessons).migrate(listOf(l.copy(tasks=l.tasks.reversed()))+lessons.drop(1))
        assertEquals(3,restored.step)
        assertEquals(1,restored.submit(l.copy(tasks=l.tasks.reversed()),false).missed["arrays.index:1"])
        val ids=lessons.flatMap{ it.tasks.map{q->q.id} }
        assertEquals(ids.size,ids.toSet().size)
    }
    @Test fun backupsRejectCorruptionAndInvalidPositions() {
        val p=Progress(name="Me",completed=setOf("arrays.index"))
        assertEquals(p,restore(export(p),lessons))
        assertThrows(Exception::class.java){restore(export(p).replace("Me","You"),lessons)}
        assertThrows(Exception::class.java){restore(export(p.copy(positions=mapOf("arrays.index" to 99))),lessons)}
        assertThrows(Exception::class.java){restore(export(p.copy(completed=setOf("unknown"))),lessons)}
    }
    @Test fun mergeDoesNotDoubleCountOrRegressReviews() {
        val key="arrays.index:0"
        val r=ReviewScheduler().schedule(null,Rating.GOOD,300L,id=key)
        val a=Progress(name="A",completed=setOf("arrays.index"),reviews=mapOf(key to r))
        val b=Progress(name="B",completed=setOf("arrays.reverse","arrays.index"),reviews=mapOf(key to r.copy(lastReviewedAt=200)))
        val merged=a.merge(b)
        assertEquals(90,merged.xp)
        assertEquals(r,merged.reviews[key])
        assertEquals(merged,merged.merge(b))
        assertEquals(merged,restore(export(merged),lessons))
    }
    @Test fun everyShiftMovesOneValueAndPreservesOrder() {
        assertEquals(listOf(2,null,5,8),frames(true,1)[2])
        assertEquals(listOf(2,7,5,8),frames(true,1).last())
        assertEquals(listOf(2,8),frames(false,1).last())
        assertEquals(listOf(5,8),frames(false,0).last())
        assertEquals(listOf(2,5,8,7),frames(true,3).last())
    }
}
