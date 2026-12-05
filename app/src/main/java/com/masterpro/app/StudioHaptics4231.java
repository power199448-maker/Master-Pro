package com.masterpro.app;

import android.content.Context;
import android.media.AudioAttributes;
import android.os.Build;
import android.os.SystemClock;
import android.os.VibrationAttributes;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import java.util.function.BooleanSupplier;

/** One foreground-only haptic request path, independent of screen animation settings. */
final class StudioHaptics4231 {
    static final int TAP=0,ACTION=1,TEST=2;
    private final Context context;
    private final BooleanSupplier enabled;
    private long lastPulse=-1000;
    StudioHaptics4231(Context context,BooleanSupplier enabled){this.context=context;this.enabled=enabled;}

    /** Returns whether a request was accepted, not proof of physical vibration. */
    boolean pulse(View fallback,int kind){
        if(!enabled.getAsBoolean())return false;
        long now=SystemClock.uptimeMillis();
        // Avoid duplicate requests when an explicit reaction/gesture also receives a tap.
        if(kind!=TEST&&now-lastPulse<65)return true;
        try{
            Vibrator motor;
            if(Build.VERSION.SDK_INT>=31){
                VibratorManager manager=context.getSystemService(VibratorManager.class);
                motor=manager==null?null:manager.getDefaultVibrator();
            }else motor=context.getSystemService(Vibrator.class);
            if(motor!=null&&motor.hasVibrator()){
                VibrationEffect effect=VibrationEffect.createOneShot(kind==TEST?55:kind==ACTION?38:28,VibrationEffect.DEFAULT_AMPLITUDE);
                // Correct usage attribution: Android/OEM touch-vibration policies remain respected.
                if(Build.VERSION.SDK_INT>=33){
                    motor.vibrate(effect,new VibrationAttributes.Builder().setUsage(VibrationAttributes.USAGE_TOUCH).build());
                }else{
                    motor.vibrate(effect,new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build());
                }
                lastPulse=now;return true;
            }
        }catch(RuntimeException ignored){/* Some devices only support view haptics. */}
        try{
            if(fallback!=null&&fallback.isAttachedToWindow()&&fallback.performHapticFeedback(kind==TAP?HapticFeedbackConstants.VIRTUAL_KEY:HapticFeedbackConstants.LONG_PRESS)){
                lastPulse=now;return true;
            }
        }catch(RuntimeException ignored){}
        return false;
    }

    static final class TapTracker {
        private final MagicTap4231 gate=new MagicTap4231();
        private View down;
        View observe(MotionEvent e,View target,boolean enabled,int slop){
            if(!enabled){clear();return null;}
            switch(e.getActionMasked()){
                case MotionEvent.ACTION_DOWN:
                    down=target;gate.down(e.getRawX(),e.getRawY(),e.getEventTime(),down!=null);break;
                case MotionEvent.ACTION_MOVE:
                    gate.move(e.getRawX(),e.getRawY(),slop);break;
                case MotionEvent.ACTION_UP:
                    View result=gate.up(e.getRawX(),e.getRawY(),e.getEventTime(),slop,ViewConfiguration.getLongPressTimeout(),down!=null&&down==target)?down:null;
                    down=null;return result;
                case MotionEvent.ACTION_CANCEL:
                case MotionEvent.ACTION_POINTER_DOWN:
                case MotionEvent.ACTION_POINTER_UP:
                    clear();break;
                default: break;
            }
            return null;
        }
        private void clear(){gate.cancel();down=null;}
    }
}
