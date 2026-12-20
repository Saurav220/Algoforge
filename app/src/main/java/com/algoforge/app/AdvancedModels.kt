package com.algoforge.app

import com.algoforge.app.AdvancedTopic.*

private val prefixPython = """
def prefix(s):
    pi = [0] * len(s)
    for i in range(1, len(s)):
        j = pi[i-1]
        while j and s[i] != s[j]:
            j = pi[j-1]
        if s[i] == s[j]:
            j += 1
        pi[i] = j
    return pi
""".trimIndent()

private val zPython = """
def z_values(s):
    n = len(s)
    z = [0] * n
    l = r = 0
    for i in range(1, n):
        if i < r:
            z[i] = min(r-i, z[i-l])
        while i + z[i] < n and (
            s[z[i]] == s[i+z[i]]
        ):
            z[i] += 1
        if i + z[i] > r:
            l, r = i, i + z[i]
    return z
""".trimIndent()

private val rollPython = """
def hashes(s, k):
    assert k > 0
    high = pow(3, k-1, 11)
    h = 0
    for i, c in enumerate(s):
        if i >= k:
            h -= ord(s[i-k]) * high
        h = (3*h + ord(c)) % 11
        if i >= k-1:
            yield h
""".trimIndent()

private fun model(
    topic: AdvancedTopic, title: String, cue: String, rule: String, trap: String,
    cost: String, python: String, check: String, options: List<String>, answer: String, why: String
) = MentalModel("model.${topic.id}", title, "Advanced Strings", cue, rule, trap,
    cost, python.trimIndent(), check, options, answer, why)

internal val advancedModels = listOf(
    model(BORDERS, "Borders and the prefix function",
        "Find the longest proper prefix that also ends at each index. Start by testing every shorter prefix, then reuse the last border.",
        "π[i] is a length. If a comparison fails at j, only a border of that prefix can survive.",
        "In aaaa the longest border has length 3. The prefix and suffix may overlap.",
        "O(n) time and space",prefixPython,
        "Which border length ends ababcab?",listOf("3","2","5"),"2",
        "The final ab matches the first ab. No longer proper prefix matches."),
    model(KMP, "KMP • Knuth–Morris–Pratt search",
        "Find all exact occurrences in a stream without restarting a scan at each position.",
        "The pattern is nonempty. j counts the prefix matched so far. Reuse its border on a mismatch or after a hit.",
        "Resetting j to zero after a hit misses the second aba in ababa.",
        "O(n + m) time, O(m) working space",prefixPython+"\n\n"+"""
def kmp(s, p):
    assert p
    pi = prefix(p)
    j = 0
    hits = []
    for i, c in enumerate(s):
        while j and c != p[j]:
            j = pi[j-1]
        if c == p[j]:
            j += 1
        if j == len(p):
            hits.append(i-j+1)
            j = pi[j-1]
    return hits
""".trimIndent(),
        "After matching abcab, which letters can carry over?",listOf("abc","cab","ab"),"ab",
        "Only ab is both a proper prefix and a suffix."),
    model(PERIOD, "Shortest repeating unit",
        "Test whether a whole string consists of two or more copies of a shorter block.",
        "For nonempty s, the candidate d is n − π[n−1]. Require d < n and n divisible by d.",
        "ababa has period 2 but ends with only half of the final ab.",
        "O(n) time and space",prefixPython+"\n\n"+"""
def repeat_width(s):
    n = len(s)
    if not n:
        return 0
    d = n - prefix(s)[-1]
    if d < n and n % d == 0:
        return d
    return 0
""".trimIndent(),
        "What is the shortest unit in xyzxyzxyz?",listOf("xyz","xy","xyzxyz"),"xyz",
        "Three whole copies of xyz tile the text."),
    model(Z, "Z-algorithm and the Z-box",
        "Measure how many prefix characters match at every starting position.",
        "Use Z[0] = 0. The known matching box [l, r) excludes r, so reuse at most r − i characters.",
        "In aaaa, Z[1] = 3 but Z[2] = 2. Copying 3 would run past the end.",
        "O(n) time and space",zPython,
        "What is Z[3] in abcabd?",listOf("3","0","2"),"2",
        "The suffix abd agrees with abc for a and b, then differs at d."),
    model(Z_MATCH, "Exact search with Z",
        "Look for a full prefix match at each text position in pattern + separator + text.",
        "The pattern is nonempty. Use a separator absent from both inputs. Subtract m + 1 to convert back to a text index.",
        "A hard-coded # can appear in a pattern. Use a distinct sentinel object instead.",
        "O(n + m) time and space",zPython+"\n\n"+"""
def z_search(s, p):
    assert p
    seq = list(p) + [object()] + list(s)
    z = z_values(seq)
    m = len(p)
    return [i-m-1 for i in range(m+1, len(z))
            if z[i] == m]
""".trimIndent(),
        "Pattern length 4, full match at combined index 8. Text index?",listOf("4","3","8"),"3",
        "The pattern and sentinel occupy five positions, so 8 − 5 = 3."),
    model(ROLL, "Rolling hash • fixed-width updates",
        "Compare many equal-width substrings. Reuse the previous polynomial value instead of rescanning every letter.",
        "For width k > 0, remove the leading ord value times 3^(k−1), shift left by multiplying by 3, then add the new value. Reduce modulo 11.",
        "ba and ad give the same small hash. A matching value alone does not establish equality.",
        "O(n + log k) time, O(1) working space",rollPython,
        "Which power weights the oldest character in a width-4 window?",listOf("3³","3⁴","3¹"),"3³",
        "The leading character moves left three places before the window is full."),
    model(RABIN, "Rabin–Karp • verify candidate matches",
        "Filter fixed-width windows by hash, then compare actual characters only for candidates.",
        "The pattern is nonempty. Report a position only after an exact comparison.",
        "Even identical input can be expensive. In a run of a characters every window of the right length may need verification.",
        "O(n + m + c·m) upper bound for c candidates, O(nm) worst case",rollPython+"\n\n"+"""
def rabin_karp(s, p):
    assert p
    k = len(p)
    goal = next(hashes(p, k))
    hits = []
    for i, h in enumerate(hashes(s, k)):
        if h == goal and s.startswith(p, i):
            hits.append(i)
    return hits
""".trimIndent(),
        "Two equal-width windows have different hashes with the same settings. What follows?",
        listOf("Compare both fully","They differ","They match"),"They differ",
        "Equal text always gives the same value under the same rule."),
    model(COVER, "Minimum window with multiplicities",
        "Find the shortest substring containing every required copy in any order.",
        "Keep the missing copy count. Grow until it reaches zero, then record and shrink until coverage breaks.",
        "AB cannot cover AAB. A set drops the second A and gives a false positive.",
        "Expected O(n + m) time, O(distinct target letters) space","""
from collections import Counter

def min_cover(s, p):
    if not p:
        return ''
    need = Counter(p)
    missing = len(p)
    l = 0
    best = None
    for r, c in enumerate(s):
        if c in need:
            missing -= need[c] > 0
            need[c] -= 1
        while missing == 0:
            if best is None or r-l < best[1]-best[0]:
                best = l, r
            out = s[l]
            if out in need:
                need[out] += 1
                missing += need[out] > 0
            l += 1
    if best is None:
        return ''
    return s[best[0]:best[1]+1]
""",
        "For source zzbaac and target aab, what is the shortest cover?",listOf("aac","ba","baa"),"baa",
        "Both copies of a and the only b must be included."),
    model(EXACT, "Count exactly K distinct letters",
        "Count substrings by position. Subtract the number with at most K−1 distinct characters from the number with at most K.",
        "Count nonempty substrings. At most K is monotone under shrinking. Exactly K is not.",
        "In aa, both single positions and the pair count for K = 1. A set of substring values would lose one.",
        "Expected O(n) time, O(K + 1) space","""
def at_most(s, k):
    if k < 0:
        return 0
    freq = {}
    l = total = 0
    for r, c in enumerate(s):
        freq[c] = freq.get(c, 0) + 1
        while len(freq) > k:
            out = s[l]
            freq[out] -= 1
            if not freq[out]:
                del freq[out]
            l += 1
        total += r - l + 1
    return total

def exactly(s, k):
    return at_most(s, k) - at_most(s, k-1)
""",
        "How many substrings of abb have exactly two distinct letters?",listOf("2","3","1"),"2",
        "ab and abb are the only substrings with both letters."),
    model(REPLACE, "Longest repeating character replacement",
        "Maximize the length that can be made uniform with at most K replacements.",
        "Use the current window's top frequency. Recount after each removal for a fixed alphabet.",
        "AAB with budget 1 is valid even though it has two distinct letters. Cost counts occurrences.",
        "O(n·σ) time, O(σ) space for alphabet size σ","""
from collections import Counter

def longest(s, k):
    assert k >= 0
    freq = Counter()
    l = best = 0
    for r, c in enumerate(s):
        freq[c] += 1
        while r-l+1 - max(freq.values()) > k:
            freq[s[l]] -= 1
            l += 1
        best = max(best, r-l+1)
    return best
""",
        "How many changes make ABBBA uniform?",listOf("1","2","3"),"2",
        "Keep the three B characters and change the two A characters.")
)

internal fun AdvancedTrace.predictions(): List<Int> {
    val alternatives = listOf(answer-1,answer+1,answer-2,answer+2).filter { it>=0 }
    val rng=kotlin.random.Random(tape.hashCode()+answer)
    return (alternatives.shuffled(rng).take(2)+answer).shuffled(rng)
}

internal fun pythonExample(topic:AdvancedTopic,input:AdvancedInput):String {
    fun literal(text:String) = "'" + text.replace("\\","\\\\").replace("'","\\'") + "'"
    val s=literal(input.text)
    val p=literal(input.pattern)
    val k=input.k
    val call = when (topic) {
        BORDERS -> "prefix($s)"
        KMP -> "kmp($s, $p)"
        PERIOD -> "repeat_width($s)"
        Z -> "z_values($s)"
        Z_MATCH -> "z_search($s, $p)"
        ROLL -> "list(hashes($s, $k))"
        RABIN -> "rabin_karp($s, $p)"
        COVER -> "repr(min_cover($s, $p))"
        EXACT -> "exactly($s, $k)"
        REPLACE -> "longest($s, $k)"
    }
    return advancedModels.first { it.id=="model.${topic.id}" }.template + "\n\nprint($call)"
}
