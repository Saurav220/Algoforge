package com.algoforge.app

import com.algoforge.app.AdvancedTopic.*
import kotlin.random.Random

/** A separate transfer bank. These contexts and prompts are not mixed exam items.
 * A failed check advances to the other set without resetting the seven-day clock. */
internal fun retentionRound(run:Int):List<StringQuestion> = with(StringBank(Random(9053+run))) {
    val items = if (run%2==0) {
        val code=pick("A-11a","Z!00z","K.7_k","C/42c")
        val filtered=code.filter { it.isLetterOrDigit() }.lowercase()
        val source=pick("aaab","abab","bbaa","abaa")
        val t=source.reversed()
        val packet=pick("aabcaab","abcabca","ababab","abbabb")
        val overlap=advancedTrace(BORDERS,AdvancedInput(packet)).answer
        val log=pick("abaaac","xxxzzxy","aabbcc","bbbbca")
        val cost=log.length-log.groupingBy { it }.eachCount().values.max()
        val badge=pick("CABACB","BBCABA","BAAXAB","CAABCA")
        val cover=advancedTrace(COVER,AdvancedInput(badge,"ABC"))
        listOf(
            choice("clean","A badge reader keeps letters and digits, lowercases them and compares the result with its reverse. What does the check return?",
                "badge = '$code'","After filtering, the badge reads ‘$filtered’. Compare the two ends of that result.",
                if (filtered==filtered.reversed()) "True" else "False",
                if (filtered==filtered.reversed()) "False" else "True","TypeError"),
            choice("anagram","A sorter groups codes by exact letter inventory. Which other code belongs in this group?",
                "code = '$source'","‘$t’ preserves every count. Order is irrelevant, but each copy must be present.",
                t,source.replaceFirst('a','b'),source.replaceFirst('b','a')),
            number("borders","The same packet is sent twice. We join them at the largest matching end and start, keeping both starts different. How many characters are transmitted?",
                "packet = '$packet'","Share $overlap characters. The total length is 2 × ${packet.length} − $overlap.",
                packet.length*2-overlap),
            typed("counts","One code must fill an entire line. Enter the fewest symbols you need to overwrite.",
                "line = '$log'","Keep the most frequent code. Every other occurrence costs one overwrite.","$cost"),
            typed("cover","A route must visit A, B and C in any order. Enter the shortest number of consecutive stops, or 0 if impossible.",
                "route = '$badge'",if (cover.answer==0) "There is no C, so no route can cover all three."
                else "The shortest route ‘${badge.slice(cover.best)}’ has ${cover.answer} stops.","${cover.answer}")
        )
    } else {
        val left=pick("ab","aba","aab","abab")
        val right=pick("aba","baab","baba","ababa")
        val joined=left+right
        val hits=advancedTrace(KMP,AdvancedInput(joined,"aba")).hits
        val across=hits.count { it<left.length && it+3>left.length }
        val raw=pick("mmabmc","dabccd","xyzyxa","aabbaa")
        val bound=stringTrace("strings.unique",raw,"").last().result
        val stream=pick("abab","aba","abbb","bbba","aabb")
        val repeats=advancedTrace(EXACT,AdvancedInput(stream,k=2)).answer
        val base=pick("AT","GC","CTG","CTA")
        val extra=rng.nextBoolean()
        val sample=base.repeat(3)+(if (extra) base.take(1) else "")
        val seq=pick("aabc","abac","cbaa","acba","abca")
        val possible=stringTrace("strings.subseq",seq,"aac").last().result=="true"
        listOf(
            number("kmp","How many copies of 'aba' start in the first chunk and finish in the second?",
                "first = '$left'\nsecond = '$right'","Starts in the joined text are $hits. Keep only those crossing the split at ${left.length}.",across),
            choice("period","A decoder accepts at least two complete copies of the supplied unit. What does it do here?",
                "unit = '$base'\ndata = '$sample'","The unit has length ${base.length}. A trailing partial unit prevents acceptance.",
                if (extra) "Reject a partial copy" else "Accept three copies",
                if (extra) "Accept three copies" else "Reject a partial copy","Accept four copies"),
            choice("subseq","A scanner needs a, a, c in that order. It may skip entries. Can it complete the request?",
                "stream = '$seq'","Take two distinct a positions, then look for a later c. In this stream that is ${if (possible) "possible" else "impossible"}.",
                if (possible) "Yes" else "No",if (possible) "No" else "Yes","The order is irrelevant"),
            typed("unique","A capture stops being valid when a code is reused. Enter the longest valid contiguous capture length.",
                "codes = '$raw'","Move left beyond repetitions inside the active span. The best width is $bound.",bound),
            typed("exact","Count every continuous segment that uses both channels. Enter the total, counting distinct positions.",
                "channels = '$stream'","Only a and b occur. Subtract single-channel segments from all segments to get $repeats.","$repeats")
        )
    }
    items.shuffled(rng)
}
