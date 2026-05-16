package com.example.tool.tools.documents;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import com.example.multitool.R;
import com.example.tool.tools.documents.PDFRenderer;
import com.example.tool.tools.documents.SpreadsheetViewer;
import com.example.tool.tools.documents.TextEditorActivity;
import com.rajat.pdfviewer.PdfRendererView;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class DocumentViewerActivity extends AppCompatActivity {
    
    private com.rajat.pdfviewer.PdfRendererView pdfView;
    private WebView webView;
    private String filePath;
    private String fileType;
    private PDFRenderer pdfRenderer;
    private SpreadsheetViewer spreadSheetViewer;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        filePath = getIntent().getStringExtra("file_path");
        fileType = getIntent().getStringExtra("file_type");
        
        if (filePath == null) {
            Toast.makeText(this, "No file specified", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        setupViewer();
    }
    
    private void setupViewer() {
        switch (fileType) {
            case "pdf":
                setupPDFViewer();
                break;
            case "doc":
            case "docx":
                setupWordViewer();
                break;
            case "xls":
            case "xlsx":
                setupExcelViewer();
                break;
            case "txt":
            case "rtf":
            case "md":
                setupTextViewer();
                break;
            case "html":
            case "htm":
                setupHTMLViewer();
                break;
            default:
                openWithExternalApp();
                break;
        }
    }
    
    private void setupPDFViewer() {
        setContentView(R.layout.activity_pdf_viewer);
        pdfView = findViewById(R.id.pdfView);
        
        File file = new File(filePath);
        if (file.exists()) {
            // pdf loading stubbed

        }
    }
    
    private void setupWordViewer() {
        setContentView(R.layout.activity_web_viewer);
        webView = findViewById(R.id.webView);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setBuiltInZoomControls(true);
        webView.getSettings().setDisplayZoomControls(false);
        
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return false;
            }
        });
        
        // Convert doc to HTML for viewing
        String htmlContent = convertDocToHTML(filePath);
        webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null);
    }
    
    private void setupExcelViewer() {
        setContentView(R.layout.activity_excel_viewer);
        spreadSheetViewer = findViewById(R.id.spreadsheetView);
        spreadSheetViewer.loadSpreadsheet(filePath);
    }
    
    private void setupTextViewer() {
        Intent intent = new Intent(this, TextEditorActivity.class);
        intent.putExtra("file_path", filePath);
        intent.putExtra("read_only", true);
        startActivity(intent);
        finish();
    }
    
    private void setupHTMLViewer() {
        setContentView(R.layout.activity_web_viewer);
        webView = findViewById(R.id.webView);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setBuiltInZoomControls(true);
        webView.getSettings().setDisplayZoomControls(false);
        webView.loadUrl("file://" + filePath);
    }
    
    private void openWithExternalApp() {
        File file = new File(filePath);
        Uri uri = FileProvider.getUriForFile(this,
            getPackageName() + ".fileprovider", file);
        
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(uri, getMimeType(filePath));
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        
        try {
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "No app found to open this file", Toast.LENGTH_SHORT).show();
        }
        
        finish();
    }
    
    private String convertDocToHTML(String docPath) {
        // Simplified conversion - in reality, use Apache POI
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html><html><head>");
        html.append("<meta charset='UTF-8'>");
        html.append("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        html.append("<style>");
        html.append("body { font-family: Arial, sans-serif; margin: 20px; }");
        html.append("p { margin: 0 0 10px 0; }");
        html.append("</style></head><body>");
        html.append("<h1>Document Preview</h1>");
        html.append("<p>File: " + new File(docPath).getName() + "</p>");
        html.append("<p>Word document preview not available. Please use external app.</p>");
        html.append("</body></html>");
        
        return html.toString();
    }
    
    private String getMimeType(String path) {
        if (path.endsWith(".pdf")) return "application/pdf";
        if (path.endsWith(".doc")) return "application/msword";
        if (path.endsWith(".docx")) return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
        if (path.endsWith(".xls")) return "application/vnd.ms-excel";
        if (path.endsWith(".xlsx")) return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
        if (path.endsWith(".txt")) return "text/plain";
        if (path.endsWith(".html")) return "text/html";
        return "application/octet-stream";
    }
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.document_menu, menu);
        return true;
    }
    
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        
        if (id == R.id.action_share) {
            shareDocument();
            return true;
        } else if (id == R.id.action_print) {
            printDocument();
            return true;
        } else if (id == R.id.action_info) {
            showDocumentInfo();
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }
    
    private void shareDocument() {
        File file = new File(filePath);
        Uri uri = FileProvider.getUriForFile(this,
            getPackageName() + ".fileprovider", file);
        
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType(getMimeType(filePath));
        shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        
        startActivity(Intent.createChooser(shareIntent, "Share Document"));
    }
    
    private void printDocument() {
        // TODO: Implement printing
    }
    
    private void showDocumentInfo() {
        // TODO: Show document info dialog
    }
}












