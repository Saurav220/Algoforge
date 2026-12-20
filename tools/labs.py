"""Run from Home after onboarding on a Pixel 5 emulator."""
from smoke import find, shell

find("Learn")
for lab,check in [("Insert","a.insert(1, 7)"),("Delete","a.pop(1)"),
                  ("Slice","SLICE LAB"),("Copy","REFERENCE LAB"),("Cost","Read a[0]   ·   1")]:
    find(lab)
    find(check,False)
    if lab=="Delete":
        find("Play")
        find("Replay",False)
    if lab=="Copy":
        find("Copy")
        find("Change b[0] to 7")
        find("a   →   [2, 5]",False)
        find("b   →   [7, 5]",False)
    shell("input","keyevent","4")
print("PASS")
