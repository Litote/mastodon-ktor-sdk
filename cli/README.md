# Mastodon CLI

Command-line tools to post statuses to Mastodon, built on top of `sdk:send`.

## Using the CLI outside this project

Download the native binary for your platform from the [latest release](https://github.com/Litote/mastodon-ktor-sdk/releases/latest). It needs no Java runtime:

| Platform | Release asset |
|---|---|
| Linux x64 | `mastodon-cli-linux-x64` |
| Linux ARM64 | `mastodon-cli-linux-arm64` |
| macOS (Apple Silicon) | `mastodon-cli-macos-arm64` |
| Windows x64 | `mastodon-cli-windows-x64.exe` |

The Linux native binaries use the CA certificates of the system (`ca-certificates` package on Debian and Ubuntu) to
check the certificate of the Mastodon server.

On Linux and macOS, make it executable and put it on your `PATH` under the name `mastodon-cli`:

```bash
chmod +x mastodon-cli-linux-x64
mv mastodon-cli-linux-x64 ~/bin/mastodon-cli
mastodon-cli send-text --server mastodon.social --token <token> "Hello from the terminal!"
```

The macOS binary is not signed: if macOS blocks it, remove the quarantine attribute with
`xattr -d com.apple.quarantine mastodon-cli-macos-arm64`.

**Fat JAR (fallback):** `mastodon-cli-<version>.jar` runs on any platform with Java 17+.
Use it on platforms without a native binary (Intel Mac, Windows ARM64, other OSes or architectures),
or if the native binary does not work on your system:

```bash
java -jar mastodon-cli-<version>.jar send-text \
  --server mastodon.social --token <token> "Hello from the terminal!"
```

**Available commands:**

| Command | Description |
|---|---|
| `send-text` | Post a plain-text status |
| `send-media` | Post a status with media attachments |

> **Tip (fat JAR):** create a shell alias to avoid repeating the `java -jar` prefix:
> ```bash
> alias mastodon-cli='java -jar ~/bin/mastodon-cli-<version>.jar'
> ```

---

## Building from source

```bash
# Native binary (Linux x64) → cli/build/bin/linuxX64/releaseExecutable/mastodon-cli.kexe
./gradlew :cli:linkReleaseExecutableLinuxX64

# Fat JAR → cli/build/libs/mastodon-cli-<version>.jar
./gradlew :cli:shadowJar
java -jar cli/build/libs/mastodon-cli-<version>.jar send-text --server mastodon.social --token <token> "Hello!"
```

The examples below use `mastodon-cli` for any of these distributions.

## send-text — post a text status

```
mastodon-cli send-text --server mastodon.example.com --token <token> [--visibility unlisted] [--language en] [--simulate] <status text...>
```

| Option | Default | Description |
|---|---|---|
| `--server` | required | FQDN of the Mastodon instance |
| `--token` | required | OAuth access token |
| `--visibility` | `unlisted` | `public`, `unlisted`, `private`, `direct` |
| `--language` | `en` | ISO 639 language code |
| `--simulate` | — | Log what would be posted without actually sending (and warn about images narrower than 640 px, which look pixelated in Mastodon) |

Example:

```
mastodon-cli send-text --server mastodon.social --token xxxx --visibility public Hello from Kotlin!
```

Simulate (no network call):

```
mastodon-cli send-text --server mastodon.social --token xxxx --simulate Hello from Kotlin!
```

## send-media — post a status with media attachments

```
mastodon-cli send-media --server mastodon.example.com --token <token> [--visibility unlisted] [--language en] [--simulate] <status> <file1> [desc1] [<file2> [desc2 [<file3> [desc3 [<file4> [desc4]]]]]]
```

Supports up to 4 media attachments. Each file can optionally be followed by an alt-text description. File vs. description is detected automatically: if the next argument is a readable file it is treated as the next media file, otherwise as a description.

Supported formats: `jpg`, `jpeg`, `png`, `gif`, `webp`, `mp4`, `mov`.

| Option | Default | Description |
|---|---|---|
| `--server` | required | FQDN of the Mastodon instance |
| `--token` | required | OAuth access token |
| `--visibility` | `unlisted` | `public`, `unlisted`, `private`, `direct` |
| `--language` | `en` | ISO 639 language code |
| `--simulate` | — | Log what would be posted without actually sending |

Example:

```
mastodon-cli send-media --server mastodon.social --token xxxx 'My caption' photo1.jpg 'Alt text 1' photo2.png
```

Simulate (no network call, shows attachment paths, alt texts and file sizes):

```
mastodon-cli send-media --server mastodon.social --token xxxx --simulate 'My caption' photo1.jpg 'Alt text 1'
```
