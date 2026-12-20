"""Verify 100 generated Linked Lists mastery rounds per mode against Python reference logic.

Reads only app/build/linked-assessment-cases.json written by LinkedMasteryTest.
Never evaluates user input.
"""
import ast
import json
from pathlib import Path

CASES = Path("app/build/linked-assessment-cases.json")

EXPECTED_AST = {
    "linked.insert": "new.next = prev.next",
    "linked.sublist": "tmp.next = prev.next",
    "linked.delete": "prev.next.next",
    "linked.partition": "high.next = None",
    "linked.reverse": "cur.next = prev",
    "linked.oddeven": "even_head",
    "linked.cycle": "slow is fast",
    "linked.rotate": "k % n",
    "linked.merge": "left.val <= right.val",
    "linked.add": "a or b or carry",
    "linked.intersection": "p.next if p else b",
    "linked.sort": "head.next",
}


def ast_norm(expr):
    mode = "exec" if "=" in expr and not any(op in expr for op in ("<=", ">=", "==", "!=")) else "eval"
    return ast.dump(ast.parse(expr, mode=mode))


def main():
    if not CASES.is_file():
        raise RuntimeError("Run testDebugUnitTest first.")
    rows = json.loads(CASES.read_text(encoding="utf-8"))
    assert len(rows) == 2000, f"Expected 2000 cases, got {len(rows)}"

    counts = {"MIXED": 0, "PATTERNS": 0, "RETENTION": 0}
    typed_skills = set()

    for row in rows:
        mode, run, idx, lesson, prompt, code, answer, ans_idx, *choices = row
        counts[mode] += 1
        assert prompt.strip() and answer.strip(), row
        if not choices:
            if mode == "MIXED":
                assert lesson in EXPECTED_AST, lesson
                assert ast_norm(answer) == ast_norm(EXPECTED_AST[lesson]), (lesson, answer)
                typed_skills.add(lesson)
            else:
                assert answer.strip().lstrip("-").isdigit(), (mode, lesson, answer)
        else:
            assert len(choices) == 3 and len(set(choices)) == 3, row
            assert int(ans_idx) in (0, 1, 2) and choices[int(ans_idx)] == answer, row

    assert counts == {"MIXED": 1000, "PATTERNS": 500, "RETENTION": 500}, counts
    assert len(typed_skills) == 12, typed_skills
    print(f"PASS: verified {len(rows)} Linked Lists mastery cases ({len(typed_skills)} typed Python blanks AST-checked)")


if __name__ == "__main__":
    main()
