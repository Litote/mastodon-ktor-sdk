package org.litote.mastodon.ktor.sdk.send

/**
 * Width (in pixels) under which an image looks pixelated in the Mastodon web interface, which stretches an image
 * to the width of the timeline column whatever its real size.
 */
internal const val MIN_RECOMMENDED_IMAGE_WIDTH: Int = 640

/**
 * Size in pixels of an image attachment, as stored in its file (EXIF orientation is ignored).
 *
 * @property width Width in pixels.
 * @property height Height in pixels.
 */
public data class ImageDimensions(
    val width: Int,
    val height: Int,
)

private val PNG_SIGNATURE = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)
private const val JPEG_MARKER = 0xFF
private const val JPEG_SOI = 0xD8
private const val JPEG_FRAME_FIRST = 0xC0
private const val JPEG_FRAME_LAST = 0xCF
private const val JPEG_DHT = 0xC4
private const val JPEG_JPG = 0xC8
private const val JPEG_DAC = 0xCC
private const val WEBP_CHUNK_OFFSET = 12
private const val WEBP_DATA_OFFSET = 20
private const val VP8L_SIGNATURE = 0x2F
private const val FOURTEEN_BITS = 0x3FFF

/**
 * Reads the size of a PNG, GIF, JPEG or WebP image from the header of [bytes], or returns `null` for any other or
 * truncated content.
 */
internal fun imageDimensions(bytes: ByteArray): ImageDimensions? =
    when {
        bytes.startsWith(PNG_SIGNATURE) -> pngDimensions(bytes)
        bytes.startsWith("GIF8".encodeToByteArray()) -> gifDimensions(bytes)
        bytes.u8(0) == JPEG_MARKER && bytes.u8(1) == JPEG_SOI -> jpegDimensions(bytes)
        bytes.startsWith("RIFF".encodeToByteArray()) && bytes.ascii(8, 4) == "WEBP" -> webpDimensions(bytes)
        else -> null
    }

private fun pngDimensions(bytes: ByteArray): ImageDimensions? =
    if (bytes.size >= 24 && bytes.ascii(12, 4) == "IHDR") {
        ImageDimensions(bytes.u32be(16), bytes.u32be(20))
    } else {
        null
    }

private fun gifDimensions(bytes: ByteArray): ImageDimensions? =
    if (bytes.size >= 10) ImageDimensions(bytes.u16le(6), bytes.u16le(8)) else null

private fun jpegDimensions(bytes: ByteArray): ImageDimensions? {
    var offset = 2
    while (offset + 4 <= bytes.size) {
        if (bytes.u8(offset) != JPEG_MARKER) return null
        val marker = bytes.u8(offset + 1)
        when {
            marker == JPEG_MARKER -> {
                // fill byte before a marker
                offset++
            }

            marker in JPEG_FRAME_FIRST..JPEG_FRAME_LAST && marker != JPEG_DHT && marker != JPEG_JPG &&
                marker != JPEG_DAC -> {
                return if (offset + 9 <= bytes.size) {
                    ImageDimensions(width = bytes.u16be(offset + 7), height = bytes.u16be(offset + 5))
                } else {
                    null
                }
            }

            else -> {
                offset += 2 + bytes.u16be(offset + 2)
            }
        }
    }
    return null
}

private fun webpDimensions(bytes: ByteArray): ImageDimensions? {
    val data = WEBP_DATA_OFFSET
    val headerSize =
        when (bytes.ascii(WEBP_CHUNK_OFFSET, 4)) {
            "VP8L" -> 5
            else -> 10
        }
    if (bytes.size < data + headerSize) return null
    return when (bytes.ascii(WEBP_CHUNK_OFFSET, 4)) {
        "VP8 " -> {
            ImageDimensions(bytes.u16le(data + 6) and FOURTEEN_BITS, bytes.u16le(data + 8) and FOURTEEN_BITS)
        }

        "VP8L" -> {
            if (bytes.u8(data) != VP8L_SIGNATURE) return null
            val bits = bytes.u32le(data + 1)
            ImageDimensions((bits and FOURTEEN_BITS) + 1, ((bits ushr 14) and FOURTEEN_BITS) + 1)
        }

        "VP8X" -> {
            ImageDimensions(bytes.u24le(data + 4) + 1, bytes.u24le(data + 7) + 1)
        }

        else -> {
            null
        }
    }
}

private fun ByteArray.startsWith(prefix: ByteArray): Boolean = size >= prefix.size && prefix.indices.all { this[it] == prefix[it] }

private fun ByteArray.ascii(
    offset: Int,
    length: Int,
): String? = if (offset + length <= size) decodeToString(offset, offset + length) else null

private fun ByteArray.u8(offset: Int): Int = if (offset < size) this[offset].toInt() and 0xFF else -1

private fun ByteArray.u16be(offset: Int): Int = (u8(offset) shl 8) or u8(offset + 1)

private fun ByteArray.u16le(offset: Int): Int = u8(offset) or (u8(offset + 1) shl 8)

private fun ByteArray.u24le(offset: Int): Int = u16le(offset) or (u8(offset + 2) shl 16)

private fun ByteArray.u32be(offset: Int): Int = (u16be(offset) shl 16) or u16be(offset + 2)

private fun ByteArray.u32le(offset: Int): Int = u16le(offset) or (u16le(offset + 2) shl 16)
