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

private val pointerCode=mapOf(
    "swap" to "if len(a) > 1:\n    a[0], a[-1] = a[-1], a[0]",
    "flip" to "l, r = 0, len(a) - 1\nwhile l < r:\n    a[l], a[r] = a[r], a[l]\n    l += 1\n    r -= 1",
    "rotate" to "def flip(l, r):\n    while l < r:\n        a[l], a[r] = a[r], a[l]\n        l += 1\n        r -= 1\nif a:\n    k %= len(a)\n    flip(0, len(a)-1)\n    flip(0, k-1)\n    flip(k, len(a)-1)",
    "brute" to "def pair(a, target):\n    for i in range(len(a)):\n        for j in range(i+1, len(a)):\n            if a[i]+a[j] == target:\n                return i, j\n    return None",
    "pairs" to "def pair(a, target):\n    l, r = 0, len(a)-1\n    while l < r:\n        s = a[l] + a[r]\n        if s == target: return l, r\n        if s < target: l += 1\n        else: r -= 1\n    return None",
    "zeros" to "w = 0\nfor r, x in enumerate(a):\n    if x != 0:\n        a[w], a[r] = a[r], a[w]\n        w += 1",
    "compact" to "w = 0\nfor x in a:\n    if x > 0:\n        a[w] = x\n        w += 1",
    "dedup" to "w = 0\nfor x in a:\n    if w == 0 or a[w-1] != x:\n        a[w] = x\n        w += 1",
    "remove" to "w = 0\nfor x in a:\n    if x != target:\n        a[w] = x\n        w += 1"
)

@Composable private fun PointerRow(frames:List<PointerFrame>,step:Int,brute:Boolean) {
    val f=frames[step]
    val positions=remember(frames,step) {
        val order=f.row.indices.toMutableList()
        frames.take(step+1).filter{it.swapped}.forEach { java.util.Collections.swap(order,it.i,it.j) }
        order
    }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val width=maxWidth/f.row.size
        val labels=when {
            f.kept!=null->"R" to "W"
            brute->"i" to "j"
            else->"L" to "R"
        }
        f.row.indices.forEach { i ->
            val tag=when {
                i==f.i && i==f.j -> "R/W"
                i==f.i -> labels.first
                i==f.j -> labels.second
                else -> " "
            }
            Column(Modifier.offset(x=width*i).width(width),horizontalAlignment=Alignment.CenterHorizontally) {
                Box(Modifier.height(30.dp),contentAlignment=Alignment.Center) {
                    Label(tag,if(i==f.i) colors.primary else colors.secondary)
                }
                Spacer(Modifier.height(59.dp))
                Label("$i",colors.onSurfaceVariant)
            }
        }
        positions.indices.forEach { original ->
            key(original) {
                val i=positions.indexOf(original)
                val x by animateDpAsState(width*i,tween(370))
                val active=i==f.i || i==f.j
                val color=when {
                    f.found && active -> colors.tertiary
                    i==f.i->colors.primary
                    i==f.j->colors.secondary
                    else->colors.surfaceVariant
                }
                Box(Modifier.offset(x=x,y=30.dp).width(width).padding(horizontal=3.dp).height(54.dp)
                    .background(color,RoundedCornerShape(12.dp)),contentAlignment=Alignment.Center) {
                    Text(f.row[i].toString(),fontFamily=mono,fontSize=17.sp,fontWeight=FontWeight.Bold,
                        color=if(active) colors.background else colors.onSurface)
                }
            }
        }
    }
}

@Composable fun PointerLab(id:String) {
    val mode=id.substringAfter('.')
    val compare=mode in listOf("brute","pairs","choose")
    val sorted=compare || mode=="dedup"
    var raw by rememberSaveable(id){mutableStateOf(when {
        compare -> "1,2,4,6,9"
        mode=="dedup" -> "1,1,2,2,4"
        mode=="zeros" -> "0,3,0,1,2"
        mode=="compact" -> "-1,4,0,7,-2"
        mode=="remove" -> "3,1,3,2,3"
        else -> "1,2,3,4,5"
    })}
    var arg by rememberSaveable(id){mutableIntStateOf(if(compare) 8 else if(mode=="remove") 3 else 2)}
    var brute by rememberSaveable(id){mutableStateOf(mode=="brute")}
    var edit by rememberSaveable {mutableStateOf(false)}
    var step by rememberSaveable {mutableIntStateOf(0)}
    var play by remember {mutableStateOf(false)}
    val values=remember(raw){raw.split(",").map{it.trim().toInt()}}
    val algorithm=if(compare) (if(brute)"brute" else "pairs") else mode
    val frames=remember(algorithm,raw,arg){pointerTrace("arrays.$algorithm",values,arg)}
    val frame=frames[step]
    val end=step==frames.lastIndex
    val param=when {
        compare || mode=="remove" -> "Target"
        mode=="rotate" -> "Right shift"
        else -> null
    }
    LaunchedEffect(play,frames) {
        if(play) {
            while(step<frames.lastIndex) {delay(1100);step++}
            play=false
        }
    }
    Row(verticalAlignment=Alignment.CenterVertically) {
        Label("STEP ${step+1} / ${frames.size}")
        Spacer(Modifier.weight(1f))
        TextButton(onClick={play=false;edit=true}){Text("Edit input")}
    }
    if(edit) {
        var text by rememberSaveable {mutableStateOf(raw)}
        var num by rememberSaveable {mutableStateOf(arg.toString())}
        val items=text.split(",").map{it.trim().toIntOrNull()?:100}
        val valid=items.size<=5 && items.all{it in -9..99} &&
            (!sorted || items.zipWithNext().all{it.first<=it.second}) &&
            (param==null || (num.toIntOrNull()?:1000) in (if(mode=="rotate")0..999 else -99..198))
        AlertDialog(onDismissRequest={edit=false},title={Text("Try another array")},text={
            Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                Body("Enter 1–5 integers from −9 to 99 separated by commas."+if(sorted)" Use ascending order. Ties are allowed." else "")
                OutlinedTextField(text,{text=it.take(40)},label={Text("Values")},singleLine=true)
                if(param!=null) OutlinedTextField(num,{num=it.take(4)},label={Text(if(mode=="rotate")"Right shift (0–999)" else "Target (−99 to 198)")},singleLine=true)
            }
        },confirmButton={TextButton(enabled=valid,onClick={step=0;raw=text;if(param!=null)arg=num.toInt();edit=false}){Text("Apply")}},
            dismissButton={TextButton(onClick={edit=false}){Text("Cancel")}})
    }
    if(param!=null) Label("$param   $arg",colors.primary)
    if(compare) {
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            FilterChip(brute,{play=false;step=0;brute=true},{Text("Brute force")})
            FilterChip(!brute,{play=false;step=0;brute=false},{Text("Two pointers")})
        }
    }
    PointerRow(frames,step,brute)
    if(frame.kept!=null) {
        Label("KEPT   ${frame.row.take(frame.kept)}")
        if(!end) Label("R reads   /   W writes",colors.onSurfaceVariant)
    }
    Body(frame.note,colors.onSurface)
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
        TextButton(onClick={step--},enabled=step>0&&!play){Text("Back")}
        Button(onClick={if(end)step=0;play=!play},enabled=frames.size>1){Text(if(play)"Pause" else if(end)"Replay" else "Play")}
        TextButton(onClick={step++},enabled=!end&&!play){Text("Step")}
    }
    if(compare) {
        Label("TOTAL PAIR CHECKS   /   THIS INPUT")
        for((key,title) in listOf("brute" to "Brute force","pairs" to "Two pointers")) {
            val checks=remember(raw,arg,key){pointerTrace("arrays.$key",values,arg).last().checks}
            Body("$title   $checks")
            LinearProgressIndicator(progress={checks.toFloat()/maxOf(1,values.size*(values.size-1)/2)},
                modifier=Modifier.fillMaxWidth().height(6.dp),color=if(key=="brute")colors.primary else colors.secondary,trackColor=colors.surfaceVariant)
        }
        Body("Worst case on sorted input • O(n²) vs O(n). Both stop on a match.")
    }
    Code(pointerCode.getValue(algorithm))
}
