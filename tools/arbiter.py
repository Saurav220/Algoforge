"""Run from Home on a test emulator with 795 XP and three previous victories."""
import os, subprocess
from smoke import adb, find, shell, launch, time

serial = os.getenv("FORGE_EMULATOR", "emulator-5554")
def shot(name):
    time.sleep(0.5)
    shell("screencap", "-p", "/sdcard/forge_shot.png")
    subprocess.check_call([adb, "-s", serial, "pull", "/sdcard/forge_shot.png", f"docs/screenshots/{name}.png"])
    print(f"SAVED {name}.png", flush=True)

find("795 XP", False)
find("4 due", False)
find("1 of 50 lessons complete", False)
find("Arena")
find("Challenge Arbiter")
find("Sliding window")
find("Retry stage")
find("Prefix sum + map")
find("7", False)
shot("arbiter")
shell("am", "force-stop", "com.algoforge.app")
launch()
find("Arena")
find("Resume Arbiter")
find("7")
find("{0: 1}")
for answer in ("4", "3"):
    find("Your answer")
    shell("input", "text", answer)
    time.sleep(0.6)
    shell("input", "keyevent", "4")
    find("Submit")
find("Arbiter defeated", False)
find("Rematch")
find("Leave battle")
find("Home")
find("1045 XP", False)
print("PASS", flush=True)
