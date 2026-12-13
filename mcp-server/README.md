# Mastodon MCP Server

Exposes Mastodon operations as [MCP](https://modelcontextprotocol.io/) tools, usable from any MCP client such as Claude Desktop or Claude Code.

Communication happens over STDIO — the server is launched as a child process by the MCP client. stdout only carries
the MCP messages: the logs go to stderr.

## Distribution

Download the native binary for your platform from the [latest release](https://github.com/Litote/mastodon-ktor-sdk/releases/latest). It needs no Java runtime:

| Platform | Release asset |
|---|---|
| Linux x64 | `mastodon-mcp-server-linux-x64` |
| Linux ARM64 | `mastodon-mcp-server-linux-arm64` |
| macOS (Apple Silicon) | `mastodon-mcp-server-macos-arm64` |
| Windows x64 | `mastodon-mcp-server-windows-x64.exe` |

On Linux and macOS, make it executable after downloading (`chmod +x mastodon-mcp-server-*`).
The macOS binary is not signed: if macOS blocks it, remove the quarantine attribute with
`xattr -d com.apple.quarantine mastodon-mcp-server-macos-arm64`.

**Fat JAR (fallback):** `mastodon-mcp-server-<version>.jar` runs on any platform with Java 17+.
Use it on platforms without a native binary (Intel Mac, Windows ARM64, other OSes or architectures),
or if the native binary does not work on your system.

The Linux native binaries use the CA certificates of the system (`ca-certificates` package on Debian and Ubuntu) to
check the certificate of the Mastodon server.

**Docker image:** `ghcr.io/litote/mastodon-mcp-server:<version>` (linux/amd64 and linux/arm64). The server is listed
in the [MCP registry](https://registry.modelcontextprotocol.io) as `org.litote/mastodon-mcp-server`, with this image.

## Environment variables

| Variable | Required | Default | Description |
|---|---|---|---|
| `MASTODON_SERVER` | yes | — | Hostname of your Mastodon instance (e.g. `mastodon.social`) |
| `MASTODON_TOKEN` | yes | — | OAuth access token |
| `MASTODON_VISIBILITY` | no | `unlisted` | Default visibility: `public`, `unlisted`, `private`, `direct` |
| `MASTODON_LANGUAGE` | no | `en` | Default ISO 639-1 language code |
| `MASTODON_SIMULATE` | no | `true` | Set to `false` to actually send to Mastodon (dry-run by default). Only affects write tools: read tools always query the server. In dry-run, images narrower than 640 px get a warning (they look pixelated in Mastodon) |

## Setup

### Claude Desktop

Edit `~/Library/Application Support/Claude/claude_desktop_config.json` (macOS) or `%APPDATA%\Claude\claude_desktop_config.json` (Windows).

**With the native binary:**

```json
{
  "mcpServers": {
    "mastodon": {
      "command": "/path/to/mastodon-mcp-server",
      "env": {
        "MASTODON_SERVER": "mastodon.social",
        "MASTODON_TOKEN": "your-access-token"
      }
    }
  }
}
```

**With the fat JAR:**

```json
{
  "mcpServers": {
    "mastodon": {
      "command": "java",
      "args": ["-jar", "/path/to/mastodon-mcp-server-<version>.jar"],
      "env": {
        "MASTODON_SERVER": "mastodon.social",
        "MASTODON_TOKEN": "your-access-token"
      }
    }
  }
}
```

**With the Docker image:**

```json
{
  "mcpServers": {
    "mastodon": {
      "command": "docker",
      "args": ["run", "--rm", "-i", "-e", "MASTODON_SERVER", "-e", "MASTODON_TOKEN", "ghcr.io/litote/mastodon-mcp-server"],
      "env": {
        "MASTODON_SERVER": "mastodon.social",
        "MASTODON_TOKEN": "your-access-token"
      }
    }
  }
}
```

`send_media_status` reads files of the container: mount their directory at the same path, for example
`"-v", "/home/me/Pictures:/home/me/Pictures:ro"` before the image name.

### Claude Code

Register the server for all your projects (stored in `~/.claude.json`):

```bash
claude mcp add --scope user \
  --env MASTODON_SERVER=mastodon.social \
  --env MASTODON_TOKEN=your-access-token \
  mastodon -- /path/to/mastodon-mcp-server
```

Or declare it in the `.mcp.json` file at the root of a project. This file is meant to be committed:
do not write your token there unless the file stays local.

```json
{
  "mcpServers": {
    "mastodon": {
      "command": "/path/to/mastodon-mcp-server",
      "env": {
        "MASTODON_SERVER": "mastodon.social",
        "MASTODON_TOKEN": "your-access-token"
      }
    }
  }
}
```

With the fat JAR, replace `/path/to/mastodon-mcp-server` with `java -jar /path/to/mastodon-mcp-server-<version>.jar`
on the command line, or use `"command": "java"` and `"args": ["-jar", "/path/to/mastodon-mcp-server-<version>.jar"]` in `.mcp.json`.

## Available tools

Each tool declares a title and [annotations](https://modelcontextprotocol.io/specification/2025-06-18/server/tools#tool-annotations)
(read tools are read-only and idempotent, `delete_status` is destructive), and the server sends instructions at
initialization explaining how the tools chain together (the `(id: ...)` shown by read tools is the `in_reply_to_id`
or the `id` of `delete_status`).

### `send_text_status`

Post a plain-text status to Mastodon. Returns the URL of the posted status. Not idempotent: each call posts a new status.

| Parameter | Type | Required | Description |
|---|---|---|---|
| `text` | string | yes | Content of the status |
| `visibility` | string | no | `public`, `unlisted`, `private`, or `direct` (overrides `MASTODON_VISIBILITY`) |
| `language` | string | no | ISO 639-1 language code, e.g. `fr` (overrides `MASTODON_LANGUAGE`) |
| `spoiler_text` | string | no | Content warning shown before the status |
| `in_reply_to_id` | string | no | ID of the status to reply to |

**Example prompt:**

> Post to Mastodon: "Hello from Claude!"

### `send_media_status`

Post a status with 1 to 4 media attachments read from local files (`jpg`, `jpeg`, `png`, `gif`, `webp`, `mp4`, `mov`).
Waits until Mastodon has processed the media (up to 60 seconds) before posting. Returns the URL of the posted status.

| Parameter | Type | Required | Description |
|---|---|---|---|
| `files` | string[] | yes | Absolute paths of 1 to 4 local files |
| `descriptions` | string[] | no | Alt text of each attachment, in the same order as `files` |
| `text` | string | no | Content of the status |
| `visibility` | string | no | `public`, `unlisted`, `private`, or `direct` (overrides `MASTODON_VISIBILITY`) |
| `language` | string | no | ISO 639-1 language code (overrides `MASTODON_LANGUAGE`) |
| `spoiler_text` | string | no | Content warning shown before the status |
| `in_reply_to_id` | string | no | ID of the status to reply to |

### `delete_status`

Permanently delete a status posted by the authenticated user (destructive, cannot be undone).

| Parameter | Type | Required | Description |
|---|---|---|---|
| `id` | string | yes | ID of the status to delete |

### `get_home_timeline`

Read the most recent statuses of the home timeline as plain text (author, date, text, URL and ID).

| Parameter | Type | Required | Description |
|---|---|---|---|
| `limit` | integer | no | Number of statuses, 1 to 40 (default 20) |

### `get_notifications`

Read the most recent notifications (type, author, date and related status).

| Parameter | Type | Required | Description |
|---|---|---|---|
| `limit` | integer | no | Number of notifications, 1 to 40 (default 20) |

### `search`

Search accounts, statuses and hashtags.

| Parameter | Type | Required | Description |
|---|---|---|---|
| `query` | string | yes | Text to search for |
| `type` | string | no | `accounts`, `statuses`, or `hashtags` (all kinds when omitted) |
| `limit` | integer | no | Maximum number of results per kind, 1 to 40 (default 20) |

## Building from source

```bash
# Native binary (Linux x64)
./gradlew :mcp-server:linkReleaseExecutableLinuxX64
# → mcp-server/build/bin/linuxX64/releaseExecutable/mcp-server.kexe

# Fat JAR (JVM)
./gradlew :mcp-server:shadowJar
# → mcp-server/build/libs/mastodon-mcp-server-<version>.jar
```
