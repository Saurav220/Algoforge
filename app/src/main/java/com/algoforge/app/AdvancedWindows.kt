package com.algoforge.app

internal fun windowHash(word: String) = word.fold(0) { h,c -> (3*h+c.code)%11 }

// Small values keep each update easy to do by hand. Always check candidate text.
internal fun rollingTrace(text: String, width: Int, pattern: String? = null): AdvancedTrace {
    require(width > 0)
    val steps = mutableListOf<AdvancedFrame>()
    val hashes = mutableListOf<Int>()
    val hits = mutableListOf<Int>()
    val goal = pattern?.let { windowHash(it) }
    val setup = if (pattern == null) "Build a width-$width window using (3 × h + ord(c)) % 11."
        else "Pattern hash = $goal. Verify each candidate letter by letter."
    steps += AdvancedFrame("Base 3   •   modulus 11",setup)
    if (text.length<width) {
        steps += AdvancedFrame("Window is too wide","The width is $width but the text length is only ${text.length}.")
    } else {
        var high = 1
        repeat(width-1) { high = high*3%11 }
        var h = windowHash(text.take(width))
        for (start in 0..text.length-width) {
            val end = start+width-1
            val window = start..end
            val note = if (start==0) {
                val partial = text.take(width).runningFold(0) { acc,c -> (3*acc+c.code)%11 }
                "Read left to right. Track h as ${partial.joinToString(" → ")}."
            } else {
                val prev = h
                val out = text[start-1].code
                val incoming = text[end].code
                val rest = ((h-out*high)%11+11)%11
                h = (rest*3+incoming)%11
                "Drop '${text[start-1]}', add '${text[end]}'. (($prev − $out × $high) × 3 + $incoming) % 11 = $h."
            }
            hashes += h
            steps += AdvancedFrame("‘${text.slice(window)}’   •   hash $h",note,window,end)
            if (pattern!=null && h==goal) {
                val match=text.startsWith(pattern,start)
                if (match) hits += start
                steps += if (match) AdvancedFrame("Verified at $start",
                    "All $width letters match. Advance just one position to include overlaps.",window)
                else AdvancedFrame("Hash collision",
                    "‘${text.slice(window)}’ and ‘$pattern’ both give $h. The characters differ, so skip this window.",window)
            }
        }
    }
    if (pattern!=null) return searchResult(text,steps,hits).copy(hashes=hashes)
    return AdvancedTrace(text,steps,"Last hash? Use 0 if no window fits.",hashes.lastOrNull() ?: 0,
        if (hashes.isEmpty()) "No windows" else "Hashes   $hashes",hashes=hashes)
}

internal fun coverTrace(s: String,p: String): AdvancedTrace {
    val need = p.groupingBy { it }.eachCount().toMutableMap()
    var missing = p.length
    var left = 0
    var best = IntRange.EMPTY
    fun deficits() = need.filterValues { it>0 }.entries.joinToString("  ") { "${it.key}×${it.value}" }
    val steps = mutableListOf(AdvancedFrame("Find the shortest cover",
        "Every copy counts. Still need ${deficits()}."))
    for (right in s.indices) {
        val c = s[right]
        need[c]?.let { old ->
            if (old > 0) missing--
            need[c] = old-1
        }
        steps += AdvancedFrame("Add '$c'   •   missing $missing",
            if (missing==0) "Covered. Shrink from the left while every required copy remains."
            else "Still need ${deficits()}.",left..right,right)
        while (missing==0) {
            if (best.isEmpty() || right-left<best.last-best.first) best=left..right
            val out=s[left]
            val reason = if (need[out] == 0) "Dropping '$out' will break the cover."
                else "Dropping '$out' leaves every required copy."
            steps += AdvancedFrame("Best so far • ‘${s.slice(best)}’",
                "Record this window first. $reason",left..right,left)
            need[out]?.let { old ->
                need[out]=old+1
                if (old>=0) missing++
            }
            left++
            if (missing>0) steps += AdvancedFrame("Cover broken",
                "Removing '$out' left us one short. Grow right again.",left..right)
        }
    }
    val length=if (best.isEmpty()) 0 else best.last-best.first+1
    val summary=if (length==0) "No cover" else "‘${s.slice(best)}’   •   length $length"
    if (length>0) steps += AdvancedFrame("Shortest cover", "Keep the earliest window when lengths tie.",best)
    return AdvancedTrace(s,steps,"Minimum length? Use 0 if impossible.",length,summary,best=best)
}

// Two at-most windows share a right endpoint. Their left-edge difference counts valid starts.
private class DistinctWindow(private val limit:Int) {
    private val counts=mutableMapOf<Char,Int>()
    var left=0
        private set
    fun add(s:String, right:Int) {
        counts[s[right]]=counts.getOrDefault(s[right],0)+1
        while (counts.size>limit) {
            val out=s[left++]
            val next=counts.getValue(out)-1
            if (next==0) counts.remove(out) else counts[out]=next
        }
    }
}

internal fun exactTrace(s: String,k: Int): AdvancedTrace {
    require(k>=0)
    val steps=mutableListOf<AdvancedFrame>()
    var total=0
    if (k==0) {
        steps += AdvancedFrame("No valid starts","Every nonempty substring contains at least one distinct letter.")
    } else {
        val wide=DistinctWindow(k)
        val narrow=DistinctWindow(k-1)
        steps += AdvancedFrame("Count by ending index",
            "Subtract windows with at most ${k-1} distinct letters from windows with at most $k.")
        for (r in s.indices) {
            wide.add(s,r)
            narrow.add(s,r)
            val added=narrow.left-wide.left
            total+=added
            val more=if (added==0) "No valid starts." else "Valid starts are highlighted."
            steps += AdvancedFrame("End $r   •   +$added   •   total $total",
                "Left edges ${wide.left} and ${narrow.left}. ${narrow.left} − ${wide.left} = $added. $more",
                wide.left until narrow.left,r)
        }
    }
    return AdvancedTrace(s,steps,"How many substrings have exactly $k distinct letters?",total,"Total substrings • $total")
}

internal fun replaceTrace(s:String,k:Int): AdvancedTrace {
    require(k>=0)
    val counts=mutableMapOf<Char,Int>()
    var left=0
    var best=IntRange.EMPTY
    var longest=0
    val steps=mutableListOf(AdvancedFrame("Replacement budget • $k",
        "Keep the most common letter. Every other position costs one change."))
    for (r in s.indices) {
        counts[s[r]]=counts.getOrDefault(s[r],0)+1
        while (true) {
            val size=r-left+1
            val peak=counts.values.max()
            val cost=size-peak
            val note="Cost = width $size − top count $peak = $cost."
            if (cost<=k) {
                if (size>longest) {
                    longest=size
                    best=left..r
                }
                steps += AdvancedFrame("Fits   •   best $longest",note,left..r,r)
                break
            }
            steps += AdvancedFrame("Over budget", "$note Drop '${s[left]}' and recount.",left..r,left)
            val out=s[left++]
            counts[out]=counts.getValue(out)-1
        }
    }
    if (longest>0) steps += AdvancedFrame("Longest valid window","Keep the first window of this length.",best)
    return AdvancedTrace(s,steps,"Longest uniform length with a budget of $k?",longest,
        if (longest==0) "Length 0" else "‘${s.slice(best)}’   •   length $longest",best=best)
}
