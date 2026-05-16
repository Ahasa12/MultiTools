package com.example.tool.tools.scanner;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.File;
import java.io.FileOutputStream;

public class DocumentScanner {

    private final Context context;

    public DocumentScanner(Context context) {
        this.context = context;
    }

    public Bitmap processImage(Bitmap original) {
        return original;
    }

    public Bitmap enhanceDocument(Bitmap bitmap) {
        return bitmap;
    }

    public boolean saveToFile(Bitmap bitmap, String filePath) {
        try {
            File file = new File(filePath);
            FileOutputStream fos = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
            fos.close();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public Bitmap applyMagicColor(Bitmap b) { return b; }
    public Bitmap applyGrayscale(Bitmap b) { return b; }
    public Bitmap applyBlackWhite(Bitmap b) { return b; }
    public Bitmap autoCropDocument(Bitmap b) { return b; }
    public interface ScanCallback {
        void onScanned(Bitmap result);
        void onError(String error);
    }
}


