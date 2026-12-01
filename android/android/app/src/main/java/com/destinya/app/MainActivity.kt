package com.destinya.app

import android.app.Activity
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebChromeClient
import android.webkit.CookieManager
import android.webkit.PermissionRequest
import android.Manifest
import android.content.pm.PackageManager

class MainActivity : Activity() {

    private lateinit var webView: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webView = WebView(this)
        setContentView(webView)

        webView.webViewClient = WebViewClient()

        webView.webChromeClient = object : WebChromeClient() {
override fun onConsoleMessage(
    message: android.webkit.ConsoleMessage
): Boolean {
    if (message.messageLevel() ==
        android.webkit.ConsoleMessage.MessageLevel.ERROR) {
        android.widget.Toast.makeText(
            this@MainActivity,
            message.message() + " - Ligne " +
                message.lineNumber(),
            android.widget.Toast.LENGTH_LONG
        ).show()
    }
    return true
}

            override fun onPermissionRequest(request: PermissionRequest) {
                runOnUiThread {
                    if (
                        request.origin.scheme != "https" ||
                        request.origin.host != "destinya-app.pages.dev"
                    ) {
                        request.deny()
                        return@runOnUiThread
                    }

                    val allowed = request.resources.filter {
                        when (it) {
                            PermissionRequest.RESOURCE_VIDEO_CAPTURE ->
                                checkSelfPermission(Manifest.permission.CAMERA) ==
                                    PackageManager.PERMISSION_GRANTED

                            PermissionRequest.RESOURCE_AUDIO_CAPTURE ->
                                checkSelfPermission(Manifest.permission.RECORD_AUDIO) ==
                                    PackageManager.PERMISSION_GRANTED

                            else -> false
                        }
                    }

                    if (allowed.isNotEmpty()) {
                        request.grant(allowed.toTypedArray())
                    } else {
                        request.deny()
                    }
                }
            }
        }

        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.mediaPlaybackRequiresUserGesture = false

        CookieManager.getInstance().setAcceptCookie(true)

        webView.loadUrl("https://destinya-app.pages.dev/")
    }

    override fun onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }
}
