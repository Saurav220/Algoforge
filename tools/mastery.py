"""Run from Home on a test emulator with 1545 XP and six previous victories."""
import os, re, subprocess, xml.etree.ElementTree as ET
from smoke import adb, find, shell, time

serial = os.getenv("FORGE_EMULATOR", "emulator-5554")
def shot(name):
    time.sleep(0.5)
    shell("screencap", "-p", "/sdcard/forge_shot.png")
    subprocess.check_call([adb, "-s", serial, "pull", "/sdcard/forge_shot.png", f"docs/screenshots/{name}.png"])
    print(f"SAVED {name}.png", flush=True)

def scroll_find(label, tap=False, swipes=5):
    for attempt in range(swipes + 1):
        try:
            find(label, tap)
            return
        except AssertionError:
            if attempt == swipes:
                raise
            shell("input", "swipe", "540", "1750", "540", "1100", "350")
            time.sleep(0.4)

def check_contains(substring):
    for _ in range(6):
        xml = shell("uiautomator", "dump", "/sdcard/forge.xml")
        if "dumped" in xml:
            nodes = ET.fromstring(shell("cat", "/sdcard/forge.xml"))
            for node in nodes.iter("node"):
                txt = node.get("text") or node.get("content-desc") or ""
                if substring in txt:
                    print(f"FOUND: {substring}", flush=True)
                    return
        time.sleep(0.35)
    raise AssertionError(f"Substring not found: {substring}")

find("1545 XP", False)
find("4 due", False)
find("1 of 90 lessons complete", False)
scroll_find("Arrays Mastery   0 / 5", swipes=2)

find("Library")
find("Mental models")
find("Search patterns, traps or cues")
shell("input", "text", "kadane")
time.sleep(0.5)
shell("input", "keyevent", "4")
find("Kadane's algorithm")
scroll_find("0", tap=True, swipes=4)
shell("input", "swipe", "540", "900", "540", "1850", "350")
time.sleep(0.4)
check_contains("VERIFIED")
shot("mental-models")

find("Arena")
find("Arrays Mastery")
shot("mastery-hub")
find("Start mastery exam")
find("MASTERY EXAM   /   1 OF 10", False)
shot("mastery-exam")

mc_answers = [
    "9",
    "-5",
    "Right endpoint",
    "P[4] - P[1]",
    "Negative values break monotonic shrinking",
    "40",
    "[1, 6]",
    "Difference array + prefix sum",
]
for ans in mc_answers:
    scroll_find(ans, tap=True, swipes=2)

for typed_ans in ("6", "3"):
    find("Your answer")
    shell("input", "text", typed_ans)
    time.sleep(0.5)
    shell("input", "keyevent", "4")
    find("Submit")

find("10 / 10   (100%)", False)
find("EXAM PASSED", False)
shot("exam-result")
find("Back to Arena")
find("Arrays Mastery")
check_contains("Unlocks in")
scroll_find("MASTERY STARS   /   2 OF 5", swipes=3)
shot("mastery-stars")

find("Profile")
find("ARRAYS   /   2 OF 5 STARS", False)
check_contains("10/10 (100%)")
shot("profile-v10")

find("Home")
find("1545 XP", False)
find("4 due", False)
find("1 of 90 lessons complete", False)
scroll_find("Arrays Mastery   2 / 5", swipes=2)
print("PASS", flush=True)
