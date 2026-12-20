"""From Home on the upgraded Android development emulator."""
from smoke import find, shell, time, adb
import os, subprocess

def capture(name):
    time.sleep(0.7)
    shell("screencap","-p","/sdcard/strings.png")
    subprocess.check_call([adb,"-s",os.getenv("FORGE_EMULATOR","emulator-5554"),"pull","/sdcard/strings.png",f"build/{name}.png"])

capture("home11")
find("Learn")
find("Strings")
find("Foundations")
capture("strings")
find("Distinct")
capture("distinct")
find("Finish")
find("Replay",False)
capture("distinct-end")
find("Back")
find("Step")
find("Close lesson")
shell("input","swipe","520","1740","520","860","450")
find("Echo Bard")
find("Leave battle",False)
capture("bard")
print("PASS",flush=True)
