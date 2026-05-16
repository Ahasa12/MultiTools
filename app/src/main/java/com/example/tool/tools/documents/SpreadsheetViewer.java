package com.example.tool.tools.documents;

import android.content.Context;
import android.util.AttributeSet;
import android.webkit.WebView;

public class SpreadsheetViewer extends WebView {

    public SpreadsheetViewer(Context context) {
        super(context);
        init();
    }

    public SpreadsheetViewer(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public SpreadsheetViewer(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        getSettings().setJavaScriptEnabled(true);
        getSettings().setBuiltInZoomControls(true);
        getSettings().setDisplayZoomControls(false);
    }

    public void loadSpreadsheet(String filePath) {
        String url = "https://docs.google.com/gview?embedded=true&url=" + filePath;
        loadUrl(url);
    }
}









