package com.snag.downloader.data

import android.webkit.CookieManager

/**
 * The Instagram web session lives in Android's WebView cookie store. Snag never sees the
 * password and never copies the session into preferences; it only checks whether the
 * browser session is present and forwards it to the extractor that needs it.
 */
object InstagramSession {

    private const val ORIGIN = "https://www.instagram.com/"

    fun hasSession(): Boolean = cookieHeader() != null

    /** Cookies for a signed-in session, or null while the user is not signed in. */
    fun cookieHeader(): String? = readCookies()?.takeIf(::isSignedInCookie)

    fun flush() {
        runCatching { CookieManager.getInstance().flush() }
    }

    /** Expires only Instagram's cookies, so a TikTok session in the same store survives. */
    fun signOut() {
        runCatching {
            val manager = CookieManager.getInstance()
            readCookies().orEmpty()
                .split(';')
                .map { it.trim().substringBefore('=') }
                .filter { it.isNotBlank() }
                .forEach { name -> manager.setCookie(ORIGIN, "$name=; Max-Age=0; Path=/") }
            manager.flush()
        }
    }

    private fun readCookies(): String? = runCatching {
        CookieManager.getInstance().getCookie(ORIGIN).orEmpty()
    }.getOrNull()?.takeIf { it.isNotBlank() }

    /** `sessionid` is issued only after a real login; a visitor gets none. */
    private fun isSignedInCookie(cookie: String): Boolean =
        cookie.split(';').any { it.trim().startsWith("sessionid=") }
}
