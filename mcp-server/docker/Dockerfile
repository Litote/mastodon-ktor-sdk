# syntax=docker/dockerfile:1

# MCP server on a JVM, over stdio. The fat jar is built by Gradle before the image (:mcp-server:dockerContext copies it
# next to this file): the image only copies it, so it is built for linux/amd64 and linux/arm64 without emulation.
# The JVM rather than the native binaries: the CIO engine of Ktor has no TLS on Kotlin/Native.
FROM eclipse-temurin:25-jre@sha256:9d77fb5aea608a432ba5d27f56955e785b8f7f2f646672f702d1c662d4de556c
ARG VERSION_NAME=main-SNAPSHOT
LABEL org.opencontainers.image.title="mastodon-mcp-server" \
      org.opencontainers.image.description="MCP server to post, read and search Mastodon statuses" \
      org.opencontainers.image.source="https://github.com/Litote/mastodon-ktor-sdk" \
      org.opencontainers.image.licenses="Apache-2.0" \
      org.opencontainers.image.version="$VERSION_NAME" \
      io.modelcontextprotocol.server.name="org.litote/mastodon-mcp-server"
COPY mastodon-mcp-server.jar /opt/mastodon-mcp-server/mastodon-mcp-server.jar
USER 65534:65534
# kotlin-logging prints its startup message on stdout, the channel of the MCP messages
ENTRYPOINT ["java", "-Dkotlin-logging.logStartupMessage=false", "-jar", "/opt/mastodon-mcp-server/mastodon-mcp-server.jar"]
