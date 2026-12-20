package com.algoforge.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun StringLab(id: String) {
    val sample = when (id) {
        "strings.slice" -> "planet"
        "strings.build" -> "forge"
        "strings.clean" -> "A-b_9"
        "strings.counts" -> "swiss"
        "strings.mirror" -> "radar"
        "strings.anagram" -> "silent"
        "strings.subseq" -> "axbyc"
        "strings.unique" -> "abba"
        "strings.matches" -> "abab"
        else -> "aaabbc"
    }
    var s by rememberSaveable(id) { mutableStateOf(sample) }
    var target by rememberSaveable(id) { mutableStateOf(when (id) {
        "strings.anagram" -> "listen"
        "strings.subseq" -> "abc"
        else -> "ab"
    }) }
    var step by rememberSaveable(id) { mutableIntStateOf(0) }
    var lo by rememberSaveable(id) { mutableFloatStateOf(1f) }
    var hi by rememberSaveable(id) { mutableFloatStateOf(4f) }
    fun clean(value: String) = value.filter { it in ' '..'~' }.take(8)
    Label("STRING LAB   /   UP TO 8 ASCII CHARACTERS")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(s, { s=clean(it); step=0 }, label={ Text("Source") },
            singleLine=true, modifier=Modifier.weight(1f))
        if (id in setOf("strings.anagram","strings.subseq","strings.matches")) {
            OutlinedTextField(target, { target=clean(it); step=0 }, label={ Text("Target") },
                singleLine=true, modifier=Modifier.weight(1f))
        }
    }
    if (id=="strings.matches" && target.isEmpty()) {
        Body("Enter a target to set the window width.")
        return
    }
    if (id=="strings.slice") {
        RangeSlider(lo..hi, { lo=it.start; hi=it.endInclusive }, valueRange=0f..8f, steps=7)
    }
    val frames = stringTrace(id,s,target,lo.toInt(),hi.toInt())
    val frame = frames[step.coerceIn(frames.indices)]
    if (s.isNotEmpty()) Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp)) {
        s.forEachIndexed { i,c ->
            val on = i in frame.active
            Column(Modifier.weight(1f).background(if (on) colors.secondary else colors.surfaceContainerHigh,
                RoundedCornerShape(8.dp)).padding(vertical=6.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                val tint = if (on) colors.onSecondary else colors.onSurface
                Text(if (c==' ') "␣" else c.toString(), fontFamily=mono,color=tint,fontSize=18.sp)
                Text(i.toString(),fontFamily=mono,color=tint,fontSize=11.sp)
            }
        }
    }
    Body(frame.note)
    Code(frame.result.ifEmpty { "''" },header="STATE   /   ${step+1} OF ${frames.size}")
    if (frames.size>1) Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
        TextButton({ step-- },enabled=step>0) { Text("Back") }
        TextButton({ step=frames.lastIndex },enabled=step<frames.lastIndex) { Text("Finish") }
        Button({ step=if (step==frames.lastIndex) 0 else step+1 }) {
            Text(if (step==frames.lastIndex) "Replay" else "Step")
        }
    }
    val model = stringModels.first { it.id=="model.$id" }
    var code by rememberSaveable(id) { mutableStateOf(false) }
    TextButton({ code=!code }) { Text(if (code) "Hide Python" else "Show Python") }
    if (code) {
        Code(model.template,header="PYTHON")
        Body(model.complexity)
    }
}
