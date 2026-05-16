package com.example.tool.tools.qrcode;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;

public class QRCodeGenerator {
    
    public Bitmap generateQRCode(String content, int width, int height) {
        try {
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
            hints.put(EncodeHintType.MARGIN, 1);
            
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, width, height, hints);
            
            return bitMatrixToBitmap(bitMatrix);
            
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    public Bitmap generateQRCodeWithLogo(String content, int width, int height, Bitmap logo) {
        Bitmap qrCode = generateQRCode(content, width, height);
        if (qrCode == null || logo == null) return qrCode;
        
        // Create combined bitmap
        Bitmap combined = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        android.graphics.Canvas canvas = new android.graphics.Canvas(combined);
        
        // Draw QR code
        canvas.drawBitmap(qrCode, 0, 0, null);
        
        // Calculate logo position (center)
        int logoWidth = width / 5;
        int logoHeight = height / 5;
        int logoLeft = (width - logoWidth) / 2;
        int logoTop = (height - logoHeight) / 2;
        
        // Draw logo
        Bitmap scaledLogo = Bitmap.createScaledBitmap(logo, logoWidth, logoHeight, true);
        canvas.drawBitmap(scaledLogo, logoLeft, logoTop, null);
        
        return combined;
    }
    
    public Bitmap generateColoredQRCode(String content, int width, int height, 
                                       int foregroundColor, int backgroundColor) {
        Bitmap qrCode = generateQRCode(content, width, height);
        if (qrCode == null) return null;
        
        Bitmap colored = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        android.graphics.Canvas canvas = new android.graphics.Canvas(colored);
        
        // Apply colors
        android.graphics.Paint paint = new android.graphics.Paint();
        android.graphics.ColorMatrix matrix = new android.graphics.ColorMatrix();
        
        float[] colorTransform = {
            0, 0, 0, 0, Color.red(foregroundColor),
            0, 0, 0, 0, Color.green(foregroundColor),
            0, 0, 0, 0, Color.blue(foregroundColor),
            0, 0, 0, 1, 0
        };
        
        matrix.set(colorTransform);
        paint.setColorFilter(new android.graphics.ColorMatrixColorFilter(matrix));
        
        // Draw with background
        canvas.drawColor(backgroundColor);
        canvas.drawBitmap(qrCode, 0, 0, paint);
        
        return colored;
    }
    
    public boolean saveQRCodeToGallery(Context context, Bitmap bitmap, String fileName) {
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME, fileName + ".jpg");
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
        values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/QR Codes");
        
        Uri uri = context.getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        
        if (uri != null) {
            try {
                OutputStream outputStream = context.getContentResolver().openOutputStream(uri);
                if (outputStream != null) {
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream);
                    outputStream.close();
                    
                    // Notify gallery
                    context.sendBroadcast(new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, uri));
                    return true;
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        
        return false;
    }
    
    public void shareQRCode(Context context, Bitmap bitmap, String content) {
        try {
            // Save temporary file
            File cachePath = new File(context.getCacheDir(), "images");
            cachePath.mkdirs();
            File file = new File(cachePath, "qr_code_" + System.currentTimeMillis() + ".jpg");
            
            FileOutputStream stream = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream);
            stream.close();
            
            // Share file
            Uri contentUri = Uri.fromFile(file);
            if (contentUri != null) {
                Intent shareIntent = new Intent();
                shareIntent.setAction(Intent.ACTION_SEND);
                shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                shareIntent.setDataAndType(contentUri, context.getContentResolver().getType(contentUri));
                shareIntent.putExtra(Intent.EXTRA_STREAM, contentUri);
                shareIntent.putExtra(Intent.EXTRA_TEXT, "QR Code for: " + content);
                shareIntent.setType("image/jpeg");
                
                context.startActivity(Intent.createChooser(shareIntent, "Share QR Code"));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private Bitmap bitMatrixToBitmap(BitMatrix matrix) {
        int width = matrix.getWidth();
        int height = matrix.getHeight();
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                bitmap.setPixel(x, y, matrix.get(x, y) ? Color.BLACK : Color.WHITE);
            }
        }
        
        return bitmap;
    }
    
    public Bitmap generateWiFiQRCode(String ssid, String password, String encryption) {
        String wifiFormat = String.format("WIFI:T:%s;S:%s;P:%s;;", encryption, ssid, password);
        return generateQRCode(wifiFormat, 500, 500);
    }
    
    public Bitmap generateContactQRCode(String name, String phone, String email, String website) {
        StringBuilder vCard = new StringBuilder();
        vCard.append("BEGIN:VCARD\n");
        vCard.append("VERSION:3.0\n");
        vCard.append("FN:").append(name).append("\n");
        vCard.append("TEL:").append(phone).append("\n");
        vCard.append("EMAIL:").append(email).append("\n");
        vCard.append("URL:").append(website).append("\n");
        vCard.append("END:VCARD");
        
        return generateQRCode(vCard.toString(), 500, 500);
    }
    
    public Bitmap generateEventQRCode(String eventName, String location, 
                                     String startDate, String endDate, String description) {
        String calendarFormat = String.format(
            "BEGIN:VEVENT\nSUMMARY:%s\nLOCATION:%s\nDTSTART:%s\nDTEND:%s\nDESCRIPTION:%s\nEND:VEVENT",
            eventName, location, startDate, endDate, description
        );
        return generateQRCode(calendarFormat, 500, 500);
    }
}









