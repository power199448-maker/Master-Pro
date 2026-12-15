package com.masterpro.app;
import android.app.Activity;
import android.content.*;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
import java.util.*;
/** External share target only forwards explicitly granted content into the active session's confirmation UI. */
public final class MagicDropShare4323 extends Activity {
 @Override public void onCreate(Bundle state){super.onCreate(state);try{Intent src=getIntent(),dst=MagicDropService4323.reopen(this);if(dst==null){Toast.makeText(this,"Сначала откройте активный сеанс Magic Drop",Toast.LENGTH_LONG).show();return;}LinkedHashSet<Uri> uris=new LinkedHashSet<>();if(Intent.ACTION_SEND.equals(src.getAction())){Uri u=src.getParcelableExtra(Intent.EXTRA_STREAM);if(valid(u))uris.add(u);}else if(Intent.ACTION_SEND_MULTIPLE.equals(src.getAction())){ArrayList<Uri> list=src.getParcelableArrayListExtra(Intent.EXTRA_STREAM);if(list!=null)for(Uri u:list){if(valid(u)&&uris.size()<32)uris.add(u);}}else return;CharSequence t=src.getCharSequenceExtra(Intent.EXTRA_TEXT);String text=t==null?null:t.toString();if(text!=null&&text.length()>16384)text=null;if(uris.isEmpty()&&(text==null||text.isEmpty()))return;dst.putParcelableArrayListExtra("sharedUris",new ArrayList<>(uris));dst.putExtra("sharedText",text);if(!uris.isEmpty()){Iterator<Uri> it=uris.iterator();ClipData clip=ClipData.newRawUri("Magic Drop",it.next());while(it.hasNext())clip.addItem(new ClipData.Item(it.next()));dst.setClipData(clip);dst.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);}startActivity(dst);}catch(Exception e){Toast.makeText(this,"Не удалось открыть общий материал",Toast.LENGTH_SHORT).show();}finally{finish();}}
 private boolean valid(Uri u){return u!=null&&"content".equals(u.getScheme())&&u.getAuthority()!=null&&!u.getAuthority().startsWith(getPackageName())&&checkUriPermission(u,android.os.Process.myPid(),android.os.Process.myUid(),Intent.FLAG_GRANT_READ_URI_PERMISSION)==android.content.pm.PackageManager.PERMISSION_GRANTED;}
}
