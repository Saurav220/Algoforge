"""Run from Home on the Pixel 5 test emulator after v0.9.0 upgrade."""
import os, re, subprocess, xml.etree.ElementTree as ET
from smoke import adb, find, shell, time

serial = os.getenv("FORGE_EMULATOR", "emulator-5554")
def shot(name):
    time.sleep(0.5)
    shell("screencap", "-p", "/sdcard/forge_shot.png")
    subprocess.check_call([adb, "-s", serial, "pull", "/sdcard/forge_shot.png", f"docs/screenshots/{name}.png"])
    print(f"SAVED {name}.png", flush=True)

def scroll_find(label, tap=False, swipes=4):
    for attempt in range(swipes + 1):
        try:
            find(label, tap)
            return
        except AssertionError:
            if attempt == swipes:
                raise
            shell("input", "swipe", "540", "1750", "540", "1100", "350")
            time.sleep(0.4)

def scroll_chips_to_patterns():
    for _ in range(7):
        xml = shell("uiautomator", "dump", "/sdcard/forge.xml")
        if "dumped" not in xml:
            time.sleep(0.35)
            continue
        nodes = ET.fromstring(shell("cat", "/sdcard/forge.xml"))
        bounds_map = {}
        for node in nodes.iter("node"):
            label = node.get("text") or node.get("content-desc")
            if label in ("Basics", "Traversal", "Pointers", "Ranges", "Maps", "Search", "Patterns"):
                bounds_map[label] = tuple(map(int, re.findall(r"\d+", node.get("bounds"))))
        if "Patterns" in bounds_map and bounds_map["Patterns"][2] - bounds_map["Patterns"][0] >= 100:
            x, y, X, Y = bounds_map["Patterns"]
            shell("input", "tap", str((x + X) // 2), str((y + Y) // 2))
            print("Patterns", flush=True)
            return
        any_chip = next(iter(bounds_map.values()), None)
        if any_chip:
            cy = (any_chip[1] + any_chip[3]) // 2
            shell("input", "swipe", "940", str(cy), "60", str(cy), "350")
            time.sleep(0.45)
    raise AssertionError("Patterns chip not found")

def step_to_end(max_steps=12):
    scroll_find("Step", tap=True)
    for _ in range(max_steps - 1):
        xml = shell("uiautomator", "dump", "/sdcard/forge.xml")
        if "dumped" not in xml:
            continue
        nodes = ET.fromstring(shell("cat", "/sdcard/forge.xml"))
        if any((n.get("text") or "") == "Replay" for n in nodes.iter("node")):
            return
        for node in reversed(list(nodes.iter("node"))):
            if (node.get("text") or "") == "Step" and node.get("enabled") != "false":
                x, y, X, Y = map(int, re.findall(r"\d+", node.get("bounds")))
                shell("input", "tap", str((x + X) // 2), str((y + Y) // 2))
                print("Step", flush=True)
                time.sleep(0.25)
                break

find("Learn")
scroll_chips_to_patterns()
shot("patterns")

find("Dutch flag")
step_to_end(10)
scroll_find("row = [0, 0, 1, 1, 2, 2]")
shell("input", "swipe", "540", "900", "540", "1850", "350")
time.sleep(0.35)
shot("dutch-flag")
shell("input", "keyevent", "4")

find("Missing #")
scroll_find("MISSING   5   /   DUPLICATE   3")
shell("input", "keyevent", "4")

find("Merge")
step_to_end(5)
scroll_find("MERGED   [[1, 6], [8, 12]]")
shot("intervals")
shell("input", "keyevent", "4")

find("Greedy end")
scroll_find("KEPT   3")
shell("input", "swipe", "540", "900", "540", "1850", "350")
time.sleep(0.35)
find("Bug: sort by start")
scroll_find("KEPT   1")
shell("input", "keyevent", "4")

find("Diff array")
step_to_end(6)
scroll_find("FINAL   [-1, 1, 4, 5, 3]")
shot("diff-array")
shell("input", "keyevent", "4")

find("Spiral / 90°")
step_to_end(10)
scroll_find("ORDER   [1, 2, 3, 6, 9, 8, 7, 4, 5]")
shell("input", "swipe", "540", "900", "540", "1850", "350")
time.sleep(0.35)
find("Rotate 90° CW")
step_to_end(4)
scroll_find("[[7, 4, 1], [8, 5, 2], [9, 6, 3]]")
shot("matrix")
shell("input", "keyevent", "4")

find("XOR / vote")
step_to_end(6)
scroll_find("ACC   4   (0b0100)")
shell("input", "swipe", "540", "900", "540", "1850", "350")
time.sleep(0.35)
find("Majority vote")
step_to_end(6)
scroll_find("CANDIDATE   2   /   VOTES   1")
shell("input", "keyevent", "4")

find("Pick pattern")
find("Diff array")
find("Next prompt")
find("MIXED DRILL   /   2 OF 8", False)
find("Close lesson")

find("Profile")
scroll_find("Matrix Sovereign")
shot("profile-v9")
find("Home")
find("1545 XP", False)
find("4 due", False)
find("1 of 70 lessons complete", False)
print("PASS", flush=True)
