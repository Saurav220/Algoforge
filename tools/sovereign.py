"""Run from Home on a test emulator with 1295 XP and five previous victories."""
import os, subprocess
from smoke import adb, find, shell, launch, time

serial = os.getenv("FORGE_EMULATOR", "emulator-5554")
def shot(name):
    time.sleep(0.5)
    shell("screencap", "-p", "/sdcard/forge_shot.png")
    subprocess.check_call([adb, "-s", serial, "pull", "/sdcard/forge_shot.png", f"docs/screenshots/{name}.png"])
    print(f"SAVED {name}.png", flush=True)

find("1295 XP", False)
find("4 due", False)
find("1 of 70 lessons complete", False)
find("Arena")
find("Challenge Sovereign")
find("Intervals")
find("Retry stage")
find("Diff array")
find("hi -= 1  (keep mid)", False)
shot("sovereign")
shell("am", "force-stop", "com.algoforge.app")
launch()
find("Arena")
find("Resume Sovereign")
find("hi -= 1  (keep mid)")
find("6")
for answer in ("5", "4"):
    find("Your answer")
    shell("input", "text", answer)
    time.sleep(0.6)
    shell("input", "keyevent", "4")
    find("Submit")
find("Sovereign defeated", False)
find("Rematch")
find("Leave battle")
find("Home")
find("1545 XP", False)
print("PASS", flush=True)
