"""Run from the project root on an onboarded Pixel 5 emulator.

Default checks all ten labs and practice rounds. Use --battle for a first
Phantom run. That mode earns XP on the development profile.
"""
import sys
from pathlib import Path
from smoke import adb, shell, launch, time
import os, re, subprocess
import xml.etree.ElementTree as ET

serial = os.getenv("FORGE_EMULATOR","emulator-5554")
if not re.fullmatch("emulator-[0-9]+",serial):
    raise RuntimeError("This test is for a disposable development emulator only.")

Path("build").mkdir(exist_ok=True)

def capture(name):
    time.sleep(0.65)
    with open("build/"+name+".png","wb") as f:
        subprocess.check_call([adb,"-s",serial,"exec-out","screencap","-p"],stdout=f)
    print("Saved",name,flush=True)

def tree():
    time.sleep(.3)
    for _ in range(3):
        status = shell("uiautomator","dump","/sdcard/advanced.xml")
        if "dumped" in status:
            nodes=ET.fromstring(shell("cat","/sdcard/advanced.xml"))
            return list(nodes.iter("node"))
    raise RuntimeError("No active app window on the emulator")

def tap(node):
    x,y,x1,y1=map(int,re.findall(r"\d+",node.get("bounds")))
    shell("input","tap",str((x+x1)//2),str((y+y1)//2))

def swipe(up=True):
    a,b=("1670","790") if up else ("750","1780")
    shell("input","swipe","530",a,"530",b,"360")

def find(label, click=True, scroll=0):
    for attempt in range(abs(scroll)+2):
        nodes=tree()
        for node in reversed(nodes):
            if label in [node.get("text"),node.get("content-desc")]:
                if click: tap(node)
                print(label,flush=True)
                return
        if attempt < abs(scroll): swipe(scroll>0)
    capture("advanced-failure")
    raise AssertionError((label,[n.get("text") for n in nodes if n.get("text")]))

def home():
    shell("am","force-stop","com.algoforge.app")
    launch()
    time.sleep(1)

def chapter():
    find("Learn")
    find("Strings")
    find("Advanced")


def check_labs():
    home()
    chapter()
    capture("advanced-main")
    for label, result, name in [
        ("KMP search","Start indices   [0, 2, 4]","kmp"),
        ("Prefix table","Border ‘a’ • length 1","prefix"),
        ("Repeat unit","‘abc’ × 2","period"),
        ("Z-box","Longest prefix match • 3","zbox"),
        ("Z search","Start indices   [1, 3]","zsearch"),
        ("Rolling hash","Hashes   [4, 8, 1]","rolling"),
        ("Rabin–Karp","Start indices   [2]","rabin"),
        ("Min cover","‘AAC’   •   length 3","cover"),
        ("Exactly K","Total substrings • 6","exact"),
        ("Replacements","‘AABA’   •   length 4","replace")
    ]:
        find(label,scroll=1)
        if name=="kmp":
            capture("lab-start")
            find("Predict",scroll=1)
            find("3",scroll=1)
            find("Step",scroll=-1)
            find("Step")
            find("Step")
            capture("kmp-new")
        if name=="rabin":
            find("Step")
            find("Step")
            find("Hash collision",False)
            capture("collision")
        find("Finish",scroll=1)
        find(result,False,1)
        capture("result-"+name)
        if name=="kmp":
            find("Back",scroll=-1)
            find("Step")
            find("CORRECT   •   3",False,1)
        shell("input","keyevent","4")
        time.sleep(.5)
    find("Rabin–Karp")
    find("Finish")
    find("Compare searches",scroll=1)
    capture("comparison")
    find("Trace KMP search")
    find("Finish",scroll=-1)
    find("Start indices   [2]",False,1)
    find("Compare searches",scroll=1)
    find("Trace Z search",scroll=1)
    find("Finish",scroll=-1)
    find("Start indices   [2]",False,1)
    find("Return to Rabin–Karp question",scroll=2)
    find("Should this window be reported?",False)
    find("Close lesson")
    find("Spot the pattern   •   5 questions",scroll=2)
    for i in range(5):
        find("A")
        find("Next prompt" if i<4 else "See results",scroll=1)
    find("Another five",scroll=2)
    find("QUESTION 1 OF 5",False)
    find("Close drill")

def check_battle():
    home()
    start = next(int(n.get("text").split()[0]) for n in tree()
                 if re.fullmatch(r"\d+ XP",n.get("text") or ""))
    find("Arena")
    find("Challenge Phantom")
    capture("phantom")
    find("0")
    find("Practise this skill",scroll=1)
    find("KMP and overlapping matches",False)
    find("Close lesson")
    find("Challenge Phantom")
    find("0")
    find("Retry stage",scroll=1)
    find("3")
    find("2",False)
    home()
    find("Arena")
    find("Resume Phantom")
    find("2")
    find("Compare the characters")
    for answer in ("4", "5"):
        find("Your answer")
        shell("input","text",answer)
        time.sleep(.65)
        shell("input","keyevent","4")
        find("Submit",scroll=1)
    find("Phantom defeated",False)
    capture("phantom-win")
    find("Rematch")
    find("Leave battle")
    find("Home")
    find(f"{start+250} XP",False)

if __name__ == "__main__":
    if "--battle" in sys.argv:
        check_battle()
    else:
        check_labs()
    print("PASS",flush=True)
