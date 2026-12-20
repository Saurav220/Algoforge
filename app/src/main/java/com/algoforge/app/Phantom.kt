package com.algoforge.app

import com.algoforge.app.AdvancedTopic.*
import kotlin.random.Random

/** Run number alone determines the battle, including option order after process death. */
internal fun phantomBattle(run: Int): List<Challenge> {
    val rng=Random(run)
    fun pick(phase: String, topic: AdvancedTopic, prompt: String, code: String,
             why: String, answer: String, vararg others: String) =
        Challenge(phase,topic.id,prompt,code,answer,(listOf(answer)+others).shuffled(rng),why)

    fun numeric(phase: String, topic: AdvancedTopic, input: AdvancedInput,
                prompt: String, code: String, rule: String): Challenge {
        val trace=advancedTrace(topic,input)
        return Challenge(phase,topic.id,prompt,code,trace.answer.toString(),listOf(trace.answer.toString()),
            "$rule ${trace.summary}.",true)
    }

    val p=if (run==0) "ababa" else listOf("abab","aaaa","ababa","abcab","abaaba").random(rng)
    val border=advancedTrace(BORDERS,AdvancedInput(p)).answer
    val fallback=pick("Overlap",KMP,"After a full match, how many letters can you keep to find overlaps?",
        "pattern = '$p'","Keep the longest proper border ‘${p.take(border)}’. It ends the old match and starts the next.",
        "$border","0","${p.length}")
    val size=rng.nextInt(2,6)
    val start=if (run==0) 2 else rng.nextInt(1,5)
    val index=size+1+start
    val offset=pick("Translate",Z_MATCH,"In pattern + separator + text, where does this match start in the text?",
        "m = $size\ni = $index\nz_i = $size","Skip $size pattern characters and the separator. $index − $size − 1 = $start.",
        "$start","${start+1}","$index")
    val verify=when (run%3) {
        0 -> pick("Debug",RABIN,"Both hashes are 6. What should happen before recording a hit?",
            "word = 'ba'\npattern = 'ad'\n# base 3, mod 11",
            "A hash filters candidates. Check all letters to reject a collision.",
            "Compare the characters","Accept the hit","Check only the lengths")
        1 -> pick("Debug",PERIOD,"A nonzero border suggests width d. Which test confirms complete repeats?",
            "s = 'ababa'\nd = len(s) - pi[-1]",
            "A partial final copy fails. The length must be divisible by the candidate width.",
            "len(s) % d == 0","d > 0","pi[-1] > 0")
        else -> pick("Debug",Z,"At i inside the Z-box [l, r), what is safe to reuse?",
            "l, r, i = 2, 6, 5\nz[i-l] = 3",
            "The box certifies only r − i characters. Compare beyond the boundary yourself.",
            "min(r-i, z[i-l])","z[i-l]","max(r-i, z[i-l])")
    }
    val search=if (run==0) AdvancedInput("aaaaa","aa") else listOf(
        AdvancedInput("ababa","aba"), AdvancedInput("aabaaba","aa"), AdvancedInput("aaaaa","aa"),
        AdvancedInput("banana","ana"), AdvancedInput("aaaab","aab")).random(rng)
    val matches=numeric("Scan",KMP,search,"Enter the number of occurrences, including overlaps.",
        "s = '${search.text}'\np = '${search.pattern}'","Try every start, including starts inside the previous match.")
    val window=when (run%3) {
        0 -> {
            val input=if (run==0) AdvancedInput("AZABCYA","AAC") else
                listOf(AdvancedInput("CABAC","ABC"),AdvancedInput("ABBC","AAB"),AdvancedInput("ABBAC","AAC")).random(rng)
            numeric("Cover",COVER,input,"Enter the shortest length covering every target copy. Use 0 if impossible.",
                "s = '${input.text}'\nt = '${input.pattern}'","Shrink only while every copy is present.")
        }
        1 -> {
            val input=AdvancedInput(listOf("abac","aabb","aba","abcd").random(rng))
            numeric("Count",EXACT,input,"How many nonempty substrings contain exactly two distinct letters?",
                "s = '${input.text}'\nk = 2","Subtract at most one distinct letter from at most two at each right edge.")
        }
        else -> {
            val input=AdvancedInput(listOf("AABBA","ABABA","AABAA","ABCD").random(rng),k=1)
            numeric("Budget",REPLACE,input,"Enter the longest uniform length after at most one replacement.",
                "s = '${input.text}'\nk = 1","Width minus highest frequency must be at most one.")
        }
    }
    return listOf(fallback,offset,verify,matches,window)
}
