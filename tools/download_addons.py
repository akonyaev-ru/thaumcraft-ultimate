#!/usr/bin/env python3
"""Downloads the latest MC 1.21.1 NeoForge releases of Thaumcraft Ultimate
and all 7 verified compatible Thaumcraft 4: Reforged addons into modpack/mods/.
"""

import json
import subprocess
import urllib.request
import zipfile
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parent.parent
MODS_DIR = REPO_ROOT / "modpack" / "mods"

ADDONS = [
    ("MxxFoxx2/forbidden-magic-reforged", "1.21.1"),
    ("evawevawevaw/thaumic-additions-reforged", "1.21.1"),
    ("Justevian/thaumic-bases-reforged", "1.21.1"),
    ("Justevian/thaumic-exploration-reforged", "1.21.1"),
    ("Justevian/gadomancy-reforged", "1.21.1"),
    ("evawevawevaw/thaumcraft-reforged-tweaks", "1.21.1"),
    ("evawevawevaw/tcinventoryscan-reforged", "1.21.1"),
]


def fetch_json(url: str):
    req = urllib.request.Request(url, headers={"User-Agent": "thaumcraft-ultimate-pack"})
    with urllib.request.urlopen(req, timeout=20) as resp:
        return json.loads(resp.read().decode("utf-8"))


def find_1211_jar(repo: str, marker: str):
    releases = fetch_json(f"https://api.github.com/repos/{repo}/releases")
    for rel in releases:
        for asset in rel.get("assets", []):
            name = asset["name"]
            if name.endswith(".jar") and not name.endswith("-sources.jar") and marker in name:
                return name, asset["browser_download_url"]
    return None, None


def download_file(url: str, dest: Path):
    req = urllib.request.Request(url, headers={"User-Agent": "thaumcraft-ultimate-pack"})
    with urllib.request.urlopen(req, timeout=60) as resp:
        dest.write_bytes(resp.read())
    with zipfile.ZipFile(dest, "r") as zf:
        bad = zf.testzip()
        if bad is not None:
            raise RuntimeError(f"Corrupt zip entry {bad} in {dest.name}")


def main():
    MODS_DIR.mkdir(parents=True, exist_ok=True)
    # 1. Download Thaumcraft Ultimate itself via gh CLI (private repo)
    print("Downloading Thaumcraft Ultimate release (1.21.1) via gh...")
    subprocess.run(
        ["gh", "release", "download", "1.21.1", "-R", "akonyaev-ru/thaumcraft-ultimate",
         "-D", str(MODS_DIR), "--clobber"],
        check=False,
    )

    # 2. Download all 7 public compatible addons
    ok = 0
    for repo, marker in ADDONS:
        name, url = find_1211_jar(repo, marker)
        if not name or not url:
            print(f"[SKIP] No {marker} jar found for {repo}")
            continue
        dest = MODS_DIR / name
        print(f"Downloading {name} from {repo}...")
        download_file(url, dest)
        print(f"  OK ({dest.stat().st_size // 1024} KB)")
        ok += 1

    print(f"\nDone: {ok}/{len(ADDONS)} addons downloaded into {MODS_DIR}")
    print("Remember to also add TerraBlender (1.21.1 NeoForge), Curios (1.21.1 NeoForge), and JEI (optional) from Modrinth/CurseForge!")


if __name__ == "__main__":
    main()
