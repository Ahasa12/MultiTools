package com.example.tool.tools.weather;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import androidx.annotation.Nullable;
import com.example.multitool.R;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class WeatherRadarView extends View {
    
    private Bitmap radarBitmap;
    private List<RadarOverlay> overlays;
    private Paint radarPaint;
    private Paint overlayPaint;
    private float scaleFactor = 1.0f;
    private float offsetX = 0;
    private float offsetY = 0;
    private float lastTouchX, lastTouchY;
    private static final int MAX_ZOOM = 5;
    private static final int MIN_ZOOM = 1;
    
    public WeatherRadarView(Context context) {
        super(context);
        init();
    }
    
    public WeatherRadarView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }
    
    public WeatherRadarView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }
    
    private void init() {
        overlays = new ArrayList<>();
        
        radarPaint = new Paint();
        radarPaint.setAntiAlias(true);
        radarPaint.setFilterBitmap(true);
        
        overlayPaint = new Paint();
        overlayPaint.setColor(Color.RED);
        overlayPaint.setStyle(Paint.Style.STROKE);
        overlayPaint.setStrokeWidth(5);
        overlayPaint.setAntiAlias(true);
    }
    
    public void loadRadarImage(String url) {
        new Thread(() -> {
            try {
                HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
                connection.setDoInput(true);
                connection.connect();
                
                InputStream input = connection.getInputStream();
                radarBitmap = BitmapFactory.decodeStream(input);
                
                postInvalidate();
                
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
    
    public void addOverlay(RadarOverlay overlay) {
        overlays.add(overlay);
        postInvalidate();
    }
    
    public void clearOverlays() {
        overlays.clear();
        postInvalidate();
    }
    
    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        
        if (radarBitmap != null) {
            // Calculate scaled dimensions
            int scaledWidth = (int) (radarBitmap.getWidth() * scaleFactor);
            int scaledHeight = (int) (radarBitmap.getHeight() * scaleFactor);
            
            // Calculate position to center the image
            int left = (getWidth() - scaledWidth) / 2 + (int) offsetX;
            int top = (getHeight() - scaledHeight) / 2 + (int) offsetY;
            
            Rect srcRect = new Rect(0, 0, radarBitmap.getWidth(), radarBitmap.getHeight());
            Rect destRect = new Rect(left, top, left + scaledWidth, top + scaledHeight);
            
            canvas.drawBitmap(radarBitmap, srcRect, destRect, radarPaint);
            
            // Draw overlays
            for (RadarOverlay overlay : overlays) {
                overlayPaint.setColor(overlay.color);
                overlayPaint.setStrokeWidth(overlay.strokeWidth);
                
                float x = left + overlay.x * scaleFactor;
                float y = top + overlay.y * scaleFactor;
                
                switch (overlay.type) {
                    case "point":
                        canvas.drawCircle(x, y, 10 * scaleFactor, overlayPaint);
                        break;
                    case "circle":
                        canvas.drawCircle(x, y, overlay.radius * scaleFactor, overlayPaint);
                        break;
                    case "line":
                        canvas.drawLine(x, y, 
                            x + overlay.dx * scaleFactor, 
                            y + overlay.dy * scaleFactor, 
                            overlayPaint);
                        break;
                }
            }
        } else {
            // Draw placeholder
            Paint paint = new Paint();
            paint.setColor(Color.GRAY);
            paint.setTextSize(40);
            canvas.drawText("Loading radar...", getWidth() / 2 - 100, getHeight() / 2, paint);
        }
    }
    
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                lastTouchX = event.getX();
                lastTouchY = event.getY();
                return true;
                
            case MotionEvent.ACTION_MOVE:
                float dx = event.getX() - lastTouchX;
                float dy = event.getY() - lastTouchY;
                
                offsetX += dx;
                offsetY += dy;
                
                lastTouchX = event.getX();
                lastTouchY = event.getY();
                
                invalidate();
                return true;
                
            case MotionEvent.ACTION_POINTER_DOWN:
                // Handle pinch zoom
                return true;
        }
        
        return super.onTouchEvent(event);
    }
    
    public void setZoom(float scale) {
        scaleFactor = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, scale));
        invalidate();
    }
    
    public void zoomIn() {
        setZoom(scaleFactor + 0.5f);
    }
    
    public void zoomOut() {
        setZoom(scaleFactor - 0.5f);
    }
    
    public void resetView() {
        scaleFactor = 1.0f;
        offsetX = 0;
        offsetY = 0;
        invalidate();
    }
    
    public static class RadarOverlay {
        public String type;
        public float x;
        public float y;
        public float radius;
        public float dx;
        public float dy;
        public int color;
        public float strokeWidth;
    }
}









