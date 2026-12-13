package org.litote.mastodon.ktor.sdk.send

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ImageDimensionsTest {
    private fun bytes(vararg values: Int): ByteArray = ByteArray(values.size) { values[it].toByte() }

    private fun png(
        width: Int,
        height: Int,
    ): ByteArray =
        bytes(0x89, 'P'.code, 'N'.code, 'G'.code, 0x0D, 0x0A, 0x1A, 0x0A) +
            bytes(0, 0, 0, 13, 'I'.code, 'H'.code, 'D'.code, 'R'.code) +
            bigEndian32(width) +
            bigEndian32(height) +
            bytes(8, 6, 0, 0, 0)

    private fun bigEndian32(value: Int): ByteArray = bytes(value ushr 24, value ushr 16, value ushr 8, value)

    @Test
    fun `GIVEN a PNG WHEN imageDimensions THEN returns its size`() {
        assertEquals(ImageDimensions(128, 64), imageDimensions(png(128, 64)))
    }

    @Test
    fun `GIVEN a GIF WHEN imageDimensions THEN returns its size`() {
        val gif = "GIF89a".encodeToByteArray() + bytes(0x2C, 0x01, 0x90, 0x00) + bytes(0, 0, 0)

        assertEquals(ImageDimensions(300, 144), imageDimensions(gif))
    }

    @Test
    fun `GIVEN a JPEG with segments before the frame WHEN imageDimensions THEN returns the frame size`() {
        val jpeg =
            bytes(0xFF, 0xD8) +
                // APP0 segment of length 4 (2 bytes of data)
                bytes(0xFF, 0xE0, 0x00, 0x04, 0x00, 0x00) +
                // DHT is not a frame, despite being in the 0xC0..0xCF range
                bytes(0xFF, 0xC4, 0x00, 0x02) +
                // SOF2 (progressive): length, precision, height 480, width 640
                bytes(0xFF, 0xC2, 0x00, 0x11, 0x08, 0x01, 0xE0, 0x02, 0x80, 0x03)

        assertEquals(ImageDimensions(640, 480), imageDimensions(jpeg))
    }

    private fun riff(
        chunk: String,
        payload: ByteArray,
    ): ByteArray =
        "RIFF".encodeToByteArray() + bytes(0, 0, 0, 0) + "WEBP".encodeToByteArray() +
            chunk.encodeToByteArray() + bytes(payload.size, 0, 0, 0) + payload

    @Test
    fun `GIVEN a lossy WebP WHEN imageDimensions THEN returns its size`() {
        val payload = bytes(0, 0, 0, 0x9D, 0x01, 0x2A, 0x20, 0x03, 0x58, 0x02)

        assertEquals(ImageDimensions(800, 600), imageDimensions(riff("VP8 ", payload)))
    }

    @Test
    fun `GIVEN a lossless WebP WHEN imageDimensions THEN returns its size`() {
        // width - 1 = 99 on 14 bits, height - 1 = 49 on the next 14 bits
        val bits = 99 or (49 shl 14)
        val payload = bytes(0x2F, bits, bits ushr 8, bits ushr 16, bits ushr 24)

        assertEquals(ImageDimensions(100, 50), imageDimensions(riff("VP8L", payload)))
    }

    @Test
    fun `GIVEN an extended WebP WHEN imageDimensions THEN returns the canvas size`() {
        // flags, reserved, canvas width - 1 = 1999, canvas height - 1 = 999 (24 bits each)
        val payload = bytes(0, 0, 0, 0, 0xCF, 0x07, 0x00, 0xE7, 0x03, 0x00)

        assertEquals(ImageDimensions(2000, 1000), imageDimensions(riff("VP8X", payload)))
    }

    @Test
    fun `GIVEN unknown or truncated content WHEN imageDimensions THEN returns null`() {
        assertNull(imageDimensions("not an image".encodeToByteArray()))
        assertNull(imageDimensions(ByteArray(0)))
        assertNull(imageDimensions(png(128, 128).copyOf(20)))
        assertNull(imageDimensions(bytes(0xFF, 0xD8, 0xFF, 0xE0, 0x00, 0x40)))
        assertNull(imageDimensions(riff("VP8X", bytes(0, 0, 0, 0))))
        assertNull(imageDimensions(riff("VP8L", bytes(0x00, 0, 0, 0, 0))))
    }

    @Test
    fun `GIVEN dimensions WHEN AttachmentInfo warning THEN only narrow images are reported`() {
        val small = AttachmentInfo(10, "image/png", null, ImageDimensions(128, 128))
        val large = AttachmentInfo(10, "image/png", null, ImageDimensions(MIN_RECOMMENDED_IMAGE_WIDTH, 100))
        val unknown = AttachmentInfo(10, "video/mp4", null)

        assertEquals(
            "image is 128x128 px: Mastodon stretches images to the width of the timeline, " +
                "it will look pixelated (use at least $MIN_RECOMMENDED_IMAGE_WIDTH px wide)",
            small.warning,
        )
        assertNull(large.warning)
        assertNull(unknown.warning)
    }
}
