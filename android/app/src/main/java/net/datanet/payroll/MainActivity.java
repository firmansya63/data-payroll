package net.datanet.payroll;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.CookieManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import com.getcapacitor.BridgeActivity;
import com.getcapacitor.BridgeWebViewClient;

/**
 * MainActivity Datanet Payroll.
 *
 * - Izin kamera (getUserMedia untuk presences/scan) SUDAH ditangani oleh
 *   BridgeWebChromeClient bawaan Capacitor. Jangan set WebChromeClient di sini,
 *   karena akan menimpa handler bridge.
 * - Link target="_blank" / window.open (slip gaji, nota) dibuka di WebView yang
 *   sama, bukan browser eksternal, supaya sesi login tidak hilang.
 */
public class MainActivity extends BridgeActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        WebView webView = getBridge().getWebView();
        WebSettings settings = webView.getSettings();
        settings.setDomStorageEnabled(true);
        settings.setJavaScriptEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);

        // Simpan cookie sesi agar login tidak hilang saat app ditutup.
        CookieManager cookies = CookieManager.getInstance();
        cookies.setAcceptCookie(true);
        cookies.setAcceptThirdPartyCookies(webView, true);

        // Pakai BridgeWebViewClient tapi buka link "_blank" (nota/slip) di WebView
        // yang sama, bukan di browser eksternal.
        webView.setWebViewClient(new BridgeWebViewClient(getBridge()) {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return handleUrl(view, request.getUrl());
            }

            @Override
            @SuppressWarnings("deprecation")
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleUrl(view, Uri.parse(url));
            }
        });

        // Tombol back Android: kembali di dalam WebView dulu, baru keluar app.
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                WebView wv = getBridge().getWebView();
                if (wv != null && wv.canGoBack()) {
                    wv.goBack();
                } else {
                    setEnabled(false);
                    onBackPressed();
                }
            }
        });
    }

    /**
     * Url http/https di host aplikasi di-load di WebView ini (return false).
     * Url lain (tel:, mailto:, domain lain) dilempar ke handler default bridge.
     */
    private boolean handleUrl(WebView view, Uri url) {
        String scheme = url.getScheme();
        if ("http".equals(scheme) || "https".equals(scheme)) {
            view.loadUrl(url.toString());
            return true;
        }
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, url));
        } catch (Exception ignored) {
            // Tidak ada aplikasi yang bisa menangani url ini.
        }
        return true;
    }
}
