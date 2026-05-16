package com.example.tool.tools.scanner;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import java.io.File;
import java.io.FileOutputStream;

public class ESignatureHelper {
    
    private Bitmap signatureBitmap;
    private Canvas signatureCanvas;
    private Path signaturePath;
    private Paint signaturePaint;
    private float lastX, lastY;
    
    public ESignatureHelper(int width, int height) {
        initializeSignatureCanvas(width, height);
    }
    
    private void initializeSignatureCanvas(int width, int height) {
        signatureBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        signatureCanvas = new Canvas(signatureBitmap);
        signatureCanvas.drawColor(Color.TRANSPARENT);
        
        signaturePath = new Path();
        
        signaturePaint = new Paint();
        signaturePaint.setAntiAlias(true);
        signaturePaint.setColor(Color.BLACK);
        signaturePaint.setStyle(Paint.Style.STROKE);
        signaturePaint.setStrokeJoin(Paint.Join.ROUND);
        signaturePaint.setStrokeCap(Paint.Cap.ROUND);
        signaturePaint.setStrokeWidth(5);
    }
    
    public boolean onTouchEvent(MotionEvent event, View view) {
        float x = event.getX();
        float y = event.getY();
        
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                signaturePath.moveTo(x, y);
                lastX = x;
                lastY = y;
                return true;
                
            case MotionEvent.ACTION_MOVE:
                float dx = Math.abs(x - lastX);
                float dy = Math.abs(y - lastY);
                
                if (dx >= 4 || dy >= 4) {
                    signaturePath.quadTo(lastX, lastY, (x + lastX) / 2, (y + lastY) / 2);
                    lastX = x;
                    lastY = y;
                    
                    // Draw on canvas
                    signatureCanvas.drawPath(signaturePath, signaturePaint);
                    view.invalidate();
                }
                return true;
                
            case MotionEvent.ACTION_UP:
                signaturePath.lineTo(x, y);
                signatureCanvas.drawPath(signaturePath, signaturePaint);
                signaturePath.reset();
                view.invalidate();
                return true;
        }
        
        return false;
    }
    
    public Bitmap getSignatureBitmap() {
        return signatureBitmap;
    }
    
    public Bitmap getSignatureWithBackground(int bgColor) {
        Bitmap result = Bitmap.createBitmap(
            signatureBitmap.getWidth(), 
            signatureBitmap.getHeight(), 
            Bitmap.Config.ARGB_8888
        );
        
        Canvas canvas = new Canvas(result);
        canvas.drawColor(bgColor);
        canvas.drawBitmap(signatureBitmap, 0, 0, null);
        
        return result;
    }
    
    public void clearSignature() {
        signatureCanvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR);
        signaturePath.reset();
    }
    
    public boolean saveSignature(File file) {
        try {
            FileOutputStream fos = new FileOutputStream(file);
            signatureBitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
            fos.flush();
            fos.close();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public Bitmap applySignatureToDocument(Bitmap document, Bitmap signature, 
                                          int x, int y, float scale) {
        Bitmap result = Bitmap.createBitmap(document.getWidth(), document.getHeight(), 
            Bitmap.Config.ARGB_8888);
        
        Canvas canvas = new Canvas(result);
        canvas.drawBitmap(document, 0, 0, null);
        
        // Scale signature if needed
        if (scale != 1.0f) {
            int newWidth = (int) (signature.getWidth() * scale);
            int newHeight = (int) (signature.getHeight() * scale);
            signature = Bitmap.createScaledBitmap(signature, newWidth, newHeight, true);
        }
        
        // Draw signature at position
        canvas.drawBitmap(signature, x, y, null);
        
        return result;
    }
    
    public void setPenColor(int color) {
        signaturePaint.setColor(color);
    }
    
    public void setPenWidth(float width) {
        signaturePaint.setStrokeWidth(width);
    }
    
    public void setPenStyle(Paint.Style style) {
        signaturePaint.setStyle(style);
    }
}









