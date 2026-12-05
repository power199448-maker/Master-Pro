package com.masterpro.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.SystemClock;
import android.view.View;

/** Live-only rolling peak meter. Stored message waveform and playback are independent. */
final class MagicLiveWave421 extends View {
    private static final int CAPACITY = 160;
    private static final long SAMPLE_MS = 100L;
    private final float[] history = new float[CAPACITY];
    private final Paint pen = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float spacing, stroke;
    private int next, count;
    private long lastSample;
    private boolean animateMotion;

    MagicLiveWave421(Context context, int color) {
        super(context);
        float density = getResources().getDisplayMetrics().density;
        spacing = 4f * density;
        stroke = 2f * density;
        pen.setColor(color);
        pen.setStrokeWidth(stroke);
        pen.setStrokeCap(Paint.Cap.ROUND);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    void reset(boolean animate) {
        animateMotion = animate;
        next = count = 0;
        lastSample = 0;
        invalidate();
    }

    void append(int amplitude) {
        // Fixed logarithmic scale, never rescale older bars when a louder peak arrives.
        float peak = Math.max(0, Math.min(32767, amplitude));
        double db = 20d * Math.log10(Math.max(1f, peak) / 32767d);
        history[next] = (float)Math.max(0d, Math.min(1d, (db + 55d) / 55d));
        next = (next + 1) % CAPACITY;
        count = Math.min(CAPACITY, count + 1);
        lastSample = SystemClock.uptimeMillis();
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (count == 0 || getWidth() <= 0 || getHeight() <= 0) return;
        float phase = animateMotion ? Math.min(1f, (SystemClock.uptimeMillis() - lastSample) / (float)SAMPLE_MS) : 1f;
        float mid = getHeight() / 2f;
        float maxHalf = Math.max(0f, mid - stroke);
        float right = getWidth() - spacing / 2f + (1f - phase) * spacing;
        canvas.save();
        canvas.clipRect(0, 0, getWidth(), getHeight());
        for (int i = 0; i < count; i++) {
            float x = right - i * spacing;
            if (x < -stroke) break;
            float level = history[(next - 1 - i + CAPACITY) % CAPACITY];
            float half = maxHalf * level;
            canvas.drawLine(x, mid - half, x, mid + half, pen);
        }
        canvas.restore();
        if (phase < 1f && isShown() && isAttachedToWindow()) postInvalidateOnAnimation();
    }
}
