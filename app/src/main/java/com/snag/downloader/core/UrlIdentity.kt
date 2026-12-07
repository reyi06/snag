package com.snag.downloader.core

import java.net.URI

/**
 * Stable identity for one link: `tiktok:7311…`, `youtube:dQw4w9WgXcQ`, `instagram:reel/AbC`.
 *
 * Used to make clipboard auto-save download a link once. Normalising the URL string is not
 * enough: every YouTube watch URL differs only in `?v=`, so stripping the query makes
 * unrelated videos identical, while TikTok and Instagram keep the id in the path. Each
 * platform is read where its id actually lives.
 */
object UrlIdentity {

    fun of(url: String): String {
        val trimmed = url.trim()
        val uri = runCatching { URI(trimmed) }.getOrNull() ?: return "raw:$trimmed"
        val host = uri.host.orEmpty().lowercase()
        val path = uri.path.orEmpty().trimEnd('/')
        val query = uri.query.orEmpty().split('&').filter { it.isNotEmpty() }

        return when (UrlParser.classify(trimmed)) {
            SourcePlatform.TIKTOK -> "tiktok:" + tiktok(host, path)
            SourcePlatform.YOUTUBE -> "youtube:" + youtube(host, path, query)
            SourcePlatform.INSTAGRAM -> "instagram:" + instagram(path)
            SourcePlatform.FACEBOOK -> "facebook:" + facebook(host, path, query)
            // An unknown host keeps its query: there the query may *be* the id.
            SourcePlatform.GENERIC, SourcePlatform.UNKNOWN ->
                "web:$host$path" + if (query.isEmpty()) "" else "?" + query.joinToString("&")
        }
    }

    private fun tiktok(host: String, path: String): String {
        videoPath.find(path)?.let { return it.groupValues[1] }
        // vt./vm. share links carry an opaque code, which is all there is to compare.
        if (host.startsWith("vt.") || host.startsWith("vm.")) {
            return path.trim('/').ifEmpty { path }
        }
        return path.ifEmpty { "/" }
    }

    private fun youtube(host: String, path: String, query: List<String>): String {
        query.firstOrNull { it.startsWith("v=") }
            ?.substringAfter('=')
            ?.takeIf { it.isNotBlank() }
            ?.let { return it }
        val segment = if (host.endsWith("youtu.be")) {
            path.trim('/')
        } else {
            videoPath.find(path)?.groupValues?.get(1).orEmpty()
        }
        return segment.ifBlank { path.ifEmpty { "/" } }
    }

    private fun instagram(path: String): String =
        postPath.find(path)?.let { "${it.groupValues[1]}/${it.groupValues[2]}" }
            ?: path.ifEmpty { "/" }

    private fun facebook(host: String, path: String, query: List<String>): String {
        query.firstOrNull { it.startsWith("v=") }
            ?.substringAfter('=')
            ?.takeIf { it.isNotBlank() }
            ?.let { return it }
        videoPath.find(path)?.let { return it.groupValues[1] }
        if (host == "fb.watch") return path.trim('/').ifEmpty { path }
        return path.ifEmpty { "/" }
    }

    private val videoPath = Regex("""/(?:video|photo|videos|reel|reels|shorts|embed|live|v)/([^/]+)""")
    private val postPath = Regex("""^/(p|reel|reels|tv)/([A-Za-z0-9_-]+)""")
}
