package com.algoforge.app

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlinx.coroutines.delay

private fun snippet(id:String)=when(id) {
    "arrays.forward" -> "for x in a:\n    print(x)"
    "arrays.backward" -> "for i in range(len(a)-1, -1, -1):\n    print(a[i])"
    "arrays.indices" -> "for i in range(len(a)):\n    print(i, a[i])"
    "arrays.enumerate" -> "for i, x in enumerate(a):\n    print(i, x)"
    "arrays.extrema" -> "low = high = a[0]\nfor x in a:\n    low = min(low, x)\n    high = max(high, x)"
    "arrays.count" -> "hits = 0\nfor x in a:\n    if x == target: hits += 1"
    "arrays.search" -> "found = -1\nfor i, x in enumerate(a):\n    if x == target:\n        found = i\n        break"
    "arrays.second" -> "high = second = None\nfor x in a:\n    if high is None or x > high:\n        second, high = high, x\n    elif x < high and (second is None or x > second):\n        second = x"
    else -> "total = 0\nfor x in a:\n    total += x"
}

@Composable fun LoopLab(id:String) {
    var raw by rememberSaveable { mutableStateOf("4, 3, 7, 7, 5") }
    var target by rememberSaveable { mutableIntStateOf(3) }
    var edit by rememberSaveable { mutableStateOf(false) }
    var step by rememberSaveable { mutableIntStateOf(0) }
    var playing by remember { mutableStateOf(false) }
    val values=remember(raw) { raw.split(",").map { it.trim().toInt() } }
    val visits=remember(raw,target,id) { trace(id,values,target) }
    val current=visits.getOrNull(step-1)
    val finished=step==visits.size
    val needsTarget=id=="arrays.count" || id=="arrays.search"
    LaunchedEffect(playing,raw,target) {
        if(playing) {
            while(step<visits.size) { delay(1000); step++ }
            playing=false
        }
    }
    Row(verticalAlignment=Alignment.CenterVertically) {
        Label("LOOP LAB   /   $step OF ${visits.size}")
        Spacer(Modifier.weight(1f))
        TextButton(onClick={playing=false;edit=true}){Text("Edit input")}
    }
    if(edit) {
        var numbers by rememberSaveable {mutableStateOf(raw)}
        var goal by rememberSaveable {mutableStateOf(target.toString())}
        val parts=numbers.split(",")
        val valid=parts.size<=5 && parts.all { (it.trim().toIntOrNull()?:100) in -9..99 } &&
            (!needsTarget || (goal.toIntOrNull()?:100) in -9..99)
        AlertDialog(onDismissRequest={edit=false},title={Text("Try your own array")},text={
            Column(verticalArrangement=Arrangement.spacedBy(10.dp)) {
                Body("Enter 1–5 integers from −9 to 99, separated by commas.")
                OutlinedTextField(numbers,{numbers=it.take(40)},singleLine=true,label={Text("Values")})
                if(needsTarget) OutlinedTextField(goal,{goal=it.take(3)},singleLine=true,label={Text("Target")})
            }
        },confirmButton={TextButton(enabled=valid,onClick={
            step=0;raw=numbers;if(needsTarget) target=goal.toInt();edit=false
        }) { Text("Apply") }},dismissButton={TextButton(onClick={edit=false}){Text("Cancel")}})
    }
    if(needsTarget) Label("TARGET   $target",colors.primary)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val slot=(maxWidth+6.dp)/values.size
        val offset by animateDpAsState(slot*(current?.index?:visits.first().index),tween(330))
        if(current!=null) Box(Modifier.offset(x=offset).width(slot-6.dp),contentAlignment=Alignment.Center){
            Text("▼",color=colors.primary,fontSize=14.sp)
        }
        Box(Modifier.padding(top=22.dp)){Cells(values,current?.index?:-1)}
    }
    val state=when(id) {
        "arrays.extrema"->"low = ${current?.low?:values.first()}    high = ${current?.high?:values.first()}"
        "arrays.second"->"high = ${current?.high?:"None"}    second = ${current?.second?:"None"}"
        "arrays.count"->"hits = ${current?.count?:0}"
        "arrays.search"->"found = ${current?.found?:-1}"
        "arrays.traversal","arrays.debug"->"total = ${current?.sum?:0}"
        else->"Visited   "+visits.take(step).joinToString("  "){values[it.index].toString()}
    }
    Text(state,fontFamily=mono,color=colors.secondary,fontSize=16.sp)
    if(current==null) Body("Predict the first visit, then step through the loop.")
    else {
        val x=values[current.index]
        val note=when(id) {
            "arrays.search"->if(x==target)"Match. Stop here." else if(finished)"No match." else "Keep looking."
            "arrays.count"->if(x==target)"Add one hit." else "Skip this value."
            "arrays.second"->when {
                step==1->"First leader."
                x==visits[step-2].high->"Skip the tie."
                x>visits[step-2].high->"Promote the old high."
                current.second!=visits[step-2].second->"New runner-up."
                else->"No change."
            }
            "arrays.debug"->"Resetting inside would give $x."
            "arrays.traversal"->"${current.sum-x} + ($x) = ${current.sum}"
            else->if(finished)"Scan complete." else "Next index is ${visits[step].index}."
        }
        Body("Index ${current.index}  •  Value $x\n$note")
    }
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
        TextButton(onClick={step--},enabled=step>0&&!playing){Text("Back")}
        Button(onClick={if(finished)step=0;playing=!playing}) {Text(if(playing)"Pause" else if(finished)"Replay" else "Play")}
        TextButton(onClick={step++},enabled=!finished&&!playing){Text("Step")}
    }
    Code(snippet(id))
}
