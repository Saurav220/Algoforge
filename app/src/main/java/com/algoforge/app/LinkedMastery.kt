package com.algoforge.app

import com.algoforge.app.LinkMode.*
import kotlinx.serialization.Serializable

internal enum class LinkMode(val title: String, val size: Int, val threshold: Int) {
    MIXED("Mixed exam", 10, 8),
    PATTERNS("Pattern recognition", 5, 5),
    RETENTION("Retention check", 5, 4)
}

@Serializable
data class LinkRecord(
    val scores: List<Int> = emptyList(),
    val pending: List<String> = emptyList(),
    val last: List<String> = emptyList()
) {
    val run get() = scores.size
    val best get() = scores.maxOrNull() ?: 0
    val hits get() = scores.sum()
    val perfect get() = scores.count { it == PATTERNS.size }

    internal fun validate(mode: LinkMode) {
        require(run <= 100_000 && scores.all { it in 0..mode.size })
        require(pending.size < mode.size)
        if (pending.isNotEmpty()) {
            val batch = linkQuestions(mode, run)
            require(pending.indices.all { batch[it].validResponse(pending[it]) })
        }
        if (run == 0) require(last.isEmpty()) else {
            require(last.size == mode.size)
            val batch = linkQuestions(mode, run - 1)
            require(last.indices.all { batch[it].validResponse(last[it]) })
            require(batch.indices.count { batch[it].accepts(last[it]) } == scores.last())
        }
    }

    internal fun merge(other: LinkRecord): LinkRecord {
        val report = maxOf(this, other, compareBy(LinkRecord::run,
            { it.scores.lastOrNull() ?: -1 }, { it.last.joinToString("\u0000") }))
        val unfinished = maxOf(this, other, compareBy(LinkRecord::run,
            { it.pending.size }, { it.pending.joinToString("\u0000") }))
        val marks = List(report.run) { maxOf(scores.getOrNull(it) ?: 0, other.scores.getOrNull(it) ?: 0) }
        return LinkRecord(marks, unfinished.pending, report.last)
    }
}

@Serializable
data class LinkedMastery(
    val mixed: LinkRecord = LinkRecord(),
    val patterns: LinkRecord = LinkRecord(),
    val retention: LinkRecord = LinkRecord(),
    val firstPassAt: Long = 0,
    val implemented: Set<String> = emptySet(),
    val verified: Set<String> = emptySet()
) {
    val retained get() = retention.best >= RETENTION.threshold
    val passed get() = mixed.best >= MIXED.threshold
    fun remaining(now: Long): Long = if (firstPassAt == 0L) -1 else
        (firstPassAt + DELAYED_WAIT_MS - now.coerceAtLeast(0L)).coerceAtLeast(0L)
    fun ready(now: Long) = passed && remaining(now) == 0L && !retained

    internal operator fun get(mode: LinkMode) = when (mode) {
        MIXED -> mixed
        PATTERNS -> patterns
        RETENTION -> retention
    }

    internal fun validate() {
        LinkMode.entries.forEach { this[it].validate(it) }
        require(firstPassAt in 0..Long.MAX_VALUE - DELAYED_WAIT_MS && (firstPassAt > 0) == passed)
        require(passed || retention == LinkRecord())
        require(retention.scores.dropLast(1).none { it >= RETENTION.threshold })
        require(!retained || retention.pending.isEmpty())
        require(verified.all { it.startsWith("model.linked.") && it in mentalModelIds })
        require(linkImplementationSkills(mixed.scores).containsAll(implemented))
        if (mixed.run > 0) {
            val deck = linkQuestions(MIXED, mixed.run - 1)
            require(deck.indices.all { i ->
                val q = deck[i]
                !q.typed || !q.accepts(mixed.last[i]) || q.lesson in implemented
            })
        }
    }

    internal fun merge(other: LinkedMastery): LinkedMastery {
        val earliest = listOf(firstPassAt, other.firstPassAt).filter { it > 0 }.minOrNull() ?: 0L
        val check = when {
            retained && other.retained -> minOf(retention, other.retention, compareBy(
                LinkRecord::run, { -it.best }, { it.scores.toString() }, { it.last.joinToString("\u0000") }))
            retained -> retention
            other.retained -> other.retention
            else -> retention.merge(other.retention)
        }
        return LinkedMastery(mixed.merge(other.mixed), patterns.merge(other.patterns), check,
            earliest, implemented + other.implemented, verified + other.verified)
    }
}

internal val Progress.linkedExplained get() = verifiedModels.filter { it.startsWith("model.linked.") }
internal val Progress.linkedEvidence get() = listOf(
    linkedExplained.size >= 5, linked.patterns.perfect >= 3, linked.passed,
    linked.implemented.size >= 2, linked.retained
)
internal val Progress.linkedStars get() = linkedEvidence.count { it }

internal fun Progress.submitLinked(mode: LinkMode, run: Int, index: Int, response: String, now: Long): Progress {
    if (mode == RETENTION && !linked.ready(now)) return this
    val record = linked[mode]
    if (record.run != run || record.pending.size != index || index !in 0 until mode.size) return this
    if (now !in 1..Long.MAX_VALUE - DELAYED_WAIT_MS) return this
    val batch = linkQuestions(mode, run)
    val choice = response.trim()
    if (!batch[index].validResponse(choice)) return this
    val answers = record.pending + choice
    val done = answers.size == mode.size
    val correct = if (done) batch.indices.filter { batch[it].accepts(answers[it]) } else emptyList()
    val updated = if (done) LinkRecord(record.scores + correct.size, last = answers) else record.copy(pending = answers)
    val next = when (mode) {
        MIXED -> linked.copy(mixed = updated,
            firstPassAt = if (done && correct.size >= mode.threshold && linked.firstPassAt == 0L) now else linked.firstPassAt,
            implemented = linked.implemented + correct.map { batch[it] }.filter { it.typed }.map { it.lesson })
        PATTERNS -> linked.copy(patterns = updated)
        RETENTION -> linked.copy(retention = updated)
    }
    return copy(linked = next, dates = if (done) dates + today() else dates)
}
