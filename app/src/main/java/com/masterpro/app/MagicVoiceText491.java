package com.masterpro.app;

import android.content.Context;
import android.media.*;
import java.io.*;
import java.net.*;
import javax.net.ssl.HttpsURLConnection;
import java.nio.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

/** Local AAC -> PCM -> Whisper. Only public model weights use the network. */
final class MagicVoiceText491 {
    static final long[] SIZE={77691713L,147951465L};
    static final String[] NAME={"tiny","base"};
    static final String[] HASH={"be07e048e1e599ad46341c8d2a135645097a538221678b7acdd1b1919c6e1b21","60ed5bc3dd14eea856493d334349b405782ddcaf0028d4b5df4088345fba2efe"};
    private static final String BASE="https://huggingface.co/ggerganov/whisper.cpp/resolve/fb5ed9369c26eaf08392504d8446da431e0fffb9/ggml-";
    static final ExecutorService EXEC=Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,"MagicVoice491");t.setPriority(Thread.MIN_PRIORITY);return t;});
    static final class Job {
        final AtomicBoolean cancel=new AtomicBoolean();
        volatile HttpsURLConnection connection;
        void stop(){cancel.set(true); /* network read is bounded by timeout */}
        void check() throws IOException {if(cancel.get())throw new IOException("Отменено");}
    }
    interface Stage {void show(String text);}
    static int mode(Context c){return c.getSharedPreferences("voice491_config",0).getInt("mode",0)==1?1:0;}
    static void mode(Context c,int n){c.getSharedPreferences("voice491_config",0).edit().putInt("mode",n==1?1:0).apply();}
    static File model(Context c,int n){return new File(c.getNoBackupFilesDir(),"whisper491/ggml-"+NAME[n]+".bin");}
    static boolean present(Context c,int n){return model(c,n).length()==SIZE[n];}
    static String hex(byte[] b){StringBuilder s=new StringBuilder();for(byte v:b){s.append(Character.forDigit((v&255)>>>4,16));s.append(Character.forDigit(v&15,16));}return s.toString();}
    static boolean valid(File f,int n,Job j)throws Exception{if(f.length()!=SIZE[n])return false;MessageDigest md=MessageDigest.getInstance("SHA-256");try(InputStream in=new FileInputStream(f)){byte[] b=new byte[65536];int k;while((k=in.read(b))!=-1){j.check();md.update(b,0,k);}}return HASH[n].equals(hex(md.digest()));}
    static File obtain(Context c,int n,Job j,Stage stage,boolean allowDownload)throws Exception{
        File target=model(c,n);if(valid(target,n,j))return target;
        if(!allowDownload){target.delete();throw new IOException("Модель повреждена. Загрузите её повторно.");}
        File dir=target.getParentFile();if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException("Не удалось создать папку модели");
        if(dir.getUsableSpace()<SIZE[n]+16*1024*1024L)throw new IOException("Недостаточно памяти для модели");
        File part=File.createTempFile("model_",".part",dir);HttpsURLConnection con=null;
        try{j.check();stage.show("Загрузка модели… 0%");URL url=new URL(BASE+NAME[n]+".bin");
            for(int redirects=0;;redirects++){
                j.check();if(!"https".equals(url.getProtocol())||redirects>8)throw new IOException("Некорректная ссылка модели");
                con=(HttpsURLConnection)url.openConnection();j.connection=con;con.setInstanceFollowRedirects(false);con.setConnectTimeout(15000);con.setReadTimeout(15000);int code=con.getResponseCode();
                if(code>=300&&code<400){String location=con.getHeaderField("Location");con.disconnect();con=null;if(location==null)throw new IOException("Ссылка модели недоступна");url=new URL(url,location);continue;}
                if(code!=200)throw new IOException("Не удалось скачать модель (HTTP "+code+")");break;
            }
            MessageDigest md=MessageDigest.getInstance("SHA-256");long total=0;int last=-1;
            try(InputStream in=con.getInputStream();FileOutputStream out=new FileOutputStream(part)){byte[] b=new byte[65536];int k;while((k=in.read(b))!=-1){j.check();total+=k;if(total>SIZE[n])throw new IOException("Неверный размер модели");out.write(b,0,k);md.update(b,0,k);int p=(int)(100*total/SIZE[n]);if(p!=last){last=p;stage.show("Загрузка модели… "+p+"%");}}out.getFD().sync();}
            j.check();if(total!=SIZE[n]||!HASH[n].equals(hex(md.digest())))throw new IOException("Контрольная сумма модели не совпала");
            if(!part.renameTo(target))throw new IOException("Не удалось сохранить модель");return target;
        }finally{j.connection=null;if(con!=null)con.disconnect();part.delete();}
    }
    static String transcribe(Context c,byte[] audio,int n,Job j,Stage stage,boolean allowDownload)throws Exception{
        j.check();if(audio.length==0||audio.length>800000)throw new IOException("Неподдерживаемый размер голосового");
        try{System.loadLibrary("mpvoice");}catch(LinkageError e){throw new IOException("Движок Whisper недоступен для этого устройства");}
        File model=obtain(c,n,j,stage,allowDownload);j.check();stage.show("Подготовка аудио…");
        float[] pcm=pcm(c,audio,j);j.check();stage.show("Распознавание речи…");
        byte[] result=nativeDecode(model.getAbsolutePath(),pcm,Math.max(1,Math.min(4,Runtime.getRuntime().availableProcessors()-1)),j.cancel);j.check();
        if(result==null)throw new IOException("Не удалось распознать голосовое");String text=new String(result,StandardCharsets.UTF_8).trim();if(text.isEmpty())throw new IOException("Речь не распознана");return text;
    }
    private static native byte[] nativeDecode(String path,float[] samples,int threads,AtomicBoolean cancel);
    static float[] pcm(Context c,byte[] audio,Job j)throws Exception{
        File file=File.createTempFile("mp_stt491_",".m4a",c.getCacheDir());MediaExtractor ex=new MediaExtractor();MediaCodec codec=null;boolean started=false;
        try{Files.write(file.toPath(),audio);ex.setDataSource(file.getAbsolutePath());MediaFormat format=null;
            for(int i=0;i<ex.getTrackCount();i++){MediaFormat f=ex.getTrackFormat(i);String mime=f.getString(MediaFormat.KEY_MIME);if(mime!=null&&mime.startsWith("audio/")){format=f;ex.selectTrack(i);break;}}
            if(format==null)throw new IOException("Нет аудиодорожки");
            if(format.containsKey(MediaFormat.KEY_DURATION)&&format.getLong(MediaFormat.KEY_DURATION)>185000000L)throw new IOException("Голосовое слишком длинное");
            int rate=format.getInteger(MediaFormat.KEY_SAMPLE_RATE),channels=format.getInteger(MediaFormat.KEY_CHANNEL_COUNT),encoding=AudioFormat.ENCODING_PCM_16BIT;
            codec=MediaCodec.createDecoderByType(format.getString(MediaFormat.KEY_MIME));codec.configure(format,null,null,0);codec.start();started=true;
            boolean inEnd=false,outEnd=false;MediaCodec.BufferInfo info=new MediaCodec.BufferInfo();
            float[] out=new float[16000*185];int used=0;long last=android.os.SystemClock.elapsedRealtime();double accumulator=0;
            while(!outEnd){j.check();if(android.os.SystemClock.elapsedRealtime()-last>15000)throw new IOException("Декодер не отвечает");
                if(!inEnd){int ix=codec.dequeueInputBuffer(10000);if(ix>=0){ByteBuffer b=codec.getInputBuffer(ix);if(b==null)throw new IOException("Нет буфера аудио");b.clear();int count=ex.readSampleData(b,0);if(count<0){codec.queueInputBuffer(ix,0,0,0,MediaCodec.BUFFER_FLAG_END_OF_STREAM);inEnd=true;}else{codec.queueInputBuffer(ix,0,count,ex.getSampleTime(),0);ex.advance();}}}
                int ix=codec.dequeueOutputBuffer(info,10000);
                if(ix==MediaCodec.INFO_OUTPUT_FORMAT_CHANGED){MediaFormat f=codec.getOutputFormat();rate=f.getInteger(MediaFormat.KEY_SAMPLE_RATE);channels=f.getInteger(MediaFormat.KEY_CHANNEL_COUNT);encoding=f.containsKey(MediaFormat.KEY_PCM_ENCODING)?f.getInteger(MediaFormat.KEY_PCM_ENCODING):AudioFormat.ENCODING_PCM_16BIT;accumulator=0;}
                else if(ix>=0){try{last=android.os.SystemClock.elapsedRealtime();if(rate<8000||rate>192000||channels<1||channels>8||encoding!=AudioFormat.ENCODING_PCM_16BIT&&encoding!=AudioFormat.ENCODING_PCM_FLOAT)throw new IOException("Неподдерживаемый формат PCM");ByteBuffer b=codec.getOutputBuffer(ix);int width=encoding==AudioFormat.ENCODING_PCM_FLOAT?4:2;
                    if(b!=null&&info.size>0){b.position(info.offset);b.limit(info.offset+info.size);b.order(ByteOrder.LITTLE_ENDIAN);while(b.remaining()>=width*channels){float v=0;for(int ch=0;ch<channels;ch++)v+=width==4?b.getFloat():b.getShort()/32768f;v/=channels;accumulator+=16000;while(accumulator>=rate){if(used==out.length)throw new IOException("Голосовое слишком длинное");out[used++]=Float.isFinite(v)?Math.max(-1,Math.min(1,v)):0;accumulator-=rate;}}}
                    outEnd=(info.flags&MediaCodec.BUFFER_FLAG_END_OF_STREAM)!=0;
                }finally{codec.releaseOutputBuffer(ix,false);}}
            }
            if(used==0)throw new IOException("Пустая аудиозапись");return Arrays.copyOf(out,used);
        }finally{if(codec!=null){if(started)try{codec.stop();}catch(Exception ignored){}codec.release();}ex.release();file.delete();}
    }
}
