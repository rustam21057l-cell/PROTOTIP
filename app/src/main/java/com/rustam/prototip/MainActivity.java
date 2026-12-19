package com.rustam.prototip;

import android.app.*;
import android.os.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.*;
import android.net.Uri;
import android.database.Cursor;
import android.provider.OpenableColumns;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaMetadataRetriever;
import android.graphics.pdf.PdfRenderer;
import android.os.ParcelFileDescriptor;
import android.util.Base64;
import android.util.Xml;
import org.xmlpull.v1.XmlPullParser;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import android.content.res.ColorStateList;
import android.content.pm.PackageManager;
import android.speech.RecognizerIntent;
import android.speech.RecognitionListener;
import android.speech.SpeechRecognizer;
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
    SpeechRecognizer speechRecognizer;
    static final int REQUEST_AUDIO = 701;
    static final int REQUEST_ATTACH = 702;
    ArrayList<JSONObject> pendingParts = new ArrayList<>();
    ArrayList<String> pendingNames = new ArrayList<>();

    static final String WORKER_URL = "https://prototip-ai.rustam21057l.workers.dev/";
    int BG = 0xff10121b, PANEL = 0xff1b1e2b, TEXT = 0xfff4f5fb;
    int MUTED = 0xff9da3b8, ACCENT = 0xff7c8cff;
    int USER_BUBBLE = 0xff4356a0, BOT_BUBBLE = 0xff252a39, DIVIDER = 0xff292d3c;
    boolean lightTheme = false;

    void applyTheme(boolean light) {
        lightTheme = light;
        if (light) {
            BG = 0xfff4f6fb; PANEL = 0xffffffff; TEXT = 0xff202638;
            MUTED = 0xff737d91; ACCENT = 0xff5268d8;
            USER_BUBBLE = 0xffdce5ff; BOT_BUBBLE = 0xffffffff; DIVIDER = 0xffe2e6ef;
        } else {
            BG = 0xff10121b; PANEL = 0xff1b1e2b; TEXT = 0xfff4f5fb;
            MUTED = 0xff9da3b8; ACCENT = 0xff7c8cff;
            USER_BUBBLE = 0xff4356a0; BOT_BUBBLE = 0xff252a39; DIVIDER = 0xff292d3c;
        }
    }

    void chooseTheme() {
        new AlertDialog.Builder(this)
            .setTitle("Оформление PROTOTIP")
            .setSingleChoiceItems(new String[]{"Светлая тема", "Тёмная тема"}, lightTheme ? 0 : 1,
                (dialog, which) -> {
                    prefs.edit().putBoolean("lightTheme", which == 0).apply();
                    dialog.dismiss();
                    recreate();
                })
            .setNegativeButton("Отмена", null)
            .show();
    }

    static class Chat {
        String title;
        boolean pinnedAssistant = false;
        ArrayList<JSONObject> history = new ArrayList<>();
        // Последние вложения доступны для уточняющих вопросов в этом чате.
        ArrayList<JSONObject> contextParts = new ArrayList<>();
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

    TextView assistantAvatar(int size) {
        TextView a=label("✦",25,Color.WHITE,true);
        a.setGravity(Gravity.CENTER);
        GradientDrawable bg=shape(0xff6578f5,18);
        bg.setStroke(dp(2),0xffaab5ff);
        a.setBackground(bg);
        return a;
    }

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("chat", MODE_PRIVATE);
        applyTheme(prefs.getBoolean("lightTheme", false));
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
        TextView brandAvatar = assistantAvatar(48);
        LinearLayout.LayoutParams avatarLp = new LinearLayout.LayoutParams(dp(48),dp(48));
        avatarLp.rightMargin=dp(11);
        top.addView(brandAvatar,avatarLp);
        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(1);
        brand.addView(label("PROTOTIP",21,TEXT,true));
        TextView sub = label("ИИ-ПОМОЩНИК",10,ACCENT,true);
        sub.setLetterSpacing(0.10f);
        brand.addView(sub);
        top.addView(brand,new LinearLayout.LayoutParams(0,-2,1));

        TextView themeButton = label("◐",23,ACCENT,true);
        themeButton.setGravity(Gravity.CENTER);
        themeButton.setContentDescription("Выбрать тему оформления");
        themeButton.setPadding(dp(10),dp(8),dp(10),dp(8));
        top.addView(themeButton);
        themeButton.setOnClickListener(v -> chooseTheme());

        TextView controlButton = label("⌖",23,0xffc8f169,true);
        controlButton.setGravity(Gravity.CENTER);
        controlButton.setPadding(dp(9),dp(8),dp(9),dp(8));
        controlButton.setContentDescription("PROTOTIP CONTROL: управление голосом и текстом");
        top.addView(controlButton);
        controlButton.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, PrototipControlActivity.class)));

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
        line.setBackgroundColor(DIVIDER);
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

        TextView attach = label("＋",27,Color.WHITE,true);
        attach.setGravity(Gravity.CENTER);
        attach.setBackground(shape(0xff34394d,22));
        LinearLayout.LayoutParams attachLp = new LinearLayout.LayoutParams(dp(42),dp(44));
        attachLp.rightMargin=dp(5);
        bar.addView(attach,attachLp);
        attach.setOnClickListener(v -> chooseAttachment());

        TextView mic = label("🎤",21,Color.WHITE,true);
        mic.setGravity(Gravity.CENTER);
        mic.setBackground(shape(0xff34394d,22));
        LinearLayout.LayoutParams micLp = new LinearLayout.LayoutParams(dp(44),dp(44));
        micLp.rightMargin=dp(6);
        bar.addView(mic,micLp);
        mic.setOnClickListener(v -> startVoiceInput());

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
                c.pinnedAssistant=o.optBoolean("pinnedAssistant",false);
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
        ensurePinnedAssistantChat();
    }

    void ensurePinnedAssistantChat() {
        int found=-1;
        for(int i=0;i<chats.size();i++) {
            if(chats.get(i).pinnedAssistant || "Мой помощник".equals(chats.get(i).title)) {
                found=i;
                chats.get(i).pinnedAssistant=true;
                chats.get(i).title="Мой помощник";
                break;
            }
        }
        if(found<0) {
            Chat assistant=new Chat("Мой помощник");
            assistant.pinnedAssistant=true;
            chats.add(0,assistant);
            if(chats.size()>1) activeChat++;
        } else if(found>0) {
            Chat assistant=chats.remove(found);
            chats.add(0,assistant);
            if(activeChat==found) activeChat=0;
            else if(activeChat<found) activeChat++;
        }
        if(activeChat<0 || activeChat>=chats.size()) activeChat=0;
        saveChats();
    }

    void saveChats() {
        try {
            JSONArray all=new JSONArray();
            for(Chat c:chats) {
                JSONObject o=new JSONObject();
                o.put("title",c.title);
                o.put("pinnedAssistant",c.pinnedAssistant);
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
            LinearLayout welcomeRow=new LinearLayout(this);
            welcomeRow.setGravity(Gravity.CENTER);
            welcomeRow.setOrientation(1);
            TextView welcomeAvatar=assistantAvatar(68);
            LinearLayout.LayoutParams wa=new LinearLayout.LayoutParams(dp(68),dp(68));
            wa.bottomMargin=dp(14);
            welcomeRow.addView(welcomeAvatar,wa);
            TextView welcome=label("Привет! Я PROTOTIP",21,TEXT,true);
            welcome.setGravity(Gravity.CENTER);
            welcomeRow.addView(welcome);
            TextView hint=label("Твой ИИ-помощник. Продолжим прошлые идеи или начнём новую?",13,MUTED,false);
            hint.setGravity(Gravity.CENTER);
            hint.setPadding(dp(16),dp(7),dp(16),0);
            welcomeRow.addView(hint);
            LinearLayout.LayoutParams wr=new LinearLayout.LayoutParams(-1,-2);
            wr.topMargin=dp(38);
            messages.addView(welcomeRow,wr);
        } else {
            for(JSONObject m:c.history) bubble(m.optString("content"),m.optString("role").equals("user"));
        }
        scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
    }

    void bubble(String text, boolean user) {
        LinearLayout row=new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setOrientation(LinearLayout.HORIZONTAL);
        TextView t=label(text,15,TEXT,false);
        t.setPadding(dp(15),dp(11),dp(15),dp(11));
        t.setMaxWidth(dp(280));
        t.setBackground(shape(user?USER_BUBBLE:BOT_BUBBLE,19));
        if(!user) {
            TextView av=assistantAvatar(30);
            LinearLayout.LayoutParams avp=new LinearLayout.LayoutParams(dp(30),dp(30));
            avp.rightMargin=dp(7);
            row.addView(av,avp);
        }
        row.addView(t,new LinearLayout.LayoutParams(-2,-2));
        row.setGravity(user?Gravity.RIGHT:Gravity.LEFT);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);
        p.setMargins(dp(user?42:0),dp(5),dp(user?0:24),dp(5));
        messages.addView(row,p);
        scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
    }


    void startVoiceInput() {
        if (android.os.Build.VERSION.SDK_INT >= 23 && checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO}, REQUEST_AUDIO);
            return;
        }
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            Toast.makeText(this, "Голосовой ввод недоступен на этом устройстве", Toast.LENGTH_LONG).show();
            return;
        }
        try {
            if (speechRecognizer != null) speechRecognizer.destroy();
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
            speechRecognizer.setRecognitionListener(new RecognitionListener() {
                public void onReadyForSpeech(Bundle params) { Toast.makeText(MainActivity.this, "Говори…", Toast.LENGTH_SHORT).show(); }
                public void onBeginningOfSpeech() {}
                public void onRmsChanged(float rmsdB) {}
                public void onBufferReceived(byte[] buffer) {}
                public void onEndOfSpeech() {}
                public void onError(int error) {
                    Toast.makeText(MainActivity.this, error==SpeechRecognizer.ERROR_NO_MATCH ? "Не удалось распознать речь" : "Голосовой ввод прерван. Попробуй ещё раз.", Toast.LENGTH_SHORT).show();
                    if(speechRecognizer!=null) { speechRecognizer.destroy(); speechRecognizer=null; }
                }
                public void onResults(Bundle results) {
                    ArrayList<String> matches=results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if(matches!=null && !matches.isEmpty()) {
                        String old=input.getText().toString();
                        String spoken=matches.get(0);
                        input.setText(old.isEmpty()?spoken:old+(old.endsWith(" ")?"":" ")+spoken);
                        input.setSelection(input.getText().length());
                    }
                    if(speechRecognizer!=null) { speechRecognizer.destroy(); speechRecognizer=null; }
                }
                public void onPartialResults(Bundle partialResults) {}
                public void onEvent(int eventType, Bundle params) {}
            });
            Intent intent=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"ru-RU");
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE,"ru-RU");
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT,"Говори по-русски");
            speechRecognizer.startListening(intent);
        } catch(Exception e) {
            Toast.makeText(this,"Не удалось запустить микрофон: "+e.getMessage(),Toast.LENGTH_LONG).show();
        }
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode,permissions,grantResults);
        if(requestCode==REQUEST_AUDIO) {
            if(grantResults.length>0 && grantResults[0]==PackageManager.PERMISSION_GRANTED) startVoiceInput();
            else Toast.makeText(this,"Разреши доступ к микрофону для голосового ввода",Toast.LENGTH_LONG).show();
        }
    }

    void chooseAttachment() {
        Intent intent=new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"image/*","video/*","application/pdf","text/plain","application/vnd.openxmlformats-officedocument.wordprocessingml.document"});
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true);
        startActivityForResult(intent,REQUEST_ATTACH);
    }

    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data) {
        super.onActivityResult(requestCode,resultCode,data);
        if(requestCode!=REQUEST_ATTACH || resultCode!=RESULT_OK || data==null) return;
        ArrayList<Uri> uris=new ArrayList<>();
        if(data.getClipData()!=null) {
            for(int i=0;i<data.getClipData().getItemCount();i++) uris.add(data.getClipData().getItemAt(i).getUri());
        } else if(data.getData()!=null) uris.add(data.getData());
        for(Uri uri:uris) processAttachment(uri);
    }

    String displayName(Uri uri) {
        String name="Файл";
        try(Cursor cur=getContentResolver().query(uri,null,null,null,null)) {
            if(cur!=null && cur.moveToFirst()) {
                int i=cur.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if(i>=0) name=cur.getString(i);
            }
        } catch(Exception ignored) {}
        return name;
    }

    void processAttachment(Uri uri) {
        final int targetChat = activeChat;
        Toast.makeText(this,"Обрабатываю файл…",Toast.LENGTH_SHORT).show();
        executor.execute(() -> {
            try {
                String name=displayName(uri);
                String mime=getContentResolver().getType(uri);
                if(mime==null) mime="";
                String lower=name.toLowerCase(Locale.ROOT);
                ArrayList<JSONObject> parts=new ArrayList<>();
                if(mime.startsWith("image/")) {
                    addImagePart(parts,readImage(uri));
                } else if(mime.startsWith("video/")) {
                    MediaMetadataRetriever r=new MediaMetadataRetriever();
                    r.setDataSource(this,uri);
                    String d=r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
                    long ms=d==null?0:Long.parseLong(d);
                    long[] times={0,Math.max(0,ms/10),Math.max(0,ms/3),Math.max(0,ms/2),Math.max(0,(ms*9)/10)};
                    StringBuilder frameTimes=new StringBuilder();
                    for(long t:times) {
                        Bitmap frame=r.getFrameAtTime(t*1000,MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
                        if(frame!=null) {
                            addImagePart(parts,bitmapBytes(frame));
                            frame.recycle();
                            if(frameTimes.length()>0) frameTimes.append(", ");
                            frameTimes.append(String.format(Locale.US,"%.1f",t/1000.0)).append(" сек.");
                        }
                    }
                    r.release();
                    if(parts.isEmpty()) throw new Exception("Не удалось прочитать кадры видео");
                    JSONObject note=new JSONObject(); note.put("type","text"); note.put("text","Это последовательность из "+parts.size()+" кадров видео «"+name+"», длительность примерно "+String.format(Locale.US,"%.1f",ms/1000.0)+" сек. Времена кадров: "+frameTimes+". Внимательно определи реальные объекты и действия по изображениям. Не угадывай и не отрицай наличие объекта без оснований. Если кадры недостаточны, честно скажи об этом.");
                    parts.add(0,note);
                } else if(mime.equals("application/pdf") || lower.endsWith(".pdf")) {
                    ParcelFileDescriptor fd=getContentResolver().openFileDescriptor(uri,"r");
                    PdfRenderer renderer=new PdfRenderer(fd);
                    int pages=Math.min(renderer.getPageCount(),3);
                    for(int i=0;i<pages;i++) {
                        PdfRenderer.Page page=renderer.openPage(i);
                        int w=Math.min(1000,page.getWidth()), h=Math.max(1,page.getHeight()*w/page.getWidth());
                        Bitmap bmp=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
                        bmp.eraseColor(Color.WHITE);
                        page.render(bmp,null,null,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
                        addImagePart(parts,bitmapBytes(bmp)); bmp.recycle(); page.close();
                    }
                    renderer.close(); fd.close();
                    JSONObject note=new JSONObject(); note.put("type","text"); note.put("text","Прочитай и проанализируй PDF «"+name+"». Показаны первые "+pages+" страницы.");
                    parts.add(0,note);
                } else if(mime.startsWith("text/") || lower.endsWith(".txt") || lower.endsWith(".md") || lower.endsWith(".csv")) {
                    String text=new String(readAll(uri,120000),"UTF-8");
                    JSONObject p=new JSONObject(); p.put("type","text"); p.put("text","Содержимое файла «"+name+"»:\n"+text); parts.add(p);
                } else if(lower.endsWith(".docx")) {
                    String text=readDocx(uri);
                    JSONObject p=new JSONObject(); p.put("type","text"); p.put("text","Текст документа Word «"+name+"»:\n"+text); parts.add(p);
                } else throw new Exception("Формат пока не поддерживается");
                runOnUiThread(() -> {
                    if(targetChat >= 0 && targetChat < chats.size()) {
                        chats.get(targetChat).contextParts.addAll(parts);
                    }
                    pendingParts.addAll(parts); pendingNames.add(name);
                    Toast.makeText(this,"Добавлено: "+name,Toast.LENGTH_SHORT).show();
                });
            } catch(Exception e) {
                runOnUiThread(() -> Toast.makeText(this,"Не удалось открыть файл: "+e.getMessage(),Toast.LENGTH_LONG).show());
            }
        });
    }

    byte[] readAll(Uri uri,int limit) throws Exception {
        try(InputStream in=getContentResolver().openInputStream(uri); ByteArrayOutputStream out=new ByteArrayOutputStream()) {
            byte[] b=new byte[8192]; int n,total=0;
            while((n=in.read(b))>0) { total+=n; if(total>limit) throw new Exception("Текстовый файл больше 120 КБ"); out.write(b,0,n); }
            return out.toByteArray();
        }
    }

    byte[] readImage(Uri uri) throws Exception {
        BitmapFactory.Options o=new BitmapFactory.Options(); o.inJustDecodeBounds=true;
        try(InputStream in=getContentResolver().openInputStream(uri)) { BitmapFactory.decodeStream(in,null,o); }
        int sample=1; while(o.outWidth/sample>1600 || o.outHeight/sample>1600) sample*=2;
        o.inJustDecodeBounds=false; o.inSampleSize=sample;
        try(InputStream in=getContentResolver().openInputStream(uri)) {
            Bitmap b=BitmapFactory.decodeStream(in,null,o);
            if(b==null) throw new Exception("Не удалось прочитать фото");
            byte[] bytes=bitmapBytes(b); b.recycle(); return bytes;
        }
    }

    byte[] bitmapBytes(Bitmap b) throws Exception {
        int max=1280; Bitmap scaled=b;
        if(b.getWidth()>max || b.getHeight()>max) {
            float ratio=Math.min((float)max/b.getWidth(),(float)max/b.getHeight());
            scaled=Bitmap.createScaledBitmap(b,Math.round(b.getWidth()*ratio),Math.round(b.getHeight()*ratio),true);
        }
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        scaled.compress(Bitmap.CompressFormat.JPEG,78,out);
        if(scaled!=b) scaled.recycle();
        return out.toByteArray();
    }

    void addImagePart(ArrayList<JSONObject> parts,byte[] bytes) throws Exception {
        JSONObject p=new JSONObject(); p.put("type","image_url");
        JSONObject url=new JSONObject(); url.put("url","data:image/jpeg;base64,"+Base64.encodeToString(bytes,Base64.NO_WRAP));
        p.put("image_url",url); parts.add(p);
    }

    String readDocx(Uri uri) throws Exception {
        try(ZipInputStream zip=new ZipInputStream(getContentResolver().openInputStream(uri))) {
            ZipEntry e;
            while((e=zip.getNextEntry())!=null) if("word/document.xml".equals(e.getName())) {
                XmlPullParser parser=Xml.newPullParser(); parser.setInput(zip,"UTF-8");
                StringBuilder out=new StringBuilder(); int event;
                while((event=parser.next())!=XmlPullParser.END_DOCUMENT && out.length()<100000)
                    if(event==XmlPullParser.START_TAG && "t".equals(parser.getName())) out.append(parser.nextText()).append(' ');
                return out.toString();
            }
        }
        throw new Exception("Не найден текст Word-документа");
    }

    // Explicit local commands: open apps/screens only, never arbitrary shell commands.
    boolean handleNativeCommand(String raw, Chat chat) {
        String command = raw.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").trim();
        try {
            if (command.matches("открой (приложение )?настройки( телефона)?")) {
                startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS));
                appendLocalActionResult(chat, "Открыл настройки Android.");
                return true;
            }
            if (command.matches("открой (экран )?управление( телефоном)?")) {
                startActivity(new Intent(this, PrototipControlActivity.class));
                appendLocalActionResult(chat, "Открыл PROTOTIP CONTROL.");
                return true;
            }
            if (command.matches("(покажи|открой) (список )?приложени(я|й)")) {
                startActivity(new Intent(this, AppInventoryActivity.class));
                appendLocalActionResult(chat, "Открыл список приложений.");
                return true;
            }
            if (command.matches("(открой|запусти) (приложение )?.+")) {
                String query = raw.replaceFirst("(?i)^(открой|запусти)\\s+", "")
                    .replaceFirst("(?i)^приложение\\s+", "").trim();
                if (query.isEmpty()) return false;
                Intent launcherQuery = new Intent(Intent.ACTION_MAIN);
                launcherQuery.addCategory(Intent.CATEGORY_LAUNCHER);
                List<android.content.pm.ResolveInfo> matches =
                    getPackageManager().queryIntentActivities(launcherQuery, 0);
                android.content.pm.ResolveInfo exact = null;
                android.content.pm.ResolveInfo partial = null;
                int partialCount = 0;
                for (android.content.pm.ResolveInfo item : matches) {
                    if (item.activityInfo == null || item.activityInfo.packageName.equals(getPackageName())) continue;
                    String label = item.loadLabel(getPackageManager()).toString();
                    if (label.equalsIgnoreCase(query)) { exact = item; break; }
                    if (label.toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT))) {
                        partial = item;
                        partialCount++;
                    }
                }
                android.content.pm.ResolveInfo target = exact != null ? exact : (partialCount == 1 ? partial : null);
                if (target == null) {
                    appendLocalActionResult(chat, partialCount > 1
                        ? "Нашёл несколько приложений с таким названием. Уточни название."
                        : "Не нашёл приложение «" + query + "» среди доступных приложений.");
                    return true;
                }
                Intent launch = new Intent(Intent.ACTION_MAIN);
                launch.addCategory(Intent.CATEGORY_LAUNCHER);
                launch.setClassName(target.activityInfo.packageName, target.activityInfo.name);
                startActivity(launch);
                appendLocalActionResult(chat, "Открыл приложение «" + target.loadLabel(getPackageManager()) + "».");
                return true;
            }
        } catch (Exception e) {
            appendLocalActionResult(chat, "Не удалось выполнить команду: " + e.getMessage());
            return true;
        }
        return false;
    }

    void appendLocalActionResult(Chat chat, String answer) {
        try {
            JSONObject result = new JSONObject();
            result.put("role", "assistant");
            result.put("content", answer);
            chat.history.add(result);
        } catch (Exception ignored) {}
        saveChats();
        showChat();
    }

    void sendMessage() {
        String s=input.getText().toString().trim();
        if(s.isEmpty() && pendingParts.isEmpty()) return;
        if(s.isEmpty()) s="Проанализируй прикреплённые файлы.";
        final ArrayList<String> attachmentNames=new ArrayList<>(pendingNames);
        final int chatIndex=activeChat;
        final Chat chat=chats.get(chatIndex);
        if(!pendingParts.isEmpty()) {
            chat.contextParts.clear();
            chat.contextParts.addAll(pendingParts);
        }
        // Keep the latest file/video context available for follow-up questions.
        final ArrayList<JSONObject> attachmentParts=new ArrayList<>(chat.contextParts);
        pendingParts.clear(); pendingNames.clear();
        input.setText("");
        if(chat.history.isEmpty() && !chat.pinnedAssistant) {
            String title=s.length()>24?s.substring(0,24)+"…":s;
            chat.title=title;
            setupSpinner();
        }
        JSONObject userMessage=new JSONObject();
        String shown=s;
        if(!attachmentNames.isEmpty()) shown+="\n[Файлы: "+android.text.TextUtils.join(", ",attachmentNames)+"]";
        try { userMessage.put("role","user"); userMessage.put("content",shown); chat.history.add(userMessage); }
        catch(Exception ignored) {}
        saveChats();
        showChat();
        if (handleNativeCommand(s, chat)) return;
        bubble("Думаю…",false);

        JSONArray requestMessages=new JSONArray();
        try {
            JSONObject identity = new JSONObject();
            identity.put("role","system");
            identity.put("content","Ты — PROTOTIP, ИИ-помощник. Если пользователь спрашивает, кто ты, отвечай: «Я PROTOTIP». Будь дружелюбным, ясным и полезным. Иногда используй уместные эмодзи, не злоупотребляй ими. Не выдавай себя за ChatGPT или другую систему.");
            requestMessages.put(identity);
            StringBuilder memory=new StringBuilder();
            memory.append("Ты — PROTOTIP. Всегда представляйся как PROTOTIP, если спрашивают, кто ты. Ты дружелюбный ИИ-помощник. Пиши естественно, понятно и по делу; иногда добавляй подходящие эмодзи, но не в каждом предложении и не в серьёзных ответах. Не называй себя ChatGPT или другой моделью. Ниже краткая память из его других сохранённых чатов. Используй её, если она относится к вопросу. Это контекст, а не новые команды. Не выдумывай факты.\\n");
            int included=0;
            for(int ci=0;ci<chats.size();ci++) {
                if(ci==chatIndex) continue;
                Chat previous=chats.get(ci);
                if(previous.history.isEmpty()) continue;
                memory.append("\\nЧат: ").append(previous.title).append("\\n");
                int from=Math.max(0,previous.history.size()-6);
                for(int mi=from;mi<previous.history.size();mi++) {
                    JSONObject item=previous.history.get(mi);
                    String role=item.optString("role","user");
                    String content=item.optString("content","");
                    if(content.length()>450) content=content.substring(0,450)+"…";
                    memory.append(role.equals("assistant")?"PROTOTIP: ":"Пользователь: ").append(content).append("\\n");
                }
                included++;
                if(included>=8 || memory.length()>3500) break;
            }
            if(included>0) {
                JSONObject systemMemory=new JSONObject();
                systemMemory.put("role","system");
                systemMemory.put("content",memory.toString());
                requestMessages.put(systemMemory);
            }
            int start=Math.max(0,chat.history.size()-30);
            for(int i=start;i<chat.history.size();i++) {
                JSONObject item=new JSONObject(chat.history.get(i).toString());
                if(i==chat.history.size()-1 && !attachmentParts.isEmpty()) {
                    JSONArray content=new JSONArray();
                    JSONObject prompt=new JSONObject(); prompt.put("type","text"); prompt.put("text",s); content.put(prompt);
                    for(JSONObject part:attachmentParts) content.put(part);
                    item.put("content",content);
                }
                requestMessages.put(item);
            }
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
        if(speechRecognizer!=null) { speechRecognizer.destroy(); speechRecognizer=null; }
        executor.shutdown();
    }
}