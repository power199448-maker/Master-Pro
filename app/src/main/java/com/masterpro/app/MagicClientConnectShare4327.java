package com.masterpro.app;
import android.app.Activity;
import android.content.Intent;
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
            MagicClientConnect4327.Link link=MagicClientConnect4327.extract(text==null?null:text.toString());
            if(link==null){Toast.makeText(this,"Нужна одна ссылка на профиль Авито, Telegram или MAX",Toast.LENGTH_LONG).show();return;}
            Intent dest=new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);
            dest.putExtra(MagicClientConnect4327.EXTRA,link.url);startActivity(dest);
        }catch(Exception e){Toast.makeText(this,"Не удалось принять ссылку",Toast.LENGTH_SHORT).show();}finally{finish();}
    }
}
