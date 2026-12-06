#!/usr/bin/env bash
# Starts the MCP server of the given image over stdio, then checks that it answers initialize and lists its tools.
# No call reaches Mastodon: the token is a placeholder.
set -euo pipefail

image="${1:?usage: smoke-test.sh <image>}"

requests='{"jsonrpc":"2.0","id":1,"method":"initialize","params":{"protocolVersion":"2025-06-18","capabilities":{},"clientInfo":{"name":"smoke-test","version":"1"}}}
{"jsonrpc":"2.0","method":"notifications/initialized"}
{"jsonrpc":"2.0","id":2,"method":"tools/list"}'

# stdin stays open until the answers are read: the server stops at its end
output=$( (printf '%s\n' "$requests"; sleep 15) |
  timeout 30 docker run --rm -i -e MASTODON_SERVER=mastodon.example -e MASTODON_TOKEN=smoke-test "$image" 2>/dev/null |
  head -n 2 || true)

echo "$output"
jq -se '
  (map(select(.id == 1)) | first | .result.serverInfo.name == "mastodon-mcp-server") and
  (map(select(.id == 2)) | first | [.result.tools[].name] | index("send_text_status") != null)
' <<< "$output" > /dev/null || {
  echo "::error::$image does not answer as an MCP server"
  exit 1
}
echo "$image answers as an MCP server"
