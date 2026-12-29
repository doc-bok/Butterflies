import json
import sys
from pathlib import Path

ROOTS = [Path("src/main/resources"), Path("src/generated/resources")]
SUFFIXES = {".json", ".mcmeta"}


def reject_duplicates(pairs):
    seen = {}
    for key, value in pairs:
        if key in seen:
            raise ValueError(f"duplicate key '{key}'")
        seen[key] = value
    return seen


errors = []
count = 0
for root in ROOTS:
    if not root.exists():
        continue
    for path in sorted(root.rglob("*")):
        if path.suffix not in SUFFIXES:
            continue
        count += 1
        try:
            json.loads(path.read_text(encoding="utf-8"), object_pairs_hook=reject_duplicates)
        except (ValueError, UnicodeDecodeError) as e:
            errors.append(f"{path}: {e}")

for line in errors:
    print(f"::error::{line}")
print(f"Checked {count} files, {len(errors)} errors")
sys.exit(1 if errors else 0)
