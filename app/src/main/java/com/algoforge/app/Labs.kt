package com.algoforge.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import kotlinx.coroutines.delay

@Composable fun Lab(id:String) {
    when(id) {
        in modes -> LoopLab(id)
        in patternModes -> PatternLab(id)
        in searchModes -> SearchLab(id)
        in mapModes -> MapLab(id)
        in rangeModes -> RangeLab(id)
        in pointerModes -> PointerLab(id)
        "arrays.insert","arrays.delete" -> ShiftLab(id=="arrays.insert")
        "arrays.slice" -> SliceLab()
        "arrays.copy" -> CopyLab()
        "arrays.cost" -> CostLab()
    }
}

@Composable private fun ShiftLab(insert:Boolean) {
    var index by rememberSaveable { mutableIntStateOf(1) }
    var step by rememberSaveable { mutableIntStateOf(0) }
    var playing by remember { mutableStateOf(false) }
    val trace=remember(index){ frames(insert,index) }
    val row=trace[step]
    val last=step==trace.lastIndex
    LaunchedEffect(playing,index) {
        if(playing) {
            while(step<trace.lastIndex) { delay(850); step++ }
            playing=false
        }
    }
    Label("SHIFT LAB   /   $step OF ${trace.lastIndex}")
    Body("Choose an index. Play the moves or step through them.")
    Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
        for(i in 0..if(insert) 3 else 2) {
            FilterChip(selected=i==index,onClick={playing=false;step=0;index=i},label={Text("$i")})
        }
    }
    Code(if(insert)"a.insert($index, 7)" else "a.pop($index)")
    BoxWithConstraints(Modifier.fillMaxWidth().height(82.dp)) {
        val width=maxWidth/(if(insert) 4 else 3)
        row.indices.forEach { i ->
            Column(Modifier.offset(x=width*i).width(width),horizontalAlignment=Alignment.CenterHorizontally) {
                Box(Modifier.padding(3.dp).fillMaxWidth().height(52.dp).border(1.dp,colors.surfaceVariant,RoundedCornerShape(12.dp)))
                Label("$i",if(i==index) colors.primary else colors.onSurfaceVariant)
            }
        }
        row.filterNotNull().forEach { value ->
            key(value) {
                val position by animateDpAsState(width*row.indexOf(value),tween(380))
                val accent=when {
                    value==7 -> colors.primary
                    step>0 && trace[step-1].indexOf(value)!=row.indexOf(value) -> colors.secondary
                    else -> colors.surfaceVariant
                }
                Box(Modifier.offset(x=position).width(width).padding(3.dp).height(52.dp)
                    .background(accent,RoundedCornerShape(12.dp)),contentAlignment=Alignment.Center) {
                    Text("$value",fontFamily=mono,fontSize=20.sp,fontWeight=FontWeight.Bold,
                        color=if(accent==colors.surfaceVariant) colors.onSurface else colors.background)
                }
            }
        }
    }
    Body(when {
        last && insert -> "Place 7 at index $index. ${3-index} shifts in total."
        last -> "Drop the spare slot. ${2-index} shifts in total."
        step==0 && insert -> "A spare slot opens at the end."
        step==0 -> "Remove ${row[index]} at index $index first."
        step==1 && !insert -> "The gap is at index $index."
        else -> "Move ${row.first { it!=null && trace[step-1].indexOf(it)!=row.indexOf(it) }} one slot ${if(insert) "right" else "left"}."
    })
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
        TextButton(onClick={step--},enabled=step>0&&!playing){Text("Back")}
        Button(onClick={if(last) step=0;playing=!playing}){Text(if(playing)"Pause" else if(last)"Replay" else "Play")}
        TextButton(onClick={step++},enabled=!last&&!playing){Text("Step")}
    }
}

@Composable private fun SliceLab() {
    val values=listOf(2,5,8,9)
    var start by rememberSaveable {mutableIntStateOf(1)}
    var stop by rememberSaveable {mutableIntStateOf(3)}
    Label("SLICE LAB")
    Cells(values)
    Code("a[$start:$stop]  →  ${values.drop(start).take((stop-start).coerceAtLeast(0))}")
    Body("Start at $start")
    Slider(start.toFloat(),{start=kotlin.math.round(it).toInt()},valueRange=0f..4f,steps=3)
    Body("Stop before $stop")
    Slider(stop.toFloat(),{stop=kotlin.math.round(it).toInt()},valueRange=0f..4f,steps=3)
    Body(if(start>=stop)"The start has reached or passed the stop. The slice is empty." else "The last included index is ${stop-1}.")
}

@Composable private fun CopyLab() {
    var shared by rememberSaveable {mutableStateOf(true)}
    var changed by rememberSaveable {mutableStateOf(false)}
    Label("REFERENCE LAB")
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        FilterChip(shared,{shared=true},{Text("Alias")})
        FilterChip(!shared,{shared=false},{Text("Copy")})
    }
    Code("a = [2, 5]\nb = "+(if(shared)"a" else "a.copy()")+if(changed)"\nb[0] = 7" else "")
    Body("a   →   [${if(shared&&changed)7 else 2}, 5]",colors.secondary)
    Body("b   →   [${if(changed)7 else 2}, 5]",colors.primary)
    Action(if(changed)"Reset" else "Change b[0] to 7"){changed=!changed}
}

@Composable private fun CostLab() {
    var n by rememberSaveable {mutableIntStateOf(5)}
    Label("COST LAB    /    n = $n")
    Slider(n.toFloat(),{n=kotlin.math.round(it).toInt()},valueRange=2f..40f,steps=37)
    val shifts=n*(n-1)/2
    listOf("Read a[0]" to 1,"Insert at front" to n,"Remove all from front" to shifts).forEach { (op,count) ->
        Body("$op   ·   $count")
        LinearProgressIndicator(progress={count.toFloat()/maxOf(shifts,n)},modifier=Modifier.fillMaxWidth().height(8.dp),color=colors.secondary,trackColor=colors.surfaceVariant)
    }
    Body("Compare one indexed read with reference shifts. Bars scale to the largest count. Resizing is excluded.")
}

@Composable fun Coach(q:Question,p:Progress,save:(Progress)->Unit) {
    var level by rememberSaveable(q.id){mutableIntStateOf(0)}
    fun show(n:Int) {
        level=n
        if(n>(p.help[q.id]?:0)) save(p.copy(help=p.help+(q.id to n)))
    }
    if(level==0) {
        TextButton(onClick={show(1)}){Text("I don’t know where to start")}
    } else Panel {
        Label("BYTE   /   ${listOf("","FIRST QUESTION","CLUE","SOLUTION")[level]}")
        Body(when(level){1->q.guide;2->q.hint;else->q.answer+"  •  "+q.why},colors.onSurface)
        Row {
            TextButton(onClick={level=0}){Text("I’ll try it")}
            if(level<3) TextButton(onClick={show(level+1)}) {Text(if(level==1)"Another clue" else "Show solution")}
        }
    }
}
