package com.algoforge.app

import kotlin.math.abs
import kotlin.random.Random

val searchModes=listOf("prefixSuffix","zeroProduct","kadane","kadaneNeg","sortCost",
    "sortKey","binarySearch","binaryBounds","binaryAnswer","chooseOrder").map { "arrays.$it" }

data class ProductFrame(
    val phase:String,
    val index:Int,
    val left:List<Int>,
    val right:List<Int>,
    val out:List<Int>,
    val suffix:Int,
    val note:String
)

fun productExceptSelf(a:List<Int>):List<Int> {
    if(a.isEmpty()) return emptyList()
    val out=MutableList(a.size){ 1 }
    var prefix=1
    for(i in a.indices) {
        out[i]=prefix
        prefix*=a[i]
    }
    var suffix=1
    for(i in a.indices.reversed()) {
        out[i]*=suffix
        suffix*=a[i]
    }
    return out
}

fun prefixSuffixTrace(a:List<Int>):List<ProductFrame> = buildList {
    if(a.isEmpty()) {
        add(ProductFrame("Done",-1,emptyList(),emptyList(),emptyList(),1,"Empty list. Output is []."))
        return@buildList
    }
    val n=a.size
    val left=MutableList(n){ 1 }
    val right=MutableList(n){ 1 }
    val out=MutableList(n){ 1 }
    var prefix=1
    for(i in 0 until n) {
        left[i]=prefix
        out[i]=prefix
        add(ProductFrame("Left pass",i,left.toList(),right.toList(),out.toList(),1,
            "left[$i] = $prefix (product before index $i)."))
        prefix*=a[i]
    }
    var suffix=1
    for(i in n-1 downTo 0) {
        right[i]=suffix
        out[i]=left[i]*suffix
        add(ProductFrame("Right pass",i,left.toList(),right.toList(),out.toList(),suffix,
            "out[$i] = ${left[i]} × $suffix = ${out[i]}. Next suffix = ${suffix*a[i]}."))
        suffix*=a[i]
    }
}

data class KadaneFrame(
    val index:Int,
    val curStart:Int,
    val bestStart:Int,
    val bestEnd:Int,
    val curr:Int,
    val best:Int,
    val decision:String,
    val note:String
)

fun kadaneMax(a:List<Int>):Int {
    require(a.isNotEmpty())
    var curr=a[0]
    var best=a[0]
    for(i in 1 until a.size) {
        curr=maxOf(a[i],curr+a[i])
        best=maxOf(best,curr)
    }
    return best
}

fun kadaneTrace(a:List<Int>,startAtZeroBug:Boolean=false):List<KadaneFrame> = buildList {
    require(a.isNotEmpty())
    if(startAtZeroBug) {
        var curr=0
        var best=0
        var curStart=0
        var bestStart=-1
        var bestEnd=-1
        for(i in a.indices) {
            val sum=curr+a[i]
            val reset=sum<0
            curr=if(reset) 0 else sum
            if(reset) curStart=i+1
            if(curr>best) {
                best=curr
                bestStart=curStart
                bestEnd=i
            }
            add(KadaneFrame(i,curStart,bestStart,bestEnd,curr,best,
                if(reset)"Reset to 0" else "Extend",
                if(reset)"curr + (${a[i]}) = $sum < 0 → reset curr to 0. Best stays $best."
                else "curr = $curr. Best so far is $best."))
        }
        return@buildList
    }
    var curr=a[0]
    var best=a[0]
    var curStart=0
    var bestStart=0
    var bestEnd=0
    add(KadaneFrame(0,0,0,0,curr,best,"Start",
        "Start at a[0] = ${a[0]}. curr = $curr, best = $best."))
    for(i in 1 until a.size) {
        val extend=curr+a[i]
        val restart=a[i]>extend
        if(restart) {
            curr=a[i]
            curStart=i
        } else {
            curr=extend
        }
        if(curr>best) {
            best=curr
            bestStart=curStart
            bestEnd=i
        }
        add(KadaneFrame(i,curStart,bestStart,bestEnd,curr,best,
            if(restart)"Restart" else "Extend",
            if(restart)"${a[i]} > $extend → restart at index $i. curr = $curr, best = $best."
            else "$extend ≥ ${a[i]} → extend [$curStart..$i]. curr = $curr, best = $best."))
    }
}

enum class SortKeyMode(val label:String) {
    VALUE("Value"),
    ABS("abs(x)"),
    ABS_THEN_VALUE("(abs(x), x)")
}

data class TaggedInt(val origin:Int,val value:Int)

fun stableSortByKey(a:List<Int>,mode:SortKeyMode):List<TaggedInt> {
    val items=a.mapIndexed(::TaggedInt)
    return when(mode) {
        SortKeyMode.VALUE -> items.sortedWith(compareBy { it.value })
        SortKeyMode.ABS -> items.sortedWith(compareBy { abs(it.value) })
        SortKeyMode.ABS_THEN_VALUE -> items.sortedWith(compareBy<TaggedInt> { abs(it.value) }.thenBy { it.value })
    }
}

data class SearchFrame(
    val lo:Int,
    val hi:Int,
    val mid:Int,
    val checks:Int,
    val found:Int=-1,
    val feasible:Boolean?=null,
    val days:Int?=null,
    val note:String
)

private fun requireSorted(a:List<Int>) {
    require(a.zipWithNext().all { it.first<=it.second })
}

fun linearSearchChecks(a:List<Int>,target:Int):Int {
    for((i,x) in a.withIndex()) if(x==target) return i+1
    return a.size
}

fun binarySearchTrace(a:List<Int>,target:Int):List<SearchFrame> = buildList {
    requireSorted(a)
    var lo=0
    var hi=a.lastIndex
    var checks=0
    while(lo<=hi) {
        val mid=lo+(hi-lo)/2
        checks++
        when {
            a[mid]==target -> {
                add(SearchFrame(lo,hi,mid,checks,found=mid,
                    note="a[$mid] = ${a[mid]} == $target. Found at index $mid in $checks checks."))
                return@buildList
            }
            a[mid]<target -> {
                add(SearchFrame(lo,hi,mid,checks,
                    note="a[$mid] = ${a[mid]} < $target. Discard left half → lo = ${mid+1}."))
                lo=mid+1
            }
            else -> {
                add(SearchFrame(lo,hi,mid,checks,
                    note="a[$mid] = ${a[mid]} > $target. Discard right half → hi = ${mid-1}."))
                hi=mid-1
            }
        }
    }
    add(SearchFrame(lo,hi,-1,checks,found=-1,
        note="$target not found after $checks checks (lo > hi)."))
}

fun lowerBound(a:List<Int>,target:Int):Int {
    requireSorted(a)
    var lo=0
    var hi=a.size
    while(lo<hi) {
        val mid=lo+(hi-lo)/2
        if(a[mid]<target) lo=mid+1 else hi=mid
    }
    return lo
}

fun upperBound(a:List<Int>,target:Int):Int {
    requireSorted(a)
    var lo=0
    var hi=a.size
    while(lo<hi) {
        val mid=lo+(hi-lo)/2
        if(a[mid]<=target) lo=mid+1 else hi=mid
    }
    return lo
}

fun boundTrace(a:List<Int>,target:Int,upper:Boolean=false):List<SearchFrame> = buildList {
    requireSorted(a)
    var lo=0
    var hi=a.size
    var checks=0
    while(lo<hi) {
        val mid=lo+(hi-lo)/2
        checks++
        val moveRight=if(upper) a[mid]<=target else a[mid]<target
        val op=if(upper)"≤" else "<"
        add(SearchFrame(lo,hi,mid,checks,
            note=if(moveRight)"a[$mid] = ${a[mid]} $op $target → lo = ${mid+1}."
                 else "a[$mid] = ${a[mid]} is past boundary → hi = $mid."))
        if(moveRight) lo=mid+1 else hi=mid
    }
    add(SearchFrame(lo,hi,-1,checks,
        note="Converged at index $lo (${if(upper)"first > $target" else "first ≥ $target"})."))
}

fun daysNeeded(weights:List<Int>,capacity:Int):Int {
    require(weights.isNotEmpty() && weights.all { it>0 } && capacity>=weights.max())
    var days=1
    var load=0
    for(w in weights) {
        if(load+w>capacity) {
            days++
            load=w
        } else {
            load+=w
        }
    }
    return days
}

fun minCapacity(weights:List<Int>,days:Int):Int {
    require(weights.isNotEmpty() && weights.all { it>0 } && days>0)
    var lo=weights.max()
    var hi=weights.sum()
    while(lo<hi) {
        val mid=lo+(hi-lo)/2
        if(daysNeeded(weights,mid)<=days) hi=mid else lo=mid+1
    }
    return lo
}

fun answerTrace(weights:List<Int>,days:Int):List<SearchFrame> = buildList {
    require(weights.isNotEmpty() && weights.all { it>0 } && days>0)
    var lo=weights.max()
    var hi=weights.sum()
    var checks=0
    while(lo<hi) {
        val mid=lo+(hi-lo)/2
        checks++
        val needed=daysNeeded(weights,mid)
        val ok=needed<=days
        add(SearchFrame(lo,hi,mid,checks,feasible=ok,days=needed,
            note=if(ok)"Capacity $mid needs $needed day(s) ≤ $days ✓. Try smaller → hi = $mid."
                 else "Capacity $mid needs $needed day(s) > $days ✗. Need bigger → lo = ${mid+1}."))
        if(ok) hi=mid else lo=mid+1
    }
    val finalDays=daysNeeded(weights,lo)
    add(SearchFrame(lo,hi,-1,checks,feasible=true,days=finalDays,
        note="Minimum feasible capacity is $lo ($finalDays day(s))."))
}

val searchDrills=listOf(
    Drill("Compute the product of every element except a[i] without using division.","Prefix / suffix","Build left products and right products in two linear passes."),
    Drill("Find the largest sum of any non-empty contiguous subarray when negative numbers appear.","Kadane","At each index choose max(x, curr + x) and keep the global best."),
    Drill("Find the first index of target in a sorted list of one million timestamps.","Binary search","Sorted order lets you halve the candidate range on every comparison."),
    Drill("Find the closest pair of values in an unsorted array without a hash table.","Sort first","After sorting in O(n log n), the closest values sit side by side."),
    Drill("Compute the highest value to the left and to the right of every index in linear time.","Prefix / suffix","One forward pass and one backward pass fill both sides cleanly."),
    Drill("Find the minimum truck capacity needed to ship ordered packages within d days.","Binary search","Feasibility is monotonic: if capacity x works, every larger capacity also works."),
    Drill("Track the maximum single-run profit over daily gains and losses in O(1) extra space.","Kadane","Only curr and best are needed; no prefix array or nested loop."),
    Drill("Sort records by score while preserving the original order of tied entries.","Sort first","Python's Timsort is stable, keeping equal-key items in input order.")
)

fun breakerBattle(run:Int):List<Challenge> {
    val rng=Random(run+331)
    val drill=searchDrills[(run+1)%searchDrills.size]
    val p=if(run==0) listOf(2,0,4,5) else listOf(rng.nextInt(2,6),0,rng.nextInt(2,6),rng.nextInt(2,6))
    val prodAns=p[0]*p[2]*p[3]
    val prodSum=p[0]+p[2]+p[3]
    val neg=if(run==0) listOf(-5,-2,-8,-3) else List(4){ rng.nextInt(-9,0) }
    val kArr=if(run==0) listOf(-2,4,-1,3,-5) else List(5){ rng.nextInt(-5,6) }
    val bArr=if(run==0) listOf(1,3,3,3,5,7) else {
        val base=List(4){ rng.nextInt(1,10) }
        val dup=base[rng.nextInt(base.size)]
        (base+listOf(dup,dup)).sorted()
    }
    val target=if(run==0) 3 else bArr.groupingBy { it }.eachCount().maxBy { it.value }.key
    fun q(phase:String,id:String,prompt:String,code:String,options:List<String>,why:String)=
        Challenge(phase,"arrays.$id",prompt,code,options.first(),options.shuffled(rng),why,options.size==1)
    return listOf(
        q("Recognise","chooseOrder","Which approach best fits this task?",drill.prompt,
            listOf(drill.answer)+searchDrills.map{ it.answer }.distinct().filter{ it!=drill.answer },drill.reason),
        q("Product","zeroProduct","What is out[1] for product-except-self without division?",
            "a = $p",listOf("$prodAns","0","$prodSum"),
            "Ignore a[1] = 0 and multiply the other three values: ${p[0]} × ${p[2]} × ${p[3]} = $prodAns."),
        q("Debug","kadaneNeg","All values may be negative. Pick the correct initial value for curr and best.",
            "a = $neg\ncurr = best = ___",listOf("a[0]","0","len(a)"),
            "Starting at 0 falsely beats every negative value. Initialize from the first element a[0]."),
        q("Kadane","kadane","Enter the largest sum of any non-empty contiguous subarray.",
            "a = $kArr",listOf(kadaneMax(kArr).toString()),
            "Trace curr = max(x, curr + x) and keep the maximum value seen in best."),
        q("Bounds","binaryBounds","Enter the index returned by bisect_left(a, $target).",
            "a = $bArr\ntarget = $target",listOf(lowerBound(bArr,target).toString()),
            "bisect_left returns the first index where a[i] >= $target.")
    )
}
