#!/usr/bin/env bash
# Start the C2 server + a Cloudflare quick tunnel from Termux.
# Usage: ./start.sh   (run inside tmux so it survives closing the app)
set -e
cd "$(dirname "$0")"

TOKEN_FILE="$HOME/c2.token"
if [ ! -f "$TOKEN_FILE" ]; then
  openssl rand -hex 32 > "$TOKEN_FILE"
  chmod 600 "$TOKEN_FILE"
fi
export C2_TOKEN="$(cat "$TOKEN_FILE")"

command -v cloudflared >/dev/null 2>&1 || {
  echo "cloudflared belum ada. Install dulu:"
  echo '  curl -L -o $PREFIX/bin/cloudflared https://github.com/cloudflare/cloudflared/releases/latest/download/cloudflared-linux-arm64 && chmod +x $PREFIX/bin/cloudflared'
  exit 1
}

termux-wake-lock 2>/dev/null || true

nohup python3 -m uvicorn server:app --host 127.0.0.1 --port 8000 > "$HOME/c2.log" 2>&1 &
echo $! > "$HOME/c2.pid"

nohup cloudflared tunnel --url http://127.0.0.1:8000 --no-autoupdate > "$HOME/cf.log" 2>&1 &
echo $! > "$HOME/cf.pid"

sleep 8
URL=$(grep -oE 'https://[a-z0-9-]+\.trycloudflare\.com' "$HOME/cf.log" | head -1)
if [ -z "$URL" ]; then
  echo "tunnel belum siap, cek $HOME/cf.log"
  exit 1
fi
echo "C2 panel : $URL/admin"
echo "C2 token : $TOKEN_FILE  (samakan dengan SHARED_SECRET di APK)"
echo "URL ini berubah tiap restart - rebuild APK kalau berubah."
