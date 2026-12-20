package com.algoforge.app

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlinx.coroutines.delay

@Composable private fun MapCells(
    a:List<Int>,
    active:Int=-1,
    range:Collection<Int> = emptyList(),
    matched:Collection<Int> = emptyList()
) {
    if(a.isEmpty()) {
        Code("a = []")
        return
    }
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp)) {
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
            Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally) {
                Box(Modifier.fillMaxWidth().heightIn(min=50.dp).background(bg,RoundedCornerShape(11.dp)),
                    contentAlignment=Alignment.Center) {
                    Text("$x",fontFamily=mono,fontWeight=FontWeight.Bold,fontSize=if(a.size>5)14.sp else 17.sp,color=fg)
                }
                Label("$i",if(isLit) targetBg else colors.onSurfaceVariant)
            }
        }
    }
}

@Composable private fun MapPills(title:String,entries:Map<Int,Int>,highlightKey:Int?=null) {
    Label(title,colors.secondary)
    if(entries.isEmpty()) {
        Code("{}")
        return
    }
    entries.entries.toList().chunked(3).forEach { row ->
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
            row.forEach { (k,v) ->
                val hot=highlightKey==k
                val bg=if(hot) colors.primary.copy(alpha=.2f) else colors.background
                val border=if(hot) colors.primary else colors.surfaceVariant
                Box(Modifier.weight(1f).background(bg,RoundedCornerShape(10.dp))
                    .border(1.dp,border,RoundedCornerShape(10.dp)).padding(vertical=7.dp,horizontal=8.dp),
                    contentAlignment=Alignment.Center) {
                    Text("$k: $v",fontFamily=mono,fontSize=13.sp,color=if(hot) colors.primary else colors.onSurface)
                }
            }
            repeat(3-row.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}

@Composable private fun MapPlayback(index:Int,total:Int,set:(Int)->Unit) {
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

@Composable fun MapLab(id:String) {
    if(id=="arrays.chooseMap") {
        MapDrill()
        return
    }
    val mode=id.substringAfter('.')
    val needsTarget=mode in setOf("complement","growWindow","windowTrap","prefixHash","subarrayCount")
    val nonNegative=mode=="growWindow"
    var raw by rememberSaveable(id) { mutableStateOf(when(mode) {
        "hashSet" -> "4,2,7,2,9"
        "freq" -> "4,2,4,1,4"
        "complement" -> "4,7,2,9"
        "group" -> "3,8,5,2,6"
        "growWindow" -> "2,1,2,4,1"
        "distinctWindow" -> "2,5,2,3,4"
        "windowTrap" -> "4,2,-3,2"
        "prefixHash" -> "3,2,-1,4"
        else -> "2,-2,2,1"
    }) }
    var arg by rememberSaveable(id) { mutableIntStateOf(when(mode) {
        "complement" -> 9
        "growWindow" -> 5
        "windowTrap" -> 5
        "prefixHash" -> 5
        "subarrayCount" -> 2
        else -> 3
    }) }
    var edit by rememberSaveable { mutableStateOf(false) }
    val values=remember(raw) { raw.split(",").map { it.trim().toInt() } }
    Row(verticalAlignment=Alignment.CenterVertically) {
        Label(when(mode) {
            "growWindow","distinctWindow","windowTrap" -> "WINDOW LAB"
            "prefixHash","subarrayCount" -> "PREFIX MAP LAB"
            else -> "HASH LAB"
        })
        Spacer(Modifier.weight(1f))
        TextButton(onClick={edit=true}) { Text("Edit input") }
    }
    if(edit) {
        var text by rememberSaveable { mutableStateOf(raw) }
        var num by rememberSaveable { mutableStateOf(arg.toString()) }
        val items=text.split(",")
        val parsed=items.map { it.trim().toIntOrNull() }
        val minVal=if(nonNegative) 0 else -9
        val argOk=!needsTarget || (num.trim().toIntOrNull()?.let { if(nonNegative) it in 0..45 else it in -45..45 } ?: false)
        val valid=items.size in 1..5 && parsed.all { it!=null && it in minVal..9 } && argOk
        AlertDialog(onDismissRequest={edit=false},title={Text("Try another input")},text={
            Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                Body(if(nonNegative)"Use 1–5 integers from 0 to 9 separated by commas."
                     else "Use 1–5 integers from −9 to 9 separated by commas.")
                OutlinedTextField(text,{text=it.take(40)},label={Text("Values")},singleLine=true)
                if(needsTarget) {
                    OutlinedTextField(num,{num=it.take(4)},
                        label={Text(if(mode=="growWindow")"Limit (0–45)" else "Target k (−45 to 45)")},singleLine=true)
                }
            }
        },confirmButton={TextButton(enabled=valid,onClick={
            raw=text
            if(needsTarget) arg=num.trim().toInt()
            edit=false
        }){Text("Apply")}},dismissButton={TextButton(onClick={edit=false}){Text("Cancel")}})
    }
    key(raw,arg,id) {
        when(mode) {
            "hashSet" -> HashSetLab(values)
            "freq" -> FreqLab(values)
            "complement" -> ComplementLab(values,arg)
            "group" -> GroupLab(values)
            "growWindow" -> GrowWindowLab(values,arg)
            "distinctWindow" -> DistinctWindowLab(values)
            "windowTrap" -> WindowTrapLab(values,arg)
            "prefixHash" -> PrefixHashLab(values,arg,toggleSeed=true)
            else -> PrefixHashLab(values,arg,toggleSeed=false)
        }
    }
}

@Composable private fun HashSetLab(a:List<Int>) {
    val frames=remember(a) { hashSetTrace(a) }
    var step by rememberSaveable { mutableIntStateOf(0) }
    val f=frames[step]
    val linear=remember(a) { linearDuplicateChecks(a) }
    val hashed=remember(a) { hashDuplicateChecks(a) }
    val maxChecks=maxOf(1,linear,hashed)
    MapCells(a,active=if(f.found.isEmpty())f.index else -1,matched=f.found)
    MapPills("SEEN SET   /   ${f.seen.size}",f.seen,highlightKey=if(f.index in a.indices)a[f.index] else null)
    Body(f.note,colors.onSurface)
    MapPlayback(step,frames.size) { step=it }
    Label("TOTAL CHECKS TO FIRST MATCH")
    Body("Linear scan   $linear")
    LinearProgressIndicator(progress={linear.toFloat()/maxChecks},modifier=Modifier.fillMaxWidth().height(6.dp),
        color=colors.primary,trackColor=colors.surfaceVariant)
    Body("Hash set   $hashed")
    LinearProgressIndicator(progress={hashed.toFloat()/maxChecks},modifier=Modifier.fillMaxWidth().height(6.dp),
        color=colors.secondary,trackColor=colors.surfaceVariant)
    Code("seen = set()\nfor x in a:\n    if x in seen:\n        return x\n    seen.add(x)")
}

@Composable private fun FreqLab(a:List<Int>) {
    val frames=remember(a) { freqTrace(a) }
    var step by rememberSaveable { mutableIntStateOf(0) }
    val f=frames[step]
    MapCells(a,active=f.index)
    Label("MAX COUNT   ${f.best}",colors.primary)
    MapPills("COUNTS DICT",f.seen,highlightKey=if(f.index in a.indices)a[f.index] else null)
    Body(f.note,colors.onSurface)
    MapPlayback(step,frames.size) { step=it }
    Code("counts = {}\nfor x in a:\n    counts[x] = counts.get(x, 0) + 1")
}

@Composable private fun ComplementLab(a:List<Int>,target:Int) {
    var brute by rememberSaveable { mutableStateOf(false) }
    var step by rememberSaveable(brute) { mutableIntStateOf(0) }
    val frames=remember(a,target,brute) { complementTrace(a,target,brute) }
    val safeStep=step.coerceIn(0,frames.lastIndex)
    val f=frames[safeStep]
    val bruteChecks=remember(a,target) { complementTrace(a,target,true).last().checks }
    val hashChecks=remember(a,target) { complementTrace(a,target,false).last().checks }
    val maxChecks=maxOf(1,bruteChecks,hashChecks)
    Label("TARGET   $target",colors.primary)
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        FilterChip(brute,{brute=true;step=0},{Text("Brute force")})
        FilterChip(!brute,{brute=false;step=0},{Text("Hash map")})
    }
    MapCells(a,
        active=if(f.found.isEmpty())f.index else -1,
        range=if(brute && f.found.isEmpty() && f.left>=0) listOf(f.left) else emptyList(),
        matched=f.found)
    if(!brute) {
        MapPills("SEEN   (VALUE: INDEX)",f.seen,
            highlightKey=if(f.found.isNotEmpty() && f.left in a.indices)a[f.left] else null)
    }
    Body(f.note,colors.onSurface)
    MapPlayback(safeStep,frames.size) { step=it }
    Label("TOTAL CHECKS   /   THIS INPUT")
    Body("Brute force   $bruteChecks")
    LinearProgressIndicator(progress={bruteChecks.toFloat()/maxChecks},modifier=Modifier.fillMaxWidth().height(6.dp),
        color=colors.primary,trackColor=colors.surfaceVariant)
    Body("Hash map   $hashChecks")
    LinearProgressIndicator(progress={hashChecks.toFloat()/maxChecks},modifier=Modifier.fillMaxWidth().height(6.dp),
        color=colors.secondary,trackColor=colors.surfaceVariant)
    Code(if(brute) "for i in range(len(a)):\n    for j in range(i + 1, len(a)):\n        if a[i] + a[j] == target:\n            return i, j"
         else "seen = {}\nfor i, x in enumerate(a):\n    need = target - x\n    if need in seen:\n        return seen[need], i\n    seen[x] = i")
}

@Composable private fun GroupLab(a:List<Int>) {
    var mod by rememberSaveable { mutableIntStateOf(3) }
    var step by rememberSaveable(mod) { mutableIntStateOf(0) }
    val frames=remember(a,mod) { groupTrace(a,mod) }
    val safeStep=step.coerceIn(0,frames.lastIndex)
    val f=frames[safeStep]
    Label("GROUP BY   x mod $mod",colors.primary)
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        listOf(2,3,4).forEach { m ->
            FilterChip(mod==m,{mod=m;step=0},{Text("mod $m")})
        }
    }
    MapCells(a,active=f.index)
    Label("BUCKETS   /   ${f.buckets.size}",colors.secondary)
    f.buckets.toSortedMap().forEach { (k,list) ->
        val hot=k==f.key && f.index>=0
        Row(Modifier.fillMaxWidth().background(if(hot)colors.primary.copy(alpha=.16f) else colors.background,RoundedCornerShape(10.dp))
            .border(1.dp,if(hot)colors.primary else colors.surfaceVariant,RoundedCornerShape(10.dp))
            .padding(horizontal=12.dp,vertical=8.dp),horizontalArrangement=Arrangement.SpaceBetween) {
            Text("bucket $k",fontFamily=mono,fontSize=13.sp,color=if(hot)colors.primary else colors.secondary)
            Text("$list",fontFamily=mono,fontSize=13.sp,color=colors.onSurface)
        }
    }
    Body(f.note,colors.onSurface)
    MapPlayback(safeStep,frames.size) { step=it }
    Code("groups = {}\nfor x in a:\n    k = x % $mod\n    groups.setdefault(k, []).append(x)")
}

@Composable private fun GrowWindowLab(a:List<Int>,limit:Int) {
    val frames=remember(a,limit) { growWindowTrace(a,limit) }
    var step by rememberSaveable { mutableIntStateOf(0) }
    val f=frames[step]
    val inWindow=if(f.left>=0 && f.right>=f.left) (f.left..f.right).toList() else emptyList()
    Label("LIMIT   $limit   /   SUM   ${f.total}   /   BEST   ${f.best}",colors.primary)
    MapCells(a,range=inWindow,matched=if(f.total<=limit && inWindow.size==f.best && f.best>0)inWindow else emptyList())
    Body(f.note,colors.onSurface)
    MapPlayback(step,frames.size) { step=it }
    Code("l = total = best = 0\nfor r, x in enumerate(a):\n    total += x\n    while total > limit:\n        total -= a[l]; l += 1\n    best = max(best, r - l + 1)")
}

@Composable private fun DistinctWindowLab(a:List<Int>) {
    val frames=remember(a) { distinctWindowTrace(a) }
    var step by rememberSaveable { mutableIntStateOf(0) }
    val f=frames[step]
    val inWindow=if(f.left>=0 && f.right>=f.left) (f.left..f.right).toList() else emptyList()
    Label("BEST DISTINCT LENGTH   ${f.best}",colors.primary)
    MapCells(a,range=inWindow)
    MapPills("WINDOW COUNTS",f.seen,highlightKey=if(f.index in a.indices)a[f.index] else null)
    Body(f.note,colors.onSurface)
    MapPlayback(step,frames.size) { step=it }
    Code("counts = {}\nl = best = 0\nfor r, x in enumerate(a):\n    counts[x] = counts.get(x, 0) + 1\n    while counts[x] > 1:\n        counts[a[l]] -= 1; l += 1\n    best = max(best, r - l + 1)")
}

@Composable private fun WindowTrapLab(a:List<Int>,target:Int) {
    val frames=remember(a,target) { naivePositiveWindowTrace(a,target) }
    var step by rememberSaveable { mutableIntStateOf(0) }
    val f=frames[step]
    val naiveHits=frames.last().hits
    val exactHits=remember(a,target) { countSubarraysWithSum(a,target) }
    val inWindow=if(f.left>=0 && f.right>=f.left) (f.left..f.right).toList() else emptyList()
    Label("TARGET   $target   /   WINDOW SUM   ${f.total}",colors.primary)
    MapCells(a,active=f.index,range=inWindow)
    Body(f.note,colors.onSurface)
    MapPlayback(step,frames.size) { step=it }
    Label("COMPARE ON THIS INPUT")
    val maxHits=maxOf(1,naiveHits,exactHits)
    Body("Naive window   •   $naiveHits ${if(naiveHits==1)"match" else "matches"}")
    LinearProgressIndicator(progress={naiveHits.toFloat()/maxHits},modifier=Modifier.fillMaxWidth().height(6.dp),
        color=colors.primary,trackColor=colors.surfaceVariant)
    Body("Prefix sum + map   •   $exactHits ${if(exactHits==1)"match" else "matches"}")
    LinearProgressIndicator(progress={exactHits.toFloat()/maxHits},modifier=Modifier.fillMaxWidth().height(6.dp),
        color=colors.tertiary,trackColor=colors.surfaceVariant)
    Code("# Fails with negative values:\nwhile total > target and l <= r:\n    total -= a[l]; l += 1")
}

@Composable private fun PrefixHashLab(a:List<Int>,k:Int,toggleSeed:Boolean) {
    var seedZero by rememberSaveable { mutableStateOf(true) }
    var step by rememberSaveable(seedZero) { mutableIntStateOf(0) }
    val activeSeed=if(toggleSeed) seedZero else true
    val frames=remember(a,k,activeSeed) { prefixHashTrace(a,k,activeSeed) }
    val safeStep=step.coerceIn(0,frames.lastIndex)
    val f=frames[safeStep]
    val need=f.total-k
    Label("TARGET k = $k   /   MATCHES   ${f.hits}",colors.primary)
    if(toggleSeed) {
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            FilterChip(seedZero,{seedZero=true;step=0},{Text("Seed {0: 1}")})
            FilterChip(!seedZero,{seedZero=false;step=0},{Text("No seed {}")})
        }
    }
    MapCells(a,active=f.index)
    Label(if(f.index<0)"TOTAL   0   /   READY" else "TOTAL   ${f.total}   /   NEED   $need   (+${f.checks})",
        if(f.checks>0) colors.tertiary else colors.secondary)
    MapPills("PREFIX COUNTS",f.seen,highlightKey=if(f.checks>0) need else null)
    Body(f.note,colors.onSurface)
    MapPlayback(safeStep,frames.size) { step=it }
    Code("counts = ${if(activeSeed)"{0: 1}" else "{}"}\ntotal = hits = 0\nfor x in a:\n    total += x\n    hits += counts.get(total - k, 0)\n    counts[total] = counts.get(total, 0) + 1")
}

@Composable private fun MapDrill() {
    var step by rememberSaveable { mutableIntStateOf(0) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var answer by rememberSaveable { mutableStateOf("") }
    val order=rememberSaveable { mapDrills.indices.shuffled().toIntArray() }
    val q=mapDrills[order[step]]
    Label("MIXED DRILL   /   ${step+1} OF ${mapDrills.size}")
    Heading(q.prompt,19)
    if(answer.isBlank()) {
        listOf("Hash map","Sliding window","Prefix sum + map").forEach { option ->
            OutlinedButton(onClick={if(answer.isBlank()){answer=option; if(option==q.answer) score++}},
                modifier=Modifier.fillMaxWidth()) { Text(option) }
        }
    } else {
        Body(if(answer==q.answer)"Correct • $answer" else "You chose $answer. The best fit is ${q.answer}.",
            if(answer==q.answer) colors.tertiary else colors.primary)
        Body(q.reason)
        Label("CORRECT   $score / ${step+1}")
        val end=step==mapDrills.lastIndex
        Action(if(end)"Play again" else "Next prompt") {
            if(end) { step=0; score=0; order.shuffle() } else step++
            answer=""
        }
    }
}
