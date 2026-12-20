package com.algoforge.app

import kotlin.random.Random

val rangeModes=listOf("range","enumerateRanges","fixed","rangeTotals","sequence",
    "subsets","mask","distinguish","prefix","growth").map{"arrays.$it"}

fun intervals(n:Int,width:Int?=null):List<IntRange> = buildList {
    for(start in 0 until n) {
        if(width==null) for(end in start until n) add(start..end)
        else if(width>0 && start+width<=n) add(start until start+width)
    }
}

fun selected(n:Int,mask:Int)=(0 until n).filter { mask and (1 shl it)!=0 }
fun prefix(a:List<Int>)=a.runningFold(0,Int::plus)
fun query(p:List<Int>,start:Int,stop:Int):Int {
    require(start in 0..stop && stop in p.indices)
    return p[stop]-p[start]
}

// Number of values inspected when each non-empty range is summed from scratch.
fun directCost(n:Int)=n.toLong()*(n+1)*(n+2)/6

data class Drill(val prompt:String,val answer:String,val reason:String)
val drills=listOf(
    Drill("Find the best sales total over seven consecutive days.","Subarray","Every day between the endpoints must be included."),
    Drill("Keep letters in their original order to spell a word. You may skip letters.","Subsequence","Gaps are allowed. Order still matters."),
    Drill("Pick teammates from a roster. Listing the same team backwards changes nothing.","Subset","Only membership matters."),
    Drill("Find the longest uninterrupted run of positive readings.","Subarray","Uninterrupted means no skipped readings."),
    Drill("Select increasing scores in the order they occurred. You may skip games.","Subsequence","Scores retain their time order even across gaps."),
    Drill("Choose tools that fit a bag. Their packing order is irrelevant.","Subset","Each tool is included or excluded independently."),
    Drill("Choose a start and finish and pay for every station between them, including both ends.","Subarray","A pair of endpoints determines a full interval."),
    Drill("Delete any number of characters without rearranging the survivors.","Subsequence","Each surviving character keeps its place relative to the others."),
    Drill("Choose which switches to enable. The order of activation does not matter.","Subset","The enabled switches form a set.")
)

fun wardenBattle(run:Int):List<Challenge> {
    val random=Random(run+173)
    val a=if(run==0) listOf(3,-2,5,1) else List(4){random.nextInt(-4,9)}
    val n=if(run==0) 4 else random.nextInt(3,8)
    val mask=if(run==0) 5 else random.nextInt(1,16)
    val p=prefix(a)
    fun question(phase:String,id:String,text:String,example:String,answers:List<String>,hint:String)=
        Challenge(phase,"arrays.$id",text,example,answers.first(),answers.shuffled(random),hint,answers.size==1)
    val drill=drills[(run+1)%drills.size]
    return listOf(
        question("Recognise","distinguish","Which structure best describes the task?",drill.prompt,
            listOf(drill.answer)+drills.map{it.answer}.distinct().filter{it!=drill.answer},drill.reason),
        question("Boundaries","range","Which indices does this Python slice include?","a = $a\na[1:3]",
            listOf("1 and 2","1, 2 and 3","0 and 1"),"Include the start. Stop just before index 3."),
        question("Debug","prefix","P starts with zero. Which expression sums a[l:r]?",
            "a = $a\nP = $p\nl, r = 1, 4",listOf("P[r] - P[l]","P[r-1] - P[l]","P[l] - P[r]"),
            "Remove the sum of the first l items from the sum of the first r items."),
        question("Count","enumerateRanges","How many non-empty contiguous ranges exist? Count by position.",
            "n = $n",listOf((n*(n+1)/2).toString()),"For each starting point, count the legal ends. Add n + (n − 1) + … + 1."),
        question("Adapt","mask","Each set bit selects one item. Enter the number of selected items.",
            "mask = 0b${mask.toString(2).padStart(4,'0')}",listOf(mask.countOneBits().toString()),"Read the mask one bit at a time and count the ones.")
    )
}
