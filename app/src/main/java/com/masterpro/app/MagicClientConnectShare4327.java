package com.masterpro.app;
import android.app.Activity;
import android.content.Intent;
import android.content.ClipData;
import android.os.Bundle;
import android.widget.Toast;

/** Receives an explicit share and opens the owner-only client chooser. No persistent writes here. */
public final class MagicClientConnectShare4327 extends Activity {
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        try{
            Intent src=getIntent();
            if(!Intent.ACTION_SEND.equals(src.getAction()))return;
            CharSequence text=src.getCharSequenceExtra(Intent.EXTRA_TEXT);
            // Some share sheets provide text only in ClipData, rather than EXTRA_TEXT.
            String shared=text==null?"":text.toString();
            if(shared.trim().isEmpty()){
                ClipData clip=src.getClipData();
                if(clip!=null&&clip.getItemCount()<=16){
                    StringBuilder all=new StringBuilder();
                    for(int i=0;i<clip.getItemCount();i++){
                        CharSequence item=clip.getItemAt(i).getText();
                        if(item==null)continue;
                        if(item.length()>MagicClientConnect4327.MAX_INPUT-all.length()-1){all.setLength(0);break;}
                        all.append(item).append('\n');
                    }
                    shared=all.toString();
                }
            }
            MagicClientConnect4327.Link link=MagicClientConnect4327.extract(shared);
            if(link==null){Toast.makeText(this,"Нужна одна ссылка на профиль Авито, Telegram или MAX",Toast.LENGTH_LONG).show();return;}
            Intent dest=new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);
            dest.putExtra(MagicClientConnect4327.EXTRA,link.url);startActivity(dest);
        }catch(Exception e){Toast.makeText(this,"Не удалось принять ссылку",Toast.LENGTH_SHORT).show();}finally{finish();}
    }
}
