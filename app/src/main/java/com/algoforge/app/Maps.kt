package com.algoforge.app

import kotlin.random.Random

val mapModes=listOf("hashSet","freq","complement","group","growWindow",
    "distinctWindow","windowTrap","prefixHash","subarrayCount","chooseMap").map { "arrays.$it" }

data class MapFrame(
    val index:Int,
    val left:Int=-1,
    val right:Int=-1,
    val seen:Map<Int,Int> = emptyMap(),
    val found:List<Int> = emptyList(),
    val checks:Int=0,
    val total:Int=0,
    val best:Int=0,
    val hits:Int=0,
    val note:String
)

data class GroupFrame(
    val index:Int,
    val key:Int,
    val buckets:Map<Int,List<Int>>,
    val note:String
)

fun linearDuplicateChecks(a:List<Int>):Int {
    var checks=0
    for(i in a.indices) for(j in i+1 until a.size) {
        checks++
        if(a[i]==a[j]) return checks
    }
    return checks
}

fun hashDuplicateChecks(a:List<Int>):Int {
    val seen=HashSet<Int>()
    var checks=0
    for(x in a) {
        checks++
        if(!seen.add(x)) return checks
    }
    return checks
}

fun hashSetTrace(a:List<Int>):List<MapFrame> = buildList {
    if(a.isEmpty()) {
        add(MapFrame(-1,note="Empty list. No duplicates found."))
        return@buildList
    }
    val seen=linkedMapOf<Int,Int>()
    var checks=0
    for((i,x) in a.withIndex()) {
        checks++
        val prev=seen[x]
        if(prev!=null) {
            add(MapFrame(i,prev,i,seen.toMap(),listOf(prev,i),checks,note="$x is already in seen at index $prev. Duplicate found at [$prev, $i]."))
            return@buildList
        }
        seen[x]=i
        add(MapFrame(i,seen=seen.toMap(),checks=checks,note="Check $x in seen: miss. Add $x to seen."))
    }
    add(MapFrame(-1,seen=seen.toMap(),checks=checks,note="All ${a.size} values are distinct after $checks set lookups."))
}

fun freqTrace(a:List<Int>):List<MapFrame> = buildList {
    if(a.isEmpty()) {
        add(MapFrame(-1,note="Empty list. Frequency map stays empty."))
        return@buildList
    }
    val counts=linkedMapOf<Int,Int>()
    var best=0
    for((i,x) in a.withIndex()) {
        val next=(counts[x]?:0)+1
        counts[x]=next
        best=maxOf(best,next)
        add(MapFrame(i,seen=counts.toMap(),checks=i+1,best=best,note="Read $x. counts[$x] becomes $next."))
    }
}

fun complementTrace(a:List<Int>,target:Int,brute:Boolean=false):List<MapFrame> = buildList {
    if(a.size<2) {
        add(MapFrame(-1,note="Need at least two positions to form a pair."))
        return@buildList
    }
    var checks=0
    if(brute) {
        for(i in a.indices) for(j in i+1 until a.size) {
            checks++
            val sum=a[i]+a[j]
            if(sum==target) {
                add(MapFrame(j,i,j,found=listOf(i,j),checks=checks,total=sum,note="a[$i] + a[$j] = ${a[i]} + ${a[j]} = $target. Match found."))
                return@buildList
            }
            add(MapFrame(j,i,j,checks=checks,total=sum,note="a[$i] + a[$j] = ${a[i]} + ${a[j]} = $sum. Keep checking."))
        }
        add(MapFrame(-1,checks=checks,note="No pair adds up to $target after $checks checks."))
        return@buildList
    }
    val seen=linkedMapOf<Int,Int>()
    for((i,x) in a.withIndex()) {
        checks++
        val need=target-x
        val prev=seen[need]
        if(prev!=null) {
            add(MapFrame(i,prev,i,seen.toMap(),listOf(prev,i),checks,target,note="Need $need for $x. Found at index $prev. Return ($prev, $i)."))
            return@buildList
        }
        seen[x]=i
        add(MapFrame(i,seen=seen.toMap(),checks=checks,total=need,note="Need $need for $x: miss. Store seen[$x] = $i."))
    }
    add(MapFrame(-1,seen=seen.toMap(),checks=checks,note="No pair adds up to $target after $checks lookups."))
}

fun groupBuckets(a:List<Int>,mod:Int):Map<Int,List<Int>> {
    require(mod in 2..9)
    val buckets=linkedMapOf<Int,MutableList<Int>>()
    for(x in a) {
        val k=Math.floorMod(x,mod)
        buckets.getOrPut(k){ mutableListOf() }.add(x)
    }
    return buckets.mapValues { it.value.toList() }
}

fun groupTrace(a:List<Int>,mod:Int):List<GroupFrame> = buildList {
    require(mod in 2..9)
    if(a.isEmpty()) {
        add(GroupFrame(-1,0,emptyMap(),"Empty list. No buckets created."))
        return@buildList
    }
    val buckets=linkedMapOf<Int,MutableList<Int>>()
    for((i,x) in a.withIndex()) {
        val k=Math.floorMod(x,mod)
        buckets.getOrPut(k){ mutableListOf() }.add(x)
        add(GroupFrame(i,k,buckets.mapValues { it.value.toList() },"$x mod $mod = $k. Append $x to bucket $k."))
    }
}

fun growWindowTrace(a:List<Int>,limit:Int):List<MapFrame> = buildList {
    require(a.all { it>=0 } && limit>=0)
    if(a.isEmpty()) {
        add(MapFrame(-1,note="Empty list. Best window length is 0."))
        return@buildList
    }
    var l=0
    var total=0
    var best=0
    var bestFound=emptyList<Int>()
    for(r in a.indices) {
        total+=a[r]
        add(MapFrame(r,l,r,found=(l..r).toList(),total=total,best=best,
            note=if(total>limit)"Expand to index $r (${a[r]}). Sum $total exceeds limit $limit."
                 else "Expand to index $r (${a[r]}). Sum is $total ≤ $limit."))
        while(total>limit && l<=r) {
            val drop=a[l]
            total-=drop
            l++
            add(MapFrame(r,if(l<=r)l else -1,if(l<=r)r else -1,found=if(l<=r)(l..r).toList() else emptyList(),
                total=total,best=best,note="Shrink left: drop $drop. Sum becomes $total."))
        }
        if(l<=r) {
            val width=r-l+1
            if(width>best) {
                best=width
                bestFound=(l..r).toList()
            }
            add(MapFrame(r,l,r,found=(l..r).toList(),total=total,best=best,
                note="Valid window [$l..$r] (len $width, sum $total). Best length is $best."))
        }
    }
    if(best==0) {
        add(MapFrame(-1,total=total,best=0,found=bestFound,note="No non-empty window fits within limit $limit."))
    }
}

fun longestDistinct(a:List<Int>):Int {
    val counts=mutableMapOf<Int,Int>()
    var l=0
    var best=0
    for((r,x) in a.withIndex()) {
        counts[x]=(counts[x]?:0)+1
        while(counts.getValue(x)>1) {
            val drop=a[l]
            val next=counts.getValue(drop)-1
            if(next==0) counts.remove(drop) else counts[drop]=next
            l++
        }
        best=maxOf(best,r-l+1)
    }
    return best
}

fun distinctWindowTrace(a:List<Int>):List<MapFrame> = buildList {
    if(a.isEmpty()) {
        add(MapFrame(-1,note="Empty list. Best distinct length is 0."))
        return@buildList
    }
    val counts=linkedMapOf<Int,Int>()
    var l=0
    var best=0
    for((r,x) in a.withIndex()) {
        counts[x]=(counts[x]?:0)+1
        add(MapFrame(r,l,r,counts.toMap(),(l..r).toList(),best=best,
            note=if(counts.getValue(x)>1)"Read $x at $r. Duplicate detected (count ${counts[x]})."
                 else "Read $x at $r. All window values remain distinct."))
        while(counts.getValue(x)>1) {
            val drop=a[l]
            val next=counts.getValue(drop)-1
            if(next==0) counts.remove(drop) else counts[drop]=next
            l++
            add(MapFrame(r,l,r,counts.toMap(),(l..r).toList(),best=best,
                note="Shrink left: remove $drop. Window is now [$l..$r]."))
        }
        val width=r-l+1
        if(width>best) best=width
        add(MapFrame(r,l,r,counts.toMap(),(l..r).toList(),best=best,
            note="Distinct window [$l..$r] has length $width. Best is $best."))
    }
}

fun naivePositiveWindowTrace(a:List<Int>,target:Int):List<MapFrame> = buildList {
    if(a.isEmpty()) {
        add(MapFrame(-1,note="Empty list. No matches found."))
        return@buildList
    }
    var l=0
    var total=0
    var hits=0
    for(r in a.indices) {
        total+=a[r]
        add(MapFrame(r,l,r,found=(l..r).toList(),total=total,hits=hits,
            note="Add a[$r] = ${a[r]}. Window sum is $total."))
        while(total>target && l<=r) {
            val drop=a[l]
            total-=drop
            l++
            add(MapFrame(r,if(l<=r)l else -1,if(l<=r)r else -1,
                found=if(l<=r)(l..r).toList() else emptyList(),total=total,hits=hits,
                note="Naive rule shrinks because sum > $target. Drop $drop → sum $total."))
        }
        if(l<=r && total==target) {
            hits++
            add(MapFrame(r,l,r,found=(l..r).toList(),total=total,hits=hits,
                note="Naive window hits target $target at [$l..$r]. Total hits: $hits."))
        }
    }
    if(hits==0) {
        add(MapFrame(-1,total=total,hits=0,
            note="Naive window finished with 0 matches because shrinking ignored later negative values."))
    }
}

fun countSubarraysWithSum(a:List<Int>,k:Int):Int {
    val counts=mutableMapOf(0 to 1)
    var total=0
    var hits=0
    for(x in a) {
        total+=x
        hits+=counts.getOrDefault(total-k,0)
        counts[total]=counts.getOrDefault(total,0)+1
    }
    return hits
}

fun prefixHashTrace(a:List<Int>,k:Int,seedZero:Boolean=true):List<MapFrame> = buildList {
    val counts=linkedMapOf<Int,Int>()
    if(seedZero) counts[0]=1
    add(MapFrame(-1,seen=counts.toMap(),total=0,hits=0,
        note=if(seedZero)"Start with counts = {0: 1} so subarrays beginning at index 0 can match."
             else "Start with empty counts = {}. Subarrays beginning at index 0 will be missed."))
    var total=0
    var hits=0
    for((i,x) in a.withIndex()) {
        total+=x
        val need=total-k
        val gain=counts.getOrDefault(need,0)
        hits+=gain
        counts[total]=counts.getOrDefault(total,0)+1
        add(MapFrame(i,seen=counts.toMap(),checks=gain,total=total,hits=hits,
            note="total = $total, need $need (found $gain). Matches: $hits. Store counts[$total] = ${counts[total]}."))
    }
}

val mapDrills=listOf(
    Drill("Find two indices in an unsorted list whose values add up to target.","Hash map","Store each seen value with its index to look up target − x in O(1) average time."),
    Drill("Count non-empty subarrays with sum k when values may be negative.","Prefix sum + map","Negative numbers break window shrinking, so track prefix sum frequencies in a map."),
    Drill("Find the longest contiguous subarray of positive numbers with sum at most k.","Sliding window","With non-negative values, advancing the left pointer reliably reduces the sum."),
    Drill("Group words that share the exact same letter counts.","Hash map","Use a hashable signature key such as tuple(sorted(word)) to bucket anagrams together."),
    Drill("Find the longest contiguous subarray with no repeated values.","Sliding window","Expand right and shrink left whenever the window contains a duplicate."),
    Drill("Check whether any subarray sums to zero in a list with gains and losses.","Prefix sum + map","A repeated prefix sum means the subarray between the two indices sums to zero."),
    Drill("Return the first value that appears twice while scanning left to right.","Hash map","Track visited values in a hash set for constant-time membership checks."),
    Drill("Find the shortest contiguous run of positive scores reaching at least k.","Sliding window","Because scores are positive, shrinking from the left keeps the window sum monotonic."),
    Drill("Count subarrays whose prefix totals differ by k across positive, zero and negative entries.","Prefix sum + map","At each prefix total, add counts.get(total − k, 0) before recording total.")
)

fun arbiterBattle(run:Int):List<Challenge> {
    val rng=Random(run+257)
    val drill=mapDrills[(run+1)%mapDrills.size]
    val a=if(run==0) listOf(4,7,2,9) else (1..15).shuffled(rng).take(4)
    val target=a[1]+a[2]
    val b=if(run==0) listOf(3,2,-1,4) else List(4){ rng.nextInt(-3,7) }
    val bk=b[0]+b[1]
    val w=if(run==0) listOf(2,5,2,3,4) else List(5){ rng.nextInt(1,5) }
    val s=if(run==0) listOf(2,-2,2,1) else List(4){ rng.nextInt(-2,4) }
    val sk=if(run==0) 2 else s[0]+s[1]
    fun q(phase:String,id:String,prompt:String,code:String,options:List<String>,why:String)=
        Challenge(phase,"arrays.$id",prompt,code,options.first(),options.shuffled(rng),why,options.size==1)
    return listOf(
        q("Recognise","chooseMap","Which pattern best fits this problem?",drill.prompt,
            listOf(drill.answer)+mapDrills.map{it.answer}.distinct().filter{it!=drill.answer},drill.reason),
        q("Complement","complement","Before storing x = a[2], which value must already be in seen to pair with x?",
            "a = $a\ntarget = $target\nseen = {${a[0]}: 0, ${a[1]}: 1}",
            listOf("${a[1]}","${a[2]}","${target+a[2]}"),
            "Compute target − a[2] = $target − ${a[2]} = ${a[1]}."),
        q("Debug","prefixHash","Which initial map ensures subarrays starting at index 0 are counted?",
            "a = $b\nk = $bk\ncounts = ___\ntotal = 0",
            listOf("{0: 1}","{}","{0: 0}"),
            "An empty prefix of sum 0 occurs once before the loop starts."),
        q("Window","distinctWindow","Enter the length of the longest contiguous subarray with all distinct values.",
            "a = $w",listOf(longestDistinct(w).toString()),
            "Track each value in the window and shrink from the left whenever a repeat arrives.",),
        q("Count","subarrayCount","Enter how many non-empty subarrays sum to k. Negative values are allowed.",
            "a = $s\nk = $sk",listOf(countSubarraysWithSum(s,sk).toString()),
            "Start counts = {0: 1} and add counts.get(total − k, 0) at every step.")
    )
}
