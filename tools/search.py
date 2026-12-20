"""Run from Home on the Pixel 5 test emulator after v0.8.0 upgrade."""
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

def scroll_chips_to_search():
    for _ in range(6):
        xml = shell("uiautomator", "dump", "/sdcard/forge.xml")
        if "dumped" not in xml:
            time.sleep(0.35)
            continue
        nodes = ET.fromstring(shell("cat", "/sdcard/forge.xml"))
        bounds_map = {}
        for node in nodes.iter("node"):
            label = node.get("text") or node.get("content-desc")
            if label in ("Basics", "Traversal", "Pointers", "Ranges", "Maps", "Search"):
                bounds_map[label] = tuple(map(int, re.findall(r"\d+", node.get("bounds"))))
        if "Search" in bounds_map and bounds_map["Search"][2] - bounds_map["Search"][0] >= 90:
            x, y, X, Y = bounds_map["Search"]
            shell("input", "tap", str((x + X) // 2), str((y + Y) // 2))
            print("Search", flush=True)
            return
        any_chip = next(iter(bounds_map.values()), None)
        if any_chip:
            cy = (any_chip[1] + any_chip[3]) // 2
            shell("input", "swipe", "920", str(cy), "80", str(cy), "350")
            time.sleep(0.45)
    raise AssertionError("Search chip not found")

find("Learn")
scroll_chips_to_search()
shot("search")

find("Zeroes")
scroll_find("out = [0, 40, 0, 0]")
shell("input", "swipe", "540", "900", "540", "1850", "350")
time.sleep(0.4)
find("Division")
scroll_find("ZeroDivisionError")
shell("input", "keyevent", "4")

find("Kadane")
scroll_find("Step", tap=True)
for _ in range(3):
    find("Step")
scroll_find("BEST RANGE   a[1:4]   =   6")
shell("input", "swipe", "540", "900", "540", "1850", "350")
time.sleep(0.4)
shot("kadane")
shell("input", "keyevent", "4")

find("All negative")
scroll_find("Step", tap=True)
find("Step")
find("Step")
scroll_find("BEST RANGE   a[1:2]   =   -2")
shell("input", "swipe", "540", "900", "540", "1850", "350")
time.sleep(0.4)
find("Bug: start at 0")
scroll_find("BEST RANGE   (EMPTY)")
shell("input", "keyevent", "4")

find("Sort key")
scroll_find("[1, -1, 2, -2, -4]")
shell("input", "keyevent", "4")

find("Binary search")
scroll_find("Step", tap=True)
scroll_find("Linear scan   6")
find("Binary search   2", False)
shot("binary-search")
shell("input", "keyevent", "4")

find("Bounds")
scroll_find("COUNT OF 3   =   4 − 1   =   3")
shell("input", "swipe", "540", "900", "540", "1850", "350")
time.sleep(0.4)
find("Upper (first >)")
scroll_find("COUNT OF 3   =   4 − 1   =   3")
shell("input", "keyevent", "4")

find("On answer")
scroll_find("Step", tap=True)
for _ in range(3):
    find("Step")
scroll_find("MINIMUM CAPACITY   5")
shot("binary-answer")
shell("input", "keyevent", "4")

find("Pick pass")
find("Kadane")
find("Next prompt")
find("MIXED DRILL   /   2 OF 8", False)
find("Close lesson")

find("Profile")
scroll_find("Bound Breaker")
shot("profile-v8")
find("Home")
find("1295 XP", False)
find("4 due", False)
find("1 of 60 lessons complete", False)
print("PASS", flush=True)
