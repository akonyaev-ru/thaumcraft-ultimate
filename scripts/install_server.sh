#!/usr/bin/env bash
set -euo pipefail

# Arcane Horizons: Thaumcraft Ultimate — 1-click Dedicated Server installer (Linux & macOS)
# Usage:
#   curl -fsSL https://raw.githubusercontent.com/akonyaev-ru/thaumcraft-ultimate/main/scripts/install_server.sh | bash
# Options:
#   SERVER_DIR="./my-server" RAM_GB="6" ACCEPT_EULA="true" bash install_server.sh

REPO="akonyaev-ru/thaumcraft-ultimate"
RELEASE_TAG="1.21.1"
MRPACK_NAME="ArcaneHorizons-2.27.0-1.21.1.mrpack"
MRPACK_URL="https://github.com/${REPO}/releases/download/${RELEASE_TAG}/${MRPACK_NAME}"
NEOFORGE_VERSION="${NEOFORGE_VERSION:-21.1.256}"
SERVER_DIR="${SERVER_DIR:-./arcane-horizons-server}"
RAM_GB="${RAM_GB:-6}"

echo "================================================================"
echo "  Arcane Horizons: Thaumcraft Ultimate — Dedicated Server"
echo "  Minecraft 1.21.1 | NeoForge ${NEOFORGE_VERSION} | RAM: ${RAM_GB}G"
echo "  Target directory: ${SERVER_DIR}"
echo "================================================================"

command -v python3 >/dev/null 2>&1 || { echo "ERROR: python3 is required."; exit 1; }
command -v java >/dev/null 2>&1 || { echo "ERROR: Java 21 is required (java not found in PATH)."; exit 1; }

JAVA_MAJOR=$(java -version 2>&1 | awk -F'"' '/version/ {split($2,a,"."); print a[1]}')
if [ -n "${JAVA_MAJOR}" ] && [ "${JAVA_MAJOR}" -lt 21 ]; then
  echo "ERROR: Java 21+ is required, detected Java ${JAVA_MAJOR}."
  exit 1
fi

mkdir -p "${SERVER_DIR}"
SERVER_DIR="$(cd "${SERVER_DIR}" && pwd)"
TMP_DIR="$(mktemp -d)"
trap 'rm -rf "$TMP_DIR"' EXIT

# [1/4] Install NeoForge Dedicated Server if not present
if [ ! -f "${SERVER_DIR}/run.sh" ]; then
  echo "[1/4] Downloading and installing NeoForge ${NEOFORGE_VERSION} server..."
  NF_JAR="neoforge-${NEOFORGE_VERSION}-installer.jar"
  NF_URL="https://maven.neoforged.net/releases/net/neoforged/neoforge/${NEOFORGE_VERSION}/${NF_JAR}"
  curl -fL --progress-bar "${NF_URL}" -o "${TMP_DIR}/${NF_JAR}"
  (cd "${SERVER_DIR}" && java -jar "${TMP_DIR}/${NF_JAR}" --installServer)
else
  echo "[1/4] NeoForge server already installed (run.sh found) — updating mods & configs."
fi

# [2/4] Download mrpack
echo "[2/4] Downloading ${MRPACK_NAME}..."
curl -fL --progress-bar "${MRPACK_URL}" -o "${TMP_DIR}/${MRPACK_NAME}"

# [3/4] Extract server-side overrides & download server-compatible Modrinth mods
echo "[3/4] Syncing server mods & configs (skipping client-only mods, shaders, RU pack)..."
python3 - "${TMP_DIR}/${MRPACK_NAME}" "${SERVER_DIR}" << 'PYEOF'
import concurrent.futures
import hashlib
import json
import os
import shutil
import sys
import time
import urllib.request
import zipfile

mrpack_path, server_dir = sys.argv[1], sys.argv[2]
CLIENT_ONLY_CONFIGS = {"iris.properties", "neat-client.toml"}

with zipfile.ZipFile(mrpack_path, "r") as z:
    index = json.loads(z.read("modrinth.index.json").decode("utf-8"))
    overrides_count = 0
    for info in z.infolist():
        if info.is_dir():
            continue
        if not info.filename.startswith("overrides/"):
            continue
        rel = info.filename[len("overrides/"):]
        if not rel:
            continue
        if rel.startswith(("resourcepacks/", "shaderpacks/")) or rel == "options.txt":
            continue
        if rel.startswith("config/") and os.path.basename(rel) in CLIENT_ONLY_CONFIGS:
            continue
        dst = os.path.join(server_dir, rel)
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        with z.open(info) as src, open(dst, "wb") as out:
            shutil.copyfileobj(src, out)
        overrides_count += 1

print(f"    Extracted {overrides_count} bundled server files (core mod, addons, server configs).")

mods_dir = os.path.join(server_dir, "mods")
if os.path.isdir(mods_dir):
    for fn in os.listdir(mods_dir):
        if fn.startswith("thaumcraft-ultimate-") and fn.endswith(".jar") and "2.25.0" not in fn:
            os.remove(os.path.join(mods_dir, fn))

files = [
    entry for entry in index.get("files", [])
    if entry.get("env", {}).get("server", "required") != "unsupported"
    and entry.get("path", "").startswith("mods/")
]
skipped = len(index.get("files", [])) - len(files)

def download_one(entry):
    rel = entry["path"]
    dst = os.path.join(server_dir, rel)
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    expected_sha1 = entry.get("hashes", {}).get("sha1", "").lower()
    if os.path.exists(dst) and expected_sha1:
        if hashlib.sha1(open(dst, "rb").read()).hexdigest().lower() == expected_sha1:
            return ("cached", rel)
    last_err = None
    for url in entry.get("downloads", []):
        for attempt in range(3):
            try:
                req = urllib.request.Request(url, headers={"User-Agent": "ArcaneHorizons-ServerInstaller/2.27.0"})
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
print(f"    Modrinth CDN sync: {downloaded} downloaded, {cached} cached, {skipped} client-only/shader entries skipped.")
PYEOF

# [4/4] Configure JVM args & EULA
JVM_ARGS="${SERVER_DIR}/user_jvm_args.txt"
if [ ! -f "${JVM_ARGS}" ]; then
  cat > "${JVM_ARGS}" << EOF
-Xms${RAM_GB}G
-Xmx${RAM_GB}G
-XX:+UseG1GC
-XX:+ParallelRefProcEnabled
-XX:MaxGCPauseMillis=200
-XX:+UnlockExperimentalVMOptions
-XX:+DisableExplicitGC
-XX:G1NewSizePercent=30
-XX:G1MaxNewSizePercent=40
-XX:G1HeapRegionSize=8M
-XX:G1ReservePercent=20
-XX:InitiatingHeapOccupancyPercent=15
EOF
fi

if [ "${ACCEPT_EULA:-false}" = "true" ]; then
  echo "eula=true" > "${SERVER_DIR}/eula.txt"
elif [ ! -f "${SERVER_DIR}/eula.txt" ]; then
  echo "eula=false" > "${SERVER_DIR}/eula.txt"
fi

chmod +x "${SERVER_DIR}/run.sh" 2>/dev/null || true
MOD_COUNT=$(ls -1 "${SERVER_DIR}/mods"/*.jar 2>/dev/null | wc -l | tr -d ' ')

echo "[4/4] Server ready!"
echo "    Server mods installed: ${MOD_COUNT} (all client-only mods automatically excluded)"
echo "    JVM flags: ${JVM_ARGS} (${RAM_GB}G G1GC)"
echo ""
if [ "${ACCEPT_EULA:-false}" != "true" ]; then
  echo "Next steps:"
  echo "  1. Accept Mojang EULA:  sed -i.bak 's/eula=false/eula=true/' \"${SERVER_DIR}/eula.txt\""
  echo "  2. Start the server:    cd \"${SERVER_DIR}\" && ./run.sh"
else
  echo "Start the server:"
  echo "  cd \"${SERVER_DIR}\" && ./run.sh"
fi
