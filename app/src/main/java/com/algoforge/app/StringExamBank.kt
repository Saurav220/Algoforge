package com.algoforge.app

import com.algoforge.app.AdvancedTopic.*
import com.algoforge.app.StringMode.*
import kotlin.random.Random

// Only compare the requested short Python fragments. No user text is evaluated.
private val tokens = Regex("[a-zA-Z_][a-zA-Z_0-9]*|[0-9]+|[^\\s]")
private fun tokenize(text:String):List<String> {
    var parts=tokens.findAll(text).map { it.value }.toList()
    // Remove only balanced parentheses enclosing the whole expression.
    while (parts.firstOrNull()=="(" && parts.lastOrNull()==")") {
        var depth=0
        for ((index,token) in parts.withIndex()) {
            if (token=="(") depth++ else if (token==")") depth--
            if (depth==0 && index!=parts.lastIndex) return parts
        }
        if (depth!=0) return parts
        parts=parts.drop(1).dropLast(1)
    }
    return parts
}

internal data class StringQuestion(
    val lesson: String,
    val prompt: String,
    val code: String,
    val why: String,
    val answer: String,
    val choices: List<String> = emptyList(),
    val alternatives: Set<String> = emptySet()
) {
    val typed get() = choices.isEmpty()
    fun validResponse(value:String) = if (typed)
        value.isNotBlank() && value.length<=40 && value.all { it in ' '..'~' }
        else value in choices

    fun accepts(value: String): Boolean {
        val response = value.trim()
        if (!validResponse(response)) return false
        if (!typed) return response==answer
        if (answer.toIntOrNull()!=null) return response.toIntOrNull()==answer.toInt()
        val parts = tokenize(response)
        return parts==tokenize(answer) || alternatives.any { tokenize(it)==parts }
    }
}

internal fun stringQuestions(mode:StringMode, run:Int): List<StringQuestion> {
    require(run>=0)
    return when (mode) {
        MIXED -> mixedStrings(run)
        PATTERNS -> recognitionRound(run)
        RETENTION -> retentionRound(run)
    }
}

internal class StringBank(val rng:Random) {
    fun choice(skill:String,prompt:String,code:String,why:String,answer:String,b:String,c:String) =
        StringQuestion("strings.$skill",prompt,code,why,answer,listOf(answer,b,c).shuffled(rng))

    fun number(skill:String,prompt:String,code:String,why:String,answer:Int):StringQuestion {
        val others=listOf(answer-2,answer-1,answer+1,answer+2).filter { it>=0 }.shuffled(rng)
        return choice(skill,prompt,code,why,"$answer","${others[0]}","${others[1]}")
    }

    fun typed(skill:String,prompt:String,code:String,why:String,answer:String,vararg aliases:String) =
        StringQuestion("strings.$skill",prompt,code,why,answer,alternatives=aliases.toSet())

    fun pick(vararg words:String) = words.random(rng)
}

private val codeTasks = with(StringBank(Random(0))) {
    listOf(
        listOf(
            typed("slice","Fill the blank with one slice of s that reverses every character. Leave both bounds empty.",
                "def flip(s):\n    return ___","Omit both bounds and use a step of −1 to read from the last letter to the first.","s[::-1]"),
            typed("kmp","After a full hit, fill the blank with one lookup in pi using j. Keep the longest overlap.",
                "if j == len(p):\n    hits.append(i-j+1)\n    j = ___",
                "j is a length. Its last matched character has index j−1, so pi[j−1] gives the reusable length.","pi[j-1]")
        ),
        listOf(
            typed("subseq","Fill the blank with one indexed character of t using j. Advance only on the next required letter.",
                "j = 0\nfor c in s:\n    if j < len(t) and c == ___:\n        j += 1",
                "j counts the matched letters. The next required letter is t[j].","t[j]"),
            typed("zmatch","Give the text offset using i and m. Subtract the pattern length and one separator.",
                "m = len(p)\n# i indexes p + separator + s\nstart = ___",
                "The text starts m + 1 positions into the joined sequence.","i-m-1","i-(m+1)","i-1-m","i-(1+m)","(i-m)-1")
        ),
        listOf(
            typed("mirror","Set right to the last nonnegative index for nonempty s. Use len and subtraction.",
                "left = 0\nright = ___\nwhile left < right:\n    if s[left] != s[right]:\n        return False\n    left += 1\n    right -= 1",
                "The last valid index is one less than the length.","len(s)-1"),
            typed("rolling","A block contains k letters. Use k and subtraction to supply the power weighting its first letter.",
                "high = pow(3, ___, 11)\nh = (h - old*high) % 11",
                "The oldest code has been shifted once for each later letter.","k-1")
        ),
        listOf(
            typed("counts","Fill the blank with a call to freq.get for c that returns zero for an unseen character.",
                "freq = {}\nfor c in s:\n    freq[c] = ___ + 1",
                "Use a default count of zero so the first copy becomes one.","freq.get(c,0)"),
            typed("period","For nonempty text of length n, border is the longest proper overlap. Use subtraction to find the candidate block width.",
                "width = ___\nrepeats = width < n and n % width == 0",
                "Moving the suffix over the prefix takes n minus the overlap positions.","n-border")
        ),
        listOf(
            typed("runs","The group starts at l and ends at r, both inclusive. Use r, l and 1 for its size.",
                "out.append(s[l])\nout.append(str(___))",
                "Counting both endpoints adds one to their difference.","r-l+1","r+1-l","1+r-l","(r-l)+1","r-(l-1)","(r+1)-l","1+(r-l)"),
            typed("replace","A span has width characters and its most frequent symbol occurs peak times. Fill in the cost with one subtraction.",
                "cost = ___\nif cost <= k:\n    best = max(best, width)",
                "Keep the peak copies and change the rest.","width-peak")
        ),
        listOf(
            typed("unique","c was seen inside the active span. Use last[c] and addition to move left just past its old position.",
                "if c in last and last[c] >= left:\n    left = ___\nlast[c] = right",
                "Start one position after the earlier occurrence.","last[c]+1","1+last[c]"),
            typed("exact","wide counts substrings with at most k symbols and narrow with at most k−1. Use one subtraction to return the count with exactly k.",
                "wide = at_most(s, k)\nnarrow = at_most(s, k-1)\nreturn ___",
                "All the substrings in narrow are already included in wide.","wide-narrow")
        )
    )
}

// Two devices can solve different blanks from the same round. Their best
// single score is retained, but both completed skill checks are legitimate.
internal fun implementationSkills(scores:List<Int>) = codeTasks.filterIndexed { slot,_ ->
    (slot until scores.size step codeTasks.size).any { scores[it] > 0 }
}.flatten().map { it.lesson }.toSet()

// Each pair of runs covers all 20 lessons. Keep the run order stable so that
// saved pending answers and reports resolve to the same problems after restart.
private fun mixedStrings(run:Int): List<StringQuestion> = with(StringBank(Random(13751+run))) {
    val group=run%codeTasks.size
    val reserved=codeTasks.drop(group-group%2).take(2).flatten().map { it.lesson }.toSet()
    val order=Random(7129+run/2)
    fun half(ids:List<String>) = ids.filterNot { it in reserved }.shuffled(order)
        .drop((run%2)*4).take(4).map { it.removePrefix("strings.") }
    val skills=half(stringModes)+half(AdvancedTopic.entries.map { it.id })
    (skills.map { mixedChoice(it) }+codeTasks[group]).shuffled(rng)
}

private fun StringBank.mixedChoice(skill:String):StringQuestion = when (skill) {
    "slice" -> {
        val s=pick("storm","pilot","quart","flame")
        choice(skill,"Which value does this produce?","s = '$s'\nprint(s[-2:0:-1])",
            "Count from the second-last letter toward the start, stopping before position 0.",
            s.slice(3 downTo 1),s.slice(4 downTo 1),s.slice(1..3))
    }
    "subseq" -> {
        val s=pick("octave","lucid","brick","flame")
        val chosen=s.slice(listOf(0,2,4))
        choice(skill,"Which request can be read left to right by skipping positions, never going back?",
            "s = '$s'","Use positions 0, 2 and 4 in order.",chosen,chosen.reversed(),s.take(1).repeat(3))
    }
    "kmp" -> {
        val s=pick("abababa","aaaaaa","xyxyxy","abcabcab","bababa")
        val pattern=s.take(3)
        val hits=advancedTrace(KMP,AdvancedInput(s,pattern)).hits
        number(skill,"How many starts match the whole pattern, allowing overlaps?",
            "s = '$s'\np = '$pattern'","Valid starts are $hits. After a hit, keep any matching suffix.",hits.size)
    }
    "zmatch" -> {
        val p=pick("gem","hi","ba","form")
        val i=rng.nextInt(1,5)
        number(skill,"A full hit starts at joined index i. Which text index does that represent?",
            "p = '$p'\n# joined = p + separator + text\ni = ${i+p.length+1}",
            "Subtract ${p.length} pattern positions and one separator.",i)
    }
    "build" -> {
        val s=pick("ink","owl","sun","map","fox")
        choice(skill,"What prints after these calls?","s = '$s'\ns.upper()\nprint('.'.join(s))",
            "upper() returns another string. Its result was discarded, so join inserts dots between the original letters.",
            s.toList().joinToString("."),s.uppercase().toList().joinToString("."),s)
    }
    "clean" -> {
        val s=pick("a%F7_","X2-y!","b_Q3?","T.8+r","@P7s")
        val answer=s.filter { it.isLetterOrDigit() }.lowercase()
        choice(skill,"Which value is stored in out?","s = '$s'\nout = ''.join(c.lower() for c in s\n              if c.isalnum())",
            "Keep letters and digits, then lowercase each retained character. The result is '$answer'.",
            answer,answer.filter { it.isLetter() },s.lowercase())
    }
    "counts" -> {
        val s=pick("pepper","relay","kettle","civic","bubble","level")
        val index=s.indices.first { i -> s.count { it==s[i] }==1 }
        number(skill,"Which zero-based position is returned first?",
            "s = '$s'\nfor i, c in enumerate(s):\n    if s.count(c) == 1:\n        return i",
            "‘${s[index]}’ occurs once and has the earliest such position. A frequency map can avoid repeated scans.",index)
    }
    "mirror" -> {
        val s=pick("abcxba","moms","xyzyy","abccca","racefar")
        val i=s.indices.first { s[it]!=s[s.lastIndex-it] }
        number(skill,"Compare the ends and walk inward. What is the left index of the first mismatch?",
            "s = '$s'\nleft, right = 0, len(s)-1",
            "Index $i holds ‘${s[i]}’. Its partner at ${s.lastIndex-i} holds ‘${s[s.lastIndex-i]}’.",i)
    }
    "anagram" -> {
        val s=pick("moon","seed","reed","peep","noon")
        val good=s.drop(1)+s.first()
        val wrong=s.drop(1)+s.first { it!=s.first() }
        choice(skill,"Which word can be formed by rearranging every letter exactly once?","s = '$s'",
            "‘$good’ keeps every count. Checking only distinct letters can lose repetitions.",good,wrong,s.dropLast(1))
    }
    "unique" -> {
        val s=pick("pqrps","cabca","abccde","pqpq","aaba","baxbayz")
        val length=stringTrace("strings.unique",s,"").last().result.toInt()
        number(skill,"What is the longest contiguous length with no repeated characters?","s = '$s'",
            "Keep the left edge beyond the last in-window copy. The largest valid width is $length.",length)
    }
    "matches" -> {
        val s=pick("abbaba","babba","cabaa","bbaabb","aaabba","ababab")
        val starts=(0 until s.lastIndex).filter { s.substring(it,it+2) in listOf("ab","ba") }
        number(skill,"How many length-two pieces use both required letters? Count overlapping starts.",
            "s = '$s'\nrequired = 'ab'","The valid starts are $starts. Each piece is either ab or ba.",starts.size)
    }
    "runs" -> {
        val a=rng.nextInt(1,5)
        val b=rng.nextInt(1,4)
        val c=rng.nextInt(1,4)
        val s="x".repeat(a)+"y".repeat(b)+"x".repeat(c)
        choice(skill,"Write each consecutive group as a letter and its length, including singletons. Which output is correct?",
            "s = '$s'","The y group separates the x groups. Emit the final group too.",
            "x${a}y${b}x$c","x${a+c}y$b","x${a}y$b")
    }
    "borders" -> {
        val s=pick("aabaa","abcabc","cocoa","aabaaa","xxyxx","abacaba")
        val n=advancedTrace(BORDERS,AdvancedInput(s)).answer
        number(skill,"What is the longest length shorter than s that matches both ends of s? Overlap is allowed.",
            "s = '$s'",if(n==0) "No nonempty proper prefix also ends this text."
            else "‘${s.take(n)}’ starts and ends this word. No longer proper prefix works.",n)
    }
    "period" -> {
        val s=pick("xyzxyz","xyxyx","bcbcbc","zzzzz","abcdabcd","mimimi")
        val width=advancedTrace(PERIOD,AdvancedInput(s)).answer
        number(skill,"What is the shortest block width that tiles this text at least twice? Use 0 if none.",
            "s = '$s'",if (width==0) "The repeated part leaves an incomplete final copy."
            else "Repeat ‘${s.take(width)}’ exactly ${s.length/width} times.",width)
    }
    "zbox" -> {
        val s=pick("aabaab","ababaa","xyzxyw","abcaabc","babab","xxyxx")
        val i=rng.nextInt(1,s.length-1)
        val n=s.commonPrefixWith(s.drop(i)).length
        number(skill,"Starting at i, how many letters match the start of s before the first difference or the end?",
            "s = '$s'\ni = $i","Compare ‘${s.drop(i)}’ with ‘$s’ from their first characters. They agree for $n positions.",n)
    }
    "rolling" -> {
        val k=rng.nextInt(2,7)
        number(skill,"The oldest code is leaving a full block. What exponent belongs in the blank?",
            "k = $k\nhigh = pow(3, ___, 11)\nh = (h - old * high) % 11",
            "The oldest code shifted once for every later letter, a total of ${k-1} places.",k-1)
    }
    "rabin" -> {
        val pair=listOf("ba" to "ad","ca" to "bd","da" to "cd").random(rng)
        choice(skill,"A scanner proposes this position. Which check proves the word really occurs at i?",
            "s = '${pair.first}${pair.second}'\np = '${pair.second}'\ni = 0",
            "The equal numeric fingerprints of ‘${pair.first}’ and ‘${pair.second}’ under base 3 modulo 11 do not establish a match. Check the actual characters at i.",
            "s.startswith(p, i)","p in s","len(p) <= len(s) - i")
    }
    "cover" -> {
        val s=pick("BAXAB","ABACB","AAAZB","AZABBA","XXAAB","ZBAZAX")
        val trace=advancedTrace(COVER,AdvancedInput(s,"AAB"))
        number(skill,"How short can a contiguous piece be while containing at least two As and one B?",
            "s = '$s'","The shortest valid piece is ‘${s.slice(trace.best)}’. Both copies of A matter.",trace.answer)
    }
    "exact" -> {
        val s=pick("aabb","abab","abaa","acba","abba","abbc")
        val n=advancedTrace(EXACT,AdvancedInput(s,k=2)).answer
        number(skill,"How many nonempty substrings contain exactly two different letters? Count by position.",
            "s = '$s'","Subtract the count with at most one distinct letter from the count with at most two. This leaves $n.",n)
    }
    "replace" -> {
        val s=pick("BBBCBA","AACCA","ABAAB","CABAC","ABCABC","CAAAB")
        val best=advancedTrace(REPLACE,AdvancedInput(s,k=1))
        number(skill,"You may change one letter. How long can the longest uniform contiguous block be?",
            "s = '$s'","‘${s.slice(best.best)}’ needs at most one edit. Its width minus the largest count is at most one.",best.answer)
    }
    else -> error("Unknown Strings question $skill")
}
