package com.masterpro.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.widget.SeekBar;
import java.io.File;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.List;

/** SeekBar semantics and accessibility with real PCM peak rendering. */
final class MagicWave420 extends SeekBar {
    private final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int played,remaining;
    private int[] values;
    MagicWave420(Context c,int played,int remaining){super(c);this.played=played;this.remaining=remaining;setMax(1000);setPadding(0,0,0,0);}
    void samples(int[] v){values=v;invalidate();}
    @Override protected synchronized void onDraw(Canvas c){float mid=getHeight()/2f;float density=getResources().getDisplayMetrics().density;pen.setStrokeCap(Paint.Cap.ROUND);if(values==null||values.length==0){pen.setStrokeWidth(2*density);pen.setColor(remaining);c.drawLine(1,mid,getWidth()-1,mid,pen);pen.setColor(played);c.drawLine(1,mid,Math.max(1,getWidth()*getProgress()/1000f),mid,pen);return;}int n=Math.min(values.length,Math.max(1,Math.min(38,(int)(getWidth()/(3.2f*density)))));float step=getWidth()/(float)n;pen.setStrokeWidth(Math.max(1,Math.min(2.2f*density,step*.55f)));for(int i=0;i<n;i++){int start=i*values.length/n,end=(i+1)*values.length/n;int peak=0;for(int j=start;j<end;j++)peak=Math.max(peak,values[j]);float half=Math.max(1.1f*density,mid*.85f*peak/100f);pen.setColor((i+.5f)*1000f/n<=getProgress()?played:remaining);float x=(i+.5f)*step;c.drawLine(x,mid-half,x,mid+half,pen);}}
    static int[] normalize(List<Integer> samples){int[] out=new int[samples.size()];int max=1;for(int x:samples)max=Math.max(max,x);for(int i=0;i<out.length;i++)out[i]=(int)(100*Math.sqrt(samples.get(i)/(double)max));return out;}
    static int[] decode(File dir,byte[] data){File f=null;MediaExtractor ex=null;MediaCodec codec=null;try{f=File.createTempFile("mp_wave_",".m4a",dir);java.nio.file.Files.write(f.toPath(),data);ex=new MediaExtractor();ex.setDataSource(f.getAbsolutePath());MediaFormat format=null;for(int i=0;i<ex.getTrackCount();i++){MediaFormat m=ex.getTrackFormat(i);String mime=m.getString(MediaFormat.KEY_MIME);if(mime!=null&&mime.startsWith("audio/")){format=m;ex.selectTrack(i);break;}}if(format==null)return null;long duration=format.getLong(MediaFormat.KEY_DURATION);if(duration<=0)return null;codec=MediaCodec.createDecoderByType(format.getString(MediaFormat.KEY_MIME));codec.configure(format,null,null,0);codec.start();MediaCodec.BufferInfo info=new MediaCodec.BufferInfo();int[] peaks=new int[48];boolean inputDone=false,outputDone=false;long deadline=android.os.SystemClock.elapsedRealtime()+12000;while(!outputDone&&android.os.SystemClock.elapsedRealtime()<deadline){if(!inputDone){int i=codec.dequeueInputBuffer(1000);if(i>=0){ByteBuffer b=codec.getInputBuffer(i);b.clear();int n=ex.readSampleData(b,0);if(n<0){codec.queueInputBuffer(i,0,0,0,MediaCodec.BUFFER_FLAG_END_OF_STREAM);inputDone=true;}else{codec.queueInputBuffer(i,0,n,ex.getSampleTime(),0);ex.advance();}}}int j=codec.dequeueOutputBuffer(info,1000);if(j>=0){ByteBuffer b=codec.getOutputBuffer(j);if(b!=null&&info.size>0){b.order(ByteOrder.nativeOrder());b.position(info.offset);b.limit(info.offset+info.size);int bin=(int)Math.max(0,Math.min(47,info.presentationTimeUs*48/duration));while(b.remaining()>=2)peaks[bin]=Math.max(peaks[bin],Math.abs((int)b.getShort()));}outputDone=(info.flags&MediaCodec.BUFFER_FLAG_END_OF_STREAM)!=0;codec.releaseOutputBuffer(j,false);}}if(!outputDone)return null;java.util.ArrayList<Integer> list=new java.util.ArrayList<>();for(int x:peaks)list.add(x);return normalize(list);}catch(Exception e){return null;}finally{if(codec!=null)try{codec.release();}catch(Exception ignored){}if(ex!=null)try{ex.release();}catch(Exception ignored){}if(f!=null)f.delete();}}
}
