"""Verify exported Advanced Linked Lists lab examples against independent Python references.

Reads only project-generated development fixtures under app/build/adv-link-examples.
"""
from contextlib import redirect_stdout
from io import StringIO
from pathlib import Path
from runpy import run_path

ROOT = Path(__file__).resolve().parents[1]
CASES = ROOT / "app/build/adv-link-examples"
TOPICS = "SUBLIST KGROUP PALINDROME REORDER PARTITION ODDEVEN ADD ROTATE SORT LRU".split()
checks = 0


def expect(actual, expected):
    global checks
    if actual != expected:
        raise AssertionError((actual, expected))
    checks += 1


def show_list(vals):
    return " → ".join(str(x) for x in vals) if vals else "Empty list"


def walk_vals(head):
    out, seen = [], set()
    while head is not None:
        if id(head) in seen:
            raise AssertionError("Unexpected cycle")
        seen.add(id(head))
        out.append(head.val)
        head = head.next
    return out


def main():
    fns = {}
    for name in TOPICS:
        for i in range(3):
            path = CASES / f"{name}{i}.py"
            if not path.is_file():
                raise RuntimeError("Run testDebugUnitTest --rerun-tasks first.")
            buf = StringIO()
            with redirect_stdout(buf):
                ns = run_path(str(path))
            expect(buf.getvalue().strip(), path.with_suffix(".expected").read_text(encoding="utf-8").strip())
            if i == 0:
                fns[name] = ns

    # Extra independent randomized / brute-force cross checks
    import random
    rng = random.Random(42)
    for _ in range(120):
        n = rng.randint(0, 7)
        xs = [rng.randint(-9, 9) for _ in range(n)]
        # SUBLIST
        if n >= 1:
            l = rng.randint(1, n)
            r = rng.randint(l, n)
            api = fns["SUBLIST"]
            expected = xs[:l - 1] + list(reversed(xs[l - 1:r])) + xs[r:]
            expect(walk_vals(api["reverse_between"](api["chain"](xs), l, r)), expected)
        # KGROUP
        k = rng.randint(1, max(1, n))
        api = fns["KGROUP"]
        exp_k = []
        for idx in range(0, n, k):
            chunk = xs[idx:idx + k]
            exp_k.extend(reversed(chunk) if len(chunk) == k else chunk)
        expect(walk_vals(api["reverse_k_group"](api["chain"](xs), k)), exp_k)
        # PALINDROME
        api = fns["PALINDROME"]
        expect(api["is_palindrome"](api["chain"](xs)), xs == xs[::-1])
        # REORDER
        api = fns["REORDER"]
        folded, lo, hi = [], 0, n - 1
        while lo <= hi:
            folded.append(xs[lo])
            if lo != hi:
                folded.append(xs[hi])
            lo += 1
            hi -= 1
        expect(walk_vals(api["reorder"](api["chain"](xs))), folded)
        # PARTITION
        piv = rng.randint(-9, 9)
        api = fns["PARTITION"]
        exp_p = [x for x in xs if x < piv] + [x for x in xs if x >= piv]
        expect(walk_vals(api["partition"](api["chain"](xs), piv)), exp_p)
        # ODDEVEN
        api = fns["ODDEVEN"]
        expect(walk_vals(api["odd_even"](api["chain"](xs))), xs[0::2] + xs[1::2])
        # ROTATE
        rot = rng.randint(0, 20)
        api = fns["ROTATE"]
        if n == 0 or rot % n == 0:
            exp_r = xs
        else:
            s = rot % n
            exp_r = xs[-s:] + xs[:-s]
        expect(walk_vals(api["rotate_right"](api["chain"](xs), rot)), exp_r)
        # SORT (stable)
        api = fns["SORT"]
        expect(walk_vals(api["sort_list"](api["chain"](xs))), sorted(xs))
        # ADD
        da = [rng.randint(0, 9) for _ in range(rng.randint(0, 5))]
        db = [rng.randint(0, 9) for _ in range(rng.randint(0, 5))]
        na = sum(d * (10 ** i) for i, d in enumerate(da))
        nb = sum(d * (10 ** i) for i, d in enumerate(db))
        total = na + nb
        exp_add = [0] if total == 0 else [int(ch) for ch in str(total)[::-1]]
        while len(exp_add) < max(len(da), len(db)):
            exp_add.append(0)
        api = fns["ADD"]
        expect(walk_vals(api["add_numbers"](api["chain"](da), api["chain"](db))), exp_add)
        # LRU
        cap = rng.randint(1, 4)
        keys = [rng.randint(1, 6) for _ in range(rng.randint(1, 8))]
        order, ev = [], 0
        for key in keys:
            if key in order:
                order.remove(key)
                order.insert(0, key)
            else:
                if len(order) == cap:
                    order.pop()
                    ev += 1
                order.insert(0, key)
        expect(fns["LRU"]["run_lru"](keys, cap), (order, ev))

    print(f"PASS: 30 generated examples + {checks} checks")


if __name__ == "__main__":
    main()
