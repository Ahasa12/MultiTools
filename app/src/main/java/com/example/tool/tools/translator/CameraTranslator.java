package com.example.tool.tools.translator;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.Log;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CameraTranslator {
    
    private Context context;
    private TextRecognizer textRecognizer;
    private TranslationEngine translationEngine;
    private ExecutorService executor;
    
    public CameraTranslator(Context context) {
        this.context = context;
        textRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
        translationEngine = new TranslationEngine(context);
        executor = Executors.newSingleThreadExecutor();
    }
    
    public void translateFromImage(Bitmap bitmap, String targetLanguage, 
                                  CameraTranslationCallback callback) {
        executor.execute(() -> {
            try {
                // Extract text from image
                List<TextElement> textElements = extractTextElements(bitmap);
                
                // Translate each text element
                List<TranslatedText> translations = new ArrayList<>();
                for (TextElement element : textElements) {
                    String translated = translationEngine.translateText(
                        element.text, "auto", targetLanguage);
                    
                    TranslatedText translation = new TranslatedText();
                    translation.originalText = element.text;
                    translation.translatedText = translated;
                    translation.boundingBox = element.boundingBox;
                    translations.add(translation);
                }
                
                // Create overlay bitmap with translations
                Bitmap overlay = createTranslationOverlay(bitmap, translations);
                
                if (callback != null) {
                    callback.onTranslationComplete(overlay, translations);
                }
                
            } catch (Exception e) {
                e.printStackTrace();
                if (callback != null) {
                    callback.onTranslationFailed(e.getMessage());
                }
            }
        });
    }
    
    private List<TextElement> extractTextElements(Bitmap bitmap) {
        List<TextElement> elements = new ArrayList<>();
        InputImage image = InputImage.fromBitmap(bitmap, 0);
        
        try {
            com.google.android.gms.tasks.Task<Text> task = textRecognizer.process(image);
            Text text = com.google.android.gms.tasks.Tasks.await(task);
            
            if (text != null) {
                for (Text.TextBlock block : text.getTextBlocks()) {
                    for (Text.Line line : block.getLines()) {
                        TextElement element = new TextElement();
                        element.text = line.getText();
                        element.boundingBox = line.getBoundingBox();
                        elements.add(element);
                    }
                }
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return elements;
    }
    
    private Bitmap createTranslationOverlay(Bitmap original, List<TranslatedText> translations) {
        Bitmap overlay = Bitmap.createBitmap(
            original.getWidth(), original.getHeight(), Bitmap.Config.ARGB_8888);
        
        Canvas canvas = new Canvas(overlay);
        canvas.drawBitmap(original, 0, 0, null);
        
        Paint paint = new Paint();
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.argb(180, 0, 0, 0)); // Semi-transparent black
        paint.setTextSize(24);
        paint.setAntiAlias(true);
        
        Paint textPaint = new Paint();
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(24);
        textPaint.setAntiAlias(true);
        
        for (TranslatedText translation : translations) {
            if (translation.boundingBox != null) {
                // Draw background for translated text
                Rect textBounds = new Rect();
                textPaint.getTextBounds(translation.translatedText, 0, 
                    translation.translatedText != null ? translation.translatedText.length() : 0, textBounds);
                
                int padding = 10;
                Rect backgroundRect = new Rect(
                    translation.boundingBox.left,
                    translation.boundingBox.bottom + padding,
                    translation.boundingBox.left + textBounds.width() + padding * 2,
                    translation.boundingBox.bottom + padding + textBounds.height() + padding * 2
                );
                
                canvas.drawRect(backgroundRect, paint);
                
                // Draw translated text
                canvas.drawText(translation.translatedText,
                    backgroundRect.left + padding,
                    backgroundRect.bottom - padding,
                    textPaint);
                
                // Draw original text bounding box
                Paint boxPaint = new Paint();
                boxPaint.setStyle(Paint.Style.STROKE);
                boxPaint.setColor(Color.GREEN);
                boxPaint.setStrokeWidth(3);
                canvas.drawRect(translation.boundingBox, boxPaint);
            }
        }
        
        return overlay;
    }
    
    public void release() {
        if (executor != null && !executor.isShutdown()) {
            executor.shutdown();
        }
        
        if (translationEngine != null) {
            translationEngine.release();
        }
    }
    
    public static class TextElement {
        public String text;
        public Rect boundingBox;
    }
    
    public static class TranslatedText {
        public String originalText;
        public String translatedText;
        public Rect boundingBox;
    }
    
    public interface CameraTranslationCallback {
        void onTranslationComplete(Bitmap overlay, List<TranslatedText> translations);
        void onTranslationFailed(String error);
    }
}









