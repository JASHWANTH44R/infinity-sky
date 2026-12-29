#!/usr/bin/env sh
# 1-Tap Universal Pairing Script for Infinity Sky MCP -> AntiGem (Phone & PC)
# Run inside AntiGem's built-in Linux terminal (ai.antigem / ai.antidev) or on PC (with adb forward tcp:8789 tcp:8789).
set -e

INFINITYSKY_URL="${INFINITYSKY_URL:-http://127.0.0.1:8789/mcp}"
INFINITYSKY_HEALTH_URL="${INFINITYSKY_URL%/mcp}/health"
INFINITYSKY_TOKEN="${1:-${INFINITYSKY_TOKEN:-}}"

if [ -z "$INFINITYSKY_TOKEN" ]; then
  echo "Usage: ./pair_antigem_all_agents.sh <sk_bearer_token_from_infinitysky_app>"
  exit 1
fi

echo "🔗 Pairing Infinity Sky ($INFINITYSKY_URL) across all AntiGem agents..."

# 1. Antigravity (agy)
mkdir -p "$HOME/.gemini/config"
if command -v agy >/dev/null 2>&1; then
  agy mcp add --header "Authorization: Bearer $INFINITYSKY_TOKEN" infinitysky "$INFINITYSKY_URL" 2>/dev/null || true
  echo "  [OK] Antigravity (agy) registered"
fi

# 2. Claude Code (mandatory type=http)
if command -v claude >/dev/null 2>&1; then
  claude mcp remove -s user infinitysky >/dev/null 2>&1 || true
  claude mcp add -s user --transport http infinitysky "$INFINITYSKY_URL" --header "Authorization: Bearer $INFINITYSKY_TOKEN" || true
  echo "  [OK] Claude Code registered (type=http)"
fi

# 3. OpenCode (type=remote, oauth=false)
if command -v opencode >/dev/null 2>&1; then
  opencode mcp add infinitysky --url "$INFINITYSKY_URL" --header "Authorization=Bearer $INFINITYSKY_TOKEN" 2>/dev/null || true
  echo "  [OK] OpenCode registered"
fi

# 4. Codex (~/.codex/config.toml direct block because codex mcp add has no static --header flag)
mkdir -p "$HOME/.codex"
CODEX_CFG="$HOME/.codex/config.toml"
if [ -f "$CODEX_CFG" ]; then
  awk '/^\[mcp_servers\.infinitysky\]/{skip=1; next} /^\[/{skip=0} !skip' "$CODEX_CFG" > "$CODEX_CFG.tmp" && mv "$CODEX_CFG.tmp" "$CODEX_CFG"
fi
printf '\n[mcp_servers.infinitysky]\nurl = "%s"\nenabled = true\nhttp_headers = { "Authorization" = "Bearer %s" }\n' "$INFINITYSKY_URL" "$INFINITYSKY_TOKEN" >> "$CODEX_CFG"
echo "  [OK] Codex config.toml updated"

# 5. DeepSeek Harness (dsh) snippet output
mkdir -p "$HOME/.dsh"
cat > "$HOME/.dsh/infinitysky-mcp-snippet.yml" <<EOF
- id: mcp-infinitysky
  name: '@deepseek-ai/dsh-mcp-client'
  config:
    serverName: infinitysky
    transport: streamable-http
    url: $INFINITYSKY_URL
    headers:
      Authorization: 'Bearer $INFINITYSKY_TOKEN'
EOF
echo "  [OK] DeepSeek Harness snippet written to ~/.dsh/infinitysky-mcp-snippet.yml"

echo "✅ Done! Checking Infinity Sky health endpoint..."
curl -sS -H "Authorization: Bearer $INFINITYSKY_TOKEN" "$INFINITYSKY_HEALTH_URL" || echo "Note: Open Infinity Sky on your phone (or run 'adb forward tcp:8789 tcp:8789' on PC) to reach $INFINITYSKY_HEALTH_URL."
echo ""
