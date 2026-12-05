package com.masterpro.app;

import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;

/** Local, theme-aware chat styling; no downloaded artwork or cloud resources. */
final class MagicChatAppearance {
    private MagicChatAppearance() {}
    static GradientDrawable bubble(int color, float density, boolean mine, boolean last) {
        float r=16*density, small=4*density;
        GradientDrawable b=new GradientDrawable(); b.setColor(color);
        b.setCornerRadii(new float[]{r,r,r,r,mine&&last?small:r,mine&&last?small:r,!mine&&last?small:r,!mine&&last?small:r});
        return b;
    }
    static Drawable wallpaper(float density, boolean dark) {
        return new Drawable() {
            final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
            final int background=dark?0xff15191f:0xffedf1f7;
            final int ink=dark?0xff222a35:0xffdce4f0;
            @Override public void draw(Canvas c) {
                Rect b=getBounds(); c.save(); c.clipRect(b); c.drawColor(background);
                c.translate(b.left,b.top); c.scale(density,density);
                float w=b.width()/density,h=b.height()/density;
                p.setColor(ink);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.15f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
                for(int row=0;row*62<h+40;row++)for(int col=-1;col*74<w+40;col++) {
                    c.save();c.translate(24+col*74+(row%2)*37,25+row*62);c.rotate(((row+col)&1)==0?-20:18);
                    switch(Math.floorMod(row*3+col,5)) {
                        case 0: c.drawRoundRect(-12,-9,12,7,2,2,p);c.drawLine(-7,11,7,11,p);c.drawLine(0,7,0,11,p);break;
                        case 1: c.drawRoundRect(-10,-12,10,12,3,3,p);for(int k=-6;k<=6;k+=6){c.drawLine(-14,k,-10,k,p);c.drawLine(10,k,14,k,p);}c.drawRect(-5,-6,5,6,p);break;
                        case 2: c.drawCircle(0,0,7,p);c.drawCircle(0,0,2,p);for(int k=0;k<8;k++){c.save();c.rotate(k*45);c.drawLine(0,-7,0,-11,p);c.restore();}break;
                        case 3: c.drawRoundRect(-12,-8,12,8,3,3,p);c.drawLine(-6,-2,6,-2,p);c.drawLine(-6,3,2,3,p);break;
                        default: c.drawRoundRect(-3,-12,3,4,2,2,p);c.drawLine(0,4,0,13,p);c.drawLine(-3,-8,3,-8,p);break;
                    } c.restore();
                } c.restore();
            }
            @Override public void setAlpha(int alpha) {}
            @Override public void setColorFilter(ColorFilter filter) {}
            @Override public int getOpacity(){return PixelFormat.OPAQUE;}
        };
    }
}
