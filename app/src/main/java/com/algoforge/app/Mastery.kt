package com.algoforge.app

import kotlin.random.Random
import kotlinx.serialization.Serializable

const val DELAYED_WAIT_MS = 7L * 24L * 60L * 60L * 1000L

@Serializable
data class Mastery(
    val explained: Set<String> = emptySet(),
    val simulations: Int = 0,
    val examBest: Int = 0,
    val examRuns: Int = 0,
    val examHits: Int = 0,
    val examTotal: Int = 0,
    val independentSolves: Int = 0,
    val firstExamPassedAt: Long = 0L,
    val delayedPassed: Boolean = false
) {
    val starExplain get() = explained.size >= 5
    val starSimulate get() = simulations >= 3
    val starExam get() = examBest >= 8
    val starImplement get() = independentSolves >= 2
    val starDelayed get() = delayedPassed
    val stars get() = listOf(starExplain,starSimulate,starExam,starImplement,starDelayed).count { it }

    fun delayedReady(now:Long):Boolean = firstExamPassedAt > 0L && now - firstExamPassedAt >= DELAYED_WAIT_MS
    fun delayedRemainingMs(now:Long):Long = if(firstExamPassedAt == 0L) -1L else (firstExamPassedAt + DELAYED_WAIT_MS - now).coerceAtLeast(0L)
}

fun Progress.explainModel(modelId:String):Progress {
    require(modelId in mentalModelIds)
    if (modelId.startsWith("model.linked.")) {
        if (modelId in verifiedModels) return this
        return copy(linked=linked.copy(verified=linked.verified+modelId),dates=dates+today())
    }
    if (modelId.startsWith("model.strings.")) {
        if (modelId in verifiedModels) return this
        return copy(strings=strings.copy(verified=strings.verified+modelId),dates=dates+today())
    }
    return copy(mastery=mastery.copy(explained=mastery.explained+modelId),dates=dates+today())
}

fun Progress.recordSimulation(clean:Boolean):Progress = copy(
    best=best+1,
    mastery=if(clean) mastery.copy(simulations=mastery.simulations+1) else mastery
)

fun Progress.recordExam(score:Int,total:Int,typedCorrect:Int,now:Long):Progress {
    val passed=score>=8 && total==10
    val next=mastery.copy(
        examBest=maxOf(mastery.examBest,score),
        examRuns=mastery.examRuns+1,
        examHits=mastery.examHits+score,
        examTotal=mastery.examTotal+total,
        independentSolves=mastery.independentSolves+typedCorrect,
        firstExamPassedAt=if(passed && mastery.firstExamPassedAt==0L) now else mastery.firstExamPassedAt
    )
    return copy(mastery=next,dates=dates+today())
}

fun Progress.recordDelayed(score:Int,total:Int,now:Long):Progress {
    if(!mastery.delayedReady(now)) return this
    val ok=score*5>=total*4
    return copy(
        mastery=if(ok) mastery.copy(delayedPassed=true) else mastery,
        dates=dates+today()
    )
}

data class MentalModel(
    val id:String,
    val title:String,
    val chapter:String,
    val cue:String,
    val assumption:String,
    val counterexample:String,
    val complexity:String,
    val template:String,
    val checkPrompt:String,
    val checkChoices:List<String>,
    val checkAnswer:String,
    val checkWhy:String
)

val mentalModels=listOf(
    MentalModel(
        id="model.indexing",title="Zero-based & negative indexing",chapter="Basics",
        cue="Offset access, slicing a[l:r], or reading from the end with a[-1].",
        assumption="Indices lie in -n..n-1; slices are half-open [l, r).",
        counterexample="a = [1, 2, 3]; a[3] raises IndexError, while a[1:3] safely stops before index 3.",
        complexity="O(1) read / write, O(k) slice copy",
        template="last = a[-1]\nwindow = a[l:r]  # indices l..r-1",
        checkPrompt="Which indices are inside a[1:4]?",
        checkChoices=listOf("1, 2 and 3","1, 2, 3 and 4","0, 1, 2 and 3"),
        checkAnswer="1, 2 and 3",
        checkWhy="Python slices always include start and exclude stop."
    ),
    MentalModel(
        id="model.aliasing",title="Aliasing vs shallow copy",chapter="Basics",
        cue="Assigning b = a before mutating an element or building a 2D grid.",
        assumption="Copying breaks shared list references only at the copied level.",
        counterexample="grid = [[0] * 3] * 3 makes all three rows share the same inner list.",
        complexity="O(n) for a.copy(), O(1) for aliasing",
        template="b = a.copy()\ngrid = [[0] * cols for _ in range(rows)]",
        checkPrompt="Why does [[0] * 3] * 3 fail for a 2D grid?",
        checkChoices=listOf("All rows reference the same inner list","It creates strings instead of ints","Multiplication is disallowed"),
        checkAnswer="All rows reference the same inner list",
        checkWhy="Mutating grid[0][0] unexpectedly modifies every row."
    ),
    MentalModel(
        id="model.extrema",title="Seed extrema from real data",chapter="Traversal",
        cue="Finding min, max, or second largest distinct value in one pass.",
        assumption="The list is non-empty and initial records come from actual elements (not 0).",
        counterexample="a = [-8, -3, -5] with high = 0 wrongly reports 0 as the maximum.",
        complexity="O(n) time, O(1) space",
        template="high = a[0]\nfor x in a[1:]:\n    if x > high: high = x",
        checkPrompt="Which initial value works when all readings are negative?",
        checkChoices=listOf("a[0]","0","-1"),
        checkAnswer="a[0]",
        checkWhy="Starting from a real item guarantees the answer belongs to the input."
    ),
    MentalModel(
        id="model.earlyExit",title="Early exit linear search",chapter="Traversal",
        cue="Finding the first matching position in an unsorted sequence.",
        assumption="Scanning left to right stops immediately on the first match with break.",
        counterexample="Forgetting break overwrites the first match with a later duplicate.",
        complexity="O(n) worst case, O(1) space",
        template="found = -1\nfor i, x in enumerate(a):\n    if x == target:\n        found = i; break",
        checkPrompt="What protects found from being overwritten by later matches?",
        checkChoices=listOf("break","continue","pass"),
        checkAnswer="break",
        checkWhy="Leaving the loop on the first hit preserves the earliest index."
    ),
    MentalModel(
        id="model.oppositePointers",title="Opposite-end two pointers",chapter="Pointers",
        cue="Finding pairs or reversing in place on a sorted list with O(1) extra space.",
        assumption="Sorted order guarantees moving L right increases sum and moving R left decreases sum.",
        counterexample="On unsorted [5, 1, 9, 2], dropping an endpoint can discard the valid pair.",
        complexity="O(n) time, O(1) space",
        template="l, r = 0, len(a) - 1\nwhile l < r:\n    s = a[l] + a[r]\n    if s == target: return l, r\n    if s < target: l += 1\n    else: r -= 1",
        checkPrompt="What precondition makes discarding an endpoint safe?",
        checkChoices=listOf("The array is sorted","All values are positive","Length is even"),
        checkAnswer="The array is sorted",
        checkWhy="Monotonic ordering guarantees every skipped partner is strictly worse."
    ),
    MentalModel(
        id="model.readWrite",title="Read / write compaction",chapter="Pointers",
        cue="Filtering, removing values, moving zeroes or deduplicating sorted lists in place.",
        assumption="Write index w never overtakes read index r, so unread values stay safe.",
        counterexample="Reading past w after overwriting would corrupt remaining input if w > r.",
        complexity="O(n) time, O(1) space",
        template="w = 0\nfor r, x in enumerate(a):\n    if keep(x):\n        a[w], a[r] = a[r], a[w]\n        w += 1",
        checkPrompt="In Move zeroes, which invariant holds after each step?",
        checkChoices=listOf("a[:w] holds kept nonzeros in original order","a[w:] is sorted","w always equals r"),
        checkAnswer="a[:w] holds kept nonzeros in original order",
        checkWhy="Swapping nonzero values into slot w preserves relative order."
    ),
    MentalModel(
        id="model.prefixTable",title="Prefix sum table",chapter="Ranges",
        cue="Many range-sum queries on an unchanged array (negatives allowed).",
        assumption="Static array with P[0] = 0 so a[l:r] equals P[r] - P[l].",
        counterexample="Frequent point updates invalidate P and require rebuilding or a Fenwick tree.",
        complexity="O(n) build, O(1) per query",
        template="P = [0]\nfor x in a: P.append(P[-1] + x)\nsum_lr = P[r] - P[l]",
        checkPrompt="Which formula sums half-open slice a[l:r]?",
        checkChoices=listOf("P[r] - P[l]","P[r-1] - P[l]","P[l] - P[r]"),
        checkAnswer="P[r] - P[l]",
        checkWhy="Subtracting the first l items from the first r leaves indices l..r-1."
    ),
    MentalModel(
        id="model.bitmask",title="Position bitmasks",chapter="Ranges",
        cue="Enumerating all take/skip subsequences or subsets of a small array (n <= 20).",
        assumption="Each bit chooses a position, not a distinct value; duplicates produce repeat value lists.",
        counterexample="a = [2, 2, 4] has 8 position masks but only 4 distinct subsets of values.",
        complexity="O(n · 2ⁿ) time",
        template="for mask in range(1 << n):\n    pick = [a[i] for i in range(n) if mask & (1 << i)]",
        checkPrompt="How many position masks exist for n = 4 items (including empty)?",
        checkChoices=listOf("16","10","15"),
        checkAnswer="16",
        checkWhy="Every position independently has 2 choices: 2⁴ = 16."
    ),
    MentalModel(
        id="model.slidingWindow",title="Variable sliding window",chapter="Maps",
        cue="Longest/shortest contiguous subarray with sum <= k or all distinct values.",
        assumption="Shrinking left moves monotonically toward validity (e.g., non-negative values).",
        counterexample="a = [4, 2, -3, 2], k = 5: naive shrinking drops 4 and misses the full-array match.",
        complexity="O(n) time, O(1) or O(k) space",
        template="l = total = best = 0\nfor r, x in enumerate(a):\n    total += x\n    while total > limit:\n        total -= a[l]; l += 1\n    best = max(best, r - l + 1)",
        checkPrompt="When does a shrinking sum window break?",
        checkChoices=listOf("When negative values appear","When values are unsorted","When duplicates exist"),
        checkAnswer="When negative values appear",
        checkWhy="A later negative value can pull an oversized sum back down."
    ),
    MentalModel(
        id="model.prefixHash",title="Prefix sum + hash map",chapter="Maps",
        cue="Count or find subarrays with exact sum k when negative numbers or zeroes exist.",
        assumption="Seed counts = {0: 1} before the loop and query total - k before inserting total.",
        counterexample="Starting with {} misses subarrays starting at index 0 such as [3, 2] for k = 5.",
        complexity="O(n) average time, O(n) space",
        template="counts = {0: 1}\ntotal = hits = 0\nfor x in a:\n    total += x\n    hits += counts.get(total - k, 0)\n    counts[total] = counts.get(total, 0) + 1",
        checkPrompt="Why query counts.get(total - k, 0) before updating counts[total]?",
        checkChoices=listOf("So k = 0 never counts an empty subarray","To sort keys automatically","To prevent negative keys"),
        checkAnswer="So k = 0 never counts an empty subarray",
        checkWhy="Only strictly earlier prefix sums can start a non-empty subarray."
    ),
    MentalModel(
        id="model.kadane",title="Kadane's algorithm",chapter="Search",
        cue="Maximum sum of any non-empty contiguous subarray in O(1) extra space.",
        assumption="Initialize curr = best = a[0] on a non-empty array.",
        counterexample="curr = best = 0 wrongly returns 0 on [-5, -2, -8, -3] instead of -2.",
        complexity="O(n) time, O(1) space",
        template="curr = best = a[0]\nfor x in a[1:]:\n    curr = max(x, curr + x)\n    best = max(best, curr)",
        checkPrompt="What does curr = best = 0 wrongly return on [-5, -2, -8, -3]?",
        checkChoices=listOf("0","-2","-18"),
        checkAnswer="0",
        checkWhy="It permits an empty subarray instead of picking the best real element -2."
    ),
    MentalModel(
        id="model.binarySearch",title="Binary search & bounds",chapter="Search",
        cue="Searching sorted arrays or finding the minimum feasible answer over a monotonic range.",
        assumption="Target predicate flips once (False...False, True...True) across the domain.",
        counterexample="On unsorted input or oscillating ok(x), halving discards the true answer.",
        complexity="O(log n) checks",
        template="lo, hi = 0, len(a)\nwhile lo < hi:\n    mid = (lo + hi) // 2\n    if a[mid] < target: lo = mid + 1\n    else: hi = mid",
        checkPrompt="For minimum feasible x with ok(mid) == True, how do you update [lo, hi]?",
        checkChoices=listOf("hi = mid","lo = mid + 1","hi = mid - 1"),
        checkAnswer="hi = mid",
        checkWhy="Keep mid inside the candidate range because it might be the smallest solution."
    ),
    MentalModel(
        id="model.intervalsDiff",title="Intervals & difference array",chapter="Patterns",
        cue="Merging/scheduling [start, end] spans or batching many [l, r] range additions.",
        assumption="Merge sorts by start; max non-overlapping sorts by end; diff needs length n + 1.",
        counterexample="Sorting [[1, 10], [2, 3], [4, 5], [6, 7]] by start keeps 1 instead of 3.",
        complexity="O(n log n) intervals, O(n + q) diff",
        template="diff = [0] * (n + 1)\nfor l, r, d in updates:\n    diff[l] += d; diff[r + 1] -= d",
        checkPrompt="To keep the maximum number of non-overlapping intervals, sort by what?",
        checkChoices=listOf("End time","Start time","Length"),
        checkAnswer="End time",
        checkWhy="Finishing early maximizes room for subsequent compatible intervals."
    ),
    MentalModel(
        id="model.matrixXor",title="In-place matrix, Dutch flag & XOR",chapter="Patterns",
        cue="3-way 0/1/2 sort, 90° rotation, spiral walls, unique pair-cancel or majority vote.",
        assumption="Spiral guards top <= bottom and left <= right; Boyer-Moore assumes > n // 2 majority.",
        counterexample="Advancing mid after swapping a[mid] == 2 with hi skips inspecting the swapped value.",
        complexity="O(n) / O(r·c) time, O(1) space",
        template="acc = 0\nfor x in a: acc ^= x",
        checkPrompt="Why keep mid fixed after swapping a[mid] == 2 with a[hi]?",
        checkChoices=listOf("The value from hi is not inspected yet","hi cannot decrease with mid","It reverses the array"),
        checkAnswer="The value from hi is not inspected yet",
        checkWhy="The incoming element from hi could be 0, 1 or another 2."
    )
) + stringModels + advancedModels + linkModels + advancedLinkModels

val mentalModelIds = mentalModels.map { it.id }.toSet()

data class ExamItem(
    val chapter:String,
    val lesson:String,
    val prompt:String,
    val code:String,
    val answer:String,
    val options:List<String>,
    val why:String,
    val typed:Boolean=false
)

fun mixedExam(run:Int):List<ExamItem> {
    val rng=Random(run+521)
    val aliasVal=if(run==0) 9 else rng.nextInt(6,15)
    val aliasList=listOf(2,5,8)
    val extArr=if(run==0) listOf(-8,-3,-3,-5) else {
        val hi=-rng.nextInt(1,5)
        val lo=hi-rng.nextInt(2,5)
        val second=hi-1
        listOf(lo,hi,hi,second).shuffled(rng)
    }
    val extAns=extArr.distinct().sortedDescending()[1]
    val pArr=if(run==0) listOf(1,3,4,7,9) else (1..14).shuffled(rng).take(5).sorted()
    val pTarget=pArr[0]+pArr[2]
    val prodArr=if(run==0) listOf(2,0,4,5) else listOf(rng.nextInt(2,6),0,rng.nextInt(2,6),rng.nextInt(2,6))
    val prodAns=prodArr[0]*prodArr[2]*prodArr[3]
    val s1=if(run==0) 1 else rng.nextInt(1,5)
    val e1=s1+5
    val s2=s1+1
    val e2=s1+3
    val kArr=if(run==0) listOf(-2,4,-1,3,-5) else List(5){ rng.nextInt(-5,6) }
    val cArr=if(run==0) listOf(2,-2,2,1) else List(4){ rng.nextInt(-2,4) }
    val ck=if(run==0) 2 else cArr[0]+cArr[1]
    fun item(chapter:String,lesson:String,prompt:String,code:String,opts:List<String>,why:String)=
        ExamItem(chapter,"arrays.$lesson",prompt,code,opts.first(),opts.shuffled(rng),why,opts.size==1)
    return listOf(
        item("Basics","copy","What is a[1] after running this snippet?",
            "a = $aliasList\nb = a\nb[1] = $aliasVal",
            listOf("$aliasVal","${aliasList[1]}","${aliasVal+1}"),
            "b = a creates an alias to the same list, so mutating b[1] also changes a[1]."),
        item("Traversal","second","Enter the second largest distinct value.",
            "a = $extArr",
            listOf("$extAns","${extArr.max()}","${extArr.min()}"),
            "Repeated maxima do not fill the second slot; track distinct records."),
        item("Pointers","pairs","On this sorted list, which endpoint can be discarded safely first?",
            "a = $pArr\ntarget = $pTarget",
            listOf("Right endpoint","Left endpoint","Both endpoints"),
            "The smallest partner for ${pArr.last()} is ${pArr.first()}; their sum exceeds $pTarget."),
        item("Ranges","prefix","P starts with 0. Which expression computes sum(a[1:4])?",
            "P[0] = 0",
            listOf("P[4] - P[1]","P[3] - P[1]","P[1] - P[4]"),
            "Subtracting the first 1 item from the first 4 leaves indices 1, 2 and 3."),
        item("Maps","windowTrap","Why does a shrinking sliding window fail on this target sum problem?",
            "a = [4, 2, -3, 2]\ntarget = 5",
            listOf("Negative values break monotonic shrinking","The target is odd","The list has duplicates"),
            "Shrinking when sum hits 6 drops index 0 before -3 pulls the total back to 5."),
        item("Search","zeroProduct","Without using division, what is out[1] for product except self?",
            "a = $prodArr",
            listOf("$prodAns","0","${prodArr[0]+prodArr[2]+prodArr[3]}"),
            "Multiply the nonzero items excluding index 1: ${prodArr[0]} × ${prodArr[2]} × ${prodArr[3]} = $prodAns."),
        item("Patterns","mergeIntervals","What is the merged result of these two inclusive intervals?",
            "intervals = [[$s1, $e1], [$s2, $e2]]",
            listOf("[$s1, $e1]","[$s1, $e2]","[$s2, $e1]"),
            "Use max(prev_end, cur_end) = max($e1, $e2) = $e1 so nested spans never shrink."),
        item("Patterns","diffArray","Which approach handles 50,000 range additions +d and one final read in O(n + q)?",
            "q inclusive updates [l, r, d], read once",
            listOf("Difference array + prefix sum","Rescan each [l..r] on every update","Enumerate all subsets"),
            "Record only +d at l and -d at r + 1, then run a single prefix sum."),
        item("Search","kadane","Type the largest sum of any non-empty contiguous subarray.",
            "a = $kArr",
            listOf(kadaneMax(kArr).toString()),
            "Trace curr = max(x, curr + x) starting at a[0] and track the best sum seen."),
        item("Maps","subarrayCount","Type how many non-empty subarrays sum to k (negatives allowed).",
            "a = $cArr\nk = $ck",
            listOf(countSubarraysWithSum(cArr,ck).toString()),
            "Seed counts = {0: 1} and add counts.get(total - k, 0) before updating counts[total].")
    )
}

fun delayedTransferExam(run:Int):List<ExamItem> {
    val rng=Random(run+613)
    val zArr=if(run==0) listOf(0,3,0,5) else listOf(0,rng.nextInt(1,8),0,rng.nextInt(1,8))
    val dArr=if(run==0) listOf(2,5,2,3,4) else List(5){ rng.nextInt(1,5) }
    val dAns=longestDistinct(dArr)
    val negArr=if(run==0) listOf(-5,-2,-8,-3) else List(4){ rng.nextInt(-9,-1) }
    val wArr=if(run==0) listOf(3,2,2,4,1) else List(5){ rng.nextInt(1,7) }
    val capAns=minCapacity(wArr,3)
    fun item(chapter:String,lesson:String,prompt:String,code:String,opts:List<String>,why:String)=
        ExamItem(chapter,"arrays.$lesson",prompt,code,opts.first(),opts.shuffled(rng),why,opts.size==1)
    return listOf(
        item("Search","zeroProduct","What is the product-except-self output when two zeroes exist?",
            "a = $zArr",
            listOf("[0, 0, 0, 0]","[0, ${zArr[1]*zArr[3]}, 0, 0]","[${zArr[1]*zArr[3]}, 0, ${zArr[1]*zArr[3]}, 0]"),
            "Removing any single index still leaves at least one zero in the product."),
        item("Maps","distinctWindow","What is the length of the longest contiguous subarray with all distinct values?",
            "a = $dArr",
            listOf("$dAns","${dAns-1}","${dAns+1}"),
            "Expand right and shrink left whenever a frequency exceeds 1."),
        item("Patterns","intervalPoints","To keep the maximum number of non-overlapping intervals, sort by:",
            "greedy scheduling",
            listOf("End time","Start time","Interval length"),
            "Always finishing as early as possible leaves the most room for later intervals."),
        item("Search","kadaneNeg","Type the true maximum non-empty subarray sum.",
            "a = $negArr",
            listOf(kadaneMax(negArr).toString()),
            "All values are negative, so the best non-empty subarray is the single least-negative element."),
        item("Search","binaryAnswer","Type the minimum ship capacity to deliver all weights in order within 3 days.",
            "weights = $wArr\ndays = 3",
            listOf(capAns.toString()),
            "Binary search over [max(weights), sum(weights)] using the greedy days_needed helper.")
    )
}
