import os

def write(path, content):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(content)

# ============ TRANSLATOR ============
write("app/src/main/res/layout/activity_translator.xml", """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="#F8F9FA">

    <androidx.appcompat.widget.Toolbar
        android:id="@+id/toolbar"
        android:layout_width="match_parent"
        android:layout_height="?attr/actionBarSize"
        android:background="?attr/colorPrimary"
        app:titleTextColor="#FFFFFF"
        app:title="Universal Translator"/>

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:background="#FFFFFF"
        android:padding="8dp"
        android:gravity="center_vertical"
        android:elevation="2dp">

        <Spinner
            android:id="@+id/spinnerFrom"
            android:layout_width="0dp"
            android:layout_height="40dp"
            android:layout_weight="1"
            android:background="@drawable/ic_search"
            android:padding="4dp"/>

        <ImageView
            android:id="@+id/btnSwapLang"
            android:layout_width="40dp"
            android:layout_height="40dp"
            android:src="@drawable/ic_swap"
            android:tint="@color/primary"
            android:padding="8dp"
            android:background="?attr/selectableItemBackgroundBorderless"/>

        <Spinner
            android:id="@+id/spinnerTo"
            android:layout_width="0dp"
            android:layout_height="40dp"
            android:layout_weight="1"
            android:padding="4dp"/>
    </LinearLayout>

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1"
        android:orientation="vertical"
        android:background="#FFFFFF"
        android:margin="8dp">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="0dp"
            android:layout_weight="1"
            android:orientation="vertical"
            android:padding="8dp"
            android:background="#F8F9FA"
            android:layout_margin="8dp">

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="horizontal"
                android:gravity="center_vertical">
                <TextView
                    android:id="@+id/txtFromLang"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:textColor="@color/primary"
                    android:textSize="12sp"
                    android:textStyle="bold"
                    android:text="English"/>
                <ImageView
                    android:id="@+id/btnClearInput"
                    android:layout_width="24dp"
                    android:layout_height="24dp"
                    android:src="@drawable/ic_clear"
                    android:tint="#9E9E9E"
                    android:background="?attr/selectableItemBackgroundBorderless"/>
                <ImageView
                    android:id="@+id/btnMicInput"
                    android:layout_width="24dp"
                    android:layout_height="24dp"
                    android:src="@drawable/ic_record"
                    android:tint="@color/primary"
                    android:layout_marginStart="8dp"
                    android:background="?attr/selectableItemBackgroundBorderless"/>
            </LinearLayout>

            <EditText
                android:id="@+id/editTextInput"
                android:layout_width="match_parent"
                android:layout_height="0dp"
                android:layout_weight="1"
                android:hint="Enter text to translate..."
                android:background="@null"
                android:textSize="16sp"
                android:gravity="top"
                android:inputType="textMultiLine"
                android:maxLines="6"/>
        </LinearLayout>

        <Button
            android:id="@+id/btnTranslate"
            android:layout_width="match_parent"
            android:layout_height="48dp"
            android:text="TRANSLATE"
            android:backgroundTint="@color/primary"
            android:textColor="#FFFFFF"
            android:layout_marginStart="8dp"
            android:layout_marginEnd="8dp"/>

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="0dp"
            android:layout_weight="1"
            android:orientation="vertical"
            android:padding="8dp"
            android:background="#E8F5E9"
            android:layout_margin="8dp">

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="horizontal"
                android:gravity="center_vertical">
                <TextView
                    android:id="@+id/txtToLang"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:textColor="#2E7D32"
                    android:textSize="12sp"
                    android:textStyle="bold"
                    android:text="Spanish"/>
                <ImageView
                    android:id="@+id/btnCopyOutput"
                    android:layout_width="24dp"
                    android:layout_height="24dp"
                    android:src="@drawable/ic_file"
                    android:tint="#9E9E9E"
                    android:background="?attr/selectableItemBackgroundBorderless"/>
                <ImageView
                    android:id="@+id/btnSpeakOutput"
                    android:layout_width="24dp"
                    android:layout_height="24dp"
                    android:src="@drawable/ic_volume"
                    android:tint="#2E7D32"
                    android:layout_marginStart="8dp"
                    android:background="?attr/selectableItemBackgroundBorderless"/>
            </LinearLayout>

            <TextView
                android:id="@+id/txtTranslationOutput"
                android:layout_width="match_parent"
                android:layout_height="0dp"
                android:layout_weight="1"
                android:text="Translation will appear here..."
                android:textSize="16sp"
                android:textColor="#1B5E20"
                android:gravity="top"
                android:paddingTop="8dp"/>
        </LinearLayout>
    </LinearLayout>

    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/recyclerHistory"
        android:layout_width="match_parent"
        android:layout_height="120dp"
        android:background="#FFFFFF"
        android:padding="4dp"/>

</LinearLayout>
""")

write("app/src/main/java/com/example/tool/tools/translator/TranslatorActivity.java", """package com.example.tool.tools.translator;

import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.multitool.R;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TranslatorActivity extends AppCompatActivity {

    private Spinner spinnerFrom, spinnerTo;
    private EditText editTextInput;
    private TextView txtTranslationOutput, txtFromLang, txtToLang;
    private ImageView btnSwapLang, btnClearInput, btnMicInput, btnCopyOutput, btnSpeakOutput;
    private RecyclerView recyclerHistory;
    private TextToSpeech tts;
    private SharedPreferences prefs;
    private List<String[]> history = new ArrayList<>();
    private HistoryAdapter historyAdapter;

    private static final String[] LANGUAGE_NAMES = {
        "Auto Detect", "English", "Spanish", "French", "German", "Italian", "Portuguese",
        "Russian", "Chinese (Simplified)", "Chinese (Traditional)", "Japanese", "Korean",
        "Arabic", "Hindi", "Bengali", "Turkish", "Dutch", "Polish", "Swedish", "Norwegian",
        "Danish", "Finnish", "Greek", "Czech", "Romanian", "Hungarian", "Thai", "Vietnamese",
        "Indonesian", "Malay", "Filipino", "Swahili", "Ukrainian", "Hebrew", "Persian"
    };

    private static final String[] LANGUAGE_CODES = {
        "auto", "en", "es", "fr", "de", "it", "pt",
        "ru", "zh-CN", "zh-TW", "ja", "ko",
        "ar", "hi", "bn", "tr", "nl", "pl", "sv", "no",
        "da", "fi", "el", "cs", "ro", "hu", "th", "vi",
        "id", "ms", "tl", "sw", "uk", "he", "fa"
    };

    private int fromIndex = 1; // English
    private int toIndex = 2;   // Spanish

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_translator);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        prefs = getSharedPreferences("translator", MODE_PRIVATE);
        initViews();
        setupSpinners();
        setupTTS();
        loadHistory();
    }

    private void initViews() {
        spinnerFrom = findViewById(R.id.spinnerFrom);
        spinnerTo = findViewById(R.id.spinnerTo);
        editTextInput = findViewById(R.id.editTextInput);
        txtTranslationOutput = findViewById(R.id.txtTranslationOutput);
        txtFromLang = findViewById(R.id.txtFromLang);
        txtToLang = findViewById(R.id.txtToLang);
        btnSwapLang = findViewById(R.id.btnSwapLang);
        btnClearInput = findViewById(R.id.btnClearInput);
        btnMicInput = findViewById(R.id.btnMicInput);
        btnCopyOutput = findViewById(R.id.btnCopyOutput);
        btnSpeakOutput = findViewById(R.id.btnSpeakOutput);
        recyclerHistory = findViewById(R.id.recyclerHistory);

        historyAdapter = new HistoryAdapter(history, item -> {
            editTextInput.setText(item[0]);
            txtTranslationOutput.setText(item[1]);
        });
        recyclerHistory.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        recyclerHistory.setAdapter(historyAdapter);

        findViewById(R.id.btnTranslate).setOnClickListener(v -> translate());
        if (btnSwapLang != null) btnSwapLang.setOnClickListener(v -> swapLanguages());
        if (btnClearInput != null) btnClearInput.setOnClickListener(v -> { editTextInput.setText(""); txtTranslationOutput.setText(""); });
        if (btnMicInput != null) btnMicInput.setOnClickListener(v -> startVoiceInput());
        if (btnCopyOutput != null) btnCopyOutput.setOnClickListener(v -> copyToClipboard());
        if (btnSpeakOutput != null) btnSpeakOutput.setOnClickListener(v -> speakTranslation());
    }

    private void setupSpinners() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, LANGUAGE_NAMES);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        if (spinnerFrom != null) { spinnerFrom.setAdapter(adapter); spinnerFrom.setSelection(fromIndex); spinnerFrom.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) { fromIndex = pos; if (txtFromLang != null) txtFromLang.setText(LANGUAGE_NAMES[pos]); } @Override public void onNothingSelected(AdapterView<?> p) {} }); }
        if (spinnerTo != null) { spinnerTo.setAdapter(adapter); spinnerTo.setSelection(toIndex); spinnerTo.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) { toIndex = pos; if (txtToLang != null) txtToLang.setText(LANGUAGE_NAMES[pos]); } @Override public void onNothingSelected(AdapterView<?> p) {} }); }
    }

    private void setupTTS() {
        tts = new TextToSpeech(this, status -> {});
    }

    private void translate() {
        String text = editTextInput != null ? editTextInput.getText().toString().trim() : "";
        if (text.isEmpty()) { Toast.makeText(this, "Enter text to translate", Toast.LENGTH_SHORT).show(); return; }
        String from = LANGUAGE_CODES[fromIndex];
        String to = LANGUAGE_CODES[toIndex];
        if (txtTranslationOutput != null) txtTranslationOutput.setText("Translating...");
        new TranslateTask(from, to, result -> {
            if (txtTranslationOutput != null) txtTranslationOutput.setText(result);
            String[] entry = {text, result, LANGUAGE_NAMES[fromIndex] + " ? " + LANGUAGE_NAMES[toIndex]};
            history.add(0, entry);
            if (history.size() > 20) history.remove(history.size() - 1);
            historyAdapter.notifyDataSetChanged();
            saveHistory();
        }).execute(text);
    }

    private void swapLanguages() {
        int tmp = fromIndex;
        fromIndex = toIndex == 0 ? 1 : toIndex;
        toIndex = tmp == 0 ? 1 : tmp;
        if (spinnerFrom != null) spinnerFrom.setSelection(fromIndex);
        if (spinnerTo != null) spinnerTo.setSelection(toIndex);
        String inputText = editTextInput != null ? editTextInput.getText().toString() : "";
        String outputText = txtTranslationOutput != null ? txtTranslationOutput.getText().toString() : "";
        if (!outputText.isEmpty() && !outputText.equals("Translation will appear here...") && !outputText.equals("Translating...")) {
            if (editTextInput != null) editTextInput.setText(outputText);
            if (txtTranslationOutput != null) txtTranslationOutput.setText(inputText);
        }
    }

    private void startVoiceInput() {
        try {
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, LANGUAGE_CODES[fromIndex].equals("auto") ? Locale.getDefault() : new Locale(LANGUAGE_CODES[fromIndex]));
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to translate...");
            startActivityForResult(intent, 9001);
        } catch (Exception e) { Toast.makeText(this, "Voice input not available", Toast.LENGTH_SHORT).show(); }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 9001 && resultCode == RESULT_OK && data != null) {
            List<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (results != null && !results.isEmpty()) {
                if (editTextInput != null) editTextInput.setText(results.get(0));
                translate();
            }
        }
    }

    private void copyToClipboard() {
        String text = txtTranslationOutput != null ? txtTranslationOutput.getText().toString() : "";
        if (!text.isEmpty()) {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) { cm.setPrimaryClip(ClipData.newPlainText("translation", text)); Toast.makeText(this, "Copied to clipboard", Toast.LENGTH_SHORT).show(); }
        }
    }

    private void speakTranslation() {
        String text = txtTranslationOutput != null ? txtTranslationOutput.getText().toString() : "";
        if (!text.isEmpty() && tts != null) {
            try {
                Locale locale = new Locale(LANGUAGE_CODES[toIndex].replace("-CN","").replace("-TW",""));
                tts.setLanguage(locale);
            } catch (Exception e) {}
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null);
        }
    }

    private void saveHistory() {
        try {
            JSONArray arr = new JSONArray();
            for (String[] item : history) {
                JSONObject obj = new JSONObject();
                obj.put("input", item[0]); obj.put("output", item[1]); obj.put("langs", item[2]);
                arr.put(obj);
            }
            prefs.edit().putString("history", arr.toString()).apply();
        } catch (Exception e) {}
    }

    private void loadHistory() {
        history.clear();
        try {
            String json = prefs.getString("history", "[]");
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                history.add(new String[]{obj.getString("input"), obj.getString("output"), obj.getString("langs")});
            }
        } catch (Exception e) {}
        historyAdapter.notifyDataSetChanged();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, 1, 0, "Clear History").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        menu.add(0, 2, 0, "Detect Language").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home: onBackPressed(); return true;
            case 1: history.clear(); historyAdapter.notifyDataSetChanged(); saveHistory(); Toast.makeText(this,"History cleared",Toast.LENGTH_SHORT).show(); return true;
            case 2: fromIndex = 0; if (spinnerFrom != null) spinnerFrom.setSelection(0); return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (tts != null) { tts.stop(); tts.shutdown(); }
    }

    private static class TranslateTask extends AsyncTask<String, Void, String> {
        private final String from, to;
        private final java.util.function.Consumer<String> callback;
        TranslateTask(String from, String to, java.util.function.Consumer<String> cb) { this.from=from; this.to=to; this.callback=cb; }
        @Override protected String doInBackground(String... params) {
            try {
                String text = params[0];
                String sourceLang = from.equals("auto") ? "" : "&sl=" + from;
                String url = "https://translate.googleapis.com/translate_a/single?client=gtx" + sourceLang + "&tl=" + to + "&dt=t&q=" + URLEncoder.encode(text, "UTF-8");
                HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
                conn.setRequestProperty("User-Agent", "Mozilla/5.0");
                conn.setConnectTimeout(10000); conn.setReadTimeout(10000);
                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
                StringBuilder sb = new StringBuilder(); String line;
                while ((line = br.readLine()) != null) sb.append(line);
                br.close();
                JSONArray arr = new JSONArray(sb.toString());
                JSONArray translations = arr.getJSONArray(0);
                StringBuilder result = new StringBuilder();
                for (int i = 0; i < translations.length(); i++) {
                    JSONArray part = translations.getJSONArray(i);
                    if (!part.isNull(0)) result.append(part.getString(0));
                }
                return result.toString();
            } catch (Exception e) { return "Translation failed: " + e.getMessage(); }
        }
        @Override protected void onPostExecute(String result) { callback.accept(result); }
    }

    static class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.VH> {
        private final List<String[]> items;
        private final java.util.function.Consumer<String[]> onClick;
        HistoryAdapter(List<String[]> items, java.util.function.Consumer<String[]> onClick) { this.items=items; this.onClick=onClick; }
        @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
            TextView tv = new TextView(p.getContext());
            tv.setPadding(16,8,16,8); tv.setTextColor(0xFF4285F4); tv.setTextSize(12);
            tv.setBackground(null); tv.setMaxLines(2);
            tv.setMinWidth(200);
            return new VH(tv);
        }
        @Override public void onBindViewHolder(@NonNull VH h, int pos) {
            String[] item = items.get(pos);
            h.tv.setText(item[2] + "\\n" + item[0].substring(0, Math.min(item[0].length(), 20)));
            h.tv.setOnClickListener(v -> onClick.accept(item));
        }
        @Override public int getItemCount() { return items.size(); }
        static class VH extends RecyclerView.ViewHolder { TextView tv; VH(View v) { super(v); tv=(TextView)v; } }
    }
}
""")

# ============ WEATHER ============
write("app/src/main/res/layout/activity_weather_tool.xml", """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="#1565C0">

    <androidx.appcompat.widget.Toolbar
        android:id="@+id/toolbar"
        android:layout_width="match_parent"
        android:layout_height="?attr/actionBarSize"
        android:background="transparent"
        app:titleTextColor="#FFFFFF"
        app:title="Weather"/>

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:padding="8dp">
        <EditText
            android:id="@+id/editCity"
            android:layout_width="0dp"
            android:layout_height="44dp"
            android:layout_weight="1"
            android:hint="Enter city name..."
            android:background="#33FFFFFF"
            android:textColor="#FFFFFF"
            android:textColorHint="#80FFFFFF"
            android:padding="8dp"
            android:inputType="text"/>
        <Button
            android:id="@+id/btnSearch"
            android:layout_width="80dp"
            android:layout_height="44dp"
            android:text="Search"
            android:backgroundTint="#0D47A1"
            android:textColor="#FFFFFF"
            android:layout_marginStart="4dp"/>
        <ImageView
            android:id="@+id/btnLocation"
            android:layout_width="44dp"
            android:layout_height="44dp"
            android:src="@drawable/ic_compass"
            android:tint="#FFFFFF"
            android:padding="8dp"
            android:background="?attr/selectableItemBackgroundBorderless"
            android:layout_marginStart="4dp"/>
    </LinearLayout>

    <ScrollView
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:padding="16dp">

            <TextView
                android:id="@+id/txtCity"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="--"
                android:textColor="#FFFFFF"
                android:textSize="28sp"
                android:textStyle="bold"
                android:gravity="center"/>

            <TextView
                android:id="@+id/txtTemp"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="--?C"
                android:textColor="#FFFFFF"
                android:textSize="72sp"
                android:gravity="center"/>

            <TextView
                android:id="@+id/txtCondition"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="--"
                android:textColor="#B3FFFFFF"
                android:textSize="18sp"
                android:gravity="center"/>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="horizontal"
                android:layout_marginTop="16dp"
                android:background="#1A000000"
                android:padding="12dp">

                <LinearLayout android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:orientation="vertical" android:gravity="center">
                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Feels Like" android:textColor="#80FFFFFF" android:textSize="11sp"/>
                    <TextView android:id="@+id/txtFeelsLike" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="--" android:textColor="#FFFFFF" android:textSize="16sp" android:textStyle="bold"/>
                </LinearLayout>

                <LinearLayout android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:orientation="vertical" android:gravity="center">
                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Humidity" android:textColor="#80FFFFFF" android:textSize="11sp"/>
                    <TextView android:id="@+id/txtHumidity" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="--" android:textColor="#FFFFFF" android:textSize="16sp" android:textStyle="bold"/>
                </LinearLayout>

                <LinearLayout android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:orientation="vertical" android:gravity="center">
                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Wind" android:textColor="#80FFFFFF" android:textSize="11sp"/>
                    <TextView android:id="@+id/txtWind" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="--" android:textColor="#FFFFFF" android:textSize="16sp" android:textStyle="bold"/>
                </LinearLayout>

                <LinearLayout android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:orientation="vertical" android:gravity="center">
                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Pressure" android:textColor="#80FFFFFF" android:textSize="11sp"/>
                    <TextView android:id="@+id/txtPressure" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="--" android:textColor="#FFFFFF" android:textSize="16sp" android:textStyle="bold"/>
                </LinearLayout>
            </LinearLayout>

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="horizontal"
                android:layout_marginTop="8dp"
                android:background="#1A000000"
                android:padding="12dp">
                <LinearLayout android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:orientation="vertical" android:gravity="center">
                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Visibility" android:textColor="#80FFFFFF" android:textSize="11sp"/>
                    <TextView android:id="@+id/txtVisibility" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="--" android:textColor="#FFFFFF" android:textSize="14sp"/>
                </LinearLayout>
                <LinearLayout android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:orientation="vertical" android:gravity="center">
                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Sunrise" android:textColor="#80FFFFFF" android:textSize="11sp"/>
                    <TextView android:id="@+id/txtSunrise" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="--" android:textColor="#FFFFFF" android:textSize="14sp"/>
                </LinearLayout>
                <LinearLayout android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:orientation="vertical" android:gravity="center">
                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Sunset" android:textColor="#80FFFFFF" android:textSize="11sp"/>
                    <TextView android:id="@+id/txtSunset" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="--" android:textColor="#FFFFFF" android:textSize="14sp"/>
                </LinearLayout>
                <LinearLayout android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:orientation="vertical" android:gravity="center">
                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="UV Index" android:textColor="#80FFFFFF" android:textSize="11sp"/>
                    <TextView android:id="@+id/txtUV" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="--" android:textColor="#FFFFFF" android:textSize="14sp"/>
                </LinearLayout>
            </LinearLayout>

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="5-Day Forecast"
                android:textColor="#FFFFFF"
                android:textSize="16sp"
                android:textStyle="bold"
                android:layout_marginTop="16dp"
                android:layout_marginBottom="8dp"/>

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/recyclerForecast"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:nestedScrollingEnabled="false"/>

            <TextView
                android:id="@+id/txtLastUpdated"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text=""
                android:textColor="#80FFFFFF"
                android:textSize="11sp"
                android:gravity="center"
                android:layout_marginTop="8dp"/>
        </LinearLayout>
    </ScrollView>
</LinearLayout>
""")

write("app/src/main/java/com/example/tool/tools/weather/WeatherToolActivity.java", """package com.example.tool.tools.weather;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.multitool.R;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class WeatherToolActivity extends AppCompatActivity {

    private EditText editCity;
    private Button btnSearch;
    private ImageView btnLocation;
    private TextView txtCity, txtTemp, txtCondition, txtFeelsLike, txtHumidity;
    private TextView txtWind, txtPressure, txtVisibility, txtSunrise, txtSunset, txtUV, txtLastUpdated;
    private RecyclerView recyclerForecast;
    private FusedLocationProviderClient fusedLocationClient;
    private ForecastAdapter forecastAdapter;
    private List<String[]> forecastList = new ArrayList<>();
    private boolean isCelsius = true;
    private double lastTempC = 0;

    // Use OpenWeatherMap free API - user needs to add their own key
    private static final String API_KEY = "bd5e378503939ddaee76f12ad7a97608"; // demo key

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weather_tool);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        initViews();
        getLocationWeather();
    }

    private void initViews() {
        editCity = findViewById(R.id.editCity);
        btnSearch = findViewById(R.id.btnSearch);
        btnLocation = findViewById(R.id.btnLocation);
        txtCity = findViewById(R.id.txtCity);
        txtTemp = findViewById(R.id.txtTemp);
        txtCondition = findViewById(R.id.txtCondition);
        txtFeelsLike = findViewById(R.id.txtFeelsLike);
        txtHumidity = findViewById(R.id.txtHumidity);
        txtWind = findViewById(R.id.txtWind);
        txtPressure = findViewById(R.id.txtPressure);
        txtVisibility = findViewById(R.id.txtVisibility);
        txtSunrise = findViewById(R.id.txtSunrise);
        txtSunset = findViewById(R.id.txtSunset);
        txtUV = findViewById(R.id.txtUV);
        txtLastUpdated = findViewById(R.id.txtLastUpdated);
        recyclerForecast = findViewById(R.id.recyclerForecast);

        forecastAdapter = new ForecastAdapter(forecastList);
        recyclerForecast.setLayoutManager(new LinearLayoutManager(this));
        recyclerForecast.setAdapter(forecastAdapter);

        if (btnSearch != null) btnSearch.setOnClickListener(v -> {
            String city = editCity.getText().toString().trim();
            if (!city.isEmpty()) fetchWeatherByCity(city);
        });
        if (btnLocation != null) btnLocation.setOnClickListener(v -> getLocationWeather());
    }

    private void getLocationWeather() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 3001);
            return;
        }
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) fetchWeatherByCoords(location.getLatitude(), location.getLongitude());
            else fetchWeatherByCity("London");
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == 3001 && results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) getLocationWeather();
        else fetchWeatherByCity("London");
    }

    private void fetchWeatherByCity(String city) {
        new WeatherTask("q=" + city.replace(" ", "+")).execute();
        new ForecastTask("q=" + city.replace(" ", "+")).execute();
    }

    private void fetchWeatherByCoords(double lat, double lon) {
        new WeatherTask("lat=" + lat + "&lon=" + lon).execute();
        new ForecastTask("lat=" + lat + "&lon=" + lon).execute();
    }

    private void updateUI(JSONObject data) {
        try {
            String city = data.getString("name") + ", " + data.getJSONObject("sys").getString("country");
            JSONObject main = data.getJSONObject("main");
            JSONObject wind = data.getJSONObject("wind");
            JSONObject sys = data.getJSONObject("sys");
            String condition = data.getJSONArray("weather").getJSONObject(0).getString("description");
            lastTempC = main.getDouble("temp") - 273.15;
            double feelsLike = main.getDouble("feels_like") - 273.15;
            int humidity = main.getInt("humidity");
            double windSpeed = wind.getDouble("speed");
            int pressure = main.getInt("pressure");
            int visibility = data.optInt("visibility", 0) / 1000;
            long sunrise = sys.getLong("sunrise") * 1000;
            long sunset = sys.getLong("sunset") * 1000;
            SimpleDateFormat sdf = new SimpleDateFormat("h:mm a", Locale.getDefault());

            if (txtCity != null) txtCity.setText(city);
            updateTemp();
            if (txtCondition != null) txtCondition.setText(capitalize(condition));
            if (txtFeelsLike != null) txtFeelsLike.setText(String.format("%.0f?", feelsLike));
            if (txtHumidity != null) txtHumidity.setText(humidity + "%");
            if (txtWind != null) txtWind.setText(String.format("%.1f m/s", windSpeed));
            if (txtPressure != null) txtPressure.setText(pressure + " hPa");
            if (txtVisibility != null) txtVisibility.setText(visibility + " km");
            if (txtSunrise != null) txtSunrise.setText(sdf.format(new Date(sunrise)));
            if (txtSunset != null) txtSunset.setText(sdf.format(new Date(sunset)));
            if (txtUV != null) txtUV.setText("--");
            if (txtLastUpdated != null) txtLastUpdated.setText("Updated: " + new SimpleDateFormat("h:mm a", Locale.getDefault()).format(new Date()));
        } catch (Exception e) { Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show(); }
    }

    private void updateTemp() {
        if (txtTemp != null) {
            if (isCelsius) txtTemp.setText(String.format("%.0f?C", lastTempC));
            else txtTemp.setText(String.format("%.0f?F", lastTempC * 9/5 + 32));
        }
    }

    private void updateForecast(JSONObject data) {
        try {
            forecastList.clear();
            JSONArray list = data.getJSONArray("list");
            SimpleDateFormat dayFmt = new SimpleDateFormat("EEE", Locale.getDefault());
            String lastDay = "";
            for (int i = 0; i < list.length() && forecastList.size() < 5; i++) {
                JSONObject item = list.getJSONObject(i);
                String day = dayFmt.format(new Date(item.getLong("dt") * 1000));
                if (!day.equals(lastDay)) {
                    lastDay = day;
                    double tempC = item.getJSONObject("main").getDouble("temp") - 273.15;
                    String cond = item.getJSONArray("weather").getJSONObject(0).getString("main");
                    int humidity = item.getJSONObject("main").getInt("humidity");
                    forecastList.add(new String[]{day, String.format("%.0f?C", tempC), cond, humidity + "%"});
                }
            }
            forecastAdapter.notifyDataSetChanged();
        } catch (Exception e) {}
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        String[] words = s.split(" ");
        StringBuilder sb = new StringBuilder();
        for (String w : words) { if (sb.length() > 0) sb.append(" "); sb.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1)); }
        return sb.toString();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, 1, 0, "Toggle ?C/?F").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        menu.add(0, 2, 0, "Refresh").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home: onBackPressed(); return true;
            case 1: isCelsius = !isCelsius; updateTemp(); return true;
            case 2: getLocationWeather(); return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private class WeatherTask extends AsyncTask<Void, Void, JSONObject> {
        private final String query;
        WeatherTask(String q) { this.query = q; }
        @Override protected JSONObject doInBackground(Void... v) {
            try {
                URL url = new URL("https://api.openweathermap.org/data/2.5/weather?" + query + "&appid=" + API_KEY);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(10000); conn.setReadTimeout(10000);
                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder(); String line;
                while ((line = br.readLine()) != null) sb.append(line);
                return new JSONObject(sb.toString());
            } catch (Exception e) { return null; }
        }
        @Override protected void onPostExecute(JSONObject result) {
            if (result != null) updateUI(result);
            else Toast.makeText(WeatherToolActivity.this, "Could not fetch weather. Check internet connection.", Toast.LENGTH_LONG).show();
        }
    }

    private class ForecastTask extends AsyncTask<Void, Void, JSONObject> {
        private final String query;
        ForecastTask(String q) { this.query = q; }
        @Override protected JSONObject doInBackground(Void... v) {
            try {
                URL url = new URL("https://api.openweathermap.org/data/2.5/forecast?" + query + "&appid=" + API_KEY);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(10000); conn.setReadTimeout(10000);
                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder(); String line;
                while ((line = br.readLine()) != null) sb.append(line);
                return new JSONObject(sb.toString());
            } catch (Exception e) { return null; }
        }
        @Override protected void onPostExecute(JSONObject result) { if (result != null) updateForecast(result); }
    }

    static class ForecastAdapter extends RecyclerView.Adapter<ForecastAdapter.VH> {
        private final List<String[]> items;
        ForecastAdapter(List<String[]> items) { this.items = items; }
        @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
            android.widget.LinearLayout ll = new android.widget.LinearLayout(p.getContext());
            ll.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            ll.setPadding(16,12,16,12); ll.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return new VH(ll);
        }
        @Override public void onBindViewHolder(@NonNull VH h, int pos) {
            String[] item = items.get(pos);
            h.day.setText(item[0]); h.temp.setText(item[1]); h.cond.setText(item[2]); h.humidity.setText(item[3]);
        }
        @Override public int getItemCount() { return items.size(); }
        static class VH extends RecyclerView.ViewHolder {
            TextView day, temp, cond, humidity;
            VH(View v) {
                super(v);
                android.widget.LinearLayout ll = (android.widget.LinearLayout) v;
                day = makeTV(ll, 1f, android.view.Gravity.START);
                cond = makeTV(ll, 2f, android.view.Gravity.CENTER);
                temp = makeTV(ll, 1f, android.view.Gravity.CENTER);
                humidity = makeTV(ll, 1f, android.view.Gravity.END);
                for (TextView tv : new TextView[]{day,cond,temp,humidity}) { tv.setTextColor(0xFFFFFFFF); tv.setTextSize(13); }
            }
            static TextView makeTV(android.widget.LinearLayout parent, float weight, int gravity) {
                TextView tv = new TextView(parent.getContext());
                android.widget.LinearLayout.LayoutParams lp = new android.widget.LinearLayout.LayoutParams(0, android.widget.LinearLayout.LayoutParams.WRAP_CONTENT, weight);
                tv.setLayoutParams(lp); tv.setGravity(gravity); parent.addView(tv); return tv;
            }
        }
    }
}
""")

# ============ MAPS ============
write("app/src/main/res/layout/activity_map_tool.xml", """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="#F5F5F5">

    <androidx.appcompat.widget.Toolbar
        android:id="@+id/toolbar"
        android:layout_width="match_parent"
        android:layout_height="?attr/actionBarSize"
        android:background="?attr/colorPrimary"
        app:titleTextColor="#FFFFFF"
        app:title="Maps"/>

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:background="#FFFFFF"
        android:padding="8dp"
        android:elevation="4dp">
        <EditText
            android:id="@+id/editSearch"
            android:layout_width="0dp"
            android:layout_height="44dp"
            android:layout_weight="1"
            android:hint="Search location..."
            android:background="#F5F5F5"
            android:padding="8dp"
            android:inputType="text"
            android:imeOptions="actionSearch"/>
        <Button
            android:id="@+id/btnSearch"
            android:layout_width="80dp"
            android:layout_height="44dp"
            android:text="Go"
            android:backgroundTint="@color/primary"
            android:textColor="#FFFFFF"
            android:layout_marginStart="4dp"/>
    </LinearLayout>

    <fragment
        android:id="@+id/mapFragment"
        android:name="com.google.android.gms.maps.SupportMapFragment"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1"/>

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:background="#FFFFFF"
        android:padding="8dp"
        android:gravity="center">
        <Button android:id="@+id/btnMyLocation" android:layout_width="0dp" android:layout_height="40dp" android:layout_weight="1" android:text="My Location" android:textSize="11sp" android:backgroundTint="@color/primary" android:textColor="#FFFFFF" android:layout_margin="4dp"/>
        <Button android:id="@+id/btnDirections" android:layout_width="0dp" android:layout_height="40dp" android:layout_weight="1" android:text="Directions" android:textSize="11sp" android:backgroundTint="#34A853" android:textColor="#FFFFFF" android:layout_margin="4dp"/>
        <Button android:id="@+id/btnTraffic" android:layout_width="0dp" android:layout_height="40dp" android:layout_weight="1" android:text="Traffic" android:textSize="11sp" android:backgroundTint="#FBBC05" android:textColor="#000000" android:layout_margin="4dp"/>
        <Button android:id="@+id/btnNearby" android:layout_width="0dp" android:layout_height="40dp" android:layout_weight="1" android:text="Nearby" android:textSize="11sp" android:backgroundTint="#EA4335" android:textColor="#FFFFFF" android:layout_margin="4dp"/>
    </LinearLayout>

    <TextView
        android:id="@+id/txtLocationInfo"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:padding="8dp"
        android:textSize="12sp"
        android:textColor="#757575"
        android:background="#FFFFFF"
        android:text="Tap map to get coordinates"/>

</LinearLayout>
""")

write("app/src/main/java/com/example/tool/tools/maps/MapToolActivity.java", """package com.example.tool.tools.maps;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import com.example.multitool.R;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

public class MapToolActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private EditText editSearch;
    private Button btnSearch, btnMyLocation, btnDirections, btnTraffic, btnNearby;
    private TextView txtLocationInfo;
    private FusedLocationProviderClient fusedLocationClient;
    private boolean trafficEnabled = false;
    private LatLng currentLatLng;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map_tool);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        initViews();

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.mapFragment);
        if (mapFragment != null) mapFragment.getMapAsync(this);
    }

    private void initViews() {
        editSearch = findViewById(R.id.editSearch);
        btnSearch = findViewById(R.id.btnSearch);
        btnMyLocation = findViewById(R.id.btnMyLocation);
        btnDirections = findViewById(R.id.btnDirections);
        btnTraffic = findViewById(R.id.btnTraffic);
        btnNearby = findViewById(R.id.btnNearby);
        txtLocationInfo = findViewById(R.id.txtLocationInfo);

        if (btnSearch != null) btnSearch.setOnClickListener(v -> searchLocation());
        if (btnMyLocation != null) btnMyLocation.setOnClickListener(v -> goToMyLocation());
        if (btnDirections != null) btnDirections.setOnClickListener(v -> openDirections());
        if (btnTraffic != null) btnTraffic.setOnClickListener(v -> toggleTraffic());
        if (btnNearby != null) btnNearby.setOnClickListener(v -> searchNearby());

        if (editSearch != null) {
            editSearch.setOnEditorActionListener((v, actionId, event) -> { searchLocation(); return true; });
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setCompassEnabled(true);
        mMap.getUiSettings().setMyLocationButtonEnabled(true);

        mMap.setOnMapClickListener(latLng -> {
            currentLatLng = latLng;
            if (txtLocationInfo != null) txtLocationInfo.setText(String.format("Lat: %.6f, Lng: %.6f", latLng.latitude, latLng.longitude));
            mMap.addMarker(new MarkerOptions().position(latLng).title("Selected Location"));
        });

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            mMap.setMyLocationEnabled(true);
            goToMyLocation();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 4001);
            LatLng defaultLoc = new LatLng(23.8103, 90.4125); // Dhaka
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLoc, 12));
        }
    }

    private void searchLocation() {
        if (editSearch == null) return;
        String query = editSearch.getText().toString().trim();
        if (query.isEmpty()) return;
        try {
            Uri gmmIntentUri = Uri.parse("geo:0,0?q=" + Uri.encode(query));
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
            mapIntent.setPackage("com.google.android.apps.maps");
            if (mapIntent.resolveActivity(getPackageManager()) != null) startActivity(mapIntent);
            else {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com/?q=" + Uri.encode(query)));
                startActivity(browserIntent);
            }
        } catch (Exception e) {
            android.location.Geocoder geocoder = new android.location.Geocoder(this);
            try {
                java.util.List<android.location.Address> addresses = geocoder.getFromLocationName(query, 1);
                if (addresses != null && !addresses.isEmpty()) {
                    android.location.Address addr = addresses.get(0);
                    LatLng latLng = new LatLng(addr.getLatitude(), addr.getLongitude());
                    mMap.clear();
                    mMap.addMarker(new MarkerOptions().position(latLng).title(query));
                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 14));
                    if (txtLocationInfo != null) txtLocationInfo.setText(addr.getAddressLine(0));
                } else Toast.makeText(this, "Location not found", Toast.LENGTH_SHORT).show();
            } catch (Exception ex) { Toast.makeText(this, "Search error: " + ex.getMessage(), Toast.LENGTH_SHORT).show(); }
        }
    }

    private void goToMyLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 4001);
            return;
        }
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null && mMap != null) {
                currentLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15));
                if (txtLocationInfo != null) txtLocationInfo.setText(String.format("My Location: %.6f, %.6f", location.getLatitude(), location.getLongitude()));
            }
        });
    }

    private void openDirections() {
        String query = editSearch != null ? editSearch.getText().toString().trim() : "";
        Uri uri = query.isEmpty() ? Uri.parse("google.navigation:") : Uri.parse("google.navigation:q=" + Uri.encode(query));
        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
        intent.setPackage("com.google.android.apps.maps");
        try { startActivity(intent); }
        catch (Exception e) { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com/maps?daddr=" + Uri.encode(query)))); }
    }

    private void toggleTraffic() {
        if (mMap != null) {
            trafficEnabled = !trafficEnabled;
            mMap.setTrafficEnabled(trafficEnabled);
            Toast.makeText(this, "Traffic " + (trafficEnabled ? "On" : "Off"), Toast.LENGTH_SHORT).show();
        }
    }

    private void searchNearby() {
        String[] options = {"Restaurants", "Hospitals", "Gas Stations", "ATMs", "Hotels", "Pharmacies", "Shopping"};
        new android.app.AlertDialog.Builder(this).setTitle("Find Nearby")
            .setItems(options, (d, w) -> {
                String query = options[w];
                if (currentLatLng != null) {
                    Uri uri = Uri.parse("geo:" + currentLatLng.latitude + "," + currentLatLng.longitude + "?q=" + Uri.encode(query));
                    Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                    intent.setPackage("com.google.android.apps.maps");
                    try { startActivity(intent); }
                    catch (Exception e) { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com/?q=" + Uri.encode(query)))); }
                } else {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com/?q=" + Uri.encode(query))));
                }
            }).show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == 4001 && results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) goToMyLocation();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { onBackPressed(); return true; }
        return super.onOptionsItemSelected(item);
    }
}
""")

# ============ SCREEN RECORDER ============
write("app/src/main/res/layout/activity_screen_recorder.xml", """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="#0D0D0D">

    <androidx.appcompat.widget.Toolbar
        android:id="@+id/toolbar"
        android:layout_width="match_parent"
        android:layout_height="?attr/actionBarSize"
        android:background="#1A1A1A"
        app:titleTextColor="#FFFFFF"
        app:title="Screen Recorder"/>

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1"
        android:orientation="vertical"
        android:gravity="center"
        android:padding="24dp">

        <ImageView
            android:id="@+id/imgRecordIcon"
            android:layout_width="120dp"
            android:layout_height="120dp"
            android:src="@drawable/ic_record"
            android:tint="#EA4335"
            android:layout_marginBottom="32dp"/>

        <TextView
            android:id="@+id/txtStatus"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="Ready to Record"
            android:textColor="#FFFFFF"
            android:textSize="22sp"
            android:textStyle="bold"
            android:gravity="center"
            android:layout_marginBottom="8dp"/>

        <TextView
            android:id="@+id/txtTimer"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="00:00"
            android:textColor="#EA4335"
            android:textSize="48sp"
            android:fontFamily="monospace"
            android:gravity="center"
            android:layout_marginBottom="32dp"/>

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="horizontal"
            android:gravity="center">

            <Button
                android:id="@+id/btnRecord"
                android:layout_width="160dp"
                android:layout_height="56dp"
                android:text="START"
                android:backgroundTint="#EA4335"
                android:textColor="#FFFFFF"
                android:textSize="16sp"
                android:layout_margin="8dp"/>

            <Button
                android:id="@+id/btnStop"
                android:layout_width="160dp"
                android:layout_height="56dp"
                android:text="STOP"
                android:backgroundTint="#555555"
                android:textColor="#FFFFFF"
                android:textSize="16sp"
                android:enabled="false"
                android:layout_margin="8dp"/>
        </LinearLayout>

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="horizontal"
            android:gravity="center"
            android:layout_marginTop="16dp">

            <Button
                android:id="@+id/btnSettings"
                android:layout_width="0dp"
                android:layout_height="44dp"
                android:layout_weight="1"
                android:text="Settings"
                android:backgroundTint="#333333"
                android:textColor="#FFFFFF"
                android:layout_margin="4dp"/>

            <Button
                android:id="@+id/btnViewRecordings"
                android:layout_width="0dp"
                android:layout_height="44dp"
                android:layout_weight="1"
                android:text="Recordings"
                android:backgroundTint="#333333"
                android:textColor="#FFFFFF"
                android:layout_margin="4dp"/>
        </LinearLayout>

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:background="#1A1A1A"
            android:padding="16dp"
            android:layout_marginTop="24dp">

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="Recording Settings"
                android:textColor="#FFFFFF"
                android:textSize="14sp"
                android:textStyle="bold"
                android:layout_marginBottom="8dp"/>

            <TextView
                android:id="@+id/txtResolution"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="Resolution: 1080p"
                android:textColor="#888888"
                android:textSize="13sp"/>

            <TextView
                android:id="@+id/txtBitrate"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="Bitrate: 8 Mbps"
                android:textColor="#888888"
                android:textSize="13sp"/>

            <TextView
                android:id="@+id/txtAudioSrc"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="Audio: Microphone"
                android:textColor="#888888"
                android:textSize="13sp"/>

            <TextView
                android:id="@+id/txtSavePath"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="Save to: Movies/ScreenRecorder"
                android:textColor="#888888"
                android:textSize="13sp"/>
        </LinearLayout>
    </LinearLayout>
</LinearLayout>
""")

write("app/src/main/java/com/example/tool/tools/recorder/ScreenRecorderActivity.java", """package com.example.tool.tools.recorder;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.MediaRecorder;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.MenuItem;
import android.view.Surface;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import com.example.multitool.R;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ScreenRecorderActivity extends AppCompatActivity {

    private static final int REQUEST_CODE = 1000;
    private MediaProjectionManager projectionManager;
    private MediaProjection mediaProjection;
    private VirtualDisplay virtualDisplay;
    private MediaRecorder mediaRecorder;
    private Button btnRecord, btnStop, btnSettings, btnViewRecordings;
    private TextView txtStatus, txtTimer, txtResolution, txtBitrate, txtAudioSrc, txtSavePath;

    private boolean isRecording = false;
    private long recordingStartTime = 0;
    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable timerRunnable;

    private int videoWidth = 1080, videoHeight = 1920, videoBitrate = 8000000;
    private boolean recordAudio = true;
    private String outputFile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_screen_recorder);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        projectionManager = (MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);
        initViews();
        checkPermissions();
    }

    private void initViews() {
        btnRecord = findViewById(R.id.btnRecord);
        btnStop = findViewById(R.id.btnStop);
        btnSettings = findViewById(R.id.btnSettings);
        btnViewRecordings = findViewById(R.id.btnViewRecordings);
        txtStatus = findViewById(R.id.txtStatus);
        txtTimer = findViewById(R.id.txtTimer);
        txtResolution = findViewById(R.id.txtResolution);
        txtBitrate = findViewById(R.id.txtBitrate);
        txtAudioSrc = findViewById(R.id.txtAudioSrc);
        txtSavePath = findViewById(R.id.txtSavePath);

        if (btnRecord != null) btnRecord.setOnClickListener(v -> startRecording());
        if (btnStop != null) btnStop.setOnClickListener(v -> stopRecording());
        if (btnSettings != null) btnSettings.setOnClickListener(v -> showSettings());
        if (btnViewRecordings != null) btnViewRecordings.setOnClickListener(v -> viewRecordings());
    }

    private void checkPermissions() {
        String[] perms = {Manifest.permission.RECORD_AUDIO, Manifest.permission.WRITE_EXTERNAL_STORAGE};
        boolean allGranted = true;
        for (String p : perms) if (ActivityCompat.checkSelfPermission(this, p) != PackageManager.PERMISSION_GRANTED) { allGranted = false; break; }
        if (!allGranted) ActivityCompat.requestPermissions(this, perms, 5001);
    }

    private void startRecording() {
        if (isRecording) return;
        Intent captureIntent = projectionManager.createScreenCaptureIntent();
        startActivityForResult(captureIntent, REQUEST_CODE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE && resultCode == RESULT_OK && data != null) {
            mediaProjection = projectionManager.getMediaProjection(resultCode, data);
            startCapture();
        }
    }

    private void startCapture() {
        DisplayMetrics metrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(metrics);

        File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES), "ScreenRecorder");
        dir.mkdirs();
        outputFile = new File(dir, "REC_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date()) + ".mp4").getAbsolutePath();

        try {
            mediaRecorder = new MediaRecorder();
            if (recordAudio) {
                mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            }
            mediaRecorder.setVideoSource(MediaRecorder.VideoSource.SURFACE);
            mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            if (recordAudio) mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            mediaRecorder.setVideoEncoder(MediaRecorder.VideoEncoder.H264);
            mediaRecorder.setVideoSize(metrics.widthPixels, metrics.heightPixels);
            mediaRecorder.setVideoFrameRate(30);
            mediaRecorder.setVideoEncodingBitRate(videoBitrate);
            mediaRecorder.setOutputFile(outputFile);
            mediaRecorder.prepare();

            Surface surface = mediaRecorder.getSurface();
            virtualDisplay = mediaProjection.createVirtualDisplay("ScreenCapture",
                metrics.widthPixels, metrics.heightPixels, metrics.densityDpi,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR, surface, null, null);

            mediaRecorder.start();
            isRecording = true;
            recordingStartTime = System.currentTimeMillis();

            if (txtStatus != null) txtStatus.setText("Recording...");
            if (btnRecord != null) { btnRecord.setEnabled(false); btnRecord.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF555555)); }
            if (btnStop != null) { btnStop.setEnabled(true); btnStop.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFFEA4335)); }

            startTimer();
            Toast.makeText(this, "Recording started!", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(this, "Failed to start recording: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void startTimer() {
        timerRunnable = new Runnable() {
            @Override public void run() {
                if (!isRecording) return;
                long elapsed = System.currentTimeMillis() - recordingStartTime;
                long mins = elapsed / 60000;
                long secs = (elapsed % 60000) / 1000;
                if (txtTimer != null) txtTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", mins, secs));
                handler.postDelayed(this, 1000);
            }
        };
        handler.post(timerRunnable);
    }

    private void stopRecording() {
        if (!isRecording) return;
        isRecording = false;
        handler.removeCallbacks(timerRunnable);

        try {
            mediaRecorder.stop();
            mediaRecorder.reset();
            mediaRecorder.release();
        } catch (Exception e) {}

        if (virtualDisplay != null) { virtualDisplay.release(); virtualDisplay = null; }
        if (mediaProjection != null) { mediaProjection.stop(); mediaProjection = null; }

        if (txtStatus != null) txtStatus.setText("Recording Saved");
        if (txtTimer != null) txtTimer.setText("00:00");
        if (btnRecord != null) { btnRecord.setEnabled(true); btnRecord.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFFEA4335)); }
        if (btnStop != null) { btnStop.setEnabled(false); btnStop.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF555555)); }

        Toast.makeText(this, "Saved to: " + outputFile, Toast.LENGTH_LONG).show();

        // Notify media scanner
        sendBroadcast(new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, android.net.Uri.fromFile(new File(outputFile))));
    }

    private void showSettings() {
        String[] resOptions = {"720p (HD)", "1080p (FHD)", "1440p (QHD)"};
        int[][] resDims = {{1280,720},{1920,1080},{2560,1440}};
        int[] bitrates = {4000000, 8000000, 16000000};

        new AlertDialog.Builder(this).setTitle("Resolution")
            .setItems(resOptions, (d, w) -> {
                videoWidth = resDims[w][0]; videoHeight = resDims[w][1]; videoBitrate = bitrates[w];
                if (txtResolution != null) txtResolution.setText("Resolution: " + resOptions[w]);
                if (txtBitrate != null) txtBitrate.setText("Bitrate: " + (bitrates[w]/1000000) + " Mbps");
            }).show();
    }

    private void viewRecordings() {
        File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES), "ScreenRecorder");
        File[] files = dir.listFiles();
        if (files == null || files.length == 0) { Toast.makeText(this, "No recordings found", Toast.LENGTH_SHORT).show(); return; }
        String[] names = new String[files.length];
        for (int i = 0; i < files.length; i++) names[i] = files[i].getName();
        File[] finalFiles = files;
        new AlertDialog.Builder(this).setTitle("Recordings (" + files.length + ")")
            .setItems(names, (d, w) -> {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(android.net.Uri.fromFile(finalFiles[w]), "video/mp4");
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                try { startActivity(intent); }
                catch (Exception e) { Toast.makeText(this, "No video player found", Toast.LENGTH_SHORT).show(); }
            }).show();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { onBackPressed(); return true; }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (isRecording) stopRecording();
        handler.removeCallbacksAndMessages(null);
    }
}
""")

# Add swap drawable
write("app/src/main/res/drawable/ic_swap.xml", """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#4285F4" android:pathData="M6.99,11L3,15l3.99,4v-3H14v-2H6.99v-3zM21,9l-3.99-4v3H10v2h7.01v3L21,9z"/>
</vector>
""")

# Add ic_clear drawable
write("app/src/main/res/drawable/ic_clear.xml", """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#757575" android:pathData="M19,6.41L17.59,5 12,10.59 6.41,5 5,6.41 10.59,12 5,17.59 6.41,19 12,13.41 17.59,19 19,17.59 13.41,12z"/>
</vector>
""")

# Add missing activities to manifest
with open("app/src/main/AndroidManifest.xml", "r", encoding="utf-8", errors="ignore") as f:
    manifest = f.read()

to_add = []
needed = {
    "com.example.tool.tools.translator.TranslatorActivity",
    "com.example.tool.tools.weather.WeatherToolActivity",
    "com.example.tool.tools.maps.MapToolActivity",
    "com.example.tool.tools.recorder.ScreenRecorderActivity",
}
for cls in needed:
    if cls not in manifest:
        to_add.append(f'        <activity android:name="{cls}"/>')

if to_add:
    manifest = manifest.replace("</application>", "\n".join(to_add) + "\n    </application>")
    with open("app/src/main/AndroidManifest.xml", "w", encoding="utf-8") as f:
        f.write(manifest)

print("All tools built!")
