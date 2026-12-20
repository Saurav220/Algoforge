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
import kotlin.math.ln
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

@Composable private fun SearchCells(
    a:List<Int>,
    active:Int=-1,
    range:Collection<Int> = emptyList(),
    matched:Collection<Int> = emptyList(),
    dimOutside:IntRange?=null,
    tags:Map<Int,String> = emptyMap(),
    subLabels:Map<Int,String> = emptyMap()
) {
    if(a.isEmpty()) {
        Code("a = []")
        return
    }
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(if(a.size>5)3.dp else 4.dp)) {
        a.forEachIndexed { i,x ->
            val targetBg=when {
                i in matched -> colors.tertiary
                i==active -> colors.primary
                i in range -> colors.secondary
                else -> colors.surfaceVariant
            }
            val bg by animateColorAsState(targetBg)
            val isLit=i in matched || i==active || i in range
            val fg=if(isLit) { if(bg.luminance()>.35f) ink else Color.White } else colors.onSurface
            val faded=dimOutside!=null && i !in dimOutside && i !in matched
            Column(Modifier.weight(1f).alpha(if(faded).4f else 1f),horizontalAlignment=Alignment.CenterHorizontally) {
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
                Text(subLabels[i]?:"$i",fontFamily=mono,fontSize=11.sp,
                    color=if(isLit) targetBg else colors.onSurfaceVariant,maxLines=1)
            }
        }
    }
}

@Composable private fun SearchPlayback(index:Int,total:Int,set:(Int)->Unit) {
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

@Composable fun SearchLab(id:String) {
    if(id=="arrays.chooseOrder") {
        SearchDrill()
        return
    }
    val mode=id.substringAfter('.')
    val isSearch=mode=="binarySearch" || mode=="binaryBounds"
    val isAnswer=mode=="binaryAnswer"
    val needsArg=isSearch || isAnswer
    val maxLen=if(isSearch) 7 else 5
    var raw by rememberSaveable(id) { mutableStateOf(when(mode) {
        "prefixSuffix" -> "2,3,4,5"
        "zeroProduct" -> "2,0,4,5"
        "kadane" -> "-2,4,-1,3,-5"
        "kadaneNeg" -> "-5,-2,-8,-3"
        "sortCost" -> "7,2,7,1,5"
        "sortKey" -> "-4,2,-2,1,-1"
        "binarySearch" -> "1,3,5,7,9,11,13"
        "binaryBounds" -> "1,3,3,3,5,7"
        else -> "3,2,2,4,1"
    }) }
    var arg by rememberSaveable(id) { mutableIntStateOf(when(mode) {
        "binarySearch" -> 11
        "binaryBounds" -> 3
        "binaryAnswer" -> 3
        else -> 0
    }) }
    var edit by rememberSaveable { mutableStateOf(false) }
    val values=remember(raw) { raw.split(",").map { it.trim().toInt() } }
    Row(verticalAlignment=Alignment.CenterVertically) {
        Label(when(mode) {
            "prefixSuffix","zeroProduct" -> "PASS LAB"
            "kadane","kadaneNeg" -> "KADANE LAB"
            "sortCost","sortKey" -> "SORT LAB"
            else -> "BINARY SEARCH LAB"
        })
        Spacer(Modifier.weight(1f))
        TextButton(onClick={edit=true}) { Text("Edit input") }
    }
    if(edit) {
        var text by rememberSaveable { mutableStateOf(raw) }
        var num by rememberSaveable { mutableStateOf(arg.toString()) }
        val items=text.split(",")
        val parsed=items.map { it.trim().toIntOrNull() }
        val minVal=if(isAnswer) 1 else -9
        val maxVal=if(isSearch) 99 else 9
        val sortedOk=!isSearch || parsed.all { it!=null } && parsed.filterNotNull().zipWithNext().all { it.first<=it.second }
        val argOk=!needsArg || (num.trim().toIntOrNull()?.let { if(isAnswer) it in 1..5 else it in -9..99 } ?: false)
        val valid=items.size in 1..maxLen && parsed.all { it!=null && it in minVal..maxVal } && sortedOk && argOk
        AlertDialog(onDismissRequest={edit=false},title={Text("Try another input")},text={
            Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                Body(when {
                    isAnswer -> "Use 1–5 positive weights from 1 to 9 separated by commas."
                    isSearch -> "Use 1–7 sorted integers from −9 to 99 separated by commas."
                    else -> "Use 1–5 integers from −9 to 9 separated by commas."
                })
                OutlinedTextField(text,{text=it.take(40)},label={Text("Values")},singleLine=true)
                if(needsArg) {
                    OutlinedTextField(num,{num=it.take(4)},
                        label={Text(if(isAnswer)"Days (1–5)" else "Target (−9 to 99)")},singleLine=true)
                }
            }
        },confirmButton={TextButton(enabled=valid,onClick={
            raw=text
            if(needsArg) arg=num.trim().toInt()
            edit=false
        }){Text("Apply")}},dismissButton={TextButton(onClick={edit=false}){Text("Cancel")}})
    }
    key(raw,arg,id) {
        when(mode) {
            "prefixSuffix" -> PrefixSuffixLab(values)
            "zeroProduct" -> ZeroProductLab(values)
            "kadane" -> KadaneLab(values,toggleBug=false)
            "kadaneNeg" -> KadaneLab(values,toggleBug=true)
            "sortCost" -> SortCostLab(values)
            "sortKey" -> SortKeyLab(values)
            "binarySearch" -> BinarySearchLab(values,arg)
            "binaryBounds" -> BinaryBoundsLab(values,arg)
            else -> BinaryAnswerLab(values,arg)
        }
    }
}

@Composable private fun PrefixSuffixLab(a:List<Int>) {
    val frames=remember(a) { prefixSuffixTrace(a) }
    var step by rememberSaveable { mutableIntStateOf(0) }
    val f=frames[step]
    Label(if(f.phase=="Right pass")"RIGHT PASS   /   SUFFIX = ${f.suffix}" else "LEFT PASS",colors.primary)
    SearchCells(a,active=f.index)
    Label("LEFT PRODUCTS")
    SearchCells(f.left,active=if(f.phase=="Left pass")f.index else -1)
    Label("RIGHT PRODUCTS")
    SearchCells(f.right,active=if(f.phase=="Right pass")f.index else -1)
    Label("OUTPUT   (LEFT × RIGHT)",colors.tertiary)
    SearchCells(f.out,matched=if(f.phase=="Right pass" && f.index>=0) listOf(f.index) else emptyList())
    Body(f.note,colors.onSurface)
    SearchPlayback(step,frames.size) { step=it }
    Code("out = [1] * len(a)\nprefix = 1\nfor i in range(len(a)):\n    out[i] = prefix; prefix *= a[i]\nsuffix = 1\nfor i in range(len(a) - 1, -1, -1):\n    out[i] *= suffix; suffix *= a[i]")
}

@Composable private fun ZeroProductLab(a:List<Int>) {
    var division by rememberSaveable { mutableStateOf(false) }
    val out=remember(a) { productExceptSelf(a) }
    val hasZero=0 in a
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        FilterChip(!division,{division=false},{Text("Prefix × suffix")})
        FilterChip(division,{division=true},{Text("Division")})
    }
    SearchCells(a,active=a.indexOf(0))
    if(division && hasZero) {
        Label("ZERO DIVISION",colors.error)
        Heading("ZeroDivisionError",22)
        Body("total // a[${a.indexOf(0)}] divides by zero. Prefix × suffix handles zero, one zero and multiple zeroes with no division.")
        Code("total = 1\nfor x in a: total *= x  # 0\nreturn [total // x for x in a]  # boom!")
    } else {
        Label("OUTPUT   (EXCEPT SELF)",colors.tertiary)
        SearchCells(out,matched=out.indices.filter { out[it]!=0 })
        Heading("out = $out",20)
        Body(when {
            a.count { it==0 }>=2 -> "Two or more zeroes make every output slot 0."
            hasZero -> "Only the index holding 0 multiplies the nonzero items together."
            else -> "No zeroes present — both methods agree, and prefix × suffix still avoids division."
        })
        Code("out = $out")
    }
}

@Composable private fun KadaneLab(a:List<Int>,toggleBug:Boolean) {
    var bug by rememberSaveable { mutableStateOf(false) }
    var step by rememberSaveable(bug) { mutableIntStateOf(0) }
    val activeBug=if(toggleBug) bug else false
    val frames=remember(a,activeBug) { kadaneTrace(a,activeBug) }
    val safeStep=step.coerceIn(0,frames.lastIndex)
    val f=frames[safeStep]
    val currRange=if(f.curStart in 0..f.index) (f.curStart..f.index).toList() else emptyList()
    val bestRange=if(f.bestStart>=0 && f.bestEnd>=f.bestStart) (f.bestStart..f.bestEnd).toList() else emptyList()
    Label("CURR   ${f.curr}   /   BEST   ${f.best}",if(activeBug && a.all { it<0 }) colors.error else colors.primary)
    if(toggleBug) {
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            FilterChip(!bug,{bug=false;step=0},{Text("Start at a[0]")})
            FilterChip(bug,{bug=true;step=0},{Text("Bug: start at 0")})
        }
    }
    SearchCells(a,active=f.index,range=currRange,matched=if(safeStep==frames.lastIndex)bestRange else emptyList())
    Label(if(bestRange.isEmpty())"BEST RANGE   (EMPTY)" else "BEST RANGE   a[${f.bestStart}:${f.bestEnd+1}]   =   ${f.best}",colors.tertiary)
    Body(f.note,colors.onSurface)
    SearchPlayback(safeStep,frames.size) { step=it }
    Code(if(activeBug) "curr = best = 0  # fails on all-negative\nfor x in a:\n    curr = max(0, curr + x)\n    best = max(best, curr)"
         else "curr = best = a[0]\nfor x in a[1:]:\n    curr = max(x, curr + x)\n    best = max(best, curr)")
}

@Composable private fun SortCostLab(a:List<Int>) {
    var sorted by rememberSaveable { mutableStateOf(false) }
    var n by rememberSaveable { mutableIntStateOf(32) }
    val shown=remember(a,sorted) { if(sorted) a.sorted() else a }
    val closest=remember(a) {
        val s=a.sorted()
        if(s.size<2) 0 else s.zipWithNext().minOf { (x,y)->y-x }
    }
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        FilterChip(!sorted,{sorted=false},{Text("Unsorted")})
        FilterChip(sorted,{sorted=true},{Text("Sorted")})
    }
    SearchCells(shown,matched=if(sorted && shown.size>1) {
        val idx=shown.zipWithNext().indexOfFirst { (x,y)->y-x==closest }
        if(idx>=0) listOf(idx,idx+1) else emptyList()
    } else emptyList())
    Body(if(sorted)"Closest pair sits side by side (gap $closest). Min is ${shown.first()}, max is ${shown.last()}."
         else "Sort first to move duplicates and closest neighbours next to each other.")
    Label("WORK ESTIMATE   /   n = $n")
    Slider(n.toFloat(),{n=it.roundToInt()},valueRange=2f..100f,steps=97)
    val nlogn=(n*(ln(n.toDouble())/ln(2.0))).roundToInt()
    val quad=n*n
    val maxWork=maxOf(1,quad)
    Body("O(n log n) sort   •   $nlogn ops")
    LinearProgressIndicator(progress={nlogn.toFloat()/maxWork},modifier=Modifier.fillMaxWidth().height(6.dp),
        color=colors.secondary,trackColor=colors.surfaceVariant)
    Body("O(n²) pairs   •   $quad ops")
    LinearProgressIndicator(progress={quad.toFloat()/maxWork},modifier=Modifier.fillMaxWidth().height(6.dp),
        color=colors.primary,trackColor=colors.surfaceVariant)
    Code("b = sorted(a)   # returns new list\na.sort()        # in-place, returns None")
}

@Composable private fun SortKeyLab(a:List<Int>) {
    var keyIndex by rememberSaveable { mutableIntStateOf(1) }
    val mode=SortKeyMode.entries[keyIndex]
    val sorted=remember(a,mode) { stableSortByKey(a,mode) }
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
        SortKeyMode.entries.forEachIndexed { idx,m ->
            FilterChip(keyIndex==idx,{keyIndex=idx},{Text(m.label,fontSize=13.sp)})
        }
    }
    Label("ORIGINAL   (#INDEX)")
    SearchCells(a,subLabels=a.indices.associateWith { "#$it" })
    Label("SORTED BY ${mode.label.uppercase()}",colors.tertiary)
    SearchCells(sorted.map { it.value },subLabels=sorted.mapIndexed { idx,item -> idx to "#${item.origin}" }.toMap())
    Heading("${sorted.map { it.value }}",19)
    Body(when(mode) {
        SortKeyMode.ABS -> "Ties keep their original #index order because Python sorting is stable."
        SortKeyMode.ABS_THEN_VALUE -> "Primary key abs(x), secondary tiebreaker x puts negatives before positives."
        SortKeyMode.VALUE -> "Standard ascending numeric order."
    })
    Code(when(mode) {
        SortKeyMode.VALUE -> "sorted(a)"
        SortKeyMode.ABS -> "sorted(a, key=abs)"
        SortKeyMode.ABS_THEN_VALUE -> "sorted(a, key=lambda x: (abs(x), x))"
    })
}

@Composable private fun BinarySearchLab(a:List<Int>,target:Int) {
    val frames=remember(a,target) { binarySearchTrace(a,target) }
    var step by rememberSaveable { mutableIntStateOf(0) }
    val f=frames[step]
    val linear=remember(a,target) { linearSearchChecks(a,target) }
    val binary=frames.last().checks
    val maxChecks=maxOf(1,linear,binary)
    val tags=buildMap {
        if(f.lo in a.indices) put(f.lo,"L")
        if(f.hi in a.indices) put(f.hi,if(containsKey(f.lo) && f.hi==f.lo)"L/H" else "H")
        if(f.mid in a.indices) put(f.mid,"M")
    }
    Label("TARGET   $target   /   CHECKS   ${f.checks}",colors.primary)
    SearchCells(a,active=if(f.found<0)f.mid else -1,matched=if(f.found>=0)listOf(f.found) else emptyList(),
        dimOutside=if(f.lo<=f.hi) f.lo..f.hi else IntRange.EMPTY,tags=tags)
    Body(f.note,colors.onSurface)
    SearchPlayback(step,frames.size) { step=it }
    Label("TOTAL CHECKS   /   THIS INPUT")
    Body("Linear scan   $linear")
    LinearProgressIndicator(progress={linear.toFloat()/maxChecks},modifier=Modifier.fillMaxWidth().height(6.dp),
        color=colors.primary,trackColor=colors.surfaceVariant)
    Body("Binary search   $binary")
    LinearProgressIndicator(progress={binary.toFloat()/maxChecks},modifier=Modifier.fillMaxWidth().height(6.dp),
        color=colors.secondary,trackColor=colors.surfaceVariant)
    Code("lo, hi = 0, len(a) - 1\nwhile lo <= hi:\n    mid = lo + (hi - lo) // 2\n    if a[mid] == target: return mid\n    if a[mid] < target: lo = mid + 1\n    else: hi = mid - 1")
}

@Composable private fun BinaryBoundsLab(a:List<Int>,target:Int) {
    var upper by rememberSaveable { mutableStateOf(false) }
    var step by rememberSaveable(upper) { mutableIntStateOf(0) }
    val frames=remember(a,target,upper) { boundTrace(a,target,upper) }
    val safeStep=step.coerceIn(0,frames.lastIndex)
    val f=frames[safeStep]
    val loB=remember(a,target) { lowerBound(a,target) }
    val hiB=remember(a,target) { upperBound(a,target) }
    val tags=buildMap {
        if(f.lo in a.indices) put(f.lo,"L")
        if(f.mid in a.indices) put(f.mid,"M")
    }
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        FilterChip(!upper,{upper=false;step=0},{Text("Lower (first >=)")})
        FilterChip(upper,{upper=true;step=0},{Text("Upper (first >)")})
    }
    Label("TARGET   $target   /   [lo, hi) = [${f.lo}, ${f.hi})",colors.primary)
    SearchCells(a,active=f.mid,matched=if(safeStep==frames.lastIndex && f.lo in a.indices) listOf(f.lo) else emptyList(),
        dimOutside=if(f.lo<f.hi) f.lo until f.hi else IntRange.EMPTY,tags=tags)
    Body(f.note,colors.onSurface)
    SearchPlayback(safeStep,frames.size) { step=it }
    Heading("COUNT OF $target   =   $hiB − $loB   =   ${hiB-loB}",18)
    Code("lo, hi = 0, len(a)\nwhile lo < hi:\n    mid = lo + (hi - lo) // 2\n    if a[mid] ${if(upper)"<=" else "<"} target: lo = mid + 1\n    else: hi = mid")
}

@Composable private fun BinaryAnswerLab(weights:List<Int>,days:Int) {
    val frames=remember(weights,days) { answerTrace(weights,days) }
    var step by rememberSaveable { mutableIntStateOf(0) }
    val f=frames[step]
    val answer=frames.last().lo
    Label("SHIP ${weights.size} PACKAGES IN ≤ $days DAYS",colors.primary)
    SearchCells(weights)
    Panel {
        Label("CANDIDATE RANGE   [${f.lo} .. ${f.hi}]")
        Heading(if(f.mid<0)"MINIMUM CAPACITY   $answer" else "TEST MID = ${f.mid}",21)
        Body(if(f.feasible==true)"Needs ${f.days} day(s) ≤ $days — FEASIBLE ✓"
             else "Needs ${f.days} day(s) > $days — TOO SMALL ✗",
            if(f.feasible==true) colors.tertiary else colors.primary)
    }
    Body(f.note,colors.onSurface)
    SearchPlayback(step,frames.size) { step=it }
    Code("lo, hi = max(w), sum(w)\nwhile lo < hi:\n    mid = (lo + hi) // 2\n    if days_needed(w, mid) <= days:\n        hi = mid\n    else:\n        lo = mid + 1")
}

@Composable private fun SearchDrill() {
    var step by rememberSaveable { mutableIntStateOf(0) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var answer by rememberSaveable { mutableStateOf("") }
    val order=rememberSaveable { searchDrills.indices.shuffled().toIntArray() }
    val q=searchDrills[order[step]]
    Label("MIXED DRILL   /   ${step+1} OF ${searchDrills.size}")
    Heading(q.prompt,19)
    if(answer.isBlank()) {
        listOf("Prefix / suffix","Kadane","Sort first","Binary search").forEach { option ->
            OutlinedButton(onClick={if(answer.isBlank()){answer=option; if(option==q.answer) score++}},
                modifier=Modifier.fillMaxWidth()) { Text(option) }
        }
    } else {
        Body(if(answer==q.answer)"Correct • $answer" else "You chose $answer. The best fit is ${q.answer}.",
            if(answer==q.answer) colors.tertiary else colors.primary)
        Body(q.reason)
        Label("CORRECT   $score / ${step+1}")
        val end=step==searchDrills.lastIndex
        Action(if(end)"Play again" else "Next prompt") {
            if(end) { step=0; score=0; order.shuffle() } else step++
            answer=""
        }
    }
}
