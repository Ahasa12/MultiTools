package com.example.tool.tools.qrcode;

import android.content.Context;
import android.graphics.Bitmap;
import android.util.Log;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.ChecksumException;
import com.google.zxing.FormatException;
import com.google.zxing.NotFoundException;
import com.google.zxing.RGBLuminanceSource;
import com.google.zxing.Result;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeReader;
import java.util.Arrays;

public class QRCodeScanner {
    
    private Context context;
    private QRCodeReader qrCodeReader;
    
    public QRCodeScanner(Context context) {
        this.context = context;
        qrCodeReader = new QRCodeReader();
    }
    
    public String scanQRCodeFromBitmap(Bitmap bitmap) {
        try {
            int width = bitmap.getWidth();
            int height = bitmap.getHeight();
            int[] pixels = new int[width * height];
            
            bitmap.getPixels(pixels, 0, width, 0, 0, width, height);
            
            // Convert to luminance
            int[] luminanceArray = new int[pixels.length];
            for (int i = 0; i < pixels.length; i++) {
                int pixel = pixels[i];
                int r = (pixel >> 16) & 0xff;
                int g = (pixel >> 8) & 0xff;
                int b = pixel & 0xff;
                luminanceArray[i] = (r + g + b) / 3;
            }
            
            RGBLuminanceSource source = new RGBLuminanceSource(width, height, luminanceArray);
            BinaryBitmap binaryBitmap = new BinaryBitmap(new HybridBinarizer(source));
            
            Result result = qrCodeReader.decode(binaryBitmap);
            return result.getText();
            
        } catch (NotFoundException e) {
            Log.e("QRCodeScanner", "QR Code not found in image");
            return "No QR code found";
        } catch (ChecksumException | FormatException e) {
            Log.e("QRCodeScanner", "QR Code format error: " + e.getMessage());
            return "Invalid QR code format";
        } catch (Exception e) {
            Log.e("QRCodeScanner", "Scanning error: " + e.getMessage());
            return "Scanning failed: " + e.getMessage();
        }
    }
    
    public String[] scanMultipleQRCodes(Bitmap bitmap) {
        // Try different regions of the image
        String[] results = new String[4];
        
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        
        // Scan whole image
        results[0] = scanQRCodeFromBitmap(bitmap);
        
        // Scan quadrants
        Bitmap[] quadrants = splitIntoQuadrants(bitmap);
        for (int i = 0; i < quadrants.length; i++) {
            results[i + 1] = scanQRCodeFromBitmap(quadrants[i]);
            quadrants[i].recycle();
        }
        
        return Arrays.stream(results)
            .filter(result -> result != null && !result.equals("No QR code found"))
            .distinct()
            .toArray(String[]::new);
    }
    
    private Bitmap[] splitIntoQuadrants(Bitmap bitmap) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int halfWidth = width / 2;
        int halfHeight = height / 2;
        
        Bitmap[] quadrants = new Bitmap[4];
        
        quadrants[0] = Bitmap.createBitmap(bitmap, 0, 0, halfWidth, halfHeight);
        quadrants[1] = Bitmap.createBitmap(bitmap, halfWidth, 0, halfWidth, halfHeight);
        quadrants[2] = Bitmap.createBitmap(bitmap, 0, halfHeight, halfWidth, halfHeight);
        quadrants[3] = Bitmap.createBitmap(bitmap, halfWidth, halfHeight, halfWidth, halfHeight);
        
        return quadrants;
    }
    
    public boolean isValidQRCode(String content) {
        // Basic validation for common QR code formats
        if (content == null || content.trim().isEmpty()) {
            return false;
        }
        
        // Check for common QR code patterns
        return content.startsWith("http://") ||
               content.startsWith("https://") ||
               content.startsWith("www.") ||
               content.startsWith("mailto:") ||
               content.startsWith("tel:") ||
               content.startsWith("sms:") ||
               content.startsWith("geo:") ||
               content.startsWith("WIFI:") ||
               content.startsWith("BEGIN:VCARD") ||
               content.startsWith("BEGIN:VEVENT") ||
               content.contains("@") || // Email
               content.matches(".*\\d{10,}.*"); // Phone number
    }
    
    public String parseQRCodeContent(String content) {
        if (content.startsWith("http://") || content.startsWith("https://") || content.startsWith("www.")) {
            return "URL: " + content;
        } else if (content.startsWith("mailto:")) {
            return "Email: " + content.substring(7);
        } else if (content.startsWith("tel:")) {
            return "Phone: " + content.substring(4);
        } else if (content.startsWith("WIFI:")) {
            return parseWiFiQRCode(content);
        } else if (content.startsWith("BEGIN:VCARD")) {
            return "Contact Information";
        } else if (content.startsWith("BEGIN:VEVENT")) {
            return "Calendar Event";
        } else if (content.contains("@") && content.contains(".")) {
            return "Email: " + content;
        } else if (content.matches(".*\\d{10,}.*")) {
            return "Phone Number: " + content;
        } else {
            return "Text: " + content;
        }
    }
    
    private String parseWiFiQRCode(String wifiString) {
        // Format: WIFI:T:WPA;S:MyNetwork;P:MyPassword;;
        String[] parts = wifiString.split(";");
        String ssid = "";
        String password = "";
        String encryption = "";
        
        for (String part : parts) {
            if (part.startsWith("S:")) {
                ssid = part.substring(2);
            } else if (part.startsWith("P:")) {
                password = part.substring(2);
            } else if (part.startsWith("T:")) {
                encryption = part.substring(2);
            }
        }
        
        return String.format("WiFi Network: %s\nEncryption: %s", ssid, encryption);
    }
    
    public void release() {
        qrCodeReader.reset();
    }
}









