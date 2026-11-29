package com.rustam.prototip;

import android.app.*;
import android.os.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.*;
import android.content.res.ColorStateList;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.net.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;

public class MainActivity extends Activity {
    LinearLayout messages, root;
    EditText input;
    ScrollView scroll;
    Spinner chatSpinner;
    ExecutorService executor = Executors.newSingleThreadExecutor();
    ArrayList<Chat> chats = new ArrayList<>();
    int activeChat = 0;
    boolean updatingSpinner = false;
    SharedPreferences prefs;

    static final String WORKER_URL = "https://prototip-ai.rustam21057l.workers.dev/";
    final int BG = 0xff10121b, PANEL = 0xff1b1e2b, TEXT = 0xfff4f5fb;
    final int MUTED = 0xff9da3b8, ACCENT = 0xff7c8cff;

    static class Chat {
        String title;
        ArrayList<JSONObject> history = new ArrayList<>();
        Chat(String t) { title=t; }
    }

    int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density); }

    GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    TextView label(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if(bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("chat", MODE_PRIVATE);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(0);
        loadChats();

        root = new LinearLayout(this);
        root.setOrientation(1);
        root.setPadding(dp(14),dp(10),dp(14),dp(10));
        root.setBackgroundColor(BG);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(dp(2),dp(5),dp(2),dp(8));
        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(1);
        brand.addView(label("PROTOTIP",22,TEXT,true));
        TextView sub = label("CLOUDFLARE AI",10,ACCENT,true);
        sub.setLetterSpacing(0.12f);
        brand.addView(sub);
        top.addView(brand,new LinearLayout.LayoutParams(0,-2,1));

        TextView newChat = label("+ Новый чат",14,Color.WHITE,true);
        newChat.setGravity(Gravity.CENTER);
        newChat.setPadding(dp(14),dp(11),dp(14),dp(11));
        newChat.setBackground(shape(0xff596be8,24));
        top.addView(newChat);
        newChat.setOnClickListener(v -> createChat());
        root.addView(top);

        LinearLayout switchRow = new LinearLayout(this);
        switchRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView chatLabel = label("ЧАТЫ",10,MUTED,true);
        chatLabel.setPadding(dp(3),0,dp(8),0);
        switchRow.addView(chatLabel);
        chatSpinner = new Spinner(this);
        chatSpinner.setBackground(shape(PANEL,14));
        switchRow.addView(chatSpinner,new LinearLayout.LayoutParams(0,dp(42),1));
        root.addView(switchRow);

        View line = new View(this);
        line.setBackgroundColor(0xff292d3c);
        LinearLayout.LayoutParams lpLine = new LinearLayout.LayoutParams(-1,dp(1));
        lpLine.topMargin=dp(10); lpLine.bottomMargin=dp(8);
        root.addView(line,lpLine);

        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        messages = new LinearLayout(this);
        messages.setOrientation(1);
        messages.setPadding(dp(2),dp(8),dp(2),dp(12));
        scroll.addView(messages);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));

        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(12),dp(5),dp(6),dp(5));
        bar.setBackground(shape(PANEL,26));
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(-1,-2);
        barLp.topMargin=dp(8);
        barLp.bottomMargin=dp(8);
        input = new EditText(this);
        input.setSingleLine(false);
        input.setMaxLines(4);
        input.setTextSize(15);
        input.setHint("Напиши сообщение…");
        input.setTextColor(TEXT);
        input.setHintTextColor(MUTED);
        input.setPadding(dp(5),dp(10),dp(5),dp(10));
        input.setBackgroundTintList(ColorStateList.valueOf(Color.TRANSPARENT));
        bar.addView(input,new LinearLayout.LayoutParams(0,-2,1));

        TextView send = label("↑",25,Color.WHITE,true);
        send.setGravity(Gravity.CENTER);
        send.setBackground(shape(0xff6578f5,22));
        bar.addView(send,new LinearLayout.LayoutParams(dp(46),dp(46)));
        send.setOnClickListener(v -> sendMessage());
        root.addView(bar,barLp);

        setContentView(root);
        setupSpinner();
        showChat();
    }

    void loadChats() {
        try {
            JSONArray saved = new JSONArray(prefs.getString("chats","[]"));
            for(int i=0;i<saved.length();i++) {
                JSONObject o=saved.getJSONObject(i);
                Chat c=new Chat(o.optString("title","Новый чат"));
                JSONArray a=o.optJSONArray("messages");
                if(a!=null) for(int j=0;j<a.length();j++) c.history.add(a.getJSONObject(j));
                chats.add(c);
            }
            activeChat=prefs.getInt("activeChat",0);
        } catch(Exception ignored) {}
        if(chats.isEmpty()) {
            Chat c=new Chat("Новый чат");
            try {
                JSONArray old=new JSONArray(prefs.getString("history","[]"));
                for(int i=0;i<old.length();i++) c.history.add(old.getJSONObject(i));
            } catch(Exception ignored) {}
            chats.add(c);
        }
        if(activeChat<0 || activeChat>=chats.size()) activeChat=0;
    }

    void saveChats() {
        try {
            JSONArray all=new JSONArray();
            for(Chat c:chats) {
                JSONObject o=new JSONObject();
                o.put("title",c.title);
                o.put("messages",new JSONArray(c.history));
                all.put(o);
            }
            prefs.edit().putString("chats",all.toString()).putInt("activeChat",activeChat).apply();
        } catch(Exception ignored) {}
    }

    void setupSpinner() {
        ArrayList<String> names=new ArrayList<>();
        for(int i=0;i<chats.size();i++) names.add(chats.get(i).title);
        ArrayAdapter<String> adapter=new ArrayAdapter<String>(this,android.R.layout.simple_spinner_item,names) {
            @Override public View getView(int position, View convertView, android.view.ViewGroup parent) {
                TextView t=(TextView)super.getView(position,convertView,parent);
                t.setTextColor(TEXT); t.setTextSize(14); t.setPadding(dp(10),0,dp(8),0);
                return t;
            }
            @Override public View getDropDownView(int position, View convertView, android.view.ViewGroup parent) {
                TextView t=(TextView)super.getDropDownView(position,convertView,parent);
                t.setTextColor(TEXT); t.setTextSize(14); t.setPadding(dp(12),dp(12),dp(12),dp(12));
                t.setBackgroundColor(PANEL);
                return t;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        updatingSpinner=true;
        chatSpinner.setAdapter(adapter);
        chatSpinner.setSelection(activeChat);
        updatingSpinner=false;
        chatSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            public void onNothingSelected(android.widget.AdapterView<?> p) {}
            public void onItemSelected(android.widget.AdapterView<?> p,View v,int position,long id) {
                if(!updatingSpinner && position!=activeChat) {
                    activeChat=position; saveChats(); showChat();
                }
            }
        });
    }

    void createChat() {
        chats.add(new Chat("Новый чат"));
        activeChat=chats.size()-1;
        saveChats(); setupSpinner(); showChat();
        input.requestFocus();
    }

    void showChat() {
        messages.removeAllViews();
        Chat c=chats.get(activeChat);
        if(c.history.isEmpty()) {
            TextView welcome=label("Привет! Чем займёмся?",20,TEXT,true);
            welcome.setGravity(Gravity.CENTER);
            welcome.setPadding(dp(12),dp(35),dp(12),dp(8));
            messages.addView(welcome);
            TextView hint=label("Я PROTOTIP — твой ИИ-помощник.",13,MUTED,false);
            hint.setGravity(Gravity.CENTER);
            messages.addView(hint);
        } else {
            for(JSONObject m:c.history) bubble(m.optString("content"),m.optString("role").equals("user"));
        }
        scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
    }

    void bubble(String text, boolean user) {
        TextView t=label(text,15,TEXT,false);
        t.setPadding(dp(15),dp(11),dp(15),dp(11));
        t.setBackground(shape(user?0xff4356a0:0xff252a39,19));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,-2);
        p.setMargins(dp(user?42:0),dp(5),dp(user?0:42),dp(5));
        p.gravity=user?Gravity.RIGHT:Gravity.LEFT;
        messages.addView(t,p);
        scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
    }

    void sendMessage() {
        String s=input.getText().toString().trim();
        if(s.isEmpty()) return;
        final int chatIndex=activeChat;
        final Chat chat=chats.get(chatIndex);
        input.setText("");
        if(chat.history.isEmpty()) {
            String title=s.length()>24?s.substring(0,24)+"…":s;
            chat.title=title;
            setupSpinner();
        }
        JSONObject userMessage=new JSONObject();
        try { userMessage.put("role","user"); userMessage.put("content",s); chat.history.add(userMessage); }
        catch(Exception ignored) {}
        saveChats();
        showChat();
        bubble("Думаю…",false);

        JSONArray requestMessages=new JSONArray();
        try {
            int start=Math.max(0,chat.history.size()-30);
            for(int i=start;i<chat.history.size();i++) requestMessages.put(new JSONObject(chat.history.get(i).toString()));
        } catch(Exception ignored) {}

        executor.execute(() -> {
            String answer;
            try {
                URL url=new URL(WORKER_URL);
                HttpURLConnection c=(HttpURLConnection)url.openConnection();
                c.setRequestMethod("POST"); c.setDoOutput(true);
                c.setConnectTimeout(20000); c.setReadTimeout(90000);
                c.setRequestProperty("Content-Type","application/json");
                JSONObject body=new JSONObject(); body.put("messages",requestMessages);
                try(OutputStream os=c.getOutputStream()) { os.write(body.toString().getBytes("UTF-8")); }
                int status=c.getResponseCode();
                InputStream is=(status<400)?c.getInputStream():c.getErrorStream();
                ByteArrayOutputStream out=new ByteArrayOutputStream();
                byte[] buf=new byte[4096]; int n;
                while((n=is.read(buf))>0) out.write(buf,0,n);
                String raw=new String(out.toByteArray(),"UTF-8");
                if(status>=400) throw new Exception("HTTP "+status+": "+raw);
                JSONObject result=new JSONObject(raw);
                answer=result.getJSONArray("choices").getJSONObject(0).getJSONObject("message").optString("content","").trim();
                if(answer.isEmpty()) answer="Модель не вернула текстовый ответ.";
            } catch(Exception e) { answer="Ошибка подключения: "+e.getMessage(); }

            final String reply=answer;
            runOnUiThread(() -> {
                JSONObject a=new JSONObject();
                try { a.put("role","assistant"); a.put("content",reply); chat.history.add(a); }
                catch(Exception ignored) {}
                saveChats();
                if(activeChat==chatIndex) showChat();
            });
        });
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}