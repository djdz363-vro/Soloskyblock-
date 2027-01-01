#!/usr/bin/env bash
set -euo pipefail

if tmux has-session -t solo-mc 2>/dev/null; then
  echo "Sending graceful stop to Minecraft..."
  tmux send-keys -t solo-mc "stop" C-m
  for _ in $(seq 1 30); do
    if ! tmux has-session -t solo-mc 2>/dev/null; then
      break
    fi
    sleep 1
  done
  if tmux has-session -t solo-mc 2>/dev/null; then
    tmux kill-session -t solo-mc
  fi
fi

if tmux has-session -t playit-agent 2>/dev/null; then
  echo "Stopping Playit agent..."
  tmux send-keys -t playit-agent C-c
  sleep 1
  tmux kill-session -t playit-agent 2>/dev/null || true
fi

echo "Temporary test server processes stopped."
