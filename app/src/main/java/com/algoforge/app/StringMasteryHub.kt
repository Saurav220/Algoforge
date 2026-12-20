package com.algoforge.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.algoforge.app.StringMode.*
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.delay

internal fun retentionTime(ms: Long): String {
    if (ms < 0) return "Pass the mixed exam first"
    if (ms == 0L) return "Ready now"
    if (ms < 60_000) return "Under a minute"
    val minutes=(ms-1)/60_000+1
    val days=minutes/1440
    val hours=minutes/60%24
    return listOfNotNull(if (days>0) "${days}d" else null,if (hours>0) "${hours}h" else null,
        if (minutes%60>0) "${minutes%60}m" else null).joinToString(" ")
}

internal fun unlockDate(s: StringsMastery): String {
    val unlock=Date(s.firstPassAt+DELAYED_WAIT_MS)
    return DateFormat.getDateTimeInstance(DateFormat.MEDIUM,DateFormat.SHORT).format(unlock)
}

@Composable
internal fun retentionClock(s: StringsMastery): Long {
    var now by remember(s.firstPassAt) { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(s.firstPassAt,s.retained) {
        if (s.passed && !s.retained) {
            while (true) {
                now=System.currentTimeMillis()
                val wait=s.remaining(now)
                delay(if (wait in 1..15_000) wait else 15_000L)
            }
        }
    }
    return now
}

@Composable
internal fun StringHeader(title:String, onBack:()->Unit) {
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
        IconButton(onClick=onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack,"Go back",tint=colors.onSurface)
        }
        Heading(title,21)
    }
}

@Composable
internal fun StringMasteryHub(p:Progress, back:()->Unit, models:()->Unit,
                              start:(StringMode)->Unit, review:(StringMode)->Unit) {
    val s=p.strings
    val now=retentionClock(s)
    StringHeader("Strings Mastery",back)
    StarStrip(p)
    val modes=when {
        s.ready(now) -> listOf(RETENTION,MIXED,PATTERNS)
        s.patterns.pending.isNotEmpty() && s.mixed.pending.isEmpty() -> listOf(PATTERNS,MIXED,RETENTION)
        else -> listOf(MIXED,PATTERNS,RETENTION)
    }
    modes.forEach { mode ->
        key(mode) {
            val record=s[mode]
            val enabled=mode!=RETENTION || s.ready(now)
            val primary=mode==modes.first()
            val passed=record.best>=mode.threshold
            val status=when {
                mode==RETENTION && s.retained -> "CLEARED"
                !enabled -> "LOCKED"
                record.pending.isNotEmpty() -> "${record.pending.size} SAVED"
                mode==RETENTION -> "READY"
                record.run>0 -> "BEST  ${record.best}/${mode.size}"
                else -> "${mode.size} QUESTIONS"
            }
            Panel(accent=when {
                primary -> colors.primary
                passed -> colors.tertiary
                else -> null
            }) {
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,
                    verticalAlignment=Alignment.CenterVertically) {
                    Label(when (mode) {
                        MIXED -> "01   /   UNLABELLED"
                        PATTERNS -> "02   /   CHALLENGE"
                        RETENTION -> "03   /   DAY 7"
                    })
                    StatusPill(status,when {
                        !enabled && !s.retained -> colors.onSurfaceVariant
                        passed -> colors.tertiary
                        else -> colors.primary
                    })
                }
                Heading(mode.title,21)
                when (mode) {
                    MIXED -> Body("Five Foundations and five Advanced questions, including two Python blanks. No hints or labels. Pass with 8/10.")
                    PATTERNS -> Body("Choose a method for three problems and predict two code states. Earn a star with three perfect rounds.")
                    RETENTION -> {
                        Body(when {
                            s.retained -> "You passed the seven-day check with ${record.best}/5 on new problems."
                            !s.passed -> "Pass the mixed exam to start the seven-day wait. Then solve 4 of 5 new problems without hints."
                            enabled -> "Five new problems, including two typed answers. Score 4/5 to pass."
                            else -> "Time left • ${retentionTime(s.remaining(now))}"
                        })
                        if (s.passed && !s.retained && !enabled) {
                            ForgeProgressBar(1f-s.remaining(now).toFloat()/DELAYED_WAIT_MS,color=colors.secondary)
                            Body("Opens ${unlockDate(s)}")
                        }
                    }
                }
                if (record.pending.isNotEmpty()) {
                    ForgeProgressBar(record.pending.size.toFloat()/mode.size,color=colors.secondary)
                } else if (record.run>0 && enabled) {
                    Label("LAST  ${record.scores.last()}/${mode.size}   •   ${record.run} COMPLETED",colors.onSurfaceVariant)
                }
                if (enabled) {
                    val label=when {
                        record.pending.isNotEmpty() -> "Resume at ${record.pending.size+1} of ${mode.size}"
                        mode==MIXED -> if (record.run==0) "Start mixed exam" else "Retake mixed exam"
                        mode==PATTERNS -> if (record.run==0) "Start recognition" else "New recognition round"
                        else -> if (record.run==0) "Start retention check" else "Retry retention check"
                    }
                    if (primary) Action(label) { start(mode) } else SecondaryAction(label) { start(mode) }
                }
                if (record.run>0 && record.pending.isEmpty()) {
                    TextButton(onClick={review(mode)}) { Text("Review last ${mode.title.lowercase(java.util.Locale.ROOT)}") }
                }
            }
        }
    }
    Panel {
        Heading("How to earn each star",19)
        val goals=listOf("Verify five Strings models","Complete three perfect rounds","Score 8/10 on the mixed exam",
            "Complete two different code blanks","Pass the seven-day check")
        val details=listOf("${p.stringExplained.size}/5","${s.patterns.perfect}/3","${s.mixed.best}/10",
            "${s.implemented.size}/2","${s.retention.best}/5")
        goals.forEachIndexed { i,goal ->
            val done=p.stringEvidence[i]
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
                horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                Text(if (done) "★" else "☆",color=if (done) colors.tertiary else colors.outline,fontSize=19.sp)
                Text(goal,Modifier.weight(1f),fontFamily=display,color=colors.onSurface,fontSize=14.sp)
                Label(if (done) "DONE" else details[i],if (done) colors.tertiary else colors.secondary)
            }
        }
        SecondaryAction("Review Strings models",action=models)
    }
}

@Composable
private fun StarStrip(p:Progress) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(colors.surface)
        .border(1.dp,colors.outlineVariant,RoundedCornerShape(14.dp)).padding(horizontal=5.dp,vertical=12.dp)) {
        listOf("Explain","Recognize","Exam","Code","Retain").forEachIndexed { i,label ->
            val done=p.stringEvidence[i]
            Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally) {
                Text(if (done) "★" else "☆",fontSize=24.sp,color=if(done) colors.primary else colors.outline)
                Text(label,fontFamily=display,fontWeight=FontWeight.SemiBold,fontSize=11.sp,
                    color=if(done) colors.primary else colors.onSurfaceVariant)
            }
        }
    }
}

@Composable
internal fun StringsSummary(p:Progress, open:()->Unit) {
    val s=p.strings
    val now=retentionClock(s)
    val total=s.mixed.run*10
    Panel(Modifier.clickable(onClick=open),accent=colors.secondary) {
        Label("STRINGS   /   ${p.stringStars} OF 5 STARS")
        Heading("Strings Mastery",19)
        MetricRow("Mixed exam best","${s.mixed.best}/10")
        MetricRow("Exam accuracy",if (total==0) "No attempts" else "${s.mixed.hits}/$total  (${100L*s.mixed.hits/total}%)")
        MetricRow("Perfect rounds","${s.patterns.perfect} of ${s.patterns.run}")
        MetricRow("Models verified","${p.stringExplained.size}/20")
        MetricRow("Distinct code blanks",s.implemented.size.toString())
        MetricRow("Seven-day check",when {
            s.retained -> "Passed ${s.retention.best}/5"
            !s.passed -> "Locked"
            else -> retentionTime(s.remaining(now))
        },valueColor=if (s.retained || s.ready(now)) colors.tertiary else colors.secondary)
        SecondaryAction("Open Strings Mastery",action=open)
    }
}
