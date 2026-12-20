"""From the project root, run on an onboarded development emulator only.

Default starts with no previous Strings assessments. Use --retention on a
profile where the seven-day check has naturally unlocked and has no attempts.
The script submits test answers and never changes the device's clock.
"""
import json
import sys
import time
from pathlib import Path

from advanced_strings import capture, find, home, shell, tree


CASES = json.loads(Path("app/build/string-assessment-cases.json").read_text(encoding="utf-8"))


def enter():
    home()
    find("Arena")
    find("Strings Mastery")


def submit(case, last, miss):
    mode, _, _, _, _, solution, index, *choices = case
    if choices:
        position = (int(index) + int(miss)) % len(choices)
        find("ABC"[position], scroll=1)
    else:
        find("Your answer" if mode == "RETENTION" else "Python expression", scroll=1)
        time.sleep(.6)
        # Only the built-in first-round expressions and short integers.
        value = "99" if miss else solution
        if value not in ("s[::-1]", "pi[j-1]") and not value.isdecimal():
            raise ValueError("Unexpected typed task for this fixture")
        shell("input","text","'" + value + "'")
        time.sleep(.5)
        shell("input","keyevent","4")
        time.sleep(.4)
    find("Submit round" if last else "Next question", scroll=1)


def take(mode, run, miss=()):
    batch = [q for q in CASES if q[0] == mode and int(q[1]) == run]
    assert len(batch) == (10 if mode == "MIXED" else 5)
    for i, case in enumerate(batch):
        if i == 0:
            find("NO HINTS", False)
            capture(mode.lower() + "-start")
        if i == 1 and mode == "MIXED":
            find("QUESTION 2 OF 10",False)
            enter()
            find("Resume at 2 of 10")
            find("QUESTION 2 OF 10",False)
        submit(case, i == len(batch)-1, i in miss)
    find(f"{len(batch)-len(miss)} / {len(batch)}",False)
    capture(mode.lower() + "-result")


def initial():
    enter()
    find("Start mixed exam")
    take("MIXED", 0, {2})
    find("Practise this pattern", scroll=3)
    find("Targeted practice", False)
    shell("input","keyevent","4")
    find("Back to Strings Mastery")
    find("Retention check",False,2)
    assert any((n.get("text") or "").startswith("Time left") for n in tree())
    for n in range(3):
        find("Start recognition" if n==0 else "New recognition round",scroll=-2 if n==0 else 2)
        take("PATTERNS",n)
        find("Back to Strings Mastery")
    find("Review last mixed exam")
    find("9 / 10",False)


def retention():
    enter()
    find("Start retention check")
    take("RETENTION",0,{1,4})
    find("Back to Strings Mastery")
    find("Retry retention check")
    take("RETENTION",1,{4})
    enter()
    find("CLEARED",False,3)


if __name__ == "__main__":
    if "--retention" in sys.argv:
        retention()
    else:
        initial()
    print("PASS", flush=True)
