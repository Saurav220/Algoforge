package com.algoforge.app

val stringModes = listOf("slice","build","clean","counts","mirror","anagram","subseq","unique","matches","runs").map { "strings.$it" }

fun topic(l: Lesson) = when {
    l.id.startsWith("linked.") -> "LINKED LISTS"
    l.id.startsWith("strings.") -> "STRINGS"
    else -> "ARRAYS"
}
fun lessonNumber(l: Lesson, lessons: List<Lesson>) =
    when (l.id) {
        in LinkTopic.byId -> LinkTopic.byId.getValue(l.id).ordinal+1
        in AdvancedLinkTopic.byId -> LinkTopic.entries.size + AdvancedLinkTopic.byId.getValue(l.id).ordinal + 1
        in stringModes -> stringModes.indexOf(l.id)+1
        in AdvancedTopic.byId -> stringModes.size + AdvancedTopic.byId.getValue(l.id).ordinal + 1
        else -> lessons.indexOf(l)+1
    }

data class TextFrame(val active: List<Int>, val note: String, val result: String)

fun stringTrace(id: String, s: String, target: String, start: Int = 1, stop: Int = 4): List<TextFrame> {
    val steps = mutableListOf<TextFrame>()
    fun show(span: Iterable<Int>, note: String, result: Any) {
        steps += TextFrame(span.toList(), note, result.toString())
    }
    val freq = mutableMapOf<Char,Int>()
    fun add(c: Char, delta: Int) {
        val next = freq.getOrDefault(c,0) + delta
        if (next == 0) freq.remove(c) else freq[c] = next
    }
    when (id) {
        "strings.slice" -> {
            val indices = start.coerceIn(0,s.length) until stop.coerceIn(0,s.length)
            show(indices,"s[$start:$stop] excludes index $stop.",s.slice(indices))
        }
        "strings.build","strings.clean" -> {
            val parts = mutableListOf<String>()
            s.forEachIndexed { i,c ->
                val keep = id=="strings.build" || c.isLetterOrDigit()
                if (keep) parts += if (id=="strings.build") c.uppercase() else c.lowercase()
                show(listOf(i), if (keep) "Append ${parts.last()} to the list." else "Skip '$c'.",parts.joinToString(""))
            }
            show(s.indices,"Join ${parts.size} pieces once.",parts.joinToString(""))
        }
        "strings.counts","strings.anagram" -> {
            s.forEachIndexed { i,c ->
                add(c,1)
                show(listOf(i),"Count '$c' at index $i.",freq)
            }
            if (id=="strings.counts") {
                val first = s.indexOfFirst { freq[it]==1 }
                for (i in s.indices) {
                    show(listOf(i),"Second pass • ${s[i]} occurs ${freq[s[i]]} time(s).",if (i==first) i else "Searching")
                    if (i==first) break
                }
                if (first<0) show(emptyList(),"No unique letter. Return −1.",-1)
            } else {
                target.forEach { c ->
                    add(c,-1)
                    show(emptyList(),"Subtract '$c' from the balance.",freq)
                }
                show(s.indices,"Anagrams leave zero outstanding counts.",freq.isEmpty())
            }
        }
        "strings.mirror" -> {
            var ok = true
            for (i in 0 until s.length/2) {
                val r = s.lastIndex-i
                ok = s[i]==s[r]
                show(listOf(i,r),"Compare '${s[i]}' with '${s[r]}'.",if(ok) "Match" else "Mismatch")
                if (!ok) break
            }
            show(emptyList(),if (ok) "All pairs match." else "Stop at the first mismatch.",ok)
        }
        "strings.subseq" -> {
            var j = 0
            for (i in s.indices) {
                if (j==target.length) break
                val needed = target[j]
                if (s[i]==needed) j++
                show(listOf(i),"Need '$needed' • matched $j of ${target.length}.",target.take(j))
            }
            show(emptyList(),"Did we consume the entire target?",j==target.length)
        }
        "strings.unique" -> {
            var left = 0
            var best = 0
            val last = mutableMapOf<Char,Int>()
            s.forEachIndexed { r,c ->
                val prev = last.put(c,r) ?: -1
                left = maxOf(left,prev+1)
                best = maxOf(best,r-left+1)
                show(left..r,"Previous '$c' at $prev • left = $left • width = ${r-left+1}. Best so far",best)
            }
            if (s.isEmpty()) show(emptyList(),"Empty window.",0)
        }
        "strings.matches" -> {
            require(target.isNotEmpty())
            val goal = target.groupingBy { it }.eachCount()
            var hits = 0
            s.forEachIndexed { r,c ->
                add(c,1)
                val l = r-target.length+1
                if (l>0) add(s[l-1],-1)
                val match = freq==goal
                if (match) hits++
                show(maxOf(l,0)..r,"$freq • ${if (match) "match!" else "keep sliding"} Total hits",hits)
            }
            if (s.isEmpty()) show(emptyList(),"No complete window.",0)
        }
        "strings.runs" -> {
            var l = 0
            var out = ""
            for (i in s.indices) {
                if (i==s.lastIndex || s[i]!=s[i+1]) {
                    out += "${s[i]}${i-l+1}"
                    show(l..i,"Emit '${s[i]}' with length ${i-l+1}.",out)
                    l = i+1
                }
            }
            if (s.isEmpty()) show(emptyList(),"Nothing to encode.","")
        }
        else -> error("Unknown string lab")
    }
    return steps
}

fun bardBattle(run: Int): List<Challenge> {
    val rng = kotlin.random.Random(run)
    fun q(phase:String, skill:String, prompt:String, code:String, why:String, vararg answers:String) =
        Challenge(phase,"strings.$skill",prompt,code,answers.first(),answers.toList().shuffled(rng),why,answers.size==1)
    val word = listOf("forge","pixel","music","crown").random(rng)
    val text = listOf("abba","pwwkew","abcdac","aaaa").random(rng)
    val runs = "a".repeat(rng.nextInt(1,5))+"bb"+"a".repeat(rng.nextInt(1,4))
    return listOf(
        q("Slice","slice","What prints?","print('$word'[1:4])","Take positions 1, 2 and 3.",word.substring(1,4),word.take(3),word.drop(1)),
        q("Debug","anagram","Which test detects exact anagrams, including repeats?","from collections import Counter\ns, t = 'aab', 'abb'","Counts must match for every character.","Counter(s) == Counter(t)","set(s) == set(t)","len(s) == len(t)"),
        q("Trace","subseq","Which target is a subsequence?","s = '$word'","Read left to right without reusing a letter.",word.slice(listOf(0,2,4)),word.reversed(),word+word),
        q("Window","unique","Enter the longest length without repeated characters.","s = '$text'","Keep left beyond every duplicate in the active window.",stringTrace("strings.unique",text,"").last().result),
        q("Encode","runs","Enter the length of the first run.","s = '$runs'","Only count the leading a characters before the first b.",runs.takeWhile { it=='a' }.length.toString())
    )
}


// Prefer the active topic even when another track has unfinished work.
fun Progress.recommend(lessons: List<Lesson>): Lesson {
    val active = lessons.find { it.id == current } ?: lessons.first()
    fun pending(l: Lesson) = (positions[l.id] ?: 0) > 0
    val track = lessons.filter { topic(it) == topic(active) }
    val chapter = when (active.id) {
        in AdvancedLinkTopic.byId -> track.filter { it.id in AdvancedLinkTopic.byId }
        in LinkTopic.byId -> track.filter { it.id in LinkTopic.byId }
        in AdvancedTopic.byId -> track.filter { it.id in AdvancedTopic.byId }
        in stringModes -> track.filter { it.id in stringModes }
        else -> track
    }
    return active.takeIf { pending(it) }
        ?: chapter.firstOrNull { pending(it) }
        ?: chapter.firstOrNull { it.id !in completed }
        ?: track.firstOrNull { pending(it) }
        ?: track.firstOrNull { it.id !in completed }
        ?: lessons.firstOrNull { pending(it) }
        ?: lessons.firstOrNull { it.id !in completed }
        ?: active
}
