package com.algoforge.app

import com.algoforge.app.AdvancedTopic.*

internal data class AdvancedInput(val text: String, val pattern: String = "", val k: Int = 2)

internal enum class AdvancedTopic(
    override val id: String,
    override val tile: String,
    val sample: AdvancedInput,
    val trap: AdvancedInput,
    val parameter: String? = null
) : PracticeTopic {
    BORDERS("strings.borders", "Prefix table", AdvancedInput("ababaca"), AdvancedInput("aaaa")),
    KMP("strings.kmp", "KMP search", AdvancedInput("abababa","aba"), AdvancedInput("abababac","ababac")),
    PERIOD("strings.period", "Repeat unit", AdvancedInput("abcabc"), AdvancedInput("ababa")),
    Z("strings.zbox", "Z-box", AdvancedInput("aabcaabx"), AdvancedInput("aaaaa")),
    Z_MATCH("strings.zmatch", "Z search", AdvancedInput("banana","ana"), AdvancedInput("a#a#a","#a")),
    ROLL("strings.rolling", "Rolling hash", AdvancedInput("abcd"), AdvancedInput("baad"), "Width"),
    RABIN("strings.rabin", "Rabin–Karp", AdvancedInput("baad","ad"), AdvancedInput("aaaaa","aaa")),
    COVER("strings.cover", "Min cover", AdvancedInput("CABBAAC","AAC"), AdvancedInput("ABC","AAB")),
    EXACT("strings.exact", "Exactly K", AdvancedInput("abaca"), AdvancedInput("aaaa",k=1), "Distinct"),
    REPLACE("strings.replace", "Replacements", AdvancedInput("AABABBA",k=1), AdvancedInput("ABABA",k=0), "Budget");

    val usesPattern get() = sample.pattern.isNotEmpty()
    companion object {
        val byId = entries.associateBy { it.id }
    }
}

// Every step owns its table snapshot, so moving backwards never reruns a mutation.
internal data class AdvancedFrame(
    val title: String,
    val note: String,
    val active: IntRange = IntRange.EMPTY,
    val cursor: Int? = null,
    val table: List<Int?> = emptyList(),
    val matched: Int = 0
)

internal data class AdvancedTrace(
    val tape: String,
    val steps: List<AdvancedFrame>,
    val question: String,
    val answer: Int,
    val summary: String,
    val hits: List<Int> = emptyList(),
    val hashes: List<Int> = emptyList(),
    val best: IntRange = IntRange.EMPTY
)

internal fun advancedTrace(topic: AdvancedTopic, input: AdvancedInput): AdvancedTrace {
    val (s,p,k) = input
    require(!topic.usesPattern || p.isNotEmpty()) { "Enter a nonempty pattern." }
    return when (topic) {
        BORDERS, PERIOD -> borderTrace(s, topic == PERIOD)
        KMP -> kmpTrace(s,p)
        Z -> zTrace(s)
        Z_MATCH -> zTrace(s,p)
        ROLL -> rollingTrace(s,k)
        RABIN -> rollingTrace(s,p.length,p)
        COVER -> coverTrace(s,p)
        EXACT -> exactTrace(s,k)
        REPLACE -> replaceTrace(s,k)
    }
}

private fun IntArray.snapshot(through: Int) = indices.map { i -> if (i <= through) this[i] else null }

private fun prefixTable(s: String, frames: MutableList<AdvancedFrame>? = null): IntArray {
    val pi = IntArray(s.length)
    if (s.isEmpty()) return pi
    frames?.add(AdvancedFrame("π[0] = 0", "A single letter has no shorter nonempty border.",
        cursor=0,table=pi.snapshot(0)))
    for (i in 1..s.lastIndex) {
        var j = pi[i-1]
        while (j > 0 && s[i] != s[j]) {
            val old = j
            j = pi[j-1]
            frames?.add(AdvancedFrame("Fallback • $old → $j",
                "'${s[i]}' differs from '${s[old]}'. Try π[${old-1}] at the same index $i.",
                i-j until i,i,pi.snapshot(i-1)))
        }
        if (s[i] == s[j]) j++
        pi[i] = j
        val why = if (j == 0) "No nonempty prefix also ends at index $i."
            else "‘${s.take(j)}’ is both a prefix and a suffix of ‘${s.take(i+1)}’."
        frames?.add(AdvancedFrame("π[$i] = $j",why,i+1-j..i,i,pi.snapshot(i)))
    }
    return pi
}

private fun borderTrace(s: String, period: Boolean): AdvancedTrace {
    val steps = mutableListOf<AdvancedFrame>()
    val pi = prefixTable(s,steps)
    val border = pi.lastOrNull() ?: 0
    if (s.isEmpty()) steps += AdvancedFrame("Empty text","There are no nonempty prefixes.")
    if (!period) return AdvancedTrace(s,steps,"How long is the final border?",border,
        if (border==0) "No nonempty border" else "Border ‘${s.take(border)}’ • length $border")
    val width = s.length-border
    val repeats = border>0 && s.length%width==0
    val result = if (repeats) width else 0
    val summary = if (repeats) "‘${s.take(width)}’ × ${s.length/width}" else "No complete repetition"
    if (s.isNotEmpty()) {
        val why = when {
            border == 0 -> "The only candidate is the whole word. We need at least two copies."
            !repeats -> "A border alone is insufficient. ${s.length} % $width = ${s.length%width}, so the last copy is incomplete."
            else -> "${s.length} % $width = 0. The whole word tiles exactly."
        }
        steps += AdvancedFrame("Width = ${s.length} − $border = $width",why,0 until width,table=pi.toList())
    }
    return AdvancedTrace(s,steps,"Shortest repeating width? Use 0 if none.",result,summary)
}

private fun kmpTrace(s: String, p: String): AdvancedTrace {
    val pi = prefixTable(p).toList()
    val steps = mutableListOf(AdvancedFrame("Prepare the pattern",
        "π stores how much of the pattern we can keep after a mismatch.",table=pi))
    val hits = mutableListOf<Int>()
    var j = 0
    for (i in s.indices) {
        while (j>0 && s[i]!=p[j]) {
            val before = j
            j = pi[j-1]
            steps += AdvancedFrame("Fallback • $before → $j",
                "'${s[i]}' differs from '${p[before]}'. Set j = $j and retry text[$i].",
                i-j until i,i,pi,j)
        }
        if (s[i]==p[j]) j++
        val start = i+1-j
        if (j==p.length) {
            hits += start
            val keep = pi.last()
            steps += AdvancedFrame("Match at $start",
                "Record $start. Set j = π[${p.lastIndex}] = $keep to keep possible overlaps.",
                start..i,i,pi,j)
            j=keep
        } else {
            val note = if (j==0) "'${s[i]}' cannot start the pattern. Advance the text."
                else "Matched ‘${p.take(j)}’. Next look for '${p[j]}'."
            steps += AdvancedFrame("i = $i   •   j = $j",note,start..i,i,pi,j)
        }
    }
    return searchResult(s,steps,hits)
}

private fun zTrace(s: String, pattern: String? = null): AdvancedTrace {
    // The lab accepts printable ASCII only. The separator cannot be entered by the learner.
    val text = if (pattern==null) s else "$pattern◇$s"
    val offset = if (pattern==null) 0 else pattern.length+1
    val z = IntArray(text.length)
    val hits = mutableListOf<Int>()
    val steps = mutableListOf(AdvancedFrame("Z[0] = 0",
        if (pattern==null) "Z[i] measures how much of the prefix starts at i. Use 0 at the origin."
        else "◇ separates pattern and text. Subtract $offset from a match index to get its text position.",
        table=z.snapshot(0)))
    var left = 0
    var right = 0
    for (i in 1..text.lastIndex) {
        if (i<right) {
            z[i] = minOf(right-i,z[i-left])
            steps += AdvancedFrame("Reuse [$left, $right)",
                "Start with min(${right-i}, Z[${i-left}]) = ${z[i]}. Compare further only if needed.",
                left until right,i,z.snapshot(i))
        }
        val initial = z[i]
        while (i+z[i]<text.length && text[z[i]]==text[i+z[i]]) z[i]++
        if (i+z[i]>right) {
            left=i
            right=i+z[i]
        }
        val match = pattern!=null && i>=offset && z[i]==pattern.length
        if (match) hits += i-offset
        val why = when {
            match -> "Full prefix found. Record $i − $offset = ${i-offset} in the original text."
            z[i]==0 -> "‘${text[i]}’ differs from the first character ‘${text[0]}’."
            z[i]==initial -> "The reused prefix ‘${text.take(z[i])}’ goes no further."
            else -> "Extended by ${z[i]-initial}. The matching prefix is ‘${text.take(z[i])}’."
        }
        steps += AdvancedFrame("Z[$i] = ${z[i]}",why,i until i+z[i],i,z.snapshot(i))
    }
    if (pattern!=null) return searchResult(text,steps,hits)
    val longest = z.maxOrNull() ?: 0
    return AdvancedTrace(text,steps,"Largest Z value away from index 0?",longest,"Longest prefix match • $longest")
}

internal fun searchResult(tape: String, steps: List<AdvancedFrame>, hits: List<Int>) =
    AdvancedTrace(tape,steps,"How many matches, including overlaps?",hits.size,
        if (hits.isEmpty()) "No matches" else "Start indices   $hits",hits=hits.toList())

internal val searchTopics = listOf(KMP, Z_MATCH, RABIN)

internal data class SearchComparison(
    val topic: AdvancedTopic,
    val starts: List<Int>,
    val detail: String
)

internal fun compareSearches(input: AdvancedInput): List<SearchComparison> {
    return searchTopics.map { topic ->
        val trace = advancedTrace(topic,input)
        val detail = when (topic) {
            KMP -> {
                val table = trace.steps.first().table
                "Keep the prefix table $table. After a hit, carry forward j = ${table.last()}. The text can arrive one letter at a time."
            }
            Z_MATCH -> {
                val offset = input.pattern.length + 1
                val combined = trace.steps.last().table
                val positions = combined.indices.filter { it >= offset && combined[it] == input.pattern.length }
                "Full matches in the joined sequence start at $positions. Subtract $offset to get text indices."
            }
            RABIN -> {
                val goal = windowHash(input.pattern)
                val candidates = trace.hashes.indices.filter { trace.hashes[it] == goal }
                "Hash $goal gives candidates $candidates. Check the letters at each start. ${candidates.size - trace.hits.size} rejected."
            }
            else -> error("Not a search method")
        }
        SearchComparison(topic,trace.hits,detail)
    }
}
