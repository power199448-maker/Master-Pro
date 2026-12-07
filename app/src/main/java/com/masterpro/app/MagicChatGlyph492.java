package com.masterpro.app;

import android.content.Context;
import android.graphics.*;
import android.widget.TextView;

/** Resolution-independent rounded 24-unit icon geometry, no emoji/text font dependency. */
final class MagicChatGlyph492 extends TextView {
    private final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);private final Path path=new Path();private String glyph;private final float size;
    MagicChatGlyph492(Context c,String glyph,int color,int dp){super(c);this.glyph=glyph;size=dp*getResources().getDisplayMetrics().density;setTextColor(color);setGravity(android.view.Gravity.CENTER);setFocusable(true);setIncludeFontPadding(false);}
    void glyph(String value){if(!value.equals(glyph)){glyph=value;invalidate();}}
    static final class CheckSpan extends android.text.style.ReplacementSpan {
        final boolean two;CheckSpan(boolean two){this.two=two;}
        @Override public int getSize(Paint p,CharSequence text,int start,int end,Paint.FontMetricsInt fm){return Math.round(p.getTextSize()*(two?1.55f:1f));}
        @Override public void draw(Canvas c,CharSequence text,int start,int end,float x,int top,int y,int bottom,Paint original){Paint p=new Paint(original);p.setAntiAlias(true);p.setStrokeWidth(Math.max(1f,original.getTextSize()*.13f));p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);float u=original.getTextSize()/12f;c.save();c.translate(x,y-original.getTextSize()*.85f);c.scale(u,u);Path a=new Path();a.moveTo(1,6);a.lineTo(4,9);a.lineTo(11,2);if(two){a.moveTo(8,9);a.lineTo(15,2);}c.drawPath(a,p);c.restore();}
    }
    private void line(Canvas c,float... p){path.reset();path.moveTo(p[0],p[1]);for(int i=2;i<p.length;i+=2)path.lineTo(p[i],p[i+1]);c.drawPath(path,pen);}
    private void dot(Canvas c,float x,float y){Paint.Style s=pen.getStyle();pen.setStyle(Paint.Style.FILL);c.drawCircle(x,y,1.25f,pen);pen.setStyle(s);}
    @Override protected void onDraw(Canvas c){c.save();float z=Math.min(size,Math.min(getWidth(),getHeight()));c.translate((getWidth()-z)/2f,(getHeight()-z)/2f);c.scale(z/24,z/24);pen.setColor(getCurrentTextColor());pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(1.8f);pen.setStrokeCap(Paint.Cap.ROUND);pen.setStrokeJoin(Paint.Join.ROUND);
        switch(glyph){
        case "play":pen.setStyle(Paint.Style.FILL);path.reset();path.moveTo(8,4.5f);path.quadTo(6.5f,4,6.5f,6);path.lineTo(6.5f,18);path.quadTo(6.5f,20,8.5f,19);path.lineTo(19,13.4f);path.quadTo(21,12,19,10.6f);path.close();c.drawPath(path,pen);break;
        case "pause":pen.setStyle(Paint.Style.FILL);c.drawRoundRect(6,4,10,20,1.5f,1.5f,pen);c.drawRoundRect(14,4,18,20,1.5f,1.5f,pen);break;
        case "stop":pen.setStyle(Paint.Style.FILL);c.drawRoundRect(6,6,18,18,2,2,pen);break;
        case "mic":c.drawRoundRect(9,3,15,14,3,3,pen);c.drawArc(5.5f,6,18.5f,18,0,180,false,pen);line(c,12,18,12,22);line(c,9,22,15,22);break;
        case "send":line(c,3,3,21,12,3,21,7,12,3,3);line(c,7,12,21,12);break;
        case "smile":c.drawCircle(12,12,9,pen);dot(c,9,9);dot(c,15,9);c.drawArc(8,9,16,16,15,150,false,pen);break;
        case "keyboard":c.drawRoundRect(2,5,22,19,2,2,pen);for(int y=9;y<=13;y+=4)for(int x=6;x<=18;x+=4)dot(c,x,y);line(c,7,16,17,16);break;
        case "clip":path.reset();path.moveTo(8,12);path.lineTo(15,5);path.cubicTo(19,1,23,6,19,10);path.lineTo(9,20);path.cubicTo(3,26,-2,19,3,14);path.lineTo(13,4);path.moveTo(8,16);path.lineTo(16,8);c.drawPath(path,pen);break;
        case "search":c.drawCircle(10.5f,10.5f,6.5f,pen);line(c,15.5f,15.5f,21,21);break;
        case "more":for(int y=5;y<=19;y+=7)dot(c,12,y);break;
        case "moreh":for(int x=5;x<=19;x+=7)dot(c,x,12);break;
        case "back":line(c,13,5,6,12,13,19);line(c,6,12,21,12);break;
        case "up":line(c,5,15,12,8,19,15);break;
        case "down":line(c,5,9,12,16,19,9);break;
        case "close":line(c,6,6,18,18);line(c,18,6,6,18);break;
        case "reply":line(c,9,5,3,11,9,17);path.reset();path.moveTo(3,11);path.lineTo(13,11);path.quadTo(21,11,21,20);c.drawPath(path,pen);break;
        case "forward":line(c,15,5,21,11,15,17);path.reset();path.moveTo(21,11);path.lineTo(11,11);path.quadTo(3,11,3,20);c.drawPath(path,pen);break;
        case "copy":c.drawRoundRect(8,8,21,21,2,2,pen);line(c,16,5,16,3,3,3,3,16,5,16);break;
        case "trash":line(c,3,6,21,6);line(c,9,6,9,3,15,3,15,6);line(c,5,6,6,21,18,21,19,6);line(c,10,10,10,17);line(c,14,10,14,17);break;
        case "download":line(c,12,3,12,15,7,10);line(c,12,15,17,10);line(c,4,16,4,21,20,21,20,16);break;
        case "pin":line(c,8,3,16,3,15,9,19,14,5,14,9,9,8,3);line(c,12,14,12,22);break;
        case "edit":line(c,3,21,4,15,16,3,21,8,9,20,3,21);line(c,13,6,18,11);break;
        case "check":line(c,4,12,9,17,20,6);break;
        case "checks":line(c,2,12,7,17,18,6);line(c,12,17,23,6);break;
        case "recent":c.drawCircle(12,12,9,pen);line(c,12,6,12,12,16,14);break;
        case "hand":path.reset();path.moveTo(7,12);path.lineTo(7,5);path.quadTo(9,2,10,5);path.lineTo(10,11);path.lineTo(10,3);path.quadTo(12,1,13,3);path.lineTo(13,11);path.lineTo(13,5);path.quadTo(15,3,16,5);path.lineTo(16,12);path.lineTo(16,8);path.quadTo(18,6,19,8);path.lineTo(19,16);path.quadTo(18,22,12,22);path.quadTo(8,22,5,17);path.lineTo(3,13);path.quadTo(4,10,7,12);c.drawPath(path,pen);break;
        case "leaf":path.reset();path.moveTo(4,20);path.quadTo(3,5,21,3);path.quadTo(23,20,4,20);c.drawPath(path,pen);line(c,3,21,15,9);break;
        case "food":c.drawRoundRect(5,7,16,19,2,2,pen);c.drawArc(14,9,22,15,-90,180,false,pen);line(c,4,22,18,22);line(c,9,2,9,4);line(c,13,2,13,4);break;
        case "car":c.drawRoundRect(3,10,21,18,2,2,pen);line(c,5,10,8,5,16,5,19,10);dot(c,7,14);dot(c,17,14);line(c,6,18,6,21);line(c,18,18,18,21);break;
        case "star":path.reset();for(int i=0;i<10;i++){double a=-Math.PI/2+i*Math.PI/5;float r=i%2==0?10:4.5f,x=12+(float)Math.cos(a)*r,y=12+(float)Math.sin(a)*r;if(i==0)path.moveTo(x,y);else path.lineTo(x,y);}path.close();c.drawPath(path,pen);break;
        case "tech":c.drawRoundRect(3,4,21,17,2,2,pen);line(c,1,21,23,21);break;
        case "heart":path.reset();path.moveTo(12,21);path.cubicTo(-8,8,8,-1,12,7);path.cubicTo(16,-1,32,8,12,21);c.drawPath(path,pen);break;
        case "flag":line(c,4,22,4,3,20,3,17,8,20,13,4,13);break;
        case "delete":line(c,8,5,22,5,22,19,8,19,2,12,8,5);line(c,12,9,18,15);line(c,18,9,12,15);break;
        case "text":line(c,3,19,8,5,13,19);line(c,5,14,11,14);c.drawCircle(18,15,3,pen);line(c,21,12,21,19);break;
        default: c.drawCircle(12,12,7,pen);break;
        }c.restore();}
}
