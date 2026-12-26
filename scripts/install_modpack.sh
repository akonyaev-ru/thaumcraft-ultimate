#!/usr/bin/env bash
set -euo pipefail

# Arcane Horizons: Thaumcraft Ultimate — 1-click modpack installer for macOS & Linux
# Usage:
#   curl -fsSL https://raw.githubusercontent.com/akonyaev-ru/thaumcraft-ultimate/main/scripts/install_modpack.sh | bash
# Optional custom Minecraft directory:
#   MC_DIR="/path/to/minecraft" bash install_modpack.sh

REPO="akonyaev-ru/thaumcraft-ultimate"
RELEASE_TAG="1.21.1"
MRPACK_NAME="ArcaneHorizons-2.27.0-1.21.1.mrpack"
MRPACK_URL="https://github.com/${REPO}/releases/download/${RELEASE_TAG}/${MRPACK_NAME}"

if [ -z "${MC_DIR:-}" ]; then
  if [ "$(uname -s)" = "Darwin" ]; then
    MC_DIR="${HOME}/Library/Application Support/minecraft"
  else
    MC_DIR="${HOME}/.minecraft"
  fi
fi

echo "================================================================"
echo "  Arcane Horizons: Thaumcraft Ultimate (Minecraft 1.21.1 NeoForge)"
echo "  Target directory: ${MC_DIR}"
echo "================================================================"

command -v python3 >/dev/null 2>&1 || { echo "ERROR: python3 is required."; exit 1; }

TMP_DIR="$(mktemp -d)"
trap 'rm -rf "$TMP_DIR"' EXIT

echo "[1/4] Downloading ${MRPACK_NAME}..."
curl -fL --progress-bar "${MRPACK_URL}" -o "${TMP_DIR}/${MRPACK_NAME}"

echo "[2/4] Extracting overrides and downloading Modrinth mods & shaders..."
python3 - "${TMP_DIR}/${MRPACK_NAME}" "${MC_DIR}" << 'PYEOF'
import concurrent.futures
import hashlib
import json
import os
import shutil
import sys
import time
import urllib.request
import zipfile

mrpack_path, mc_dir = sys.argv[1], sys.argv[2]
os.makedirs(mc_dir, exist_ok=True)

with zipfile.ZipFile(mrpack_path, "r") as z:
    index = json.loads(z.read("modrinth.index.json").decode("utf-8"))
    # Extract overrides/
    overrides_count = 0
    for info in z.infolist():
        if info.is_dir():
            continue
        if info.filename.startswith("overrides/"):
            rel = info.filename[len("overrides/"):]
            if not rel or rel == "options.txt":
                continue
            dst = os.path.join(mc_dir, rel)
            os.makedirs(os.path.dirname(dst), exist_ok=True)
            with z.open(info) as src, open(dst, "wb") as out:
                shutil.copyfileobj(src, out)
            overrides_count += 1
    recommended_opts = z.read("overrides/options.txt").decode("utf-8") if "overrides/options.txt" in z.namelist() else ""

print(f"    Extracted {overrides_count} bundled files (core mod, addons, RU pack, configs).")

# Clean older thaumcraft-ultimate jars if upgrading
mods_dir = os.path.join(mc_dir, "mods")
if os.path.isdir(mods_dir):
    for fn in os.listdir(mods_dir):
        if fn.startswith("thaumcraft-ultimate-") and fn.endswith(".jar") and "2.25.0" not in fn:
            os.remove(os.path.join(mods_dir, fn))

files = index.get("files", [])

def download_one(entry):
    rel = entry["path"]
    dst = os.path.join(mc_dir, rel)
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    expected_sha1 = entry.get("hashes", {}).get("sha1", "").lower()
    if os.path.exists(dst) and expected_sha1:
        if hashlib.sha1(open(dst, "rb").read()).hexdigest().lower() == expected_sha1:
            return ("cached", rel)
    last_err = None
    for url in entry.get("downloads", []):
        for attempt in range(3):
            try:
                req = urllib.request.Request(url, headers={"User-Agent": "ArcaneHorizons-Installer/2.27.0"})
                with urllib.request.urlopen(req, timeout=45) as resp:
                    data = resp.read()
                if expected_sha1 and hashlib.sha1(data).hexdigest().lower() != expected_sha1:
                    raise ValueError(f"SHA-1 mismatch for {rel}")
                with open(dst, "wb") as out:
                    out.write(data)
                return ("downloaded", rel)
            except Exception as exc:
                last_err = exc
                time.sleep(1.0 * (attempt + 1))
    raise RuntimeError(f"Failed to download {rel}: {last_err}")

downloaded = cached = 0
with concurrent.futures.ThreadPoolExecutor(max_workers=8) as pool:
    for status, rel in pool.map(download_one, files):
        if status == "downloaded":
            downloaded += 1
        else:
            cached += 1
print(f"    Modrinth CDN sync complete: {downloaded} downloaded, {cached} already up-to-date.")

# Merge recommended options (resourcePacks priority + conflict-free keybinds) without wiping user preferences
opts_path = os.path.join(mc_dir, "options.txt")
existing_lines = open(opts_path, "r", encoding="utf-8", errors="ignore").read().splitlines() if os.path.exists(opts_path) else []
kv = {}
order = []
for line in existing_lines:
    if ":" in line:
        k, v = line.split(":", 1)
        if k not in kv:
            order.append(k)
        kv[k] = v

for line in recommended_opts.splitlines():
    if ":" not in line:
        continue
    k, v = line.split(":", 1)
    if k not in kv:
        order.append(k)
    # Always enforce RU pack priority & clean conflict-free defaults on install
    kv[k] = v

with open(opts_path, "w", encoding="utf-8") as out:
    for k in order:
        out.write(f"{k}:{kv[k]}\n")
print("    Updated options.txt (RU pack priority above Mod Resources + conflict-free keybinds).")
PYEOF

echo "[3/4] Verifying installed files..."
MOD_COUNT=$(ls -1 "${MC_DIR}/mods"/*.jar 2>/dev/null | wc -l | tr -d ' ')
SHADER_COUNT=$(ls -1 "${MC_DIR}/shaderpacks"/*.zip 2>/dev/null | wc -l | tr -d ' ')
echo "    Mods installed: ${MOD_COUNT}"
echo "    Shaders installed: ${SHADER_COUNT}"
echo "    RU pack: $(ls -lh "${MC_DIR}/resourcepacks/ThaumcraftUltimate-RU-Pack.zip" | awk '{print $5}')"

echo "[4/4] Done! Launch Minecraft 1.21.1 with NeoForge 21.1.256+ (Java 21, 4-6 GB RAM)."
