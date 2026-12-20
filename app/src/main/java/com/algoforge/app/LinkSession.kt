package com.algoforge.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.algoforge.app.LinkMode.*

@Composable
internal fun LinkSession(p: Progress, mode: LinkMode, save: (Progress) -> Unit, leave: () -> Unit, result: () -> Unit) {
    val state = p.linked[mode]
    val run = state.run
    val i = state.pending.size
    val q = remember(mode, run, i) { linkQuestions(mode, run)[i] }
    val focus = LocalFocusManager.current
    val now = linkedRetentionClock(p.linked)
    StringHeader(mode.title, leave)
    if (mode == RETENTION && !p.linked.ready(now)) {
        Body(if (p.linked.retained) "Check already completed." else "This check is still locked.")
        Action("Back to Linked Lists Mastery", leave)
        return
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Label("QUESTION ${i + 1} OF ${mode.size}")
        StatusPill("NO HINTS", colors.onSurfaceVariant)
    }
    ForgeProgressBar((i + 1f) / mode.size)
    var value by rememberSaveable(mode, run, i, stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue()) }
    var submitting by remember(mode, run, i) { mutableStateOf(false) }
    val active = q.validResponse(value.text.trim()) && !submitting
    fun commit() {
        if (submitting || !active) return
        submitting = true
        focus.clearFocus()
        val next = p.submitLinked(mode, run, i, value.text, System.currentTimeMillis())
        if (next == p) {
            submitting = false
            return
        }
        save(next)
        if (next.linked[mode].run > run) result()
    }
    Panel {
        Heading(q.prompt, 19)
        Code(q.code, header = "PYTHON")
        if (q.typed) {
            val expression = mode == MIXED
            OutlinedTextField(value = value, onValueChange = { next ->
                if (next.text.length <= 40 && next.text.all { it in ' '..'~' }) value = next
            }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                textStyle = LocalTextStyle.current.copy(fontFamily = mono, fontSize = 16.sp),
                label = { Text(if (expression) "Python expression" else "Your answer") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done, autoCorrectEnabled = false,
                    keyboardType = if (expression) KeyboardType.Ascii else KeyboardType.Number),
                keyboardActions = KeyboardActions(onDone = { focus.clearFocus() }))
            if (expression) {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf(".", "=", "<", "%", "_", " ", "(", ")", ",").forEach { key ->
                        Surface(onClick = {
                            val start = value.selection.min
                            val end = value.selection.max
                            val updated = value.text.replaceRange(start, end, key)
                            if (updated.length <= 40) value = TextFieldValue(updated, TextRange(start + 1))
                        }, color = colors.surfaceContainerHigh, shape = RoundedCornerShape(8.dp)) {
                            Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                                Text(if (key == " ") "␣" else key, fontFamily = mono, color = colors.secondary, fontSize = 18.sp)
                            }
                        }
                    }
                }
                Body("Enter only the missing expression. Spaces around symbols are optional.")
            }
        } else {
            q.choices.forEachIndexed { n, option ->
                val selected = value.text == option
                Surface(onClick = { value = TextFieldValue(option) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                    color = if (selected) colors.secondaryContainer else colors.surfaceContainerHigh,
                    border = BorderStroke(1.dp, if (selected) colors.secondary else colors.outlineVariant),
                    shape = RoundedCornerShape(12.dp)) {
                    Row(Modifier.padding(horizontal = 12.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Label(if (selected) "✓" else ('A' + n).toString(), if (selected) colors.secondary else colors.onSurfaceVariant)
                        Text(option, fontFamily = mono, fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
                            color = if (selected) colors.onSecondaryContainer else colors.onSurface)
                    }
                }
            }
        }
    }
    Button(onClick = ::commit, enabled = active, modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
        shape = RoundedCornerShape(14.dp)) {
        Text(if (i == mode.size - 1) "Submit round" else "Next question", fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
    Body("Each submitted answer is saved. You can leave and resume. Results appear after the last question.")
}

@Composable
internal fun LinkResults(p: Progress, mode: LinkMode, exit: () -> Unit, train: (String) -> Unit) {
    val record = p.linked[mode]
    StringHeader("Round review", exit)
    if (record.run == 0 || record.pending.isNotEmpty()) {
        Body("Finish the current round to review answers.")
        return
    }
    val items = remember(mode, record.run) { linkQuestions(mode, record.run - 1) }
    val score = record.scores.last()
    val passed = score >= mode.threshold
    val correct = items.indices.map { i -> items[i].accepts(record.last[i]) }
    val accent = if (passed) colors.tertiary else colors.primary
    Panel(accent = accent) {
        Label("${mode.title.uppercase()}   /   ROUND ${record.run}")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Heading("$score / ${mode.size}", 30)
            StatusPill(when {
                !passed -> "KEEP TRAINING"
                mode == PATTERNS -> "PERFECT"
                else -> "PASSED"
            }, accent)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            correct.forEachIndexed { i, ok ->
                val tone = if (ok) colors.tertiary else colors.error
                Column(Modifier.weight(1f).background(tone.copy(alpha = .12f), RoundedCornerShape(7.dp))
                    .padding(vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Label("${i + 1}", tone)
                    Text(if (ok) "✓" else "×", color = tone, fontWeight = FontWeight.Bold)
                }
            }
        }
        if (mode == MIXED) {
            val solves = items.indices.count { items[it].typed && correct[it] }
            Label("PYTHON BLANKS   $solves / 2", colors.secondary)
        }
        Body(when (mode) {
            MIXED -> when {
                !passed && !p.linked.passed -> "Score 8/10 to start the seven-day wait. Review the missed questions below."
                p.linked.retained -> "Your retention check is already complete."
                p.linked.ready(System.currentTimeMillis()) -> "Your seven-day check is ready."
                else -> "Retention opens ${linkedUnlockDate(p.linked)}. Retakes keep your first pass date."
            }
            PATTERNS -> if (record.perfect >= 3) "Recognition star earned. You have completed ${record.perfect} perfect rounds."
            else "Perfect rounds so far • ${record.perfect}. Earn the recognition star with three."
            RETENTION -> if (passed) "You solved fresh problems after seven days. Retention star earned."
            else "You need 4/5. Review the misses, then try new problems without another wait."
        })
        Action("Back to Linked Lists Mastery", exit)
    }
    Heading(if (score == mode.size) "How you solved them" else "Missed questions first", 19)
    items.indices.sortedBy { correct[it] }.forEach { i ->
        val q = items[i]
        val ok = correct[i]
        val name = mentalModels.first { it.id == "model.${q.lesson}" }.title
        Panel(accent = if (ok) colors.tertiary else colors.error) {
            Label("QUESTION ${i + 1}   /   ${if (ok) "CORRECT" else "MISSED"}", if (ok) colors.tertiary else colors.error)
            Heading(name, 18)
            Body(q.prompt, colors.onSurface)
            Code(q.code, header = "PYTHON")
            Label("YOUR ANSWER", colors.onSurfaceVariant)
            Body(record.last[i], if (ok) colors.tertiary else colors.error)
            if (!ok) {
                Label("CORRECT ANSWER")
                Body(q.answer, colors.onSurface)
            }
            Body(q.why)
            if (!ok) SecondaryAction("Practise this pattern") { train(q.lesson) }
        }
    }
    SecondaryAction("Return to Linked Lists Mastery", action = exit)
}
