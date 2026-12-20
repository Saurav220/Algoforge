"""Verify the project's exported lab examples. Never reads learner code or backups."""
from contextlib import redirect_stdout
import json
from io import StringIO
from itertools import product, combinations_with_replacement
from pathlib import Path
from runpy import run_path

ROOT = Path(__file__).resolve().parents[1]
CASES = ROOT / "app/build/link-examples"
TOPICS = "NODES SEARCH INSERT DELETE REVERSE MIDDLE NTH CYCLE MERGE INTERSECTION".split()
checks = 0


def expect(actual, expected):
    global checks
    if actual != expected:
        raise AssertionError((actual, expected))
    checks += 1


def check_steps(path, topic):
    # Rebuild the unmodified example, then replay the Python shown on each
    # frame. Only project-generated examples go into this development check.
    source = path.read_text(encoding="utf8")
    scope = {}
    exec(source.split("\nresult = ")[0], scope)
    scope.update(head=scope["a"], left=scope["a"], right=scope.get("b"))
    if topic == "CYCLE":
        original = scope["nodes"]
    else:
        original = walk(scope["a"])
    if topic in ("INTERSECTION", "MERGE"):
        original += [node for node in walk(scope["b"]) if node not in original]
    nodes = {chr(65+i): node for i, node in enumerate(original)}
    nodes["None"] = None
    for state in json.loads(path.with_suffix(".steps").read_text(encoding="utf8")):
        code = state.pop("code")
        if code.startswith("return "):
            # Mutating splice and merge frames label the returned chain head.
            # Read-only lookup frames keep their original input head visible.
            code = ("head = " if "dummy" in scope else "result = ") + code[7:]
        exec(code, scope)
        if "dummy" in scope:
            nodes["S"] = scope["dummy"]
        if topic == "INSERT" and "new" in scope:
            nodes[chr(65+len(original))] = scope["new"]
        for name, label in state.items():
            if name.endswith(".next"):
                actual = nodes[name[0]].next
            else:
                actual = scope[name]
            if actual is not nodes[label]:
                raise AssertionError((path, code, name, label))


def examples():
    functions = {}
    for name in TOPICS:
        for index in range(3):
            path = CASES / f"{name}{index}.py"
            if not path.is_file():
                raise RuntimeError("Run testDebugUnitTest --rerun-tasks to export the examples first.")
            output = StringIO()
            with redirect_stdout(output):
                ns = run_path(str(path))
            expect(output.getvalue().strip(), path.with_suffix(".expected").read_text(encoding="utf8"))
            check_steps(path, name)
            if index == 0:
                functions[name] = ns
    return functions


def walk(node):
    seen = []
    while node is not None:
        if node in seen:
            raise AssertionError("Unexpected cycle")
        seen.append(node)
        node = node.next
    return seen


def check_rows(fns):
    # Build expected lists of the exact node objects. Checking only values
    # would miss a copied node, the wrong duplicate, or unstable tie order.
    for n in range(7):
        for row in product((-1, 2), repeat=n):
            for name in ("NODES", "SEARCH", "MIDDLE", "REVERSE", "DELETE", "INSERT", "NTH", "CYCLE"):
                api = fns[name]
                head = api["chain"](row)
                nodes = walk(head)
                if name == "NODES":
                    for i in range(n + 2):
                        expect(api["at"](head, i), nodes[i] if i < n else None)
                if name == "SEARCH":
                    for value in (-1, 0, 2):
                        expect(api["find"](head, value), nodes[row.index(value)] if value in row else None)
                if name == "MIDDLE":
                    expect(api["middle"](head), nodes[n//2] if n else None)
                if name == "REVERSE":
                    expect(walk(api["reverse"](head)), nodes[::-1])
                if name == "DELETE":
                    for value in (-1, 0, 2):
                        head = api["chain"](row)
                        nodes = walk(head)
                        if value in row:
                            nodes.pop(row.index(value))
                        expect(walk(api["delete_first"](head, value)), nodes)
                if name == "INSERT":
                    for i in range(n+1):
                        head = api["chain"](row)
                        nodes = walk(head)
                        result = walk(api["insert"](head, i, -7))
                        expect(result[i].val, -7)
                        expect(result[:i] + result[i+1:], nodes)
                if name == "NTH":
                    for k in range(n+2):
                        head = api["chain"](row)
                        nodes = walk(head)
                        if k in (0, n+1):
                            try:
                                api["remove_nth"](head, k)
                            except IndexError:
                                expect(walk(head), nodes)
                            else:
                                raise AssertionError("Out-of-range rank accepted")
                        else:
                            nodes.pop(n-k)
                            expect(walk(api["remove_nth"](head, k)), nodes)
                if name == "CYCLE":
                    for target in nodes + [None]:
                        if nodes:
                            nodes[-1].next = target
                        expect(api["cycle_entry"](head), target)
                        if nodes:
                            expect(nodes[-1].next, target)


def check_pairs(fns):
    api = fns["MERGE"]
    rows = [row for n in range(6) for row in combinations_with_replacement((-1, 0, 2), n)]
    for x, y in product(rows, repeat=2):
        left, right = api["chain"](x), api["chain"](y)
        expected = sorted(walk(left) + walk(right), key=lambda node: node.val)
        expect(walk(api["merge"](left, right)), expected)
    api = fns["INTERSECTION"]
    for n, m in product(range(9), repeat=2):
        a = api["chain"]([4] * n)
        nodes = walk(a)
        for target in nodes + [None]:
            b = api["chain"]([4] * m, target)
            old = walk(b)
            expect(api["intersection"](a, b), target)
            expect(walk(a), nodes)
            expect(walk(b), old)


if __name__ == "__main__":
    functions = examples()
    print(f"{checks} runnable Python examples matched all displayed pointers and links")
    before = checks
    check_rows(functions)
    check_pairs(functions)
    print(f"{checks-before} independent Python checks passed")
