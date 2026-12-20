package com.masterpro.app;

import java.io.*;
import java.util.*;
import java.util.zip.*;

/** Local-only import of a signed APK or a GitHub Actions artifact containing one APK. */
final class UpdateArchive4161 {
    static final int MAX_INPUT=80*1024*1024, MAX_APK=64*1024*1024;
    private static void copyBounded(InputStream in,File out,long limit)throws IOException {
        try(OutputStream os=new FileOutputStream(out)){
            byte[] b=new byte[65536];long total=0;int n;
            while((n=in.read(b))!=-1){total+=n;if(total>limit)throw new IOException("Превышен допустимый размер файла обновления");os.write(b,0,n);}
            if(total==0)throw new IOException("Пустой файл обновления");
        }
    }
    static File prepare(InputStream input,File dir)throws IOException {return prepare(input,dir,index->{});}
    static File prepare(InputStream input,File dir,java.util.function.IntConsumer stage)throws IOException {
        File incoming=File.createTempFile("import-",".apk",dir),result=null;
        boolean keepIncoming=false,success=false;
        try{
            stage.accept(0);copyBounded(input,incoming,MAX_INPUT);
            stage.accept(1);
            try(ZipFile zip=new ZipFile(incoming)){
                if(zip.size()>20000)throw new IOException("Слишком много файлов в архиве");
                ZipEntry manifest=zip.getEntry("AndroidManifest.xml");
                if(manifest!=null&&!manifest.isDirectory()){
                    if(incoming.length()>MAX_APK)throw new IOException("Максимальный размер APK — 64 МиБ");
                    keepIncoming=true;success=true;return incoming;
                }
                ZipEntry apk=null;
                for(Enumeration<? extends ZipEntry> e=zip.entries();e.hasMoreElements();){
                    ZipEntry entry=e.nextElement();
                    if(!entry.isDirectory()&&entry.getName().toLowerCase(Locale.ROOT).endsWith(".apk")){
                        if(apk!=null)throw new IOException("В ZIP несколько APK. Выберите архив с одним APK");
                        apk=entry;
                    }
                }
                if(apk==null)throw new IOException("В ZIP нет APK. Выберите артефакт сборки GitHub Actions, а не архив исходников");
                if(apk.getSize()>MAX_APK)throw new IOException("Максимальный размер APK — 64 МиБ");
                stage.accept(2);result=File.createTempFile("publish-",".apk",dir);
                CRC32 crc=new CRC32();
                try(CheckedInputStream in=new CheckedInputStream(zip.getInputStream(apk),crc)){copyBounded(in,result,MAX_APK);}
                if(apk.getCrc()!=-1&&crc.getValue()!=apk.getCrc())throw new IOException("Контрольная сумма APK в ZIP не совпадает");
                if(apk.getSize()>=0&&result.length()!=apk.getSize())throw new IOException("APK в ZIP повреждён");
            }
            success=true;return result;
        }catch(ZipException e){throw new IOException("Повреждённый APK или ZIP",e);}
        finally{if(!keepIncoming||!success)incoming.delete();if(!success&&result!=null)result.delete();}
    }
}
