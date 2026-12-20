"""Run on a fresh AlgoForge emulator profile. Does not clear user data."""
import os, subprocess, time, re, xml.etree.ElementTree as ET
adb=os.path.join(os.environ["LOCALAPPDATA"],"Android","Sdk","platform-tools","adb.exe")
def shell(*args):
    return subprocess.check_output([adb,"-s",os.getenv("FORGE_EMULATOR","emulator-5554"),"shell",*args],timeout=20).decode("utf-8")
def find(label,tap=True):
    for _ in range(6):
        time.sleep(.35)
        xml=shell("uiautomator","dump","/sdcard/forge.xml")
        if "dumped" not in xml: continue
        nodes=ET.fromstring(shell("cat","/sdcard/forge.xml"))
        for node in reversed(list(nodes.iter("node"))):
            if label in [node.get("text"),node.get("content-desc")]:
                if tap:
                    x,y,X,Y=map(int,re.findall(r"\d+",node.get("bounds")))
                    shell("input","tap",str((x+X)//2),str((y+Y)//2))
                print(label,flush=True)
                return
    raise AssertionError(label)
def launch():
    shell("am","start","-W","-n","com.algoforge.app/.MainActivity")
if __name__ == "__main__":
    launch()
    find("Start learning")
    find("Start lesson")
    find("95")
    find("Try again")
    find("71")
    find("Continue")
    shell("am","force-stop","com.algoforge.app")
    launch()
    find("Resume lesson")
    for label in ["88","IndexError","2","99"]:
        find(label)
        find("Continue")
    find("Lesson complete",False)
    find("Back home")
    find("45 XP",False)
    find("Library")
    find("Reveal answer")
    find("Good")
    find("Arena")
    find("Pointer Pilot")
    find("New round")
    find("Profile")
    find("Mistake notebook",False)
    find("Paper")
    find("Midnight")
    find("Home")
    find("4 due",False)
    print("PASS",flush=True)
