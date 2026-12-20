"""Run from Home on the Pixel 5 test emulator after v0.7.0 upgrade."""
import os, re, subprocess, xml.etree.ElementTree as ET
from smoke import adb, find, shell, time

serial = os.getenv("FORGE_EMULATOR", "emulator-5554")
def shot(name):
    time.sleep(0.5)
    shell("screencap", "-p", "/sdcard/forge_shot.png")
    subprocess.check_call([adb, "-s", serial, "pull", "/sdcard/forge_shot.png", f"docs/screenshots/{name}.png"])
    print(f"SAVED {name}.png", flush=True)

def scroll_find(label, tap=False, swipes=3):
    for attempt in range(swipes + 1):
        try:
            find(label, tap)
            return
        except AssertionError:
            if attempt == swipes:
                raise
            shell("input", "swipe", "540", "1750", "540", "1100", "350")
            time.sleep(0.4)

def scroll_chips_to_maps():
    for _ in range(4):
        xml = shell("uiautomator", "dump", "/sdcard/forge.xml")
        if "dumped" not in xml:
            time.sleep(0.35)
            continue
        nodes = ET.fromstring(shell("cat", "/sdcard/forge.xml"))
        bounds_map = {}
        for node in nodes.iter("node"):
            label = node.get("text") or node.get("content-desc")
            if label in ("Ranges", "Maps"):
                bounds_map[label] = tuple(map(int, re.findall(r"\d+", node.get("bounds"))))
        if "Ranges" in bounds_map:
            x, y, X, Y = bounds_map["Ranges"]
            cy = (y + Y) // 2
            if "Maps" not in bounds_map or bounds_map["Maps"][2] - bounds_map["Maps"][0] < 70:
                shell("input", "swipe", str(max(X, 900)), str(cy), "80", str(cy), "350")
                time.sleep(0.5)
                continue
        if "Maps" in bounds_map:
            x, y, X, Y = bounds_map["Maps"]
            shell("input", "tap", str((x + X) // 2), str((y + Y) // 2))
            print("Maps", flush=True)
            return
    raise AssertionError("Maps chip not found")

find("Learn")
scroll_chips_to_maps()
shot("maps")

find("Two sum")
find("Step")
find("Step")
find("Need 7 for 2. Found at index 1. Return (1, 2).", False)
scroll_find("Brute force   4")
find("Hash map   3", False)
shot("twosum")
shell("input", "keyevent", "4")

find("Grow window")
for _ in range(5):
    find("Step")
find("LIMIT   5   /   SUM   5   /   BEST   3", False)
find("Close lesson")

find("Window trap")
scroll_find("Prefix sum + map   •   1 match", swipes=3)
shell("input", "swipe", "540", "1750", "540", "1300", "350")
time.sleep(0.4)
find("Naive window   •   0 matches", False)
find("Prefix sum + map   •   1 match", False)
shot("window-trap")
shell("input", "keyevent", "4")

find("Zero seed")
scroll_find("Step", tap=True, swipes=3)
for _ in range(3):
    find("Step")
scroll_find("TARGET k = 5   /   MATCHES   2")
# Swipe back up to reach the seed toggle chip
shell("input", "swipe", "540", "900", "540", "1850", "350")
time.sleep(0.4)
find("No seed {}")
scroll_find("Step", tap=True, swipes=3)
for _ in range(3):
    find("Step")
find("TARGET k = 5   /   MATCHES   1", False)
shell("input", "keyevent", "4")

find("Sum = k")
scroll_find("Step", tap=True, swipes=3)
for _ in range(3):
    find("Step")
find("TARGET k = 2   /   MATCHES   3", False)
shot("prefix-hash")
shell("input", "keyevent", "4")

find("Pick tool")
find("Hash map")
find("Next prompt")
find("MIXED DRILL   /   2 OF 9", False)
find("Close lesson")

find("Profile")
shot("profile-v7")
find("Home")
find("1045 XP", False)
find("4 due", False)
find("1 of 50 lessons complete", False)
print("PASS", flush=True)
