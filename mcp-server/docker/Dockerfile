# syntax=docker/dockerfile:1

# MCP server on a JVM, over stdio. The fat jar is built by Gradle before the image (:mcp-server:dockerContext copies it
# next to this file): the image only copies it, so it is built for linux/amd64 and linux/arm64 without emulation.
# The JVM rather than the native binaries: one fat jar for both architectures, built once on the runner.
FROM eclipse-temurin:25-jre@sha256:daac5882d913911e9e6a8636545b89fa774963a97a2f18f57825d288246ff15a
ARG VERSION_NAME=main-SNAPSHOT
LABEL org.opencontainers.image.title="mastodon-mcp-server" \
      org.opencontainers.image.description="MCP server to post, read and search Mastodon statuses" \
      org.opencontainers.image.source="https://github.com/Litote/mastodon-ktor-sdk" \
      org.opencontainers.image.licenses="Apache-2.0" \
      org.opencontainers.image.version="$VERSION_NAME" \
      io.modelcontextprotocol.server.name="org.litote/mastodon-mcp-server"
COPY mastodon-mcp-server.jar /opt/mastodon-mcp-server/mastodon-mcp-server.jar
USER 65534:65534
ENTRYPOINT ["java", "-jar", "/opt/mastodon-mcp-server/mastodon-mcp-server.jar"]
