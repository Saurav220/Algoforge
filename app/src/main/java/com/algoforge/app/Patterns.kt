package com.algoforge.app

import kotlin.random.Random

val patternModes=listOf("dutchFlag","cyclicSort","missingNum","mergeIntervals","intervalPoints",
    "diffArray","matrixScan","matrixSpiral","xorMath","choosePattern").map { "arrays.$it" }

data class FlagFrame(val row:List<Int>,val lo:Int,val mid:Int,val hi:Int,val swaps:Int,val note:String)

fun dutchFlagTrace(a:List<Int>):List<FlagFrame> = buildList {
    require(a.all { it in 0..2 })
    if(a.isEmpty()) {
        add(FlagFrame(emptyList(),0,0,-1,0,"Empty list. Already partitioned."))
        return@buildList
    }
    val row=a.toMutableList()
    var lo=0
    var mid=0
    var hi=row.lastIndex
    var swaps=0
    while(mid<=hi) {
        when(row[mid]) {
            0 -> {
                if(lo!=mid) {
                    val tmp=row[lo]; row[lo]=row[mid]; row[mid]=tmp; swaps++
                }
                add(FlagFrame(row.toList(),lo,mid,hi,swaps,"0 at mid → swap with lo ($lo). Advance both lo and mid."))
                lo++; mid++
            }
            1 -> {
                add(FlagFrame(row.toList(),lo,mid,hi,swaps,"1 at mid → already in middle zone. Advance mid."))
                mid++
            }
            else -> {
                if(mid!=hi) {
                    val tmp=row[mid]; row[mid]=row[hi]; row[hi]=tmp; swaps++
                }
                add(FlagFrame(row.toList(),lo,mid,hi,swaps,"2 at mid → swap with hi ($hi). Shrink hi only; inspect new mid next."))
                hi--
            }
        }
    }
    add(FlagFrame(row.toList(),lo,mid,hi,swaps,"Done • $swaps swaps in one pass with O(1) extra space."))
}

data class CyclicFrame(val row:List<Int>,val i:Int,val target:Int,val swaps:Int,val note:String)

fun cyclicTrace(a:List<Int>):List<CyclicFrame> = buildList {
    require(a.all { it in 1..a.size })
    if(a.isEmpty()) {
        add(CyclicFrame(emptyList(),-1,-1,0,"Empty list. Nothing to place."))
        return@buildList
    }
    val row=a.toMutableList()
    var swaps=0
    for(i in row.indices) {
        while(row[i]!=row[row[i]-1]) {
            val home=row[i]-1
            val v=row[i]
            val tmp=row[home]; row[home]=row[i]; row[i]=tmp
            swaps++
            add(CyclicFrame(row.toList(),i,home,swaps,"Place $v into home index $home (swap #$swaps)."))
        }
        val v=row[i]
        val home=v-1
        add(CyclicFrame(row.toList(),i,home,swaps,
            if(home==i)"Index $i already holds $v."
            else "Duplicate $v detected (home $home already holds $v). Advance i."))
    }
    add(CyclicFrame(row.toList(),-1,-1,swaps,"Done • $swaps total swaps."))
}

fun findMissingAndDuplicate(a:List<Int>):Pair<Int,Int>? {
    val row=cyclicTrace(a).last().row
    for(i in row.indices) {
        if(row[i]!=i+1) return (i+1) to row[i]
    }
    return null
}

data class Interval(val start:Int,val end:Int) {
    init { require(start<=end) }
}

data class IntervalFrame(val sorted:List<Interval>,val index:Int,val merged:List<Interval>,val note:String)

fun mergeIntervals(items:List<Interval>):List<Interval> {
    if(items.isEmpty()) return emptyList()
    val sorted=items.sortedWith(compareBy(Interval::start,Interval::end))
    val out=mutableListOf(sorted.first())
    for(cur in sorted.drop(1)) {
        val last=out.last()
        if(cur.start<=last.end) out[out.lastIndex]=Interval(last.start,maxOf(last.end,cur.end))
        else out.add(cur)
    }
    return out
}

fun mergeIntervalsTrace(items:List<Interval>):List<IntervalFrame> = buildList {
    if(items.isEmpty()) {
        add(IntervalFrame(emptyList(),-1,emptyList(),"No intervals to merge."))
        return@buildList
    }
    val sorted=items.sortedWith(compareBy(Interval::start,Interval::end))
    val out=mutableListOf(sorted.first())
    add(IntervalFrame(sorted,0,out.toList(),"Start with [${sorted[0].start}, ${sorted[0].end}]."))
    for(i in 1 until sorted.size) {
        val cur=sorted[i]
        val last=out.last()
        if(cur.start<=last.end) {
            val next=Interval(last.start,maxOf(last.end,cur.end))
            out[out.lastIndex]=next
            add(IntervalFrame(sorted,i,out.toList(),"[${cur.start}, ${cur.end}] overlaps [${last.start}, ${last.end}] → merge to [${next.start}, ${next.end}]."))
        } else {
            out.add(cur)
            add(IntervalFrame(sorted,i,out.toList(),"[${cur.start}, ${cur.end}] is disjoint → append."))
        }
    }
}

fun greedyMaxNonOverlapping(items:List<Interval>,byEnd:Boolean=true):List<Interval> {
    if(items.isEmpty()) return emptyList()
    val sorted=if(byEnd) items.sortedWith(compareBy(Interval::end,Interval::start))
               else items.sortedWith(compareBy(Interval::start,Interval::end))
    val kept=mutableListOf(sorted.first())
    for(cur in sorted.drop(1)) {
        if(cur.start>=kept.last().end) kept.add(cur)
    }
    return kept
}

data class RangeUpdate(val l:Int,val r:Int,val delta:Int)
data class DiffFrame(val diff:List<Int>,val values:List<Int>,val active:IntRange?,val phase:String,val note:String)

fun applyDiff(n:Int,updates:List<RangeUpdate>):List<Int> {
    require(n>=0)
    val diff=IntArray(n+1)
    for(u in updates) {
        require(u.l in 0..u.r && u.r<n)
        diff[u.l]+=u.delta
        diff[u.r+1]-=u.delta
    }
    var run=0
    return List(n) { i -> run+=diff[i]; run }
}

fun diffTrace(n:Int,updates:List<RangeUpdate>):List<DiffFrame> = buildList {
    require(n>=0)
    val diff=MutableList(n+1){ 0 }
    val zeros=List(n){ 0 }
    add(DiffFrame(diff.toList(),zeros,null,"Init","Start with diff = [0] * ${n+1}."))
    for(u in updates) {
        require(u.l in 0..u.r && u.r<n)
        diff[u.l]+=u.delta
        diff[u.r+1]-=u.delta
        val sign=if(u.delta>=0)"+" else ""
        add(DiffFrame(diff.toList(),zeros,u.l..u.r,"Update",
            "Update $sign${u.delta} on [${u.l}..${u.r}]: diff[${u.l}] $sign${u.delta}, diff[${u.r+1}] ${if(-u.delta>=0)"+" else ""}${-u.delta}."))
    }
    val finalVals=MutableList(n){ 0 }
    var run=0
    for(i in 0 until n) {
        run+=diff[i]
        finalVals[i]=run
    }
    add(DiffFrame(diff.toList(),finalVals.toList(),0 until n,"Prefix sum","Single prefix pass over diff[:$n] produces $finalVals."))
}

fun matrixNeighbours(rows:Int,cols:Int,r:Int,c:Int):List<Pair<Int,Int>> =
    listOf(-1 to 0,1 to 0,0 to -1,0 to 1)
        .map { (dr,dc)->(r+dr) to (c+dc) }
        .filter { (nr,nc)->nr in 0 until rows && nc in 0 until cols }

data class SpiralFrame(
    val order:List<Pair<Int,Int>>,
    val values:List<Int>,
    val top:Int,
    val bottom:Int,
    val left:Int,
    val right:Int,
    val note:String
)

fun spiralOrder(grid:List<List<Int>>):List<Int> {
    if(grid.isEmpty() || grid.first().isEmpty()) return emptyList()
    val out=mutableListOf<Int>()
    var top=0
    var bottom=grid.lastIndex
    var left=0
    var right=grid.first().lastIndex
    while(top<=bottom && left<=right) {
        for(c in left..right) out.add(grid[top][c])
        top++
        for(r in top..bottom) out.add(grid[r][right])
        right--
        if(top<=bottom) {
            for(c in right downTo left) out.add(grid[bottom][c])
            bottom--
        }
        if(left<=right) {
            for(r in bottom downTo top) out.add(grid[r][left])
            left++
        }
    }
    return out
}

fun spiralTrace(grid:List<List<Int>>):List<SpiralFrame> = buildList {
    if(grid.isEmpty() || grid.first().isEmpty()) {
        add(SpiralFrame(emptyList(),emptyList(),0,-1,0,-1,"Empty matrix."))
        return@buildList
    }
    val order=mutableListOf<Pair<Int,Int>>()
    val values=mutableListOf<Int>()
    var top=0
    var bottom=grid.lastIndex
    var left=0
    var right=grid.first().lastIndex
    fun visit(r:Int,c:Int,dir:String) {
        order.add(r to c)
        values.add(grid[r][c])
        add(SpiralFrame(order.toList(),values.toList(),top,bottom,left,right,
            "$dir → visit ($r, $c) = ${grid[r][c]}."))
    }
    while(top<=bottom && left<=right) {
        for(c in left..right) visit(top,c,"Right")
        top++
        for(r in top..bottom) visit(r,right,"Down")
        right--
        if(top<=bottom) {
            for(c in right downTo left) visit(bottom,c,"Left")
            bottom--
        }
        if(left<=right) {
            for(r in bottom downTo top) visit(r,left,"Up")
            left++
        }
    }
}

fun transpose(grid:List<List<Int>>):List<List<Int>> {
    if(grid.isEmpty() || grid.first().isEmpty()) return emptyList()
    val rows=grid.size
    val cols=grid.first().size
    return List(cols) { c -> List(rows) { r -> grid[r][c] } }
}

fun rotate90CW(grid:List<List<Int>>):List<List<Int>> = transpose(grid).map { it.reversed() }

data class XorFrame(val index:Int,val acc:Int,val note:String)

fun xorUnique(a:List<Int>):Int = a.fold(0) { acc,x -> acc xor x }

fun xorTrace(a:List<Int>):List<XorFrame> = buildList {
    var acc=0
    add(XorFrame(-1,0,"Start with acc = 0 (identity for XOR)."))
    for((i,x) in a.withIndex()) {
        val prev=acc
        acc=acc xor x
        add(XorFrame(i,acc,"$prev ^ $x = $acc (0b${acc.toString(2).padStart(4,'0')})."))
    }
}

data class MajorityFrame(val index:Int,val candidate:Int,val votes:Int,val note:String)

fun majorityVote(a:List<Int>):Int {
    require(a.isNotEmpty())
    var candidate=0
    var votes=0
    for(x in a) {
        if(votes==0) candidate=x
        votes+=if(x==candidate) 1 else -1
    }
    return candidate
}

fun majorityTrace(a:List<Int>):List<MajorityFrame> = buildList {
    require(a.isNotEmpty())
    var candidate=0
    var votes=0
    for((i,x) in a.withIndex()) {
        val reset=votes==0
        if(reset) candidate=x
        votes+=if(x==candidate) 1 else -1
        add(MajorityFrame(i,candidate,votes,
            when {
                reset -> "votes was 0 → adopt candidate = $candidate (votes = 1)."
                x==candidate -> "Matches $candidate → votes rises to $votes."
                else -> "Cancels one vote for $candidate → votes drops to $votes."
            }))
    }
}

val patternDrills=listOf(
    Drill("Sort an array containing only 0, 1 and 2 in one pass with O(1) extra space.","3-way / cyclic","Maintain lo, mid and hi regions in a single linear pass."),
    Drill("Apply 10,000 range additions +d over [l, r] and read the final array once.","Diff array","Record only two endpoints per update, then run one prefix sum at the end."),
    Drill("Combine all overlapping meeting time ranges into disjoint blocks.","Intervals","Sort by start time and extend the previous interval when start <= prev_end."),
    Drill("Rotate an n × n image 90 degrees clockwise in place without allocating a second grid.","Matrix / XOR","Transpose across the main diagonal, then reverse every row."),
    Drill("Find the missing number in a list of values from 1..n using O(1) extra space.","3-way / cyclic","Place each value v at its home index v − 1 and scan for the mismatched slot."),
    Drill("Select the maximum number of non-overlapping classes from start/end times.","Intervals","Sort by end time so each pick leaves the maximum remaining room."),
    Drill("Track passenger counts across many [pickup, dropoff) bus segments in O(n + q).","Diff array","Add passengers at pickup and subtract at dropoff, then prefix sum."),
    Drill("Find the one element that appears once while every other element appears twice.","Matrix / XOR","Pairs cancel under XOR (x ^ x = 0), leaving only the unique value.")
)

fun sovereignBattle(run:Int):List<Challenge> {
    val rng=Random(run+409)
    val drill=patternDrills[(run+1)%patternDrills.size]
    val a=if(run==0) listOf(2,0,2,1,1,0) else List(6){ rng.nextInt(0,3) }
    val s1=if(run==0) 1 else rng.nextInt(1,5)
    val e1=s1+5
    val s2=s1+1
    val e2=s1+3
    val updates=if(run==0) listOf(RangeUpdate(1,3,2),RangeUpdate(2,4,3))
                else listOf(RangeUpdate(0,2,rng.nextInt(1,6)),RangeUpdate(1,3,rng.nextInt(1,6)))
    val u=if(run==0) listOf(4,1,2,1,2) else {
        val picks=(1..15).shuffled(rng).take(3)
        listOf(picks[0],picks[1],picks[2],picks[1],picks[2]).shuffled(rng)
    }
    fun q(phase:String,id:String,prompt:String,code:String,options:List<String>,why:String)=
        Challenge(phase,"arrays.$id",prompt,code,options.first(),options.shuffled(rng),why,options.size==1)
    return listOf(
        q("Recognise","choosePattern","Which pattern best solves this problem?",drill.prompt,
            listOf(drill.answer)+patternDrills.map{ it.answer }.distinct().filter{ it!=drill.answer },drill.reason),
        q("Debug","dutchFlag","After swapping a[mid] == 2 with a[hi], how should the pointers update?",
            "a = $a\na[mid], a[hi] = a[hi], a[mid]\n___",
            listOf("hi -= 1  (keep mid)","mid += 1; hi -= 1","lo += 1; hi -= 1"),
            "The value swapped in from hi has not been inspected yet, so keep mid where it is."),
        q("Intervals","mergeIntervals","When merging these two sorted intervals, what is the merged end?",
            "intervals = [[$s1, $e1], [$s2, $e2]]",
            listOf("$e1","$e2","${e1+e2}"),
            "Use max(prev_end, cur_end) = max($e1, $e2) = $e1 so nested intervals are never shortened."),
        q("Diff","diffArray","Start with n = 5 zeroes. Enter the final value at index 2 after both inclusive updates.",
            updates.joinToString("\n"){ "+${it.delta} on [${it.l}..${it.r}]" },
            listOf(applyDiff(5,updates)[2].toString()),
            "Sum the deltas of every update covering index 2."),
        q("XOR","xorMath","Every number appears twice except one. Enter the unique value.",
            "a = $u",listOf(xorUnique(u).toString()),
            "Pairs cancel via x ^ x = 0, leaving only the single unpaired number.")
    )
}
