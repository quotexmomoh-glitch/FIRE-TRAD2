package com.qxsig.app;

import android.app.Activity;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class MainActivity extends Activity {
    // Page de départ : compte DÉMO (le script est limité au démo par S.demoOnly)
    private static final String START_URL = "https://qxbroker.com/en/demo-trade";
    private WebView web;
    private String script = "";

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        try {
            InputStream in = getAssets().open("qxsig.js");
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[16384]; int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            script = out.toString("UTF-8");
            in.close();
        } catch (Exception e) { e.printStackTrace(); }

        web = new WebView(this);
        setContentView(web);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false); // sons du script (tir, alertes)
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, true);
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient() {
            @Override public void onPageStarted(WebView v, String url, Bitmap f) {
                v.evaluateJavascript("window.__qxInj=false;", null);
            }
            @Override public void onPageFinished(WebView v, String url) {
                if (url != null && (url.contains("quotex.com") || url.contains("qxbroker.com"))) {
                    v.evaluateJavascript(
                        "(function(){ if(window.__qxInj) return; window.__qxInj=true;\n" + script + "\n})();", null);
                }
            }
        });
        web.loadUrl(START_URL);
    }

    @Override public void onBackPressed() {
        if (web.canGoBack()) web.goBack(); else super.onBackPressed();
    }
}
