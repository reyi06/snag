package com.snag.downloader.core

import org.junit.Assert.assertEquals
import org.junit.Test

/** The quality options must select different streams, which is what the sheet promises. */
class BestVariantTest {

    private fun variant(height: Int, codec: Codec) = MediaVariant(
        kind = MediaKind.VIDEO,
        url = "https://cdn.test/${codec.name.lowercase()}-$height.mp4",
        height = height,
        width = height * 16 / 9,
        codec = codec,
    )

    private fun bundle(vararg variants: MediaVariant) = MediaBundle(
        id = "test",
        platform = SourcePlatform.YOUTUBE,
        sourceUrl = "https://www.youtube.com/watch?v=test",
        variants = variants.toList(),
    )

    @Test
    fun `h264 preference picks the h264 stream instead of a larger vp9 stream`() {
        val picked = bundle(
            variant(2160, Codec.VP9),
            variant(1080, Codec.H264),
        ).bestVariant(preferH265 = false, preferHighest = true)

        assertEquals(Codec.H264, picked?.codec)
        assertEquals(1080, picked?.height)
    }

    @Test
    fun `h265 preference picks h265 when the post offers it`() {
        val picked = bundle(
            variant(1080, Codec.H264),
            variant(1080, Codec.H265),
        ).bestVariant(preferH265 = true, preferHighest = true)

        assertEquals(Codec.H265, picked?.codec)
    }

    @Test
    fun `missing preferred codec falls back to the best available stream`() {
        val picked = bundle(variant(2160, Codec.VP9))
            .bestVariant(preferH265 = true, preferHighest = true)

        assertEquals(Codec.VP9, picked?.codec)
        assertEquals(2160, picked?.height)
    }

    @Test
    fun `smallest file stays inside the preferred codec and under 1080p`() {
        val picked = bundle(
            variant(2160, Codec.H264),
            variant(720, Codec.H264),
            variant(144, Codec.VP9),
        ).bestVariant(preferH265 = false, preferHighest = false)

        assertEquals(Codec.H264, picked?.codec)
        assertEquals(720, picked?.height)
    }
}
