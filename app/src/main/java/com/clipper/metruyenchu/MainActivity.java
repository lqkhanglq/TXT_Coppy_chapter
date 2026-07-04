package com.clipper.metruyenchu;

import android.Manifest;
import android.app.Activity;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {

    private static final String HOME_URL = "https://metruyenchuvn.com/";
    private static final String ALLOWED_HOST_SUFFIX = "metruyenchuvn.com";
    private static final int REQ_WRITE = 1001;

    private WebView webView;
    private String clipperJs = "";
    private String pendingFilename = null;
    private String pendingText = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        clipperJs = readAsset("clipper.js");

        webView = new WebView(this);
        setContentView(webView);

        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        // Chặn popup: không cho JS tự mở cửa sổ mới
        s.setSupportMultipleWindows(false);
        s.setJavaScriptCanOpenWindowsAutomatically(false);
        s.setMediaPlaybackRequiresUserGesture(true);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);

        webView.addJavascriptInterface(new Bridge(), "AndroidBridge");

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                return blockOutside(uri);
            }

            @SuppressWarnings("deprecation")
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return blockOutside(Uri.parse(url));
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                // Tiêm script Clipper sau khi trang tải xong.
                // Script tự chống tiêm trùng nên gọi nhiều lần không sao.
                if (clipperJs != null && !clipperJs.isEmpty()) {
                    view.evaluateJavascript(clipperJs, null);
                }
            }
        });

        if (savedInstanceState == null) {
            webView.loadUrl(HOME_URL);
        } else {
            webView.restoreState(savedInstanceState);
        }
    }

    /** Chỉ cho điều hướng trong metruyenchuvn.com, chặn mọi link/quảng cáo ra ngoài. */
    private boolean blockOutside(Uri uri) {
        if (uri == null) return true;
        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase();
        if (!scheme.equals("http") && !scheme.equals("https")) return true;
        String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase();
        boolean allowed = host.equals(ALLOWED_HOST_SUFFIX) || host.endsWith("." + ALLOWED_HOST_SUFFIX);
        if (!allowed) {
            toastOnUi("Đã chặn link ngoài: " + host);
            return true; // chặn
        }
        return false; // cho đi
    }

    private String readAsset(String name) {
        try (InputStream is = getAssets().open(name)) {
            byte[] buf = new byte[is.available()];
            int off = 0;
            while (off < buf.length) {
                int r = is.read(buf, off, buf.length - off);
                if (r <= 0) break;
                off += r;
            }
            return new String(buf, 0, off, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "";
        }
    }

    private void toastOnUi(final String msg) {
        runOnUiThread(() -> Toast.makeText(MainActivity.this, msg, Toast.LENGTH_SHORT).show());
    }

    /** Cầu nối JS -> Android */
    private class Bridge {
        @JavascriptInterface
        public void saveTxt(String filename, String text) {
            saveTextFile(filename, text);
        }

        @JavascriptInterface
        public void toast(String msg) {
            toastOnUi(msg);
        }
    }

    private void saveTextFile(String filename, String text) {
        if (filename == null || filename.trim().isEmpty()) filename = "truyen.txt";
        if (!filename.toLowerCase().endsWith(".txt")) filename = filename + ".txt";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            saveViaMediaStore(filename, text);
        } else {
            // Android 9 trở xuống: cần quyền ghi bộ nhớ
            if (checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                pendingFilename = filename;
                pendingText = text;
                requestPermissions(
                        new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQ_WRITE);
                return;
            }
            saveLegacy(filename, text);
        }
    }

    private void saveViaMediaStore(String filename, String text) {
        try {
            ContentValues values = new ContentValues();
            values.put(MediaStore.Downloads.DISPLAY_NAME, filename);
            values.put(MediaStore.Downloads.MIME_TYPE, "text/plain");
            values.put(MediaStore.Downloads.RELATIVE_PATH,
                    Environment.DIRECTORY_DOWNLOADS + "/MeTruyenChu");

            Uri uri = getContentResolver()
                    .insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            if (uri == null) {
                toastOnUi("Không tạo được file trong Download.");
                return;
            }
            try (OutputStream os = getContentResolver().openOutputStream(uri)) {
                os.write(text.getBytes(StandardCharsets.UTF_8));
            }
            toastOnUi("Đã lưu: Download/MeTruyenChu/" + filename);
        } catch (Exception e) {
            toastOnUi("Lỗi lưu file: " + e.getMessage());
        }
    }

    private void saveLegacy(String filename, String text) {
        try {
            File dir = new File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                    "MeTruyenChu");
            if (!dir.exists()) dir.mkdirs();
            File f = new File(dir, filename);
            int i = 1;
            String base = filename.substring(0, filename.length() - 4);
            while (f.exists()) {
                f = new File(dir, base + " (" + (i++) + ").txt");
            }
            try (FileOutputStream fos = new FileOutputStream(f)) {
                fos.write(text.getBytes(StandardCharsets.UTF_8));
            }
            toastOnUi("Đã lưu: Download/MeTruyenChu/" + f.getName());
        } catch (Exception e) {
            toastOnUi("Lỗi lưu file: " + e.getMessage());
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_WRITE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED
                    && pendingFilename != null) {
                saveLegacy(pendingFilename, pendingText);
            } else {
                toastOnUi("Không có quyền ghi, không lưu được file TXT.");
            }
            pendingFilename = null;
            pendingText = null;
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (webView != null) webView.saveState(outState);
    }
}
