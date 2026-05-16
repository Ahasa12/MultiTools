package com.example.tool.tools.scanner;

import android.Manifest;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.example.multitool.R;
import com.example.tool.tools.scanner.DocumentScanner;
import com.example.tool.tools.scanner.OCRProcessor;
import com.example.tool.utils.ImageUtils;
import com.example.tool.utils.PermissionHelper;
import com.google.android.material.button.MaterialButtonToggleGroup;
import java.io.File;
import java.io.IOException;

public class CamScannerActivity extends AppCompatActivity {
    
    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private static final int REQUEST_IMAGE_PICK = 2;
    
    private ImageView imgPreview;
    private TextView txtOcrResult;
    private SeekBar seekBrightness, seekContrast;
    private MaterialButtonToggleGroup toggleFilterGroup;
    private Button btnScan, btnOcr, btnSave, btnShare, btnPdf;
    private DocumentScanner documentScanner;
    private OCRProcessor ocrProcessor;
    private Bitmap currentBitmap;
    private String currentImagePath;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        checkAndRequestPermissions();
        setContentView(R.layout.activity_cam_scanner);
        // Setup toolbar with back button
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setHomeButtonEnabled(true);
                getSupportActionBar().setTitle("Scanner");
            }
        }
        
        // Check permissions
        if (!PermissionHelper.checkAndRequestCameraPermission(this)) {
            return;
        }
        
        // Initialize views
        imgPreview = findViewById(R.id.imgPreview);
        txtOcrResult = findViewById(R.id.txtOcrResult);
        seekBrightness = findViewById(R.id.seekBrightness);
        seekContrast = findViewById(R.id.seekContrast);
        toggleFilterGroup = findViewById(R.id.toggleFilterGroup);
        btnScan = findViewById(R.id.btnScan);
        btnOcr = findViewById(R.id.btnOcr);
        btnSave = findViewById(R.id.btnSave);
        btnShare = findViewById(R.id.btnShare);
        btnPdf = findViewById(R.id.btnPdf);
        
        // Initialize scanner components
        documentScanner = new DocumentScanner(this);
        ocrProcessor = new OCRProcessor(this);
        
        // Setup listeners
        btnScan.setOnClickListener(v -> showScanOptions());
        btnOcr.setOnClickListener(v -> performOCR());
        btnSave.setOnClickListener(v -> saveDocument());
        btnShare.setOnClickListener(v -> shareDocument());
        btnPdf.setOnClickListener(v -> createPDF());
        
        seekBrightness.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && currentBitmap != null) {
                    applyBrightness(progress - 50); // -50 to +50 range
                }
            }
            
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        
        seekContrast.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && currentBitmap != null) {
                    applyContrast(progress / 50.0); // 0.0 to 2.0 range
                }
            }
            
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        
        toggleFilterGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked && currentBitmap != null) {
                applyFilter(checkedId);
            }
        });
    }
    
    private void showScanOptions() {
        // TODO: Show dialog with options: Camera, Gallery, Multiple Pages
        // For now, open camera
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
        }
    }
    
    private void performOCR() {
        if (currentBitmap == null) {
            txtOcrResult.setText("No image to process");
            return;
        }
        
        new Thread(() -> {
            String result = ocrProcessor.extractText(currentBitmap);
            runOnUiThread(() -> {
                txtOcrResult.setText(result);
                txtOcrResult.setVisibility(View.VISIBLE);
            });
        }).start();
    }
    
    private void saveDocument() {
        if (currentBitmap != null) {
            // Save to gallery
            String fileName = "Scan_" + System.currentTimeMillis() + ".jpg";
            File file = new File(getExternalFilesDir(null), fileName);
            
            if (ImageUtils.saveBitmapToFile(currentBitmap, file, Bitmap.CompressFormat.JPEG, 90)) {
                currentImagePath = file.getAbsolutePath();
                
                // Notify gallery
                Intent mediaScanIntent = new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE);
                mediaScanIntent.setData(Uri.fromFile(file));
                sendBroadcast(mediaScanIntent);
                
                // TODO: Show success message
            }
        }
    }
    
    private void shareDocument() {
        if (currentImagePath != null) {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("image/jpeg");
            shareIntent.putExtra(Intent.EXTRA_STREAM, Uri.parse(currentImagePath));
            startActivity(Intent.createChooser(shareIntent, "Share Document"));
        }
    }
    
    private void createPDF() {
        if (currentBitmap != null) {
            // TODO: Create PDF from scanned document
            // Use PDFTools class
        }
    }
    
    private void applyBrightness(int value) {
        Bitmap adjusted = ImageUtils.applyBrightness(currentBitmap, value);
        imgPreview.setImageBitmap(adjusted);
        currentBitmap = adjusted;
    }
    
    private void applyContrast(double value) {
        Bitmap adjusted = ImageUtils.applyContrast(currentBitmap, value);
        imgPreview.setImageBitmap(adjusted);
        currentBitmap = adjusted;
    }
    
    private void applyFilter(int filterId) {
        Bitmap filtered = null;
        
        if (filterId == R.id.btnFilterMagic) {
            filtered = documentScanner.applyMagicColor(currentBitmap);
        } else if (filterId == R.id.btnFilterGray) {
            filtered = documentScanner.applyGrayscale(currentBitmap);
        } else if (filterId == R.id.btnFilterBW) {
            filtered = documentScanner.applyBlackWhite(currentBitmap);
        }
        
        if (filtered != null) {
            imgPreview.setImageBitmap(filtered);
            currentBitmap = filtered;
        }
    }
    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (resultCode == RESULT_OK) {
            if (requestCode == REQUEST_IMAGE_CAPTURE) {
                // Handle camera result
                Bundle extras = data.getExtras();
                Bitmap imageBitmap = (Bitmap) extras.get("data");
                processCapturedImage(imageBitmap);
                
            } else if (requestCode == REQUEST_IMAGE_PICK) {
                // Handle gallery pick
                Uri imageUri = data.getData();
                try {
                    Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                    processCapturedImage(bitmap);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }
    
    private void processCapturedImage(Bitmap original) {
        // Enhance and crop document
        Bitmap enhanced = documentScanner.enhanceDocument(original);
        
        // Auto-crop if document detected
        Bitmap cropped = documentScanner.autoCropDocument(enhanced);
        
        if (cropped != null) {
            currentBitmap = cropped;
        } else {
            currentBitmap = enhanced;
        }
        
        imgPreview.setImageBitmap(currentBitmap);
        
        // Reset controls
        seekBrightness.setProgress(50);
        seekContrast.setProgress(50);
        toggleFilterGroup.check(R.id.btnFilterOriginal);
        
        // Show OCR panel
        findViewById(R.id.ocrPanel).setVisibility(View.VISIBLE);
        findViewById(R.id.controlsPanel).setVisibility(View.VISIBLE);
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == android.R.id.home) { onBackPressed(); return true; }
        return super.onOptionsItemSelected(item);
    }

    private void checkAndRequestPermissions() {
        java.util.List<String> needed = new java.util.ArrayList<>();
        String[] perms = {android.Manifest.permission.CAMERA, android.Manifest.permission.WRITE_EXTERNAL_STORAGE};
        for (String p : perms) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(this, p) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                needed.add(p);
            }
        }
        if (!needed.isEmpty()) {
            androidx.core.app.ActivityCompat.requestPermissions(this, needed.toArray(new String[0]), 9999);
        }
    }

}