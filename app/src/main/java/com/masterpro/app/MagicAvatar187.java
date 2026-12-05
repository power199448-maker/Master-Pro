package com.masterpro.app;

import android.content.ContentResolver;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

final class MagicAvatar187 {
    static final int EDGE=256, MAX_BYTES=65536;
    private MagicAvatar187(){}
    static Bitmap decode(byte[] bytes){
        if(bytes==null||bytes.length==0||bytes.length>MAX_BYTES)return null;
        BitmapFactory.Options bounds=new BitmapFactory.Options();bounds.inJustDecodeBounds=true;
        BitmapFactory.decodeByteArray(bytes,0,bytes.length,bounds);
        if(bounds.outWidth!=EDGE||bounds.outHeight!=EDGE||!"image/jpeg".equals(bounds.outMimeType))return null;
        return BitmapFactory.decodeByteArray(bytes,0,bytes.length);
    }
    static byte[] prepare(ContentResolver resolver,Uri uri)throws IOException{
        BitmapFactory.Options bounds=new BitmapFactory.Options();bounds.inJustDecodeBounds=true;
        try(InputStream in=resolver.openInputStream(uri)){if(in==null)throw new IOException("Image unavailable");BitmapFactory.decodeStream(in,null,bounds);}
        if(bounds.outWidth<=0||bounds.outHeight<=0)throw new IOException("Invalid image");
        int sample=1;while(Math.max(bounds.outWidth,bounds.outHeight)/(long)sample>2048)sample*=2;
        BitmapFactory.Options opts=new BitmapFactory.Options();opts.inSampleSize=sample;opts.inPreferredConfig=Bitmap.Config.ARGB_8888;
        Bitmap bitmap;try(InputStream in=resolver.openInputStream(uri)){if(in==null)throw new IOException("Image unavailable");bitmap=BitmapFactory.decodeStream(in,null,opts);}
        if(bitmap==null)throw new IOException("Invalid image");
        try{
            Matrix m=new Matrix();int o=1;
            try(InputStream in=resolver.openInputStream(uri)){if(in!=null)o=new ExifInterface(in).getAttributeInt(ExifInterface.TAG_ORIENTATION,1);}catch(Exception ignored){}
            switch(o){case 2:m.setScale(-1,1);break;case 3:m.setRotate(180);break;case 4:m.setScale(1,-1);break;case 5:m.setRotate(90);m.postScale(-1,1);break;case 6:m.setRotate(90);break;case 7:m.setRotate(-90);m.postScale(-1,1);break;case 8:m.setRotate(-90);break;default:break;}
            if(!m.isIdentity()){Bitmap rotated=Bitmap.createBitmap(bitmap,0,0,bitmap.getWidth(),bitmap.getHeight(),m,true);if(rotated!=bitmap){bitmap.recycle();bitmap=rotated;}}
            int side=Math.min(bitmap.getWidth(),bitmap.getHeight());Bitmap square=Bitmap.createBitmap(bitmap,(bitmap.getWidth()-side)/2,(bitmap.getHeight()-side)/2,side,side);
            if(square!=bitmap){bitmap.recycle();bitmap=square;}
            Bitmap scaled=Bitmap.createScaledBitmap(bitmap,EDGE,EDGE,true);if(scaled!=bitmap){bitmap.recycle();bitmap=scaled;}
            for(int q=86;q>=20;q-=11){ByteArrayOutputStream out=new ByteArrayOutputStream();if(bitmap.compress(Bitmap.CompressFormat.JPEG,q,out)&&out.size()<=MAX_BYTES)return out.toByteArray();}
            throw new IOException("Avatar too large");
        }finally{bitmap.recycle();}
    }
}
