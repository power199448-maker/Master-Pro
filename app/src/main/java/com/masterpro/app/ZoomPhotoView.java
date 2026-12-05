package com.masterpro.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;

/** Fixed viewport: all transforms apply to the bitmap, never to the touch surface. */
final class ZoomPhotoView extends View {
    private final Bitmap bitmap;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final RectF destination = new RectF();
    private final ScaleGestureDetector pinch;
    private final GestureDetector taps;
    private float fit, zoom = 1f, left, top;
    private float previousFocusX, previousFocusY, lastX, lastY;
    private int activePointer = MotionEvent.INVALID_POINTER_ID;
    private boolean multiTouch;
    private java.util.function.IntConsumer albumSwipe4213;
    private float albumStartX,albumStartY;
    void setAlbumSwipe4213(java.util.function.IntConsumer callback){albumSwipe4213=callback;}

    ZoomPhotoView(Context context, Bitmap bitmap) {
        super(context);
        this.bitmap = bitmap;
        setContentDescription("Фотография. Два пальца для увеличения, двойное нажатие для смены масштаба");
        pinch = new ScaleGestureDetector(context, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override public boolean onScaleBegin(ScaleGestureDetector d) {
                previousFocusX = d.getFocusX(); previousFocusY = d.getFocusY();
                return fit > 0;
            }
            @Override public boolean onScale(ScaleGestureDetector d) {
                float factor = d.getScaleFactor();
                if (!Float.isNaN(factor) && !Float.isInfinite(factor) && factor > 0) {
                    scaleAround(zoom * factor, previousFocusX, previousFocusY, d.getFocusX(), d.getFocusY());
                }
                previousFocusX = d.getFocusX(); previousFocusY = d.getFocusY();
                return true;
            }
        });
        pinch.setQuickScaleEnabled(false);
        pinch.setStylusScaleEnabled(false);
        taps = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
            @Override public boolean onDown(MotionEvent e) { return true; }
            @Override public boolean onDoubleTap(MotionEvent e) {
                if (!multiTouch && fit > 0) scaleAround(zoom > 1.01f ? 1f : 2.5f, e.getX(), e.getY(), e.getX(), e.getY());
                return true;
            }
        });
        taps.setIsLongpressEnabled(false);
    }

    @Override protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w,h,oldw,oldh);
        if (w <= 0 || h <= 0) return;
        fit = Math.min((float)w / bitmap.getWidth(), (float)h / bitmap.getHeight());
        zoom = 1f; left = 0; top = 0;
        constrain();
    }
    private void constrain() {
        float width = bitmap.getWidth() * fit * zoom, height = bitmap.getHeight() * fit * zoom;
        left = width <= getWidth() ? (getWidth()-width)/2f : Math.max(getWidth()-width, Math.min(0f,left));
        top = height <= getHeight() ? (getHeight()-height)/2f : Math.max(getHeight()-height, Math.min(0f,top));
        destination.set(left,top,left+width,top+height);
        postInvalidateOnAnimation();
    }
    private void scaleAround(float requested, float fromX, float fromY, float toX, float toY) {
        float next = Math.max(1f, Math.min(4f,requested));
        float ratio = next / zoom;
        left = toX - (fromX-left)*ratio;
        top = toY - (fromY-top)*ratio;
        zoom = next;
        constrain();
    }
    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (fit > 0) canvas.drawBitmap(bitmap,null,destination,paint);
    }
    @Override public boolean onTouchEvent(MotionEvent e) {
        int action = e.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            multiTouch = false; albumStartX=e.getX(); albumStartY=e.getY();
            activePointer = e.getPointerId(0); lastX=e.getX(); lastY=e.getY();
            if (getParent()!=null) getParent().requestDisallowInterceptTouchEvent(true);
        } else if (action == MotionEvent.ACTION_POINTER_DOWN && !multiTouch) {
            multiTouch = true;
            MotionEvent cancel = MotionEvent.obtain(e);
            cancel.setAction(MotionEvent.ACTION_CANCEL);
            taps.onTouchEvent(cancel); cancel.recycle();
        }
        pinch.onTouchEvent(e);
        if (!multiTouch) taps.onTouchEvent(e);
        if (action == MotionEvent.ACTION_MOVE && e.getPointerCount()==1 && !pinch.isInProgress()) {
            int index = e.findPointerIndex(activePointer);
            if (index >= 0) {
                float x=e.getX(index), y=e.getY(index);
                if (zoom > 1f) { left += x-lastX; top += y-lastY; constrain(); }
                lastX=x; lastY=y;
            }
        } else if (action == MotionEvent.ACTION_POINTER_UP) {
            int remaining = e.getActionIndex()==0 ? 1 : 0;
            activePointer=e.getPointerId(remaining); lastX=e.getX(remaining); lastY=e.getY(remaining);
        } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            activePointer=MotionEvent.INVALID_POINTER_ID;
            if(action==MotionEvent.ACTION_UP&&albumSwipe4213!=null&&!multiTouch&&zoom<=1.01f){float dx=e.getX()-albumStartX,dy=e.getY()-albumStartY;if(Math.abs(dx)>getResources().getDisplayMetrics().density*64&&Math.abs(dx)>Math.abs(dy)*1.5f)albumSwipe4213.accept(dx<0?1:-1);}
            if (getParent()!=null) getParent().requestDisallowInterceptTouchEvent(false);
        }
        return true;
    }
}
