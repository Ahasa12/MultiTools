package com.example.tool.tools.qrcode;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.example.multitool.R;
import com.example.tool.tools.qrcode.QRCodeGenerator;
import com.example.tool.tools.qrcode.QRCodeScanner;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import java.io.IOException;

public class QRCodeActivity extends AppCompatActivity {
    
    private static final int REQUEST_IMAGE_PICK = 100;
    
    private ImageView imgQRCode;
    private TextView txtScanResult;
    private EditText editQRContent;
    private Button btnGenerate, btnScan, btnScanImage, btnSave, btnShare;
    private QRCodeGenerator qrGenerator;
    private QRCodeScanner qrScanner;
    private Bitmap currentQRCode;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qrcode);
        // Setup toolbar with back button
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setHomeButtonEnabled(true);
                getSupportActionBar().setTitle("QR Code");
            }
        }
        
        imgQRCode = findViewById(R.id.imgQRCode);
        txtScanResult = findViewById(R.id.txtScanResult);
        editQRContent = findViewById(R.id.editQRContent);
        btnGenerate = findViewById(R.id.btnGenerate);
        btnScan = findViewById(R.id.btnScan);
        btnScanImage = findViewById(R.id.btnScanImage);
        btnSave = findViewById(R.id.btnSave);
        btnShare = findViewById(R.id.btnShare);
        
        qrGenerator = new QRCodeGenerator();
        qrScanner = new QRCodeScanner(this);
        
        // Set default text
        editQRContent.setText("https://example.com");
        
        btnGenerate.setOnClickListener(v -> generateQRCode());
        btnScan.setOnClickListener(v -> scanQRCode());
        btnScanImage.setOnClickListener(v -> pickImageForScanning());
        btnSave.setOnClickListener(v -> saveQRCode());
        btnShare.setOnClickListener(v -> shareQRCode());
    }
    
    private void generateQRCode() {
        String content = editQRContent.getText().toString().trim();
        if (content.isEmpty()) {
            Toast.makeText(this, "Please enter content", Toast.LENGTH_SHORT).show();
            return;
        }
        
        currentQRCode = qrGenerator.generateQRCode(content, 500, 500);
        if (currentQRCode != null) {
            imgQRCode.setImageBitmap(currentQRCode);
            imgQRCode.setVisibility(View.VISIBLE);
            
            // Enable save and share buttons
            btnSave.setEnabled(true);
            btnShare.setEnabled(true);
        } else {
            Toast.makeText(this, "Failed to generate QR code", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void scanQRCode() {
        new IntentIntegrator(this)
            .setPrompt("Scan a QR code")
            .setBeepEnabled(true)
            .setOrientationLocked(false)
            .setCaptureActivity(com.journeyapps.barcodescanner.CaptureActivity.class)
            .initiateScan();
    }
    
    private void pickImageForScanning() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, REQUEST_IMAGE_PICK);
    }
    
    private void saveQRCode() {
        if (currentQRCode != null) {
            boolean saved = qrGenerator.saveQRCodeToGallery(this, currentQRCode, "QRCode_" + System.currentTimeMillis());
            if (saved) {
                Toast.makeText(this, "QR code saved to gallery", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Failed to save QR code", Toast.LENGTH_SHORT).show();
            }
        }
    }
    
    private void shareQRCode() {
        if (currentQRCode != null) {
            String content = editQRContent.getText().toString();
            qrGenerator.shareQRCode(this, currentQRCode, content);
        }
    }
    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (resultCode == RESULT_OK) {
            if (requestCode == REQUEST_IMAGE_PICK) {
                // Handle image pick for scanning
                if (data != null) {
                    Uri imageUri = data.getData();
                    try {
                        Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                        String result = qrScanner.scanQRCodeFromBitmap(bitmap);
                        displayScanResult(result);
                    } catch (IOException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
                    }
                }
            } else {
                // Handle camera scan result
                IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
                if (result != null) {
                    if (result.getContents() != null) {
                        displayScanResult(result.getContents());
                    } else {
                        Toast.makeText(this, "Scan cancelled", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        }
    }
    
    private void displayScanResult(String result) {
        txtScanResult.setText(result);
        txtScanResult.setVisibility(View.VISIBLE);
        
        // Check if it's a URL
        if (result.startsWith("http://") || result.startsWith("https://")) {
            showURLOptions(result);
        }
    }
    
    private void showURLOptions(String url) {
        // TODO: Show dialog with options to open URL, copy, etc.
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == android.R.id.home) { onBackPressed(); return true; }
        return super.onOptionsItemSelected(item);
    }
}