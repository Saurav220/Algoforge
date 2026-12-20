package com.algoforge.app

import android.content.ClipData
import android.content.ClipboardManager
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.algoforge.app.AdvancedTopic.*
import kotlin.math.roundToInt

@Composable
internal fun AdvancedLab(l: Lesson, close: () -> Unit) {
    val lesson = AdvancedTopic.byId.getValue(l.id)
    var topic by rememberSaveable(lesson) { mutableStateOf(lesson) }
    Heading(if (topic == lesson) l.title else "Compare • ${topic.tile}",20)
    Panel(accent = colors.secondary) {
        AdvancedPlayer(lesson,topic) { topic = it }
    }
    SecondaryAction(if (topic==lesson) "Go to question" else "Return to ${lesson.tile} question",action=close)
}

@Composable
internal fun AdvancedPlayer(lesson: AdvancedTopic, topic: AdvancedTopic, switch: (AdvancedTopic) -> Unit) {
    var comparing by rememberSaveable(lesson) { mutableStateOf(false) }
    var text by rememberSaveable(lesson) { mutableStateOf(lesson.sample.text) }
    var pattern by rememberSaveable(lesson) { mutableStateOf(lesson.sample.pattern) }
    var k by rememberSaveable(topic) { mutableIntStateOf(topic.sample.k) }
    var step by rememberSaveable(topic) { mutableIntStateOf(0) }
    var guess by rememberSaveable(topic) { mutableStateOf<Int?>(null) }
    var predicting by rememberSaveable(topic) { mutableStateOf(false) }
    var python by rememberSaveable(topic) { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    val input = AdvancedInput(text,pattern,k)
    val alternate = input==topic.trap
    fun reset() {
        guess=null
        predicting=false
        step=0
    }
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
        Label("TRACE LAB")
        Spacer(Modifier.weight(1f))
        TextButton(onClick={
            focus.clearFocus()
            val example=if (alternate) topic.sample else topic.trap
            text=example.text
            pattern=example.pattern
            k=example.k
            reset()
        }) { Text(if (alternate) "Original example" else "Try a tricky case") }
    }
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        LabText("Text",text,12,Modifier.weight(if (topic.usesPattern) 1.25f else 1f)) {
            text=it
            reset()
        }
        if (topic.usesPattern) LabText(if (topic==COVER) "Target" else "Pattern",pattern,6,Modifier.weight(1f)) {
            pattern=it
            reset()
        }
    }
    if (topic.usesPattern && pattern.isEmpty()) {
        Body("Enter a nonempty ${if (topic==COVER) "target" else "pattern"} to trace this example.")
        return
    }
    topic.parameter?.let { name ->
        val min = if (topic==ROLL) 1 else 0
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            StatusPill("$name   $k",colors.secondary)
            Slider(k.toFloat(),{
                val value=it.roundToInt()
                if (value!=k) { k=value; reset() }
            },Modifier.weight(1f),valueRange=min.toFloat()..5f,steps=4-min)
        }
    }
    val trace=remember(topic,input) { advancedTrace(topic,input) }
    val index=step.coerceIn(trace.steps.indices)
    val frame=trace.steps[index]
    val done=index==trace.steps.lastIndex
    val tapeLabel=when (topic) {
        BORDERS, PERIOD -> "TEXT   /   π BELOW"
        Z -> "TEXT   /   Z BELOW"
        Z_MATCH -> "PATTERN ◇ TEXT   /   Z BELOW"
        EXACT -> "VALID STARTS   /   END IN ORANGE"
        else -> "TEXT"
    }
    TraceTape(tapeLabel,trace.tape,frame.active,frame.cursor,if (topic==KMP) emptyList() else frame.table)
    if (topic==KMP) TraceTape("PATTERN   /   π BELOW",pattern,0 until frame.matched,null,frame.table)
    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
        Label("${index+1} / ${trace.steps.size}",colors.onSurfaceVariant)
        ForgeProgressBar((index+1f)/trace.steps.size,Modifier.weight(1f),colors.secondary,4.dp)
    }
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween) {
        TextButton({ focus.clearFocus(); step=index-1 },enabled=index>0) { Text("Back") }
        TextButton({ focus.clearFocus(); step=trace.steps.lastIndex },enabled=!done) { Text("Finish") }
        Button(onClick={
            focus.clearFocus()
            if (done) reset() else step=index+1
        }) { Text(if (done) "Replay" else "Step") }
    }
    Heading(frame.title,18)
    Body(frame.note)
    if (done) {
        val correct=guess==trace.answer
        Surface(color=colors.surfaceContainerHigh,shape=RoundedCornerShape(12.dp),modifier=Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                Label(when {
                    guess==null -> "RESULT"
                    correct -> "CORRECT   •   $guess"
                    else -> "YOUR GUESS   $guess   /   ANSWER   ${trace.answer}"
                },if (correct) colors.tertiary else colors.primary)
                Heading(trace.summary,17)
            }
        }
    }
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
        if (!done) TextButton(onClick={ predicting=!predicting; focus.clearFocus() }) {
            Text(if (predicting) "Hide guess" else if (guess==null) "Predict" else "Guess • $guess")
        }
        TextButton({ python=!python; focus.clearFocus() }) {
            Text(if (python) "Hide Python" else "Show Python")
        }
    }
    if (predicting && !done) {
        Body(trace.question,colors.onSurface)
        Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            val answers=remember(topic,input) { trace.predictions() }
            answers.forEach { answer ->
                ForgeChip(answer==guess,{ guess=answer; predicting=false },answer.toString(),Modifier.weight(1f))
            }
        }
        Label("CHECK YOUR GUESS AT THE END")
    }
    if (done && topic in searchTopics) {
        SecondaryAction("Compare searches") { comparing = true }
    }
    if (comparing) CompareSearches(input,topic,{ comparing=false }) { method ->
        comparing=false
        switch(method)
        reset()
    }
    if (python) PythonExample(topic,input)
}

@Composable
private fun CompareSearches(input: AdvancedInput, current: AdvancedTopic, close: () -> Unit, switch: (AdvancedTopic) -> Unit) {
    val methods = remember(input) { compareSearches(input) }
    AlertDialog(
        onDismissRequest = close,
        title = { Heading("Same text, three searches",20) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                Body("Find ‘${input.pattern}’ in ‘${input.text}’. All starts are zero-based.")
                methods.forEach { method ->
                    HorizontalDivider(color=colors.outlineVariant)
                    Heading(method.topic.tile,17)
                    Label("STARTS   ${method.starts}")
                    Body(method.detail)
                    if (method.topic!=current) {
                        SecondaryAction("Trace ${method.topic.tile}") { switch(method.topic) }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick=close) { Text("Done") } }
    )
}

@Composable
private fun LabText(name:String, text:String, max:Int, modifier:Modifier, onChange:(String)->Unit) {
    val focus = LocalFocusManager.current
    var limited by remember { mutableStateOf(false) }
    Column(modifier) {
        OutlinedTextField(value=text,onValueChange={ value ->
            val clean=value.filter { it in ' '..'~' }.take(max)
            limited=clean!=value
            if (clean!=text) onChange(clean)
        },label={ Text(name) },singleLine=true,modifier=Modifier.fillMaxWidth(),
            keyboardOptions=KeyboardOptions(imeAction=ImeAction.Done,autoCorrectEnabled=false),
            keyboardActions=KeyboardActions(onDone={ focus.clearFocus() }),
            textStyle=LocalTextStyle.current.copy(fontFamily=mono,fontSize=15.sp))
        if (limited) Text("Up to $max printable ASCII characters.",color=colors.primary,fontSize=12.sp)
    }
}

@Composable
private fun TraceTape(label:String, text:String, active:IntRange, cursor:Int?, table:List<Int?>) {
    Column(verticalArrangement=Arrangement.spacedBy(5.dp)) {
        Label(label,colors.onSurfaceVariant)
        if (text.isEmpty()) Body("Empty text")
        else BoxWithConstraints(Modifier.fillMaxWidth()) {
            // Split long combined Z inputs into rows rather than hiding the active index offscreen.
            val cell=with(LocalDensity.current) { 25.sp.toDp() }
            val capacity=(maxWidth/cell).toInt().coerceIn(1,12)
            val rows=(text.length+capacity-1)/capacity
            val columns=(text.length+rows-1)/rows
            Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
                text.indices.chunked(columns).forEach { group ->
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(3.dp)) {
                        group.forEach { i ->
                            val selected=i in active
                            val focused=i==cursor
                            val value=table.getOrNull(i)
                            val letter=if (text[i]==' ') "␣" else text[i].toString()
                            val tint=if (selected) colors.onSecondary else colors.onSurface
                            val shape=RoundedCornerShape(7.dp)
                            Column(Modifier.weight(1f).clearAndSetSemantics {
                                contentDescription=buildString {
                                    append("Index $i, $letter")
                                    if (selected) append(", selected")
                                    if (focused) append(", current")
                                    if (value!=null) append(", table value $value")
                                }
                            },horizontalAlignment=Alignment.CenterHorizontally) {
                                Text("$i",fontSize=11.sp,fontFamily=mono,
                                    color=if (focused) colors.primary else colors.onSurfaceVariant)
                                Box(Modifier.fillMaxWidth()
                                    .background(if (selected) colors.secondary else colors.surfaceContainerHigh,shape)
                                    .then(if (focused) Modifier.border(2.dp,colors.primary,shape) else Modifier)
                                    .padding(vertical=5.dp),contentAlignment=Alignment.Center) {
                                    Text(letter,color=tint,fontSize=17.sp,fontWeight=FontWeight.SemiBold,fontFamily=mono)
                                }
                                if (table.isNotEmpty()) Text(value?.toString() ?: "·",
                                    fontFamily=mono,fontSize=13.sp,color=if (focused) colors.primary else colors.secondary)
                            }
                        }
                        repeat(columns-group.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun PythonExample(topic:AdvancedTopic,input:AdvancedInput) {
    val model=advancedModels.first { it.id=="model.${topic.id}" }
    val source=remember(topic,input) { pythonExample(topic,input) }
    CopyablePython(source,model.complexity)
}

@Composable
internal fun CopyablePython(source: String, complexity: String) {
    val context=LocalContext.current
    var copied by remember(source) { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween) {
        Label("YOUR EXAMPLE")
        TextButton(onClick={
            context.getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("Python",source))
            copied=true
        }) { Text(if (copied) "Copied ✓" else "Copy code") }
    }
    Code(source,header="PYTHON",scrollLines=true)
    Body(complexity)
}
