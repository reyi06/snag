package com.snag.downloader.ui

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.view.View
import android.webkit.CookieManager
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.snag.downloader.SnagApp
import com.snag.downloader.core.Http
import com.snag.downloader.data.InstagramSession
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

/**
 * Opens Instagram's own login page. The app only observes the resulting web session;
 * the password is typed into Instagram's page and never reaches Snag.
 */
class InstagramLoginActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            SnagTheme {
                InstagramLoginScreen(
                    onClose = {
                        setResult(RESULT_CANCELED)
                        finish()
                    },
                    onSignedIn = {
                        setResult(RESULT_OK)
                        finish()
                    },
                )
            }
        }
    }
}

@Composable
fun rememberInstagramSignIn(onSignedIn: () -> Unit): () -> Unit {
    val context = LocalContext.current
    val launcher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result: ActivityResult ->
        if (result.resultCode == Activity.RESULT_OK) onSignedIn()
    }
    return remember(launcher, context) {
        { launcher.launch(Intent(context, InstagramLoginActivity::class.java)) }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun InstagramLoginScreen(
    onClose: () -> Unit,
    onSignedIn: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val colors = snagColors()
    var loading by remember { mutableStateOf(true) }
    var webView by remember { mutableStateOf<WebView?>(null) }

    // Instagram signs in through redirects and in-page forms, so the URL is not a signal.
    // The cookie store is: poll it and finish as soon as a session appears.
    LaunchedEffect(Unit) {
        while (isActive) {
            if (InstagramSession.hasSession()) {
                InstagramSession.flush()
                onSignedIn()
                break
            }
            delay(800)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webView?.let { view ->
                view.stopLoading()
                view.destroy()
            }
            webView = null
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onClose) {
                Icon(
                    Icons.Rounded.Close,
                    contentDescription = "Close",
                    tint = scheme.onSurface,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(Modifier.weight(1f)) {
                Text("Sign in to Instagram", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Used only to save posts your account can already see.",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                )
            }
        }
        if (loading) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().size(2.dp),
                color = colors.accent,
                trackColor = scheme.surfaceVariant,
            )
        }

        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        // Instagram's mobile web login renders a blank shell inside a
                        // WebView here; its desktop page is a plain form and does render.
                        userAgentString = Http.UA_DESKTOP
                        mediaPlaybackRequiresUserGesture = true
                        allowFileAccess = false
                        allowContentAccess = false
                        setSupportMultipleWindows(false)
                        javaScriptCanOpenWindowsAutomatically = false
                        mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                        useWideViewPort = true
                        loadWithOverviewMode = true
                        builtInZoomControls = false
                        displayZoomControls = false
                    }
                    setBackgroundColor(Color.WHITE)
                    CookieManager.getInstance().setAcceptCookie(true)
                    CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                    isVerticalScrollBarEnabled = false
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?,
                        ): Boolean = handToSystem(request?.url?.toString())

                        override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean =
                            handToSystem(url)

                        override fun onPageFinished(view: WebView?, url: String?) {
                            loading = false
                            CookieManager.getInstance().flush()
                        }

                        override fun onReceivedError(
                            view: WebView?,
                            request: WebResourceRequest?,
                            error: android.webkit.WebResourceError?,
                        ) {
                            if (request?.isForMainFrame != false) loading = false
                        }
                    }
                    loadUrl(LOGIN_URL)
                    webView = this
                }
            },
            update = { view -> webView = view },
        )
    }
}

/** Instagram links out to app stores and mail clients; those must not open inside Snag. */
private fun handToSystem(url: String?): Boolean {
    val scheme = url?.let { Uri.parse(it).scheme }?.lowercase()
    return scheme != null && scheme != "https" && scheme != "http"
}

private const val LOGIN_URL = "https://www.instagram.com/accounts/login/"
