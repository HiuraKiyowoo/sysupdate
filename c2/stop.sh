#!/usr/bin/env bash
# Stop the C2 server + tunnel started by start.sh
for f in "$HOME/c2.pid" "$HOME/cf.pid"; do
  [ -f "$f" ] && kill "$(cat "$f")" 2>/dev/null && rm -f "$f"
done
termux-wake-unlock 2>/dev/null || true
echo "stopped"
