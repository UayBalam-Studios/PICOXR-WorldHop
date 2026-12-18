package com.uaybalam.worldhop.debug

import android.annotation.SuppressLint
import android.net.Uri
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.uaybalam.worldhop.debug.probes.PROBE_URL
import com.uaybalam.worldhop.log.GhLog
import com.uaybalam.worldhop.platform.ContainerIds
import com.uaybalam.worldhop.ui.common.ContainerLifecycle
import com.uaybalam.worldhop.ui.common.probeContainerSize

/** The `webprobe` window's size (Phase 1, §5.4). */
val WEBPROBE_WIDTH = 1024.dp
val WEBPROBE_HEIGHT = 768.dp

/**
 * Phase 1 WebView probe (task 9, OQ-02): a WebView in an AndroidView loading the probe URL, logging
 * `probe_webview ok load_ms` once the main frame finishes or fails. Debug builds only (D-29).
 */
@Composable
fun WebProbeWindow(modifier: Modifier = Modifier) {
    ContainerLifecycle(container = ContainerIds.WEBPROBE)
    val startMs = remember { android.os.SystemClock.elapsedRealtime() }
    AndroidView(
        modifier = modifier.fillMaxSize().probeContainerSize(ContainerIds.WEBPROBE),
        factory = { context -> probeWebView(context, startMs) },
    )
}

@SuppressLint("SetJavaScriptEnabled")
private fun probeWebView(context: android.content.Context, startMs: Long) =
    WebView(context).apply {
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        webViewClient = ProbeClient(startMs)
        loadUrl(PROBE_URL)
    }

private class ProbeClient(private val startMs: Long) : WebViewClient() {
    private var reported = false

    override fun onPageFinished(view: WebView, url: String) {
        if (reported) return
        reported = true
        GhLog.evt(
            "probe_webview",
            "ok" to true,
            "load_ms" to android.os.SystemClock.elapsedRealtime() - startMs,
            "host" to Uri.parse(url).host,
        )
    }

    override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
        if (!request.isForMainFrame || reported) return
        reported = true
        GhLog.evt("probe_webview", "ok" to false, "reason" to error.description?.toString())
    }
}
