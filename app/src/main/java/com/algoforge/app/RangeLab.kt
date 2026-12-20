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
import androidx.compose.ui.semantics.*
import androidx.compose.ui.graphics.luminance
import kotlin.math.roundToInt

@Composable private fun SelectionRow(a:List<Int>,chosen:Collection<Int>,tap:((Int)->Unit)?=null) {
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp)) {
        a.forEachIndexed { i,x ->
            val active=i in chosen
            val bg by androidx.compose.animation.animateColorAsState(if(active)colors.secondary else colors.surfaceVariant)
            Column(Modifier.weight(1f).then(if(tap==null) Modifier else Modifier
                .semantics {contentDescription="Index $i";selected=active}
                .clickable{tap(i)}),horizontalAlignment=Alignment.CenterHorizontally) {
                Box(Modifier.fillMaxWidth().heightIn(min=51.dp).background(bg,RoundedCornerShape(11.dp)),
                    contentAlignment=Alignment.Center) {
                    Text("$x",fontFamily=mono,fontSize=if(a.size>5)14.sp else 17.sp,
                        color=if(bg.luminance()>.35f) ink else Color.White)
                }
                Label(if(active)"·$i·" else "$i",if(active)colors.secondary else colors.onSurfaceVariant)
            }
        }
    }
}

@Composable private fun Playback(index:Int,total:Int,set:(Int)->Unit) {
    var playing by remember {mutableStateOf(false)}
    val end=index==total-1
    LaunchedEffect(playing,index,total) {
        if(playing) {
            if(end) playing=false else { delay(900);set(index+1) }
        }
    }
    Label("STEP ${index+1} OF $total")
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
        TextButton(onClick={set(index-1)},enabled=index>0&&!playing){Text("Back")}
        Button(onClick={if(end)set(0);playing=!playing},enabled=total>1) {
            Text(if(playing)"Pause" else if(end)"Replay" else "Play")
        }
        TextButton(onClick={set(index+1)},enabled=!end&&!playing){Text("Step")}
    }
}

@Composable fun RangeLab(id:String) {
    when(id) {
        "arrays.distinguish" -> { ContrastDrill();return }
        "arrays.growth" -> { GrowthLab();return }
    }
    val subset=id=="arrays.subsets"
    val bits=id in listOf("arrays.mask","arrays.sequence","arrays.subsets")
    var raw by rememberSaveable(id){mutableStateOf(if(subset)"2,2,4" else "3,-2,5,1")}
    var edit by rememberSaveable {mutableStateOf(false)}
    val a=remember(raw){raw.split(",").map{it.trim().toInt()}}
    Row(verticalAlignment=Alignment.CenterVertically) {
        Label(if(bits)"POSITION LAB" else "RANGE LAB")
        Spacer(Modifier.weight(1f))
        TextButton(onClick={edit=true}) {Text("Edit input")}
    }
    if(edit) {
        var text by rememberSaveable {mutableStateOf(raw)}
        val items=text.split(",")
        val valid=items.size<=5 && items.all{ (it.trim().toIntOrNull()?:10) in -9..9 }
        AlertDialog(onDismissRequest={edit=false},title={Text("Try another list")},text={
            Column {
                Body("Use 1–5 integers from −9 to 9, separated by commas. Repeats are welcome.")
                OutlinedTextField(text,{text=it.take(40)},label={Text("Values")},singleLine=true)
            }
        },confirmButton={TextButton(onClick={raw=text;edit=false},enabled=valid){Text("Apply")}},
            dismissButton={TextButton(onClick={edit=false}){Text("Cancel")}})
    }
    key(raw,id) {
        when {
            bits -> Choices(a,id)
            id=="arrays.range" || id=="arrays.prefix" -> Boundaries(a,id=="arrays.prefix")
            else -> AllRanges(a,id)
        }
    }
}

@Composable private fun Boundaries(a:List<Int>,sums:Boolean) {
    var start by rememberSaveable {mutableIntStateOf(if(a.size>1)1 else 0)}
    var stop by rememberSaveable {mutableIntStateOf(a.size)}
    var anchor by rememberSaveable {mutableIntStateOf(-1)}
    Body(if(anchor<0)"Tap two endpoints to highlight every item between them." else "Now tap the other endpoint. Tap again for a single item.")
    SelectionRow(a,(start until stop).toList()) { i ->
        if(anchor<0) {anchor=i;start=i;stop=i+1}
        else {start=minOf(i,anchor);stop=maxOf(i,anchor)+1;anchor=-1}
    }
    Code("a[$start:$stop] = ${a.subList(start,stop)}")
    if(sums) {
        val p=prefix(a)
        Label("PREFIX TABLE   /   P",colors.primary)
        SelectionRow(p,listOf(start,stop))
        Heading("P[$stop] − P[$start] = ${query(p,start,stop)}",19)
        Body("${p[stop]} − (${p[start]}) removes everything before index $start.")
        Code("P = [0]\nfor x in a:\n    P.append(P[-1] + x)\nanswer = P[$stop] - P[$start]")
    } else {
        Label("LENGTH   ${stop-start}   /   SUM   ${a.subList(start,stop).sum()}")
        Body("Include index $start through ${stop-1}. The Python stop $stop is excluded.")
    }
}

@Composable private fun AllRanges(a:List<Int>,id:String) {
    val fixed=id=="arrays.fixed"
    var width by rememberSaveable {mutableIntStateOf(minOf(2,a.size))}
    if(fixed) {
        Label("WINDOW WIDTH   $width")
        if(a.size>1) Slider(width.toFloat(),{width=it.roundToInt()},valueRange=1f..a.size.toFloat(),steps=a.size-2)
    }
    key(width) {
        val rows=remember{intervals(a.size,if(fixed)width else null)}
        var step by rememberSaveable {mutableIntStateOf(0)}
        val r=rows[step]
        val sum=a.slice(r).sum()
        SelectionRow(a,r.toList())
        Heading("a[${r.first}:${r.last+1}]   •   sum $sum",19)
        Body(when {
            fixed && step>0 -> {
                val old=a[r.first-1]
                "${sum+old-a[r.last]} − ($old) + (${a[r.last]}) = $sum"
            }
            fixed -> "Start with the first $width items."
            r.first==r.last -> "New start at ${r.first}. Reset the sum and add ${a[r.first]}."
            else -> "Extend right. ${sum-a[r.last]} + (${a[r.last]}) = $sum."
        })
        Playback(step,rows.size){step=it}
        if(id=="arrays.rangeTotals") {
            val reads=rows.take(step+1).sumOf{it.count()}
            val adds=step+1
            Label("WORK THROUGH THIS STEP")
            Body("Rescan • $reads ${if(reads==1)"value" else "values"}\nRunning sum • $adds ${if(adds==1)"addition" else "additions"}")
        }
        Code(if(fixed) "k = $width\ntotal = sum(a[:k])\nfor i in range(k, len(a)):\n    total += a[i] - a[i-k]"
             else "for l in range(len(a)):\n    total = 0\n    for r in range(l, len(a)):\n        total += a[r]\n        print(l, r + 1, total)")
    }
}

@Composable private fun Choices(a:List<Int>,id:String) {
    var mask by rememberSaveable {mutableIntStateOf(0)}
    val indices=selected(a.size,mask)
    val values=indices.map(a::get)
    val count=1 shl a.size
    Body("Tap values to include or skip their positions. The rightmost bit controls index 0.")
    SelectionRow(a,indices){mask=mask xor (1 shl it)}
    Heading("0b${mask.toString(2).padStart(a.size,'0')}   =   $mask",22)
    Label("INDICES   $indices")
    if(id=="arrays.subsets") {
        Code("members = "+if(values.isEmpty())"set()" else values.toSortedSet().joinToString(", ","{","}"))
        Body("$count position choices • ${1 shl a.distinct().size} subsets of distinct values. Repeated values collapse in a set.")
    } else {
        Code("sequence = $values")
        Body(when {
            indices.isEmpty()->"Empty subsequence. No positions selected."
            indices.last()-indices.first()+1==indices.size->"The chosen positions also form a contiguous subarray."
            else->"The chosen positions have gaps and still follow the original order."
        })
    }
    Playback(mask,count){mask=it}
    Code(if(id=="arrays.subsets") "members = {x for i, x in enumerate(a)\n           if mask & (1 << i)}"
         else "picked = [x for i, x in enumerate(a)\n          if mask & (1 << i)]")
}

@Composable private fun ContrastDrill() {
    var step by rememberSaveable {mutableIntStateOf(0)}
    var score by rememberSaveable {mutableIntStateOf(0)}
    var answer by rememberSaveable {mutableStateOf("")}
    val order=rememberSaveable { drills.indices.shuffled().toIntArray() }
    val q=drills[order[step]]
    Label("MIXED DRILL   /   ${step+1} OF ${drills.size}")
    Heading(q.prompt,19)
    if(answer.isBlank()) {
        listOf("Subarray","Subsequence","Subset").forEach { option ->
            OutlinedButton(onClick={if(answer.isBlank()){answer=option;if(option==q.answer) score++}},modifier=Modifier.fillMaxWidth()) {Text(option)}
        }
    } else {
        Body(if(answer==q.answer)"Correct • $answer" else "You chose $answer. The best fit is ${q.answer}.",
            if(answer==q.answer)colors.tertiary else colors.primary)
        Body(q.reason)
        Label("CORRECT   $score / ${step+1}")
        val end=step==drills.lastIndex
        Action(if(end)"Play again" else "Next prompt") {
            if(end) {step=0;score=0;order.shuffle()} else step++
            answer=""
        }
    }
}

@Composable private fun GrowthLab() {
    var n by rememberSaveable {mutableIntStateOf(5)}
    Label("ARRAY LENGTH   $n")
    Slider(n.toFloat(),{n=it.roundToInt()},valueRange=1f..20f,steps=18)
    val costs=listOf("Non-empty intervals" to n*(n+1)/2L,"Values read by rescanning" to directCost(n),
        "Position masks, including empty" to (1L shl n))
    val max=costs.maxOf{it.second}
    costs.forEach { (title,value) ->
        Body("$title   •   $value")
        LinearProgressIndicator(progress={value.toFloat()/max},modifier=Modifier.fillMaxWidth().height(8.dp),
            color=colors.secondary,trackColor=colors.surfaceVariant)
    }
    Body("Intervals grow quadratically. Reading every slice from scratch takes cubic work. Every extra position doubles the masks.")
    Code("ranges = n*(n+1)//2\nreads = n*(n+1)*(n+2)//6\nmasks = 1 << n")
}
