package com.rustam.prototip;

import android.app.*;
import android.os.*;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import android.content.*;
import org.json.*;
import java.net.*;
import java.io.*;
import java.util.concurrent.*;
import java.util.*;

public class MainActivity extends Activity {
    LinearLayout messages;
    EditText input;
    ScrollView scroll;
    ExecutorService executor = Executors.newSingleThreadExecutor();
    ArrayList<JSONObject> history = new ArrayList<>();
    SharedPreferences prefs;

    // Replace with the workers.dev URL created for the Cloudflare account.
    static final String WORKER_URL = "https://prototip-ai.YOUR-SUBDOMAIN.workers.dev/";

    int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density); }

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("chat", MODE_PRIVATE);
        getWindow().setStatusBarColor(Color.rgb(20,20,28));
        getWindow().setNavigationBarColor(Color.rgb(20,20,28));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(1);
        root.setBackgroundColor(Color.rgb(17,18,25));

        TextView header = new TextView(this);
        header.setText("PROTOTIP  •  CLOUDFLARE AI");
        header.setTextColor(Color.WHITE);
        header.setTextSize(20);
        header.setTypeface(null,1);
        header.setPadding(dp(18),dp(18),dp(18),dp(18));
        root.addView(header);

        scroll = new ScrollView(this);
        messages = new LinearLayout(this);
        messages.setOrientation(1);
        messages.setPadding(dp(12),dp(8),dp(12),dp(8));
        scroll.addView(messages);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));

        LinearLayout bar = new LinearLayout(this);
        bar.setPadding(dp(8),dp(8),dp(8),dp(8));
        bar.setGravity(Gravity.CENTER_VERTICAL);
        input = new EditText(this);
        input.setSingleLine(false);
        input.setMaxLines(4);
        input.setHint("Напиши сообщение…");
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(0xff9999a5);
        input.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff777788));
        bar.addView(input,new LinearLayout.LayoutParams(0,-2,1));
        Button send = new Button(this);
        send.setText("➤");
        bar.addView(send);
        send.setOnClickListener(v -> sendMessage());
        root.addView(bar);

        setContentView(root);
        loadHistory();
        if(history.isEmpty()) bubble("Привет! Я PROTOTIP на Cloudflare AI. API-ключ не нужен.", false);
    }

    void bubble(String text, boolean user) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextColor(Color.WHITE);
        t.setTextSize(16);
        t.setPadding(dp(14),dp(10),dp(14),dp(10));
        t.setBackgroundColor(user?0xff344b75:0xff292b38);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2,-2);
        p.setMargins(dp(user?45:0),dp(5),dp(user?0:45),dp(5));
        p.gravity=user?Gravity.RIGHT:Gravity.LEFT;
        messages.addView(t,p);
        scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
    }

    void sendMessage() {
        String s=input.getText().toString().trim();
        if(s.isEmpty()) return;
        input.setText("");
        bubble(s,true);
        try {
            JSONObject m=new JSONObject();
            m.put("role","user");
            m.put("content",s);
            history.add(m);
            saveHistory();
        } catch(Exception ignored) {}
        bubble("Думаю…",false);
        executor.execute(() -> {
            String answer;
            try {
                URL url=new URL(WORKER_URL);
                HttpURLConnection c=(HttpURLConnection)url.openConnection();
                c.setRequestMethod("POST");
                c.setDoOutput(true);
                c.setConnectTimeout(20000);
                c.setReadTimeout(90000);
                c.setRequestProperty("Content-Type","application/json");
                JSONArray chatMessages=new JSONArray();
                int start=Math.max(0,history.size()-30);
                for(int i=start;i<history.size();i++) chatMessages.put(history.get(i));
                JSONObject body=new JSONObject();
                body.put("messages",chatMessages);
                try(OutputStream os=c.getOutputStream()) {
                    os.write(body.toString().getBytes("UTF-8"));
                }
                int status=c.getResponseCode();
                InputStream is=(status<400)?c.getInputStream():c.getErrorStream();
                ByteArrayOutputStream out=new ByteArrayOutputStream();
                byte[] buf=new byte[4096];
                int n;
                while((n=is.read(buf))>0) out.write(buf,0,n);
                String raw=new String(out.toByteArray(),"UTF-8");
                if(status>=400) throw new Exception("HTTP "+status+": "+raw);
                JSONObject result=new JSONObject(raw);
                JSONArray choices=result.getJSONArray("choices");
                answer=choices.getJSONObject(0).getJSONObject("message").optString("content","").trim();
                if(answer.isEmpty()) answer="Модель не вернула текстовый ответ.";
                JSONObject a=new JSONObject();
                a.put("role","assistant");
                a.put("content",answer);
                history.add(a);
                saveHistory();
            } catch(Exception e) {
                answer="Ошибка подключения: "+e.getMessage();
            }
            final String a=answer;
            runOnUiThread(() -> {
                if(messages.getChildCount()>0) messages.removeViewAt(messages.getChildCount()-1);
                bubble(a,false);
            });
        });
    }

    void saveHistory() {
        prefs.edit().putString("history",new JSONArray(history).toString()).apply();
    }

    void loadHistory() {
        try {
            JSONArray a=new JSONArray(prefs.getString("history","[]"));
            for(int i=0;i<a.length();i++) {
                JSONObject m=a.getJSONObject(i);
                history.add(m);
                bubble(m.optString("content"),m.optString("role").equals("user"));
            }
        } catch(Exception ignored) {}
    }
}
