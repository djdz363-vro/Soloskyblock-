#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
SERVER_DIR="$ROOT/server"
PAPER_NAME="paper-1.8.8-445.jar"
PAPER_URL="https://fill-data.papermc.io/v1/objects/7ff6d2cec671ef0d95b3723b5c92890118fb882d73b7f8fa0a2cd31d97c55f86/$PAPER_NAME"
PAPER_SHA256="7ff6d2cec671ef0d95b3723b5c92890118fb882d73b7f8fa0a2cd31d97c55f86"

if [[ "$(id -u)" -ne 0 ]]; then
  echo "Run this setup inside the configured Codespace container (root is required for package setup)." >&2
  exit 1
fi

export DEBIAN_FRONTEND=noninteractive
apt-get update
apt-get install -y --no-install-recommends ca-certificates curl git tmux
rm -rf /var/lib/apt/lists/*

if ! command -v playit >/dev/null 2>&1; then
  echo "Installing the official Playit Linux agent..."
  curl -fsSL https://packages.playit.gg/install.sh | bash -s -- -y
fi

echo "Java and Maven versions:"
java -version
mvn -version

echo "Building SoloSkyblock from the checked-out branch..."
mvn -B -f "$ROOT/plugin/pom.xml" clean package

PLUGIN_JAR="$ROOT/plugin/target/SoloSkyblock-1.0.0.jar"
if [[ ! -s "$PLUGIN_JAR" ]]; then
  echo "Expected build output is missing: $PLUGIN_JAR" >&2
  exit 1
fi

mkdir -p "$SERVER_DIR/plugins"
if [[ ! -s "$SERVER_DIR/$PAPER_NAME" ]]; then
  echo "Downloading official PaperSpigot 1.8.8 build 445..."
  curl -fL --retry 3 --retry-delay 2 "$PAPER_URL" -o "$SERVER_DIR/$PAPER_NAME"
fi

echo "$PAPER_SHA256  $SERVER_DIR/$PAPER_NAME" | sha256sum --check -

cat > "$SERVER_DIR/eula.txt" <<'EULA'
# Read https://aka.ms/MinecraftEULA before accepting.
# Change eula=false to eula=true only if you agree to the Minecraft EULA.
eula=false
EULA

cat > "$SERVER_DIR/server.properties" <<'PROPERTIES'
# Temporary SoloSkyblock wabi-test server
server-port=25565
server-ip=
motd=SoloSkyblock wabi-test - temporary Paper 1.8.8 test server
online-mode=true
white-list=true
max-players=8
view-distance=5
spawn-protection=0
allow-flight=true
pvp=true
difficulty=1
gamemode=0
force-gamemode=false
level-name=world
level-type=DEFAULT
generate-structures=true
spawn-animals=true
spawn-monsters=true
spawn-npcs=true
enable-command-block=false
enable-query=false
enable-rcon=false
network-compression-threshold=256
PROPERTIES

cp "$PLUGIN_JAR" "$SERVER_DIR/plugins/SoloSkyblock-1.0.0.jar"

echo
echo "Setup completed."
echo "Paper: PaperSpigot 1.8.8 build 445 (SHA-256 verified)"
echo "Plugin: $PLUGIN_JAR"
echo "Server directory: $SERVER_DIR"
echo "Minecraft EULA has NOT been accepted by this setup."
echo "Read https://aka.ms/MinecraftEULA and set eula=true yourself only if you agree."
echo "Then run: bash scripts/start-codespace-server.sh"
