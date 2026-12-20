package com.algoforge.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.algoforge.app.LinkMode.*
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.delay

internal fun linkedUnlockDate(l: LinkedMastery): String {
    val unlock = Date(l.firstPassAt + DELAYED_WAIT_MS)
    return DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(unlock)
}

@Composable
internal fun linkedRetentionClock(l: LinkedMastery): Long {
    var now by remember(l.firstPassAt) { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(l.firstPassAt, l.retained) {
        if (l.passed && !l.retained) {
            while (true) {
                now = System.currentTimeMillis()
                val wait = l.remaining(now)
                delay(if (wait in 1..15_000) wait else 15_000L)
            }
        }
    }
    return now
}

@Composable
internal fun LinkMasteryHub(
    p: Progress, back: () -> Unit, models: () -> Unit,
    start: (LinkMode) -> Unit, review: (LinkMode) -> Unit
) {
    val l = p.linked
    val now = linkedRetentionClock(l)
    StringHeader("Linked Lists Mastery", back)
    LinkStarStrip(p)
    val modes = when {
        l.ready(now) -> listOf(RETENTION, MIXED, PATTERNS)
        l.patterns.pending.isNotEmpty() && l.mixed.pending.isEmpty() -> listOf(PATTERNS, MIXED, RETENTION)
        else -> listOf(MIXED, PATTERNS, RETENTION)
    }
    modes.forEach { mode ->
        key(mode) {
            val record = l[mode]
            val enabled = mode != RETENTION || l.ready(now)
            val primary = mode == modes.first()
            val passed = record.best >= mode.threshold
            val status = when {
                mode == RETENTION && l.retained -> "CLEARED"
                !enabled -> "LOCKED"
                record.pending.isNotEmpty() -> "${record.pending.size} SAVED"
                mode == RETENTION -> "READY"
                record.run > 0 -> "BEST  ${record.best}/${mode.size}"
                else -> "${mode.size} QUESTIONS"
            }
            Panel(accent = when {
                primary -> colors.primary
                passed -> colors.tertiary
                else -> null
            }) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Label(when (mode) {
                        MIXED -> "01   /   UNLABELLED"
                        PATTERNS -> "02   /   CHALLENGE"
                        RETENTION -> "03   /   DAY 7"
                    })
                    StatusPill(status, when {
                        !enabled && !l.retained -> colors.onSurfaceVariant
                        passed -> colors.tertiary
                        else -> colors.primary
                    })
                }
                Heading(mode.title, 21)
                when (mode) {
                    MIXED -> Body("Five Foundations and five Advanced questions, including two Python blanks. No hints or labels. Pass with 8/10.")
                    PATTERNS -> Body("Choose a method for three problems and predict two pointer states. Earn a star with three perfect rounds.")
                    RETENTION -> {
                        Body(when {
                            l.retained -> "You passed the seven-day check with ${record.best}/5 on new problems."
                            !l.passed -> "Pass the mixed exam to start the seven-day wait. Then solve 4 of 5 new problems without hints."
                            enabled -> "Five new problems, including two typed answers. Score 4/5 to pass."
                            else -> "Time left • ${retentionTime(l.remaining(now))}"
                        })
                        if (l.passed && !l.retained && !enabled) {
                            ForgeProgressBar(1f - l.remaining(now).toFloat() / DELAYED_WAIT_MS, color = colors.secondary)
                            Body("Opens ${linkedUnlockDate(l)}")
                        }
                    }
                }
                if (record.pending.isNotEmpty()) {
                    ForgeProgressBar(record.pending.size.toFloat() / mode.size, color = colors.secondary)
                } else if (record.run > 0 && enabled) {
                    Label("LAST  ${record.scores.last()}/${mode.size}   •   ${record.run} COMPLETED", colors.onSurfaceVariant)
                }
                if (enabled) {
                    val label = when {
                        record.pending.isNotEmpty() -> "Resume at ${record.pending.size + 1} of ${mode.size}"
                        mode == MIXED -> if (record.run == 0) "Start mixed exam" else "Retake mixed exam"
                        mode == PATTERNS -> if (record.run == 0) "Start recognition" else "New recognition round"
                        else -> if (record.run == 0) "Start retention check" else "Retry retention check"
                    }
                    if (primary) Action(label) { start(mode) } else SecondaryAction(label) { start(mode) }
                }
                if (record.run > 0 && record.pending.isEmpty()) {
                    TextButton(onClick = { review(mode) }) {
                        Text("Review last ${mode.title.lowercase(java.util.Locale.ROOT)}")
                    }
                }
            }
        }
    }
    Panel {
        Heading("How to earn each star", 19)
        val goals = listOf("Verify five Linked Lists models", "Complete three perfect rounds", "Score 8/10 on the mixed exam",
            "Complete two different code blanks", "Pass the seven-day check")
        val details = listOf("${p.linkedExplained.size}/5", "${l.patterns.perfect}/3", "${l.mixed.best}/10",
            "${l.implemented.size}/2", "${l.retention.best}/5")
        goals.forEachIndexed { i, goal ->
            val done = p.linkedEvidence[i]
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(if (done) "★" else "☆", color = if (done) colors.tertiary else colors.outline, fontSize = 19.sp)
                Text(goal, Modifier.weight(1f), fontFamily = display, color = colors.onSurface, fontSize = 14.sp)
                Label(if (done) "DONE" else details[i], if (done) colors.tertiary else colors.secondary)
            }
        }
        SecondaryAction("Review Linked Lists models", action = models)
    }
}

@Composable
private fun LinkStarStrip(p: Progress) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(colors.surface)
        .border(1.dp, colors.outlineVariant, RoundedCornerShape(14.dp)).padding(horizontal = 5.dp, vertical = 12.dp)) {
        listOf("Explain", "Recognize", "Exam", "Code", "Retain").forEachIndexed { i, label ->
            val done = p.linkedEvidence[i]
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(if (done) "★" else "☆", fontSize = 24.sp, color = if (done) colors.primary else colors.outline)
                Text(label, fontFamily = display, fontWeight = FontWeight.SemiBold, fontSize = 11.sp,
                    color = if (done) colors.primary else colors.onSurfaceVariant)
            }
        }
    }
}

@Composable
internal fun LinkedSummary(p: Progress, open: () -> Unit, practice: () -> Unit) {
    val l = p.linked
    val now = linkedRetentionClock(l)
    val total = l.mixed.run * 10
    val completed = p.completed.count { it in LinkTopic.byId || it in AdvancedLinkTopic.byId }
    Panel(Modifier.clickable(onClick = open), accent = colors.secondary) {
        Label("LINKED LISTS   /   ${p.linkedStars} OF 5 STARS")
        Heading("Linked Lists Mastery", 19)
        MetricRow("Lessons complete", "$completed / ${LinkTopic.entries.size + AdvancedLinkTopic.entries.size}")
        MetricRow("Mixed exam best", "${l.mixed.best}/10")
        MetricRow("Exam accuracy", if (total == 0) "No attempts" else "${l.mixed.hits}/$total  (${100L * l.mixed.hits / total}%)")
        MetricRow("Perfect rounds", "${l.patterns.perfect} of ${l.patterns.run}")
        MetricRow("Models verified", "${p.linkedExplained.size}/20")
        MetricRow("Distinct code blanks", l.implemented.size.toString())
        MetricRow("Chain Hydra", if (p.hydra.cleared) "Defeated" else "${p.hydra.stage} / 5 stages")
        MetricRow("Link Weaver", if (p.weaver.cleared) "Defeated" else "${p.weaver.stage} / 5 stages")
        MetricRow("Seven-day check", when {
            l.retained -> "Passed ${l.retention.best}/5"
            !l.passed -> "Locked"
            else -> retentionTime(l.remaining(now))
        }, valueColor = if (l.retained || l.ready(now)) colors.tertiary else colors.secondary)
        Action("Open Linked Lists Mastery", open)
        SecondaryAction("Practise Linked Lists", action = practice)
    }
}
