package com.algoforge.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.algoforge.app.AdvancedLinkTopic.*
import kotlinx.coroutines.delay

private val advLinkInputSaver = listSaver<LinkInput, String>(
    save = { listOf(it.values.joinToString(), it.other.joinToString(), it.k.toString(), it.value.toString()) },
    restore = { LinkInput(parseNodes(it[0])!!, parseNodes(it[1])!!, it[2].toInt(), it[3].toInt()) }
)

@Composable
internal fun AdvancedLinkLab(lesson: Lesson, close: () -> Unit) {
    val topic = AdvancedLinkTopic.byId.getValue(lesson.id)
    var input by rememberSaveable(topic, stateSaver = advLinkInputSaver) { mutableStateOf(topic.sample) }
    var editing by rememberSaveable(topic) { mutableStateOf(false) }
    var python by rememberSaveable(topic) { mutableStateOf(false) }
    var step by rememberSaveable(topic) { mutableIntStateOf(0) }
    var quiz by rememberSaveable(topic) { mutableStateOf(false) }
    var mistake by rememberSaveable(topic) { mutableStateOf("") }
    var solved by rememberSaveable(topic) { mutableStateOf(false) }
    var playing by remember(topic) { mutableStateOf(false) }
    val trace = remember(topic, input) { advancedLinkTrace(topic, input) }
    val index = step.coerceIn(trace.steps.indices)
    val frame = trace.steps[index]
    val upcoming = trace.steps.getOrNull(index + 1)
    val move = upcoming?.move
    val end = upcoming == null
    fun go(to: Int, correct: Boolean = false) {
        playing = false
        quiz = false
        mistake = ""
        solved = correct
        step = to
    }
    fun use(example: LinkInput) {
        input = example
        go(0)
        editing = false
    }
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { playing = false }
    LaunchedEffect(playing, trace, index) {
        if (playing && !end) {
            delay(2000)
            step = index + 1
            if (step == trace.steps.lastIndex) playing = false
        }
    }

    Heading(lesson.title, 21)
    Panel(accent = colors.secondary) {
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = {
                if (playing) playing = false else {
                    go(index)
                    playing = true
                }
            }, enabled = !end && !quiz, modifier = Modifier.widthIn(min = 68.dp)) {
                Text(if (playing) "Pause" else "Play")
            }
            TextButton(onClick = { playing = false; editing = true }) { Text("Edit nodes") }
            TextButton(onClick = { use(if (input == topic.trap) topic.sample else topic.trap) }) {
                Text(if (input == topic.trap) "Original case" else "Tricky case")
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Label("STEP ${index + 1} / ${trace.steps.size}")
            ForgeProgressBar((index + 1f) / trace.steps.size, Modifier.weight(1f), colors.secondary, 4.dp)
        }
        LinkBoard(trace.values, frame)
        if (end) {
            Label("RESULT", colors.tertiary)
            Heading(trace.resultText, 20)
        }
        if (quiz && move != null) {
            AdvLinkPrediction(upcoming, move, mistake) { id ->
                if (id == move.target) go(index + 1, correct = true) else mistake = nodeName(id)
            }
        } else {
            if (solved) StatusPill("Correct", colors.tertiary)
            Code(frame.code)
            Body(frame.note, colors.onSurface)
        }
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton({ go(index - 1) }, enabled = index > 0) { Text("Back") }
            TextButton({ go(trace.steps.lastIndex) }, enabled = !end) { Text("Finish") }
            Button({ go(if (end) 0 else index + 1) }) {
                Text(when { end -> "Replay"; quiz -> "Show step"; else -> "Step" })
            }
        }
        if (move != null && !quiz) {
            SecondaryAction("Your turn", accent = colors.secondary.copy(alpha = .5f)) { playing = false; quiz = true }
        }
        if (!quiz) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton({ playing = false; python = !python }) { Text(if (python) "Hide Python" else "Show Python") }
                TextButton(onClick = close) { Text("Go to question") }
            }
            if (python) {
                val source = remember(topic, input) { advancedLinkPython(topic, input) }
                CopyablePython(source, advancedLinkModels.single { it.id == "model.${topic.id}" }.complexity)
            }
        }
    }
    Body(when (topic) {
        LRU -> "MRU sits on the left and LRU on the right. Hits promote to MRU; overflow evicts LRU."
        ADD -> "Digits are stored ones-place first. Keep looping until both chains and carry reach zero."
        else -> "Letters identify nodes. Numbers are values. S is a temporary dummy anchor."
    })
    if (editing) AdvancedLinkEditor(topic, input, { editing = false }, ::use)
}

@Composable
private fun AdvLinkPrediction(upcoming: LinkFrame, move: LinkMove, mistake: String, choose: (Int?) -> Unit) {
    Label("YOUR TURN   /   NEXT STEP", colors.primary)
    Code(upcoming.code)
    Heading("Where will ${move.name} point?", 18)
    if (mistake.isNotEmpty()) {
        StatusPill("Try again", colors.primary)
        Body(if (move.name.endsWith(".next"))
            "Trace the right-hand side before rewiring. The current diagram is still intact."
            else "Follow the code one pointer hop at a time.")
    }
    val choices = upcoming.next.keys.filter { it != DUMMY } + listOf(null)
    choices.chunked(4).forEach { group ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (id in group) {
                val name = nodeName(id)
                OutlinedButton(
                    onClick = { choose(id) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    shape = RoundedCornerShape(12.dp), contentPadding = PaddingValues(4.dp)
                ) {
                    Text(name, fontFamily = mono, fontWeight = FontWeight.Bold,
                        color = if (name == mistake) colors.primary else colors.secondary)
                }
            }
        }
    }
}

@Composable
private fun AdvancedLinkEditor(topic: AdvancedLinkTopic, initial: LinkInput, close: () -> Unit, apply: (LinkInput) -> Unit) {
    var first by rememberSaveable { mutableStateOf(initial.values.joinToString()) }
    var second by rememberSaveable { mutableStateOf(initial.other.joinToString()) }
    var param by rememberSaveable { mutableStateOf(initial.k.toString()) }
    var number by rememberSaveable { mutableStateOf(initial.value.toString()) }
    val a = parseNodes(first)
    val b = parseNodes(second)
    val k = param.trim().toIntOrNull()
    val v = number.trim().toIntOrNull()
    val input = if (a != null && b != null && k != null && v != null) LinkInput(a, b, k, v) else null
    val issue = when {
        a == null || b == null -> "Enter comma-separated integers."
        input == null -> "Enter a whole number in each parameter field."
        else -> topic.issue(input)
    }
    AlertDialog(
        onDismissRequest = close,
        title = { Heading("Edit nodes", 21) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Body(when (topic) {
                    ADD -> "Enter up to 5 digits (0–9) per number, ones place first."
                    LRU -> "Enter 1 to 8 cache keys (1–99) and capacity 1 to 4."
                    else -> "Enter up to 8 values from −99 to 99. Leave blank for empty."
                })
                AdvEditorField(when (topic) {
                    ADD -> "First number (ones first)"
                    LRU -> "Access key sequence"
                    else -> "Node values"
                }, first) { first = it }
                if (topic.hasOther) AdvEditorField("Second number (ones first)", second) { second = it }
                if (topic.parameter != null) AdvEditorField(when (topic) {
                    SUBLIST -> "Left position (1-based)"
                    KGROUP -> "Group size k"
                    ROTATE -> "Rotate right by k"
                    LRU -> "Cache capacity (1–4)"
                    else -> topic.parameter!!
                }, param) { param = it }
                if (topic.hasValue) AdvEditorField(if (topic == SUBLIST) "Right position (1-based)" else "Pivot value x", number) {
                    number = it
                }
                if (issue != null) Text(issue, color = colors.error, fontSize = 14.sp)
            }
        },
        confirmButton = {
            Button(onClick = { if (input != null && issue == null) apply(input) }, enabled = issue == null) {
                Text("Trace list")
            }
        },
        dismissButton = { TextButton(onClick = close) { Text("Cancel") } }
    )
}

@Composable
private fun AdvEditorField(name: String, value: String, update: (String) -> Unit) {
    OutlinedTextField(value, { if (it.length <= 64) update(it) }, modifier = Modifier.fillMaxWidth(),
        singleLine = true, label = { Text(name) }, textStyle = LocalTextStyle.current.copy(fontFamily = mono),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done, autoCorrectEnabled = false))
}
