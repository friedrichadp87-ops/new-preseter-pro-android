package id.webpresenterpro.android;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Message;
import android.provider.OpenableColumns;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.PermissionRequest;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.Toast;
import android.util.Log;

import java.io.IOException;
import java.io.InputStream;
import java.util.zip.GZIPInputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Native Android host for the existing WebPresenter Pro HTML application.
 * The dashboard and Firebase logic remain in the bundled HTML; only Display Out UI
 * is hidden in the Android copy. The app is not a Chrome shortcut or PWA.
 */
public class MainActivity extends Activity {
    private static final String TAG = "WebPresenterAndroid";
    private static final int FILE_CHOOSER_REQUEST = 4101;
    private static final int WEB_PERMISSION_REQUEST = 4102;
    private static final String LOCAL_HOST = "webpresenter-assets.invalid";
    private static final String LIVE_HOST = "presenterpro.netlify.app";
    private static final String START_URL = "https://presenterpro.netlify.app/";

    private WebView webView;
    private ValueCallback<Uri[]> filePathCallback;
    private PermissionRequest pendingWebPermission;
    private Dialog popupDialog;
    private WebView popupWebView;
    private PermissionRequest popupPendingPermission;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.rgb(3, 7, 18));
        getWindow().setNavigationBarColor(Color.rgb(3, 7, 18));
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(3, 7, 18));
        webView = createWebView(false);
        root.addView(webView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(root);

        CookieManager cookieManager = CookieManager.getInstance();
        cookieManager.setAcceptCookie(true);
        if (Build.VERSION.SDK_INT >= 21) cookieManager.setAcceptThirdPartyCookies(webView, true);

        // The supplied HTML uses optional chaining (Chrome/WebView 80+).
        // Warn on old Android 5/6 WebView versions, but allow a manual trial.
        String userAgent = webView.getSettings().getUserAgentString();
        Matcher chromeMatcher = Pattern.compile("Chrome/(\\d+)").matcher(userAgent == null ? "" : userAgent);
        int chromeVersion = -1;
        if (chromeMatcher.find()) {
            try { chromeVersion = Integer.parseInt(chromeMatcher.group(1)); } catch (NumberFormatException ignored) {}
        }
        if (chromeVersion > 0 && chromeVersion < 80) {
            final int detectedVersion = chromeVersion;
            new AlertDialog.Builder(this)
                    .setTitle("WebView perlu diperbarui")
                    .setMessage("WebView tablet terdeteksi Chrome/" + detectedVersion + ". Source WebPresenter Pro memakai JavaScript modern dan memerlukan WebView Chromium 80 atau lebih baru. Perbarui Android System WebView/Chrome ke versi terakhir yang didukung perangkat. Anda tetap dapat mencoba membuka aplikasi sekarang.")
                    .setNegativeButton("Tutup", (d, which) -> finish())
                    .setPositiveButton("Tetap coba", (d, which) -> webView.loadUrl(START_URL))
                    .setCancelable(false)
                    .show();
        } else {
            webView.loadUrl(START_URL);
        }
    }

    private WebView createWebView(boolean popup) {
        WebView view = new WebView(this);
        view.setBackgroundColor(Color.rgb(3, 7, 18));
        view.setOverScrollMode(WebView.OVER_SCROLL_NEVER);
        view.setVerticalScrollBarEnabled(false);
        view.setHorizontalScrollBarEnabled(false);

        WebSettings settings = view.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setSupportZoom(false);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);
        settings.setLoadWithOverviewMode(false);
        settings.setUseWideViewPort(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);
        settings.setSupportMultipleWindows(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(true);
        if (Build.VERSION.SDK_INT >= 21) {
            settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        }

        view.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest request) {
                return interceptLocalAsset(request.getUrl());
            }

            @SuppressWarnings("deprecation")
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView v, String url) {
                return interceptLocalAsset(Uri.parse(url));
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest request) {
                return handleNavigation(v, request.getUrl());
            }

            @SuppressWarnings("deprecation")
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, String url) {
                return handleNavigation(v, Uri.parse(url));
            }
        });

        view.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView web, ValueCallback<Uri[]> callback,
                    FileChooserParams params) {
                if (filePathCallback != null) filePathCallback.onReceiveValue(null);
                filePathCallback = callback;
                Intent intent;
                try {
                    intent = params.createIntent();
                } catch (Exception e) {
                    intent = new Intent(Intent.ACTION_GET_CONTENT);
                    intent.addCategory(Intent.CATEGORY_OPENABLE);
                    intent.setType("*/*");
                    intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
                }
                try {
                    startActivityForResult(Intent.createChooser(intent, "Pilih file untuk WebPresenter Pro"), FILE_CHOOSER_REQUEST);
                    return true;
                } catch (ActivityNotFoundException e) {
                    filePathCallback = null;
                    callback.onReceiveValue(null);
                    Toast.makeText(MainActivity.this, "Tidak ada aplikasi pengelola file pada perangkat ini.", Toast.LENGTH_LONG).show();
                    return false;
                }
            }

            @Override
            public void onPermissionRequest(PermissionRequest request) {
                requestWebPermission(request, false);
            }

            @Override
            public boolean onCreateWindow(WebView parent, boolean isDialog, boolean isUserGesture, Message resultMsg) {
                showPopupWindow(resultMsg);
                return true;
            }

            @Override
            public void onCloseWindow(WebView window) {
                closePopupWindow();
            }

            @Override
            public boolean onConsoleMessage(android.webkit.ConsoleMessage message) {
                Log.d(TAG, message.message() + " (" + message.sourceId() + ":" + message.lineNumber() + ")");
                return true;
            }
        });

        view.setDownloadListener((url, userAgent, contentDisposition, mimeType, contentLength) -> {
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(MainActivity.this, "Tidak dapat membuka tautan unduhan.", Toast.LENGTH_SHORT).show();
            }
        });
        return view;
    }

    private WebResourceResponse interceptLocalAsset(Uri uri) {
        if (uri == null || !LOCAL_HOST.equalsIgnoreCase(uri.getHost())) return null;
        String path = uri.getPath();
        if (path == null) path = "/assets/index.html";
        String assetPath;
        if ("/".equals(path) || "/assets".equals(path) || "/assets/".equals(path)) {
            assetPath = "www/index.html";
        } else if (path.startsWith("/assets/")) {
            assetPath = "www/" + path.substring("/assets/".length());
        } else {
            return new WebResourceResponse("text/plain", "UTF-8", 404, "Not Found", null,
                    new java.io.ByteArrayInputStream(new byte[0]));
        }
        try {
            InputStream stream;
            if ("www/index.html".equals(assetPath)) {
                // The bundled web app is stored as gzip to keep the Android repository compact.
                stream = new GZIPInputStream(getAssets().open("www/index.html.gz"));
            } else {
                stream = getAssets().open(assetPath);
            }
            return new WebResourceResponse(mimeType(assetPath), "UTF-8", stream);
        } catch (IOException e) {
            Log.w(TAG, "Asset not found: " + assetPath, e);
            return new WebResourceResponse("text/plain", "UTF-8", 404, "Not Found", null,
                    new java.io.ByteArrayInputStream(new byte[0]));
        }
    }

    private String mimeType(String path) {
        String lower = path.toLowerCase(Locale.US);
        if (lower.endsWith(".html")) return "text/html";
        if (lower.endsWith(".js")) return "application/javascript";
        if (lower.endsWith(".css")) return "text/css";
        if (lower.endsWith(".json")) return "application/json";
        if (lower.endsWith(".svg")) return "image/svg+xml";
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        if (lower.endsWith(".webp")) return "image/webp";
        if (lower.endsWith(".woff2")) return "font/woff2";
        if (lower.endsWith(".woff")) return "font/woff";
        if (lower.endsWith(".ttf")) return "font/ttf";
        return "application/octet-stream";
    }

    private boolean handleNavigation(WebView view, Uri uri) {
        if (uri == null) return false;
        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.US);
        if ("https".equals(scheme) && (LIVE_HOST.equalsIgnoreCase(uri.getHost()) || LOCAL_HOST.equalsIgnoreCase(uri.getHost()))) return false;
        if ("http".equals(scheme) || "https".equals(scheme) || "mailto".equals(scheme) || "tel".equals(scheme)) {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, uri));
            } catch (Exception e) {
                Toast.makeText(this, "Tidak ada aplikasi untuk membuka tautan tersebut.", Toast.LENGTH_SHORT).show();
            }
            return true;
        }
        return true;
    }

    private void showPopupWindow(Message resultMsg) {
        if (popupDialog != null && popupDialog.isShowing()) closePopupWindow();
        popupWebView = createWebView(true);
        popupDialog = new Dialog(this);
        popupDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        popupDialog.setContentView(popupWebView);
        Window w = popupDialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawableResource(android.R.color.black);
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
        popupDialog.show();
        if (w != null) w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        WebView.WebViewTransport transport = (WebView.WebViewTransport) resultMsg.obj;
        transport.setWebView(popupWebView);
        resultMsg.sendToTarget();
        popupWebView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onCloseWindow(WebView window) { closePopupWindow(); }
            @Override
            public void onPermissionRequest(PermissionRequest request) { requestWebPermission(request, true); }
            @Override
            public boolean onConsoleMessage(android.webkit.ConsoleMessage message) {
                Log.d(TAG, "Popup: " + message.message());
                return true;
            }
        });
        popupWebView.setWebViewClient(new WebViewClient() {
            @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
                return interceptLocalAsset(r.getUrl());
            }
            @SuppressWarnings("deprecation")
            @Override public WebResourceResponse shouldInterceptRequest(WebView v, String u) {
                return interceptLocalAsset(Uri.parse(u));
            }
        });
    }

    private void closePopupWindow() {
        if (popupPendingPermission != null) {
            try { popupPendingPermission.deny(); } catch (Exception ignored) {}
            popupPendingPermission = null;
        }
        if (popupWebView != null) {
            popupWebView.stopLoading();
            popupWebView.destroy();
            popupWebView = null;
        }
        if (popupDialog != null) {
            popupDialog.dismiss();
            popupDialog = null;
        }
    }

    private void requestWebPermission(PermissionRequest request, boolean popup) {
        runOnUiThread(() -> {
            List<String> needed = new ArrayList<>();
            for (String resource : request.getResources()) {
                if (PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(resource)) needed.add(Manifest.permission.CAMERA);
                if (PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(resource)) needed.add(Manifest.permission.RECORD_AUDIO);
            }
            if (Build.VERSION.SDK_INT < 23 || hasAllPermissions(needed)) {
                grantWebResources(request);
                return;
            }
            if (popup) popupPendingPermission = request; else pendingWebPermission = request;
            String[] perms = needed.toArray(new String[0]);
            requestPermissions(perms, WEB_PERMISSION_REQUEST);
        });
    }

    private boolean hasAllPermissions(List<String> permissions) {
        for (String permission : permissions) {
            if (checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) return false;
        }
        return true;
    }

    private void grantWebResources(PermissionRequest request) {
        List<String> allowed = new ArrayList<>();
        for (String resource : request.getResources()) {
            if (PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(resource) &&
                    (Build.VERSION.SDK_INT < 23 || checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)) allowed.add(resource);
            if (PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(resource) &&
                    (Build.VERSION.SDK_INT < 23 || checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)) allowed.add(resource);
        }
        if (!allowed.isEmpty()) request.grant(allowed.toArray(new String[0]));
        else request.deny();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == WEB_PERMISSION_REQUEST) {
            PermissionRequest request = pendingWebPermission != null ? pendingWebPermission : popupPendingPermission;
            pendingWebPermission = null;
            popupPendingPermission = null;
            if (request != null) grantWebResources(request);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == FILE_CHOOSER_REQUEST && filePathCallback != null) {
            Uri[] results = null;
            if (resultCode == RESULT_OK && data != null) {
                if (data.getClipData() != null) {
                    int count = data.getClipData().getItemCount();
                    results = new Uri[count];
                    for (int i = 0; i < count; i++) results[i] = data.getClipData().getItemAt(i).getUri();
                } else if (data.getData() != null) {
                    results = new Uri[]{data.getData()};
                }
            }
            filePathCallback.onReceiveValue(results);
            filePathCallback = null;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) { webView.onResume(); webView.resumeTimers(); }
    }

    @Override
    protected void onPause() {
        if (webView != null) webView.onPause();
        super.onPause();
    }

    @Override
    public void onBackPressed() {
        if (popupDialog != null && popupDialog.isShowing()) {
            closePopupWindow();
            return;
        }
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Keluar dari WebPresenter Pro?")
                .setMessage("Aplikasi akan ditutup. Sesi Firebase tetap mengikuti pengaturan akun.")
                .setNegativeButton("Batal", (d, which) -> d.dismiss())
                .setPositiveButton("Keluar", (d, which) -> finish())
                .show();
    }

    @Override
    protected void onDestroy() {
        closePopupWindow();
        if (webView != null) {
            webView.loadUrl("about:blank");
            webView.stopLoading();
            webView.setWebChromeClient(null);
            webView.setWebViewClient(null);
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}
