package com.algoforge.app

import com.algoforge.app.StringMode.*
import kotlinx.serialization.Serializable

internal enum class StringMode(val title: String, val size: Int, val threshold: Int) {
    MIXED("Mixed exam",10,8),
    PATTERNS("Pattern recognition",5,5),
    RETENTION("Retention check",5,4)
}

/** Run numbers identify deterministic question sets. Store full answers only for
 * the current and last completed rounds, plus one score per previous round. */
@Serializable
data class StringRecord(
    val scores: List<Int> = emptyList(),
    val pending: List<String> = emptyList(),
    val last: List<String> = emptyList()
) {
    val run get() = scores.size
    val best get() = scores.maxOrNull() ?: 0
    val hits get() = scores.sum()
    val perfect get() = scores.count { it == PATTERNS.size }

    internal fun validate(mode: StringMode) {
        require(run <= 100_000 && scores.all { it in 0..mode.size })
        require(pending.size < mode.size)
        if (pending.isNotEmpty()) {
            val batch = stringQuestions(mode,run)
            require(pending.indices.all { batch[it].validResponse(pending[it]) })
        }
        if (run == 0) require(last.isEmpty()) else {
            require(last.size == mode.size)
            val batch = stringQuestions(mode,run-1)
            require(last.indices.all { batch[it].validResponse(last[it]) })
            require(batch.indices.count { batch[it].accepts(last[it]) } == scores.last())
        }
    }

    // Never add attempts from two devices together, or combine individual answers
    // from two failing attempts to manufacture a pass.
    internal fun merge(other: StringRecord): StringRecord {
        val report = maxOf(this,other,compareBy(StringRecord::run,
            { it.scores.lastOrNull() ?: -1 }, { it.last.joinToString("\u0000") }))
        val unfinished = maxOf(this,other,compareBy(StringRecord::run,
            { it.pending.size }, { it.pending.joinToString("\u0000") }))
        val marks = List(report.run) { maxOf(scores.getOrNull(it) ?: 0,other.scores.getOrNull(it) ?: 0) }
        return StringRecord(marks,unfinished.pending,report.last)
    }
}

@Serializable
data class StringsMastery(
    val mixed: StringRecord = StringRecord(),
    val patterns: StringRecord = StringRecord(),
    val retention: StringRecord = StringRecord(),
    val firstPassAt: Long = 0,
    val implemented: Set<String> = emptySet(),
    val verified: Set<String> = emptySet()
) {
    val retained get() = retention.best >= RETENTION.threshold
    val passed get() = mixed.best >= MIXED.threshold
    fun remaining(now: Long): Long = if (firstPassAt==0L) -1 else
        (firstPassAt + DELAYED_WAIT_MS - now.coerceAtLeast(0L)).coerceAtLeast(0L)
    fun ready(now: Long) = passed && remaining(now)==0L && !retained

    internal operator fun get(mode: StringMode) = when (mode) {
        MIXED -> mixed
        PATTERNS -> patterns
        RETENTION -> retention
    }

    internal fun validate() {
        StringMode.entries.forEach { this[it].validate(it) }
        require(firstPassAt in 0..Long.MAX_VALUE-DELAYED_WAIT_MS && (firstPassAt>0)==passed)
        require(passed || retention==StringRecord())
        require(retention.scores.dropLast(1).none { it>=RETENTION.threshold })
        require(!retained || retention.pending.isEmpty())
        require(verified.all { it.startsWith("model.strings.") && it in mentalModelIds })
        require(implementationSkills(mixed.scores).containsAll(implemented))
        if (mixed.run>0) {
            val deck=stringQuestions(MIXED,mixed.run-1)
            require(deck.indices.all { i ->
                val q=deck[i]
                !q.typed || !q.accepts(mixed.last[i]) || q.lesson in implemented
            })
        }
    }

    internal fun merge(other: StringsMastery): StringsMastery {
        val earliest = listOf(firstPassAt,other.firstPassAt).filter { it>0 }.minOrNull() ?: 0L
        // Retention stops at the first pass. Keep that actual passing history.
        val check = when {
            retained && other.retained -> minOf(retention,other.retention,compareBy(
                StringRecord::run,{ -it.best },{ it.scores.toString() },{ it.last.joinToString("\u0000") }))
            retained -> retention
            other.retained -> other.retention
            else -> retention.merge(other.retention)
        }
        return StringsMastery(mixed.merge(other.mixed),patterns.merge(other.patterns),check,
            earliest,implemented+other.implemented,verified+other.verified)
    }
}

// v1.2 stored every checked model in the original shared set. Preserve those
// IDs and stars while routing new Strings evidence to its own track.
internal val Progress.verifiedModels get() = mastery.explained + strings.verified + linkedVerified + linked.verified
internal val Progress.stringExplained get() = verifiedModels.filter { it.startsWith("model.strings.") }
internal val Progress.stringEvidence get() = listOf(
    stringExplained.size >= 5, strings.patterns.perfect >= 3, strings.passed,
    strings.implemented.size >= 2, strings.retained
)
internal val Progress.stringStars get() = stringEvidence.count { it }

internal fun Progress.submitString(mode:StringMode, run:Int, index:Int, response:String, now:Long): Progress {
    if (mode==RETENTION && !strings.ready(now)) return this
    val record=strings[mode]
    if (record.run!=run || record.pending.size!=index || index !in 0 until mode.size) return this
    if (now !in 1..Long.MAX_VALUE-DELAYED_WAIT_MS) return this
    val batch=stringQuestions(mode,run)
    val choice=response.trim()
    if (!batch[index].validResponse(choice)) return this
    val answers=record.pending + choice
    val done=answers.size==mode.size
    val correct=if (done) batch.indices.filter { batch[it].accepts(answers[it]) } else emptyList()
    val updated=if (done) StringRecord(record.scores+correct.size,last=answers) else record.copy(pending=answers)
    val next=when (mode) {
        MIXED -> strings.copy(mixed=updated,
            firstPassAt=if (done && correct.size>=mode.threshold && strings.firstPassAt==0L) now else strings.firstPassAt,
            implemented=strings.implemented+correct.map { batch[it] }.filter { it.typed }.map { it.lesson })
        PATTERNS -> strings.copy(patterns=updated)
        RETENTION -> strings.copy(retention=updated)
    }
    return copy(strings=next,dates=if (done) dates+today() else dates)
}
