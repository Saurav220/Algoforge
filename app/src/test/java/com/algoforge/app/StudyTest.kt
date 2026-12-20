package com.algoforge.app

import org.junit.Assert.*
import org.junit.Test
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString

class StudyTest {
    @Test fun wrongAnswerNeverAdvances() {
        val p = Progress().answer("index", false, 4)
        assertEquals(0,p.step)
        assertEquals(1,p.missed["index:0"])
        assertEquals(0,p.xp)
    }
    @Test fun survivesRestartAndReplayDoesNotFarmXp() {
        val one = Progress().answer("index",true,2)
        val saved = Json.decodeFromString<Progress>(Json.encodeToString(one))
        assertEquals(1,saved.step)
        val done = saved.answer("index",true,2)
        assertEquals(45,done.xp)
        assertEquals(0,done.step)
        assertEquals(45,done.answer("index",true,2).answer("index",true,2).xp)
    }
    @Test fun delayedReviewAndRetry() {
        val first = ReviewScheduler().schedule(null,Rating.GOOD,100L,id="array")
        assertTrue(first.dueAt > 86400000L)
        val retry = ReviewScheduler().schedule(first,Rating.AGAIN,first.dueAt)
        assertEquals(1,retry.lapses)
        assertTrue(retry.dueAt > first.dueAt)
    }
}
