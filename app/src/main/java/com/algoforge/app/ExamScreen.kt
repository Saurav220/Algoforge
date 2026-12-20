package com.algoforge.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*

internal fun formatCountdown(ms: Long): String {
    if (ms <= 0L) return "Ready now"
    val totalHours = (ms + 3_599_999L) / 3_600_000L
    val days = totalHours / 24L
    val hours = totalHours % 24L
    return "${days}d ${hours}h"
}

@Composable fun MasteryHub(p: Progress, onStartExam: () -> Unit, onStartDelayed: () -> Unit) {
    val now = remember { System.currentTimeMillis() }
    val m = p.mastery
    val ready = m.delayedReady(now)
    val rate = if (m.examTotal > 0) "${m.examHits}/${m.examTotal} (${(m.examHits * 100) / m.examTotal}%)" else "Not attempted"
    Panel(accent = colors.primary) {
        Label("UNLABELLED ASSESSMENT   /   10 QUESTIONS", colors.primary)
        Heading("Arrays Mixed Mastery Exam", 22)
        Body("No chapter tags, no pattern hints and no Byte clues until after you finish. Score 8/10 (80%) or better to pass.")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(colors.surfaceContainerLowest)
                .border(1.dp, colors.outlineVariant, RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Label("BEST SCORE", colors.onSurfaceVariant)
                Text(
                    "${m.examBest}/10",
                    fontFamily = mono,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = if (m.starExam) colors.tertiary else colors.onSurface
                )
            }
            Box(Modifier.width(1.dp).height(32.dp).background(colors.outlineVariant))
            Column(Modifier.weight(1.35f).padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Label("INDEPENDENT RATE", colors.onSurfaceVariant)
                Text(
                    rate,
                    fontFamily = mono,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = colors.onSurface
                )
            }
        }
        Action(if (m.examRuns == 0) "Start mastery exam" else "Retake mastery exam", onStartExam)
    }
    Panel(accent = if (m.delayedPassed || ready) colors.tertiary else null) {
        Label("7-DAY DELAYED TRANSFER   /   5 QUESTIONS", if (m.delayedPassed || ready) colors.tertiary else colors.secondary)
        Heading("Unassisted Variation Check", 20)
        Body(
            when {
                m.delayedPassed -> "Cleared. You passed an unfamiliar variation at least 7 days after your first Mastery Exam pass."
                m.firstExamPassedAt == 0L -> "Unlocks 7 days after your first 80%+ Mixed Mastery Exam pass."
                ready -> "Unlocked. Complete 5 unfamiliar questions (≥ 4/5) with no hints."
                else -> "Unlocks in ${formatCountdown(m.delayedRemainingMs(now))}."
            }
        )
        Button(
            onClick = onStartDelayed,
            enabled = !m.delayedPassed && ready,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.tertiary,
                contentColor = colors.onTertiary,
                disabledContainerColor = colors.surfaceContainerHigh,
                disabledContentColor = colors.onSurfaceVariant.copy(alpha = 0.7f)
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
        ) {
            Text(
                when {
                    m.delayedPassed -> "Delayed transfer cleared ✓"
                    ready -> "Start delayed transfer"
                    m.firstExamPassedAt == 0L -> "Locked until exam pass"
                    else -> "Unlocks in ${formatCountdown(m.delayedRemainingMs(now))}"
                },
                fontFamily = display,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }
    }
    Panel {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Label("MASTERY STARS   /   ${m.stars} OF 5", colors.primary)
            StatusPill("${m.stars}/5", if (m.stars == 5) colors.tertiary else colors.primary)
        }
        Heading("Evidence Checklist", 20)
        Body("Mastery stars track independent proof — never inferred from lesson XP.")
        val rows = listOf(
            Triple("Explain", "${m.explained.size} / 5 mental models verified", m.starExplain),
            Triple("Simulate", "${m.simulations} / 3 zero-mistake Pointer Pilot rounds", m.starSimulate),
            Triple("Mixed exam", "Best ${m.examBest} / 10 (need 8+)", m.starExam),
            Triple("Implement", "${m.independentSolves} / 2 unassisted typed solves", m.starImplement),
            Triple("Delayed transfer", if (m.delayedPassed) "Cleared" else if (ready) "Ready" else "After 7 days", m.starDelayed)
        )
        rows.forEach { (title, detail, done) ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surfaceContainerLowest)
                    .border(
                        1.dp,
                        if (done) colors.tertiary.copy(alpha = 0.5f) else colors.outlineVariant,
                        RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        title,
                        fontFamily = display,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = if (done) colors.tertiary else colors.onSurface
                    )
                    Text(detail, fontFamily = display, fontSize = 13.sp, color = colors.onSurfaceVariant)
                }
                Spacer(Modifier.width(8.dp))
                Text(if (done) "★" else "☆", fontSize = 20.sp, color = if (done) colors.tertiary else colors.outline)
            }
        }
    }
}

@Composable fun ExamSession(p: Progress, delayed: Boolean, save: (Progress) -> Unit, exit: () -> Unit) {
    val run = rememberSaveable { p.mastery.examRuns }
    val items = remember(delayed, run) { if (delayed) delayedTransferExam(run) else mixedExam(run) }
    var index by rememberSaveable(delayed, run) { mutableIntStateOf(0) }
    var typedInput by rememberSaveable(delayed, run, index) { mutableStateOf("") }
    var answers by rememberSaveable(delayed, run) { mutableStateOf(arrayListOf<String>()) }
    var finished by rememberSaveable(delayed, run) { mutableStateOf(false) }
    var saved by rememberSaveable(delayed, run) { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    val title = if (delayed) "DELAYED TRANSFER" else "MASTERY EXAM"

    fun recordAndAdvance(choice: String) {
        if (finished || choice.isBlank()) return
        focus.clearFocus()
        val trimmed = choice.trim()
        val updatedAnswers = ArrayList(answers).apply { add(trimmed) }
        answers = updatedAnswers
        if (index + 1 == items.size) {
            finished = true
            if (!saved) {
                saved = true
                val score = items.indices.count { updatedAnswers[it] == items[it].answer }
                val typedCorrect = items.indices.count { items[it].typed && updatedAnswers[it] == items[it].answer }
                val now = System.currentTimeMillis()
                save(
                    if (delayed) p.recordDelayed(score, items.size, now)
                    else p.recordExam(score, items.size, typedCorrect, now)
                )
            }
        } else {
            index++
            typedInput = ""
        }
    }

    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        IconButton(onClick = exit) { Icon(Icons.Default.Close, "Leave exam", tint = colors.onSurface) }
        Label(if (finished) "$title   /   COMPLETE" else "$title   /   ${index + 1} OF ${items.size}")
        Spacer(Modifier.weight(1f))
        if (!finished) StatusPill("NO HINTS", colors.onSurfaceVariant)
    }

    if (finished) {
        val score = items.indices.count { answers.getOrNull(it) == items[it].answer }
        val pct = (score * 100) / items.size
        val passed = if (delayed) score * 5 >= items.size * 4 else score >= 8
        Panel(accent = if (passed) colors.tertiary else colors.primary) {
            StatusPill(if (passed) "EXAM PASSED" else "KEEP TRAINING", if (passed) colors.tertiary else colors.primary)
            Heading("$score / ${items.size}   ($pct%)", 30)
            Body(
                when {
                    delayed && passed -> "Delayed transfer star earned."
                    passed -> "Mixed Exam star earned. Your 7-day Delayed Transfer check countdown has started."
                    else -> "Score ${if (delayed) "4/5" else "8/10"} or better to earn the star. Review the breakdown below."
                }
            )
            Action("Back to Arena", exit)
        }
        items.forEachIndexed { i, q ->
            val userAns = answers.getOrNull(i) ?: ""
            val ok = userAns == q.answer
            Panel(accent = if (ok) colors.tertiary else colors.error) {
                StatusPill(
                    "${q.chapter.uppercase()}   /   ${if (ok) "CORRECT" else "MISSED"}",
                    if (ok) colors.tertiary else colors.error
                )
                Heading(q.prompt, 17)
                Code(q.code, header = "PYTHON")
                MetricRow("Your answer", userAns, valueColor = if (ok) colors.tertiary else colors.error)
                if (!ok) MetricRow("Correct answer", q.answer, valueColor = colors.tertiary)
                Body(q.why)
            }
        }
        return
    }

    val q = items[index]
    ForgeProgressBar((index + 1f) / items.size, color = colors.primary, height = 6.dp)
    Panel {
        Heading(q.prompt, 20)
        Code(q.code, header = "PYTHON")
        if (q.typed) {
            OutlinedTextField(
                value = typedInput,
                onValueChange = { typedInput = it.take(24) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Your answer") }
            )
            Button(
                onClick = { recordAndAdvance(typedInput) },
                enabled = typedInput.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary,
                    disabledContainerColor = colors.surfaceContainerHighest,
                    disabledContentColor = colors.onSurfaceVariant.copy(alpha = 0.6f)
                ),
                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
            ) { Text("Submit", fontFamily = display, fontWeight = FontWeight.Bold, fontSize = 15.sp) }
        } else {
            q.options.forEachIndexed { optIdx, option ->
                ChoiceButton(
                    text = option,
                    badge = ('A' + optIdx).toString(),
                    onClick = { recordAndAdvance(option) }
                )
            }
        }
    }
    Body("Independent mode: chapter tags and hints are hidden until you finish.")
}

@Composable fun MentalModelsView(p: Progress, save: (Progress) -> Unit, stringsOnly: Boolean = false, linkedOnly: Boolean = false) {
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = remember(query,stringsOnly,linkedOnly) {
        val catalog=when {
            stringsOnly -> mentalModels.filter { it.id.startsWith("model.strings.") }
            linkedOnly -> mentalModels.filter { it.id.startsWith("model.linked.") }
            else -> mentalModels
        }
        val q = query.trim().lowercase()
        if (q.isEmpty()) catalog
        else catalog.filter {
            it.title.lowercase().contains(q) ||
                it.chapter.lowercase().contains(q) ||
                it.cue.lowercase().contains(q) ||
                it.assumption.lowercase().contains(q) ||
                it.counterexample.lowercase().contains(q)
        }
    }
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Label(
            when {
                stringsOnly -> "STRINGS   ${p.stringExplained.size} / 20   •   VERIFY 5 FOR A STAR"
                linkedOnly -> "LINKED LISTS   ${p.linkedExplained.size} / 20   •   VERIFY 5 FOR A STAR"
                else -> "VERIFIED   ${p.verifiedModels.size} / ${mentalModels.size}   •   LINKED LISTS   ${p.linkedExplained.size} / 20"
            },
            if ((stringsOnly && p.stringExplained.size >= 5) || (linkedOnly && p.linkedExplained.size >= 5)) colors.tertiary else colors.secondary
        )
    }
    OutlinedTextField(
        value = query,
        onValueChange = { query = it.take(40) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Search patterns, traps or cues") }
    )
    if (filtered.isEmpty()) {
        Body("No mental models match \"$query\".")
        return
    }
    filtered.forEach { m ->
        val done = m.id in p.verifiedModels
        var open by rememberSaveable(m.id) { mutableStateOf(false) }
        var picked by rememberSaveable(m.id) { mutableStateOf("") }
        Panel(Modifier.clickable { open = !open }, accent = if (done) colors.tertiary else null) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatusPill(
                    "${m.chapter.uppercase()}${if (done) "   •   VERIFIED ✓" else ""}",
                    if (done) colors.tertiary else colors.secondary
                )
                Text(if (open) "−" else "+", fontFamily = mono, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = colors.onSurfaceVariant)
            }
            Heading(m.title, 19)
            if (open) {
                Label("CUE")
                Body(m.cue, colors.onSurface)
                Label("ASSUMPTION")
                Body(m.assumption, colors.onSurface)
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.primaryContainer.copy(alpha = 0.45f))
                        .border(1.dp, colors.primary.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Label("COUNTEREXAMPLE", colors.primary)
                    Body(m.counterexample, colors.onSurface)
                }
                Label("COMPLEXITY")
                Body(m.complexity, colors.onSurface)
                Code(m.template, header = "PYTHON", scrollLines = true)
                Label("VERIFY UNDERSTANDING", colors.secondary)
                Heading(m.checkPrompt, 16)
                if (picked.isEmpty()) {
                    m.checkChoices.forEachIndexed { idx, choice ->
                        ChoiceButton(
                            text = choice,
                            badge = ('A' + idx).toString(),
                            onClick = {
                                picked = choice
                                if (choice == m.checkAnswer) save(p.explainModel(m.id))
                            }
                        )
                    }
                } else {
                    val ok = picked == m.checkAnswer
                    StatusPill(
                        if (ok) "Verified • $picked" else "Picked $picked • Try again",
                        if (ok) colors.tertiary else colors.primary
                    )
                    Body(m.checkWhy, colors.onSurface)
                    if (!ok) SecondaryAction("Retry check") { picked = "" }
                }
            }
        }
    }
}
