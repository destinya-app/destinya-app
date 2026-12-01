package com.destinya.demo;

import android.Manifest;
import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.content.pm.PackageManager;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebSettings;
import android.webkit.WebChromeClient;
import android.webkit.PermissionRequest;
import java.util.ArrayList;

public class MainActivity extends Activity {

    private WebView webView;
    private PermissionRequest pendingRequest;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(this);
        setContentView(webView);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);

        webView.setWebViewClient(new WebViewClient());

        webView.setWebChromeClient(new WebChromeClient() {

            @Override
            public void onPermissionRequest(PermissionRequest request) {

                runOnUiThread(() -> {

                    if (!"https://poteaudorian1-creator.github.io"
                            .equals(request.getOrigin().toString())) {
                        request.deny();
                        return;
                    }

                    if (pendingRequest != null) {
                        request.deny();
                        return;
                    }

                    ArrayList<String> permissions = new ArrayList<>();

                    for (String resource : request.getResources()) {

                        String permission;

                        if (PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(resource)) {
                            permission = Manifest.permission.CAMERA;

                        } else if (PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(resource)) {
                            permission = Manifest.permission.RECORD_AUDIO;

                        } else {
                            request.deny();
                            return;
                        }

                        if (Build.VERSION.SDK_INT >= 23 &&
                            checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {

                            if (!permissions.contains(permission)) {
                                permissions.add(permission);
                            }
                        }
                    }

                    if (permissions.isEmpty()) {
                        request.grant(request.getResources());
                    } else {
                        pendingRequest = request;
                        requestPermissions(
                            permissions.toArray(new String[0]),
                            100
                        );
                    }
                });
            }

            @Override
            public void onPermissionRequestCanceled(PermissionRequest request) {
                if (pendingRequest == request) {
                    pendingRequest = null;
                }
            }
        });

        webView.loadUrl(
            "https://poteaudorian1-creator.github.io/destinya-app/demo.html"
        );
    }

    @Override
    public void onRequestPermissionsResult(
        int requestCode,
        String[] permissions,
        int[] grantResults
    ) {
        super.onRequestPermissionsResult(
            requestCode, permissions, grantResults
        );

        if (requestCode == 100 && pendingRequest != null) {

            boolean allowed = grantResults.length > 0;

            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allowed = false;
                }
            }

            if (allowed) {
                pendingRequest.grant(pendingRequest.getResources());
            } else {
                pendingRequest.deny();
            }

            pendingRequest = null;
        }
    }

    @Override
    protected void onDestroy() {

        if (pendingRequest != null) {
            pendingRequest.deny();
            pendingRequest = null;
        }

        if (webView != null) {
            webView.destroy();
        }

        super.onDestroy();
    }
}
