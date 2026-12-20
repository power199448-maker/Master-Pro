package com.masterpro.app;

import android.content.Context;
import android.graphics.Canvas;
import android.view.View;
import android.view.ViewGroup;
import android.view.MotionEvent;
import android.widget.FrameLayout;

/** Reveal a full-size filter section by clipping its measured height, not scaling text. */
final class MagicFilterReveal4345 extends FrameLayout {
    private float fraction=1f;
    MagicFilterReveal4345(Context context){super(context);setClipChildren(true);setClipToPadding(true);}
    static MagicFilterReveal4345 wrap(View child){
        ViewGroup parent=(ViewGroup)child.getParent();int index=parent.indexOfChild(child);
        ViewGroup.LayoutParams params=child.getLayoutParams();
        MagicFilterReveal4345 wrapper=new MagicFilterReveal4345(child.getContext());
        parent.removeViewAt(index);
        wrapper.addView(child,new FrameLayout.LayoutParams(-1,-2,android.view.Gravity.TOP));
        parent.addView(wrapper,index,params);
        return wrapper;
    }
    float fraction(){return fraction;}
    void reveal(float value){
        float next=Math.max(0f,Math.min(1f,value));
        if(fraction==next)return;
        fraction=next;requestLayout();invalidate();
    }
    void interactive(boolean enabled){
        setDescendantFocusability(enabled?FOCUS_AFTER_DESCENDANTS:FOCUS_BLOCK_DESCENDANTS);
        setImportantForAccessibility(enabled?IMPORTANT_FOR_ACCESSIBILITY_AUTO:IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        setEnabled(enabled);
    }
    @Override protected void onMeasure(int width,int height){
        // Keep the child at its natural size, even when the reveal is zero.
        super.onMeasure(width,MeasureSpec.makeMeasureSpec(0,MeasureSpec.UNSPECIFIED));
        int natural=getMeasuredHeight();
        setMeasuredDimension(getMeasuredWidthAndState(),resolveSize(MagicFilterMotion4342.visibleHeight(natural,fraction),height));
    }
    @Override protected void dispatchDraw(Canvas canvas){
        int save=canvas.save();canvas.clipRect(0,0,getWidth(),getHeight());super.dispatchDraw(canvas);canvas.restoreToCount(save);
    }
    @Override public boolean onInterceptTouchEvent(MotionEvent event){return !isEnabled()||super.onInterceptTouchEvent(event);}
    @Override public boolean onTouchEvent(MotionEvent event){return !isEnabled()||super.onTouchEvent(event);}
}
