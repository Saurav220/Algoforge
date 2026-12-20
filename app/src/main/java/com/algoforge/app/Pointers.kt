package com.algoforge.app

import kotlin.random.Random

val pointerModes=listOf("swap","flip","rotate","brute","pairs","compact","zeros","dedup","remove","choose").map{"arrays.$it"}

data class PointerFrame(
    val row:List<Int>,val i:Int,val j:Int,val note:String,
    val checks:Int=0,val found:Boolean=false,val kept:Int?=null,val swapped:Boolean=false
)

fun pointerTrace(id:String,values:List<Int>,parameter:Int):List<PointerFrame> = buildList {
    require(id in pointerModes)
    if(id in setOf("arrays.dedup","arrays.pairs","arrays.choose"))
        require(values.zipWithNext().all{(a,b)->a<=b})
    val a=values.toMutableList()
    fun record(i:Int,j:Int,note:String,checks:Int=0,found:Boolean=false,kept:Int?=null,swap:Boolean=false) {
        add(PointerFrame(a.toList(),i,j,note,checks,found,kept,swap))
    }
    fun reverse(start:Int,end:Int,phase:String) {
        var l=start
        var r=end
        while(l<r) {
            record(l,r,"$phase • Exchange ${a[l]} and ${a[r]}.")
            val tmp=a[l]
            a[l]=a[r]
            a[r]=tmp
            record(l,r,"$phase • Positions $l and $r swapped.",swap=true)
            if(id=="arrays.swap") break
            l++;r--
        }
    }
    when(id) {
        "arrays.swap","arrays.flip","arrays.rotate" -> {
            if(id=="arrays.rotate") {
                val k=if(a.isEmpty()) 0 else Math.floorMod(parameter,a.size)
                record(-1,-1,"Rotate right by $k after wrapping around the array.")
                if(k!=0) {
                    reverse(0,a.lastIndex,"1 · Reverse all")
                    reverse(0,k-1,"2 · Reverse first $k")
                    reverse(k,a.lastIndex,"3 · Reverse rest")
                }
            } else reverse(0,a.lastIndex,if(id=="arrays.swap")"Swap ends" else "Reverse")
            record(-1,-1,"Done • ${count{it.swapped}} swaps. The algorithm uses constant extra space.")
        }
        "arrays.pairs","arrays.brute","arrays.choose" -> {
            var l=0
            var r=if(id=="arrays.brute")1 else a.lastIndex
            var checks=0
            while(l<r && r<a.size) {
                val sum=a[l]+a[r]
                val pair="${a[l]} + ${a[r]} = $sum"
                checks++
                if(sum==parameter) {
                    record(l,r,"$pair • Target found at $l and $r.",checks,true)
                    return@buildList
                }
                if(id=="arrays.brute") {
                    record(l,r,"$pair • No match. Continue in index order.",checks)
                    r++
                    if(r==a.size) {l++;r=l+1}
                } else if(sum<parameter) {
                    record(l,r,"$pair • Even the largest partner falls short. Drop index $l.",checks)
                    l++
                } else {
                    record(l,r,"$pair • Even the smallest partner overshoots. Drop index $r.",checks)
                    r--
                }
            }
            record(-1,-1,"No pair of distinct positions reaches $parameter.",checks)
        }
        else -> {
            var w=0
            for(r in a.indices) {
                val x=a[r]
                val keep=when(id) {
                    "arrays.compact"->x>0
                    "arrays.zeros"->x!=0
                    "arrays.dedup"->w==0 || a[w-1]!=x
                    else->x!=parameter
                }
                record(r,w,"Read $x at index $r. ${if(keep)"Keep it at $w." else "Skip it. W stays put."}",kept=w)
                if(keep) {
                    if(id=="arrays.zeros") a[r]=a[w]
                    a[w]=x
                    val old=w++
                    record(r,old,"Kept $x. Next write index is $w.",kept=w,swap=id=="arrays.zeros" && r!=old)
                }
            }
            record(-1,-1,if(id=="arrays.zeros")"Done. Nonzero values keep their order."
                else "Keep the first $w items. Ignore the remaining slots.",kept=w)
        }
    }
}

fun sentinelBattle(run:Int):List<Challenge> {
    val rng=Random(run+101)
    val a=if(run==0) listOf(1,3,4,7,9) else (1..15).shuffled(rng).take(5).sorted()
    val k=if(run==0) 2 else rng.nextInt(1,5)
    val target=a[0]+a[2]
    val repeated=(a.take(k)+a.take(2)).sorted()
    fun phase(title:String,topic:String,prompt:String,code:String,opts:List<String>,why:String) =
        Challenge(title,"arrays.$topic",prompt,code,opts.first(),opts.shuffled(rng),why,opts.size==1)
    return listOf(
        phase("Recognise","zeros","Keep the nonzero values in order and move zeroes to the end in one scan. Which strategy works?",
            "a = [0, ${a[0]}, 0, ${a[1]}]",listOf("Read and write pointers","Sort all values","Reverse the array"),
            "Scan left to right. Each nonzero value belongs at the next free position."),
        phase("Eliminate","pairs","The list is sorted. Which endpoint can you safely discard first?",
            "a = $a\ntarget = $target",listOf("Right endpoint","Left endpoint","Both endpoints"),
            "The smallest possible partner for ${a.last()} is ${a.first()}. Compare their sum with $target."),
        phase("Debug","flip","Which condition stops a reversal before the pointers cross?",
            "l, r = 0, len(a) - 1\nwhile ___:\n    a[l], a[r] = a[r], a[l]\n    l += 1\n    r -= 1",
            listOf("l < r","l != r","l > r"),"For an even length the pointers cross without meeting. Only swap while the left index is smaller."),
        phase("Rotate","rotate","After rotating right by $k, enter the new first value.","a = $a",
            listOf(a[a.size-k].toString()),"Move the final $k items to the front, keeping their original order."),
        phase("Compact","dedup","Remove duplicates in place. Enter the length of the unique prefix.","a = $repeated",
            listOf(repeated.distinct().size.toString()),"Count one kept item for each run of equal neighbours.")
    )
}
