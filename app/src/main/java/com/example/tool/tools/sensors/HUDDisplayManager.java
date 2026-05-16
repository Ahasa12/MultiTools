package com.example.tool.tools.sensors;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import com.example.tool.utils.GPSTracker;
import java.util.Locale;

public class HUDDisplayManager extends SurfaceView implements SurfaceHolder.Callback {
    
    private SurfaceHolder surfaceHolder;
    private GPSTracker gpsTracker;
    private float speed = 0;
    private float altitude = 0;
    private float heading = 0;
    private double latitude = 0;
    private double longitude = 0;
    private float accuracy = 0;
    private long time = 0;
    
    private Paint backgroundPaint;
    private Paint textPaint;
    private Paint valuePaint;
    
    public HUDDisplayManager(Context context, GPSTracker gpsTracker) {
        super(context);
        this.gpsTracker = gpsTracker;
        
        surfaceHolder = getHolder();
        surfaceHolder.addCallback(this);
        
        setupPaints();
    }
    
    private void setupPaints() {
        backgroundPaint = new Paint();
        backgroundPaint.setColor(Color.argb(128, 0, 0, 0));
        backgroundPaint.setStyle(Paint.Style.FILL);
        
        textPaint = new Paint();
        textPaint.setColor(Color.GREEN);
        textPaint.setTextSize(30);
        textPaint.setAntiAlias(true);
        
        valuePaint = new Paint();
        valuePaint.setColor(Color.WHITE);
        valuePaint.setTextSize(40);
        valuePaint.setAntiAlias(true);
        valuePaint.setFakeBoldText(true);
    }
    
    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        startDisplayThread();
    }
    
    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {}
    
    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {}
    
    private void startDisplayThread() {
        Thread displayThread = new Thread(() -> {
            while (true) {
                if (!surfaceHolder.getSurface().isValid()) continue;
                
                updateData();
                drawHUD();
                
                try {
                    Thread.sleep(100); // Update 10 times per second
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });
        displayThread.start();
    }
    
    private void updateData() {
        if (gpsTracker != null && gpsTracker.hasLocation()) {
            speed = gpsTracker.getSpeed() * 3.6f; // Convert to km/h
            altitude = (float) gpsTracker.getAltitude();
            heading = gpsTracker.getBearing();
            latitude = gpsTracker.getLatitude();
            longitude = gpsTracker.getLongitude();
            accuracy = gpsTracker.getAccuracy();
            time = gpsTracker.getTime();
        }
    }
    
    private void drawHUD() {
        Canvas canvas = surfaceHolder.lockCanvas();
        if (canvas == null) return;
        
        // Clear canvas
        canvas.drawColor(Color.BLACK);
        
        // Draw HUD elements
        int width = canvas.getWidth();
        int height = canvas.getHeight();
        
        // Draw center crosshair
        Paint crosshairPaint = new Paint();
        crosshairPaint.setColor(Color.GREEN);
        crosshairPaint.setStrokeWidth(2);
        canvas.drawLine(width / 2 - 20, height / 2, width / 2 + 20, height / 2, crosshairPaint);
        canvas.drawLine(width / 2, height / 2 - 20, width / 2, height / 2 + 20, crosshairPaint);
        
        // Draw speed
        textPaint.setTextSize(30);
        canvas.drawText("SPEED", 50, 50, textPaint);
        valuePaint.setTextSize(60);
        canvas.drawText(String.format(Locale.US, "%.1f km/h", speed), 50, 110, valuePaint);
        
        // Draw altitude
        textPaint.setTextSize(30);
        canvas.drawText("ALTITUDE", 50, 180, textPaint);
        valuePaint.setTextSize(60);
        canvas.drawText(String.format(Locale.US, "%.0f m", altitude), 50, 240, valuePaint);
        
        // Draw heading
        textPaint.setTextSize(30);
        canvas.drawText("HEADING", width - 300, 50, textPaint);
        valuePaint.setTextSize(60);
        String direction = getDirectionFromDegrees(heading);
        canvas.drawText(String.format(Locale.US, "%.0f° %s", heading, direction), 
            width - 400, 110, valuePaint);
        
        // Draw coordinates
        textPaint.setTextSize(20);
        canvas.drawText(String.format(Locale.US, "Lat: %.6f", latitude), 50, height - 100, textPaint);
        canvas.drawText(String.format(Locale.US, "Lon: %.6f", longitude), 50, height - 70, textPaint);
        canvas.drawText(String.format(Locale.US, "Accuracy: %.1f m", accuracy), 50, height - 40, textPaint);
        
        // Draw time
        String timeStr = new java.text.SimpleDateFormat("HH:mm:ss", 
            java.util.Locale.getDefault()).format(new java.util.Date(time));
        canvas.drawText(timeStr, width - 200, height - 40, textPaint);
        
        // Draw compass arc
        drawCompassArc(canvas, width / 2, 200, 150, heading);
        
        surfaceHolder.unlockCanvasAndPost(canvas);
    }
    
    private void drawCompassArc(Canvas canvas, int cx, int cy, int radius, float heading) {
        Paint arcPaint = new Paint();
        arcPaint.setColor(Color.GREEN);
        arcPaint.setStyle(Paint.Style.STROKE);
        arcPaint.setStrokeWidth(5);
        
        Rect rect = new Rect(cx - radius, cy - radius, cx + radius, cy + radius);
        canvas.drawArc(new android.graphics.RectF(rect), 0, 360, false, arcPaint);
        
        // Draw direction markers
        Paint markerPaint = new Paint();
        markerPaint.setColor(Color.WHITE);
        markerPaint.setTextSize(20);
        
        String[] directions = {"N", "E", "S", "W"};
        for (int i = 0; i < 4; i++) {
            double angle = Math.toRadians(i * 90 - heading);
            int x = cx + (int) (Math.sin(angle) * radius);
            int y = cy - (int) (Math.cos(angle) * radius);
            
            canvas.drawText(directions[i], x - 10, y - 10, markerPaint);
        }
        
        // Draw heading indicator
        Paint headingPaint = new Paint();
        headingPaint.setColor(Color.RED);
        headingPaint.setStrokeWidth(5);
        
        double headingRad = Math.toRadians(-heading);
        int hx = cx + (int) (Math.sin(headingRad) * (radius - 20));
        int hy = cy - (int) (Math.cos(headingRad) * (radius - 20));
        
        canvas.drawLine(cx, cy, hx, hy, headingPaint);
    }
    
    private String getDirectionFromDegrees(float degrees) {
        String[] directions = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
        int index = (int) Math.round((degrees % 360) / 45) % 8;
        return directions[index];
    }
}









