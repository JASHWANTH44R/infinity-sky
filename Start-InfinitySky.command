#!/bin/zsh
set -eu
cd "${0:A:h}"
export PATH="$HOME/.local/bin:$HOME/Library/Android/sdk/platform-tools:/opt/homebrew/bin:$PATH"
if ! adb get-state >/dev/null 2>&1; then
  echo "Connect one authorized Android phone over USB or Wireless Debugging first."
  exit 1
fi
if [[ -z "${INFINITYSKY_MCP_TOKEN:-}" && ! -s "${INFINITYSKY_TOKEN_FILE:-$HOME/.infinitysky_token}" ]]; then
  read -rs 'INFINITYSKY_MCP_TOKEN?Paste your Infinity Sky MCP token locally (hidden): '
  echo
  export INFINITYSKY_MCP_TOKEN
fi
exec python3 antigem_live_listener.py "$@"
