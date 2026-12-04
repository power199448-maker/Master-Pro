package com.masterpro.app;

import android.app.DownloadManager;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import java.io.*;

/** Publish the verified ZIP as a real Downloads document before sharing. */
final class MagicPublicShare {
    static final String MIME="application/zip";
    private MagicPublicShare(){}
    static Uri save(Context context,File source)throws Exception{
        if(!source.isFile()||source.length()==0)throw new IOException("ZIP не найден");
        if(Build.VERSION.SDK_INT>=29){
            ContentResolver resolver=context.getContentResolver();
            ContentValues values=new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME,source.getName());
            values.put(MediaStore.MediaColumns.MIME_TYPE,MIME);
            values.put(MediaStore.MediaColumns.RELATIVE_PATH,Environment.DIRECTORY_DOWNLOADS+"/");
            values.put(MediaStore.MediaColumns.IS_PENDING,1);
            Uri uri=resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,values);
            if(uri==null)throw new IOException("Не удалось создать ZIP в Загрузках");
            boolean complete=false;
            try{
                try(OutputStream out=resolver.openOutputStream(uri,"w")){copy(source,out);}
                ContentValues ready=new ContentValues();ready.put(MediaStore.MediaColumns.IS_PENDING,0);
                if(resolver.update(uri,ready,null,null)!=1)throw new IOException("Не удалось завершить сохранение ZIP");
                complete=true;return uri;
            }finally{if(!complete)try{resolver.delete(uri,null,null);}catch(Exception ignored){}}
        }
        // Android 8–9: legacy storage permission is requested by the Activity.
        File dir=Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException("Папка Загрузки недоступна");
        String name=source.getName();String base=name.substring(0,name.length()-4);
        File target=new File(dir,name);int n=1;
        while(!target.createNewFile()){target=new File(dir,base+" ("+(n++)+").zip");if(n>1000)throw new IOException("Слишком много копий ZIP");}
        DownloadManager manager=(DownloadManager)context.getSystemService(Context.DOWNLOAD_SERVICE);
        boolean complete=false;long id=-1;
        try{
            try(OutputStream out=new FileOutputStream(target)){copy(source,out);}
            if(manager==null)throw new IOException("Системные Загрузки недоступны");
            id=manager.addCompletedDownload(target.getName(),"Установщик Мастер PRO",true,MIME,target.getAbsolutePath(),target.length(),false);
            Uri uri=manager.getUriForDownloadedFile(id);
            if(uri==null)throw new IOException("Не удалось получить адрес ZIP");
            complete=true;return uri;
        }finally{if(!complete){if(id>=0&&manager!=null)try{manager.remove(id);}catch(Exception ignored){}target.delete();}}
    }
    private static void copy(File source,OutputStream out)throws IOException{
        if(out==null)throw new IOException("Не удалось открыть файл в Загрузках");
        long count=0;try(InputStream in=new BufferedInputStream(new FileInputStream(source))){byte[] buf=new byte[65536];int n;while((n=in.read(buf))!=-1){out.write(buf,0,n);count+=n;}}
        out.flush();if(count!=source.length())throw new IOException("ZIP сохранён не полностью");
    }
}
