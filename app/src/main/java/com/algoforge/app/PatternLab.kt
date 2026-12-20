package com.algoforge.app

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlinx.coroutines.delay

@Composable private fun PatternCells(
    a:List<Int>,
    colorsMap:Map<Int,Color> = emptyMap(),
    tags:Map<Int,String> = emptyMap(),
    active:Int=-1,
    target:Int=-1,
    matched:Collection<Int> = emptyList()
) {
    if(a.isEmpty()) {
        Code("a = []")
        return
    }
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(if(a.size>5)3.dp else 4.dp)) {
        a.forEachIndexed { i,x ->
            val rawBg=when {
                colorsMap.containsKey(i) -> colorsMap.getValue(i)
                i in matched -> colors.tertiary
                i==active -> colors.primary
                i==target -> colors.secondary
                else -> colors.surfaceVariant
            }
            val bg by animateColorAsState(rawBg)
            val isNeutral=rawBg==colors.surfaceVariant
            val fg=if(isNeutral) colors.onSurface else if(bg.luminance()>.35f) ink else Color.White
            Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally) {
                if(tags.isNotEmpty()) {
                    Box(Modifier.height(18.dp),contentAlignment=Alignment.Center) {
                        Text(tags[i]?:"",fontFamily=mono,fontSize=10.sp,
                            color=if(i==active) colors.primary else colors.secondary,maxLines=1)
                    }
                }
                Box(Modifier.fillMaxWidth().heightIn(min=if(a.size>5)44.dp else 50.dp)
                    .background(bg,RoundedCornerShape(10.dp)),contentAlignment=Alignment.Center) {
                    Text("$x",fontFamily=mono,fontWeight=FontWeight.Bold,
                        fontSize=if(a.size>5)13.sp else 17.sp,color=fg,maxLines=1)
                }
                Text("$i",fontFamily=mono,fontSize=11.sp,
                    color=if(isNeutral) colors.onSurfaceVariant else rawBg,maxLines=1)
            }
        }
    }
}

@Composable private fun PatternPlayback(index:Int,total:Int,set:(Int)->Unit) {
    var playing by remember { mutableStateOf(false) }
    val end=index>=total-1
    LaunchedEffect(playing,index,total) {
        if(playing) {
            if(end) playing=false else { delay(900); set(index+1) }
        }
    }
    Label("STEP ${index+1} OF $total")
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
        TextButton(onClick={set(index-1)},enabled=index>0 && !playing){Text("Back")}
        Button(onClick={if(end)set(0); playing=!playing},enabled=total>1) {
            Text(if(playing)"Pause" else if(end)"Replay" else "Play")
        }
        TextButton(onClick={set(index+1)},enabled=!end && !playing){Text("Step")}
    }
}

@Composable private fun TimelineBar(iv:Interval,maxEnd:Int,color:Color,faded:Boolean=false) {
    BoxWithConstraints(Modifier.fillMaxWidth().height(26.dp).alpha(if(faded).4f else 1f)
        .background(colors.background,RoundedCornerShape(6.dp))) {
        val total=maxOf(1,maxEnd).toFloat()
        val startFrac=(iv.start.toFloat()/total).coerceIn(0f,1f)
        val widthFrac=((iv.end-iv.start).coerceAtLeast(1).toFloat()/total).coerceIn(0.06f,1f-startFrac)
        Box(Modifier.offset(x=maxWidth*startFrac).width(maxWidth*widthFrac).fillMaxHeight()
            .background(color,RoundedCornerShape(6.dp)),contentAlignment=Alignment.Center) {
            Text("${iv.start}..${iv.end}",fontFamily=mono,fontSize=11.sp,fontWeight=FontWeight.Bold,
                color=if(color.luminance()>.35f) ink else Color.White,maxLines=1)
        }
    }
}

@Composable fun PatternLab(id:String) {
    when(id.substringAfter('.')) {
        "dutchFlag" -> DutchFlagLab()
        "cyclicSort" -> CyclicLab(missingMode=false)
        "missingNum" -> CyclicLab(missingMode=true)
        "mergeIntervals" -> MergeIntervalsLab()
        "intervalPoints" -> GreedyIntervalsLab()
        "diffArray" -> DiffArrayLab()
        "matrixScan" -> MatrixScanLab()
        "matrixSpiral" -> MatrixSpiralLab()
        "xorMath" -> XorVoteLab()
        else -> PatternDrill()
    }
}

@Composable private fun DutchFlagLab() {
    var raw by rememberSaveable { mutableStateOf("2,0,2,1,1,0") }
    var edit by rememberSaveable { mutableStateOf(false) }
    val values=remember(raw) { raw.split(",").map { it.trim().toInt() } }
    Row(verticalAlignment=Alignment.CenterVertically) {
        Label("3-WAY LAB")
        Spacer(Modifier.weight(1f))
        TextButton(onClick={edit=true}) { Text("Edit input") }
    }
    if(edit) {
        var text by rememberSaveable { mutableStateOf(raw) }
        val items=text.split(",").map { it.trim().toIntOrNull() }
        val valid=items.size in 1..6 && items.all { it!=null && it in 0..2 }
        AlertDialog(onDismissRequest={edit=false},title={Text("Try another array")},text={
            Column {
                Body("Use 1–6 values from 0 to 2 separated by commas.")
                OutlinedTextField(text,{text=it.take(30)},label={Text("Values")},singleLine=true)
            }
        },confirmButton={TextButton(enabled=valid,onClick={raw=text;edit=false}){Text("Apply")}},
            dismissButton={TextButton(onClick={edit=false}){Text("Cancel")}})
    }
    key(raw) {
        val frames=remember(values) { dutchFlagTrace(values) }
        var step by rememberSaveable { mutableIntStateOf(0) }
        val f=frames[step]
        val palette=f.row.indices.associateWith { i ->
            when(f.row[i]) {
                0 -> colors.secondary
                2 -> colors.primary
                else -> colors.surfaceVariant
            }
        }
        val tags=buildMap {
            if(f.lo in f.row.indices) put(f.lo,"L")
            if(f.mid in f.row.indices) put(f.mid,if(containsKey(f.mid))"L/M" else "M")
            if(f.hi in f.row.indices) put(f.hi,if(containsKey(f.hi))"${get(f.hi)}/H" else "H")
        }
        Label("SWAPS   ${f.swaps}   /   0 = CYAN • 2 = ORANGE",colors.primary)
        PatternCells(f.row,colorsMap=palette,tags=tags)
        Heading("row = ${f.row}",18)
        Body(f.note,colors.onSurface)
        PatternPlayback(step,frames.size) { step=it }
        Code("lo, mid, hi = 0, 0, len(a) - 1\nwhile mid <= hi:\n    if a[mid] == 0:\n        swap(lo, mid); lo += 1; mid += 1\n    elif a[mid] == 1:\n        mid += 1\n    else:\n        swap(mid, hi); hi -= 1")
    }
}

@Composable private fun CyclicLab(missingMode:Boolean) {
    var raw by rememberSaveable(missingMode) { mutableStateOf(if(missingMode)"3,1,3,4,2" else "3,1,5,4,2") }
    var edit by rememberSaveable { mutableStateOf(false) }
    val values=remember(raw) { raw.split(",").map { it.trim().toInt() } }
    Row(verticalAlignment=Alignment.CenterVertically) {
        Label("CYCLIC LAB")
        Spacer(Modifier.weight(1f))
        TextButton(onClick={edit=true}) { Text("Edit input") }
    }
    if(edit) {
        var text by rememberSaveable { mutableStateOf(raw) }
        val items=text.split(",").map { it.trim().toIntOrNull() }
        val valid=items.size in 1..5 && items.all { it!=null && it in 1..items.size }
        AlertDialog(onDismissRequest={edit=false},title={Text("Try another array")},text={
            Column {
                Body("Use 1–5 integers in 1..n separated by commas. Duplicates allowed.")
                OutlinedTextField(text,{text=it.take(30)},label={Text("Values")},singleLine=true)
            }
        },confirmButton={TextButton(enabled=valid,onClick={raw=text;edit=false}){Text("Apply")}},
            dismissButton={TextButton(onClick={edit=false}){Text("Cancel")}})
    }
    key(raw) {
        val frames=remember(values) { cyclicTrace(values) }
        var step by rememberSaveable { mutableIntStateOf(0) }
        val f=frames[step]
        val pair=remember(values) { findMissingAndDuplicate(values) }
        val mismatch=if(step==frames.lastIndex) f.row.indices.filter { f.row[it]!=it+1 } else emptyList()
        Label("SWAPS   ${f.swaps}",colors.primary)
        PatternCells(f.row,active=f.i,target=f.target,matched=mismatch)
        if(missingMode && pair!=null) {
            Heading("MISSING   ${pair.first}   /   DUPLICATE   ${pair.second}",17)
        } else if(missingMode) {
            Heading("ALL 1..${values.size} PRESENT",18)
        } else {
            Heading("row = ${f.row}",18)
        }
        Body(f.note,colors.onSurface)
        PatternPlayback(step,frames.size) { step=it }
        Code("for i in range(len(a)):\n    while a[i] != a[a[i] - 1]:\n        home = a[i] - 1\n        a[i], a[home] = a[home], a[i]")
    }
}

@Composable private fun MergeIntervalsLab() {
    val presets=listOf(
        "Overlapping" to listOf(Interval(8,10),Interval(1,3),Interval(2,6),Interval(9,12)),
        "Nested" to listOf(Interval(1,6),Interval(2,4),Interval(8,11)),
        "Disjoint" to listOf(Interval(1,2),Interval(4,6),Interval(8,10))
    )
    var pick by rememberSaveable { mutableIntStateOf(0) }
    val items=presets[pick].second
    val frames=remember(pick) { mergeIntervalsTrace(items) }
    var step by rememberSaveable(pick) { mutableIntStateOf(0) }
    val safeStep=step.coerceIn(0,frames.lastIndex)
    val f=frames[safeStep]
    val maxEnd=items.maxOf { it.end }
    Label("INTERVAL LAB")
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
        presets.forEachIndexed { idx,(name,_) ->
            FilterChip(pick==idx,{pick=idx;step=0},{Text(name,fontSize=13.sp)})
        }
    }
    Label("SORTED INPUT",colors.secondary)
    f.sorted.forEachIndexed { i,iv ->
        TimelineBar(iv,maxEnd,if(i==f.index) colors.primary else colors.surfaceVariant,faded=i>f.index)
    }
    Label("MERGED   ${f.merged.map { listOf(it.start,it.end) }}",colors.tertiary)
    f.merged.forEach { iv -> TimelineBar(iv,maxEnd,colors.tertiary) }
    Body(f.note,colors.onSurface)
    PatternPlayback(safeStep,frames.size) { step=it }
    Code("intervals.sort(key=lambda iv: iv[0])\nmerged = [intervals[0]]\nfor s, e in intervals[1:]:\n    if s <= merged[-1][1]:\n        merged[-1][1] = max(merged[-1][1], e)\n    else:\n        merged.append([s, e])")
}

@Composable private fun GreedyIntervalsLab() {
    val trap=listOf(Interval(1,10),Interval(2,3),Interval(4,5),Interval(6,7))
    var byEnd by rememberSaveable { mutableStateOf(true) }
    val kept=remember(byEnd) { greedyMaxNonOverlapping(trap,byEnd) }
    val sorted=remember(byEnd) {
        if(byEnd) trap.sortedWith(compareBy(Interval::end,Interval::start))
        else trap.sortedWith(compareBy(Interval::start,Interval::end))
    }
    Label("GREEDY LAB")
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        FilterChip(byEnd,{byEnd=true},{Text("Sort by end (optimal)")})
        FilterChip(!byEnd,{byEnd=false},{Text("Bug: sort by start")})
    }
    Heading("KEPT   ${kept.size}",22)
    sorted.forEach { iv ->
        val keep=iv in kept
        TimelineBar(iv,10,if(keep) colors.tertiary else colors.surfaceVariant,faded=!keep)
    }
    Body(if(byEnd)"Finishing early frees the timeline immediately, keeping all 3 short intervals."
         else "Picking [1, 10] first blocks all three shorter intervals, keeping only 1.")
    Code("intervals.sort(key=lambda iv: iv[${if(byEnd)1 else 0}])\nkept = []\nfor s, e in intervals:\n    if not kept or s >= kept[-1][1]:\n        kept.append((s, e))")
}

@Composable private fun DiffArrayLab() {
    val n=5
    val updates=listOf(RangeUpdate(1,3,2),RangeUpdate(2,4,3),RangeUpdate(0,2,-1))
    val frames=remember { diffTrace(n,updates) }
    var step by rememberSaveable { mutableIntStateOf(0) }
    val f=frames[step]
    Label("DIFFERENCE ARRAY   /   ${f.phase.uppercase()}",colors.primary)
    Body("Updates: +2 on [1..3], +3 on [2..4], −1 on [0..2]")
    Label("DIFF   (LENGTH ${n+1})")
    PatternCells(f.diff,matched=if(f.phase=="Update" && f.active!=null) listOf(f.active.first,f.active.last+1) else emptyList())
    Label("FINAL   ${f.values}",colors.tertiary)
    PatternCells(f.values,matched=if(f.phase=="Prefix sum") f.values.indices.toList() else emptyList())
    Body(f.note,colors.onSurface)
    PatternPlayback(step,frames.size) { step=it }
    Code("diff = [0] * (n + 1)\nfor l, r, d in updates:\n    diff[l] += d\n    diff[r + 1] -= d\n# prefix sum diff[:n] to recover values")
}

@Composable private fun MatrixScanLab() {
    val grid=listOf(listOf(1,2,3),listOf(4,5,6),listOf(7,8,9))
    var mode by rememberSaveable { mutableIntStateOf(0) }
    var selR by rememberSaveable { mutableIntStateOf(1) }
    var selC by rememberSaveable { mutableIntStateOf(1) }
    val neighbours=remember(selR,selC) { matrixNeighbours(3,3,selR,selC).toSet() }
    val rowMajor=remember { (0..2).flatMap { r -> (0..2).map { c -> r to c } } }
    val colMajor=remember { (0..2).flatMap { c -> (0..2).map { r -> r to c } } }
    var step by rememberSaveable(mode) { mutableIntStateOf(0) }
    Label("MATRIX LAB")
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
        listOf("Neighbours","Row-major","Col-major").forEachIndexed { idx,title ->
            FilterChip(mode==idx,{mode=idx;step=0},{Text(title,fontSize=13.sp)})
        }
    }
    val order=if(mode==1) rowMajor else colMajor
    val active=if(mode==0) (selR to selC) else order[step]
    Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
        for(r in 0..2) {
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                for(c in 0..2) {
                    val pos=r to c
                    val isCenter=pos==active
                    val isNbr=mode==0 && pos in neighbours
                    val visited=mode!=0 && order.indexOf(pos)<step
                    val bg=when {
                        isCenter -> colors.primary
                        isNbr || visited -> colors.secondary
                        else -> colors.surfaceVariant
                    }
                    val fg=if(bg==colors.surfaceVariant) colors.onSurface else if(bg.luminance()>.35f) ink else Color.White
                    Box(Modifier.weight(1f).height(52.dp).background(bg,RoundedCornerShape(10.dp))
                        .clickable(enabled=mode==0){ selR=r; selC=c },contentAlignment=Alignment.Center) {
                        Column(horizontalAlignment=Alignment.CenterHorizontally) {
                            Text("${grid[r][c]}",fontFamily=mono,fontWeight=FontWeight.Bold,color=fg)
                            Text("($r,$c)",fontFamily=mono,fontSize=10.sp,color=fg.copy(alpha=.8f))
                        }
                    }
                }
            }
        }
    }
    if(mode==0) {
        Body("Tap any cell. Valid 4-neighbours of ($selR, $selC): ${neighbours.toList()}.")
    } else {
        Body("Visited: ${order.take(step+1).map { (r,c)->grid[r][c] }}")
        PatternPlayback(step,order.size) { step=it }
    }
    Code("# Always build independent rows:\ngrid = [[0] * cols for _ in range(rows)]\nif 0 <= nr < rows and 0 <= nc < cols:\n    visit(grid[nr][nc])")
}

@Composable private fun MatrixSpiralLab() {
    val grid=listOf(listOf(1,2,3),listOf(4,5,6),listOf(7,8,9))
    var rotateMode by rememberSaveable { mutableStateOf(false) }
    var step by rememberSaveable(rotateMode) { mutableIntStateOf(0) }
    Label("MATRIX TRANSFORM LAB")
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        FilterChip(!rotateMode,{rotateMode=false;step=0},{Text("Spiral order")})
        FilterChip(rotateMode,{rotateMode=true;step=0},{Text("Rotate 90° CW")})
    }
    if(!rotateMode) {
        val frames=remember { spiralTrace(grid) }
        val safeStep=step.coerceIn(0,frames.lastIndex)
        val f=frames[safeStep]
        val cur=f.order.lastOrNull()
        Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
            for(r in 0..2) {
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                    for(c in 0..2) {
                        val pos=r to c
                        val bg=when {
                            pos==cur -> colors.primary
                            pos in f.order -> colors.tertiary
                            else -> colors.surfaceVariant
                        }
                        val fg=if(bg==colors.surfaceVariant) colors.onSurface else if(bg.luminance()>.35f) ink else Color.White
                        Box(Modifier.weight(1f).height(52.dp).background(bg,RoundedCornerShape(10.dp)),contentAlignment=Alignment.Center) {
                            Text("${grid[r][c]}",fontFamily=mono,fontWeight=FontWeight.Bold,fontSize=18.sp,color=fg)
                        }
                    }
                }
            }
        }
        Label("ORDER   ${f.values}",colors.tertiary)
        Body(f.note,colors.onSurface)
        PatternPlayback(safeStep,frames.size) { step=it }
    } else {
        val stages=remember { listOf("Original" to grid,"1 · Transpose" to transpose(grid),"2 · Reverse rows" to rotate90CW(grid)) }
        val safeStep=step.coerceIn(0,stages.lastIndex)
        val (title,mat)=stages[safeStep]
        Label(title,colors.primary)
        Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
            mat.forEach { row ->
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                    row.forEach { v ->
                        val bg=if(safeStep==2) colors.tertiary else if(safeStep==1) colors.secondary else colors.surfaceVariant
                        val fg=if(bg==colors.surfaceVariant) colors.onSurface else if(bg.luminance()>.35f) ink else Color.White
                        Box(Modifier.weight(1f).height(52.dp).background(bg,RoundedCornerShape(10.dp)),contentAlignment=Alignment.Center) {
                            Text("$v",fontFamily=mono,fontWeight=FontWeight.Bold,fontSize=18.sp,color=fg)
                        }
                    }
                }
            }
        }
        Heading("$mat",16)
        PatternPlayback(safeStep,stages.size) { step=it }
        Code("for r in range(n):\n    for c in range(r + 1, n):\n        g[r][c], g[c][r] = g[c][r], g[r][c]\nfor row in g:\n    row.reverse()")
    }
}

@Composable private fun XorVoteLab() {
    var majority by rememberSaveable { mutableStateOf(false) }
    var step by rememberSaveable(majority) { mutableIntStateOf(0) }
    Label("MATH & BIT LAB")
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        FilterChip(!majority,{majority=false;step=0},{Text("XOR unique")})
        FilterChip(majority,{majority=true;step=0},{Text("Majority vote")})
    }
    if(!majority) {
        val a=listOf(4,1,2,1,2)
        val frames=remember { xorTrace(a) }
        val safeStep=step.coerceIn(0,frames.lastIndex)
        val f=frames[safeStep]
        PatternCells(a,active=f.index)
        Heading("ACC   ${f.acc}   (0b${f.acc.toString(2).padStart(4,'0')})",20)
        Body(f.note,colors.onSurface)
        PatternPlayback(safeStep,frames.size) { step=it }
        Code("acc = 0\nfor x in a:\n    acc ^= x")
    } else {
        val a=listOf(2,2,1,1,2)
        val frames=remember { majorityTrace(a) }
        val safeStep=step.coerceIn(0,frames.lastIndex)
        val f=frames[safeStep]
        PatternCells(a,active=f.index)
        Heading("CANDIDATE   ${f.candidate}   /   VOTES   ${f.votes}",19)
        Body(f.note,colors.onSurface)
        PatternPlayback(safeStep,frames.size) { step=it }
        Code("candidate = votes = 0\nfor x in a:\n    if votes == 0:\n        candidate = x\n    votes += 1 if x == candidate else -1")
    }
}

@Composable private fun PatternDrill() {
    var step by rememberSaveable { mutableIntStateOf(0) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var answer by rememberSaveable { mutableStateOf("") }
    val order=rememberSaveable { patternDrills.indices.shuffled().toIntArray() }
    val q=patternDrills[order[step]]
    Label("MIXED DRILL   /   ${step+1} OF ${patternDrills.size}")
    Heading(q.prompt,19)
    if(answer.isBlank()) {
        listOf("3-way / cyclic","Intervals","Diff array","Matrix / XOR").forEach { option ->
            OutlinedButton(onClick={if(answer.isBlank()){answer=option; if(option==q.answer) score++}},
                modifier=Modifier.fillMaxWidth()) { Text(option) }
        }
    } else {
        Body(if(answer==q.answer)"Correct • $answer" else "You chose $answer. The best fit is ${q.answer}.",
            if(answer==q.answer) colors.tertiary else colors.primary)
        Body(q.reason)
        Label("CORRECT   $score / ${step+1}")
        val end=step==patternDrills.lastIndex
        Action(if(end)"Play again" else "Next prompt") {
            if(end) { step=0; score=0; order.shuffle() } else step++
            answer=""
        }
    }
}
