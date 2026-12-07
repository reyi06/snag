package com.snag.downloader.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/** Guards the identity rules clipboard auto-save relies on to save a link only once. */
class UrlIdentityTest {

    @Test
    fun `youtube watch links differ by video and ignore tracking parameters`() {
        val first = UrlIdentity.of("https://www.youtube.com/watch?v=dQw4w9WgXcQ")
        val same = UrlIdentity.of("https://m.youtube.com/watch?v=dQw4w9WgXcQ&utm_source=x")
        val other = UrlIdentity.of("https://www.youtube.com/watch?v=aaaaaaaaaaa")

        assertEquals(first, same)
        assertNotEquals(first, other)
    }

    @Test
    fun `short and long youtube links share an identity`() {
        assertEquals(
            UrlIdentity.of("https://www.youtube.com/watch?v=dQw4w9WgXcQ"),
            UrlIdentity.of("https://youtu.be/dQw4w9WgXcQ?list=PL123"),
        )
    }

    @Test
    fun `tiktok video ids survive share parameters`() {
        val first = UrlIdentity.of("https://www.tiktok.com/@someone/video/7311223344556677889")
        val same = UrlIdentity.of(
            "https://www.tiktok.com/@someone/video/7311223344556677889?is_from_webapp=1&sender_device=pc",
        )
        val other = UrlIdentity.of("https://www.tiktok.com/@someone/video/7311000000000000000")

        assertEquals(first, same)
        assertNotEquals(first, other)
    }

    @Test
    fun `instagram post ids survive share parameters`() {
        val first = UrlIdentity.of("https://www.instagram.com/reel/CxAbCdEfGhI/")
        val same = UrlIdentity.of("https://www.instagram.com/reel/CxAbCdEfGhI/?igsh=abc")
        val other = UrlIdentity.of("https://www.instagram.com/reel/CzOtherCode/")

        assertEquals(first, same)
        assertNotEquals(first, other)
    }

    @Test
    fun `unparseable input still yields a stable identity`() {
        assertEquals(UrlIdentity.of("not a url"), UrlIdentity.of("not a url"))
    }
}
