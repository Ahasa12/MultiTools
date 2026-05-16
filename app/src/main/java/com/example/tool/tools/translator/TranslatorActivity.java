package com.example.tool.tools.translator;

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
            h.tv.setText(item[2] + "\n" + item[0].substring(0, Math.min(item[0].length(), 20)));
            h.tv.setOnClickListener(v -> onClick.accept(item));
        }
        @Override public int getItemCount() { return items.size(); }
        static class VH extends RecyclerView.ViewHolder { TextView tv; VH(View v) { super(v); tv=(TextView)v; } }
    }
}
