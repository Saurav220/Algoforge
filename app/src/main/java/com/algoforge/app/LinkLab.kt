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
import com.algoforge.app.LinkTopic.*
import kotlinx.coroutines.delay

private val linkInputSaver = listSaver<LinkInput,String>(
    save = { listOf(it.values.joinToString(),it.other.joinToString(),it.k.toString(),it.value.toString()) },
    restore = { LinkInput(parseNodes(it[0])!!,parseNodes(it[1])!!,it[2].toInt(),it[3].toInt()) }
)

@Composable
internal fun LinkLab(lesson: Lesson, close: () -> Unit) {
    val topic = LinkTopic.byId.getValue(lesson.id)
    var input by rememberSaveable(topic,stateSaver=linkInputSaver) { mutableStateOf(topic.sample) }
    var editing by rememberSaveable(topic) { mutableStateOf(false) }
    var python by rememberSaveable(topic) { mutableStateOf(false) }
    var step by rememberSaveable(topic) { mutableIntStateOf(0) }
    var quiz by rememberSaveable(topic) { mutableStateOf(false) }
    var mistake by rememberSaveable(topic) { mutableStateOf("") }
    var solved by rememberSaveable(topic) { mutableStateOf(false) }
    var playing by remember(topic) { mutableStateOf(false) }
    val trace = remember(topic,input) { linkTrace(topic,input) }
    val index = step.coerceIn(trace.steps.indices)
    val frame = trace.steps[index]
    val upcoming = trace.steps.getOrNull(index+1)
    val move = upcoming?.move
    val end = upcoming==null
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
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { playing=false }
    LaunchedEffect(playing,trace,index) {
        if (playing && !end) {
            delay(2000)
            step = index+1
            if (step==trace.steps.lastIndex) playing=false
        }
    }

    Heading(lesson.title,21)
    Panel(accent=colors.secondary) {
        FlowRow(Modifier.fillMaxWidth(),
            horizontalArrangement=Arrangement.SpaceBetween) {
            TextButton(onClick={
                if (playing) playing=false else {
                    go(index)
                    playing=true
                }
            },enabled=!end && !quiz,modifier=Modifier.widthIn(min=68.dp)) {
                Text(if (playing) "Pause" else "Play")
            }
            TextButton(onClick={ playing=false; editing=true }) { Text("Edit nodes") }
            TextButton(onClick={ use(if (input==topic.trap) topic.sample else topic.trap) }) {
                Text(if (input==topic.trap) "Original case" else "Tricky case")
            }
        }
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            Label("STEP ${index+1} / ${trace.steps.size}")
            ForgeProgressBar((index+1f)/trace.steps.size,Modifier.weight(1f),colors.secondary,4.dp)
        }
        LinkBoard(trace.values,frame)
        if (end) {
            Label("RESULT",colors.tertiary)
            Heading(trace.result(topic),20)
        }
        if (quiz && move!=null) {
            LinkPrediction(upcoming,move,mistake) { id ->
                if (id==move.target) go(index+1,correct=true) else mistake=nodeName(id)
            }
        } else {
            if (solved) StatusPill("Correct",colors.tertiary)
            Code(frame.code)
            Body(frame.note,colors.onSurface)
        }
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
            horizontalArrangement=Arrangement.SpaceBetween) {
            TextButton({ go(index-1) },enabled=index>0) { Text("Back") }
            TextButton({ go(trace.steps.lastIndex) },enabled=!end) { Text("Finish") }
            Button({ go(if (end) 0 else index+1) }) {
                Text(when { end -> "Replay"; quiz -> "Show step"; else -> "Step" })
            }
        }
        if (move!=null && !quiz) {
            SecondaryAction("Your turn",accent=colors.secondary.copy(alpha=.5f)) { playing=false; quiz=true }
        }
        if (!quiz) {
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
                horizontalArrangement=Arrangement.SpaceBetween) {
                TextButton({ playing=false; python=!python }) { Text(if (python) "Hide Python" else "Show Python") }
                TextButton(onClick=close) { Text("Go to question") }
            }
            if (python) {
                val source = remember(topic,input) { linkPython(topic,input) }
                CopyablePython(source,linkModels.single { it.id=="model.${topic.id}" }.complexity)
            }
        }
    }
    Body("Letters identify nodes. Numbers are values. " +
        if (DUMMY in frame.next) "S is a temporary dummy. Follow the arrows from S to see the output."
        else "Follow the arrows to read next. A letter at the end of a row points to that same node.")
    if (editing) LinkEditor(topic,input,{ editing=false },::use)
}

@Composable
private fun LinkPrediction(upcoming: LinkFrame, move: LinkMove, mistake: String, choose: (Int?) -> Unit) {
    Label("YOUR TURN   /   NEXT STEP",colors.primary)
    Code(upcoming.code)
    Heading("Where will ${move.name} point?",18)
    if (mistake.isNotEmpty()) {
        StatusPill("Try again",colors.primary)
        Body(when {
            move.name=="$mistake.next" -> "That would create a self-loop. Trace the right side of the assignment."
            move.name.endsWith(".next") -> "Follow the right side before changing any arrow. The current diagram is still intact."
            else -> "Start from the current pointer and follow the code one hop at a time."
        })
    }
    val choices = upcoming.next.keys.filter { it!=DUMMY } + listOf(null)
    choices.chunked(4).forEach { group ->
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
            for (id in group) {
                val name = nodeName(id)
                OutlinedButton(
                    onClick={ choose(id) },modifier=Modifier.weight(1f).heightIn(min=48.dp),
                    shape=RoundedCornerShape(12.dp),contentPadding=PaddingValues(4.dp)
                ) {
                    Text(name,fontFamily=mono,fontWeight=FontWeight.Bold,
                        color=if (name==mistake) colors.primary else colors.secondary)
                }
            }
        }
    }
}

@Composable
private fun LinkEditor(topic: LinkTopic, initial: LinkInput, close: () -> Unit, apply: (LinkInput) -> Unit) {
    var first by rememberSaveable { mutableStateOf(initial.values.joinToString()) }
    var second by rememberSaveable { mutableStateOf(initial.other.joinToString()) }
    var param by rememberSaveable { mutableStateOf(initial.k.toString()) }
    var number by rememberSaveable { mutableStateOf(initial.value.toString()) }
    val a = parseNodes(first)
    val b = parseNodes(second)
    val k = param.trim().toIntOrNull()
    val v = number.trim().toIntOrNull()
    val input = if (a!=null && b!=null && k!=null && v!=null) LinkInput(a,b,k,v) else null
    val issue = when {
        a==null || b==null -> "Use up to 8 comma-separated integers from −99 to 99 per list."
        input==null -> "Enter a whole number in each parameter field."
        else -> topic.issue(input)
    }
    AlertDialog(
        onDismissRequest=close,
        title={ Heading("Edit nodes",21) },
        text={
            Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                Body("Enter up to 8 values per list, from −99 to 99. Leave a list blank for None.")
                EditorField(when (topic) {
                    MERGE -> "Left list"
                    INTERSECTION -> "First list"
                    else -> "Node values"
                },first) { first=it }
                if (topic.hasOther) EditorField(if (topic==MERGE) "Right list" else "Second list’s own prefix",second) {
                    second=it
                }
                if (topic.hasValue) EditorField(if (topic==INSERT) "New value" else "Target value",number) { number=it }
                if (topic==CYCLE || topic==INTERSECTION) {
                    Body(if (topic==CYCLE) "Where does the tail point?"
                        else "Which first-list node follows the second prefix? None keeps the lists separate.")
                    FlowRow(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                        ForgeChip(k==-1,{ param="-1" },"None")
                        a?.forEachIndexed { i,x ->
                            ForgeChip(k==i,{ param=i.toString() },"${nodeName(i)} ($x)")
                        }
                    }
                } else if (topic.parameter!=null) EditorField(when (topic) {
                    NTH -> "n from the end (1 = last)"
                    INSERT -> "Gap index (0 = front)"
                    else -> "Index (0 = head)"
                },param) { param=it }
                if (issue!=null) Text(issue,color=colors.error,fontSize=14.sp)
            }
        },
        confirmButton={
            Button(onClick={ if (input!=null && issue==null) apply(input) },enabled=issue==null) { Text("Trace list") }
        },
        dismissButton={ TextButton(onClick=close) { Text("Cancel") } }
    )
}

@Composable
private fun EditorField(name: String, value: String, update: (String) -> Unit) {
    OutlinedTextField(value,{ if (it.length<=64) update(it) },modifier=Modifier.fillMaxWidth(),
        singleLine=true,label={ Text(name) },textStyle=LocalTextStyle.current.copy(fontFamily=mono),
        keyboardOptions=KeyboardOptions(imeAction=ImeAction.Done,autoCorrectEnabled=false))
}
