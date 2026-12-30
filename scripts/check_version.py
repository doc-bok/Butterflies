#!/usr/bin/env python3
import os
import re
import subprocess
import sys
from pathlib import Path

PROP_FILE = "gradle.properties"
PROP_KEY = "mod_version"                      # adjust to your key
MODS_TOML = "src/main/resources/META-INF/mods.toml"
CHANGELOG = "CHANGELOG.md"
BASE = os.environ.get("BASE_REF", "")
REQUIRE_BUMP = os.environ.get("REQUIRE_BUMP", "true") == "true"

def err(f, m):
    print(f"::error file={f}::{m}")

def git(*args):
    return subprocess.run(["git", *args], capture_output=True, text=True, check=True).stdout

def prop(text):
    m = re.search(rf"^\s*{PROP_KEY}\s*[=:]\s*(\S+)\s*$", text, re.M)
    return m.group(1) if m else None

def core(v):
    return tuple(int(x) for x in re.findall(r"\d+", v.split("-")[0]))

failed = False
cur = prop(Path(PROP_FILE).read_text(encoding="utf-8"))
if cur is None:
    err(PROP_FILE, f"{PROP_KEY} not found")
    sys.exit(1)

toml = Path(MODS_TOML).read_text(encoding="utf-8")
m = re.search(r'^\s*version\s*=\s*"([^"]*)"', toml, re.M)
if not m:
    err(MODS_TOML, "no version field found")
    failed = True
elif not m.group(1).startswith("${") and m.group(1) != cur:
    err(MODS_TOML, f"version {m.group(1)} does not match {PROP_KEY} {cur}")
    failed = True

if BASE:
    old = prop(git("show", f"origin/{BASE}:{PROP_FILE}"))
    if REQUIRE_BUMP and old:
        if cur == old:
            err(PROP_FILE, f"{PROP_KEY} is still {old}; bump it for PRs into {BASE}")
            failed = True
        elif core(cur) < core(old):
            err(PROP_FILE, f"{PROP_KEY} {cur} is lower than {old} on {BASE}")
            failed = True

    changed = git("diff", "--name-only", f"origin/{BASE}...HEAD").split()
    if CHANGELOG not in changed:
        err(CHANGELOG, "changelog was not updated in this PR")
        failed = True
    elif REQUIRE_BUMP and cur not in Path(CHANGELOG).read_text(encoding="utf-8"):
        err(CHANGELOG, f"no entry mentions version {cur}")
        failed = True

sys.exit(1 if failed else 0)