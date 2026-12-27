package com.siramatik.tv;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;

public class MainActivity extends Activity {

    private WebView webView;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        prefs = getSharedPreferences("ayar", MODE_PRIVATE);

        webView = new WebView(this);
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                view.evaluateJavascript(
                    "if(typeof C!=='undefined'){C.cihaz='tv';}"
                    + "if(typeof durum==='function'){durum();}", null);
            }

            @Override
            public void onReceivedError(WebView view, int code, String desc, String url) {
                view.postDelayed(() -> yukle(), 5000);
            }
        });

        setContentView(webView);
        hideBars();

        if (prefs.getString("ip", "").isEmpty()) {
            ipSor();
        } else {
            yukle();
        }
    }

    private void yukle() {
        String ip = prefs.getString("ip", "");
        if (!ip.isEmpty()) {
            webView.loadUrl("http://" + ip + ":3000/");
        }
    }

    private void ipSor() {
        EditText kutu = new EditText(this);
        kutu.setHint("Ornek: 192.168.1.50");
        kutu.setText(prefs.getString("ip", ""));
        new AlertDialog.Builder(this)
            .setTitle("Sunucu (kiosk) IP adresi")
            .setView(kutu)
            .setCancelable(false)
            .setPositiveButton("Kaydet", (d, w) -> {
                String ip = kutu.getText().toString().trim();
                ip = ip.replace("http://", "").replace("https://", "");
                if (ip.contains("/")) ip = ip.substring(0, ip.indexOf("/"));
                if (ip.contains(":")) ip = ip.substring(0, ip.indexOf(":"));
                prefs.edit().putString("ip", ip).apply();
                yukle();
            })
            .show();
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        if (e.getAction() == KeyEvent.ACTION_DOWN
                && e.getKeyCode() == KeyEvent.KEYCODE_MENU) {
            ipSor();
            return true;
        }
        return super.dispatchKeyEvent(e);
    }

    private void hideBars() {
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN
            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
    }

    @Override
    protected void onResume() {
        super.onResume();
        hideBars();
    }
}
