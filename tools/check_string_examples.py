"""Check AlgoForge's bundled Advanced Strings Python, after testDebugUnitTest.

These are generated from the built-in examples by AdvancedStringsTest.
This development-only script runs them in local Python. It never runs on Android.
"""
from pathlib import Path
import io, contextlib, itertools
from collections import Counter
import ast

# Validate the actual example code produced by this build.
folder=Path("app/build/advanced-examples")
names=["BORDERS","PERIOD","KMP","Z","Z_MATCH","ROLL","RABIN","REPLACE","EXACT","COVER"]
functions={}
for name in names:
    for i in range(3):
        f=folder/f"{name}{i}.py"
        scope={}
        out=io.StringIO()
        with contextlib.redirect_stdout(out):
            exec(compile(f.read_text(encoding="utf8"),str(f),"exec"),scope)
        assert out.getvalue().strip(), f
        assert ast.literal_eval(out.getvalue().strip()) == ast.literal_eval(
            f.with_suffix(".expected").read_text(encoding="utf8")
        ), f
        if not i: print(name,out.getvalue().strip())
        functions.update({k:v for k,v in scope.items() if callable(v)})
def words(n):
    for length in range(n+1):
        for tup in itertools.product("ab",repeat=length):
            yield "".join(tup)
checks=0
for s in list(words(7))+["abcabcab","baad"," ## ## ", "AaaAAa","a'\\b","cAbAB!!a","aaaaaaa","Aa#Aa#"]:
    n=len(s)
    prefixes=[s[:i+1] for i in range(n)]
    border=[max(j for j in range(len(p)) if p[:j]==p[len(p)-j:]) for p in prefixes]
    z=[max(j for j in range(n-i+1) if s[:j]==s[i:i+j]) if i else 0 for i in range(n)]
    small=next((j for j in range(1,n) if s[:j]*(n//j)==s),0)
    assert functions["prefix"](s)==border
    assert functions["z_values"](s)==z
    assert functions["repeat_width"](s)==small
    checks+=3
    parts=[s[i:j] for i in range(n) for j in range(i+1,n+1)]
    for p in list(words(3))[1:]+["#","AA","ad","a'"," ", "AB!","Ab"]:
        hits=[i for i in range(n) if s.startswith(p,i)]
        for fn in ("kmp","z_search","rabin_karp"):
            assert functions[fn](s,p)==hits,(fn,s,p,hits)
        best=min((w for w in parts if not (Counter(p)-Counter(w))),key=len,default="")
        assert functions["min_cover"](s,p)==best
        checks+=4
    for k in range(6):
        assert functions["exactly"](s,k)==sum(len(set(w))==k for w in parts)
        assert functions["longest"](s,k)==max((len(w) for w in parts if len(w)-max(Counter(w).values())<=k),default=0)
        checks+=2
        if k:
            direct=[sum(ord(c)*3**(k-j-1) for j,c in enumerate(s[i:i+k]))%11 for i in range(n-k+1)]
            assert list(functions["hashes"](s,k))==direct
            checks+=1
print("PASS: 30 displayed examples and",checks,"direct comparisons")
