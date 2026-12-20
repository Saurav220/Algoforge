package com.algoforge.app

import com.algoforge.app.AdvancedTopic.*
import kotlin.random.Random

private val basicMethods = listOf("build","clean","anagram","subseq","matches","runs")
private val advancedMethods = listOf("kmp","period","zmatch","rabin","cover","replace")
private val basicStates = listOf("slice","counts","mirror","unique")
private val advancedStates = listOf("borders","zbox","rolling","exact")

/** Four independent rounds deal the 20 skills once. Each has three recognition
 * decisions and two state predictions, one from each half of the course. */
internal fun recognitionRound(run: Int): List<StringQuestion> {
    val rng=Random(6131+run/4)
    val index=run%4
    val basic=basicMethods.shuffled(rng)
    val advanced=advancedMethods.shuffled(rng)
    val share=index/2*3
    val methods=if (index%2==0)
        basic.subList(share,share+2)+advanced[share]
    else advanced.subList(share+1,share+3)+basic[share+2]
    val states=listOf(basicStates.shuffled(rng)[index],advancedStates.shuffled(rng)[index])
    val bank=StringBank(Random(13071+run))
    return (methods+states).map { bank.patternDecision(it) }.shuffled(bank.rng)
}

private fun StringBank.patternDecision(id:String):StringQuestion = when (id) {
    "build" -> choice(id,"A formatter must assemble thousands of small pieces without repeatedly copying the growing result. Which approach fits?",
        "parts = ['one', 'two', 'three']","Accumulate the parts and join once. The final copy touches each output character once.",
        "List and join","Sort the pieces","Count letter frequencies")
    "clean" -> choice(id,"Ignore punctuation and letter case, preserve digits and keep the original order. What should happen before testing equality?",
        "a, b = 'P-7!', 'p7'","Both inputs become p7 after applying the same filter and case rule.",
        "Normalize both inputs","Sort the characters","Convert each to a set")
    "anagram" -> choice(id,"Group product codes that contain identical copies of each character in any order. Pick the key that always works.",
        "codes = ['aba', 'baa', 'abb']","A sorted tuple preserves multiplicity and ignores order. A set loses the extra a or b.",
        "tuple(sorted(code))","frozenset(code)","len(code)")
    "subseq" -> choice(id,"A command is valid if its letters appear in order in a log. Other entries can be skipped. Which scan is sufficient?",
        "log = 'zxzaqyw'\ncommand = 'zay'","Advance the command index on a match. The earliest possible match leaves the most text for later letters.",
        "One forward scan, two indices","Equal-width blocks only","Compare frequency totals")
    "matches" -> choice(id,"Find every contiguous rearrangement of a short word, including overlaps. Which state can you update in place as you slide?",
        "text = 'cattact'\nword = 'act'","Keep a fixed width and update the counts for just the outgoing and incoming characters.",
        "Fixed-width frequencies","Longest distinct window","Mirrored endpoints")
    "runs" -> choice(id,"A sensor needs to store a value and count whenever the reading changes. The decoder must recover the exact order. What should you group?",
        "samples = 'HHLLHHH'","The two H stretches are separate. Record each stretch before resetting the counter.",
        "Consecutive equal readings","All equal values globally","Only distinct values")
    "kmp" -> choice(id,"An exact pattern spans packets. You can store the pattern and one table, but cannot rewind the stream. Require worst-case linear time.",
        "packets = ['aba', 'bac', 'a']\np = 'abac'","Carry the matched length between packets and reuse proper borders. The text never needs to be rewound.",
        "KMP","Sort each packet","Restart at every position")
    "period" -> choice(id,"A data packet may consist of identical shorter blocks. Which rule verifies a complete tiling of a nonempty packet?",
        "d = n - pi[-1]","A positive border can leave a partial copy. The width must divide n and be smaller than n.",
        "d < n and n % d == 0","d <= n","pi[-1] > 0")
    "zmatch" -> choice(id,"You already know how many prefix letters match at each start in the joined text. Which positions identify exact hits?",
        "joined = p + separator + s\nm = len(p)","Only inspect the text region. A full length m means the whole pattern matches there.",
        "Text starts with Z[i] == m","All indices with Z[i] > 0","Every index with pi[i] == 0")
    "rabin" -> choice(id,"You already have fingerprints for equal-width document fragments. Choose an exact search that exploits them and rejects collisions.",
        "pattern_hash = 6\nblock_hash = 6","A fingerprint match is a candidate. Character verification makes the result exact.",
        "Rabin–Karp with verification","Accept equal hashes immediately","Compare only the widths")
    "cover" -> choice(id,"Find the shortest span supplying all requested symbols, including repeats, in any order. Which boundary rule applies?",
        "source = 'ABCCBA'\nrequest = 'ACC'","Grow until all required copies are present. Move left while coverage holds and keep the shortest span.",
        "Shrink while fully covered","Always use width len(request)","Shrink on any repeated letter")
    "replace" -> choice(id,"You can repaint two tiles. Which cost tells whether a whole row can become one color?",
        "row = 'GRGGB'","Keep the most common color. Every tile of another color needs exactly one edit.",
        "Width minus highest frequency","Number of distinct colors","Width minus lowest frequency")
    "slice" -> {
        val s=pick("forge","mango","tiger","ocean")
        choice(id,"Simulate this step. Which three characters are emitted?",
            "s = '$s'\nprint(s[::-2])","Read indices 4, 2 and 0. A negative step starts at the right edge when the start is omitted.",
            s.slice(listOf(4,2,0)),s.slice(listOf(0,2,4)),s.takeLast(3))
    }
    "counts" -> {
        val s=pick("coffee","mimic","eagle","bobcat","poppy")
        val i=s.indices.first { j -> s.count { it==s[j] }==1 }
        number(id,"Counts are ready. At what index does a left-to-right scan first see a count of one?",
            "s = '$s'","‘${s[i]}’ is the first character whose total count is one.",i)
    }
    "mirror" -> {
        val s=pick("radar","rotator","noon","redder")
        number(id,"Each successful comparison moves both ends one place inward. How many comparisons run before the pointers meet or cross?",
            "s = '$s'\nl, r = 0, len(s)-1","Exactly half the length rounded down. A middle letter needs no comparison.",s.length/2)
    }
    "unique" -> {
        val left=rng.nextInt(2,5)
        val prev=rng.nextInt(0,left+2)
        number(id,"A repeated character last appeared at prev. Where should the left edge move to keep the window distinct?",
            "left = $left\nprev = $prev\nright = ${left+3}","The left edge cannot retreat. Use max(left, prev + 1).",maxOf(left,prev+1))
    }
    "borders" -> {
        val s=pick("abcab","aaba","abab","aaa")
        val j=advancedTrace(BORDERS,AdvancedInput(s)).answer
        number(id,"After matching this prefix, the next character fails. How many letters can the first fallback keep?",
            "matched = '$s'","The strongest reusable suffix is the longest proper border ‘${s.take(j)}’.",j)
    }
    "zbox" -> {
        val right=rng.nextInt(6,10)
        val i=right-rng.nextInt(1,4)
        number(id,"The match interval ends just before r. How many positions are guaranteed at i before another comparison?",
            "r = $right\ni = $i\nknown = 4","Reuse min(known, r − i). Nothing at r has been verified.",right-i)
    }
    "rolling" -> {
        val h=rng.nextInt(0,11)
        val c=rng.nextInt(1,6)
        number(id,"The outgoing contribution has already been removed. After shifting and appending the new code, what number remains?",
            "base, mod = 3, 11\nh = $h\nnew = $c","Compute (3 × $h + $c) % 11.",(3*h+c)%11)
    }
    "exact" -> {
        val low=rng.nextInt(0,3)
        val high=low+rng.nextInt(1,5)
        number(id,"At this right edge, how many starts give exactly K distinct characters?",
            "left_at_most_k = $low\nleft_at_most_k_minus_1 = $high",
            "Valid starts run from $low up to but excluding $high. The two windows differ by ${high-low}.",high-low)
    }
    else -> error("Unknown pattern decision")
}
