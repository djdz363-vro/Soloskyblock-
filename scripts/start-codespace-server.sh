#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
SERVER_DIR="$ROOT/server"
PAPER_NAME="paper-1.8.8-445.jar"

if [[ ! -s "$SERVER_DIR/$PAPER_NAME" || ! -s "$SERVER_DIR/plugins/SoloSkyblock-1.0.0.jar" ]]; then
  echo "Test server is not prepared. Run: bash scripts/setup-codespace-server.sh" >&2
  exit 1
fi

if ! grep -qx 'eula=true' "$SERVER_DIR/eula.txt"; then
  echo "Minecraft server is not starting because the EULA has not been accepted."
  echo "Read https://aka.ms/MinecraftEULA."
  echo "Only if you agree, run:"
  echo "  sed -i 's/^eula=false$/eula=true/' server/eula.txt"
  echo "  bash scripts/start-codespace-server.sh"
  exit 0
fi

if ! tmux has-session -t solo-mc 2>/dev/null; then
  echo "Starting PaperSpigot 1.8.8..."
  tmux new-session -d -s solo-mc -c "$SERVER_DIR" \
    "exec java -Xms1G -Xmx4G -jar $PAPER_NAME --nogui"
else
  echo "Minecraft server tmux session already exists."
fi

if command -v playit >/dev/null 2>&1; then
  if ! tmux has-session -t playit-agent 2>/dev/null; then
    echo "Starting Playit agent setup/session..."
    tmux new-session -d -s playit-agent -c "$ROOT" \
      "playit setup; exec playit"
  else
    echo "Playit agent tmux session already exists."
  fi
else
  echo "Playit agent is not installed. Re-run setup to install it." >&2
fi

echo
echo "Server console: tmux attach -t solo-mc"
echo "Playit claim/session: tmux attach -t playit-agent"
echo "Server log: tail -f $SERVER_DIR/logs/latest.log"
