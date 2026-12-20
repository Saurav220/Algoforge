"""Exercise Linked Lists on the onboarded development emulator only.

Run --battle on a profile with no Hydra victories, --lesson on one that has
not started Nodes. Both modes change test progress. No WSA input is sent.
"""
import re
import sys
from advanced_strings import capture, find, home, shell, tap, time, tree


def chapter():
    home()
    find("Learn")
    find("Linked Lists")
    find("POINTER LABS", False)


def labs():
    chapter()
    capture("linked-lists")
    for label, result, name in [
        ("Node identity", "Node C   •   value 4", "identity"),
        ("First match", "Node B   •   value 8", "search"),
        ("Insert", "2 → 4 → 6 → 8", "insert"),
        ("Delete", "6 → 2 → 7", "delete"),
        ("Reverse", "9 → 1 → 7 → 3", "reverse"),
        ("Middle", "Node C   •   value 6", "middle"),
        ("Nth from end", "3 → 1 → 5", "nth"),
        ("Cycle entry", "Node B   •   value 7", "cycle"),
        ("Merge sorted", "1 → 2 → 4 → 4 → 7", "merge"),
        ("Intersection", "Node B   •   value 6", "intersection"),
    ]:
        find(label, scroll=1)
        if name == "reverse":
            find("Step")
            find("Your turn")
            capture("linked-predict")
            find("A", scroll=1)
            find("Try again", False, 1)
            find("None", scroll=1)
            find("Correct", False, 1)
            capture("linked-flip")
            find("Back", scroll=-1)
            find("Step")
        if name in ("cycle", "merge", "intersection"):
            capture("linked-" + name)
        find("Finish", scroll=1)
        find(result, False, 2)
        if name == "cycle":
            find("Tricky case", scroll=-2)
            find("Finish", scroll=1)
            find("Node A   •   value 7", False, 1)
            find("Show Python", scroll=2)
            find("Copy code", scroll=1)
            find("Copied ✓", False, 1)
        shell("input", "keyevent", "4")
        time.sleep(.5)
    find("Spot the pattern   •   5 questions", scroll=2)
    for i in range(5):
        find("A")
        find("Next prompt" if i < 4 else "See results", scroll=1)
    capture("linked-drill")
    find("Another five", scroll=3)
    find("QUESTION 1 OF 5", False)
    find("Close drill")


def editor():
    chapter()
    find("Reverse")
    find("Play")
    find("Pause")
    find("Play", False)
    find("Edit nodes")
    field = next(n for n in tree() if n.get("class") == "android.widget.EditText")
    tap(field)
    shell("input", "keyevent", "KEYCODE_MOVE_END")
    shell("input", "keycombination", "KEYCODE_CTRL_LEFT", "KEYCODE_A")
    shell("input", "text", "9,-3,9,2,7,1")
    time.sleep(.6)
    shell("input", "keyevent", "4")
    find("Trace list", scroll=1)
    find("Finish", scroll=1)
    find("1 → 7 → 2 → 9 → -3 → 9", False, 2)
    capture("linked-custom")
    find("Replay", scroll=1)
    find("STEP 1 / 20", False, -2)
    find("Close lesson", scroll=-2)
    find("Cycle entry")
    find("Edit nodes")
    find("None")
    find("Trace list")
    find("Finish", scroll=1)
    find("fast reached an end. No cycle is reachable.", False, 1)


def count_xp():
    return next(int(n.get("text").split()[0]) for n in tree()
                if re.fullmatch(r"\d+ XP", n.get("text") or ""))


def reference():
    home()
    start = count_xp()
    find("Library")
    find("Mental models")
    find("Search patterns, traps or cues")
    shell("input", "text", "floyd")
    time.sleep(.8)
    shell("input", "keyevent", "4")
    find("Floyd’s cycle entry")
    capture("linked-model")
    find("After one round", scroll=6)
    find("Verified • After one round", False, 2)
    home()
    assert count_xp() == start
    find("Profile")
    find("Verified models", False, 4)
    find("Chain Hydra", False, 2)
    capture("linked-profile")
    find("Practise Linked Lists", scroll=2)
    find("POINTER LABS", False)


def battle():
    home()
    start = count_xp()
    find("Arena")
    find("Challenge Hydra")
    capture("hydra")
    find("True")
    find("Practise this skill", scroll=1)
    find("Nodes, links and identity", False)
    find("Close lesson")
    find("Challenge Hydra")
    find("True")
    find("Retry stage", scroll=1)
    find("False")
    find("new.next = prev.next")
    find("slow is fast", False)
    home()
    find("Arena")
    find("Resume Hydra")
    find("slow is fast")
    for answer in ("nxt", "4"):
        find("Your answer")
        shell("input", "text", answer)
        time.sleep(.65)
        shell("input", "keyevent", "4")
        find("Submit", scroll=1)
    find("Hydra defeated", False)
    capture("hydra-win")
    find("Rematch")
    find("Leave battle")
    find("Home")
    find(f"{start+250} XP", False)


def lesson():
    home()
    start = count_xp()
    chapter()
    find("Nodes, links and identity", scroll=5)
    find("4")
    find("Try again", scroll=2)
    find("9", scroll=-1)
    find("Continue", scroll=2)
    find("False", False)
    home()
    find("Resume lesson")
    for answer in ("False", "A only", "i"):
        find(answer, scroll=1)
        find("Continue", scroll=1)
    find("Lesson complete", False)
    find("Back home")
    find(f"{start+45} XP", False)
    find("Search without losing the head", False)
    capture("linked-home")


if __name__ == "__main__":
    if "--battle" in sys.argv:
        battle()
    elif "--lesson" in sys.argv:
        lesson()
    elif "--editor" in sys.argv:
        editor()
    elif "--reference" in sys.argv:
        reference()
    else:
        labs()
    print("PASS", flush=True)
