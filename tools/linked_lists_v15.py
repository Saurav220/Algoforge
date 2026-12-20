"""Exercise Advanced Linked Lists & Linked Lists Mastery on emulator-5554 only.

Refuses WSA. Submits test answers on the disposable development emulator profile.
"""
import json
import os
import sys
import time
from pathlib import Path

os.environ.setdefault("FORGE_EMULATOR", "emulator-5554")
sys.path.insert(0, str(Path(__file__).resolve().parent))
from advanced_strings import capture, find, home, shell, swipe, tree

CASES = json.loads(Path("app/build/linked-assessment-cases.json").read_text(encoding="utf-8"))


def adv_chapter():
    home()
    find("Learn")
    find("Linked Lists")
    find("Advanced")
    find("ADVANCED LABS", False)


def labs():
    adv_chapter()
    capture("linked-advanced-v15")
    for label, result, name in [
        ("Sublist reverse", "1 → 4 → 3 → 2 → 5", "sublist"),
        ("Reverse k-groups", "2 → 1 → 4 → 3 → 5", "kgroup"),
        ("Palindrome", "True", "palindrome"),
        ("Reorder list", "1 → 5 → 2 → 4 → 3", "reorder"),
        ("Partition", "1 → 2 → 2 → 4 → 3 → 5", "partition"),
        ("Odd-even", "1 → 3 → 5 → 2 → 4", "oddeven"),
        ("Add digits", "7 → 0 → 8", "add"),
        ("Rotate right", "4 → 5 → 1 → 2 → 3", "rotate"),
        ("Merge sort", "-1 → 0 → 3 → 4 → 4", "sort"),
        ("LRU cache", "3 → 1 • evicted 1", "lru"),
    ]:
        find(label, scroll=2)
        if name == "sublist":
            find("Step")
            find("Step")
            find("Step")
            find("Your turn", scroll=1)
            capture("adv-link-predict")
            find("Show step", scroll=1)
        if name == "lru":
            capture("adv-link-lru")
            find("Finish", scroll=1)
            find(result, False, 2)
            find("Show Python", scroll=2)
            find("Copy code", scroll=1)
            find("Copied ✓", False, 1)
        else:
            find("Finish", scroll=1)
            find(result, False, 2)
        if name == "partition":
            capture("adv-link-partition")
        shell("input", "keyevent", "4")
        time.sleep(0.5)
    find("Spot the pattern   •   5 questions", scroll=3)
    for i in range(5):
        find("A")
        find("Next prompt" if i < 4 else "See results", scroll=1)
    find("Another five", scroll=3)
    find("QUESTION 1 OF 5", False)
    find("Close drill")
    print("LABS PASS", flush=True)


def weaver():
    home()
    find("Arena")
    find("Challenge Weaver", scroll=1)
    capture("weaver-v15")
    # Intentional miss on stage 0
    find("merge sort", scroll=1)
    find("TRY AGAIN • NO PROGRESS LOST", False, 1)
    find("Practise this skill", scroll=1)
    find("Go to question", scroll=1)
    home()
    find("Arena")
    find("Challenge Weaver", scroll=1)
    # Solve stage 0..1 (MC)
    find("head-insertion", scroll=1)
    find("high.next = None", scroll=1)
    # Force restart after stage 2 to confirm persistence
    home()
    find("Arena")
    find("Resume Weaver", scroll=1)
    find("2", scroll=1)
    # Stage 3 typed: carry
    find("Your answer", scroll=1)
    shell("input", "text", "carry")
    time.sleep(0.4)
    shell("input", "keyevent", "4")
    find("Submit", scroll=1)
    # Stage 4 typed: 2
    find("Your answer", scroll=1)
    shell("input", "text", "2")
    time.sleep(0.4)
    shell("input", "keyevent", "4")
    find("Submit", scroll=1)
    find("Weaver defeated", False, 2)
    capture("weaver-victory-v15")
    find("2635 XP", False, 1)
    find("Rematch", scroll=1)
    find("Back to Arena", scroll=1) if False else None
    print("WEAVER PASS", flush=True)


def submit_case(case, last, miss):
    mode, _, _, _, _, _, solution, index, *choices = case
    if choices:
        position = (int(index) + int(miss)) % len(choices)
        find("ABC"[position], scroll=2)
    else:
        find("Your answer" if mode == "RETENTION" else "Python expression", scroll=2)
        time.sleep(0.5)
        value = "wrong" if miss else solution
        safe = value.replace(" ", "%s")
        shell("input", "text", safe)
        time.sleep(0.4)
        shell("input", "keyevent", "4")
        time.sleep(0.3)
    find("Submit round" if last else "Next question", scroll=2)


def mastery():
    home()
    find("Arena")
    find("Linked Lists Mastery")
    capture("linked-mastery-hub-v15")
    find("Start mixed exam")
    batch = [q for q in CASES if q[0] == "MIXED" and int(q[1]) == 0]
    for i, case in enumerate(batch):
        if i == 0:
            find("NO HINTS", False)
            capture("linked-exam-start-v15")
        if i == 1:
            find("QUESTION 2 OF 10", False)
            home()
            find("Arena")
            find("Linked Lists Mastery")
            find("Resume at 2 of 10")
            find("QUESTION 2 OF 10", False)
        miss = i == 0 and bool(case[9:])
        submit_case(case, i == len(batch) - 1, miss)
    find("9 / 10" if bool(batch[0][9:]) else "10 / 10", False, 1)
    capture("linked-exam-result-v15")
    if bool(batch[0][9:]):
        find("Practise this pattern", scroll=3)
        find("Targeted practice", False)
        shell("input", "keyevent", "4")
        time.sleep(0.5)
    find("Back to Linked Lists Mastery", scroll=2)
    find("LOCKED", False, 2)
    capture("linked-mastery-countdown-v15")
    # 3 perfect recognition rounds
    for n in range(3):
        find("Start recognition" if n == 0 else "New recognition round", scroll=2)
        r_batch = [q for q in CASES if q[0] == "PATTERNS" and int(q[1]) == n]
        for i, case in enumerate(r_batch):
            submit_case(case, i == len(r_batch) - 1, False)
        find("5 / 5", False, 1)
        find("Back to Linked Lists Mastery", scroll=2)
    find("Review last mixed exam", scroll=2)
    find("9 / 10" if bool(batch[0][9:]) else "10 / 10", False, 1)
    find("Back to Linked Lists Mastery", scroll=2)
    # Verify Profile shows Linked Lists Mastery stars
    home()
    find("Profile")
    swipe(True)
    swipe(True)
    capture("profile-v15")
    print("MASTERY PASS", flush=True)


if __name__ == "__main__":
    mode = sys.argv[1] if len(sys.argv) > 1 else "--labs"
    if mode == "--labs":
        labs()
    elif mode == "--weaver":
        weaver()
    elif mode == "--mastery":
        mastery()
    else:
        raise ValueError(mode)
