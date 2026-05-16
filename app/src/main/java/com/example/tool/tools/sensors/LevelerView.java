package com.example.tool.tools.sensors;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
public class LevelerView extends View {
    private Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float angleX = 0, angleY = 0;
    public LevelerView(Context ctx) { super(ctx); }
    public LevelerView(Context ctx, AttributeSet attrs) { super(ctx, attrs); }
    public void setAngles(float x, float y) { this.angleX = x; this.angleY = y; invalidate(); }
    @Override protected void onDraw(Canvas canvas) {
        int w = getWidth(), h = getHeight();
        int cx = w/2, cy = h/2;
        // Background
        paint.setColor(Color.parseColor("#1A1A2E")); canvas.drawRect(0,0,w,h,paint);
        // Outer circle
        paint.setColor(Color.parseColor("#333355")); paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(4);
        canvas.drawCircle(cx, cy, Math.min(w,h)/2f - 20, paint);
        // Cross hairs
        paint.setColor(Color.parseColor("#444466")); paint.setStrokeWidth(2);
        canvas.drawLine(cx, 20, cx, h-20, paint);
        canvas.drawLine(20, cy, w-20, cy, paint);
        // Bubble
        float bubbleX = cx + (angleY / 90f) * (Math.min(w,h)/2f - 40);
        float bubbleY = cy + (angleX / 90f) * (Math.min(w,h)/2f - 40);
        boolean isLevel = Math.abs(angleX) < 1.5f && Math.abs(angleY) < 1.5f;
        paint.setColor(isLevel ? Color.parseColor("#4CAF50") : Color.parseColor("#FF5722"));
        paint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(bubbleX, bubbleY, 30, paint);
        paint.setColor(Color.WHITE); paint.setStrokeWidth(3); paint.setStyle(Paint.Style.STROKE);
        canvas.drawCircle(bubbleX, bubbleY, 30, paint);
        // Center dot
        paint.setColor(Color.WHITE); paint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(cx, cy, 8, paint);
    }
}
