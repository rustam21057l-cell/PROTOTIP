package com.lastisland.game;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private WebView game;
    private static final String REMOTE_GAME =
        "https://raw.githubusercontent.com/rustam21057l-cell/PROTOTIP/main/LAST_ISLAND/android-app/app/src/main/assets/index.html";

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(5894 | 1024 | 512 | 4096);
        game = new WebView(this);
        game.setBackgroundColor(0xff75c9d5);
        WebSettings s = game.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setLoadsImagesAutomatically(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        game.setWebChromeClient(new WebChromeClient());
        game.setWebViewClient(new WebViewClient());
        setContentView(game);
        loadLatestGame();
    }

    private void loadLatestGame() {
        new Thread(() -> {
            HttpURLConnection connection = null;
            try {
                URL url = new URL(REMOTE_GAME + "?v=" + System.currentTimeMillis());
                connection = (HttpURLConnection) url.openConnection();
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(15000);
                connection.setRequestProperty("User-Agent", "LAST-ISLAND-Android");
                connection.setRequestProperty("Cache-Control", "no-cache");
                connection.connect();
                if (connection.getResponseCode() != 200) throw new Exception("Remote game unavailable");
                StringBuilder html = new StringBuilder();
                try (InputStream input = connection.getInputStream();
                     BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) html.append(line).append('\n');
                }
                String page = html.toString();
                runOnUiThread(() -> game.loadDataWithBaseURL(
                    "https://raw.githubusercontent.com/rustam21057l-cell/PROTOTIP/main/LAST_ISLAND/android-app/app/src/main/assets/",
                    page, "text/html", "UTF-8", null));
            } catch (Exception error) {
                runOnUiThread(() -> game.loadUrl("file:///android_asset/index.html"));
            } finally {
                if (connection != null) connection.disconnect();
            }
        }).start();
    }

    @Override public void onBackPressed() {
        if (game != null && game.canGoBack()) game.goBack(); else super.onBackPressed();
    }
}
