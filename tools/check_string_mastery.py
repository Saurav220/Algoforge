"""Verify 100 generated sets per mode against Python reference answers.

Run from the project root after :app:testDebugUnitTest. The input is the
development fixture written by StringsMasteryTest, never a learner's answers.
"""
from collections import Counter
from itertools import groupby
from pathlib import Path
import ast
import json
import re

CASES = Path("app/build/string-assessment-cases.json")


def pieces(s):
    return [s[i:j] for i in range(len(s)) for j in range(i + 1, len(s) + 1)]


def longest_distinct(s):
    return max(len(w) for w in pieces(s) if len(w) == len(set(w)))


def cover(s, required):
    return min((len(w) for w in pieces(s) if not Counter(required) - Counter(w)), default=0)


def border(s):
    return max(i for i in range(len(s)) if s[:i] == s[len(s)-i:])


def repeated(s):
    return next((i for i in range(1, len(s)) if s[:i] * (len(s)//i) == s), 0)


def first_unique(s):
    return next(i for i,c in enumerate(s) if s.count(c) == 1)


def order(s, t):
    letters = iter(s)
    return all(c in letters for c in t)


def first_valid(options, predicate):
    valid = [option for option in options if predicate(option)]
    assert len(valid) == 1, valid
    return valid[0]


def fragment(skill, answer):
    # Parse the authored expression as Python. Compare with an independent
    # expected syntax tree, without executing source text or user input.
    expected = {
        "slice": "s[:: -1]", "subseq": "t[j]", "mirror": "len(s) - 1",
        "counts": "freq.get(c, 0)", "runs": "r - l + 1", "unique": "last[c] + 1",
        "kmp": "pi[j - 1]", "zmatch": "i - m - 1", "rolling": "k - 1",
        "period": "n - border", "replace": "width - peak", "exact": "wide - narrow",
    }
    def tree(s):
        return ast.dump(ast.parse(s, mode="eval"))
    assert tree(expected[skill]) == tree(answer), (skill, answer)
    return expected[skill].replace(" ", "")


def mixed(skill, code, words, nums, choices):
    s = words[0] if words else ""
    if skill == "slice":
        return s[-2:0:-1]
    if skill == "build":
        return ".".join(s)
    if skill == "clean":
        return "".join(c.lower() for c in s if c.isalnum())
    if skill == "counts":
        return first_unique(s)
    if skill == "mirror":
        return next(i for i, c in enumerate(s) if c != s[-1-i])
    if skill == "anagram":
        return first_valid(choices, lambda w: sorted(w) == sorted(s))
    if skill == "subseq":
        return first_valid(choices, lambda w: order(s, w))
    if skill == "unique":
        return longest_distinct(s)
    if skill == "matches":
        return sum(sorted(w) == sorted(words[1]) for w in pieces(s))
    if skill == "runs":
        return "".join(key + str(len(list(g))) for key, g in groupby(s))
    if skill == "borders":
        return border(s)
    if skill == "kmp":
        return sum(w == words[1] for w in pieces(s))
    if skill == "period":
        return repeated(s)
    if skill == "zbox":
        suffix = s[int(code.split("i = ")[1]):]
        return max(i for i in range(len(suffix)+1) if s.startswith(suffix[:i]))
    if skill == "zmatch":
        return nums[-1] - len(s) - 1
    if skill == "rolling":
        return nums[0] - 1
    if skill == "rabin":
        fingerprint = lambda w: (ord(w[0])*3 + ord(w[1])) % 11
        assert fingerprint(s) == fingerprint(words[1])
        assert not s.startswith(words[1])
        return "s.startswith(p, i)"
    if skill == "cover":
        return cover(s, "AAB")
    if skill == "exact":
        return sum(len(set(w)) == 2 for w in pieces(s))
    if skill == "replace":
        return max(len(w) for w in pieces(s) if len(w)-max(Counter(w).values()) <= 1)
    raise AssertionError(skill)


def recognition(skill, words, nums):
    s = words[0] if words else ""
    if skill == "slice":
        return s[::-2]
    if skill == "counts":
        return first_unique(s)
    if skill == "mirror":
        return len(s)//2
    if skill == "unique":
        return max(nums[0], nums[1]+1)
    if skill == "borders":
        return border(s)
    if skill == "zbox":
        return min(nums[0]-nums[1], nums[2])
    if skill == "rolling":
        return (nums[0]*nums[2]+nums[3]) % nums[1]
    if skill == "exact":
        return nums[-1]-nums[0]
    return {
        "build": "List and join", "clean": "Normalize both inputs",
        "anagram": "tuple(sorted(code))", "subseq": "One forward scan, two indices",
        "matches": "Fixed-width frequencies", "runs": "Consecutive equal readings",
        "kmp": "KMP", "period": "d < n and n % d == 0", "zmatch": "Text starts with Z[i] == m",
        "rabin": "Rabin–Karp with verification", "cover": "Shrink while fully covered",
        "replace": "Width minus highest frequency",
    }[skill]


def retention(skill, words, choices):
    s = words[0]
    if skill == "clean":
        cleaned = "".join(c.lower() for c in s if c.isalnum())
        return cleaned == cleaned[::-1]
    if skill == "anagram":
        return first_valid(choices, lambda w: Counter(w)==Counter(s))
    if skill == "borders":
        return 2*len(s) - border(s)
    if skill == "counts":
        return min(len(s)-s.count(c) for c in s)
    if skill == "cover":
        return cover(s, "ABC")
    if skill == "kmp":
        joined = "".join(words)
        return sum(joined.startswith("aba",i) and i+3>len(s) for i in range(len(s)))
    if skill == "period":
        return "Accept three copies" if words[1] == s*3 else "Reject a partial copy"
    if skill == "subseq":
        return "Yes" if order(s, "aac") else "No"
    if skill == "unique":
        return longest_distinct(s)
    if skill == "exact":
        return sum(set(w) == {"a","b"} for w in pieces(s))
    raise AssertionError(skill)


def main():
    counts=Counter()
    for mode,run,skill,code,prompt,answer,index,*choices in json.loads(CASES.read_text(encoding="utf-8")):
        words=re.findall(r"'([^']*)'",code)
        nums=[int(n) for n in re.findall(r"\d+",code)]
        if choices:
            assert choices[int(index)] == answer
        if mode=="MIXED":
            result = mixed(skill, code, words, nums, choices) if choices else fragment(skill, answer)
        elif mode=="PATTERNS":
            result = recognition(skill, words, nums)
        else:
            result = retention(skill, words, choices)
        assert str(result)==answer,(mode,run,skill,code,result,answer)
        counts[mode]+=1
    assert counts=={"MIXED":1000,"PATTERNS":500,"RETENTION":500}
    print("Verified",sum(counts.values()),"assessment answers",dict(counts))


if __name__=="__main__":
    main()
