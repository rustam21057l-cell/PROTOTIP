package com.rustam.prototip;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.RecognitionListener;
import android.speech.SpeechRecognizer;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.SslErrorHandler;
import android.net.http.SslError;
import android.graphics.Color;
import android.util.Log;
import android.widget.Toast;
import android.view.ViewGroup;
import java.util.ArrayList;

public class RemoteActivity extends Activity {
    private static final int FILE_REQUEST = 803;
    private static final int AUDIO_REQUEST = 804;
    private static final String APP_HOST = "rustam21057l-cell.github.io";
    private static final String APP_URL = "https://rustam21057l-cell.github.io/PROTOTIP/app/v2/";
    private WebView webView;
    private ValueCallback<Uri[]> fileCallback;
    private SpeechRecognizer speechRecognizer;
    private String pendingAuthUrl;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        webView = new WebView(this);
        webView.setLayoutParams(new ViewGroup.LayoutParams(-1, -1));
        webView.setBackgroundColor(Color.rgb(16, 18, 27));
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setDatabaseEnabled(true);
        webView.getSettings().setAllowFileAccess(false);
        webView.getSettings().setAllowContentAccess(true);
        webView.getSettings().setJavaScriptCanOpenWindowsAutomatically(false);
        webView.getSettings().setSupportMultipleWindows(false);
        if (Build.VERSION.SDK_INT >= 26) webView.getSettings().setSafeBrowsingEnabled(true);
        webView.addJavascriptInterface(new AndroidBridge(), "PrototipAndroid");
        webView.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if ("https".equals(uri.getScheme()) && APP_HOST.equals(uri.getHost())) return false;
                if ("prototip".equals(uri.getScheme()) && "login-callback".equals(uri.getHost())) {
                    pendingAuthUrl = uri.toString();
                    deliverPendingAuthUrl();
                    return true;
                }
                try { startActivity(new Intent(Intent.ACTION_VIEW, uri)); }
                catch (Exception e) { Toast.makeText(RemoteActivity.this, "Не удалось открыть ссылку", Toast.LENGTH_SHORT).show(); }
                return true;
            }
            @Override public void onPageFinished(WebView view, String url) {
                deliverPendingAuthUrl();
                installLocalAiEntry();
            }
            @Override public void onReceivedHttpError(WebView view, WebResourceRequest request, android.webkit.WebResourceResponse response) {
                if (request.isForMainFrame() && response.getStatusCode() >= 400) showLoadError("Сервер вернул ошибку " + response.getStatusCode() + ".");
            }
            @Override public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
                handler.cancel();
                showLoadError("Не удалось проверить защищённое соединение. Проверь дату и время на устройстве и обнови Android System WebView.");
            }
            @Override public boolean onRenderProcessGone(WebView view, android.webkit.RenderProcessGoneDetail detail) {
                showLoadError("Компонент Android System WebView остановился. Обнови его и нажми «Повторить».");
                return true;
            }
            @Override public void onReceivedError(WebView view, WebResourceRequest request, android.webkit.WebResourceError error) {
                if (request.isForMainFrame()) showLoadError("Не удалось загрузить страницу. Проверь интернет и попробуй ещё раз.");
            }
        });
        webView.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onConsoleMessage(android.webkit.ConsoleMessage message) {
                Log.w("PROTOTIP-WebView", message.message() + " (строка " + message.lineNumber() + ")");
                return true;
            }
            @Override public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = callback;
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("*/*");
                intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/*", "text/plain", "text/markdown", "text/csv"});
                try { startActivityForResult(intent, FILE_REQUEST); }
                catch (Exception e) { fileCallback = null; callback.onReceiveValue(null); return false; }
                return true;
            }
        });
        setContentView(webView);
        if (state == null) webView.loadUrl(APP_URL);
        else webView.restoreState(state);
        if (isAuthCallback(getIntent())) pendingAuthUrl = getIntent().getDataString();
    }

    private void installLocalAiEntry() {
        if (webView == null) return;
        String script = "(function(){if(document.getElementById('prototip-local-entry'))return;" +
            "var b=document.createElement('button');b.id='prototip-local-entry';b.type='button';" +
            "b.textContent='PROTOTIP LOCAL';b.setAttribute('aria-label','Открыть локальную нейросеть');" +
            "b.style.cssText='position:fixed;z-index:2147483647;top:calc(env(safe-area-inset-top,0px) + 8px);right:12px;padding:9px 13px;border:1px solid rgba(120,140,170,.28);border-radius:999px;background:#171c25;color:#f5f7fb;font:600 10px system-ui;letter-spacing:1px;box-shadow:0 5px 20px rgba(0,0,0,.18)';" +
            "b.onclick=function(){if(window.PrototipAndroid&&window.PrototipAndroid.openLocalAi)window.PrototipAndroid.openLocalAi()};" +
            "document.body.appendChild(b);})();";
        webView.evaluateJavascript(script, null);
    }

    private void showLoadError(String message) {
        if (webView == null) return;
        String safe = org.json.JSONObject.quote(message);
        String html = "<!doctype html><html lang='ru'><meta name='viewport' content='width=device-width,initial-scale=1'><meta charset='utf-8'><body style='margin:0;background:#10121b;color:#f4f5fb;font:16px sans-serif;display:grid;place-items:center;min-height:100vh;text-align:center'><main style='padding:28px;max-width:360px'><div style='font-size:30px;font-weight:700'>PROTOTIP</div><p id='msg'></p><button onclick='PrototipAndroid.retryLoad()' style='padding:13px 22px;border:0;border-radius:14px;background:#6578f5;color:white;font-size:16px'>Повторить</button></main><script>document.getElementById('msg').textContent=" + safe + ";</script></body></html>";
        webView.loadDataWithBaseURL(APP_URL, html, "text/html", "UTF-8", null);
    }

    private boolean isAuthCallback(Intent intent) {
        Uri uri = intent == null ? null : intent.getData();
        return uri != null && "prototip".equals(uri.getScheme()) && "login-callback".equals(uri.getHost());
    }

    private void deliverPendingAuthUrl() {
        if (pendingAuthUrl == null || webView == null) return;
        String value = org.json.JSONObject.quote(pendingAuthUrl);
        webView.evaluateJavascript("if(window.prototipHandleAuthCallback){window.prototipHandleAuthCallback(" + value + ");true}else false", result -> {
            if ("true".equals(result)) pendingAuthUrl = null;
        });
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (isAuthCallback(intent)) {
            pendingAuthUrl = intent.getDataString();
            deliverPendingAuthUrl();
        }
    }

    public class AndroidBridge {
        @JavascriptInterface public void startVoiceInput() {
            runOnUiThread(() -> {
                if (Build.VERSION.SDK_INT >= 23 && checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, AUDIO_REQUEST);
                } else beginVoiceInput();
            });
        }
        @JavascriptInterface public void retryLoad() { runOnUiThread(() -> { if (webView != null) webView.loadUrl(APP_URL); }); }
        @JavascriptInterface public void openLocalAi() {
            runOnUiThread(() -> startActivity(new Intent(RemoteActivity.this, LocalAiActivity.class)));
        }
        @JavascriptInterface public void openLegacyChat() {
            runOnUiThread(() -> startActivity(new Intent(RemoteActivity.this, MainActivity.class)));
        }
    }

    private void beginVoiceInput() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            Toast.makeText(this, "Голосовой ввод недоступен на устройстве", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            if (speechRecognizer != null) speechRecognizer.destroy();
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
            speechRecognizer.setRecognitionListener(new RecognitionListener() {
                public void onReadyForSpeech(Bundle p) { Toast.makeText(RemoteActivity.this, "Говори…", Toast.LENGTH_SHORT).show(); }
                public void onBeginningOfSpeech() {}
                public void onRmsChanged(float v) {}
                public void onBufferReceived(byte[] b) {}
                public void onEndOfSpeech() {}
                public void onError(int error) { stopRecognizer(); Toast.makeText(RemoteActivity.this, "Не удалось распознать речь. Попробуй ещё раз.", Toast.LENGTH_SHORT).show(); }
                public void onResults(Bundle results) {
                    ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (matches != null && !matches.isEmpty() && webView != null) {
                        String value = org.json.JSONObject.quote(matches.get(0));
                        webView.evaluateJavascript("window.setVoiceText && window.setVoiceText(" + value + ")", null);
                    }
                    stopRecognizer();
                }
                public void onPartialResults(Bundle p) {}
                public void onEvent(int type, Bundle p) {}
            });
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ru-RU");
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ru-RU");
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Говори по-русски");
            speechRecognizer.startListening(intent);
        } catch (Exception e) { stopRecognizer(); Toast.makeText(this, "Не удалось включить микрофон", Toast.LENGTH_SHORT).show(); }
    }

    private void stopRecognizer() {
        if (speechRecognizer != null) { speechRecognizer.destroy(); speechRecognizer = null; }
    }

    @Override public void onRequestPermissionsResult(int code, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(code, permissions, results);
        if (code == AUDIO_REQUEST) {
            if (results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) beginVoiceInput();
            else Toast.makeText(this, "Для голосового ввода нужен доступ к микрофону", Toast.LENGTH_SHORT).show();
        }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == FILE_REQUEST && fileCallback != null) {
            Uri[] result = null;
            if (resultCode == RESULT_OK && data != null) {
                if (data.getClipData() != null) {
                    int count = data.getClipData().getItemCount();
                    result = new Uri[count];
                    for (int i = 0; i < count; i++) result[i] = data.getClipData().getItemAt(i).getUri();
                } else if (data.getData() != null) result = new Uri[]{data.getData()};
            }
            fileCallback.onReceiveValue(result);
            fileCallback = null;
        }
    }

    @Override public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        // Keep the existing WebView instance alive so HTML audio playback is not reset
        // when Android rotates the device or changes the available screen size.
        if (webView != null) {
            webView.requestLayout();
            webView.invalidate();
        }
    }

    @Override public void onSaveInstanceState(Bundle out) {
        if (webView != null) webView.saveState(out);
        super.onSaveInstanceState(out);
    }

    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }

    @Override protected void onDestroy() {
        stopRecognizer();
        if (fileCallback != null) { fileCallback.onReceiveValue(null); fileCallback = null; }
        if (webView != null) { webView.removeJavascriptInterface("PrototipAndroid"); webView.destroy(); }
        super.onDestroy();
    }
}