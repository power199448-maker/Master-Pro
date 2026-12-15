package com.masterpro.app;

// Мастер PRO 4.11.2 Magic Messenger Compact. Основа: MainActivity 4.9.6.3.
// Основа: проверенная версия 4.9 (296 заказов в Firestore); финансы и лицензии сохранены.

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.net.Uri;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import android.text.*;
import org.json.*;
import java.util.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.concurrent.TimeUnit;
import android.os.CancellationSignal;
import androidx.credentials.*;
import androidx.credentials.exceptions.*;
import com.google.android.libraries.identity.googleid.GetGoogleIdOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;
import com.google.firebase.auth.*;
import com.google.firebase.firestore.*;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FieldValue;

public class MainActivity extends Activity {

    private int BLUE = 0xff28569a;
    private int DARK = 0xff1c1c1e;
    private int BG = 0xfff2f2f7;
    private int MUTED = 0xff636366;
    private int GREEN = 0xff15803d;
    private int RED = 0xffb91c1c;
    private final int WHITE = Color.WHITE;
    private int surface = Color.WHITE;
    private boolean darkMode;
    private int studioAccent423,studioDensity423=1,studioFont423=1,studioBackdrop423;
    private boolean studioFilled423,studioHaptic423=true,studioMotion423=true;
    private boolean studioAmoled423;
    private final StudioHaptics4231 studioHaptics4231=new StudioHaptics4231(this,()->studioHaptic423);
    private final StudioHaptics4231.TapTracker mainTap4231=new StudioHaptics4231.TapTracker();
    private static final String HAPTIC_CONTROL_4231="magic_haptic_control_4231";
    private View hapticTarget4231(View decor,MotionEvent e){
        if(decor==null)return null;
        int[] xy=new int[2];decor.getRootView().getLocationOnScreen(xy);
        View hit=copyHit499(decor,e.getRawX()-xy[0],e.getRawY()-xy[1]);
        for(View v=hit;v!=null;){
            // Text cursor, keyboard, sliders and microphone have their own gestures.
            if(!v.isEnabled()||v==voiceButton412||HAPTIC_CONTROL_4231.equals(v.getTag())||v instanceof EditText||v instanceof SeekBar)return null;
            if(v instanceof AdapterView){
                AdapterView<?> list=(AdapterView<?>)v;
                if(v instanceof AbsListView){int[] pos=new int[2];v.getLocationOnScreen(pos);if(((AbsListView)v).pointToPosition((int)(e.getRawX()-pos[0]),(int)(e.getRawY()-pos[1]))==AdapterView.INVALID_POSITION)return null;}
                if(list.getOnItemClickListener()!=null||v instanceof Spinner)return v;
            }
            if(v.isClickable()&&!(v instanceof ScrollView)&&!(v instanceof HorizontalScrollView)&&!(v instanceof AdapterView))return v;
            android.view.ViewParent parent=v.getParent();v=parent instanceof View?(View)parent:null;
        }
        return null;
    }
    private boolean hapticDispatch4231(View decor,StudioHaptics4231.TapTracker tracker,MotionEvent e,java.util.function.BooleanSupplier dispatch){
        int action=e.getActionMasked();
        View candidate=(action==MotionEvent.ACTION_DOWN||action==MotionEvent.ACTION_UP)&&studioHaptic423?hapticTarget4231(decor,e):null;
        View tap=tracker.observe(e,candidate,studioHaptic423,ViewConfiguration.get(this).getScaledTouchSlop());
        boolean handled=dispatch.getAsBoolean();
        if(handled&&tap!=null)studioHaptics4231.pulse(tap,StudioHaptics4231.TAP);
        return handled;
    }
    private class HapticDialog4231 extends Dialog {
        private final StudioHaptics4231.TapTracker tap4231=new StudioHaptics4231.TapTracker();
        HapticDialog4231(Context context){super(context);}
        HapticDialog4231(Context context,int theme){super(context,theme);}
        @Override public boolean dispatchTouchEvent(MotionEvent e){return hapticDispatch4231(getWindow().getDecorView(),tap4231,e,()->super.dispatchTouchEvent(e));}
    }
    private void hapticAlert4231(AlertDialog dialog){
        Window window=dialog.getWindow();if(window==null)return;
        final Window.Callback delegate=window.getCallback();if(delegate==null)return;
        final StudioHaptics4231.TapTracker tracker=new StudioHaptics4231.TapTracker();
        // Forward all Window.Callback methods untouched except observation of touch dispatch.
        window.setCallback((Window.Callback)java.lang.reflect.Proxy.newProxyInstance(MainActivity.class.getClassLoader(),new Class<?>[]{Window.Callback.class},(proxy,method,args)->{
            if("dispatchTouchEvent".equals(method.getName())&&args!=null&&args.length==1&&args[0] instanceof MotionEvent){MotionEvent e=(MotionEvent)args[0];return hapticDispatch4231(window.getDecorView(),tracker,e,()->delegate.dispatchTouchEvent(e));}
            try{return method.invoke(delegate,args);}catch(java.lang.reflect.InvocationTargetException x){throw x.getCause();}
        }));
    }
    private void hapticTest4231(){
        if(!studioHaptic423){toast("Сначала включите тактильную отдачу");return;}
        boolean requested=studioHaptics4231.pulse(getWindow().getDecorView(),StudioHaptics4231.TEST);
        if(!requested)toast("Вибрация недоступна. Проверьте настройки телефона");
        else if(android.provider.Settings.System.getInt(getContentResolver(),android.provider.Settings.System.HAPTIC_FEEDBACK_ENABLED,1)==0)toast("Запрос отправлен. Включите системный тактильный отклик, если вибрации нет");
    }
    private android.content.SharedPreferences studioPrefs423(){return getSharedPreferences("magic_design_studio_423",MODE_PRIVATE);}
    private String studioTheme423(){return studioPrefs423().getString("theme",getSharedPreferences("masterpro",MODE_PRIVATE).getString("theme26","Системная"));}
    private boolean studioDark423(String theme){
        if("По расписанию".equals(theme)){Calendar c=Calendar.getInstance();return Studio423.night(c.get(Calendar.HOUR_OF_DAY)*60+c.get(Calendar.MINUTE),studioPrefs423().getInt("night",1320),studioPrefs423().getInt("day",420));}
        return "Тёмная".equals(theme)||"AMOLED".equals(theme)||("Системная".equals(theme)&&(getResources().getConfiguration().uiMode&48)==32);
    }
    private void studioLoad423(){
        SharedPreferences p=studioPrefs423();studioAccent423=Studio423.clamp(p.getInt("accent",0),5);studioDensity423=Studio423.clamp(p.getInt("density",1),2);studioFont423=Studio423.clamp(p.getInt("font",1),2);studioBackdrop423=Studio423.clamp(p.getInt("background",0),3);studioFilled423=p.getBoolean("filled",false);studioHaptic423=p.getBoolean("haptic",true);studioMotion423=p.getBoolean("motion",true);
        BLUE=Studio423.accent(studioAccent423,darkMode);studioAmoled423="AMOLED".equals(studioTheme423());
        if(studioAmoled423){BG=Color.BLACK;surface=0xff141414;}
        else if(studioBackdrop423==1)BG=darkMode?0xff171b23:0xffedf3f8;
        else if(studioBackdrop423==2)BG=darkMode?0xff17181c:0xfff3f0eb;
    }
    private Bitmap studioPattern423;
    private void studioRoot423(View v){
        if(studioBackdrop423!=3||studioAmoled423){v.setBackgroundColor(BG);return;}
        if(studioPattern423==null){int side=Math.max(8,dp(24));studioPattern423=Bitmap.createBitmap(side,side,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(studioPattern423);c.drawColor(BG);Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setColor(Studio423.blend(BG,BLUE,darkMode?14:9));c.drawCircle(side/2f,side/2f,Math.max(1f,dp(1)),p);}
        android.graphics.drawable.BitmapDrawable pattern=new android.graphics.drawable.BitmapDrawable(getResources(),studioPattern423);pattern.setTileModeXY(Shader.TileMode.REPEAT,Shader.TileMode.REPEAT);v.setBackground(pattern);
    }
    private int studioPad423(int base){return Studio423.padding(studioDensity423,base);}
    private int studioText423(int size){return editing||size<=10?size:Studio423.font(studioFont423,size);}
    private int studioSecondary423(){return studioAccent423==0?MagicDesign.secondary(darkMode):Studio423.blend(surface,BLUE,darkMode?22:10);}
    private final Runnable studioClock423=new Runnable(){public void run(){
        if(isFinishing()||isDestroyed()||paused473)return;
        if("По расписанию".equals(studioTheme423())&&studioDark423(studioTheme423())!=darkMode&&cloudAllowed48&&localReady48&&hasWindowFocus()&&"Главная".equals(page)&&main421()&&!chatOpen411()&&voicePlayer412==null&&!(getCurrentFocus() instanceof EditText)){recreate();return;}
        if("По расписанию".equals(studioTheme423()))cloudHandler48.postDelayed(this,30000);
    }};

    private final int[] homeBlockIds433 = {1, 2, 5};
    private final String[] homeBlocks = {"Выручка", "Счётчики заказов", "Текущие заказы"};

    private LinearLayout root, content;
    private static final String NAV_TAG191="magicNavigation191";
    private SharedPreferences navPrefs191(){return getSharedPreferences("magic_navigation_191",MODE_PRIVATE);}
    private String navKey191(){return "order:"+uid48;}
    private List<String> navOrder191(){return MagicNavOrder.decode(navPrefs191().getString(navKey191(),""));}
    private List<String> tabs421(){return MagicNavOrder.pages(navOrder191());}
    private int navIndex191(String route){return tabs421().indexOf(navRoute186(route));}
    

    private final Set<String> expanded421=new HashSet<>();
    private FrameLayout body421;
    private View top421;
    private float downX421,downY421;
    private boolean tracking421,vertical421, capturedSwipe197;
    private int direction421;
    // 4.7 Magic Motion: animate only actual screen changes, not data refreshes.
    private String motionKey47="", motionTab47="";
    private boolean motionBack47;
    private boolean motionEnabled47(){return studioMotion423&&android.animation.ValueAnimator.areAnimatorsEnabled();}
    // 4.19.6: apply one-shot layout work before the first visible frame, never on a detached view.
    private void beforeFrame196(View view, java.util.function.BooleanSupplier work){
        if(view==null)return;
        final android.view.ViewTreeObserver observer=view.getViewTreeObserver();
        observer.addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener(){
            @Override public boolean onPreDraw(){
                android.view.ViewTreeObserver current=view.getViewTreeObserver();
                if(current.isAlive())current.removeOnPreDrawListener(this);
                if(observer!=current&&observer.isAlive())observer.removeOnPreDrawListener(this);
                return !view.isAttachedToWindow()||work.getAsBoolean();
            }
        });
    }
    private void restoreScroll196(ScrollView view,int y){
        if(view==null)return;
        beforeFrame196(view,()->{view.scrollTo(0,y);return true;});
    }
    private void restoreList196(ListView view,int position,int top){
        if(view==null)return;
        beforeFrame196(view,()->{
            if(view.getCount()==0)return true;
            int p=Math.max(0,Math.min(position,view.getCount()-1));
            View first=view.getChildAt(0);
            if(first!=null&&view.getFirstVisiblePosition()==p&&first.getTop()==top)return true;
            view.setSelectionFromTop(p,top);
            // Selection requests another layout; do not expose the intermediate position.
            view.requestLayout();return false;
        });
    }
    // Magic Motion: opaque directional slide, with stationary bottom navigation.
    private void tabMotion190(int direction,View... targets){
        if(direction==0||suppressMotion471||!motionEnabled47())return;
        for(View target:targets){
            if(target==null)continue;
            target.animate().cancel();target.setTranslationX(dp(20)*direction);target.setTranslationY(0);
            target.setScaleX(1f);target.setScaleY(1f);target.setAlpha(1f);
            beforeFrame196(target,()->{target.animate().translationX(0).setDuration(190)
                .setInterpolator(new android.view.animation.DecelerateInterpolator(1.7f)).start();return true;});
        }
    }
    private void mainMotion190(int direction){if(root!=null&&root.getChildCount()>=2)tabMotion190(direction,root.getChildAt(0),root.getChildAt(1));}
    private void enterMotion47(String key, View... targets){
        String previous=motionKey47, previousTab=motionTab47;
        boolean back=motionBack47; int swipe=direction421;
        motionKey47=key; motionTab47=page; motionBack47=false; direction421=0;
        if(preparing473||suppressMotion471||previous.isEmpty()||previous.equals(key)||!motionEnabled47())return;
        boolean tabs=!previousTab.equals(page)&&previous.startsWith("main|")&&key.startsWith("main|");
        if(tabs&&swipe!=0){tabMotion190(swipe,targets);return;}
        boolean returning=back||previous.startsWith("editor|");
        for(View target:targets){
            target.animate().cancel();
            target.setScaleX(1f);target.setScaleY(1f);target.setAlpha(1f);
            target.setTranslationX(tabs?dp(5)*swipe:dp(returning?-7:7));
            target.setTranslationY(0);
            beforeFrame196(target,()->{target.animate().translationX(0).translationY(0)
                .setDuration(tabs?110:returning?130:150)
                .setInterpolator(new android.view.animation.DecelerateInterpolator(1.5f)).start();return true;});
        }
    }
    private String screenMotion47(){return detailOrder451>=0?"order|"+detailOrder451:(main421()?"main|":"sub|")+viewKey4();}
    private void feedback47(View v){
        v.setForeground(new android.graphics.drawable.RippleDrawable(
            android.content.res.ColorStateList.valueOf(darkMode?0x33ffffff:0x220075cc),null,shape(Color.WHITE,12)));
    }
    private void dialogMotion47(Dialog d){
        Window w=d.getWindow();if(w!=null)w.setWindowAnimations(motionEnabled47()?android.R.style.Animation_Dialog:0);
    }
    private boolean main421(){return detailOrder451<0&&!editing&&!warrantyScreen&&selectedClient.isEmpty()&&settings39.isEmpty()&&!expenseScreen42;}
    private boolean swipe421(){return MagicGesture194.supports(navRoute186(page))&&voiceTarget43==null&&main421()&&!selecting401()&&!selectingClients411()&&!(getCurrentFocus() instanceof EditText);}
    private boolean gestureAccess194(){return cloudAllowed48&&localReady48&&!blocked36&&!editing&&(cloudOwner48||elapsed493()<leaseDeadline493);}
    private String gestureTarget194(String origin,int step){return MagicGesture194.target(navOrder191(),origin,step);}
    private boolean gestureControl194(View tree,MotionEvent e){
        if(tree==null)return false;int[] xy=new int[2];tree.getRootView().getLocationOnScreen(xy);
        View hit=copyHit499(tree,e.getRawX()-xy[0],e.getRawY()-xy[1]);
        while(hit!=null){if(hit instanceof EditText||hit instanceof SeekBar||hit instanceof HorizontalScrollView||hit instanceof Spinner)return true;
            android.view.ViewParent parent=hit.getParent();hit=parent instanceof View?(View)parent:null;}
        return false;
    }
    private void commitGesture194(String origin,String target,boolean fromChat){
        if(!gestureAccess194()||target==null)return;
        if(fromChat){if(!"Чаты".equals(origin)||!chatOpen411()||!chatRoom411.isEmpty()||"Настройки".equals(target))return;studioHaptics4231.pulse(getWindow().getDecorView(),StudioHaptics4231.TAP);switchFromChats190(target);return;}
        if(!origin.equals(navRoute186(page))||!swipe421())return;
        studioHaptics4231.pulse(getWindow().getDecorView(),StudioHaptics4231.TAP);
        if("Настройки".equals(target)){if("Главная".equals(origin))settingsFrom187(false);return;}
        if("Настройки".equals(origin)&&"Главная".equals(target)){
            Nav466 prior=history466.peekLast();
            if(prior!=null&&"Главная".equals(prior.tab)&&prior.orderId<0&&!prior.chatListOrigin&&!prior.warranty&&prior.settings.isEmpty()){pop466();return;}
            // A profile tap may have opened Settings from another tab. A left swipe is Home, not Back.
            switch421("Главная",false);
            Nav466 last=history466.peekLast();if("Главная".equals(page)&&last!=null&&"Настройки".equals(last.tab)&&last.settings.isEmpty())history466.removeLast();
            return;
        }
        switch421(target,false);
    }
    private boolean workPage186(String route){return "Заказы".equals(route)||"Клиенты".equals(route);}
    private String navRoute186(String route){return workPage186(route)?"Работа":route;}
    private String workTarget186(){return can48("clientsView")&&"Клиенты".equals(prefs().getString("workTab186","Заказы"))?"Клиенты":"Заказы";}
    private void rememberWork186(){if(workPage186(page)&&(!"Клиенты".equals(page)||can48("clientsView"))&&!page.equals(prefs().getString("workTab186","Заказы")))prefs().edit().putString("workTab186",page).apply();}
    private void switch421(String tab,boolean animate){
        if(!cloudAllowed48||blocked36||editing)return;
        if("Чаты".equals(tab)){
            int from=navIndex191(page);
            boolean transition=main421()&&from>=0;
            hideKeyboard();openMessenger411();
            if(transition&&messenger411!=null&&chatRoom411.isEmpty()){
                ViewGroup frame=messenger411.findViewById(android.R.id.content);
                if(frame!=null&&frame.getChildCount()>0&&frame.getChildAt(0) instanceof LinearLayout){
                    LinearLayout shell=(LinearLayout)frame.getChildAt(0);
                    if(shell.getChildCount()>=4)tabMotion190(Integer.compare(navIndex191("Чаты"),from),shell.getChildAt(0),shell.getChildAt(1),shell.getChildAt(2));
                }
            }return;
        }
        if("Работа".equals(tab))tab=workTarget186();
        if(page.equals(tab)&&main421()){
            SwipePage473 prepared=takeHandoff195(tab);if(prepared!=null)attachPage499(prepared);return;
        }
        int from=navIndex191(page),to=navIndex191(tab);
        boolean fromMain=cacheable499();
        if(searchTask41!=null){handler41.removeCallbacks(searchTask41);searchTask41=null;}
        push466();
        if(fromMain)storePage499();else invalidate473();
        detailOrder451=-1;selected401.clear();settings39="";hideKeyboard();page=tab;expenseScreen42=false;selectedClient="";warrantyScreen=false;
        direction421=from>=0&&to>=0?Integer.compare(to,from):0;
        SwipePage473 target=takeHandoff195(tab);if(target==null)target=takePage499(tab);
        if(target!=null){int dir=direction421;attachPage499(target);mainMotion190(dir);return;}
        tabRender499=true;
        try{render();}finally{tabRender499=false;}
    }
    // 4.7.3: prepare neighboring live views before a gesture; never render on MOVE.
    private boolean dragging471, settling471, suppressMotion471, preparing473;
    private boolean commit472, paused473, pending473;
    private int step471,width471,attemptedSwipe192;
    private float offset471;
    private MotionPreview192 overlay471;
    private String swipeTarget192="",swipeAccount192="",swipeOrder192="",swipeOrigin192="";
    private boolean swipeFromChat192;
    private Dialog swipeDialog192;
    private android.animation.ValueAnimator settle471;
    private final Map<String,SwipePage473> ready473=new LinkedHashMap<>();
    private boolean tabRender499;
    private SwipePage473 preparedPage195,handoffPage195;
    private ChatPage195 preparedChat195,handoffChat195;
    private SwipePage473 takeHandoff195(String tab){
        SwipePage473 p=handoffPage195;
        if(!suppressMotion471||p==null||undoOrder!=null||!main421()||!p.tab.equals(tab)||!p.key.equals(viewKey4())||p.stamp==null||!p.stamp.valid(tab)||p.r.getParent()!=null)return null;
        handoffPage195=null;ready473.remove(tab);return p;
    }
    private final class ChatPage195 {
        final LinearLayout shell;
        final List<Object> stamp=chatListStamp195();
        ChatPage195(LinearLayout v){shell=v;}
        boolean valid(){return gestureAccess194()&&stamp.equals(chatListStamp195())&&shell.getParent()==null;}
    }
    private PageStamp499 renderedStamp499;
    // Capture only state relevant to the main screens; never reuse after a data or access change.
    private class PageStamp499 {
        final String navOrder=MagicNavOrder.encode(navOrder191());
        final String account=uid48,scope=scopedPrefs48,day=formatDate(new Date(),"yyyy-MM-dd"),zone=TimeZone.getDefault().getID();
        final boolean owner=cloudOwner48,dark=darkMode;
        final String savedOrders=prefs().getString("orders",""),savedExpenses=prefs().getString("expenses",""),ledger=prefs().getString(TF2,"{}"),deleted=prefs().getString("deletedClients411","{}");
        final JSONArray orderRef=orders,expenseRef=expenses;
        final Map<String,Boolean> rights=new HashMap<>(cloudRights48);
        final String search=searchQuery,client=clientSearch,f=filter,sort=sort34,worker=workerFilter495,per=period;
        final int clientSort=clientSort44(),financeScope=tfScope,financeSection=financeSection173,financeMonth=financeMonth173;
        final String financeMaster=financeMaster173;
        final long start=customStart,end=customEnd,created=android.os.SystemClock.elapsedRealtime();
        final int balanceVersion=balanceVersion499;
        boolean valid(String tab){
            if(!cloudAllowed48||blocked36||(!cloudOwner48&&elapsed493()>=leaseDeadline493)||!account.equals(uid48)||!scope.equals(scopedPrefs48)||owner!=cloudOwner48||dark!=darkMode||orderRef!=orders||expenseRef!=expenses||balanceVersion!=balanceVersion499||!rights.equals(cloudRights48)||android.os.SystemClock.elapsedRealtime()-created>60000L||!day.equals(formatDate(new Date(),"yyyy-MM-dd"))||!zone.equals(TimeZone.getDefault().getID()))return false;
            if(!navOrder.equals(MagicNavOrder.encode(navOrder191())))return false;
            if(!savedOrders.equals(prefs().getString("orders",""))||!savedExpenses.equals(prefs().getString("expenses",""))||!ledger.equals(prefs().getString(TF2,"{}"))||!deleted.equals(prefs().getString("deletedClients411","{}")))return false;
            if(tab.equals("Заказы"))return search.equals(searchQuery)&&f.equals(filter)&&sort.equals(sort34)&&worker.equals(workerFilter495);
            if(tab.equals("Клиенты"))return client.equals(clientSearch)&&clientSort==clientSort44();
            if(tab.equals("Финансы"))return per.equals(period)&&start==customStart&&end==customEnd&&financeScope==tfScope&&financeSection==financeSection173&&financeMonth==financeMonth173&&financeMaster.equals(financeMaster173);
            return true;
        }
    }
    private int balanceVersion499;
    private boolean cacheable499(){return cloudAllowed48&&!blocked36&&main421()&&!selecting401()&&!selectingClients411()&&undoOrder==null&&searchTask41==null&&root!=null&&root.isAttachedToWindow()&&renderedKey4.equals(viewKey4())&&renderedStamp499!=null&&renderedStamp499.valid(page);}
    private void storePage499(){
        if(!cacheable499())return;
        ready473.put(page,new SwipePage473());
        while(ready473.size()>3)ready473.remove(ready473.keySet().iterator().next());
    }
    private SwipePage473 takePage499(String tab){
        SwipePage473 v=ready473.remove(tab);
        return v!=null&&v.stamp!=null&&v.stamp.valid(tab)&&v.r.getParent()==null?v:null;
    }
    private void attachPage499(SwipePage473 target){
        target.activate();rememberWork186();
        final int y=mainScroll==null?0:mainScroll.getScrollY();
        final int position=list41==null?0:list41.getFirstVisiblePosition();
        final View first=list41==null?null:list41.getChildAt(0);
        final int top=first==null?0:first.getTop();
        setContentView(root);
        syncMini4212();
        if(list41!=null&&first!=null)restoreList196(list41,position,top);
        else if(mainScroll!=null)restoreScroll196(mainScroll,y);
        motionKey47=screenMotion47();motionTab47=page;motionBack47=false;direction421=0;
        beforeFrame196(root,()->{if(root==target.r){updateTop421();chatBadge411();}return true;});
    }
    private final android.os.Handler warmHandler473=new android.os.Handler(android.os.Looper.getMainLooper());
    private class SwipePage473 {
        final String tab=page,key=renderedKey4,day=recentDay392;
        final PageStamp499 stamp=renderedStamp499;
        final LinearLayout r=root,c=content,recent=recentHome392;
        final FrameLayout body=body421;
        final View top=top421;
        final ScrollView scroll=mainScroll;
        final ListView list=list41;
        final TextView amount=dailyAmount,profit=dailyProfit444,date=dailyDate,homeDate=homeDate393,average=dailyAverage476;
        final LinkedHashMap<String,ArrayList<Integer>> groups=groups4;
        final Set<Long> ordersVisible=new LinkedHashSet<>(visible401);
        final Set<String> clientsVisible=new LinkedHashSet<>(visibleClients411);
        void activate(){
            page=tab;renderedKey4=key;renderedStamp499=stamp;recentDay392=day;root=r;content=c;recentHome392=recent;
            body421=body;top421=top;mainScroll=scroll;list41=list;
            dailyAmount=amount;dailyProfit444=profit;dailyDate=date;homeDate393=homeDate;dailyAverage476=average;groups4=groups;
            visible401.clear();visible401.addAll(ordersVisible);visibleClients411.clear();visibleClients411.addAll(clientsVisible);
        }
    }
    private void invalidate473(){cancelSwipe192();ready473.clear();renderedStamp499=null;warmHandler473.removeCallbacks(warm473);}
    // No speculative view construction on the UI thread after taps.
    private void schedule473(){ }
    private final Runnable warm473=()->{};
    // Magic Motion 4.19.2: actual screen previews, independent of the detached page cache.
    // Prepare once, then promote the exact detached tree on a valid commit. No cloud listeners while detached.
    private Bitmap previewMain192(String route,int w,int full,int visibleHeight){
        String tab="Работа".equals(route)?workTarget186():route;
        SwipePage473 cached=ready473.get(tab);
        if(undoOrder==null&&searchTask41==null&&cached!=null&&cached.stamp!=null&&cached.stamp.valid(tab)&&cached.r.getParent()==null&&cached.r.getWidth()==w&&cached.r.getHeight()==full){
            preparedPage195=cached;previewAvatars192(cached.r);return snapshot192(cached.r,w,visibleHeight);
        }
        SwipePage473 original=new SwipePage473();
        String client=selectedClient,settings=settings39;boolean warranty=warrantyScreen,expense=expenseScreen42;
        int order=detailOrder451,financeSection=financeSection173;boolean oldPreparing=preparing473;
        Set<Long> selected=new LinkedHashSet<>(selected401);Set<String> clientsSelected=new LinkedHashSet<>(selectedClients411);
        try{
            preparing473=true;page="Работа".equals(route)?workTarget186():route;
            selectedClient="";settings39="";warrantyScreen=false;expenseScreen42=false;detailOrder451=-1;
            selected401.clear();selectedClients411.clear();list41=null;groups4=null;recentHome392=null;dailyAmount=null;dailyProfit444=null;dailyDate=null;homeDate393=null;dailyAverage476=null;top421=null;
            renderedKey4=viewKey4();root=vertical();studioRoot423(root);
            LinearLayout header=vertical();header.setPadding(dp(14),dp(6),dp(14),dp(6));
            if("Главная".equals(page)){
                header.addView(profileHeader186("Мастер PRO",cloudOwner48?"Владелец":"Мастер",false));
                String month=new SimpleDateFormat("LLLL yyyy",new Locale("ru","RU")).format(new Date());
                header.addView(text(month.substring(0,1).toUpperCase(new Locale("ru","RU"))+month.substring(1),24,true),new LinearLayout.LayoutParams(-1,-2));
                homeDate393=muted(homeDateText393(),12);header.addView(homeDate393,new LinearLayout.LayoutParams(-1,dp(28)));
            }else if(workPage186(page)){header.addView(profileHeader186("Работа",null,false));header.addView(workSelector186());}
            else if("Настройки".equals(page)){LinearLayout r=horizontal();r.setGravity(Gravity.CENTER_VERTICAL);r.addView(chatTool415(4,"Назад",()->onBackPressed()),new LinearLayout.LayoutParams(dp(44),dp(44)));r.addView(text(page,24,true),new LinearLayout.LayoutParams(0,-2,1));header.addView(r);}
            else header.addView(profileHeader186(page,null,false));
            root.addView(header);
            mainScroll=new ScrollView(this);mainScroll.setFillViewport(true);content=vertical();content.setPadding(dp(12),0,dp(12),dp(12));mainScroll.addView(content);
            body421=new FrameLayout(this);body421.addView(mainScroll,new FrameLayout.LayoutParams(-1,-1));root.addView(body421,new LinearLayout.LayoutParams(-1,0,1));
            switch(page){
                case "Заказы":orderList();break;
                case "Клиенты":if(can48("clientsView"))clients();else empty(content,"Просмотр клиентов закрыт владельцем лицензии.");break;
                case "Финансы":if(cloudOwner48&&can48("financeView")||!cloudOwner48&&(tfRight496("tfEarn496")||tfRight496("tfViewPrice496")||tfRight496("tfViewCost496")))finance();else empty(content,"Раздел «Финансы» недоступен для этой лицензии.");break;
                case "Настройки":settings();break;
                default:dashboard();break;
            }
            installTop421(body421);addNavigation();layoutPreview192(root,w,full);
            int[] pos=positions41.get(renderedKey4);
            if(list41!=null&&pos!=null&&list41.getCount()>0){list41.setSelectionFromTop(Math.max(0,Math.min(pos[0],list41.getCount()-1)),pos[1]);layoutPreview192(root,w,full);}
            else if(mainScroll!=null)mainScroll.scrollTo(0,scroll4.getOrDefault(renderedKey4,0));
            updateTop421();if(top421!=null){top421.animate().cancel();top421.setAlpha(1f);}
            layoutPreview192(root,w,full);previewAvatars192(root);
            renderedStamp499=new PageStamp499();preparedPage195=new SwipePage473();
            return snapshot192(root,w,visibleHeight);
        }finally{
            original.activate();selectedClient=client;settings39=settings;warrantyScreen=warranty;expenseScreen42=expense;detailOrder451=order;financeSection173=financeSection;
            selected401.clear();selected401.addAll(selected);selectedClients411.clear();selectedClients411.addAll(clientsSelected);preparing473=oldPreparing;
        }
    }
    private void layoutPreview192(View v,int w,int h){v.measure(View.MeasureSpec.makeMeasureSpec(w,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(h,View.MeasureSpec.EXACTLY));v.layout(0,0,w,h);}
    private void previewAvatars192(View v){
        if(v instanceof AvatarImage187){AvatarImage187 a=(AvatarImage187)v;AvatarWatch187 watch=avatarWatches187.get(a.key);if(avatarAccess187(a.account))a.photo(watch!=null?watch.photo:avatarCached195(a.account,a.key));}
        if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++)previewAvatars192(g.getChildAt(i));}
    }
    private Bitmap snapshot192(View v,int w,int h){
        float ratio=Math.min(1f,Math.min(1080f/w,(float)Math.sqrt(2700000.0/(w*(double)h))));
        Bitmap bitmap=Bitmap.createBitmap(Math.max(1,Math.round(w*ratio)),Math.max(1,Math.round(h*ratio)),Bitmap.Config.ARGB_8888);
        Canvas c=new Canvas(bitmap);c.drawColor(BG);c.scale(bitmap.getWidth()/(float)w,bitmap.getHeight()/(float)h);v.draw(c);return bitmap;
    }
    private final class MotionPreview192 extends View{
        final Bitmap from,to;final int direction;float offset;final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);final RectF frame=new RectF();
        MotionPreview192(Bitmap a,Bitmap b,int d){super(MainActivity.this);from=a;to=b;direction=d;setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);}
        @Override protected void onDraw(Canvas c){
            c.drawColor(BG);float w=getWidth(),h=getHeight();
            // Full size, opaque, same geometry from first frame to last. No scale snap.
            frame.set(offset,0,offset+w,h);c.drawBitmap(from,null,frame,paint);
            float x=offset+direction*w;frame.set(x,0,x+w,h);c.drawBitmap(to,null,frame,paint);
        }
    }
    
    private boolean beginSwipe192(int step,MotionEvent e,boolean fromChat,Dialog dlg,LinearLayout source){
        String origin=fromChat?"Чаты":navRoute186(page),route=gestureTarget194(origin,step);
        if(undoOrder!=null||route==null||source==null||!source.isAttachedToWindow()||!cloudAllowed48||blocked36||editing||!localReady48||(!cloudOwner48&&elapsed493()>=leaseDeadline493))return false;
        View nav=source.findViewWithTag(NAV_TAG191);if(nav==null||nav.getParent()!=source)return false;
        int w=source.getWidth(),h=nav.getTop(),full=source.getHeight();if(w<=0||h<=0||full<=h)return false;
        if(!(source.getParent() instanceof FrameLayout))return false;
        ViewGroup decor=(ViewGroup)source.getParent();
        Bitmap old=null,next=null;preparedPage195=null;preparedChat195=null;
        if(!fromChat){rememberList41();rememberScroll4();}
        try{
            for(int i=0;i<source.getChildCount()-1;i++){View v=source.getChildAt(i);v.animate().cancel();v.setAlpha(1f);v.setTranslationX(0);v.setTranslationY(0);v.setScaleX(1f);v.setScaleY(1f);}
            old=snapshot192(source,w,h);
            if("Чаты".equals(route)){LinearLayout preview=buildChatList192(true);layoutPreview192(preview,w,full);previewAvatars192(preview);preparedChat195=new ChatPage195(preview);next=snapshot192(preview,w,h);}
            else next=previewMain192(route,w,full,h);
            MotionPreview192 overlay=new MotionPreview192(old,next,step);int[] r=new int[2],d=new int[2];source.getLocationOnScreen(r);decor.getLocationOnScreen(d);
            FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(w,h);lp.leftMargin=r[0]-d[0];lp.topMargin=r[1]-d[1];decor.addView(overlay,lp);
            overlay471=overlay;step471=step;width471=w;swipeTarget192=route;swipeOrigin192=origin;swipeFromChat192=fromChat;swipeDialog192=dlg;swipeAccount192=uid48;swipeOrder192=MagicNavOrder.encode(navOrder191());
            dragging471=true;offset471=0;
            return true;
        }catch(RuntimeException|OutOfMemoryError ex){preparedPage195=null;preparedChat195=null;if(old!=null)old.recycle();if(next!=null)next.recycle();android.util.Log.w("MagicMotion","Preview unavailable",ex);return false;}
    }
    private void moveSwipe471(float dx){
        offset471=MagicSwipe192.offset(dx,step471,width471);
        if(overlay471!=null){overlay471.offset=offset471;overlay471.invalidate();}
    }
    private void finishSwipe471(boolean commit){
        if(!dragging471)return;dragging471=false;settling471=true;commit472=commit;
        float end=commit?-step471*width471:0;
        if(!motionEnabled47()){completeSwipe471(commit);return;}
        settle471=android.animation.ValueAnimator.ofFloat(offset471,end);
        settle471.setDuration(MagicSwipe192.duration(offset471,end,width471));settle471.setInterpolator(new android.view.animation.DecelerateInterpolator(1.5f));
        settle471.addUpdateListener(v->moveSwipe471((Float)v.getAnimatedValue()));
        settle471.addListener(new android.animation.AnimatorListenerAdapter(){@Override public void onAnimationEnd(android.animation.Animator a){completeSwipe471(commit);}});settle471.start();
    }
    private void cancelSwipe192(){
        if(!dragging471&&!settling471&&overlay471==null)return;
        dragging471=false;settling471=false;tracking421=false;commit472=false;
        if(settle471!=null){settle471.removeAllListeners();settle471.removeAllUpdateListeners();settle471.cancel();settle471=null;}
        removePreview192();
    }
    private void removePreview192(){
        MotionPreview192 v=overlay471;overlay471=null;if(v!=null&&v.getParent() instanceof ViewGroup)((ViewGroup)v.getParent()).removeView(v);
        // Do not recycle a bitmap potentially still referenced by the hardware renderer; GC releases both.
        swipeTarget192="";swipeDialog192=null;preparedPage195=null;preparedChat195=null;
    }
    private void completeSwipe471(boolean commit){
        if(!settling471)return;settling471=false;settle471=null;
        String target=swipeTarget192,origin=swipeOrigin192;boolean fromChat=swipeFromChat192;
        boolean valid=cloudAllowed48&&!blocked36&&localReady48&&(cloudOwner48||elapsed493()<leaseDeadline493)&&swipeAccount192.equals(uid48)&&swipeOrder192.equals(MagicNavOrder.encode(navOrder191()))&&(fromChat?messenger411==swipeDialog192&&chatOpen411()&&chatRoom411.isEmpty():swipeOrigin192.equals(navRoute186(page))&&swipe421());
        valid=valid&&target.equals(gestureTarget194(origin,step471));
        SwipePage473 incoming=preparedPage195;ChatPage195 chat=preparedChat195;
        removePreview192();
        if(commit&&valid&&!target.isEmpty()){
            boolean old=suppressMotion471;suppressMotion471=true;handoffPage195=incoming;handoffChat195=chat;
            try{commitGesture194(origin,target,fromChat);}finally{handoffPage195=null;handoffChat195=null;suppressMotion471=old;}
        }
        schedule473();
    }
    // Magic Order Control: copy visible informational values without intercepting navigation.
    private View copyTarget499;
    private float copyX499,copyY499;
    private long copyTime499;
    private View copyHit499(View v,float x,float y){
        if(v==null||!v.isShown()||v.getAlpha()<=0f)return null;
        Rect r=new Rect();if(!v.getGlobalVisibleRect(r)||!r.contains((int)x,(int)y))return null;
        if(v instanceof Spinner)return v;
        if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=g.getChildCount()-1;i>=0;i--){View child=copyHit499(g.getChildAt(i),x,y);if(child!=null)return child;}}
        return v;
    }
    private boolean copyFallback499(View v){
        if(v instanceof Spinner||v instanceof EditText)return !v.isEnabled();
        return v instanceof TextView&&!(v instanceof Button)&&!(v instanceof InfoText499)&&!((TextView)v).isTextSelectable();
    }
    private boolean copyAllowed499(View v){
        if(v==null||!v.isAttachedToWindow()||!v.isShown())return false;
        if(v.isEnabled()&&(v.isClickable()||v.isLongClickable()))return false;
        for(android.view.ViewParent p=v.getParent();p instanceof View;p=p.getParent()){
            View a=(View)p;if(a.isEnabled()&&(a.isClickable()||a.isLongClickable()))return false;
        }
        return true;
    }
    private boolean copyValue499(CharSequence value){
        if(value==null||value.toString().trim().isEmpty())return false;
        android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        if(cm==null)return false;
        cm.setPrimaryClip(ClipData.newPlainText("Мастер PRO",value.toString()));toast("Скопировано");return true;
    }
    private void copyObserve499(MotionEvent e){
        int a=e.getActionMasked();
        if(a==MotionEvent.ACTION_DOWN){copyX499=e.getRawX();copyY499=e.getRawY();copyTime499=e.getEventTime();View decor=getWindow().getDecorView();int[] xy=new int[2];decor.getRootView().getLocationOnScreen(xy);View hit=copyHit499(decor,copyX499-xy[0],copyY499-xy[1]);copyTarget499=copyFallback499(hit)?hit:null;}
        else if(a==MotionEvent.ACTION_CANCEL||a==MotionEvent.ACTION_POINTER_DOWN||Math.abs(e.getRawX()-copyX499)>dp(8)||Math.abs(e.getRawY()-copyY499)>dp(8))copyTarget499=null;
    }
    // Profile taps remain available everywhere; horizontal settings gestures are Home-only.
    private String gestureOrigin194="";
    private void settingsFrom187(boolean fromChat){if(fromChat)closeChatList186();captureChatList186=fromChat;try{switch421("Настройки",false);}finally{captureChatList186=false;}}
    @Override public boolean dispatchTouchEvent(MotionEvent e){
        return hapticDispatch4231(getWindow().getDecorView(),mainTap4231,e,()->dispatchMainTouch4231(e));
    }
    private boolean dispatchMainTouch4231(MotionEvent e){
        copyObserve499(e);
        int action=e.getActionMasked();
        if(settling471){if(action!=MotionEvent.ACTION_DOWN)return true;if(settle471!=null)settle471.end();else completeSwipe471(commit472);}
        if(action==MotionEvent.ACTION_DOWN){pending473=true;warmHandler473.removeCallbacks(warm473);}
        if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL){pending473=false;schedule473();}
        if(dragging471){
            copyTarget499=null;
            if(action==MotionEvent.ACTION_MOVE)moveSwipe471(e.getX()-downX421);
            else if(action==MotionEvent.ACTION_UP){moveSwipe471(e.getX()-downX421);finishSwipe471(MagicSwipe192.commit(offset471,width471,dp(72)));}
            else if(action==MotionEvent.ACTION_CANCEL||action==MotionEvent.ACTION_POINTER_DOWN)finishSwipe471(false);
            return true;
        }
        if(action==MotionEvent.ACTION_DOWN){capturedSwipe197=false;attemptedSwipe192=0;gestureOrigin194=navRoute186(page);downX421=e.getX();downY421=e.getY();vertical421=false;tracking421=gestureAccess194()&&swipe421()&&body421!=null&&downX421>dp(24)&&downX421<getResources().getDisplayMetrics().widthPixels-dp(24)&&!gestureControl194(root,e);if(tracking421){int[] loc=new int[2];body421.getLocationInWindow(loc);tracking421=downY421<loc[1]+body421.getHeight();}}
        else if(action==MotionEvent.ACTION_POINTER_DOWN||action==MotionEvent.ACTION_CANCEL){tracking421=false;gestureOrigin194="";if(capturedSwipe197){capturedSwipe197=false;return true;}}
        else if(tracking421&&action==MotionEvent.ACTION_MOVE){
            float dx=e.getX()-downX421,dy=e.getY()-downY421;
            if(!capturedSwipe197&&Math.abs(dy)>dp(12)&&Math.abs(dy)>Math.abs(dx))vertical421=true;
            if(!vertical421&&Math.abs(dx)>dp(12)&&Math.abs(dx)>1.8f*Math.abs(dy)&&gestureAccess194()&&swipe421()&&gestureOrigin194.equals(navRoute186(page))){
                int step=dx<0?1:-1;
                if(gestureTarget194(gestureOrigin194,step)!=null&&!capturedSwipe197){capturedSwipe197=true;copyTarget499=null;MotionEvent cancel=MotionEvent.obtain(e);cancel.setAction(MotionEvent.ACTION_CANCEL);super.dispatchTouchEvent(cancel);cancel.recycle();return true;}
            }
        }else if(action==MotionEvent.ACTION_UP&&tracking421){
            tracking421=false;float dx=e.getX()-downX421,dy=e.getY()-downY421;
            if(!vertical421&&Math.abs(dx)>dp(72)&&Math.abs(dx)>1.8f*Math.abs(dy)&&gestureAccess194()&&swipe421()&&gestureOrigin194.equals(navRoute186(page))){
                String next=gestureTarget194(gestureOrigin194,dx<0?1:-1);
                if(next!=null){copyTarget499=null;if(!capturedSwipe197){MotionEvent cancel=MotionEvent.obtain(e);cancel.setAction(MotionEvent.ACTION_CANCEL);super.dispatchTouchEvent(cancel);cancel.recycle();}capturedSwipe197=false;commitGesture194(gestureOrigin194,next,false);return true;}
            }
        }
        if(capturedSwipe197){if(action==MotionEvent.ACTION_UP)capturedSwipe197=false;return true;}
        View candidate=copyTarget499;
        boolean tap=action==MotionEvent.ACTION_UP&&candidate!=null&&e.getEventTime()-copyTime499<android.view.ViewConfiguration.getLongPressTimeout()&&copyAllowed499(candidate);
        if(action==MotionEvent.ACTION_UP)copyTarget499=null;
        boolean handled=super.dispatchTouchEvent(e);
        if(tap&&copyAllowed499(candidate)){
            CharSequence value=candidate instanceof Spinner?String.valueOf(((Spinner)candidate).getSelectedItem()):((TextView)candidate).getText();
            if(copyValue499(value))return true;
        }
        return handled;
    }
    private void updateTop421(){
        if(top421==null)return;
        boolean show=false;
        if(main421()&&!selecting401()&&!selectingClients411()){
            if(list41!=null){View first=list41.getChildAt(0);show=list41.getFirstVisiblePosition()>1||(first!=null&&-first.getTop()>dp(320));}
            else if(mainScroll!=null)show=mainScroll.getScrollY()>dp(320);
        }
        if(show&&top421.getVisibility()!=View.VISIBLE){top421.setVisibility(View.VISIBLE);if(preparing473||suppressMotion471||!motionEnabled47())top421.setAlpha(1f);else{top421.setAlpha(0);top421.animate().alpha(1).setDuration(140).start();}}
        else if(!show&&top421.getVisibility()==View.VISIBLE){top421.animate().cancel();top421.setVisibility(View.GONE);}
    }
    private void installTop421(FrameLayout host){
        top421=null;if(!main421()||selecting401()||selectingClients411())return;
        View arrow=new View(this){final Paint pen=new Paint(3);@Override protected void onDraw(Canvas c){pen.setColor(Color.WHITE);pen.setStrokeWidth(dp(3));pen.setStrokeCap(Paint.Cap.ROUND);float x=getWidth()/2f,y=getHeight()/2f;c.drawLine(x-dp(9),y+dp(4),x,y-dp(5),pen);c.drawLine(x,y-dp(5),x+dp(9),y+dp(4),pen);}};
        GradientDrawable circle=new GradientDrawable();circle.setShape(GradientDrawable.OVAL);circle.setColor(BLUE);arrow.setBackground(circle);arrow.setElevation(dp(5));arrow.setContentDescription("Наверх");arrow.setFocusable(true);arrow.setVisibility(View.GONE);
        FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(dp(48),dp(48),Gravity.BOTTOM|Gravity.RIGHT);lp.setMargins(dp(16),0,dp(16),dp(page.equals("Главная")?84:16));host.addView(arrow,lp);top421=arrow;
        arrow.setOnClickListener(v->{if(list41!=null){list41.smoothScrollToPosition(0);}else if(mainScroll!=null)mainScroll.smoothScrollTo(0,0);});
        if(list41!=null)list41.setOnScrollListener(new AbsListView.OnScrollListener(){public void onScrollStateChanged(AbsListView v,int state){updateTop421();}public void onScroll(AbsListView v,int first,int count,int total){updateTop421();}});
        else if(mainScroll!=null)mainScroll.setOnScrollChangeListener((v,x,y,ox,oy)->updateTop421());
        host.post(()->{if(body421==host)updateTop421();});
    }
    private ScrollView mainScroll;
    private final Map<String,Integer> scroll4 = new HashMap<>();
    private final Set<String> collapsed4 = new HashSet<>();
    private String renderedKey4 = "";
    private String viewKey4(){return page+"|"+(page.equals("Клиенты")?selectedClient:"")+"|"+warrantyScreen+"|"+(page.equals("Настройки")?settings39:"")+(page.equals("Финансы")&&expenseScreen42?(detail443?"|detail443":"|expenses42"):"");}
    private void rememberScroll4(){if(!editing && mainScroll!=null && !renderedKey4.isEmpty())scroll4.put(renderedKey4,mainScroll.getScrollY());}
    private String search4(String value){return MagicSearch.normalize(value);}
    private String prettyPhone4(String value){String raw=value.trim(); if(!raw.matches("[+0-9() .-]+"))return raw; String n=normalizePhone(raw); if(n.length()==10 && !raw.startsWith("+"))n="7"+n; if(n.length()==11 && n.startsWith("7"))return "+7 ("+n.substring(1,4)+") "+n.substring(4,7)+"-"+n.substring(7,9)+"-"+n.substring(9);return raw;}
    
    private String prettyPhones4(String value){ArrayList<String> out=new ArrayList<>();for(String n:phoneNumbers(value))out.add(prettyPhone4(n));return android.text.TextUtils.join("; ",out);}
    private AlertDialog.Builder dialog4(){return new AlertDialog.Builder(this,darkMode?R.style.MagicAlertDark:R.style.MagicAlertLight){
        @Override public AlertDialog create(){AlertDialog d=super.create();hapticAlert4231(d);dialogMotion47(d);if(!cloudOwner48)teamDialogs493.add(d);return d;}
        @Override public AlertDialog show(){AlertDialog d=create();d.show();return d;}
    };}

    private final Set<Dialog> teamDialogs493=Collections.newSetFromMap(new WeakHashMap<Dialog,Boolean>());
    private void dismissTeamDialogs493(){for(Dialog d:new ArrayList<>(teamDialogs493))if(d!=null&&d.isShowing())d.dismiss();teamDialogs493.clear();}
    private final Set<Long> selected401=new LinkedHashSet<>();
    private final Set<Long> visible401=new LinkedHashSet<>();
    private boolean deleted401(JSONObject o){return o!=null&&o.optBoolean("deleted401",false);}
    private boolean selecting401(){return page.equals("Заказы")&&!warrantyScreen&&!selected401.isEmpty();}
    private void toggle401(JSONObject o){long id=o.optLong("id");if(!selected401.add(id))selected401.remove(id);hideKeyboard();render();}
    private void delete401(Set<Long> ids){
        if(!can48("ordersDelete")){toast("Удаление заказов запрещено владельцем");return;}
        final Set<Long> target=new LinkedHashSet<>(ids);
        dialog4().setTitle("Удалить выбранные заказы?").setMessage("Выбрано: "+target.size()+". Заказы исчезнут из рабочего списка и финансовых расчётов. Клиенты и история сохранятся.").setNegativeButton("Нет",null).setPositiveButton("Да",(d,w)->{
            ArrayList<Long> changed=new ArrayList<>();
            try{for(int i=0;i<orders.length();i++){JSONObject o=orders.optJSONObject(i);if(o!=null&&!deleted401(o)&&target.contains(o.optLong("id"))){o.put("deleted401",true);o.put("deletedAt401",System.currentTimeMillis());changed.add(o.optLong("id"));}}save();}catch(Exception e){return;}
            for(long id:changed){try{ReminderReceiver.cancel(this,id);}catch(Exception e){log36("cancel reminder",e);}}
            selected401.clear();hideKeyboard();render();toast("Удалено заказов: "+changed.size());
        }).show();
    }
    private void archived401(LinearLayout parent,JSONObject o){
        LinearLayout c=card(parent);c.setBackground(shape(darkMode?0xff303744:0xffe9ecf1,12));
        TextView title=muted("ЗАКАЗ "+orderNumber(o),14);title.setPaintFlags(title.getPaintFlags()|Paint.STRIKE_THRU_TEXT_FLAG);c.addView(title);
        c.addView(muted("Удалён · прежний статус: "+o.optString("status"),13));
        c.addView(muted(o.optString("date")+" · "+o.optString("device")+" · "+o.optString("problem"),14));
        c.addView(orderAmounts442(o));
        c.addView(secondary("Детали заказа",()->archiveDialog401(o)));
    }
    private void archiveDialog401(JSONObject o){
        LinearLayout panel=vertical();panel.setPadding(dp(16),dp(8),dp(16),dp(8));
        String[] keys={"name","phone","address","type","device","problem","date","status","notes","refusalReason","refusalComment"};
        String[] labels={"Клиент","Телефон","Адрес","Тип услуги","Устройство","Неисправность","Дата","Прежний статус","Работы","Причина отказа","Комментарий"};
        for(int i=0;i<keys.length;i++){String value=o.optString(keys[i]);if(!value.isEmpty())panel.addView(text(labels[i]+": "+value,14,false));}
        panel.addView(orderAmounts442(o));
        panel.addView(muted("Расходы: "+money(o.optDouble("expense",0)),14));
        panel.addView(muted("Удалён: "+formatDate(new Date(o.optLong("deletedAt401")),"dd.MM.yyyy HH:mm"),12));
        ScrollView sc=new ScrollView(this);sc.addView(panel);dialog4().setTitle(orderNumber(o)+" · Удалён").setView(sc).setPositiveButton("Закрыть",null).show();
    }
    private JSONObject deletedClients411=new JSONObject();
    private final Set<String> selectedClients411=new LinkedHashSet<>(), visibleClients411=new LinkedHashSet<>(), trashClients411=new LinkedHashSet<>();
    private boolean selectingClients411(){return page.equals("Клиенты")&&selectedClient.isEmpty()&&!selectedClients411.isEmpty();}
    private boolean clientDeleted411(String key){return deletedClients411.has(key);}
    private int clientCount411(boolean deleted){int n=0;for(String k:clientGroups().keySet())if(clientDeleted411(k)==deleted)n++;return n;}
    private void toggleClient411(String key,boolean trash){Set<String> set=trash?trashClients411:selectedClients411;if(!set.add(key))set.remove(key);hideKeyboard();render();}
    private void changeClients411(Collection<String> keys,boolean restore){
        if(!can48("ordersDelete")){toast("Удаление клиентов запрещено владельцем");return;}
        final Set<String> target=new LinkedHashSet<>(keys);if(target.isEmpty()||blocked36)return;
        dialog4().setTitle(restore?"Восстановить выбранных клиентов?":"Удалить выбранных клиентов?").setMessage("Клиентов: "+target.size()+". Заказы, история и финансы сохранятся.").setNegativeButton("Нет",null).setPositiveButton("Да",(d,w)->{
            JSONObject old=deletedClients411;int changed=0;
            try{JSONObject updated=new JSONObject(old.toString());for(String k:target){if(!clientGroups().containsKey(k))continue;if(restore&&updated.has(k)){updated.remove(k);changed++;}else if(!restore&&!updated.has(k)){updated.put(k,System.currentTimeMillis());changed++;}}if(changed==0)return;deletedClients411=updated;save();}
            catch(Exception e){deletedClients411=old;log36("client trash",e);if(!blocked36)toast("Не удалось сохранить изменения");return;}
            selectedClients411.clear();trashClients411.clear();render();toast((restore?"Восстановлено клиентов: ":"Удалено клиентов: ")+changed);
        }).show();
    }
    private boolean trashClientTab4172=false;
    private void trashPair4172(LinearLayout parent,Button left,Button right){
        LinearLayout row=horizontal();
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(44),1);lp.setMargins(0,dp(4),dp(4),0);
        LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(0,dp(44),1);rp.setMargins(dp(4),dp(4),0,0);
        row.addView(left,lp);row.addView(right,rp);parent.addView(row);
    }
    private Button trashDanger4172(String label,Runnable action){Button b=secondary(label,action);b.setTextColor(darkMode?0xffffa4a4:0xffb83b42);b.setBackground(shape(darkMode?0xff482e36:0xfffcebed,MagicDesign.BUTTON_RADIUS));return b;}
    private void smartTrash4172(){
        if(!cloudOwner48||!can48("ordersDelete")){content.addView(muted("Доступно только владельцу",14));return;}
        ArrayList<JSONObject> list=trashOrders403();ArrayList<String> clients=new ArrayList<>();
        for(String key:clientGroups().keySet())if(clientDeleted411(key))clients.add(key);
        clients.sort((a,b)->Long.compare(deletedClients411.optLong(b),deletedClients411.optLong(a)));
        trashPair4172(content,trashClientTab4172?secondary("Заказы ("+list.size()+")",()->{trashClientTab4172=false;render();}):button("Заказы ("+list.size()+")",()->{}),trashClientTab4172?button("Клиенты ("+clients.size()+")",()->{}):secondary("Клиенты ("+clients.size()+")",()->{trashClientTab4172=true;render();}));
        LinearLayout top=horizontal();top.addView(muted(trashClientTab4172?"Удалённые клиенты: "+clients.size():"Удалённые заказы: "+list.size(),13),new LinearLayout.LayoutParams(0,-2,1));
        if(!list.isEmpty()||!clients.isEmpty()){Button clear=trashDanger4172("Очистить корзину",()->confirmPurge4172(null,null,true));clear.setTextSize(12);top.addView(clear,new LinearLayout.LayoutParams(-2,dp(44)));}content.addView(top);
        ArrayList<java.util.function.Consumer<LinearLayout>> rows=new ArrayList<>();
        if(trashClientTab4172){for(String key:clients){ArrayList<Integer> ids=clientGroups().get(key);if(ids==null||ids.isEmpty())continue;JSONObject o=orders.optJSONObject(ids.get(0));if(o==null)continue;int count=ids.size();rows.add(parent->{LinearLayout c=card(parent);c.addView(text(o.optString("name"),17,true));c.addView(muted(prettyPhones4(o.optString("phone")),13));if(!o.optString("address").isEmpty())c.addView(muted(o.optString("address"),13));c.addView(muted("Заказов: "+count+" · Удалён: "+formatDate(new Date(deletedClients411.optLong(key)),"dd.MM.yyyy HH:mm"),12));trashPair4172(c,secondary("Восстановить",()->changeClients411(Collections.singleton(key),true)),trashDanger4172("Удалить",()->confirmPurge4172(null,key,false)));});}}
        else {for(JSONObject o:list){long id=o.optLong("id");rows.add(parent->{LinearLayout c=card(parent);LinearLayout row=horizontal();row.addView(text("Заказ "+orderNumber(o),16,true),new LinearLayout.LayoutParams(0,-2,1));row.addView(muted("Удалён",12));c.addView(row);String address=o.optString("address");if(address.isEmpty())address=o.optString("name");if(!address.isEmpty())c.addView(text(address,15,true));c.addView(muted(o.optString("device")+" · "+o.optString("problem"),13));c.addView(muted("Удалён: "+formatDate(new Date(o.optLong("deletedAt401")),"dd.MM.yyyy HH:mm"),12));c.addView(orderAmounts442(o));c.setOnClickListener(v->archiveDialog401(o));trashPair4172(c,secondary("Восстановить",()->restoreTrash403(Collections.singleton(id))),trashDanger4172("Удалить",()->confirmPurge4172(id,null,false)));});}}
        rows41(content,rows,"Корзина пуста");
    }
    private static final class TrashPlan4172{final Set<Long> orders=new LinkedHashSet<>();final Set<String> clients=new LinkedHashSet<>();int protectedClients;}
    private TrashPlan4172 planPurge4172(Long id,String client,boolean all){
        TrashPlan4172 plan=new TrashPlan4172();
        Map<String,ArrayList<Integer>> groups=clientGroups();
        if(all||client!=null){for(String key:groups.keySet()){if(!clientDeleted411(key)||(!all&&!key.equals(client)))continue;boolean protectedClient=false;Set<Long> linked=new LinkedHashSet<>();for(int index:groups.get(key)){JSONObject o=orders.optJSONObject(index);if(o==null)continue;if(!deleted401(o)){protectedClient=true;break;}linked.add(o.optLong("id"));}if(protectedClient){plan.protectedClients++;continue;}plan.clients.add(key);plan.orders.addAll(linked);}}
        if(all||id!=null){for(JSONObject o:trashOrders403())if(all||o.optLong("id")==id.longValue())plan.orders.add(o.optLong("id"));}
        return plan;
    }
    private boolean purgeReady4172(){return cloudOwner48&&can48("ordersDelete")&&!blocked36&&ownerSyncReady491&&baselineReady491&&!ownerSyncBusy491&&!ownerSyncConflict491&&!teamApplyBusy494&&!resolving435&&pendingCloud491.isEmpty()&&conflicts435.isEmpty()&&hasInternet48();}
    private void confirmPurge4172(Long id,String client,boolean all){
        if(!purgeReady4172()){toast("Дождитесь полной синхронизации с облаком");return;}
        TrashPlan4172 plan=planPurge4172(id,client,all);
        if(plan.orders.isEmpty()&&plan.clients.isEmpty()){toast(plan.protectedClients>0?"У клиента есть неудалённые заказы":"Корзина пуста");return;}
        final String account=uid48,oldOrders=orders.toString(),oldClients=deletedClients411.toString();
        String message="Будут окончательно удалены из рабочего списка и корзины: заказов — "+plan.orders.size()+", выбранных клиентов — "+plan.clients.size()+". Восстановление из корзины невозможно. Карточки клиентов без оставшихся заказов также исчезнут. Резервные копии и журнал истории не очищаются.";
        if(plan.protectedClients>0)message+=" Клиенты с неудалёнными заказами останутся в корзине: "+plan.protectedClients+".";
        dialog4().setTitle(all?"Очистить всю корзину?":"Удалить окончательно?").setMessage(message).setNegativeButton("Отмена",null).setPositiveButton("Удалить",(d,w)->{
            if(!account.equals(uid48)||!purgeReady4172()||!oldOrders.equals(orders.toString())||!oldClients.equals(deletedClients411.toString())){toast("Данные изменились. Повторите действие");return;}
            JSONArray previous=orders;JSONObject previousClients=deletedClients411;
            try{JSONArray next=new JSONArray();Set<String> remaining=new HashSet<>(),affected=new HashSet<>(plan.clients);for(int i=0;i<orders.length();i++){JSONObject o=orders.getJSONObject(i);if(deleted401(o)&&plan.orders.contains(o.optLong("id"))){affected.add(clientKey(o));continue;}next.put(o);remaining.add(clientKey(o));}JSONObject flags=new JSONObject(deletedClients411.toString());Iterator<String> keys=deletedClients411.keys();while(keys.hasNext()){String key=keys.next();if(affected.contains(key)&&!remaining.contains(key))flags.remove(key);}orders=next;deletedClients411=flags;groups4=null;save();}
            catch(Exception e){orders=previous;deletedClients411=previousClients;groups4=null;log36("purge trash",e);if(!blocked36)toast("Не удалось удалить записи");return;}
            if(undoOrder!=null&&plan.orders.contains(undoOrder.optLong("id")))undoOrder=null;
            trashSelected403.clear();trashClients411.clear();render();toast("Удалено локально. Отправляем изменения в облако");
        }).show();
    }
    private void trashClientsScreen411(){trashClientTab4172=true;smartTrash4172();}
    private final Set<Long> trashSelected403=new LinkedHashSet<>();
    private boolean inTrash403(){return page.equals("Настройки")&&settings39.equals("Удалённые заказы");}
    private ArrayList<JSONObject> trashOrders403(){
        ArrayList<JSONObject> list=new ArrayList<>();
        for(int i=0;i<orders.length();i++){JSONObject o=orders.optJSONObject(i);if(deleted401(o))list.add(o);}
        list.sort((a,b)->Long.compare(b.optLong("deletedAt401"),a.optLong("deletedAt401")));return list;
    }
    
    private void restoreTrash403(Collection<Long> ids){
        final Set<Long> target=new LinkedHashSet<>(ids);if(target.isEmpty()||blocked36)return;
        dialog4().setTitle(target.size()==1?"Восстановить заказ?":"Восстановить выбранные заказы?")
            .setMessage("Заказов: "+target.size()+". Первоначальные статусы и история сохранятся. Суммы вернутся в финансовые расчёты.")
            .setNegativeButton("Нет",null).setPositiveButton("Да",(d,w)->{
                JSONArray previous=orders;int changed=0;
                try{
                    JSONArray updated=new JSONArray(orders.toString());
                    for(int i=0;i<updated.length();i++){JSONObject o=updated.optJSONObject(i);if(deleted401(o)&&target.contains(o.optLong("id"))){o.remove("deleted401");o.remove("deletedAt401");changed++;}}
                    if(changed==0)return;orders=updated;save();
                }catch(Exception e){orders=previous;groups4=null;log36("restore order",e);if(!blocked36)toast("Не удалось восстановить заказы");return;}
                trashSelected403.clear();render();toast("Восстановлено заказов: "+changed);
            }).show();
    }
    private void trashScreen403(){trashClientTab4172=false;smartTrash4172();}
    private int orderScroll;
    private void openFilter35(String f){push466();filter=f;searchQuery="";orderScroll=0;page="Заказы";warrantyScreen=false;prefs().edit().putString("filter34",f).apply();render();}
    private boolean matches35(JSONObject o,String f){return !deleted401(o) && (f.equals("Все заказы") || (f.equals("Сегодня")&&widgetToday490(o)) || (f.equals("Активные") && isActive(o.optString("status"))) || (f.equals("Требуют внимания") && staleDays(o)>=3) || f.equals(o.optString("status")));}
    
    private void copy35(JSONObject o){if(!cloudOwner48){String[] l={"Телефон","Адрес","Имя клиента","Весь заказ","Техническое заключение","Проделанные работы"};String all=orderNumber(o)+"\n"+o.optString("name")+"\n"+o.optString("phone")+"\n"+o.optString("address")+"\n"+o.optString("device")+": "+o.optString("problem")+"\n"+o.optString("status")+"\n"+o.optString("notes");if(balanceRight497("price"))all+="\nСтоимость: "+balanceMoney497(balanceValue497(o,"price"));if(balanceRight497("cost"))all+="\nРасходы: "+balanceMoney497(balanceValue497(o,"cost"));if(balanceRight497("reward"))all+="\nЗаработок: "+balanceMoney497(balanceValue497(o,"reward"));String report="ТЕХНИЧЕСКОЕ ЗАКЛЮЧЕНИЕ\n"+orderNumber(o)+" от "+o.optString("date")+"\nУстройство: "+o.optString("device")+"\nЗаявленная неисправность: "+o.optString("problem")+"\nСтатус: "+o.optString("status")+"\nВыполненные работы: "+o.optString("notes");if(balanceRight497("price"))report+="\nСтоимость: "+balanceMoney497(balanceValue497(o,"price"));String[] values={o.optString("phone"),o.optString("address"),o.optString("name"),all,report,o.optString("notes")};dialog4().setTitle("Копировать информацию").setItems(l,(d,w)->{if(w==0)copyPhone430(values[w]);else copyValue499(values[w]);}).show();return;}String[] labels={"Телефон","Адрес","Имя клиента","Весь заказ","Техническое заключение"};String[] values={o.optString("phone"),o.optString("address"),o.optString("name"),orderNumber(o)+"\n"+o.optString("name")+"\n"+o.optString("phone")+"\n"+o.optString("address")+"\n"+o.optString("device")+": "+o.optString("problem")+"\n"+o.optString("status")+"\n"+o.optString("notes")+"\n"+money(o.optDouble("price",0)),report37(o)};dialog4().setTitle("Копировать информацию").setItems(labels,(d,w)->{if(w==0){copyPhone430(values[w]);return;}((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText(labels[w],values[w]));toast("Скопировано");}).show();}
    private void reminder35(JSONObject o){if(!cloudAllowed48||blocked36||deleted401(o))return;final String account=uid48;long id=o.optLong("id");long existing=MagicSmartReminder.manualTime(this,id);EditText message=new EditText(this);styleInput(message);message.setHint("Текст напоминания");message.setText(prefs().getString("remText35_"+id,"Позвонить клиенту"));dialog4().setTitle("Напоминание "+orderNumber(o)).setView(message).setNegativeButton("Закрыть",null).setNeutralButton("Удалить",(d,w)->{if(account.equals(uid48)&&MagicSmartReminder.allowed(this,account)){ReminderReceiver.cancel(this,id);render();}}).setPositiveButton("Дата и время",(d,w)->{Calendar c=Calendar.getInstance();if(existing>System.currentTimeMillis())c.setTimeInMillis(existing);new DatePickerDialog(this,(v,y,m,day)->{c.set(y,m,day);new TimePickerDialog(this,(tv,h,min)->{c.set(Calendar.HOUR_OF_DAY,h);c.set(Calendar.MINUTE,min);c.set(Calendar.SECOND,0);c.set(Calendar.MILLISECOND,0);if(c.getTimeInMillis()<=System.currentTimeMillis()){toast("Выбери будущее время");return;}if(!account.equals(uid48)||!MagicSmartReminder.allowed(this,account)||navOrderIndex466(id)<0){toast("Заказ недоступен");return;}ReminderReceiver.set(this,id,c.getTimeInMillis(),message.getText().toString());if(android.os.Build.VERSION.SDK_INT>=31&&!((AlarmManager)getSystemService(ALARM_SERVICE)).canScheduleExactAlarms()){dialog4().setMessage("Для точного времени разреши будильники и напоминания в настройках Android.").setPositiveButton("Настройки",(a,b)->{try{startActivity(new Intent("android.settings.REQUEST_SCHEDULE_EXACT_ALARM",Uri.parse("package:"+getPackageName())));}catch(Exception ignored){}}).setNegativeButton("Позже",null).show();}if(android.os.Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=android.content.pm.PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},35);render();SharedPreferences rp=MagicSmartReminder.settings(this,account);toast(rp.getBoolean("enabled",true)&&rp.getBoolean("manual",true)?"Напоминание сохранено":"Сохранено · ручные напоминания отключены в настройках");},c.get(Calendar.HOUR_OF_DAY),c.get(Calendar.MINUTE),true).show();},c.get(Calendar.YEAR),c.get(Calendar.MONTH),c.get(Calendar.DAY_OF_MONTH)).show();}).show();}
    private void openReminder35(Intent intent){
        if(intent==null||editing||!cloudAllowed48||!MagicSmartReminder.allowed(this,uid48))return;
        String account=intent.getStringExtra("remAccount482");if(account!=null&&!account.equals(uid48)){intent.removeExtra("remOrder35");return;}
        long id=intent.getLongExtra("remOrder35",-1);if(id<0)return;
        String scope=intent.getStringExtra("scope48");
        if(scope!=null&&!scope.equals(cloudOwner48?"owner":scopedPrefs48))return;
        for(int i=0;i<orders.length();i++){JSONObject o=orders.optJSONObject(i);if(o!=null&&!deleted401(o)&&o.optLong("id")==id&&(intent.getStringExtra("remKey482")==null||intent.getStringExtra("remKey482").equals(o.optString("cloudId49"))||intent.getStringExtra("remKey482").equals("local_"+id)&&o.optString("cloudId49").isEmpty())){intent.removeExtra("remOrder35");intent.removeExtra(NotificationWorker.EXTRA);openOrder451(i);return;}}
    }
    @Override protected void onNewIntent(Intent intent){super.onNewIntent(intent);setIntent(intent);if(cloudAllowed48&&localReady48&&!blocked36){openWidget490(intent);openReminder35(intent);openNotice4972(intent);openChatPush413(intent);}}

    private TextView dailyAmount, dailyProfit444, dailyDate, homeDate393;
    private LinearLayout recentHome392;
    private String recentDay392 = "";
    private final android.os.Handler dailyHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable dailyRefresh = new Runnable() {
        @Override public void run() {
            queueWidgets490();
            if (!editing && detailOrder451>=0 && orderScroll466!=null && orderScroll466.isAttachedToWindow()) {
                TextView visitLabel=orderScroll466.findViewWithTag("orderVisitLabel478");
                JSONObject current=orders.optJSONObject(detailOrder451);
                if(visitLabel!=null && current!=null)visitLabel.setText(MagicDates.visitLabel478(parseDate(current.optString("date")),new Date(),TimeZone.getDefault()));
            }
            if (!dragging471 && !settling471 && !editing && detailOrder451<0 && "Главная".equals(page) && !warrantyScreen) {
                if (!formatDate(new Date(), "dd.MM.yyyy").equals(recentDay392)) render();
                else if(dailyAmount!=null){Totals42 t=monthTotals468();dailyAmount.setText(balanceLabel497(t.revenue,"price"));dailyProfit444.setText(balanceLabel497(t.profit(),"reward"));dailyProfit444.setTextColor(t.profit()<0?RED:(darkMode?0xff6dd99a:GREEN));if(dailyAverage476!=null)dailyAverage476.setText(balanceLabel497(t.averageNet174(),"reward"));}
            }
            if(!dragging471&&!settling471&&!editing&&detailOrder451<0&&!expenseScreen42&&"Финансы".equals(page)&&!java.time.LocalDate.now().toString().equals(financeRenderedDay479))render();
            Calendar next = Calendar.getInstance();
            next.add(Calendar.DAY_OF_YEAR, 1);
            next.set(Calendar.HOUR_OF_DAY, 0);
            next.set(Calendar.MINUTE, 0);
            next.set(Calendar.SECOND, 0);
            next.set(Calendar.MILLISECOND, 0);
            dailyHandler.postDelayed(this, Math.max(100, next.getTimeInMillis() - System.currentTimeMillis()));
        }
    };
    private JSONArray orders = new JSONArray();
    private JSONArray expenses = new JSONArray();

    private String page = "Главная";
    private String filter = "Все заказы";
    private String sort34 = "Сначала новые";
    private Runnable draftCapture;
    private Runnable editorSave181;
    private View editorView181;
    private String editorTeamId181="";
    private JSONObject undoOrder;
    private int undoIndex;
    private boolean undoDeleted;
    private long undoUntil;
    private final android.os.Handler undoHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private View undoBar;
    private void rememberUndo(JSONObject o, int index, boolean deleted) throws JSONException {
        undoOrder = new JSONObject(o.toString()); undoIndex=index; undoDeleted=deleted;
        undoUntil=android.os.SystemClock.elapsedRealtime()+10000;
    }
    private void showUndo() {
        if(undoOrder==null || android.os.SystemClock.elapsedRealtime()>=undoUntil) { undoOrder=null; return; }
        LinearLayout bar=horizontal(); undoBar=bar;
        bar.addView(text(undoDeleted?"Заказ удалён":"Статус изменён",14,false),new LinearLayout.LayoutParams(0,-2,1));
        bar.addView(secondary("Отменить",()->{
            if(undoOrder==null || android.os.SystemClock.elapsedRealtime()>=undoUntil)return;
            try {
                JSONArray restored=new JSONArray(); boolean found=false;
                for(int i=0;i<orders.length();i++) {
                    JSONObject item=orders.optJSONObject(i);
                    if(undoDeleted && i==undoIndex) restored.put(undoOrder);
                    if(!undoDeleted && item!=null && item.optLong("id")==undoOrder.optLong("id")){restored.put(undoOrder);found=true;} else restored.put(orders.get(i));
                }
                if(undoDeleted && undoIndex>=orders.length())restored.put(undoOrder);
                if(!undoDeleted && !found){undoOrder=null;render();return;}
                orders=restored;undoOrder=null;save();render();toast("Действие отменено");
            }catch(Exception e){toast("Не удалось отменить действие");}
        }));
        root.addView(bar,Math.max(0,root.getChildCount()-1));
        final long deadline=undoUntil;
        undoHandler.postDelayed(()->{if(undoUntil==deadline){undoOrder=null;if(undoBar!=null)undoBar.setVisibility(View.GONE);}},Math.max(0,deadline-android.os.SystemClock.elapsedRealtime()));
    }
    private long staleDays(JSONObject o){
        if(o==null || deleted401(o) || !isActive(o.optString("status")))return 0;
        long t=o.optLong("updatedAt",o.optLong("createdAt",0));
        if(t<=0){Date d=parseDate(o.optString("date"));if(d!=null)t=d.getTime();}
        return t<=0?0:Math.max(0,(System.currentTimeMillis()-t)/86400000L);
    }
    private int smartRank(JSONObject o){if(o==null || !isActive(o.optString("status")))return 4;long d=staleDays(o);return d>=7?0:d>=3?1:"Новый".equals(o.optString("status"))?2:3;}
    private int duplicateIndex(JSONObject o){
        String issue=o.optString("problem").trim();if(issue.isEmpty())return -1;
        for(int i=orders.length()-1;i>=0;i--){JSONObject x=orders.optJSONObject(i);if(x==null || deleted401(x) || !isActive(x.optString("status")) || !issue.equalsIgnoreCase(x.optString("problem").trim()) || !o.optString("device").equals(x.optString("device")))continue;
            for(String a:phoneNumbers(o.optString("phone")))for(String b:phoneNumbers(x.optString("phone")))if(normalizePhone(a).length()>=7 && normalizePhone(a).equals(normalizePhone(b)))return i;
        }return -1;
    }
    private String searchQuery = "";
    private String clientSearch = "";
    private String selectedClient = "";
    private String period = "Месяц";

    private long customStart = 0;
    private long customEnd = Long.MAX_VALUE;
    private long nextId = 1;

    private boolean editing = false;
    private boolean warrantyScreen = false;

    private final int BACKUP_REQUEST = 201;
    private final int RESTORE_REQUEST = 202;
    private final int CONTACT_REQUEST = 204;
    private final int CONTACT_PHONE_REQUEST = 205;
    private EditText contactName, contactAddress;
    private LinearLayout contactPhoneContainer;
    private ArrayList<EditText> contactPhones;
    private boolean contactAppend430;

    private final String[] statuses = {
        "Новый", "Согласован", "В работе",
        "Ожидает запчасти", "Готов к выдаче",
        "Выполнен", "Отменён", "Отказ от ремонта"
    };

    private final String[] filters = {
        "Все заказы", "Активные", "Требуют внимания", "Новый",
        "Согласован", "В работе",
        "Ожидает запчасти", "Готов к выдаче",
        "Выполнен", "Отменён", "Отказ от ремонта", "Сегодня"
    };

    private final String[] periods = {
        "Сегодня", "Неделя", "Месяц",
        "Год", "Всё время", "Свой период"
    };

    private final String[] categories = {
        "Реклама Авито", "Транспорт",
        "Материалы", "Инструменты",
        "Связь", "Налоги", "Прочее"
    };

    private final String[] sources = {
        "Авито", "Рекомендация",
        "Повторный клиент", "Другое", ""
    };

    // 4.8: An authenticated master never sees the owner's legacy SharedPreferences.
    // The existing owner's database remains in "masterpro" without migration or deletion.
    private FirebaseAuth auth48;
    private FirebaseFirestore db48;
    private CredentialManager credentials48;
    private FirebaseUser signedUser48;
    private ListenerRegistration userListener48, licenseListener48;
    private final android.os.Handler cloudHandler48=new android.os.Handler(android.os.Looper.getMainLooper());
    private String uid48="", licenseId48="", cloudMessage48="", cloudTitle48="";
    private boolean cloudAllowed48, cloudOwner48, localReady48, cloudBusy48, cloudStopped48;
    private Bundle startupState48;
    private long cloudExpiry48=Long.MAX_VALUE, lastCloudCheck48;
    private final HashMap<String,Boolean> cloudRights48=new HashMap<>();
    private String scopedPrefs48="masterpro";
    private static final String[] RIGHTS48={"ordersCreate","ordersEdit","ordersDelete","clientsView","financeView","backupExport","backupImport","editStatus495","editProblem495","editNotes495","tfEarn496","tfViewPrice496","tfViewCost496","tfEditPrice496","tfEditCost496"};
    private SharedPreferences cloudPrefs48(){return getSharedPreferences("masterpro_cloud48",0);}
    private SharedPreferences prefs(){return getSharedPreferences(scopedPrefs48,0);}
    private boolean can48(String permission){
        // Only the limited order editor is available to masters; finance and owner data remain private.
        return cloudAllowed48&&(cloudOwner48||(elapsed493()<leaseDeadline493&&("clientsView".equals(permission)||"ordersEdit".equals(permission))&&Boolean.TRUE.equals(cloudRights48.get(permission))));
    }
    private static final long OFFLINE_493=TimeUnit.HOURS.toMillis(24);
    private long leaseDeadline493, lastCheckElapsed493, lastAttempt493;
    private int accessEpoch493;
    private int expressSession433;
    private boolean checking493, wasOnline493, retryGate493;
    private ListenerRegistration teamListener493;
    private QuerySnapshot deferredTeam493;
    private String teamScope493(String uid){return profile48(uid)+"_team493";}
    private String leaseKey493(String uid){return "lease493_"+sha48(uid);}
    private int boot493(){return android.provider.Settings.Global.getInt(getContentResolver(),android.provider.Settings.Global.BOOT_COUNT,-1);}
    private long elapsed493(){return android.os.SystemClock.elapsedRealtime();}
    private boolean current493(String uid,int epoch){return !isFinishing()&&!isDestroyed()&&epoch==accessEpoch493&&auth48!=null&&auth48.getCurrentUser()!=null&&uid.equals(uid48)&&uid.equals(auth48.getCurrentUser().getUid());}
    private boolean denied493(Exception e){return e instanceof FirebaseFirestoreException&&(((FirebaseFirestoreException)e).getCode()==FirebaseFirestoreException.Code.PERMISSION_DENIED||((FirebaseFirestoreException)e).getCode()==FirebaseFirestoreException.Code.UNAUTHENTICATED);}
    private Map<String,Boolean> rights493(DocumentSnapshot lic){Map<String,Boolean> out=new HashMap<>();Object raw=lic.get("permissions");if(raw instanceof Map){Map<?,?> r=(Map<?,?>)raw;for(String k:RIGHTS48)out.put(k,Boolean.TRUE.equals(r.containsKey(k)?r.get(k):(k.startsWith("edit")?r.get("ordersEdit"):false)));}return out;}
    private void stopTeam493(){teamEpoch494++;masterBusy494=false;nextTeamPoll494=0;pollCursor494="";if(teamListener493!=null){teamListener493.remove();teamListener493=null;}deferredTeam493=null;balance497.clear();rewardPolicies498.clear();masterCommission4271=null;masterCommissionKnown4271=false;balanceNext497=0;balanceBusy497=false;}
    private void clearLease493(String uid){cloudPrefs48().edit().remove(leaseKey493(uid)).commit();}
    private void reject493(String title,String message){
        clearLease493(uid48);
        if(uid48.equals(cloudPrefs48().getString("ownerUid48","")))cloudPrefs48().edit().remove("ownerUid48").commit();
        retryGate493=false;showCloudGate48(title,message);
    }
    private boolean cachedAccess493(){
        if(signedUser48==null||uid48.isEmpty()||!uid48.equals(signedUser48.getUid()))return false;
        if(uid48.equals(cloudPrefs48().getString("ownerUid48",""))){applyAccess493(true,"",Long.MAX_VALUE,Long.MAX_VALUE,Collections.emptyMap(),false);return true;}
        try{
            JSONObject cache=new JSONObject(cloudPrefs48().getString(leaseKey493(uid48),"{}"));
            long now=elapsed493(),start=cache.getLong("start"),deadline=cache.getLong("deadline");
            int boot=boot493();
            if(boot<0||boot!=cache.getInt("boot")||now<start||now>=deadline||deadline-start>OFFLINE_493)return false;
            long expiration=cache.getLong("expires");String license=cache.getString("license");
            if(license.length()!=64)return false;
            Map<String,Boolean> rights=new HashMap<>();JSONObject map=cache.getJSONObject("rights");for(String k:RIGHTS48)rights.put(k,map.optBoolean(k,k.startsWith("edit")&&map.optBoolean("ordersEdit",false)));
            applyAccess493(false,license,expiration,deadline,rights,false);return true;
        }catch(Exception e){return false;}
    }
    private void cacheLease493(String license,long expires,long deadline,long start,Map<String,Boolean> rights) throws JSONException,IOException{
        JSONObject c=new JSONObject();c.put("license",license);c.put("expires",expires);c.put("deadline",deadline);c.put("start",start);c.put("boot",boot493());c.put("rights",new JSONObject(rights));
        if(!cloudPrefs48().edit().putString(leaseKey493(uid48),c.toString()).commit())throw new IOException("Не удалось сохранить автономный доступ");
    }
    private String sha48(String text){
        try{byte[] bytes=MessageDigest.getInstance("SHA-256").digest(text.getBytes("UTF-8"));return MagicPerformance498.hex(bytes);}
        catch(Exception e){throw new IllegalStateException("SHA-256 недоступен",e);}
    }
    private String profile48(String uid){return "masterpro_user_"+sha48(uid).substring(0,32);}
    private File backupDir48(){return new File(getFilesDir(),cloudOwner48?"daily-backups":"daily-backups/"+teamScope493(uid48));}
    private void stopListeners48(){
        clearChatPrefs498();stopAvatars187();
        stopPresence412();
        stopMessenger411();
        accessEpoch493++;expressSession433++;checking493=false;stopTeam493();
        if(userListener48!=null){userListener48.remove();userListener48=null;}
        if(licenseListener48!=null){licenseListener48.remove();licenseListener48=null;}
        cloudHandler48.removeCallbacks(cloudWatch48);
        stopOwnerSync491();
    }
    private void clearSession48(){
        
        sttClear491();
        cancelSwipe192();
        MagicLiveWidgets.clear(this);MagicSmartReminder.stop(this);NotificationWorker.stop(this);
        clearLease493(uid48);retryGate493=false;startupState48=null;blocked36=false;groups4=null;duplicateDraft=null;undoOrder=null;selected401.clear();lastCheckElapsed493=0;lastAttempt493=0;leaseDeadline493=0;
        stopListeners48();cloudAllowed48=false;cloudOwner48=false;localReady48=false;uid48="";licenseId48="";cloudExpiry48=Long.MAX_VALUE;
        signedUser48=null;scopedPrefs48="masterpro";cloudRights48.clear();cloudBusy48=false;
        baselineReady491=false;syncOwnerUid491="";lastLocal491.clear();pendingCloud491.clear();versionsCloud491.clear();conflicts435.clear();bases435.clear();
        deferredOrders491=null;deferredExpenses491=null;deferredClients491=null;
        orders=new JSONArray();expenses=new JSONArray();deletedClients411=new JSONObject();nextId=1;
        returnChat4141="";returnAccount4141="";returnNew4141=false;returnDepth4141=-1;pendingChatScrollRoom466="";pendingChatScrollY466=-1;workerFilter495="*";tfScope=0;financeMaster173="";financeSection173=0;financeMonth173=Integer.MIN_VALUE;profiles495.clear();licenses496.clear();seen496.clear();history466.clear();ready473.clear();detailOrder451=-1;selectedClient="";settings39="";page="Главная";editing=false;
        cloudPrefs48().edit().remove("activeUid48").remove("activeScope48").putBoolean("accessOk48",false).apply();
    }
    private void setupCloud48(){
        try{
            auth48=FirebaseAuth.getInstance();db48=FirebaseFirestore.getInstance();credentials48=CredentialManager.create(this);
            signedUser48=auth48.getCurrentUser();
            if(signedUser48==null)showCloudGate48("Добро пожаловать","Войди через Google, чтобы проверить право доступа к Мастер PRO.");
            else {
                uid48=signedUser48.getUid();
                // Open the confirmed local profile immediately, before any network request.
                if(cachedAccess493()){if(hasInternet48())verifyAccess48(false);}
                else verifyAccess48(true);
            }
        }catch(Exception e){showCloudGate48("Ошибка Firebase","Не удалось инициализировать подключение. Проверь конфигурацию google-services.json.");}
    }
    private void googleSignIn48(){
        if(cloudBusy48)return;
        cloudBusy48=true;showCloudGate48("Вход через Google","Выбери учётную запись в окне Google.");
        try{
            GetGoogleIdOption option=new GetGoogleIdOption.Builder().setFilterByAuthorizedAccounts(false)
                .setServerClientId(getString(R.string.default_web_client_id)).build();
            GetCredentialRequest req=new GetCredentialRequest.Builder().addCredentialOption(option).build();
            credentials48.getCredentialAsync(this,req,new CancellationSignal(),getMainExecutor(),new CredentialManagerCallback<GetCredentialResponse,GetCredentialException>(){
                @Override public void onResult(GetCredentialResponse result){
                    Credential c=result.getCredential();
                    if(!(c instanceof CustomCredential)||!GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL.equals(c.getType())){cloudBusy48=false;showCloudGate48("Ошибка входа","Google не вернул токен авторизации.");return;}
                    try{GoogleIdTokenCredential token=GoogleIdTokenCredential.createFrom(((CustomCredential)c).getData());
                        auth48.signInWithCredential(GoogleAuthProvider.getCredential(token.getIdToken(),null)).addOnCompleteListener(t->{
                            cloudBusy48=false;
                            if(t.isSuccessful()&&auth48.getCurrentUser()!=null){signedUser48=auth48.getCurrentUser();verifyAccess48(true);}
                            else showCloudGate48("Ошибка входа","Google-авторизация не завершена. Повтори попытку.");
                        });
                    }catch(Exception e){cloudBusy48=false;showCloudGate48("Ошибка входа","Не удалось обработать ответ Google.");}
                }
                @Override public void onError(GetCredentialException e){cloudBusy48=false;showCloudGate48("Вход отменён","Выбери аккаунт Google и повтори вход.");}
            });
        }catch(Exception e){cloudBusy48=false;showCloudGate48("Ошибка входа","Не удалось открыть список аккаунтов Google.");}
    }
    private void logout48(){
        clearSession48();if(auth48!=null)auth48.signOut();
        if(credentials48!=null)try{credentials48.clearCredentialStateAsync(new ClearCredentialStateRequest(),new CancellationSignal(),getMainExecutor(),new CredentialManagerCallback<Void,ClearCredentialException>(){
            @Override public void onResult(Void v){}
            @Override public void onError(ClearCredentialException e){}
        });}catch(Exception ignored){}
        showCloudGate48("Мастер PRO","Войди через Google, чтобы продолжить.");
    }
    private void copyUid48(){
        if(uid48.isEmpty())return;
        ((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Firebase UID",uid48));toast("UID скопирован");
    }
    private void showCloudGate48(String title,String message){
        sttClear491();
        identityStarting433=false;
        
        dismissTeamDialogs493();
        if(cloudAllowed48&&draftCapture!=null)try{draftCapture.run();}catch(Exception ignored){}
        draftCapture=null;editing=false;editorSave181=null;editorView181=null;editorTeamId181="";
        cloudTitle48=title;cloudMessage48=message;cloudAllowed48=false;MagicLiveWidgets.clear(this);MagicSmartReminder.stop(this);NotificationWorker.stop(this);
        stopListeners48();
        cloudPrefs48().edit().putBoolean("accessOk48",false).apply();
        dailyHandler.removeCallbacks(dailyRefresh);invalidate473();
        LinearLayout outer=vertical();outer.setBackgroundColor(BG);outer.setGravity(Gravity.CENTER);outer.setPadding(dp(24),dp(24),dp(24),dp(24));
        ScrollView sv=new ScrollView(this);sv.setFillViewport(true);sv.addView(outer);setContentView(sv);
        LinearLayout brandRow=horizontal();brandRow.setGravity(Gravity.CENTER);ImageView brandMark=new ImageView(this);brandMark.setImageResource(R.drawable.masterpro_brand_mark);brandMark.setScaleType(ImageView.ScaleType.FIT_CENTER);brandRow.addView(brandMark,new LinearLayout.LayoutParams(dp(54),dp(54)));TextView brand=text("Мастер PRO",28,true);brand.setTextColor(BLUE);brand.setGravity(Gravity.CENTER);brandRow.addView(brand);outer.addView(brandRow);
        TextView caption=text("Управление заказами и командой",12,true);caption.setTextColor(MUTED);caption.setGravity(Gravity.CENTER);outer.addView(caption);
        LinearLayout panel=vertical();panel.setPadding(dp(20),dp(22),dp(20),dp(22));panel.setBackground(shape(surface,18));
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.setMargins(0,dp(22),0,0);outer.addView(panel,cp);
        panel.addView(text(title,21,true));TextView msg=muted(message,14);msg.setPadding(0,dp(8),0,dp(12));panel.addView(msg);
        if(signedUser48==null){
            panel.addView(button("Войти через Google",()->googleSignIn48()));
            line454(panel);
            TextView infoTitle=text("Какие аккаунты подходят?",15,true);
            infoTitle.setPadding(0,dp(8),0,dp(5));panel.addView(infoTitle);
            TextView info=muted("Gmail, Mail.ru, Яндекс, Outlook и другие почтовые адреса подходят, если они зарегистрированы в качестве аккаунта Google. Создавать отдельную почту Gmail необязательно.",13);
            info.setLineSpacing(dp(3),1f);panel.addView(info);
            TextView link=new TextView(this);link.setText("Как создать аккаунт Google?");link.setTextSize(14);link.setTextColor(BLUE);
            link.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));link.setGravity(Gravity.CENTER);
            link.setMinHeight(dp(48));link.setPadding(dp(4),dp(8),dp(4),dp(8));
            link.setOnClickListener(v->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://support.google.com/accounts/answer/27441?hl=ru")));}catch(ActivityNotFoundException e){toast("Не удалось открыть браузер");}});
            panel.addView(link,new LinearLayout.LayoutParams(-1,-2));
        }
        else{
            String account=signedUser48.getEmail();if(account!=null)panel.addView(muted(account,13));
            if(!uid48.isEmpty()){
                TextView id=muted("UID: "+uid48,12);id.setTextIsSelectable(true);panel.addView(id);
                panel.addView(button("Скопировать UID",()->copyUid48()));
            }
            panel.addView(button("Ввести лицензионный ключ",()->licenseDialog48()));
            panel.addView(button("Проверить ещё раз",()->verifyAccess48(true)));
            panel.addView(button("Сменить аккаунт Google",()->logout48()));
        }
    }
    private void verifyAccess48(boolean foreground){
        FirebaseUser current=auth48==null?null:auth48.getCurrentUser();
        if(current==null){signedUser48=null;uid48="";showCloudGate48("Мастер PRO","Войди через Google, чтобы продолжить.");return;}
        if(checking493)return;
        signedUser48=current;uid48=current.getUid();
        if(!cloudAllowed48&&!hasInternet48()){
            if(cachedAccess493())return;
            retryGate493=true;showCloudGate48("Нет соединения","Для первого входа или обновления лицензии подключись к интернету.");scheduleAccess493();return;
        }
        if(!hasInternet48())return;
        if(foreground&&!cloudAllowed48){if(identityStarting433)showIdentity433();else showCloudGate48("Проверка доступа","Получаем лицензию и разрешения из Firebase.");}
        final String accountUid=uid48;final int epoch=++accessEpoch493;
        final long started=elapsed493();checking493=true;lastAttempt493=started;
        cloudHandler48.postDelayed(()->{if(current493(accountUid,epoch)&&checking493){accessEpoch493++;checking493=false;networkFailure493("Не удалось подтвердить доступ. Проверь подключение.",null);}},25000);
        db48.collection("users").document(accountUid).get(Source.SERVER).addOnCompleteListener(task->{
            if(!current493(accountUid,epoch)||!checking493)return;
            if(!task.isSuccessful()){networkFailure493("Не удалось получить профиль.",task.getException());return;}
            DocumentSnapshot account=task.getResult();
            if(account==null||!account.exists()){reject493("Нужна активация","Учётная запись ещё не зарегистрирована. Владелец подтверждает UID в Firebase Console; мастеру потребуется ключ.");return;}
            if(virtual4312(account)){reject493("Виртуальный профиль","Вход недоступен до подключения аккаунта владельцем.");return;}
            if(!"active".equals(account.getString("status"))){reject493("Доступ заблокирован",archived4241(account)?"Ваш профиль перемещён в корзину. Для восстановления обратитесь к владельцу.":"Администратор приостановил доступ.");return;}
            if("owner".equals(account.getString("role"))){
                db48.document("system/owner").get(Source.SERVER).addOnCompleteListener(t->{
                    if(!current493(accountUid,epoch)||!checking493)return;
                    if(!t.isSuccessful()){networkFailure493("Не удалось подтвердить владельца.",t.getException());return;}
                    DocumentSnapshot doc=t.getResult();
                    if(doc==null||!accountUid.equals(doc.getString("uid"))){reject493("Ожидание владельца","Необходимо закрепить UID в system/owner через Firebase Console.");return;}
                    if(!cloudPrefs48().edit().putString("ownerUid48",accountUid).commit()){networkFailure493("Не удалось сохранить профиль владельца.",null);return;}
                    checking493=false;applyAccess493(true,"",Long.MAX_VALUE,Long.MAX_VALUE,Collections.emptyMap(),true);
                });
            }else if("master".equals(account.getString("role"))){
                String license=account.getString("licenseHash");
                if(license==null||license.length()!=64){reject493("Нужна лицензия","Введи лицензионный ключ, выданный администратором.");return;}
                db48.collection("licenses").document(license).get(Source.SERVER).addOnCompleteListener(t->{
                    if(!current493(accountUid,epoch)||!checking493)return;
                    if(!t.isSuccessful()){networkFailure493("Не удалось подтвердить лицензию.",t.getException());return;}
                    DocumentSnapshot lic=t.getResult();
                    if(lic==null||!lic.exists()||!"active".equals(lic.getString("status"))||!accountUid.equals(lic.getString("boundUid"))||lic.getTimestamp("expiresAt")==null){reject493("Лицензия недействительна","Лицензия заблокирована или не принадлежит аккаунту.");return;}
                    confirmLease493(accountUid,epoch,started,license,lic);
                });
            }else reject493("Нет разрешения","Неизвестная роль пользователя.");
        });
    }
    private void networkFailure493(String msg,Exception error){
        checking493=false;
        if(denied493(error)){reject493("Нет доступа","Сервер отклонил право доступа. Проверь лицензию или обратись к владельцу.");return;}
        if(cloudAllowed48&&(cloudOwner48||elapsed493()<leaseDeadline493)){scheduleAccess493();return;}
        if(!cloudAllowed48&&cachedAccess493())return;
        retryGate493=true;showCloudGate48("Нет соединения",msg);scheduleAccess493();
    }
    private void confirmLease493(String uid,int epoch,long started,String license,DocumentSnapshot lic){
        final DocumentReference lease=db48.collection("accessLeases").document(uid);
        final String nonce=UUID.randomUUID().toString();
        final Map<String,Object> fields=new HashMap<>();fields.put("checkedAt",FieldValue.serverTimestamp());fields.put("nonce",nonce);fields.put("licenseHash",license);fields.put("expiresAt",lic.getTimestamp("expiresAt"));
        // The server rules check account, licence and server time on this write.
        db48.runTransaction(tx->{tx.set(lease,fields);return null;}).addOnCompleteListener(t->{
            if(!current493(uid,epoch)||!checking493)return;
            if(!t.isSuccessful()){networkFailure493("Не удалось обновить автономный доступ.",t.getException());return;}
            lease.get(Source.SERVER).addOnCompleteListener(result->{
                if(!current493(uid,epoch)||!checking493)return;
                if(!result.isSuccessful()){networkFailure493("Не удалось получить время сервера.",result.getException());return;}
                DocumentSnapshot doc=result.getResult();Timestamp checked=doc==null?null:doc.getTimestamp("checkedAt");
                if(checked==null||!nonce.equals(doc.getString("nonce"))){networkFailure493("Не удалось подтвердить время лицензии.",null);return;}
                Timestamp confirmedExpiry=doc.getTimestamp("expiresAt");
                if(confirmedExpiry==null||!license.equals(doc.getString("licenseHash"))){networkFailure493("Не удалось подтвердить срок лицензии.",null);return;}
                long expires=confirmedExpiry.toDate().getTime();
                long duration=Math.min(OFFLINE_493,expires-checked.toDate().getTime());
                // Use elapsedRealtime, not the user-adjustable wall clock. Counting from request start is conservative.
                long deadline=started+Math.max(0,duration);
                if(elapsed493()>=deadline){reject493("Лицензия завершена","Срок действия лицензии истёк.");return;}
                Map<String,Boolean> rights=rights493(lic);
                try{cacheLease493(license,expires,deadline,started,rights);}catch(Exception e){networkFailure493("Не удалось сохранить автономный доступ.",null);return;}
                checking493=false;applyAccess493(false,license,expires,deadline,rights,true);
            });
        });
    }
    private void applyAccess493(boolean owner,String license,long expires,long deadline,Map<String,Boolean> rights,boolean online){
        String scope=owner?"masterpro":teamScope493(uid48);
        boolean wasAllowed=cloudAllowed48;
        boolean anotherProfile=localReady48&&!scopedPrefs48.equals(scope);
        boolean changedRights=!cloudRights48.equals(rights);
        if(anotherProfile){
            expressSession433++;
            stopOwnerSync491();stopTeam493();syncOwnerUid491="";baselineReady491=false;
            lastLocal491.clear();pendingCloud491.clear();versionsCloud491.clear();conflicts435.clear();bases435.clear();
            orders=new JSONArray();expenses=new JSONArray();deletedClients411=new JSONObject();nextId=1;
            localReady48=false;blocked36=false;history466.clear();ready473.clear();startupState48=null;
        }
        cloudOwner48=owner;cloudAllowed48=true;startPresence412();cloudRights48.clear();cloudRights48.putAll(rights);
        cloudExpiry48=expires;leaseDeadline493=deadline;licenseId48=license;scopedPrefs48=scope;retryGate493=false;
        cloudPrefs48().edit().putString("activeUid48",uid48).putString("activeScope48",owner?"owner":scopedPrefs48).putBoolean("accessOk48",true).apply();
        if(online){lastCloudCheck48=System.currentTimeMillis();lastCheckElapsed493=elapsed493();}
        if(owner&&!localReady48&&prefs().getBoolean("cloudImported49",false)){syncOwnerUid491=uid48;ownerSyncConflict491=!loadQueue491();}
        if(!localReady48){if(!owner)startupState48=null;loadLocal48();}else if(!wasAllowed||anotherProfile||(changedRights&&!editing&&!dragging471&&!settling471))render();
        if(localReady48&&!blocked36){if(changedRights||anotherProfile)MagicLiveWidgets.invalidateFinance(this,uid48);MagicSmartReminder.attach(this);if(online)MagicLiveWidgets.unblock(this,uid48);queueWidgets490();openWidget490(getIntent());}
        if(localReady48&&online&&!owner){watchLicense48();startTeam493();}
        if(owner&&localReady48){if(!hasInternet48())ownerSyncMessage491="Без интернета · изменения сохранены локально";startOwnerSync491();cloudHandler48.removeCallbacks(ownerPulse491);cloudHandler48.postDelayed(ownerPulse491,1500);}
        if(online&&localReady48){NotificationWorker.schedule(this);ChatPushService413.register(this,uid48);openChatPush413(getIntent());checkUpdate416(false);}
        scheduleAccess493();
    }
    private void watchLicense48(){
        if(cloudOwner48||userListener48!=null||licenseListener48!=null||licenseId48.isEmpty())return;
        final String watchUid=uid48,watchLicense=licenseId48;
        userListener48=db48.collection("users").document(watchUid).addSnapshotListener(MetadataChanges.INCLUDE,(doc,error)->{
            if(!cloudAllowed48||cloudOwner48||!watchUid.equals(uid48))return;
            if(error!=null){if(denied493(error))reject493("Доступ заблокирован","Сервер запретил доступ.");return;}
            if(doc!=null&&!doc.getMetadata().isFromCache()&&(!doc.exists()||!"active".equals(doc.getString("status"))||!"master".equals(doc.getString("role"))||!watchLicense.equals(doc.getString("licenseHash"))))reject493("Доступ заблокирован","Администратор изменил доступ. Требуется повторная проверка.");
        });
        licenseListener48=db48.collection("licenses").document(watchLicense).addSnapshotListener(MetadataChanges.INCLUDE,(doc,error)->{
            if(!cloudAllowed48||cloudOwner48||!watchUid.equals(uid48))return;
            if(error!=null){if(denied493(error))reject493("Лицензия недействительна","Доступ заблокирован или срок лицензии истёк.");return;}
            if(doc==null||doc.getMetadata().isFromCache())return;
            if(!doc.exists()||!"active".equals(doc.getString("status"))||!watchUid.equals(doc.getString("boundUid"))||doc.getTimestamp("expiresAt")==null){reject493("Лицензия недействительна","Доступ закрыт администратором.");return;}
            if(doc.getTimestamp("expiresAt").toDate().getTime()!=cloudExpiry48||!rights493(doc).equals(cloudRights48)){
                // No stale permission set may be used for a new offline lease.
                clearLease493(watchUid);leaseDeadline493=Math.min(leaseDeadline493,elapsed493()+25000);
                verifyAccess48(false);
            }
        });
    }
    private void scheduleAccess493(){cloudHandler48.removeCallbacks(cloudWatch48);if(!isFinishing()&&!isDestroyed())cloudHandler48.postDelayed(cloudWatch48,5000);}

    private boolean hasInternet48(){
        try{android.net.ConnectivityManager cm=(android.net.ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);
            android.net.NetworkInfo info=cm==null?null:cm.getActiveNetworkInfo();return info!=null&&info.isConnected();}
        catch(Exception e){return false;}
    }
    private final Runnable cloudWatch48=new Runnable(){@Override public void run(){
        if(isFinishing()||isDestroyed()||auth48==null||auth48.getCurrentUser()==null)return;
        long now=elapsed493();boolean online=hasInternet48();boolean restored=online&&!wasOnline493;wasOnline493=online;
        if(cloudAllowed48&&!cloudOwner48&&now>=leaseDeadline493){
            clearLease493(uid48);retryGate493=true;showCloudGate48("Нужна проверка лицензии","Автономный доступ завершён. Подключись к интернету для проверки лицензии.");
        }
        if(online&&!checking493&&(cloudAllowed48||retryGate493)&&
            (restored||lastCheckElapsed493==0||now-lastCheckElapsed493>=TimeUnit.MINUTES.toMillis(5))&&
            (restored||now-lastAttempt493>=15000||lastAttempt493==0))verifyAccess48(false);
        if(cloudAllowed48){
            if(cloudOwner48){if(!online){ownerSyncMessage491="Без интернета · изменения сохранены локально";refreshSyncLabel491();}else if(restored){startOwnerSync491();sendPending491();}if(online){startOwnerTeam494();processOwnerTeam494();tfAuto496();}}
            else {if(online&&!checking493&&lastCheckElapsed493>0)startTeam493();applyTeam493();pumpMaster494();balanceRefresh497();}
        }
        if(cloudAllowed48||retryGate493||checking493)scheduleAccess493();
    }};

    private void licenseDialog48(){
        if(signedUser48==null)return;
        EditText code=new EditText(this);code.setSingleLine(true);code.setHint("MP-XXXX-XXXX-...");code.setTextSize(15);
        LinearLayout box=vertical();box.setPadding(dp(18),0,dp(18),0);box.addView(code);
        dialog4().setTitle("Активация лицензии").setView(box).setNegativeButton("Отмена",null)
            .setPositiveButton("Активировать",(d,w)->activateLicense48(code.getText().toString())).show();
    }
    private void activateLicense48(String entered){
        if(auth48==null||auth48.getCurrentUser()==null)return;
        final String normalized=entered.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]","");
        if(!normalized.startsWith("MP")||normalized.length()!=34){toast("Проверь формат ключа");return;}
        final String licenseHash=sha48(normalized),uid=auth48.getCurrentUser().getUid();
        DocumentReference license=db48.collection("licenses").document(licenseHash);
        DocumentReference profile=db48.collection("users").document(uid);
        showCloudGate48("Активация лицензии","Проверяем ключ на сервере.");
        db48.runTransaction(tx->{
            DocumentSnapshot lic=tx.get(license),user=tx.get(profile);
            if(!lic.exists()||user.exists()||!"active".equals(lic.getString("status"))||lic.getString("boundUid")!=null)
                throw new FirebaseFirestoreException("Ключ недоступен",FirebaseFirestoreException.Code.PERMISSION_DENIED);
            Timestamp expire=lic.getTimestamp("expiresAt");if(expire==null||expire.toDate().getTime()<=System.currentTimeMillis())
                throw new FirebaseFirestoreException("Истёк срок ключа",FirebaseFirestoreException.Code.PERMISSION_DENIED);
            tx.update(license,"boundUid",uid,"redeemedAt",FieldValue.serverTimestamp());
            Map<String,Object> fields=new HashMap<>();fields.put("role","master");fields.put("status","active");fields.put("licenseHash",licenseHash);fields.put("createdAt",FieldValue.serverTimestamp());
            fields.put("email",signedUser48==null?"":signedUser48.getEmail());
            tx.set(profile,fields);return null;
        }).addOnCompleteListener(t->{if(auth48.getCurrentUser()==null||!uid.equals(auth48.getCurrentUser().getUid())||isDestroyed())return;if(t.isSuccessful())verifyAccess48(true);else showCloudGate48("Не удалось активировать","Проверь ключ и подключение к интернету. Ключ мог быть использован или срок его действия истёк.");});
    }

    @Override
    public void onCreate(Bundle state) {
        String theme = studioTheme423();
        darkMode = studioDark423(theme);
        setTheme(darkMode ? R.style.MagicThemeDark : R.style.MagicThemeLight);
        if (darkMode) { DARK=0xffe5eaf2; BG=0xff101114; surface=0xff1c1c1e; MUTED=0xffa1a1aa; BLUE=0xff82aaff; GREEN=0xff65d68a; RED=0xffff9292; }
        studioLoad423();
        super.onCreate(state);
        LegacyRepairCleanup432.run(this);
        if (android.os.Build.VERSION.SDK_INT >= 31) {
            getSplashScreen().setOnExitAnimationListener(view -> view.remove());
        }

        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(surface);
        getWindow().getDecorView().setSystemUiVisibility(
            darkMode ? 0 : (View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR |
            View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR));

        getWindow().setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        startupState48=state;
        showIdentity433();
        // The branded screen is only a loading indicator, never a timed welcome.
        // Start on the first active resume without waiting for a rendered frame.
    }

    private boolean startupPending497 = true;
    private void startCloud497(){
        if(!startupPending497 || paused473 || isFinishing() || isDestroyed()) return;
        startupPending497=false;
        setupCloud48();
    }

    private boolean identityStarting433;
    private void showIdentity433(){
        identityStarting433=true;
        FrameLayout shell=new FrameLayout(this);
        View backdrop=new View(this){final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);@Override protected void onDraw(Canvas c){float w=getWidth(),h=getHeight();p.setShader(new LinearGradient(0,0,w,h,darkMode?0xff101827:0xfff7f9fd,darkMode?0xff192b46:0xffe7effb,Shader.TileMode.CLAMP));c.drawRect(0,0,w,h,p);p.setShader(null);for(int i=0;i<3;i++){p.setColor(darkMode?new int[]{0xff203857,0xff24476e,0xff285785}[i]:new int[]{0xffdceafa,0xffb9dcfa,0xff80c1f6}[i]);float k=i*.12f;Path top=new Path();top.moveTo(0,0);top.lineTo(w*(.95f-k),0);top.cubicTo(w*.65f,h*.10f,w*.15f,h*(.12f-k*.18f),0,h*(.27f-k*.55f));top.close();c.drawPath(top,p);Path bottom=new Path();bottom.moveTo(w,h*(.68f+k));bottom.cubicTo(w*.72f,h*(.79f+k*.35f),w*.33f,h*.94f,0,h);bottom.lineTo(w,h);bottom.close();c.drawPath(bottom,p);}}};
        shell.addView(backdrop,new FrameLayout.LayoutParams(-1,-1));
        LinearLayout group=vertical();group.setGravity(Gravity.CENTER);group.setPadding(dp(20),0,dp(20),0);
        ImageView mark=new ImageView(this);mark.setImageResource(R.drawable.masterpro_brand_mark);mark.setScaleType(ImageView.ScaleType.FIT_CENTER);group.addView(mark,new LinearLayout.LayoutParams(dp(132),dp(132)));
        TextView brand=text("Мастер PRO",32,true);brand.setGravity(Gravity.CENTER);SpannableString name=new SpannableString("Мастер PRO");name.setSpan(new android.text.style.ForegroundColorSpan(darkMode?0xff82aaff:0xff2563eb),7,10,Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);brand.setText(name);brand.setPadding(0,dp(18),0,0);group.addView(brand);
        TextView subtitle=muted("Управление заказами и командой",14);subtitle.setGravity(Gravity.CENTER);subtitle.setPadding(0,dp(8),0,dp(24));group.addView(subtitle);
        ProgressBar spin=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);spin.setIndeterminate(true);spin.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(darkMode?0xff82aaff:0xff2563eb));spin.setContentDescription("Загрузка приложения");group.addView(spin,new LinearLayout.LayoutParams(dp(152),dp(8)));
        FrameLayout.LayoutParams gp=new FrameLayout.LayoutParams(-1,-2,Gravity.CENTER);shell.addView(group,gp);setContentView(shell);
    }

    private void loadLocal48() {
        identityStarting433=false;
        final Bundle state=startupState48;

        try {
            orders = new JSONArray(prefs().getString("orders", "[]"));
            deletedClients411=new JSONObject(prefs().getString("deletedClients411","{}"));
            expenses = new JSONArray(prefs().getString("expenses", "[]"));
            validateBackup(orders); validateExpenses(expenses);
            nextId = Math.max(1, prefs().getLong("nextId", 1));
            if (!prefs().getBoolean("upgrade37", false)) {
                writeLocal36("before-upgrade-37.json");
                if (!prefs().edit().putBoolean("upgrade37",true).commit()) throw new IOException();
            }
            normalizeIds();
            tfInit();
            if(!prefs().getBoolean("upgrade40",false)){writeLocal36("before-upgrade-40.json");if(!prefs().edit().putBoolean("upgrade40",true).commit())throw new IOException();}
        } catch (Exception e) {
            blocked36=true; MagicLiveWidgets.block(this,uid48);log36("startup",e); recovery36(); return;
        }

        period = prefs().getString("period", "Месяц");
        customStart = prefs().getLong("customStart", 0);
        customEnd = prefs().getLong(
            "customEnd", Long.MAX_VALUE);

        filter=prefs().getString("filter34","Все заказы");
        sort34=prefs().getString("sort34","Сначала новые");
        if (state != null) {
            page = state.getString("page", "Главная");
            filter = state.getString("filter", filter);
            searchQuery = state.getString("search", "");
            clientSearch = state.getString("clientSearch", "");
            selectedClient = state.getString("selectedClient", "");
            warrantyScreen = false;
            settings39 = state.getString("settings39", "");
        }

        localReady48=true;
        baselineLocal491();
        ReminderReceiver.rescheduleCurrent(this);
        autoBackup();
        render();
        queueWidgets490();openWidget490(getIntent());
        openReminder35(getIntent());
        openNotice4972(getIntent());
        openChatPush413(getIntent());
    }

    @Override
    protected void onResume() { super.onResume(); paused473=false;if(startupPending497)cloudHandler48.post(this::startCloud497);resumeChatSound493(); cloudHandler48.removeCallbacks(studioClock423); if("По расписанию".equals(studioTheme423()))cloudHandler48.postDelayed(studioClock423,1000); presenceForeground412=true; if(statusWatch420!=null){voiceHandler412.removeCallbacks(statusTick420);voiceHandler412.post(statusTick420);} scheduleVisibleRead4218(); startPresence412();if(auth48!=null&&auth48.getCurrentUser()!=null){cloudHandler48.removeCallbacks(cloudWatch48);cloudWatch48.run();}if(!cloudAllowed48||!localReady48)return;checkUpdate416(false);schedule473(); if(blocked36)return; MagicSmartReminder.attach(this);queueWidgets490();openWidget490(getIntent());openReminder35(getIntent()); autoBackup(); dailyHandler.removeCallbacks(dailyRefresh); dailyRefresh.run(); if(cloudOwner48){cloudHandler48.removeCallbacks(ownerPulse491);cloudHandler48.postDelayed(ownerPulse491,1500);} }

    @Override
    protected void onPause() { MagicChatSound493.end();cloudHandler48.removeCallbacks(studioClock423); if(previewDialog420!=null)previewDialog420.dismiss();publishStatus420(""); finishVoice412(false); stopVoicePlayer412(); presenceForeground412=false; voiceHandler412.removeCallbacks(statusTick420);voiceHandler412.removeCallbacks(typingEnd420); stopPresence412(); paused473=true;pending473=false;invalidate473();cloudHandler48.removeCallbacks(ownerPulse491);if(dragging471)finishSwipe471(false);if(settling471&&settle471!=null)settle471.end(); if(draftCapture!=null)draftCapture.run(); dailyHandler.removeCallbacks(dailyRefresh); super.onPause(); }

    // Only discard regenerable caches. Never recycle a bitmap still used by a View.
    @Override public void onTrimMemory(int level){super.onTrimMemory(level);if(level>=android.content.ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW){avatarCache195.evictAll();avatarCacheAt195.clear();thumbnailCache4150.evictAll();waveCache420.evictAll();}}
    @Override public void onLowMemory(){super.onLowMemory();avatarCache195.evictAll();avatarCacheAt195.clear();thumbnailCache4150.evictAll();waveCache420.evictAll();}
    @Override protected void onDestroy(){
        cancelSwipe192();stopListeners48();MagicChatSound493.release();waveExecutor420.shutdownNow();cloudHandler48.removeCallbacksAndMessages(null);dailyHandler.removeCallbacksAndMessages(null);warmHandler473.removeCallbacksAndMessages(null);handler41.removeCallbacksAndMessages(null);undoHandler.removeCallbacksAndMessages(null);voiceHandler412.removeCallbacksAndMessages(null);super.onDestroy();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putString("page", page);
        state.putString("settings39", settings39);
        state.putString("filter", filter);
        state.putString("search", searchQuery);
        state.putString("clientSearch", clientSearch);
        state.putString("selectedClient", selectedClient);
        state.putBoolean("warrantyScreen", warrantyScreen);
    }

    @Override
    public void onBackPressed() {
        if(!cloudAllowed48){finish();return;}
        if(dragging471){finishSwipe471(false);return;}if(settling471){if(settle471!=null)settle471.end();return;}
        if(editing){confirmExitEditor();return;}

        if(!trashClients411.isEmpty()){trashClients411.clear();render();return;}
        if(selectingClients411()){selectedClients411.clear();render();return;}

        if(inTrash403()&&!trashSelected403.isEmpty()){trashSelected403.clear();render();return;}
        if(selecting401()){selected401.clear();render();return;}
        if(!returnChat4141.isEmpty()&&!returnNew4141&&history466.size()<=returnDepth4141+1){if(!pop466()){detailOrder451=-1;render();}if(restoreChat4141())return;}
        if(pop466())return;
        if(detailOrder451>=0){closeOrder451();return;}
        if(expenseScreen42){expenseScreen42=false;detail443=false;render();return;}
        if(settings39.equals("Удалённые заказы")||settings39.equals("Удалённые клиенты")){settings39="Корзина";render();return;}
        if (editing) {
            confirmExitEditor();
        } else if (!selectedClient.isEmpty()) {
            selectedClient = "";
            render();
        } else if (warrantyScreen) {
            warrantyScreen = false;
            render();
        } else if (page.equals("Настройки") && !settings39.isEmpty()) {
            settings39="";render();
        } else if (!page.equals("Главная")) {
            page = "Главная";
            render();
        } else {
            super.onBackPressed();
        }
    }

    private void normalizeIds() {
        Set<Long> used = new HashSet<>();

        for (int i = 0; i < orders.length(); i++) {
            JSONObject o = orders.optJSONObject(i);
            if (o == null) continue;

            long id = o.optLong("id", 0);

            if (id > 0 && id < Long.MAX_VALUE) {
                nextId = Math.max(nextId, id + 1);
            }
        }

        boolean changed = false;

        for (int i = 0; i < orders.length(); i++) {
            JSONObject o = orders.optJSONObject(i);
            if (o == null) continue;

            long id = o.optLong("id", 0);

            if (id <= 0 || used.contains(id)) {
                id = nextId++;

                try {
                    o.put("id", id);
                    changed = true;
                } catch (Exception ignored) {}
            }

            used.add(id);
        }

        if (changed) save();
    }

    private boolean blocked36;
    private static final double MAX_MONEY36=1_000_000_000_000.0;
    private void log36(String operation, Exception e) {
        try {
            File f=new File(getFilesDir(),"technical36.log");
            if(f.length()>65536) f.delete();
            try(FileOutputStream out=new FileOutputStream(f,true)) {
                out.write((System.currentTimeMillis()+" "+operation+" "+e.getClass().getSimpleName()+"\n").getBytes("UTF-8"));
            }
        } catch(Exception ignored) {}
    }
    private void space36(long bytes) throws IOException {
        if(getFilesDir().getUsableSpace()<bytes*3+262144) throw new IOException("Недостаточно памяти");
    }
    private JSONObject snapshot36() throws JSONException {
        JSONObject b=new JSONObject(); b.put("app","MasterPRO"); b.put("version",2); b.put("createdAt",System.currentTimeMillis()); b.put("nextId",nextId); b.put("orders",orders); b.put("expenses",expenses); b.put("deletedClients411",deletedClients411); if(cloudOwner48&&prefs().contains(TF2))b.put(TF2,tfState()); return b;
    }
    private void writeLocal36(String name) throws Exception {
        byte[] bytes=snapshot36().toString().getBytes("UTF-8"); space36(bytes.length);
        File dir=backupDir48(); if(!dir.exists()&&!dir.mkdirs())throw new IOException();
        android.util.AtomicFile f=new android.util.AtomicFile(new File(dir,name));
        FileOutputStream out=f.startWrite(); try {out.write(bytes);f.finishWrite(out);} catch(Exception e){f.failWrite(out);throw e;}
    }
    private JSONObject readLocal36(File f) throws Exception {
        try(FileInputStream in=new FileInputStream(f);ByteArrayOutputStream out=new ByteArrayOutputStream()){
            byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1){if(out.size()+n>50*1024*1024)throw new IOException();out.write(buf,0,n);}return new JSONObject(out.toString("UTF-8"));
        }
    }
    private void recovery36(){
        File[] files=backupDir48().listFiles((d,n)->n.endsWith(".json"));
        JSONObject best=null;long date=-1;
        if(files!=null)for(File f:files)try{JSONObject b=readLocal36(f);checkCopy36(b);if(b.optLong("createdAt")>date){best=b;date=b.optLong("createdAt");}}catch(Exception ignored){}
        final JSONObject candidate=best;
        AlertDialog.Builder dialog=dialog4().setTitle("Ошибка загрузки базы").setMessage(candidate==null?"Исправная копия не найдена. База не изменена.":"Найдена исправная резервная копия. Текущая база недоступна.").setCancelable(false).setNegativeButton("Закрыть",(d,w)->finish()).setNeutralButton("Выбрать файл",(d,w)->selectBackup());
        if(candidate!=null)dialog.setPositiveButton("Просмотреть копию",(d,w)->preview36(candidate));dialog.show();
    }
    private void save() {
        if(!cloudAllowed48)throw new IllegalStateException("Требуется подтверждённый вход в Мастер PRO");
        invalidate473();
        groups4=null;
        if(blocked36)throw new IllegalStateException("База заблокирована");
        try {
            if(cloudOwner48&&!applyingCloud491&&prefs().getBoolean("cloudImported49",false))ensureIds491();
            String a=orders.toString(), b=expenses.toString();space36((a.length()+b.length())*4L);
            if(cloudOwner48&&!applyingCloud491&&prefs().getBoolean("cloudImported49",false))markLocalChanges491();
            SharedPreferences.Editor editor=prefs().edit().putString("orders",a).putString("deletedClients411",deletedClients411.toString()).putString("expenses",b).putLong("nextId",nextId);
            if(cloudOwner48&&prefs().getBoolean("cloudImported49",false))writeQueueToEditor491(editor);
            if(cloudOwner48&&prefs().contains(TF2))editor.putString(TF2,tfReconcile().toString());
            if(!editor.commit())throw new IOException();
            queueWidgets490();
            if(cloudOwner48){baselineLocal491();if(!applyingCloud491&&ownerSyncReady491)cloudHandler48.post(()->sendPending491());}
        } catch(Exception e){blocked36=true;MagicLiveWidgets.block(this,uid48);log36("save",e);dialog4().setTitle("Ошибка сохранения").setMessage("Проверь свободное место. Работа остановлена для защиты базы.").setCancelable(false).setPositiveButton("Закрыть",(d,w)->finish()).show();throw new IllegalStateException(e);}
    }

    private void savePeriod() {
        prefs().edit()
            .putString("period", period)
            .putLong("customStart", customStart)
            .putLong("customEnd", customEnd)
            .apply();
    }

    private int dp(int n) {
        return Math.round(n *
            getResources().getDisplayMetrics().density);
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private LinearLayout horizontal() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    private final class InfoText499 extends TextView {
        private boolean copyDown;
        private float startX,startY;
        InfoText499(){super(MainActivity.this);}
        @Override public boolean onTouchEvent(MotionEvent e){
            if(!copyAllowed499(this)||isTextSelectable()||getText()==null||getText().toString().trim().isEmpty()){copyDown=false;return super.onTouchEvent(e);}
            switch(e.getActionMasked()){
                case MotionEvent.ACTION_DOWN:copyDown=true;startX=e.getX();startY=e.getY();return true;
                case MotionEvent.ACTION_MOVE:if(Math.abs(e.getX()-startX)>dp(8)||Math.abs(e.getY()-startY)>dp(8))copyDown=false;return true;
                case MotionEvent.ACTION_UP:boolean copy=copyDown&&e.getX()>=0&&e.getY()>=0&&e.getX()<getWidth()&&e.getY()<getHeight();copyDown=false;if(copy)performClick();return true;
                case MotionEvent.ACTION_CANCEL:case MotionEvent.ACTION_POINTER_DOWN:copyDown=false;return true;
                default:return true;
            }
        }
        @Override public boolean performClick(){if(copyAllowed499(this)&&!isTextSelectable())return copyValue499(getText());return super.performClick();}
    }
    private TextView text(String value, int size, boolean bold) {
        TextView t = new InfoText499();
        t.setText(value);
        t.setTextSize(studioText423(size));
        t.setTextColor(DARK);
        t.setPadding(0, dp(2), 0, dp(2));

        t.setTypeface(Typeface.create(bold ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
        t.setLetterSpacing(size>=22 ? -0.018f : 0f);
        t.setIncludeFontPadding(false);

        return t;
    }

    private TextView muted(String value, int size) {
        TextView t = text(value, size, false);
        t.setTextColor(MUTED);
        return t;
    }

    private Button button(String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(WHITE);
        b.setTextSize(14);
        b.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        b.setLetterSpacing(0f);
        b.setElevation(0);
        b.setStateListAnimator(null);
        b.setMinHeight(dp(44));
        b.setBackground(shape(Studio423.primary(studioAccent423), MagicDesign.BUTTON_RADIUS));
        feedback47(b);
        b.setOnClickListener(v -> action.run());

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, dp(44));

        p.setMargins(0, dp(4), 0, dp(4));
        b.setLayoutParams(p);

        return b;
    }

    private Button secondary(String label, Runnable action) {
        Button b = button(label, action);
        b.setBackground(shape(studioSecondary423(), MagicDesign.BUTTON_RADIUS));
        b.setTextColor(BLUE);
        return b;
    }

    private LinearLayout card(LinearLayout parent) {
        LinearLayout c = vertical();

        c.setPadding(dp(MagicDesign.CARD_HORIZONTAL), dp(MagicDesign.CARD_VERTICAL), dp(MagicDesign.CARD_HORIZONTAL), dp(MagicDesign.CARD_VERTICAL));
        c.setBackground(shape(surface, MagicDesign.CARD_RADIUS));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);

        p.setMargins(0, dp(4), 0, dp(4));
        parent.addView(c, p);

        return c;
    }

    private String money(double n) {
        String pattern = Math.abs(n - Math.rint(n)) < 0.000001
            ? "%,.0f ₽" : "%,.2f ₽";

        return String.format(
            new Locale("ru", "RU"), pattern, n);
    }

    // 4.4.3: display only; accounting continues to use received(o).
    private LinearLayout orderAmounts442(JSONObject o) {
        double gross = balanceValue497(o,"price");
        double net = balanceValue497(o,"reward");
        LinearLayout amounts = vertical();
        amounts.setGravity(Gravity.END);
        amounts.setPadding(dp(6), 0, 0, 0);
        TextView profit = text("Чистый доход: " + balanceLabel497(net,"reward"), 17, true);
        profit.setGravity(Gravity.END);
        profit.setTextColor(net < 0 ? RED : DARK);
        TextView paid = muted("Общий доход: " + balanceLabel497(gross,"price"), 11);
        paid.setGravity(Gravity.END);
        amounts.addView(profit, new LinearLayout.LayoutParams(-1, -2));
        amounts.addView(paid, new LinearLayout.LayoutParams(-1, -2));
        return amounts;
    }

    private String orderNumber(JSONObject o) {
        return String.format(
            Locale.ROOT, "№ %04d", o.optLong("id", 0));
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }

    private void hideKeyboard() {
        View v = getCurrentFocus();

        if (v != null) {
            InputMethodManager manager =
                (InputMethodManager)
                getSystemService(INPUT_METHOD_SERVICE);

            if (manager != null) {
                manager.hideSoftInputFromWindow(
                    v.getWindowToken(), 0);
            }

            v.clearFocus();
        }
    }

    // 4.6.6: navigation snapshots contain UI state only, never order data.
    private final ArrayDeque<Nav466> history466=new ArrayDeque<>();
    private ScrollView orderScroll466;
    private boolean captureChatList186;
    private class Nav466 {
        final boolean chatListOrigin=captureChatList186;
        final String tab=page, client=selectedClient, settings=settings39, search=searchQuery, cs=clientSearch, f=filter, sort=sort34, per=period, q=query443, cat=expenseCategory42;
        final String worker=workerFilter495;
        final boolean warranty=warrantyScreen, expense=expenseScreen42, detail=detail443, home=homeDetail458;
        final long orderId=navOrderId466(detailOrder451);
        final int y=orderScroll466==null?0:orderScroll466.getScrollY(), ef=filter443, es=sort443, clientSort=clientSort44();
        final long[] range=range443==null?null:range443.clone();
        final long from=expenseFrom42,to=expenseTo42;
    }
    private long navOrderId466(int index){JSONObject o=orders.optJSONObject(index);return o==null?-1:o.optLong("id",-1);}
    private int navOrderIndex466(long id){if(id<0)return -1;for(int i=0;i<orders.length();i++){JSONObject o=orders.optJSONObject(i);if(o!=null&&o.optLong("id",-1)==id&&!deleted401(o))return i;}return -1;}
    private void push466(){
        rememberList41();rememberScroll4();
        if(history466.size()>=100){history466.removeFirst();if(returnDepth4141>=0)returnDepth4141=Math.max(0,returnDepth4141-1);}
        history466.addLast(new Nav466());
    }
    private boolean pop466(){
        if(history466.isEmpty())return false;
        Nav466 n=history466.removeLast();
        while(n.orderId>=0&&navOrderIndex466(n.orderId)<0&&!history466.isEmpty())n=history466.removeLast();
        final int restoreY=n.y;
        hideKeyboard();rememberList41();rememberScroll4();list41=null;mainScroll=null;orderScroll466=null;
        workerFilter495=n.worker;page=n.tab;selectedClient=n.client;settings39=n.settings;searchQuery=n.search;clientSearch=n.cs;filter=n.f;sort34=n.sort;period=n.per;
        warrantyScreen=n.warranty;expenseScreen42=n.expense;detail443=n.detail;homeDetail458=n.home;detailOrder451=navOrderIndex466(n.orderId);
        query443=n.q;filter443=n.ef;sort443=n.es;range443=n.range;expenseCategory42=n.cat;expenseFrom42=n.from;expenseTo42=n.to;
        prefs().edit().putString("filter34",filter).putString("sort34",sort34).putInt("clientSort44",n.clientSort).apply();savePeriod();
        editing=false;motionBack47=true;render();
        if(detailOrder451>=0&&orderScroll466!=null)restoreScroll196(orderScroll466,restoreY);
        if(n.chatListOrigin&&cloudAllowed48&&!blocked36)openMessenger411();
        return true;
    }
    private String returnChat4141="",returnAccount4141="";
    private int returnDepth4141=-1;
    private boolean returnNew4141;
    private int returnChatY466,returnChatLimit466=40;
    private String pendingChatScrollRoom466="";
    private int pendingChatScrollY466=-1;
    private void rememberChat4141(boolean create){returnChat4141=chatRoom411;returnAccount4141=uid48;returnDepth4141=history466.size();returnNew4141=create;returnChatY466=nearBottom415()?-1:chatScroll411.getScrollY();returnChatLimit466=chatLimit411;}
    private boolean restoreChat4141(){if(returnChat4141.isEmpty())return false;String room=returnChat4141,account=returnAccount4141;returnChat4141="";returnAccount4141="";returnDepth4141=-1;returnNew4141=false;if(!account.equals(uid48)||!cloudAllowed48||blocked36)return false;openMessenger411();if(chatNames411.containsKey(room)){pendingChatScrollRoom466=room;pendingChatScrollY466=returnChatY466;openChatRoom411(room);}return true;}
    private void exitEditor4141(){hideKeyboard();render();if(returnNew4141)restoreChat4141();}
    private int detailOrder451=-1;
    private String originPage451="", originClient451="";
    private void openOrder451(int index){
        JSONObject o=orders.optJSONObject(index);if(o==null)return;if(deleted401(o)){archiveDialog401(o);return;}
        push466();originPage451=page;originClient451=selectedClient;detailOrder451=index;render();
    }
    private void closeOrder451(){if(!returnChat4141.isEmpty()&&!returnNew4141&&history466.size()<=returnDepth4141+1){if(!pop466()){detailOrder451=-1;render();}if(restoreChat4141())return;}if(pop466())return;detailOrder451=-1;page=originPage451.isEmpty()?"Заказы":originPage451;selectedClient=originClient451;editing=false;render();}
    
    private void white452(View v){if(v instanceof TextView){TextView t=(TextView)v;int c=t.getCurrentTextColor();t.setTextColor(c==RED?0xffffb8b2:c==MUTED?0xffc7d7ef:0xffffffff);}else if(v instanceof android.view.ViewGroup){android.view.ViewGroup g=(android.view.ViewGroup)v;for(int i=0;i<g.getChildCount();i++)white452(g.getChildAt(i));}}
    private void line452(LinearLayout p){View v=new View(this);v.setBackgroundColor(darkMode?0xff394353:0xffe4e9f0);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(1));lp.setMargins(0,dp(6),0,dp(6));p.addView(v,lp);}
    private String count452(int n){int a=n%100,b=n%10;return n+" "+(a>=11&&a<=14?"заказов":b==1?"заказ":b>=2&&b<=4?"заказа":"заказов");}
    
    // 4.5.6 Apple Contacts: isolated order detail presentation.
    private int link456(){return studioAccent423==0?(darkMode?0xff64aaff:0xff007aff):BLUE;}
    private TextView center456(String value,int size,boolean bold){TextView t=text(value,size,bold);t.setGravity(Gravity.CENTER);return t;}
    private void value456(LinearLayout p,String label,String value,boolean link){
        if(value.trim().isEmpty())return;
        if(p.getChildCount()>0)line454(p);
        p.addView(muted(label,13));TextView t=text(value,16,false);if(link)t.setTextColor(link456());p.addView(t);
    }
    private void orderInfo4144(LinearLayout panel,int kind,String label,String value,boolean link){
        String actual=value==null?"":value.trim();
        line454(panel);LinearLayout row=horizontal();row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(0,dp(5),0,dp(5));
        NavIcon icon=new NavIcon(kind,BLUE);LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(dp(21),dp(21));ip.rightMargin=dp(12);row.addView(icon,ip);
        LinearLayout labels=vertical();labels.addView(muted(label,12));TextView v=text(actual.isEmpty()?"Не указано":actual,16,false);if(link&&!actual.isEmpty())v.setTextColor(link456());if(actual.isEmpty())v.setTextColor(MUTED);labels.addView(v);row.addView(labels,new LinearLayout.LayoutParams(0,-2,1));
        if(!actual.isEmpty()){NavIcon copy=new NavIcon(7,MUTED);copy.setPadding(dp(9),dp(9),dp(9),dp(9));FrameLayout target=new FrameLayout(this);target.addView(copy,new FrameLayout.LayoutParams(dp(19),dp(19),Gravity.CENTER));copy.setPadding(0,0,0,0);target.setContentDescription("Копировать: "+label);target.setFocusable(true);target.setOnClickListener(w->copyValue499(actual));row.addView(target,new LinearLayout.LayoutParams(dp(44),dp(44)));}
        panel.addView(row);
    }
    private void action456(LinearLayout row,String label,int kind,Runnable action){
        LinearLayout tile=vertical();tile.setGravity(Gravity.CENTER);tile.setPadding(dp(2),dp(7),dp(2),dp(7));tile.setMinimumHeight(dp(64));tile.setBackground(shape(surface,12));
        tile.addView(new NavIcon(kind,link456()),new LinearLayout.LayoutParams(dp(24),dp(24)));TextView caption=center456(label,11,false);caption.setTextColor(link456());tile.addView(caption,new LinearLayout.LayoutParams(-1,-2));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(2),0,dp(2),0);row.addView(tile,lp);tile.setContentDescription(label);tile.setFocusable(true);tile.setOnClickListener(v->action.run());
    }
    // 4.27.5 Magic Express: prioritize visit time, contacts and fault; keep all legacy actions.
    private void expressCopy475(LinearLayout row,String label,String value){
        if(value.trim().isEmpty())return;
        FrameLayout target=new FrameLayout(this);target.addView(new NavIcon(7,MUTED),new FrameLayout.LayoutParams(dp(19),dp(19),Gravity.CENTER));
        target.setContentDescription("Копировать: "+label);target.setFocusable(true);target.setOnClickListener(v->copyValue499(value));row.addView(target,new LinearLayout.LayoutParams(dp(44),dp(44)));
    }
    private void expressRow475(LinearLayout parent,int icon,String label,String value,int size,boolean blue){
        LinearLayout r=horizontal();r.setGravity(Gravity.CENTER_VERTICAL);
        NavIcon image=new NavIcon(icon,BLUE);LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(dp(22),dp(22));ip.rightMargin=dp(9);r.addView(image,ip);
        TextView t=text(value.trim().isEmpty()?"Не указано":value,size,true);if(value.trim().isEmpty())t.setTextColor(MUTED);else if(blue)t.setTextColor(link456());
        t.setContentDescription(label+": "+t.getText());r.addView(t,new LinearLayout.LayoutParams(0,-2,1));expressCopy475(r,label,value);parent.addView(r,new LinearLayout.LayoutParams(-1,-2));
    }
    private boolean canFinish475(JSONObject o){
        return o!=null&&cloudAllowed48&&!blocked36&&!deleted401(o)&&can48("ordersEdit")&&(isActive(o.optString("status"))||"Выполнен".equals(o.optString("status")))&&(cloudOwner48||"Выполнен".equals(o.optString("status"))||right495("editStatus495"));
    }
    private static String orderKey432(JSONObject o){String k=o.optString("cloudId49");return k.isEmpty()?"local_"+o.optLong("id",-1):k;}
    private boolean legacyPhotoAccess432(){return cloudAllowed48&&localReady48&&!blocked36&&!uid48.isEmpty()&&can48("ordersEdit")&&current493(uid48,accessEpoch493);}
    private File legacyPhotoDir432(JSONObject o){return new File(new File(getFilesDir(),"live_photos499"),sha48(uid48+"/"+orderKey432(o)));}
    private boolean canStartRepair432(JSONObject o){return o!=null&&!deleted401(o)&&localReady48&&!blocked36&&can48("ordersEdit")&&(cloudOwner48||right495("editStatus495"))&&MagicSimpleRepair432.canStart(o.optString("status"));}
    private void startRepair432(int index,JSONObject o){
        if(!canStartRepair432(o)){toast("Заказ недоступен или статус изменился");return;}
        if(!cloudOwner48){
            String id=o.optString("cloudId49"),owner=o.optString("teamOwner494");long rev=o.optLong("teamRevision494",-1);
            if(id.isEmpty()||owner.isEmpty()||rev<1){toast("Обнови заявку из Firebase");return;}
            JSONObject pending=teamEntry494(id);
            if(pending!=null&&!"queued".equals(pending.optString("state"))){toast(teamState494(pending));if("rejected".equals(pending.optString("state")))editTeam494(id);else{nextTeamPoll494=0;pumpMaster494();}return;}
            saveTeamForm496(id,uid48,rev,owner,"В работе",o.optString("problem"),o.optString("notes"),new JSONObject());return;
        }
        try{recordStatus(o,"В работе");o.put("updatedAt",System.currentTimeMillis());save();render();toast("Статус обновлён");}catch(Exception e){toast("Не удалось изменить статус");}
    }
    private void showLegacyPhotos432(long id){JSONObject o=orders.optJSONObject(navOrderIndex466(id));if(!legacyPhotoAccess432()||o==null||deleted401(o))return;File[] photos=legacyPhotoDir432(o).listFiles((d,n)->n.endsWith(".jpg"));if(photos==null||photos.length==0)return;Arrays.sort(photos,Comparator.comparingLong(File::lastModified).reversed());String[] names=new String[photos.length];for(int i=0;i<photos.length;i++)names[i]="Фото · "+formatDate(new Date(photos[i].lastModified()),"dd.MM HH:mm");String account=uid48,key=orderKey432(o);dialog4().setTitle("Фото на этом телефоне").setItems(names,(d,w)->{JSONObject latest=orders.optJSONObject(navOrderIndex466(id));if(!legacyPhotoAccess432()||!account.equals(uid48)||latest==null||!key.equals(orderKey432(latest)))return;File f=photos[w];BitmapFactory.Options op=new BitmapFactory.Options();op.inJustDecodeBounds=true;BitmapFactory.decodeFile(f.getPath(),op);op.inSampleSize=1;while(Math.max(op.outWidth,op.outHeight)/op.inSampleSize>1600)op.inSampleSize*=2;op.inJustDecodeBounds=false;Bitmap bmp=BitmapFactory.decodeFile(f.getPath(),op);if(bmp==null){toast("Фото недоступно");return;}ImageView view=new ImageView(this);view.setAdjustViewBounds(true);view.setImageBitmap(bmp);dialog4().setTitle("Локальное фото").setView(view).setNegativeButton("Закрыть",null).setNeutralButton("Удалить",(a,b)->{JSONObject current=orders.optJSONObject(navOrderIndex466(id));if(legacyPhotoAccess432()&&account.equals(uid48)&&current!=null&&key.equals(orderKey432(current))&&f.delete())render();}).show();}).setNegativeButton("Закрыть",null).show();}


    private void renderOrder451(){
        JSONObject o=orders.optJSONObject(detailOrder451);if(o==null){closeOrder451();return;}
        editing=false;editorSave181=null;editorView181=null;editorTeamId181="";draftCapture=null;clearContactTarget();list41=null;mainScroll=null;
        final long orderId=o.optLong("id",-1);
        LinearLayout screen=vertical();screen.setBackgroundColor(BG);setContentView(screen);
        enterMotion47(screenMotion47(),screen);
        LinearLayout bar=horizontal();bar.setGravity(Gravity.CENTER_VERTICAL);bar.setPadding(dp(10),0,dp(10),0);
        Button back=action453("‹ Назад",()->closeOrder451());back.setTextColor(link456());bar.addView(back,new LinearLayout.LayoutParams(0,-2,1));
        TextView number=center456("Заказ "+orderNumber(o),14,true);bar.addView(number,new LinearLayout.LayoutParams(0,-2,1.3f));
        Button edit=action453("Изменить",()->editOrder(detailOrder451));edit.setTextColor(link456());edit.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);if(cloudOwner48||can48("ordersEdit"))bar.addView(edit,new LinearLayout.LayoutParams(0,-2,1));else bar.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));screen.addView(bar);
        ScrollView scroll=new ScrollView(this);orderScroll466=scroll;LinearLayout body=vertical();body.setPadding(dp(12),0,dp(12),dp(16));scroll.addView(body);screen.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        String address=o.optString("address").trim(),name=o.optString("name").trim(),device=o.optString("device").trim(),type=o.optString("type").trim(),status=o.optString("status"),phone=prettyPhones4(o.optString("phone"));
        if(phone.isEmpty())phone=o.optString("phone").trim();
        LinearLayout visit=card(body);compactCard4221(visit);LinearLayout top=horizontal();top.setGravity(Gravity.CENTER_VERTICAL);LinearLayout when=vertical();
        Date visitDate=parseDate(o.optString("date"));
        TextView visitLabel=muted(MagicDates.visitLabel478(visitDate,new Date(),TimeZone.getDefault()),13);visitLabel.setTag("orderVisitLabel478");when.addView(visitLabel);TextView time=text(visitDate==null?"—":formatDate(visitDate,"HH:mm"),30,true);time.setTextColor(BLUE);when.addView(time);top.addView(when,new LinearLayout.LayoutParams(0,-2,1));
        TextView st=orderStatusChip4143(status);st.setTextSize(studioText423(13));st.setMinHeight(dp(44));st.setOnClickListener(v->quickStatus(detailOrder451));top.addView(st,new LinearLayout.LayoutParams(-2,-2));visit.addView(top);line454(visit);
        expressRow475(visit,6,"Адрес",address,20,false);ArrayList<String> displayPhones430=phoneNumbers(phone);if(displayPhones430.isEmpty())expressRow475(visit,5,"Телефон",phone,16,true);else for(String n:displayPhones430)expressRow475(visit,5,"Телефон",n,16,true);
        LinearLayout contacts=horizontal();contacts.setGravity(Gravity.CENTER_VERTICAL);
        if(!o.optString("phone").trim().isEmpty()){Button call=button("Позвонить",()->callClient(o.optString("phone")));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(44),1);lp.rightMargin=dp(4);contacts.addView(call,lp);}
        if(!address.isEmpty()){Button map=secondary("Маршрут",()->openAddress(address));contacts.addView(map,new LinearLayout.LayoutParams(0,dp(44),1));}
        if(contacts.getChildCount()>0)visit.addView(contacts);
        LinearLayout fault=card(body);compactCard4221(fault);
        expressRow475(fault,11,"Тип техники",device,16,false);if(!type.isEmpty()){TextView service=muted(type,12);fault.addView(service);service.setOnClickListener(v->copyValue499(type));}
        fault.addView(muted("Причина обращения",12));expressRow475(fault,12,"Неисправность",o.optString("problem"),16,false);
        // Historical local photos are retained; no new repair session or camera action.
        File[] historical=legacyPhotoAccess432()?legacyPhotoDir432(o).listFiles((d,n)->n.endsWith(".jpg")):null;
        if(historical!=null&&historical.length>0)body.addView(secondary("Сохранённые фото · "+historical.length,()->showLegacyPhotos432(orderId)));
        if(canFinish475(o)){
            boolean done="Выполнен".equals(status);LinearLayout finish=card(body);compactCard4221(finish);finish.setBackground(shape(done?studioSecondary423():0xff176b3a,MagicDesign.CARD_RADIUS));
            LinearLayout r=horizontal();r.setGravity(Gravity.CENTER_VERTICAL);int fg=done?BLUE:0xffffffff;NavIcon tick=new NavIcon(8,fg);r.addView(tick,new LinearLayout.LayoutParams(dp(24),dp(24)));
            LinearLayout copy=vertical();copy.setPadding(dp(10),dp(3),dp(4),dp(3));TextView label=text(done?"Скорректировать работы":"Закрыть заказ",16,true);label.setTextColor(fg);copy.addView(label);TextView sub=text("Указать работы и стоимость",12,false);sub.setTextColor(fg);copy.addView(sub);r.addView(copy,new LinearLayout.LayoutParams(0,-2,1));TextView arrow=text("›",22,true);arrow.setTextColor(fg);r.addView(arrow);finish.addView(r);finish.setMinimumHeight(dp(54));finish.setContentDescription(label.getText());finish.setFocusable(true);finish.setOnClickListener(v->quickFinish475(orderId));
        }
        LinearLayout assignment=card(body);compactCard4221(assignment);LinearLayout a=horizontal();a.setGravity(Gravity.CENTER_VERTICAL);a.addView(muted("Исполнитель",13),new LinearLayout.LayoutParams(0,-2,1));String assignee=cloudOwner48?assignedLabel495(o):("Мастер".equals(chatOwnName411)?"Я (мастер)":chatOwnName411);TextView who=text(assignee+(cloudOwner48?" ›":""),15,true);who.setTextColor(BLUE);who.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);who.setMinHeight(dp(44));a.addView(who,new LinearLayout.LayoutParams(0,-2,1.5f));expressCopy475(a,"Исполнитель",assignee);assignment.addView(a);if(cloudOwner48){a.setFocusable(true);a.setOnClickListener(v->chooseMaster493(orderId));}else{JSONObject q=teamEntry494(o.optString("cloudId49"));assignment.addView(muted(teamState494(q),12));if(can48("ordersEdit")&&q!=null&&"rejected".equals(q.optString("state")))assignment.addView(secondary("Открыть черновик",()->editTeam494(o.optString("cloudId49"))));}
        if(relayAllowed4314(o,uid48,expressSession433)){
            final String relayAccount=uid48,relayKey=orderKey432(o);final int relaySession=expressSession433;
            assignment.addView(secondary("Передать заявку",()->openRelay4314(relayAccount,relaySession,orderId,relayKey)));
        }
        addClosure4243(assignment,o,0,false);
        
        if(cloudOwner48||balanceRight497("reward")||balanceRight497("price")||balanceRight497("cost")){LinearLayout fin=card(body);fin.setPadding(dp(10),dp(7),dp(10),dp(7));double gross=balanceValue497(o,"price"),cost=balanceValue497(o,"cost"),net=balanceValue497(o,"reward");
        fin.addView(muted(cloudOwner48?(isActive(status)?"Расчётный чистый доход":"Чистый доход"):(isActive(status)?"Расчётный заработок мастера":"Заработок мастера"),13));TextView netText=text(balanceLabel497(net,"reward"),30,true);netText.setTextColor(net<0?RED:net>0?GREEN:DARK);netText.setTextSize(studioText423(23));fin.addView(netText);line454(fin);
        LinearLayout totals=horizontal(),grossBox=vertical(),costBox=vertical();grossBox.addView(muted("Общий доход",13));grossBox.addView(text(balanceLabel497(gross,"price"),18,true));costBox.addView(muted("Расходы",13));TextView costText=text(balanceLabel497(cost,"cost"),18,true);costText.setTextColor(cost!=0?RED:DARK);costBox.addView(costText);totals.addView(grossBox,new LinearLayout.LayoutParams(0,-2,1));totals.addView(costBox,new LinearLayout.LayoutParams(0,-2,1));fin.addView(totals);
        if(!cloudOwner48&&balanceRight497("reward")&&balanceRight497("price")&&balanceRight497("cost")&&Double.isFinite(gross)&&Double.isFinite(cost)&&Double.isFinite(net)&&commissionPolicyVisible427(o)){line454(fin);financeLine451(fin,"Доля владельца",money(Math.max(0,gross-cost-net)),link456(),null);if(completed458(o)||refused(o)){Map<String,Object> policy=rewardPolicies498.get(policyKey498(o));Object raw=policy==null?null:policy.get("closed");if(raw instanceof Map)try{commissionApplied4271(fin,commissionJson4271((Map<?,?>)raw),tfCents(gross),tfCents(cost),policy.containsKey("override"));}catch(Exception ignored){}}}}
        String notes=o.optString("notes");if(!notes.trim().isEmpty()){LinearLayout works=card(body);value456(works,"Проделанные работы",notes,false);}
        if(cloudOwner48&&!tfMaster(o).isEmpty())tfOrderCard(body,o);
        LinearLayout actions=horizontal();action456(actions,"Копия",8,()->copy35(o));if(cloudOwner48){action456(actions,"Дубль",7,()->duplicateOrder(detailOrder451));action456(actions,"История",8,()->showHistory410(o));}action456(actions,"Напомнить",9,()->reminder35(o));body.addView(actions);
        LinearLayout info=card(body);compactCard4221(info);info.addView(text("Дополнительные сведения",15,true));
        orderInfo4144(info,2,"Имя клиента",name,false);
        if(cloudOwner48)orderInfo4144(info,1,"Источник клиента",o.optString("source"),false);
        if(status.equals("Ожидает запчасти"))value456(info,"Состояние","Ожидают запчасти",false);
        if(!page.equals("Клиенты")||selectedClient.isEmpty()){
            if(info.getChildCount()>0)line454(info);LinearLayout row=horizontal();row.setGravity(Gravity.CENTER_VERTICAL);row.setMinimumHeight(dp(48));TextView label=text("Карточка клиента",16,false);label.setTextColor(link456());row.addView(label,new LinearLayout.LayoutParams(0,-2,1));row.addView(muted("›",22));row.setFocusable(true);row.setOnClickListener(v->{push466();detailOrder451=-1;page="Клиенты";selectedClient=clientKey(o);warrantyScreen=false;render();});info.addView(row);
        }
        if(info.getChildCount()==0)body.removeView(info);
        if(reportAvailable175(o)){final long id=o.optLong("id",-1);body.addView(secondary("Отправить отчёт клиенту",()->previewClientReport175(id)));}
        if(refused(o)){LinearLayout refusal=card(body);value456(refusal,"Причина отказа",o.optString("refusalReason"),false);value456(refusal,"Комментарий",o.optString("refusalComment"),false);if(refusal.getChildCount()==0)body.removeView(refusal);}
        long reminder=MagicSmartReminder.manualTime(this,o.optLong("id"));if(reminder>0){LinearLayout rem=card(body);value456(rem,"Напоминание",formatDate(new Date(reminder),"dd.MM.yyyy HH:mm"),false);}
    }
    // Dedicated completion dialog. No order mutation until the existing save pipeline accepts the form.
    private void quickFinish475(long id){
        int index=navOrderIndex466(id);JSONObject old=orders.optJSONObject(index);
        if(!canFinish475(old)){toast("Закрытие недоступно: проверь статус и права");return;}
        final boolean master=!cloudOwner48,done="Выполнен".equals(old.optString("status"));
        final String account=uid48,snapshot=old.toString(),teamId=old.optString("cloudId49"),owner=old.optString("teamOwner494");
        final long rev=old.optLong("teamRevision494",-1);
        final JSONObject prior=master?teamEntry494(teamId):null;
        final String priorSnapshot=prior==null?"":prior.toString();
        if(master&&(teamId.isEmpty()||owner.isEmpty()||rev<0)){toast("Сначала получи актуальную заявку из облака");return;}
        if(prior!=null&&!"queued".equals(prior.optString("state"))){
            toast(teamState494(prior));if("rejected".equals(prior.optString("state")))editTeam494(teamId);return;
        }
        final boolean notesWrite=!master||right495("editNotes495"),priceWrite=!master||tfRight496("tfEditPrice496"),costWrite=!master||tfRight496("tfEditCost496");
        final boolean priceRead=balanceRight497("price"),costRead=balanceRight497("cost"),rewardRead=balanceRight497("reward");
        // Magic Express Sheet: anchored to the bottom, with an independently scrolling body.
        // Use a tracked Dialog rather than a new Activity, preserving the current order and speech input.
        final Dialog dialog=new HapticDialog4231(this,darkMode?R.style.MagicDialogDark:R.style.MagicDialogLight);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout shell=vertical();GradientDrawable sheet=shape(BG,24);
        sheet.setCornerRadii(new float[]{dp(24),dp(24),dp(24),dp(24),0,0,0,0});shell.setBackground(sheet);
        LinearLayout header=vertical();header.setPadding(dp(14),dp(7),dp(14),dp(4));
        View handle=new View(this);handle.setBackground(shape(darkMode?0xff64646b:0xffc6c8ce,2));LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(dp(34),dp(4));hp.gravity=Gravity.CENTER_HORIZONTAL;hp.bottomMargin=dp(6);header.addView(handle,hp);
        header.addView(text(done?"Корректировка работ":"Закрытие заказа",19,true));
        header.addView(muted(orderNumber(old)+" · "+old.optString("address",old.optString("name")),12));shell.addView(header);
        LinearLayout panel=vertical();panel.setPadding(dp(10),0,dp(10),dp(3));
        // Magic Finish Pro: one work editor, one financial card, persistent footer.
        LinearLayout works=card(panel);compactCard4221(works);
        LinearLayout finance=card(panel);compactCard4221(finance);
        LinearLayout amounts=orderRow4221(finance);
        LinearLayout priceCol=orderColumn4221(amounts,1,false);
        EditText price=orderField4221(priceCol,"Взято с клиента, ₽",master?"":old.optBoolean("priceSpecified",old.has("price")&&!old.isNull("price"))?old.optString("price"):"",false);
        EditText expense=orderField4221(orderColumn4221(amounts,1,true),"Расходы, ₽",master?"":old.optString("expense","0"),false);
        price.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);expense.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
        LinearLayout priceField=(LinearLayout)price.getParent();priceField.removeView(price);
        LinearLayout paymentRow=horizontal();paymentRow.setGravity(Gravity.CENTER_VERTICAL);priceField.addView(paymentRow,new LinearLayout.LayoutParams(-1,-2));
        paymentRow.addView(price,new LinearLayout.LayoutParams(0,dp(44),1));
        TextView paymentMode=text("✎",20,true);paymentMode.setTextColor(BLUE);paymentMode.setGravity(Gravity.CENTER);paymentMode.setBackground(shape(soft455(0),9));paymentMode.setFocusable(true);
        LinearLayout.LayoutParams modeParams=new LinearLayout.LayoutParams(dp(44),dp(44));modeParams.leftMargin=dp(4);paymentRow.addView(paymentMode,modeParams);paymentMode.setVisibility(View.GONE);
        line454(finance);LinearLayout netRow=horizontal();netRow.setGravity(Gravity.CENTER_VERTICAL);TextView netLabel=muted(master?"Заработок мастера":"Чистый доход",13);netRow.addView(netLabel,new LinearLayout.LayoutParams(0,-2,1));TextView result=text("—",23,true);result.setGravity(Gravity.END);netRow.addView(result,new LinearLayout.LayoutParams(0,-2,1));finance.addView(netRow);
        if(!master&&!tfMaster(old).isEmpty()&&!uid48.equals(tfMaster(old)))finance.addView(muted("До распределения",11));
        final String[] baseline={"",""};
        java.util.function.BooleanSupplier dialogLive=()->dialog.isShowing()&&account.equals(uid48)&&cloudAllowed48&&!blocked36&&master!=cloudOwner48;
        if(master){
            tfPrepareInput496(price,baseline,0,teamId,rev,"price","tfViewPrice496","tfEditPrice496",prior,dialogLive);
            tfPrepareInput496(expense,baseline,1,teamId,rev,"cost","tfViewCost496","tfEditCost496",prior,dialogLive);
        }
        LinearLayout notesCard=vertical();
        EditText notes=orderField4221(notesCard,"Список проделанных работ",old.optString("notes"),true);
        final WorkFinance4222 workEditor=notesWrite&&priceWrite?new WorkFinance4222(works,price,notes,master,index,old,true):null;
        // The structured work rows are the canonical editor. The optional text field contains only unpriced notes.
        if(workEditor!=null){
            TextView notesLabel=(TextView)((LinearLayout)notesCard.getChildAt(0)).getChildAt(0);notesLabel.setText("Дополнительный текст");
            notes.setHint("Комментарий или работы без отдельной цены");
            Button more=secondary("Текст +",()->{});more.setTextSize(12);more.setMinHeight(dp(44));more.setMinimumHeight(dp(44));more.setPadding(dp(4),0,dp(4),0);
            LinearLayout.LayoutParams moreParams=new LinearLayout.LayoutParams(dp(72),dp(44));moreParams.leftMargin=dp(4);workEditor.quickActions435.addView(more,moreParams);
            LinearLayout notesLine=(LinearLayout)notes.getParent();View mic=notesLine.getChildAt(1);notesLine.removeView(mic);LinearLayout.LayoutParams micParams=new LinearLayout.LayoutParams(dp(44),dp(44));micParams.leftMargin=dp(4);workEditor.quickActions435.addView(mic,micParams);
            LinearLayout section=(LinearLayout)workEditor.quickActions435.getParent();section.addView(notesCard,section.indexOfChild(workEditor.quickActions435)+1);
            boolean expandNotes=!notes.getText().toString().trim().isEmpty();notesCard.setVisibility(expandNotes?View.VISIBLE:View.GONE);more.setText(expandNotes?"Текст −":"Текст +");
            more.setOnClickListener(v->{boolean show=notesCard.getVisibility()!=View.VISIBLE;notesCard.setVisibility(show?View.VISIBLE:View.GONE);more.setText(show?"Текст −":"Текст +");});
            mic.setOnClickListener(v->{if(!dialogLive.getAsBoolean()||!workEditor.allowed())return;notesCard.setVisibility(View.VISIBLE);more.setText("Текст −");startVoice43(notes);});
        }else{works.addView(notesCard);if(!notesWrite)lockForm496(notesCard);}
        final Button commit=button(done?"Сохранить":"Закрыть заказ",()->{});
        // Existing reward policy is used for both roles; unknown or invalid amounts are not presented as zero.
        Runnable preview=()->{try{
            if(workEditor!=null){workEditor.observePayment435();paymentMode.setVisibility(workEditor.hasWork()?View.VISIBLE:View.GONE);paymentMode.setText(workEditor.manualPayment435?"Авто":"✎");paymentMode.setTextSize(workEditor.manualPayment435?11:20);paymentMode.setContentDescription(workEditor.manualPayment435?"Рассчитать по работам":"Изменить полученную сумму");}
            boolean valid=workEditor==null||!workEditor.pending;
            double v;if(!valid)v=Double.NaN;else if(master){boolean changed=!price.getText().toString().equals(baseline[0])||!expense.getText().toString().equals(baseline[1]);v=changed?calculatedReward498(old,price.length()==0?Double.NaN:number(price),expense.length()==0?Double.NaN:number(expense)):balanceValue497(old,"reward");}else v=price.getText().toString().trim().isEmpty()||expense.getText().toString().trim().isEmpty()?Double.NaN:number(price)-number(expense);
            result.setText(master&&!rewardRead?"Скрыто":balanceMoney497(v));result.setTextColor(Double.isNaN(v)?MUTED:v<0?RED:GREEN);
            String label=done?"Сохранить":"Закрыть заказ";
            if(valid&&(priceRead||priceWrite)&&!price.getText().toString().trim().isEmpty())label+=" · "+money(number(price));commit.setText(label);
        }catch(Exception e){result.setText("—");result.setTextColor(MUTED);commit.setText(done?"Сохранить":"Закрыть заказ");}};
        TextWatcher watch=new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){preview.run();}public void afterTextChanged(Editable e){}};
        price.addTextChangedListener(watch);expense.addTextChangedListener(watch);if(workEditor!=null){workEditor.onRowsChanged=preview;notes.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){if(workEditor.pending){workEditor.apply(false);preview.run();}}public void afterTextChanged(Editable e){}});paymentMode.setOnClickListener(v->{if(!dialogLive.getAsBoolean()||!workEditor.allowed())return;workEditor.togglePayment435();preview.run();if(workEditor.manualPayment435){price.requestFocus();price.setSelection(price.length());}});}preview.run();
        if(done)panel.addView(muted("Дата закрытия и сохранённая ставка не изменятся.",11));
        ScrollView sc=new ScrollView(this);sc.setFillViewport(false);sc.addView(panel);shell.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        // Footer is outside the scroll view, including when the keyboard resizes the window.
        LinearLayout footer=horizontal();footer.setBackgroundColor(surface);footer.setPadding(dp(10),dp(5),dp(10),dp(8));
        Button cancel=secondary("Отмена",()->dialog.dismiss());cancel.setTextSize(13);cancel.setMinimumHeight(dp(44));cancel.setPadding(dp(6),0,dp(6),0);footer.addView(cancel,new LinearLayout.LayoutParams(0,-2,1));
        commit.setTextColor(WHITE);commit.setTextSize(14);commit.setMinimumHeight(dp(44));commit.setPadding(dp(6),dp(4),dp(6),dp(4));commit.setBackground(shape(0xff176b3a,12));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,-2,2.5f);cp.leftMargin=dp(7);footer.addView(commit,cp);shell.addView(footer);
        shell.setFocusableInTouchMode(true);shell.requestFocus();dialog.setContentView(shell);dialog.setCanceledOnTouchOutside(false);dialogMotion47(dialog);
        if(master)teamDialogs493.add(dialog);
        dialog.setOnDismissListener(d->{teamDialogs493.remove(dialog);if(voiceTarget43==notes)voiceTarget43=null;});
        Window window=dialog.getWindow();if(window!=null){window.setBackgroundDrawableResource(android.R.color.transparent);window.setGravity(Gravity.BOTTOM);window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN|WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);}
        dialog.show();if(window!=null)window.setLayout(-1,-2);
        final boolean[] saving={false};
        commit.setOnClickListener(v->{
            if(saving[0])return;
            int current=navOrderIndex466(id);JSONObject latest=orders.optJSONObject(current);JSONObject pending=master?teamEntry494(teamId):null;
            if(!dialogLive.getAsBoolean()||!canFinish475(latest)||!snapshot.equals(latest.toString())||!priorSnapshot.equals(pending==null?"":pending.toString())||notesWrite!=(!master||right495("editNotes495"))||priceWrite!=(!master||tfRight496("tfEditPrice496"))||costWrite!=(!master||tfRight496("tfEditCost496"))||priceRead!=balanceRight497("price")||costRead!=balanceRight497("cost")||rewardRead!=balanceRight497("reward")){
                dialog.dismiss();toast("Заказ или права изменились. Открой карточку заново");return;
            }
            if(workEditor!=null&&!workEditor.apply(true))return;
            String workText=notesWrite?(workEditor==null?notes.getText().toString():workEditor.finishNotes435()):latest.optString("notes");
            if(notesWrite&&workText.trim().isEmpty()){toast("Укажи проделанные работы");return;}
            if(priceWrite&&price.getText().toString().trim().isEmpty()){toast("Укажи стоимость заказа (0, если бесплатно)");price.requestFocus();return;}
            if(costWrite&&expense.getText().toString().trim().isEmpty()){toast("Укажи расходы (0, если их нет)");expense.requestFocus();return;}
            if(workText.length()>TEAM_TEXT494){toast("Слишком длинный список работ");return;}
            try{
                if(master){
                    JSONObject patch=new JSONObject();EditText[] fields={price,expense};boolean[] write={priceWrite,costWrite};
                    for(int i=0;i<fields.length;i++){String raw=fields[i].getText().toString().trim();if(write[i]&&!raw.isEmpty()){long cents=tfInputCents496(raw);if(baseline[i].isEmpty()||cents!=tfInputCents496(baseline[i]))patch.put(TF_EDIT_FIELDS496[i],cents);}}
                    saving[0]=true;dialog.dismiss();detailOrder451=current;saveTeamForm496(teamId,account,rev,owner,"Выполнен",latest.optString("problem"),workText,patch);
                }else{
                    double gross=number(price),cost=number(expense);JSONObject changed=new JSONObject(latest.toString());
                    changed.put("price",gross);changed.put("priceSpecified",true);changed.put("expense",cost);changed.put("notes",workText);changed.remove("workDraft4222");
                    recordStatus(changed,"Выполнен");changed.put("updatedAt",System.currentTimeMillis());
                    saving[0]=true;orders.put(current,changed);try{save();}catch(Exception e){orders.put(current,latest);throw e;}
                    dialog.dismiss();detailOrder451=current;hideKeyboard();render();toast(done?"Работы сохранены":"Заказ закрыт");
                }
            }catch(Exception e){saving[0]=false;toast("Не удалось сохранить. Проверь стоимость и расходы");}
        });
    }
    private boolean reportAvailable175(JSONObject o){
        return cloudAllowed48&&!blocked36&&o!=null&&!deleted401(o)&&completed458(o)&&balanceRight497("price")&&Double.isFinite(balanceValue497(o,"price"));
    }
    private String clientReport175(JSONObject o){
        return MagicClientReport.create(orderNumber(o),o.optString("notes"),money(balanceValue497(o,"price")));
    }
    private void previewClientReport175(long id){
        JSONObject order=orders.optJSONObject(navOrderIndex466(id));
        if(!reportAvailable175(order)){toast("Отчёт недоступен: проверь статус заказа и право просмотра цены");return;}
        final String account=uid48,original=clientReport175(order);
        LinearLayout panel=vertical();panel.setPadding(dp(16),dp(4),dp(16),dp(8));
        panel.addView(muted("Проверь текст и убери внутренние заметки перед отправкой. Клиент увидит только этот текст.",13));
        EditText preview=new EditText(this);styleInput(preview);preview.setGravity(Gravity.TOP|Gravity.START);preview.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);preview.setMinLines(4);preview.setMaxLines(12);preview.setText(original);panel.addView(preview,new LinearLayout.LayoutParams(-1,-2));
        AlertDialog dialog=dialog4().setTitle("Отчёт клиенту").setView(panel).setNegativeButton("Отмена",null).setPositiveButton("Отправить",null).create();
        dialog.show();dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            JSONObject latest=orders.optJSONObject(navOrderIndex466(id));
            if(!account.equals(uid48)||!reportAvailable175(latest)||!original.equals(clientReport175(latest))){dialog.dismiss();toast("Заказ или права изменились. Открой отчёт заново");return;}
            String value=preview.getText().toString().trim();if(value.isEmpty()){toast("Отчёт пуст");return;}
            Intent share=new Intent(Intent.ACTION_SEND);share.setType("text/plain");share.putExtra(Intent.EXTRA_TEXT,value);
            try{startActivity(Intent.createChooser(share,"Отправить отчёт клиенту"));dialog.dismiss();}catch(android.content.ActivityNotFoundException e){toast("Нет приложения для отправки");}
        });
    }
    // 4.10.0 Magic History: immutable owner-only event documents, one per committed edit.
    private CollectionReference historyRef410(DocumentReference order){return order.collection("history410");}
    private Map<String,Object> historyBase410(String actor,long revision,String source){
        Map<String,Object> h=new HashMap<>();h.put("actor",actor);h.put("revision",revision);h.put("source",source);h.put("at",FieldValue.serverTimestamp());return h;
    }
    private Map<String,Object> ownerHistory410(JSONObject before,JSONObject after,String actor,long revision){
        Map<String,Object> h=historyBase410(actor,revision,"owner");
        if(before==null&&after==null)return null;
        if(before==null){h.put("created",true);if(after!=null){h.put("statusAfter",after.optString("status"));h.put("assignmentAfter",historyAssignee410(after,uid48));h.put("priceAfter",tfCents(refused(after)?received(after):after.optDouble("price",0)));h.put("costAfter",tfCents(after.optDouble("expense",0)));}return h;}
        if(after==null){h.put("removed",true);return h;}
        if(deleted401(before)!=deleted401(after))h.put(deleted401(after)?"archived":"restored",true);
        if(!before.optString("status").equals(after.optString("status"))){h.put("statusBefore",before.optString("status"));h.put("statusAfter",after.optString("status"));}
        if(!before.optString("assignedUid493").equals(after.optString("assignedUid493"))){h.put("assignmentBefore",historyAssignee410(before,uid48));h.put("assignmentAfter",historyAssignee410(after,uid48));}
        long bp=tfCents(refused(before)?received(before):before.optDouble("price",0)),ap=tfCents(refused(after)?received(after):after.optDouble("price",0)),bc=tfCents(before.optDouble("expense",0)),ac=tfCents(after.optDouble("expense",0));
        if(bp!=ap){h.put("priceBefore",bp);h.put("priceAfter",ap);}
        if(bc!=ac){h.put("costBefore",bc);h.put("costAfter",ac);}
        if(!before.optString("problem").equals(after.optString("problem")))h.put("problemChanged",true);
        if(!before.optString("notes").equals(after.optString("notes")))h.put("notesChanged",true);
        for(String k:new String[]{"name","phone","address","device","type","date","source"})if(!before.optString(k).equals(after.optString(k))){h.put("detailsChanged",true);break;}
        Map<String,Object> changes=new LinkedHashMap<>();
        for(String k:new String[]{"name","phone","address","type","device","problem","date","status","notes"}){
            String a=before.optString(k,""),b=after.optString(k,"");
            if(!a.equals(b))changes.put(k,Arrays.asList(a.length()>160?a.substring(0,160)+"…":a,b.length()>160?b.substring(0,160)+"…":b));
        }
        if(before.optLong("completedAt",0)!=after.optLong("completedAt",0))changes.put("completedAt",Arrays.asList(before.optLong("completedAt",0),after.optLong("completedAt",0)));
        if(!changes.isEmpty())h.put("changes274",changes);
        return h.size()==4?null:h;
    }
    private String historyAssignee410(JSONObject o,String owner){String id=o.optString("assignedUid493");return id.isEmpty()?"Не назначен":id.equals(owner)?"Владелец":o.optString("assignedName493",id);}
    private String historyActor410(String id){if(uid48.equals(id))return "Владелец";DocumentSnapshot u=profiles495.get(id);if(u!=null)return masterName495(u);for(int i=0;i<orders.length();i++){JSONObject o=orders.optJSONObject(i);if(o!=null&&id.equals(o.optString("assignedUid493"))&&!o.optString("assignedName493").isEmpty())return o.optString("assignedName493");}return "Мастер · "+shortUid48(id);}
    private void showHistory410(JSONObject o){
        if(!cloudOwner48||!cloudAllowed48)return;
        String id=o.optString("cloudId49"),account=uid48;if(id.isEmpty()){toast("История появится после синхронизации заказа");return;}
        ScrollView scroll=new ScrollView(this);LinearLayout content=vertical();content.setPadding(dp(16),dp(8),dp(16),dp(12));scroll.addView(content);
        AlertDialog dlg=dialog4().setTitle("История заказа "+orderNumber(o)).setView(scroll).setPositiveButton("Закрыть",null).create();
        dlg.show();
        CollectionReference ref=historyRef410(db48.collection("ownerData").document(account).collection("orders").document(id));
        loadHistory410(ref,content,dlg,account,null);
    }
    private void loadHistory410(CollectionReference ref,LinearLayout content,AlertDialog dlg,String account,DocumentSnapshot cursor){
        TextView loading=muted("Загрузка истории…",13);content.addView(loading);
        Query q=ref.orderBy("revision",Query.Direction.DESCENDING).limit(30);if(cursor!=null)q=q.startAfter(cursor);
        q.get(Source.SERVER).addOnCompleteListener(t->{
            if(!dlg.isShowing()||!cloudOwner48||!cloudAllowed48||!account.equals(uid48)||isDestroyed())return;
            content.removeView(loading);
            if(!t.isSuccessful()){content.addView(muted("Не удалось загрузить историю. Проверь интернет и правила Firebase.",13));Button retry=secondary("Повторить",()->{content.removeAllViews();loadHistory410(ref,content,dlg,account,null);});content.addView(retry);return;}
            java.util.List<DocumentSnapshot> docs=t.getResult().getDocuments();
            if(docs.isEmpty()&&cursor==null)content.addView(muted("Нет записей. История ведётся с версии 4.10.0 после синхронизации.",14));
            for(DocumentSnapshot d:docs){
                LinearLayout c=card(content);String actor=d.getString("actor");Timestamp at=d.getTimestamp("at");
                TextView who=text(historyActor410(actor==null?"":actor),16,true);c.addView(who);if(actor!=null&&!actor.isEmpty()&&!account.equals(actor)&&!profiles495.containsKey(actor)){db48.collection("users").document(actor).get(Source.SERVER).addOnSuccessListener(u->{if(dlg.isShowing()&&cloudOwner48&&cloudAllowed48&&account.equals(uid48)&&u.exists()){profiles495.put(actor,u);who.setText(masterName495(u));}});}c.addView(muted(at==null?"Время уточняется":formatDate(at.toDate(),"dd.MM.yyyy HH:mm"),12));
                if(Boolean.TRUE.equals(d.getBoolean("created")))c.addView(text("Заказ создан",15,true));
                if(Boolean.TRUE.equals(d.getBoolean("removed")))c.addView(text("Заказ удалён",15,true));
                if(Boolean.TRUE.equals(d.getBoolean("archived")))c.addView(text("Заказ в архиве",15,true));
                if(Boolean.TRUE.equals(d.getBoolean("restored")))c.addView(text("Заказ восстановлен",15,true));
                String a=d.getString("statusBefore"),b=d.getString("statusAfter");if(b!=null&&!Objects.equals(a,b))value456(c,"Статус",a==null?b:a+" → "+b,false);
                a=d.getString("assignmentBefore");b=d.getString("assignmentAfter");if(b!=null)value456(c,"Исполнитель",a==null?b:a+" → "+b,false);
                for(String k:new String[]{"price","cost"}){Long old=d.getLong(k+"Before"),now=d.getLong(k+"After");if(now!=null)value456(c,k.equals("price")?"Стоимость":"Расходы",old==null?tfMoney(now):tfMoney(old)+" → "+tfMoney(now),false);}
                if(Boolean.TRUE.equals(d.getBoolean("problemChanged")))c.addView(text("Изменена неисправность",14,false));
                if(Boolean.TRUE.equals(d.getBoolean("notesChanged")))c.addView(text("Изменены проделанные работы",14,false));
                if(Boolean.TRUE.equals(d.getBoolean("detailsChanged")))c.addView(text("Изменены данные заказа",14,false));
                if("master".equals(d.getString("source"))&&Objects.equals(d.getString("statusBefore"),d.getString("statusAfter"))&&!Boolean.TRUE.equals(d.getBoolean("problemChanged"))&&!Boolean.TRUE.equals(d.getBoolean("notesChanged"))&&d.getLong("priceAfter")==null&&d.getLong("costAfter")==null)c.addView(muted("Сохранение без видимых изменений",13));
            }
            if(docs.size()==30){final DocumentSnapshot last=docs.get(docs.size()-1);Button more=secondary("Показать ещё",()->{});more.setOnClickListener(v->{content.removeView(more);loadHistory410(ref,content,dlg,account,last);});content.addView(more);}
        });
    }
    private void financeLine451(LinearLayout parent,String label,String value,int color,Runnable action){LinearLayout row=horizontal();row.setMinimumHeight(dp(action==null?28:48));row.setGravity(Gravity.CENTER_VERTICAL);row.addView(muted(label,13),new LinearLayout.LayoutParams(0,-2,1));TextView amount=text(value+(action==null?"":"  ›"),15,true);amount.setMaxLines(2);amount.setGravity(Gravity.END);amount.setTextColor(color);row.addView(amount);if(action!=null)row.setOnClickListener(v->action.run());parent.addView(row);}
    private void render() {
        if(!preparing473)queueWidgets490();
        cancelSwipe192();
        if(chatOpen411()&&chatSnapshot411!=null&&!chatRoom411.isEmpty())drawChatMessages411(false);
        if(!cloudAllowed48){showCloudGate48(cloudTitle48.isEmpty()?"Мастер PRO":cloudTitle48,cloudMessage48.isEmpty()?"Требуется проверка доступа":cloudMessage48);return;}
        if(suppressMotion471&&detailOrder451<0){
            SwipePage473 prepared=takeHandoff195(page);if(prepared!=null){attachPage499(prepared);return;}
        }
        if(!preparing473&&!tabRender499)invalidate473();
        if(detailOrder451>=0){renderOrder451();return;}
        if(!page.equals("Финансы"))expenseScreen42=false;
        if(!inTrash403())trashSelected403.clear();
        if(!page.equals("Клиенты")||!selectedClient.isEmpty())selectedClients411.clear();
        if(!page.equals("Настройки")||!settings39.equals("Удалённые клиенты"))trashClients411.clear();
        if(!page.equals("Заказы")||warrantyScreen)selected401.clear();
        rememberList41(); list41=null; if(searchTask41!=null){handler41.removeCallbacks(searchTask41);searchTask41=null;} groups4=null; rememberScroll4(); renderedKey4=viewKey4();
        dailyAmount = null; dailyProfit444 = null; dailyDate = null; homeDate393 = null; recentHome392 = null;
        editing = false;
        editorSave181=null;editorView181=null;editorTeamId181="";
        draftCapture=null;
        clearContactTarget();

        root = vertical();
        studioRoot423(root);
        if(!preparing473)setContentView(root);

        LinearLayout header = vertical();
        header.setPadding(dp(14), dp(6), dp(14), dp(6));



        if(!preparing473&&main421())rememberWork186();
        String title = page;
        if(page.equals("Финансы")&&expenseScreen42)title=detail443?"Расходы за период":"Расходы";

        if (page.equals("Клиенты") &&
            !selectedClient.isEmpty()) {
            title = "";
        }



        if(page.equals("Настройки") && !settings39.isEmpty()) title=settings39.startsWith("tf496/")?(settings39.contains("/terms/")?"Условия оплаты":"Финансы мастера"):settings39.startsWith("team496/")?teamTitle496():settings39.equals("Управление доступом")?"Мои мастера":settings39;
        if(page.equals("Главная") && !warrantyScreen){
            header.addView(profileHeader186("Мастер PRO",cloudOwner48?"Владелец":"Мастер",false));
            String month468=new SimpleDateFormat("LLLL yyyy",new Locale("ru","RU")).format(new Date());
            TextView monthTitle468=text(month468.substring(0,1).toUpperCase(new Locale("ru","RU"))+month468.substring(1),24,true);
            header.addView(monthTitle468,new LinearLayout.LayoutParams(-1,-2));
            homeDate393=muted(homeDateText393(),12);header.addView(homeDate393,new LinearLayout.LayoutParams(-1,dp(28)));
        } else if(workPage186(page)&&!warrantyScreen&&selectedClient.isEmpty()){
            header.addView(profileHeader186("Работа",null,false));
            header.addView(workSelector186());
            if(selecting401()||selectingClients411()){
                boolean clients=selectingClients411();TextView count=text("Выбрано: "+(clients?selectedClients411.size():selected401.size()),13,true);count.setTextColor(BLUE);count.setGravity(Gravity.CENTER);
                count.setContentDescription("Выбрать все видимые записи");count.setOnClickListener(v->{if(clients)selectedClients411.addAll(visibleClients411);else selected401.addAll(visible401);render();});header.addView(count,new LinearLayout.LayoutParams(-1,dp(36)));
            }
        } else if(page.equals("Клиенты")&&!selectedClient.isEmpty()){header.setPadding(0,0,0,0);}
        else if(page.equals("Финансы")&&!expenseScreen42){header.addView(profileHeader186(title,null,false));}
        else if(page.equals("Настройки")&&settings39.isEmpty()){
            LinearLayout r=horizontal();r.setGravity(Gravity.CENTER_VERTICAL);r.addView(chatTool415(4,"Назад",()->onBackPressed()),new LinearLayout.LayoutParams(dp(44),dp(44)));r.addView(text(title,24,true),new LinearLayout.LayoutParams(0,-2,1));header.addView(r);
        } else if(page.equals("Настройки")&&settings39.startsWith("team496/master/")){header.setPadding(0,0,0,0);header.setVisibility(View.GONE);}
        else if(page.equals("Настройки")&&settings39.equals("Управление доступом")){
            LinearLayout teamBar=horizontal();teamBar.setGravity(Gravity.CENTER_VERTICAL);
            Button back=action453("‹ Настройки",()->onBackPressed());back.setTextColor(link456());back.setTextSize(13);back.setPadding(0,0,dp(8),0);teamBar.addView(back,new LinearLayout.LayoutParams(-2,dp(44)));
            TextView teamTitle=text(title,21,true);teamTitle.setGravity(Gravity.CENTER_VERTICAL);teamBar.addView(teamTitle,new LinearLayout.LayoutParams(0,-2,1));header.addView(teamBar);
        } else if(page.equals("Настройки")&&settings39.startsWith("team496/"))header.addView(center456(title,24,true),new LinearLayout.LayoutParams(-1,-2));
        else if(page.equals("Настройки")&&systemCenter434()){LinearLayout r=horizontal();View back=chatTool415(4,"Назад",()->onBackPressed());r.addView(back,new LinearLayout.LayoutParams(dp(40),dp(44)));r.addView(text(title,22,true),new LinearLayout.LayoutParams(0,-2,1));header.addView(r);}
        else header.addView(text(title,24,true));
        root.addView(header);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        mainScroll=scroll;

        content = vertical();
        content.setPadding(dp(12), 0, dp(12), dp(12));
        scroll.addView(content);

        FrameLayout body402=new FrameLayout(this); body421=body402;
        body402.addView(scroll,new FrameLayout.LayoutParams(-1,-1));
        root.addView(body402,new LinearLayout.LayoutParams(-1,0,1));

        {
            switch (page) {
                case "Заказы":
                    orderList();
                    break;

                case "Клиенты":
                    if(!can48("clientsView")){empty(content,"Просмотр клиентов закрыт владельцем лицензии.");}
                    else if (selectedClient.isEmpty()) {
                        clients();
                    } else {
                        clientDetails(selectedClient);
                    }
                    break;

                case "Финансы":
                    if(cloudOwner48&&can48("financeView"))finance();
                    else if(!cloudOwner48&&(tfRight496("tfEarn496")||tfRight496("tfViewPrice496")||tfRight496("tfViewCost496")))finance();
                    else empty(content,"Раздел «Финансы» недоступен для этой лицензии.");
                    break;

                case "Настройки":
                    settings();
                    break;

                default:
                    dashboard();
            }
        }

        if(selecting401()||selectingClients411()){
            if(list41==null)content.setPadding(dp(12),0,dp(12),dp(88));
            View remove=new DeleteIcon402();
            GradientDrawable circle=new GradientDrawable(); circle.setShape(GradientDrawable.OVAL); circle.setColor(0xffc62828);
            remove.setBackground(circle); remove.setElevation(dp(6)); remove.setContentDescription(selectingClients411()?"Удалить выбранных клиентов: "+selectedClients411.size():"Удалить выбранные заказы: "+selected401.size());
            remove.setOnClickListener(v->{if(selectingClients411())changeClients411(selectedClients411,false);else delete401(selected401);}); remove.setFocusable(true);
            FrameLayout.LayoutParams fab=new FrameLayout.LayoutParams(dp(56),dp(56),Gravity.BOTTOM|Gravity.RIGHT); fab.setMargins(dp(16),0,dp(16),dp(16)); body402.addView(remove,fab);
        }
        installTop421(body402);
        addNavigation();
        if(!preparing473){syncMini4212();renderedStamp499=main421()?new PageStamp499():null;showUndo();enterMotion47(screenMotion47(),header,body402);schedule473();}
        final int y=scroll4.getOrDefault(renderedKey4,0); if(!preparing473&&mainScroll==scroll)restoreScroll196(scroll,y);
    }

    private class DeleteIcon402 extends View {
        private final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
        DeleteIcon402(){super(MainActivity.this);}
        @Override protected void onDraw(Canvas c){
            super.onDraw(c); c.save(); c.translate(getWidth()/2f,getHeight()/2f); float scale=dp(26)/24f; c.scale(scale,scale); c.translate(-12,-12);
            pen.setColor(Color.WHITE); pen.setStyle(Paint.Style.STROKE); pen.setStrokeWidth(1.9f); pen.setStrokeCap(Paint.Cap.ROUND); pen.setStrokeJoin(Paint.Join.ROUND);
            c.drawLine(3,6,21,6,pen); c.drawLine(9,3,15,3,pen); c.drawLine(9,3,9,6,pen); c.drawLine(15,3,15,6,pen);
            c.drawRoundRect(5,6,19,21,2,2,pen); c.drawLine(10,10,10,17,pen); c.drawLine(14,10,14,17,pen); c.restore();
        }
    }

    // Magic Navigation: keep existing route IDs and permission checks; group them only in the UI.
    private void switchFromChats190(String tab){
        int direction=Integer.compare(navIndex191(tab),navIndex191("Чаты"));
        if(suppressMotion471){switch421(tab,false);closeChatList186();return;}
        // switch421 already animates normal transitions. Suppress its animation and run exactly one.
        boolean old=suppressMotion471;suppressMotion471=true;
        try{switch421(tab,false);closeChatList186();}finally{suppressMotion471=old;}
        mainMotion190(direction);
    }
    private void closeChatList186(){Dialog d=messenger411;if(d!=null&&d.isShowing()&&chatRoom411.isEmpty())d.dismiss();}
    private LinearLayout profileHeader186(String title,String subtitle,boolean fromChat){
        LinearLayout row=horizontal();row.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout avatar=new FrameLayout(this);avatar.setBackground(shape(darkMode?0xff293e60:0xffe1eafa,22));
        View glyph=new NavIcon(2,link456());avatar.addView(glyph,new FrameLayout.LayoutParams(dp(25),dp(25),Gravity.CENTER));avatar.addView(new AvatarImage187(ownAvatarKey187()),new FrameLayout.LayoutParams(-1,-1));
        avatar.setContentDescription("Профиль и настройки");avatar.setFocusable(true);feedback47(avatar);avatar.setOnClickListener(v->settingsFrom187(fromChat));
        row.addView(avatar,new LinearLayout.LayoutParams(dp(44),dp(44)));
        LinearLayout labels=vertical();labels.setPadding(dp(10),0,dp(4),0);labels.addView(text(title,20,true));if(subtitle!=null)labels.addView(muted(subtitle,12));row.addView(labels,new LinearLayout.LayoutParams(0,-2,1));
        return row;
    }
    private LinearLayout workSelector186(){
        LinearLayout row=horizontal();row.setPadding(dp(3),dp(3),dp(3),dp(3));row.setBackground(shape(darkMode?0xff38383a:0xffe5e8ef,18));
        for(String route:new String[]{"Заказы","Клиенты"}){
            boolean selected=route.equals(page),allowed=!"Клиенты".equals(route)||can48("clientsView");
            TextView t=center456(route,14,selected);t.setGravity(Gravity.CENTER);t.setTextColor(selected?link456():MUTED);if(selected)t.setBackground(shape(surface,15));t.setSelected(selected);t.setEnabled(allowed);if(!allowed)t.setAlpha(.45f);
            t.setContentDescription(route+(allowed?"":" — доступ закрыт"));t.setOnClickListener(v->{if(!"Клиенты".equals(route)||can48("clientsView"))switch421(route,false);});row.addView(t,new LinearLayout.LayoutParams(0,dp(42),1));
        }return row;
    }
    private LinearLayout navigation186(boolean fromChat){
        LinearLayout nav=horizontal();nav.setBackgroundColor(surface);nav.setPadding(dp(3),dp(3),dp(3),dp(3));nav.setGravity(Gravity.CENTER_VERTICAL);
        nav.setTag(NAV_TAG191);nav.setOnDragListener((v,e)->navDragEvent191(nav,e));
        for(String tab:navOrder191()){
            final boolean create="Создать".equals(tab),chat="Чаты".equals(tab);boolean selected=fromChat?chat:!create&&navRoute186(page).equals(tab);
            final int kind="Главная".equals(tab)?0:"Работа".equals(tab)?1:3;
            LinearLayout item=vertical();item.setGravity(Gravity.CENTER);item.setPadding(0,dp(4),0,dp(4));item.setMinimumHeight(dp(56));item.setSelected(selected);if(selected)item.setBackground(shape(studioAccent423==0?(darkMode?0xff293e60:0xffe5ecfa):studioSecondary423(),12));
            boolean allowed=!create||(cloudOwner48&&can48("ordersCreate"));
            FrameLayout slot=new FrameLayout(this);item.addView(slot,new LinearLayout.LayoutParams(-1,dp(40)));
            if(create){FrameLayout plus=new FrameLayout(this);plus.setBackground(shape(allowed?(studioAccent423==0?BLUE:Studio423.primary(studioAccent423)):(darkMode?0xff414145:0xffd6d9df),15));View g=new NavIcon(13,allowed?WHITE:MUTED);plus.addView(g,new FrameLayout.LayoutParams(dp(25),dp(25),Gravity.CENTER));slot.addView(plus,new FrameLayout.LayoutParams(dp(40),dp(40),Gravity.CENTER));}
            else if(chat){NoticeIcon4973 icon=new NoticeIcon4973(5,selected?BLUE:MUTED);icon.setTag("mp_chat411");icon.count(chatUnread411());slot.addView(icon,new FrameLayout.LayoutParams(dp(36),dp(36),Gravity.CENTER));}
            else slot.addView(new NavIcon(kind,selected?BLUE:MUTED),new FrameLayout.LayoutParams(dp(24),dp(24),Gravity.CENTER));
            TextView label=text(tab,10,selected||create);label.setTextColor(selected||(create&&allowed)?BLUE:MUTED);label.setGravity(Gravity.CENTER);item.addView(label);item.setContentDescription(tab+(allowed?"":" — доступно владельцу"));item.setFocusable(true);feedback47(item);
            item.setOnClickListener(v->{if(!cloudAllowed48||blocked36||editing)return;if(create&&(!cloudOwner48||!can48("ordersCreate"))){toast("Создание заказов доступно владельцу");return;}if(fromChat&&chat)return;if(fromChat&&!create){switchFromChats190(tab);return;}if(fromChat)closeChatList186();if(create)editOrder(-1);else switch421(tab,false);});
            item.setTag(navItemTag191(tab));item.setOnLongClickListener(v->startNavDrag191(nav,item,tab));
            nav.addView(item,new LinearLayout.LayoutParams(0,-2,1));
        }return nav;
    }
    private void addNavigation(){root.addView(navigation186(false));}
    private String navItemTag191(String tab){return NAV_TAG191+":"+tab;}
    private final class NavDrag191 {
        final LinearLayout nav;final View item;final String tab,account=uid48;final List<String> original=navOrder191();
        int target;boolean saved;
        NavDrag191(LinearLayout nav,View item,String tab){this.nav=nav;this.item=item;this.tab=tab;target=original.indexOf(tab);}
        boolean valid(LinearLayout view){return nav==view&&view.isAttachedToWindow()&&cloudAllowed48&&!blocked36&&!editing&&!account.isEmpty()&&account.equals(uid48)&&original.equals(navOrder191());}
    }
    private boolean startNavDrag191(LinearLayout nav,View item,String tab){
        if(!cloudAllowed48||blocked36||editing||uid48.isEmpty()||!nav.isAttachedToWindow())return true;
        NavDrag191 drag=new NavDrag191(nav,item,tab);
        if(drag.target<0)return true;
        // A local-only drag: no message data and no global drag flags.
        if(item.startDragAndDrop(ClipData.newPlainText("Мастер PRO",""),new View.DragShadowBuilder(item),drag,0)){
            tracking421=false;gestureOrigin194="";copyTarget499=null;
            studioHaptics4231.pulse(item,StudioHaptics4231.ACTION);
        }else toast("Удерживайте вкладку и переместите её");
        return true;
    }
    private void resetNavPreview191(LinearLayout nav){for(int i=0;i<nav.getChildCount();i++){View v=nav.getChildAt(i);v.animate().cancel();v.setTranslationX(0f);v.setAlpha(1f);}}
    private int navSlot191(LinearLayout nav,float x){return MagicNavOrder.slot(x,nav.getPaddingLeft(),nav.getWidth()-nav.getPaddingLeft()-nav.getPaddingRight(),nav.getChildCount());}
    private void previewNav191(NavDrag191 drag,int target){
        LinearLayout nav=drag.nav;drag.target=target;int from=drag.original.indexOf(drag.tab);
        for(int i=0;i<nav.getChildCount();i++){
            View v=nav.getChildAt(i);v.animate().cancel();
            if(v==drag.item){v.setAlpha(.22f);v.setTranslationX((target-from)*v.getWidth());continue;}
            v.setAlpha(1f);float dx=from<target&&i>from&&i<=target?-v.getWidth():from>target&&i>=target&&i<from?v.getWidth():0;
            if(motionEnabled47())v.animate().translationX(dx).setDuration(100).start();else v.setTranslationX(dx);
        }
    }
    private void applyNavOrder191(View tree){
        if(tree==null)return;View match=tree.findViewWithTag(NAV_TAG191);if(!(match instanceof LinearLayout))return;LinearLayout nav=(LinearLayout)match;
        resetNavPreview191(nav);for(String tab:navOrder191()){View child=nav.findViewWithTag(navItemTag191(tab));if(child!=null&&child.getParent()==nav)nav.bringChildToFront(child);}
        nav.requestLayout();nav.invalidate();
    }
    private void refreshNavOrder191(){
        applyNavOrder191(root);
        if(messenger411!=null&&messenger411.isShowing()&&chatRoom411.isEmpty())applyNavOrder191(messenger411.findViewById(android.R.id.content));
    }
    private boolean navDragEvent191(LinearLayout nav,DragEvent event){
        if(!(event.getLocalState() instanceof NavDrag191))return false;NavDrag191 drag=(NavDrag191)event.getLocalState();
        if(drag.nav!=nav)return false;
        switch(event.getAction()){
            case DragEvent.ACTION_DRAG_STARTED:return drag.valid(nav);
            case DragEvent.ACTION_DRAG_ENTERED:if(!drag.valid(nav))return false;previewNav191(drag,drag.original.indexOf(drag.tab));return true;
            case DragEvent.ACTION_DRAG_LOCATION:if(!drag.valid(nav))return false;int target=navSlot191(nav,event.getX());if(target!=drag.target)previewNav191(drag,target);return true;
            case DragEvent.ACTION_DRAG_EXITED:resetNavPreview191(nav);drag.target=-1;return true;
            case DragEvent.ACTION_DROP:
                if(!drag.valid(nav)||event.getX()<0||event.getX()>=nav.getWidth()||event.getY()<0||event.getY()>=nav.getHeight())return false;
                List<String> reordered=MagicNavOrder.move(drag.original,drag.tab,navSlot191(nav,event.getX()));
                if(!reordered.equals(drag.original)){
                    navPrefs191().edit().putString(navKey191(),MagicNavOrder.encode(reordered)).apply();drag.saved=true;invalidate473();
                    // Refresh both navigation surfaces even if the dialog is closed before drag-end.
                    nav.post(()->{if(drag.account.equals(uid48))refreshNavOrder191();});
                }return true;
            case DragEvent.ACTION_DRAG_ENDED:
                resetNavPreview191(nav);if(drag.saved&&drag.account.equals(uid48)){refreshNavOrder191();toast("Порядок вкладок сохранён");}return true;
            default:return false;
        }
    }

    private class NavIcon extends View {

        final int kind, color;
        final Paint p = new Paint(3);

        NavIcon(int k, int c) {
            super(MainActivity.this);
            kind = k;
            color = c;
        }

        @Override
        protected void onDraw(Canvas c) {
            super.onDraw(c);

            c.save();
            c.scale(getWidth() / 24f, getHeight() / 24f);

            p.setColor(color);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(1.8f);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);

            Path path = new Path();
            if(studioFilled423&&(kind==0||kind==1||kind==2||kind==3)){
                p.setStyle(Paint.Style.FILL);
                if(kind==0){path.moveTo(2,11);path.lineTo(12,2);path.lineTo(22,11);path.lineTo(19,11);path.lineTo(19,22);path.lineTo(15,22);path.lineTo(15,15);path.lineTo(9,15);path.lineTo(9,22);path.lineTo(5,22);path.lineTo(5,11);path.close();c.drawPath(path,p);}
                else if(kind==1){c.drawRoundRect(4,4,20,22,2,2,p);c.drawRoundRect(8,2,16,6,2,2,p);p.setColor(surface);for(int y=9;y<=17;y+=4)c.drawRoundRect(8,y,16,y+1.6f,1,1,p);}
                else if(kind==2){c.drawCircle(12,7,4,p);c.drawRoundRect(4,13,20,22,4,4,p);}
                else {c.drawRoundRect(4,12,8,21,1,1,p);c.drawRoundRect(10,4,14,21,1,1,p);c.drawRoundRect(16,8,20,21,1,1,p);}
                c.restore();return;
            }

            switch (kind) {
                case 0:
                    path.moveTo(3, 11);
                    path.lineTo(12, 3);
                    path.lineTo(21, 11);
                    path.moveTo(5, 10);
                    path.lineTo(5, 21);
                    path.lineTo(19, 21);
                    path.lineTo(19, 10);
                    path.moveTo(10, 21);
                    path.lineTo(10, 15);
                    path.lineTo(14, 15);
                    path.lineTo(14, 21);
                    c.drawPath(path, p);
                    break;

                case 1:
                    c.drawRoundRect(5, 4, 19, 21, 2, 2, p);
                    c.drawLine(9, 3, 15, 3, p);

                    for (int y = 9; y <= 17; y += 4) {
                        c.drawLine(9, y, 15, y, p);
                    }
                    break;

                case 2:
                    c.drawCircle(12, 7, 4, p);
                    c.drawRoundRect(4, 14, 20, 22, 4, 4, p);
                    break;

                case 3:
                    c.drawLine(3, 21, 21, 21, p);
                    c.drawLine(6, 18, 6, 12, p);
                    c.drawLine(12, 18, 12, 5, p);
                    c.drawLine(18, 18, 18, 9, p);
                    break;

                case 5:
                    path.moveTo(5, 3); path.lineTo(9, 3); path.lineTo(11, 8); path.lineTo(8, 10);
                    path.quadTo(10, 15, 14, 16); path.lineTo(16, 13); path.lineTo(21, 15);
                    path.lineTo(21, 19); path.quadTo(20, 22, 16, 21); path.quadTo(3, 17, 3, 6);
                    path.close(); c.drawPath(path, p); break;
                case 6:
                    path.moveTo(12, 22); path.cubicTo(9, 18, 4, 13, 4, 9);
                    path.cubicTo(4, 0, 20, 0, 20, 9); path.cubicTo(20, 13, 15, 18, 12, 22);
                    c.drawPath(path, p); c.drawCircle(12, 9, 3, p); break;
                case 7:
                    c.drawRoundRect(8, 8, 21, 21, 2, 2, p);
                    path.moveTo(16, 5); path.lineTo(16, 3); path.lineTo(3, 3); path.lineTo(3, 16); path.lineTo(5, 16);
                    c.drawPath(path, p); break;
                case 8:
                    c.drawRoundRect(5, 5, 19, 22, 2, 2, p);
                    c.drawRoundRect(8, 2, 16, 7, 2, 2, p);
                    c.drawLine(8, 11, 16, 11, p);
                    c.drawLine(8, 15, 16, 15, p);
                    break;
                case 11:
                    c.drawRoundRect(3,3,21,16,2,2,p);c.drawLine(12,16,12,21,p);c.drawLine(7,21,17,21,p);break;
                case 12:
                    c.drawCircle(12,12,9,p);c.drawLine(12,6,12,13,p);c.drawCircle(12,17,0.8f,p);break;
                case 13:
                    c.drawLine(5,12,19,12,p);c.drawLine(12,5,12,19,p);break;
                case 10:
                    c.drawCircle(12,12,9,p);c.drawLine(7,12,17,12,p);c.drawLine(12,7,12,17,p);break;
                case 9:
                    path.moveTo(4, 17); path.lineTo(6, 14); path.lineTo(6, 9);
                    path.cubicTo(6, 1, 18, 1, 18, 9); path.lineTo(18, 14);
                    path.lineTo(20, 17); path.close(); c.drawPath(path, p);
                    c.drawArc(9, 17, 15, 22, 0, 180, false, p);
                    break;
                default:
                    c.drawCircle(12, 12, 7, p);
                    c.drawCircle(12, 12, 3, p);

                    for (int a = 0; a < 8; a++) {
                        double r = a * Math.PI / 4;

                        c.drawLine(
                            (float)(12 + 7 * Math.cos(r)),
                            (float)(12 + 7 * Math.sin(r)),
                            (float)(12 + 10 * Math.cos(r)),
                            (float)(12 + 10 * Math.sin(r)), p);
                    }
            }

            c.restore();
        }
    }

    private boolean isActive(String status) {
        return !MagicClosure4243.isClosed(status);
    }

    // Older orders have no recorded completion time; use their order date.
    

    private int refusalEditIndex = -2;
    private boolean refused(JSONObject o) { return "Отказ от ремонта".equals(o.optString("status")); }
    private double received(JSONObject o) { return refused(o) ? o.optDouble("refusalPaid",0) : "Выполнен".equals(o.optString("status")) ? o.optDouble("price",0) : 0; }
    private void recordStatus(JSONObject o, String status) throws JSONException {
        long closedAt=MagicClosure4243.transition(o.optString("status"),status,o.optLong("completedAt",0),System.currentTimeMillis());
        if(closedAt>0)o.put("completedAt",closedAt);else o.remove("completedAt");
        if (!"Отказ от ремонта".equals(status)) { o.remove("refusalReason"); o.remove("refusalComment"); o.remove("refusalPaid"); }
        o.put("status", status);

    }

    private long[] monthRange468(){
        Calendar c=Calendar.getInstance(); c.setTimeInMillis(startOfDay(System.currentTimeMillis()));
        c.set(Calendar.DAY_OF_MONTH,1); long start=c.getTimeInMillis(); c.add(Calendar.MONTH,1);
        return new long[]{start,c.getTimeInMillis()};
    }
    private Totals42 monthTotals468(){
        return totals42(monthRange468(),null,Calendar.DAY_OF_YEAR,true);
    }
    private boolean monthOrder468(JSONObject o,long[] r){
        return o!=null&&!deleted401(o)&&matches42(effectiveDate441(o),r);
    }
    private int monthCount468(boolean active){
        long[] r=monthRange468(); int n=0;
        for(int i=0;i<orders.length();i++){JSONObject o=orders.optJSONObject(i);if(monthOrder468(o,r)&&(!active||isActive(o.optString("status"))))n++;}
        return n;
    }
    

    private TextView dailyAverage476;
    private void dashboard() {
        recentDay392=formatDate(new Date(),"dd.MM.yyyy"); dailyAverage476=null;
        if(homeVisible(1)&&(cloudOwner48||balanceRight497("reward")||balanceRight497("price")||balanceRight497("cost"))){
            Totals42 t=monthTotals468(); LinearLayout hero=vertical();hero.setPadding(dp(12),dp(8),dp(12),dp(12));content.addView(hero);
            LinearLayout banner=vertical();GradientDrawable pearl461=new GradientDrawable(GradientDrawable.Orientation.TL_BR,darkMode?new int[]{0xff363b48,0xff2d323e,0xff242833}:new int[]{0xffffffff,0xffedf0f8,0xffdce1f0});if(android.os.Build.VERSION.SDK_INT>=29)pearl461.setColors(darkMode?new int[]{0xff363b48,0xff2d323e,0xff242833}:new int[]{0xffffffff,0xffedf0f8,0xffdce1f0},new float[]{0f,0.55f,1f});pearl461.setCornerRadius(dp(32));banner.setBackground(pearl461);banner.setPadding(dp(12),dp(24),dp(12),dp(24));LinearLayout.LayoutParams bannerParams=new LinearLayout.LayoutParams(-1,-2);bannerParams.setMargins(-dp(12),0,-dp(12),dp(12));hero.addView(banner,bannerParams);
            TextView profitLabel459=muted("Чистый доход за месяц",14);profitLabel459.setGravity(Gravity.CENTER);profitLabel459.setTextColor(darkMode?0xffc7c7cc:0xff636366);banner.addView(profitLabel459,new LinearLayout.LayoutParams(-1,-2));dailyProfit444=text(balanceLabel497(t.profit(),"reward"),50,true);dailyProfit444.setGravity(Gravity.CENTER);dailyProfit444.setTextColor(t.profit()<0?RED:(darkMode?0xff6dd99a:GREEN));dailyProfit444.setMaxLines(2);dailyProfit444.setAutoSizeTextTypeUniformWithConfiguration(16,50,1,android.util.TypedValue.COMPLEX_UNIT_SP);banner.addView(dailyProfit444,new LinearLayout.LayoutParams(-1,dp(76)));
            LinearLayout columns=horizontal(),left=vertical(),right=vertical();columns.addView(left,new LinearLayout.LayoutParams(0,-2,1));columns.addView(right,new LinearLayout.LayoutParams(0,-2,1));hero.addView(columns);
            TextView revenueLabel459=muted("Общий доход",13);revenueLabel459.setGravity(Gravity.LEFT);left.addView(revenueLabel459,new LinearLayout.LayoutParams(-1,-2));dailyAmount=text(balanceLabel497(t.revenue,"price"),20,true);dailyAmount.setGravity(Gravity.LEFT);left.addView(dailyAmount,new LinearLayout.LayoutParams(-1,-2));TextView averageLabel476=muted("Средний чек",13);averageLabel476.setGravity(Gravity.RIGHT);right.addView(averageLabel476,new LinearLayout.LayoutParams(-1,-2));dailyAverage476=text(balanceLabel497(t.averageNet174(),"reward"),20,true);dailyAverage476.setGravity(Gravity.RIGHT);right.addView(dailyAverage476,new LinearLayout.LayoutParams(-1,-2));right.setMinimumHeight(dp(48));
            hero.setOnClickListener(v->{push466();page="Финансы";expenseScreen42=false;detail443=false;financeMonth173=Integer.MIN_VALUE;tfScope=0;financeSection173=0;period="Месяц";savePeriod();render();});
        }
        if(homeVisible(2)){LinearLayout stats=card(content);stats.setPadding(dp(12),dp(2),dp(12),dp(2));homeStat457(stats,"Активные заказы",monthCount468(true),4,"Активные");line454(stats);homeStat457(stats,"Всего заявок за месяц",monthCount468(false),9,"Все заказы");}
        if(homeVisible(5)){
            LinearLayout heading=horizontal();heading.setGravity(Gravity.CENTER_VERTICAL);heading.addView(text("Заказы за месяц",19,true),new LinearLayout.LayoutParams(0,-2,1));TextView all=text("Все  ›",14,true);all.setTextColor(link456());all.setGravity(Gravity.CENTER);all.setMinHeight(dp(44));all.setOnClickListener(v->openFilter35("Все заказы"));heading.addView(all);content.addView(heading);
            recentHome392=vertical();content.addView(recentHome392);fillRecentHome392();
        }
    }
    private void homeStat457(LinearLayout parent,String label,int count,int kind,String key){
        LinearLayout row=horizontal();row.setGravity(Gravity.CENTER_VERTICAL);row.setMinimumHeight(dp(48));row.addView(new HomeIcon393(kind,kind==5?GREEN:link456()),new LinearLayout.LayoutParams(dp(24),dp(24)));TextView name=text(label,15,false);name.setPadding(dp(8),0,dp(4),0);row.addView(name,new LinearLayout.LayoutParams(0,-2,1));row.addView(text(String.valueOf(count),20,true));row.addView(new HomeIcon393(8,MUTED),new LinearLayout.LayoutParams(dp(24),dp(24)));parent.addView(row);row.setOnClickListener(v->openFilter35(key));
    }

    private Date effectiveDate441(JSONObject o) {
        if(o==null)return null;
        if("Выполнен".equals(o.optString("status")) || refused(o)) {
            long t=o.optLong("completedAt",0);
            if(t>0)return new Date(t);
        }
        Date d=parseDate(o.optString("date"));
        if(d!=null)return d;
        long t=o.optLong("createdAt",0);
        return t>0?new Date(t):null;
    }
    private long effectiveTime441(JSONObject o){Date d=effectiveDate441(o);return d==null?Long.MIN_VALUE:d.getTime();}
    private String effectiveLabel441(JSONObject o){Date d=effectiveDate441(o);return d==null?o.optString("date"):formatDate(d,"dd.MM.yyyy HH:mm");}
    // Display the original order date separately from its saved closing time.
    
    private void addClosure4243(LinearLayout parent,JSONObject o,int inset,boolean centered){
        if(!MagicClosure4243.isClosed(o.optString("status")))return;
        long t=o.optLong("completedAt",0);
        TextView line=muted(t>0?"Закрытие: "+formatDate(new Date(t),"dd.MM.yyyy HH:mm"):"Дата закрытия не сохранена",11);
        line.setPadding(dp(inset),dp(3),0,dp(2));
        if(centered)line.setGravity(Gravity.CENTER);
        parent.addView(line,new LinearLayout.LayoutParams(-1,-2));
    }
    private long creation392(JSONObject o) {
        long t = o.optLong("createdAt", 0);
        if (t > 0) return t;
        Date d = parseDate(o.optString("date"));
        return d == null ? Long.MIN_VALUE : d.getTime();
    }

    
    private void fillRecentHome392(){
        long[] r=monthRange468(); ArrayList<Integer> indices=new ArrayList<>();
        for(int i=0;i<orders.length();i++)if(monthOrder468(orders.optJSONObject(i),r))indices.add(i);
        final Map<Integer,Long> times499=new HashMap<>();for(int i:indices)times499.put(i,effectiveTime441(orders.optJSONObject(i)));
        indices.sort((a,b)->Long.compare(times499.get(b),times499.get(a)));
        ArrayList<java.util.function.Consumer<LinearLayout>> rows=new ArrayList<>();
        String last="",today=formatDate(new Date(),"dd.MM.yyyy");
        for(int index:indices){Date d=effectiveDate441(orders.optJSONObject(index));String key=formatDate(d,"dd.MM.yyyy");
            if(!key.equals(last)){String label=(key.equals(today)?"Сегодня, ":"")+new SimpleDateFormat("d MMMM",new Locale("ru","RU")).format(d);rows.add(p->{TextView t=muted(label,13);t.setPadding(dp(4),dp(12),0,dp(4));p.addView(t);});last=key;}
            rows.add(p->homeOrder457(p,index));
        }
        if(rows.isEmpty())rows.add(p->{LinearLayout c=card(p);c.setGravity(Gravity.CENTER);c.setPadding(dp(12),dp(20),dp(12),dp(20));View icon=new HomeIcon393(5,GREEN);icon.setBackground(shape(darkMode?0xff203d30:0xffe5f3e9,32));c.addView(icon,new LinearLayout.LayoutParams(dp(56),dp(56)));c.addView(center456("Всё под контролем!",20,true));c.addView(center456("В этом месяце пока нет заказов.\nУдачного рабочего месяца!",14,false));});
        rows41(recentHome392,rows,"");
    }
    
    private TextView orderStatusChip4143(String status){
        int color=statusColor(status);
        TextView chip=text(status+" ▾",11,true);
        chip.setTextColor(color);
        chip.setBackground(shape((color&0xffffff)|(darkMode?0x30000000:0x18000000),MagicDesign.CHIP_RADIUS));
        chip.setPadding(dp(9),dp(5),dp(9),dp(5));
        chip.setGravity(Gravity.CENTER);
        chip.setMinHeight(dp(26));
        chip.setMaxWidth(dp(150));
        chip.setFocusable(true);
        chip.setContentDescription("Статус заказа: "+status+". Изменить статус");
        return chip;
    }
    private void homeOrder457(LinearLayout parent,int index){
        expressList431(parent,index,false);
    }

    private String homeDateText393(){String d=new SimpleDateFormat("EEEE, d MMMM",new Locale("ru","RU")).format(new Date());return d.substring(0,1).toUpperCase(new Locale("ru","RU"))+d.substring(1);}
    
    private class HomeIcon393 extends View {
        final int kind,color; final Paint pen=new Paint(3); HomeIcon393(int kind,int color){super(MainActivity.this);this.kind=kind;this.color=color;}
        @Override protected void onDraw(Canvas c){super.onDraw(c);c.save();float z=Math.min(getWidth(),getHeight())/24f;c.translate((getWidth()-24*z)/2,(getHeight()-24*z)/2);c.scale(z,z);pen.setColor(color);pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(1.6f);pen.setStrokeCap(Paint.Cap.ROUND);pen.setStrokeJoin(Paint.Join.ROUND);
        if(kind==4){c.drawCircle(12,12,8,pen);c.drawLine(12,7,12,12,pen);c.drawLine(12,12,16,14,pen);}else if(kind==5){c.drawCircle(12,12,8,pen);c.drawLine(8,12,11,15,pen);c.drawLine(11,15,16,9,pen);}else if(kind==6){c.drawRoundRect(3,5,21,19,2,2,pen);c.drawRoundRect(14,10,22,15,1,1,pen);c.drawPoint(17,12.5f,pen);}else if(kind==9){c.drawRoundRect(5,3,19,21,2,2,pen);for(int y=8;y<=16;y+=4)c.drawLine(8,y,16,y,pen);}else if(kind==7){c.drawRoundRect(4,5,20,21,2,2,pen);c.drawLine(4,10,20,10,pen);c.drawLine(8,3,8,7,pen);c.drawLine(16,3,16,7,pen);}else{c.drawLine(9,6,15,12,pen);c.drawLine(15,12,9,18,pen);}c.restore();}
    }

    private void empty(
        LinearLayout parent, String message) {

        LinearLayout c = card(parent);
        TextView t = muted(message, 15);

        t.setGravity(Gravity.CENTER);
        t.setPadding(0, dp(16), 0, dp(16));

        c.addView(t);
    }

    private int attentionColor44(long days){return days>=7?(darkMode?0xffff9292:0xffb91c1c):(darkMode?0xffffc477:0xffa65b08);}
    private void orderList() {
        LinearLayout searchRow=horizontal();
        EditText search=new EditText(this); search.setSingleLine(true); search.setTextSize(14); search.setHint("Поиск заказов"); search.setText(searchQuery); styleInput(search);
        searchRow.addView(search,new LinearLayout.LayoutParams(0,dp(44),1));
        View filterIcon=new OrderIcon391(0); filterIcon.setBackground(shape(filter.equals("Все заказы")?surface:(darkMode?0xff34445e:0xffdbeafe),10)); filterIcon.setContentDescription("Фильтры и сортировка");
        LinearLayout.LayoutParams fp=new LinearLayout.LayoutParams(dp(48),dp(44)); fp.leftMargin=dp(8); searchRow.addView(filterIcon,fp); filterIcon.setOnClickListener(v->filterDialog391()); content.addView(searchRow);
        LinearLayout tabs=horizontal(); String[] keys={"Все заказы","Активные","Выполнен","Отказ от ремонта"}; String[] names={"Все","Активные","Готовые","Отказ"};
        int[] counts480=new int[keys.length];for(int j=0;j<orders.length();j++){JSONObject o=orders.optJSONObject(j);if(o==null||deleted401(o)||!matchWorker495(o))continue;for(int k=0;k<keys.length;k++)if(matches35(o,keys[k]))counts480[k]++;}
        for(int i=0;i<keys.length;i++){ final String key=keys[i]; LinearLayout item=vertical(); item.setGravity(Gravity.CENTER); boolean selected=filter.equals(key); TextView label=text(names[i]+" "+counts480[i],12,selected); label.setGravity(Gravity.CENTER); label.setSingleLine(true); label.setTextColor(selected?BLUE:MUTED); item.addView(label,new LinearLayout.LayoutParams(-1,0,1)); View underline=new View(this); underline.setBackgroundColor(selected?BLUE:Color.TRANSPARENT); item.addView(underline,new LinearLayout.LayoutParams(-1,dp(2))); tabs.addView(item,new LinearLayout.LayoutParams(0,dp(44),1)); item.setOnClickListener(v->{selected401.clear();filter=key;orderScroll=0;hideKeyboard();prefs().edit().putString("filter34",filter).apply();render();}); }
        content.addView(tabs);
        if(cloudOwner48){content.addView(action453("Исполнитель: "+filterName495()+"  ›",()->chooseFilter495()));}
        if(!filter.equals("Все заказы")){LinearLayout chip=horizontal();chip.setGravity(Gravity.CENTER_VERTICAL);chip.setBackground(shape(darkMode?0xff34445e:0xffe5ecfa,12));chip.setPadding(dp(12),0,dp(4),0);TextView label=text(filter,13,true);label.setTextColor(BLUE);chip.addView(label,new LinearLayout.LayoutParams(0,-2,1));TextView clear=text("×",24,true);clear.setGravity(Gravity.CENTER);clear.setContentDescription("Сбросить фильтр");chip.addView(clear,new LinearLayout.LayoutParams(dp(48),dp(48)));clear.setOnClickListener(v->{selected401.clear();filter="Все заказы";prefs().edit().putString("filter34",filter).apply();render();});content.addView(chip);}
        LinearLayout list=vertical(); content.addView(list); fillOrders(list);
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int start,int count,int after){} public void onTextChanged(CharSequence s,int start,int before,int count){searchQuery=s.toString();if(selecting401()){selected401.clear();render();}else debounce41(()->fillOrders(list));} public void afterTextChanged(Editable e){}});
        content.setFocusableInTouchMode(true); content.requestFocus();
    }
    private void filterDialog391(){
        hideKeyboard(); final Dialog dialog=new HapticDialog4231(this); LinearLayout panel=vertical(); panel.setPadding(dp(20),dp(12),dp(20),dp(16)); panel.setBackground(shape(surface,16));
        panel.addView(text("Фильтры и сортировка",20,true));
        Spinner status=spinner(panel,"Статус заказа",filters,filter); String[] sorts={"Сначала новые","Сначала старые","Умная сортировка"}; Spinner sort=spinner(panel,"Сортировка",sorts,sort34);
        panel.addView(button("Применить",()->{selected401.clear();filter=(String)status.getSelectedItem();sort34=(String)sort.getSelectedItem();prefs().edit().putString("filter34",filter).putString("sort34",sort34).apply();orderScroll=0;dialog.dismiss();render();}));
        panel.addView(secondary("Сбросить фильтры",()->{status.setSelection(0);sort.setSelection(2);}));
        ScrollView scroll=new ScrollView(this);scroll.addView(panel);dialog.setContentView(scroll);dialogMotion47(dialog);dialog.show(); Window w=dialog.getWindow();if(w!=null){w.setBackgroundDrawableResource(android.R.color.transparent);w.setLayout(-1,-2);w.setGravity(Gravity.BOTTOM);}
    }
    private class OrderIcon391 extends View {
        final int kind; final Paint pen=new Paint(3); OrderIcon391(int kind){super(MainActivity.this);this.kind=kind;}
        @Override protected void onDraw(Canvas c){super.onDraw(c);c.save();float scale=Math.min(getWidth(),getHeight())/42f;c.translate((getWidth()-42*scale)/2,(getHeight()-42*scale)/2);c.scale(scale,scale);c.translate(9,9);pen.setColor(BLUE);pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(1.8f);pen.setStrokeCap(Paint.Cap.ROUND);pen.setStrokeJoin(Paint.Join.ROUND);
            if(kind==0){for(int y=5;y<=19;y+=7)c.drawLine(2,y,22,y,pen);c.drawCircle(8,5,2,pen);c.drawCircle(16,12,2,pen);c.drawCircle(8,19,2,pen);}
            else if(kind==7){c.drawCircle(21,21,9,pen);c.drawLine(28,28,36,36,pen);}
            else if(kind==8){c.drawLine(14,28,24,18,pen);c.drawLine(24,18,34,28,pen);}
            else if(kind==9){c.drawLine(14,20,24,30,pen);c.drawLine(24,30,34,20,pen);}
            else if(kind==5){c.drawRoundRect(10,11,38,32,7,7,pen);c.drawLine(16,32,13,39,pen);c.drawLine(13,39,24,32,pen);c.drawLine(17,21,31,21,pen);c.drawLine(17,26,27,26,pen);}
            else if(kind==1){c.drawRoundRect(4,3,20,16,2,2,pen);c.drawLine(2,20,22,20,pen);c.drawLine(4,16,2,20,pen);c.drawLine(20,16,22,20,pen);}
            else if(kind==2){c.drawRoundRect(2,3,22,16,2,2,pen);c.drawLine(12,16,12,21,pen);c.drawLine(7,21,17,21,pen);}
            else {c.drawRoundRect(6,2,18,22,2,2,pen);c.drawLine(10,19,14,19,pen);}c.restore();}
    }
    private void showCompactOrder391(LinearLayout parent,int index){
        expressList431(parent,index,"Заказы".equals(page)&&!warrantyScreen);
    }

    // Magic Express Pro: one presentation for Home, Work and existing order lists.
    // Resolve a fresh order on every interaction; never use an index captured by a recycled row.
    private boolean expressSessionValid433(String account,int session){
        return MagicAction433.allowed(session,expressSession433,current493(account,accessEpoch493),cloudAllowed48,localReady48,blocked36,cloudOwner48,elapsed493(),leaseDeadline493);
    }
    private int expressIndex431(String account,int epoch,long id,String key){
        if(!cloudAllowed48||!localReady48||blocked36||account.isEmpty()||!expressSessionValid433(account,epoch))return -1;
        int i=navOrderIndex466(id);JSONObject current=orders.optJSONObject(i);
        return current!=null&&MagicAction433.sameOrder(key,orderKey432(current))?i:-1;
    }
    private interface ExpressAction431 {void run(int i,JSONObject current);}
    private void expressRun431(String account,int epoch,long id,String key,boolean selection,ExpressAction431 action){
        int i=expressIndex431(account,epoch,id,key);if(i<0){toast("Заказ недоступен или обновился");return;}
        JSONObject current=orders.optJSONObject(i);
        if(selection&&selecting401()){toggle401(current);return;}
        action.run(i,current);
    }
    private TextView compactText437(String value,int size,boolean bold){
        TextView t=text(value,size,bold);t.setPadding(0,0,0,0);return t;
    }
    private TextView compactMuted437(String value,int size){
        TextView t=compactText437(value,size,false);t.setTextColor(MUTED);return t;
    }
    private void compactDates437(LinearLayout parent,Date visit,long closed){
        LinearLayout dates=horizontal();dates.setGravity(Gravity.TOP);dates.setPadding(0,dp(2),0,0);
        LinearLayout left=vertical(),right=vertical();right.setPadding(dp(5),0,0,0);
        left.addView(compactMuted437("Дата заказа",11));
        left.addView(compactText437(MagicCompact437.date(visit==null?0:visit.getTime(),java.time.ZoneId.systemDefault()),12,false));
        right.addView(compactMuted437("Дата закрытия",11));
        TextView end=compactText437(MagicCompact437.date(closed,java.time.ZoneId.systemDefault()),12,false);if(closed>0)end.setTextColor(GREEN);right.addView(end);
        dates.addView(left,new LinearLayout.LayoutParams(0,-2,1));dates.addView(right,new LinearLayout.LayoutParams(0,-2,1));parent.addView(dates);
    }
    private LinearLayout expressInfo431(LinearLayout parent,View icon,String value,int size,boolean bold){
        LinearLayout row=horizontal();row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(0,0,0,0);
        LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(dp(20),dp(20));ip.rightMargin=dp(5);row.addView(icon,ip);
        TextView label=compactText437(value,size,bold);label.setSingleLine(false);row.addView(label,new LinearLayout.LayoutParams(0,-2,1));
        parent.addView(row,new LinearLayout.LayoutParams(-1,-2));return row;
    }
    private void expressAction431(LinearLayout row,String label,int kind,boolean primary,Runnable action){
        LinearLayout target=horizontal();target.setGravity(Gravity.CENTER);target.setPadding(dp(8),dp(8),dp(8),dp(8));target.setMinimumHeight(dp(48));
        int color=primary?WHITE:BLUE;target.setBackground(shape(primary?Studio423.primary(studioAccent423):studioSecondary423(),MagicDesign.BUTTON_RADIUS));
        View icon=kind==14?new ExpressPlay431(color):new NavIcon(kind,color);LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(dp(18),dp(18));ip.rightMargin=dp(6);target.addView(icon,ip);
        TextView title=text(label,13,true);title.setTextColor(color);title.setGravity(Gravity.CENTER);title.setSingleLine(false);target.addView(title,new LinearLayout.LayoutParams(-2,-2));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);if(row.getChildCount()>0)lp.leftMargin=dp(8);row.addView(target,lp);
        target.setFocusable(true);target.setContentDescription(label);target.setOnClickListener(v->action.run());feedback47(target);
    }
    private class ExpressPlay431 extends View {
        final int color;final Paint pen=new Paint(3);ExpressPlay431(int color){super(MainActivity.this);this.color=color;}
        @Override protected void onDraw(Canvas c){super.onDraw(c);c.save();c.scale(getWidth()/24f,getHeight()/24f);pen.setColor(color);pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(1.8f);pen.setStrokeJoin(Paint.Join.ROUND);Path p=new Path();p.moveTo(7,4);p.lineTo(20,12);p.lineTo(7,20);p.close();c.drawPath(p,pen);c.restore();}
    }
    // Magic Relay Express: the exact preview is the only payload shared, after fresh access checks.
    private boolean relayAllowed4314(JSONObject o,String account,int session){
        return o!=null&&MagicRelay4314.allowed(cloudOwner48,expressSessionValid433(account,session),deleted401(o),account,o.optString("assignedUid493"));
    }
    private String relayText4314(JSONObject o){
        Date date=parseDate(o.optString("date"));String phones=prettyPhones4(o.optString("phone"));if(phones.isEmpty())phones=o.optString("phone");
        return MagicRelay4314.message(orderNumber(o),date==null?"":MagicRelay4314.date(date.getTime(),java.time.ZoneId.systemDefault(),java.time.LocalDate.now().getYear()),o.optString("type"),o.optString("address"),o.optString("name"),phones,o.optString("device"),o.optString("problem"));
    }
    private void openRelay4314(String account,int session,long id,String key){
        int index=expressIndex431(account,session,id,key);JSONObject order=index<0?null:orders.optJSONObject(index);
        if(!relayAllowed4314(order,account,session)){toast("Назначь исполнителя или обнови заказ");return;}
        final String assigned=order.optString("assignedUid493"),name=assignedLabel495(order),payload=relayText4314(order);
        final Dialog dlg=new HapticDialog4231(this,darkMode?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout shell=vertical();shell.setBackgroundColor(BG);
        LinearLayout header=horizontal();header.setGravity(Gravity.CENTER_VERTICAL);header.setPadding(dp(8),dp(6),dp(12),dp(6));
        TextView title=text("Передать заявку",20,true);header.addView(title,new LinearLayout.LayoutParams(0,-2,1));
        Button close=action453("Закрыть",dlg::dismiss);close.setTextColor(link456());header.addView(close,new LinearLayout.LayoutParams(-2,dp(48)));shell.addView(header);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setVerticalScrollBarEnabled(false);scroll.setClipToPadding(false);
        LinearLayout body=vertical();body.setPadding(dp(12),dp(4),dp(12),dp(12));scroll.addView(body,new ScrollView.LayoutParams(-1,-2));shell.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout preview=card(body);LinearLayout recipient=horizontal();recipient.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout avatar=new FrameLayout(this);avatar.setBackground(shape(studioSecondary423(),MagicDesign.INPUT_RADIUS));avatar.addView(new NavIcon(2,BLUE),new FrameLayout.LayoutParams(dp(24),dp(24),Gravity.CENTER));
        LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(dp(44),dp(44));ap.rightMargin=dp(10);recipient.addView(avatar,ap);
        recipient.addView(text(name,17,true),new LinearLayout.LayoutParams(0,-2,1));preview.addView(recipient);line454(preview);
        preview.addView(muted("Предварительный просмотр",13));
        LinearLayout message=vertical();message.setBackground(shape(MagicDesign.input(darkMode),MagicDesign.INPUT_RADIUS));message.setPadding(dp(12),dp(10),dp(12),dp(10));
        TextView content=text(payload,15,false);content.setSingleLine(false);content.setMaxLines(Integer.MAX_VALUE);content.setEllipsize(null);message.addView(content,new LinearLayout.LayoutParams(-1,-2));preview.addView(message);
        TextView hint=muted("Выбери чат нужного мастера в мессенджере перед отправкой.",12);body.addView(hint);
        LinearLayout tiles=horizontal();tiles.setGravity(Gravity.TOP);body.addView(tiles);
        java.util.function.IntConsumer send=target->{
            if(!dlg.isShowing())return;
            int freshIndex=expressIndex431(account,session,id,key);JSONObject fresh=freshIndex<0?null:orders.optJSONObject(freshIndex);
            if(!relayAllowed4314(fresh,account,session)){dlg.dismiss();toast("Заказ недоступен");return;}
            if(!MagicRelay4314.unchanged(assigned,fresh.optString("assignedUid493"),name,assignedLabel495(fresh),payload,relayText4314(fresh))){dlg.dismiss();toast("Заказ изменился. Открой передачу повторно.");return;}
            if(target==3){if(copyValue499(payload))dlg.dismiss();return;}
            if(launchRelay4314(payload,target))dlg.dismiss();
        };
        relayTile4314(tiles,"Telegram",0,()->send.accept(0));relayTile4314(tiles,"WhatsApp",1,()->send.accept(1));relayTile4314(tiles,"Другие",2,()->send.accept(2));
        LinearLayout footer=vertical();footer.setBackgroundColor(surface);footer.setPadding(dp(12),dp(4),dp(12),dp(8));footer.addView(secondary("Скопировать заявку",()->send.accept(3)),new LinearLayout.LayoutParams(-1,dp(48)));shell.addView(footer);
        dlg.setContentView(shell);dlg.setCanceledOnTouchOutside(false);dlg.show();Window w=dlg.getWindow();if(w!=null){w.setBackgroundDrawableResource(android.R.color.transparent);w.setLayout(-1,-1);w.setStatusBarColor(BG);w.setNavigationBarColor(surface);w.getDecorView().setSystemUiVisibility(darkMode?0:View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);}
    }
    private void relayTile4314(LinearLayout row,String label,int kind,Runnable action){
        LinearLayout tile=vertical();tile.setGravity(Gravity.CENTER);tile.setMinimumHeight(dp(88));tile.setPadding(dp(4),dp(8),dp(4),dp(8));tile.setBackground(shape(surface,MagicDesign.CARD_RADIUS));
        int color=kind==0?0xff229ed9:kind==1?0xff25a65c:BLUE;tile.addView(new RelayIcon4314(kind,color),new LinearLayout.LayoutParams(dp(28),dp(28)));
        TextView title=center456(label,12,true);title.setSingleLine(false);title.setPadding(0,dp(7),0,0);tile.addView(title,new LinearLayout.LayoutParams(-1,-2));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);if(row.getChildCount()>0)lp.leftMargin=dp(6);row.addView(tile,lp);tile.setContentDescription(label);tile.setFocusable(true);tile.setOnClickListener(v->action.run());feedback47(tile);
    }
    private boolean launchRelay4314(String payload,int target){
        Intent base=new Intent(Intent.ACTION_SEND);base.setType("text/plain");base.putExtra(Intent.EXTRA_TEXT,payload);
        for(String packageName:MagicRelay4314.packages(target)){
            try{startActivity(new Intent(base).setPackage(packageName));return true;}catch(android.content.ActivityNotFoundException|SecurityException ignored){}
        }
        if(target==0||target==1)toast("Мессенджер недоступен. Выбери другое приложение.");
        try{startActivity(Intent.createChooser(base,"Передать заявку"));return true;}catch(android.content.ActivityNotFoundException|SecurityException e){toast("Нет доступного приложения. Скопируй заявку.");return false;}
    }
    private class RelayIcon4314 extends View {
        final int kind,color;final Paint pen=new Paint(3);RelayIcon4314(int kind,int color){super(MainActivity.this);this.kind=kind;this.color=color;}
        @Override protected void onDraw(Canvas c){super.onDraw(c);c.save();c.scale(getWidth()/24f,getHeight()/24f);pen.setColor(color);pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(1.8f);pen.setStrokeCap(Paint.Cap.ROUND);pen.setStrokeJoin(Paint.Join.ROUND);Path p=new Path();
            if(kind==0){p.moveTo(2,10);p.lineTo(22,3);p.lineTo(17,21);p.lineTo(10,15);p.lineTo(7,19);p.lineTo(7,12);p.close();c.drawPath(p,pen);c.drawLine(7,12,22,3,pen);c.drawLine(10,15,22,3,pen);}
            else if(kind==1){c.drawArc(3,2,21,20,135,310,false,pen);p.moveTo(4.3f,16.8f);p.lineTo(2.5f,22);p.lineTo(8,20);c.drawPath(p,pen);p.reset();p.moveTo(8,7);p.cubicTo(6,11,13,18,17,15);p.lineTo(14,12);p.lineTo(12,13);p.lineTo(10,11);p.lineTo(11,9);p.close();c.drawPath(p,pen);}
            else{c.drawLine(8,11,16,6,pen);c.drawLine(8,13,16,18,pen);c.drawCircle(5,12,3,pen);c.drawCircle(19,5,3,pen);c.drawCircle(19,19,3,pen);}c.restore();}
    }

    private void expressList431(LinearLayout parent,int index,boolean selection){
        JSONObject o=orders.optJSONObject(index);if(o==null||deleted401(o))return;
        final String account=uid48,key=orderKey432(o);final long id=o.optLong("id",-1);final int epoch=expressSession433;
        String status=o.optString("status"),device=o.optString("device").trim(),problem=o.optString("problem"),source=o.optString("source").trim();
        String[] fault=MagicExpress431.fault(device,problem);
        boolean active=isActive(status);
        LinearLayout shell=card(parent);shell.setPadding(dp(10),dp(8),dp(10),dp(8));
        LinearLayout.LayoutParams shellLp=(LinearLayout.LayoutParams)shell.getLayoutParams();shellLp.topMargin=dp(2);shellLp.bottomMargin=dp(2);shell.setLayoutParams(shellLp);
        LinearLayout c=vertical();shell.addView(c,new LinearLayout.LayoutParams(-1,-2));
        View.OnClickListener open=v->expressRun431(account,epoch,id,key,selection,(i,current)->openOrder451(i));
        c.setOnClickListener(open);shell.setOnClickListener(open);
        LinearLayout header=horizontal();header.setGravity(Gravity.CENTER_VERTICAL);
        View deviceIcon=new OrderIcon391(device.equals("Ноутбук")?1:device.equals("ПК")||device.equals("Моноблок")?2:3);
        deviceIcon.setBackground(shape(studioSecondary423(),10));deviceIcon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout labels=vertical();labels.setPadding(0,0,dp(6),0);
        TextView number=compactText437(orderNumber(o)+(source.isEmpty()?"":" · "+source),12,false);number.setTextColor(MUTED);
        header.addView(number,new LinearLayout.LayoutParams(0,-2,1));labels.addView(compactText437(fault[0],15,true));if(active&&!fault[1].isEmpty()){TextView extra=compactText437(fault[1],12,false);extra.setTextColor(MUTED);labels.addView(extra);}
        boolean canStatus=can48("ordersEdit")&&(cloudOwner48||right495("editStatus495"));
        TextView chip=orderStatusChip4143(status);chip.setMinHeight(dp(32));chip.setPadding(dp(8),dp(3),dp(8),dp(3));chip.setMaxWidth(dp(118));chip.setSingleLine(false);
        if(!canStatus){chip.setText(status);chip.setContentDescription("Статус заказа: "+status);chip.setFocusable(false);}
        else chip.setOnClickListener(v->expressRun431(account,epoch,id,key,selection,(i,current)->quickStatus(i)));
        LinearLayout.LayoutParams chipLp=new LinearLayout.LayoutParams(-2,-2);chipLp.leftMargin=dp(4);header.addView(chip,chipLp);
        c.addView(header);header.setOnClickListener(open);
        LinearLayout titleRow=horizontal();titleRow.setGravity(Gravity.CENTER_VERTICAL);titleRow.addView(labels,new LinearLayout.LayoutParams(0,-2,1));titleRow.addView(deviceIcon,new LinearLayout.LayoutParams(dp(34),dp(34)));c.addView(titleRow);titleRow.setOnClickListener(open);
        LinearLayout info=vertical();info.setPadding(0,0,0,0);
        LinearLayout.LayoutParams infoLp=new LinearLayout.LayoutParams(-1,-2);infoLp.topMargin=dp(2);c.addView(info,infoLp);
        Date date=parseDate(o.optString("date"));
        if(active){String when=date==null?"Дата не указана":MagicExpress431.dateLabel(date.getTime(),System.currentTimeMillis(),java.time.ZoneId.systemDefault());
            expressInfo431(info,new HomeIcon393(4,BLUE),when,14,true);}
        if(active){
            expressInfo431(info,new NavIcon(6,BLUE),MagicExpress431.present(o.optString("address"),"Адрес не указан"),14,true);
            expressInfo431(info,new NavIcon(2,BLUE),MagicExpress431.present(o.optString("name"),"Клиент не указан"),13,false);
        }else{
            String who=MagicExpress431.present(o.optString("name"),"Клиент не указан"),addr=o.optString("address").trim();
            LinearLayout client=expressInfo431(info,new NavIcon(2,BLUE),who+(addr.isEmpty()||addr.equalsIgnoreCase(who)?"":" · "+addr),13,false);((TextView)client.getChildAt(1)).setTextColor(MUTED);
        }
        ArrayList<String> phones=phoneNumbers(o.optString("phone"));
        LinearLayout phone=expressInfo431(info,new NavIcon(5,BLUE),phones.isEmpty()?"Телефон не указан":phones.get(0)+(phones.size()>1?"  +"+(phones.size()-1):""),14,true);
        ((TextView)phone.getChildAt(1)).setTextColor(BLUE);
        if(!phones.isEmpty()){
            FrameLayout copy=new FrameLayout(this);copy.addView(new NavIcon(7,BLUE),new FrameLayout.LayoutParams(dp(19),dp(19),Gravity.CENTER));copy.setBackground(shape(MagicDesign.input(darkMode),9));copy.setContentDescription("Копировать номер телефона");copy.setFocusable(true);
            copy.setOnClickListener(v->expressRun431(account,epoch,id,key,selection,(i,current)->copyPhone430(current.optString("phone"))));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(dp(40),dp(40));cp.leftMargin=dp(3);phone.addView(copy,cp);
            FrameLayout call=new FrameLayout(this);call.addView(new NavIcon(5,BLUE),new FrameLayout.LayoutParams(dp(20),dp(20),Gravity.CENTER));call.setBackground(shape(studioSecondary423(),9));call.setContentDescription("Позвонить клиенту");call.setFocusable(true);
            call.setOnClickListener(v->expressRun431(account,epoch,id,key,selection,(i,current)->callClient(current.optString("phone"))));feedback47(call);LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(dp(40),dp(40));ap.leftMargin=dp(4);phone.addView(call,ap);
        }
        LinearLayout meta=horizontal();meta.setPadding(0,0,0,0);meta.setGravity(Gravity.CENTER_VERTICAL);LinearLayout service=vertical(),executor=vertical();boolean canMeta=cloudOwner48&&can48("ordersEdit");
        TextView type433=compactText437(MagicExpress431.present(o.optString("type"),"Не указано")+(canMeta?" ▾":""),13,true);service.addView(type433);
        TextView executor433=compactText437((cloudOwner48?assignedLabel495(o):"Я сам")+(canMeta?" ▾":""),13,true);executor.addView(executor433);
        if(canMeta){type433.setTextColor(BLUE);executor433.setTextColor(BLUE);service.setMinimumHeight(dp(34));executor.setMinimumHeight(dp(34));service.setGravity(Gravity.CENTER_VERTICAL);executor.setGravity(Gravity.CENTER_VERTICAL);service.setFocusable(true);executor.setFocusable(true);service.setContentDescription("Изменить вид обслуживания: "+o.optString("type"));executor.setContentDescription("Изменить исполнителя: "+assignedLabel495(o));
            service.setOnClickListener(v->expressRun431(account,epoch,id,key,selection,(i,current)->chooseType433(account,epoch,id,key,current)));
            executor.setOnClickListener(v->expressRun431(account,epoch,id,key,selection,(i,current)->chooseMaster493(id,true)));feedback47(service);feedback47(executor);}
        for(LinearLayout pill:new LinearLayout[]{service,executor}){pill.setBackground(shape(studioSecondary423(),MagicDesign.CHIP_RADIUS));pill.setPadding(dp(9),dp(4),dp(9),dp(4));pill.setGravity(Gravity.CENTER_VERTICAL);}
        meta.addView(service,new LinearLayout.LayoutParams(0,-2,1));LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(0,-2,1);ep.leftMargin=dp(6);meta.addView(executor,ep);
        if(relayAllowed4314(o,account,epoch)){
            FrameLayout share=new FrameLayout(this);share.setBackground(shape(studioSecondary423(),MagicDesign.INPUT_RADIUS));share.addView(new RelayIcon4314(2,BLUE),new FrameLayout.LayoutParams(dp(21),dp(21),Gravity.CENTER));share.setContentDescription("Передать заявку");share.setFocusable(true);
            share.setOnClickListener(v->expressRun431(account,epoch,id,key,selection,(i,current)->openRelay4314(account,epoch,id,key)));feedback47(share);
            LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(dp(40),dp(40));sp.leftMargin=dp(5);meta.addView(share,sp);
        }
        LinearLayout.LayoutParams mp=new LinearLayout.LayoutParams(-1,-2);mp.topMargin=dp(4);mp.bottomMargin=dp(4);c.addView(meta,mp);
        long stale=staleDays(o);if(stale>=3){TextView warn=text("Без изменений: "+stale+" дн.",12,false);warn.setTextColor(attentionColor44(stale));c.addView(warn);}
        double net=balanceRight497("reward")?balanceValue497(o,"reward"):Double.NaN,gross=balanceRight497("price")?balanceValue497(o,"price"):Double.NaN;
        boolean showNet=MagicExpress431.showAmount(net),showGross=MagicExpress431.showAmount(gross);
        if(showNet||showGross){LinearLayout amounts=horizontal();amounts.setGravity(Gravity.CENTER_VERTICAL);amounts.setBackground(shape(MagicDesign.input(darkMode),MagicDesign.INPUT_RADIUS));amounts.setPadding(dp(9),dp(6),dp(9),dp(6));if(showNet){LinearLayout n=vertical();n.addView(compactMuted437(active?"Расчётный доход":cloudOwner48?"Чистый доход":"Заработок",11));TextView amount=compactText437(balanceLabel497(net,"reward"),17,true);amount.setTextColor(net<0?RED:GREEN);n.addView(amount);amounts.addView(n,new LinearLayout.LayoutParams(0,-2,1));}if(showGross){LinearLayout g=vertical();g.addView(compactMuted437("Общий доход",11));g.addView(compactText437(balanceLabel497(gross,"price"),14,true));amounts.addView(g,new LinearLayout.LayoutParams(0,-2,1));}c.addView(amounts);}
        boolean canStart=canStartRepair432(o),canClose=MagicSimpleRepair432.canClose(status)&&canFinish475(o);
        if(canStart||canClose){LinearLayout actions=horizontal();
            if(canStart)expressAction431(actions,"Начать ремонт",14,false,()->expressRun431(account,epoch,id,key,selection,(i,current)->startRepair432(i,current)));
            else if(canClose)expressAction431(actions,"Закрыть заказ",12,false,()->expressRun431(account,epoch,id,key,selection,(i,current)->{if(MagicSimpleRepair432.canClose(current.optString("status"))&&canFinish475(current))quickFinish475(id);else toast("Заказ недоступен или статус изменился");}));
            c.addView(actions);
        }
        if(!active)compactDates437(c,date,o.optLong("completedAt",0));
        if(completed458(o))smartWorks436(c,o,account,epoch,id,key,selection);
        if(selection){View.OnLongClickListener hold=v->{int i=expressIndex431(account,epoch,id,key);if(i>=0)toggle401(orders.optJSONObject(i));return true;};for(View v:new View[]{shell,c,header,titleRow,chip})v.setOnLongClickListener(hold);if(selecting401()){CheckBox check=new CheckBox(this);check.setChecked(selected401.contains(id));header.addView(check,0);check.setOnClickListener(open);if(check.isChecked())shell.setBackground(shape(studioSecondary423(),MagicDesign.CARD_RADIUS));}}
    }

    // Compact, local-only disclosure; each recycled row starts collapsed. No extra network reads.
    private void smartWorks436(LinearLayout card,JSONObject order,String account,int epoch,long id,String key,boolean selection){
        MagicSmartCards436.Works initial=MagicSmartCards436.works(order.optString("notes"));
        if(initial.empty())return;
        LinearLayout toggle=horizontal();toggle.setGravity(Gravity.CENTER_VERTICAL);toggle.setMinimumHeight(dp(40));toggle.setPadding(dp(7),dp(3),dp(7),dp(3));toggle.setBackground(shape(studioSecondary423(),MagicDesign.INPUT_RADIUS));
        LinearLayout.LayoutParams wi=new LinearLayout.LayoutParams(dp(17),dp(17));wi.rightMargin=dp(6);toggle.addView(new HomeIcon393(9,BLUE),wi);
        TextView label=compactText437(crystalWorksLabel438(initial),13,true);label.setTextColor(BLUE);toggle.addView(label,new LinearLayout.LayoutParams(0,-2,1));
        TextView arrow=compactText437("⌄",18,true);arrow.setTextColor(BLUE);toggle.addView(arrow);
        LinearLayout details=vertical();details.setVisibility(View.GONE);details.setPadding(dp(8),dp(5),dp(8),dp(5));details.setBackground(shape(MagicDesign.input(darkMode),MagicDesign.INPUT_RADIUS));
        LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(-1,-2);tp.topMargin=dp(5);card.addView(toggle,tp);card.addView(details,new LinearLayout.LayoutParams(-1,-2));
        toggle.setFocusable(true);toggle.setContentDescription(initial.label(false));
        toggle.setOnClickListener(v->expressRun431(account,epoch,id,key,selection,(i,current)->{
            if(!completed458(current)){details.removeAllViews();details.setVisibility(View.GONE);return;}
            MagicSmartCards436.Works works=MagicSmartCards436.works(current.optString("notes"));
            boolean expand=details.getVisibility()!=View.VISIBLE&&!works.empty();details.removeAllViews();
            if(expand){
                boolean prices=balanceRight497("price");
                for(OrderWorkLines4222.Item item:works.items){
                    LinearLayout row=horizontal();row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(0,dp(1),0,dp(1));
                    TextView name=compactText437(item.name,13,false);name.setSingleLine(false);row.addView(name,new LinearLayout.LayoutParams(0,-2,1));
                    if(prices){TextView amount=compactText437(money(new java.math.BigDecimal(item.amount.replace(',','.')).doubleValue()),13,true);amount.setPadding(dp(6),0,0,0);row.addView(amount);}
                    details.addView(row);
                }
                if(!works.other.isEmpty()){TextView note=text(works.other,13,false);note.setSingleLine(false);details.addView(note);}
                if(prices&&!works.items.isEmpty()){TextView total=text("Итого по работам: "+money(works.total.doubleValue()),13,true);total.setTextColor(BLUE);details.addView(total);}
            }
            details.setVisibility(expand?View.VISIBLE:View.GONE);label.setText(crystalWorksLabel438(works));arrow.setText(expand?"⌃":"⌄");toggle.setContentDescription(works.label(expand));
        }));feedback47(toggle);
    }

    private String crystalWorksLabel438(MagicSmartCards436.Works works){return "Проделанные работы"+(works.items.isEmpty()?"":" · "+works.items.size()+(works.other.isEmpty()?"":" + текст"));}

    private ListView list41;
    private class SearchRows464 extends BaseAdapter {
        ArrayList<java.util.function.Consumer<LinearLayout>> rows;
        SearchRows464(ArrayList<java.util.function.Consumer<LinearLayout>> rows){this.rows=rows;}
        public int getCount(){return rows.size();}
        public Object getItem(int p){return rows.get(p);}
        public long getItemId(int p){return p;}
        public boolean isEnabled(int p){return false;}
        public View getView(int p,View recycled,android.view.ViewGroup parent){LinearLayout row=recycled instanceof LinearLayout?(LinearLayout)recycled:vertical();row.removeAllViews();rows.get(p).accept(row);return row;}
    }
    private final Map<String,int[]> positions41=new HashMap<>();
    private final android.os.Handler handler41=new android.os.Handler(android.os.Looper.getMainLooper());
    private Runnable searchTask41;
    private void debounce41(Runnable r){invalidate473();if(searchTask41!=null)handler41.removeCallbacks(searchTask41);searchTask41=()->{searchTask41=null;r.run();};handler41.postDelayed(searchTask41,180);}
    private void rememberList41(){if(!editing&&list41!=null){View first=list41.getChildAt(0);positions41.put(renderedKey4,new int[]{list41.getFirstVisiblePosition(),first==null?0:first.getTop()});}}
    private void rows41(LinearLayout placeholder, ArrayList<java.util.function.Consumer<LinearLayout>> rows, String emptyMessage){
        if(rows.isEmpty())rows.add(p->empty(p,emptyMessage));
        boolean fresh=list41==null;
        boolean searchScreen=placeholder!=content&&(page.equals("Заказы")|| (page.equals("Клиенты")&&selectedClient.isEmpty()));
        if(fresh){
            ScrollView old=mainScroll; FrameLayout host=(FrameLayout)old.getParent();
            if(placeholder!=content)content.removeView(placeholder);
            old.removeView(content);host.removeView(old);mainScroll=null;
            list41=new ListView(this);list41.setDivider(null);list41.setDividerHeight(0);list41.setSelector(android.R.color.transparent);list41.setCacheColorHint(Color.TRANSPARENT);
            list41.setPadding(dp(12),0,dp(12),dp(12));list41.setClipToPadding(false);content.setPadding(0,0,0,0);
            if(searchScreen){
                LinearLayout column=vertical();
                content.setPadding(dp(12),0,dp(12),0);
                column.addView(content,new LinearLayout.LayoutParams(-1,-2));
                list41.setItemsCanFocus(false);
                list41.setFocusable(false);list41.setFocusableInTouchMode(false);
                column.addView(list41,new LinearLayout.LayoutParams(-1,0,1));
                host.addView(column,0,new FrameLayout.LayoutParams(-1,-1));
            }else{list41.addHeaderView(content,null,false);host.addView(list41,0,new FrameLayout.LayoutParams(-1,-1));}
        }
        final ListView target=list41;
        if(searchScreen){
            if(target.getAdapter() instanceof SearchRows464){
                SearchRows464 adapter=(SearchRows464)target.getAdapter();adapter.rows=rows;adapter.notifyDataSetChanged();target.setSelection(0);
            }else target.setAdapter(new SearchRows464(rows));
        }else target.setAdapter(new BaseAdapter(){
            public int getCount(){return rows.size();}public Object getItem(int p){return rows.get(p);}public long getItemId(int p){return p;}
            public boolean isEnabled(int p){return false;}
            public View getView(int p,View recycled,android.view.ViewGroup parent){LinearLayout row=recycled instanceof LinearLayout?(LinearLayout)recycled:vertical();row.removeAllViews();rows.get(p).accept(row);return row;}
        });
        target.setPadding(dp(12),0,dp(12),dp(page.equals("Главная")?144:(selecting401()||selectingClients411())?88:12));
        int[] saved=fresh?positions41.get(renderedKey4):null;
        if(saved!=null&&!preparing473)restoreList196(target,saved[0],saved[1]);
    }
    private void fillOrders(LinearLayout list) {
        visible401.clear();list.removeAllViews(); ArrayList<java.util.function.Consumer<LinearLayout>> rows=new ArrayList<>();

        String q = searchQuery.trim()
            .toLowerCase(Locale.ROOT);

        final String normalized464=search4(q), phoneQuery180=MagicSearch.phoneQuery(q);
        ArrayList<Integer> indices=new ArrayList<>();
        for (int i=orders.length()-1;i>=0;i--) {
            JSONObject o = orders.optJSONObject(i);
            if (o == null || deleted401(o)) continue;

            String status = o.optString("status");

            boolean matchesFilter =
                filter.equals("Все заказы") || (filter.equals("Сегодня")&&widgetToday490(o)) ||
                (filter.equals("Активные") &&
                    isActive(status)) ||
                filter.equals(status) || (filter.equals("Требуют внимания") && staleDays(o)>=3);

            if(!matchesFilter || !matchWorker495(o))continue;
            boolean matchesSearch=normalized464.isEmpty();
            if(!matchesSearch){
            String searchable =
                orderNumber(o) + " " +
                o.optString("name") + " " +
                o.optString("phone") + " " +
                o.optString("address") + " " +
                o.optString("device") + " " +
                o.optString("problem") + " " +
                o.optString("notes");

            matchesSearch = search4(searchable).contains(normalized464) ||
                MagicSearch.matchesPhoneDigits(o.optString("phone"),phoneQuery180);
            }

            if(matchesSearch)indices.add(i);
        }
        final long[] times464=new long[orders.length()];for(int j:indices)times464[j]=effectiveTime441(orders.optJSONObject(j));
        indices.sort((a,b)->{int c=Long.compare(times464[b],times464[a]);return c!=0?c:Integer.compare(b,a);});
        if("Сначала старые".equals(sort34))Collections.reverse(indices);
        if("Умная сортировка".equals(sort34)){final int[] ranks464=new int[orders.length()];final long[] stale464=new long[orders.length()];for(int j:indices){JSONObject o=orders.optJSONObject(j);ranks464[j]=smartRank(o);stale464[j]=staleDays(o);}Collections.sort(indices,(a,b)->{int c=Integer.compare(ranks464[a],ranks464[b]);return c!=0?c:Long.compare(stale464[b],stale464[a]);});}
        for(int i:indices){JSONObject o=orders.optJSONObject(i);visible401.add(o.optLong("id"));rows.add(p->showCompactOrder391(p,i));}

        rows41(list,rows,"Заказы не найдены");
    }

    private int statusColor(String s) {
        int custom=studioPrefs423().getInt("status."+s,-1);return custom<0?MagicDesign.status(s,darkMode,BLUE,GREEN,RED):Studio423.accent(custom,darkMode);
    }

    private void showOrder(LinearLayout parent, int index) { JSONObject o=orders.optJSONObject(index);if(o!=null&&deleted401(o))archived401(parent,o);else showCompactOrder391(parent,index); }
    
    private void showOrderInternal391(LinearLayout parent, int index, boolean compactDetails) {
        JSONObject o = orders.optJSONObject(index);
        if (o == null) return;
        if(deleted401(o)){archived401(parent,o);return;}

        LinearLayout c = compactDetails ? parent : card(parent);
        String s = o.optString("status");
        int color = statusColor(s);
        LinearLayout header = horizontal();
        header.addView(muted(orderNumber(o), 12),
            new LinearLayout.LayoutParams(0, -2, 1));
        TextView badge = text(s + "  ▾", 12, true);
        badge.setTextColor(color);
        badge.setBackground(shape((color & 0xffffff) | 0x18000000, 8));
        badge.setPadding(dp(8), dp(5), dp(8), dp(5));
        badge.setOnClickListener(v -> quickStatus(index));
        header.addView(badge);
        if(!compactDetails)c.addView(header);
        long stale=staleDays(o);if(!compactDetails&&stale>=3){TextView warning=text("Без изменений: "+stale+" дн.",13,true);warning.setTextColor(stale>=7?RED:(darkMode?0xffffb454:0xffb45309));c.addView(warning);}

        String type = o.optString("type").trim();
        String address = o.optString("address").trim();
        String phone = o.optString("phone").trim();
        String name = o.optString("name").trim();
        String device = o.optString("device").trim();
        String problem = o.optString("problem").trim();
        if (!compactDetails) {
        if (type.equals("Удалённо")) c.addView(text("Услуга оказана удалённо", 19, true));
        else if (type.equals("У мастера")) c.addView(text("Клиент доставил технику сам", 19, true));
        else if (!address.isEmpty()) c.addView(text(address, 19, true));
        }
        if (!phone.isEmpty()) c.addView(text("Телефон: " + prettyPhones4(phone), 14, false));
        if (!name.isEmpty()) c.addView(text(name, 14, false));
        if(!page.equals("Клиенты") || selectedClient.isEmpty()){TextView link=text("Карточка клиента  ›",13,true);link.setTextColor(BLUE);link.setMinHeight(dp(44));link.setGravity(Gravity.CENTER_VERTICAL);link.setOnClickListener(v->{push466();detailOrder451=-1;page="Клиенты";selectedClient=clientKey(o);warrantyScreen=false;render();});c.addView(link);}
        if (!compactDetails && !problem.isEmpty()) {
            String prefix = device.isEmpty() ? "" : device + ": ";
            TextView issue = text(prefix + problem, 14, false);
            SpannableString styled = new SpannableString(prefix + problem);
            if (!prefix.isEmpty()) styled.setSpan(new android.text.style.StyleSpan(Typeface.BOLD), 0, prefix.length(), 0);
            issue.setText(styled);
            c.addView(issue);
        }

        if (s.equals("Ожидает запчасти")) {
            TextView waiting = text("Ожидают запчасти", 12, true);
            waiting.setTextColor(darkMode ? 0xffffb454 : 0xffb45309);
            c.addView(waiting);
        } else if (s.equals("Согласован") || s.equals("Готов к выдаче") || s.equals("Выполнен")) {
            String notes = o.optString("notes").trim();
            if (!notes.isEmpty()) {
                int workColor = s.equals("Выполнен") ? GREEN :
                    s.equals("Согласован") ? BLUE : (darkMode ? 0xffffb454 : 0xffb45309);
                StringBuilder works = new StringBuilder("Проделанные работы:");
                for (String line : notes.split("\\r?\\n")) {
                    String item = line.trim();
                    if (item.isEmpty()) continue;
                    if (item.startsWith("• ") || item.startsWith("- ") || item.startsWith("– ")) item = item.substring(2).trim();
                    if (!item.isEmpty()) works.append("\n• ").append(item);
                }
                if (works.indexOf("\n") >= 0) {
                    TextView work = text(works.toString(), 12, false);
                    work.setTextColor(workColor);
                    c.addView(work);
                }
            }
        }
        if (refused(o)) { TextView reason = text("Причина отказа: " + o.optString("refusalReason") + "\n" + o.optString("refusalComment"), 13, false); reason.setTextColor(RED); c.addView(reason); }
        String date = effectiveLabel441(o);
        String details = type.isEmpty() ? date : date.isEmpty() ? type : type + " • " + date;
        LinearLayout footer = horizontal();
        if (!details.isEmpty()) footer.addView(muted(details, 12), new LinearLayout.LayoutParams(0, -2, 1));
        else footer.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1));
        if (!compactDetails) {
            footer.addView(orderAmounts442(o), new LinearLayout.LayoutParams(0, -2, 1.35f));
            c.addView(footer);
        }


        View separator = new View(this);
        separator.setBackgroundColor(darkMode ? 0xff394353 : 0xffe4e9f0);
        if(!compactDetails)c.addView(separator, new LinearLayout.LayoutParams(-1, dp(1)));
        LinearLayout actions = horizontal();
        actions.setGravity(Gravity.TOP);
        actions.setPadding(0, dp(6), 0, dp(4));
        if (!phone.isEmpty()) quickAction(actions, "Звонок", 5, () -> callClient(o.optString("phone")));
        if (type.equals("Выезд на дом") && !address.isEmpty()) quickAction(actions, "Карта", 6, () -> openAddress(o.optString("address")));
        quickAction(actions, "Дубль", 7, () -> duplicateOrder(index));
        quickAction(actions, "Копия", 8, () -> copy35(o));
        quickAction(actions, "Напомнить", 9, () -> reminder35(o));
        if(!compactDetails)c.addView(actions, new LinearLayout.LayoutParams(-1, -2));
        long reminder=MagicSmartReminder.manualTime(this,o.optLong("id"));if(reminder>0)c.addView(muted("Напоминание: "+formatDate(new Date(reminder),"dd.MM.yyyy HH:mm"),12));
        if(!compactDetails)c.setOnClickListener(v -> editOrder(index));
    }

    private void quickStatus(int index) {
        if(!cloudOwner48){quickMasterStatus497(index);return;}
        if(!can48("ordersEdit")){toast("Изменение статуса запрещено лицензией");return;}
        JSONObject o = orders.optJSONObject(index);
        if (o == null) return;

        final String account=uid48,key=orderKey432(o);final long id=o.optLong("id",-1);final int session=expressSession433;
        int current = Arrays.asList(statuses)
            .indexOf(o.optString("status"));

        dialog4()
            .setTitle("Статус заказа " + orderNumber(o))
            .setSingleChoiceItems(
                statuses, current, (dialog, which) -> {
                    int latestIndex=expressIndex431(account,session,id,key);if(latestIndex<0||!cloudOwner48||!can48("ordersEdit")){dialog.dismiss();toast("Заказ или права изменились");return;}
                    JSONObject latest=orders.optJSONObject(latestIndex);

                    if("Выполнен".equals(statuses[which])&&isActive(latest.optString("status"))){dialog.dismiss();quickFinish475(latest.optLong("id",-1));return;}
                    if ("Отказ от ремонта".equals(statuses[which])) { dialog.dismiss(); if("Главная".equals(page)){if(!refused(latest)) homeRefusal393(latestIndex); }else{refusalEditIndex = latestIndex; editOrder(latestIndex);} return; }
                    try {
                        if(statuses[which].equals(latest.optString("status"))){dialog.dismiss();return;}
                        recordStatus(latest, statuses[which]);
                        latest.put("updatedAt",
                            System.currentTimeMillis());

                        save();
                        dialog.dismiss();
                        render();
                        toast("Статус обновлён");

                    } catch (Exception e) {
                        toast("Не удалось изменить статус");
                    }
                })
            .setNegativeButton("Отмена", null)
            .show();
    }

    // Both status badges use this same picker; opening it never submits a change.
    private void quickMasterStatus497(int index){
        JSONObject o=orders.optJSONObject(index);if(o==null)return;
        if(!right495("editStatus495")){toast("Нет права изменять статус заказа");return;}
        final String id=o.optString("cloudId49"),account=uid48,owner=o.optString("teamOwner494"),before=o.optString("status");
        final long rev=o.optLong("teamRevision494",-1);
        if(id.isEmpty()||owner.isEmpty()||rev<1){toast("Обнови заявку из Firebase");return;}
        final String[] choices=(isActive(before)||"Выполнен".equals(before))?Arrays.copyOf(statuses,6):new String[]{before};
        AlertDialog.Builder picker=dialog4().setTitle("Статус заказа "+orderNumber(o));
        if(!isActive(before)&&!"Выполнен".equals(before))picker.setTitle("Статус заказа");
        picker.setSingleChoiceItems(choices,Arrays.asList(choices).indexOf(before),(dialog,which)->{
            dialog.dismiss();String next=choices[which];if(next.equals(before))return;
            if(!account.equals(uid48)||!right495("editStatus495")){toast("Права доступа изменились");return;}
            int current=teamIndex494(id);JSONObject latest=orders.optJSONObject(current);
            if(latest==null||latest.optLong("teamRevision494",-1)!=rev||!before.equals(latest.optString("status"))){toast("Заказ обновился. Выбери статус снова");return;}
            JSONObject pending=teamEntry494(id);
            if(pending!=null&&!"queued".equals(pending.optString("state"))&&!"rejected".equals(pending.optString("state"))){
                toast(teamState494(pending));nextTeamPoll494=0;pumpMaster494();return;
            }
            if("Выполнен".equals(next)){if(detailOrder451>=0)quickFinish475(latest.optLong("id",-1));else editOrder(current,null,true);return;}
            if(pending!=null&&"rejected".equals(pending.optString("state"))){toast("Сначала проверь сохранённый черновик заказа");editTeam494(id);return;}
            saveTeamForm496(id,account,rev,owner,next,latest.optString("problem"),latest.optString("notes"),new JSONObject());
        }).setNegativeButton("Отмена",null).show();
    }

    private void homeRefusal393(int index){
        JSONObject old=orders.optJSONObject(index);if(old==null)return;LinearLayout panel=vertical();panel.setPadding(dp(16),dp(8),dp(16),dp(8));
        Spinner reason=spinner(panel,"Причина отказа",new String[]{"Не устроила стоимость","Ремонт нецелесообразен","Клиент передумал","Нет необходимых запчастей","Купил новую технику","Обратился к другому мастеру","Другая причина"},old.optString("refusalReason"));
        EditText comment=new EditText(this);styleInput(comment);comment.setHint("Комментарий");panel.addView(comment);voiceButton43(panel,comment);adaptiveOrderText4311(comment);EditText paid=new EditText(this);styleInput(paid);paid.setHint("Оплачено, ₽");paid.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);panel.addView(paid);
        ScrollView scroll=new ScrollView(this);scroll.addView(panel);AlertDialog dialog=dialog4().setTitle("Отказ от ремонта").setView(scroll).setNegativeButton("Отмена",null).setPositiveButton("Сохранить",null).create();dialog.setOnShowListener(d->dialog.getButton(-1).setOnClickListener(v->{try{double amount=number(paid);JSONObject changed=new JSONObject(old.toString());recordStatus(changed,"Отказ от ремонта");changed.put("refusalReason",reason.getSelectedItem().toString());changed.put("refusalComment",comment.getText().toString());changed.put("refusalPaid",amount);changed.put("updatedAt",System.currentTimeMillis());orders.put(index,changed);try{save();}catch(Exception e){orders.put(index,old);throw e;}dialog.dismiss();render();toast("Статус обновлён");}catch(Exception e){toast("Не удалось сохранить. Проверь сумму");}}));dialog.show();
    }

    private static final int VOICE_REQUEST43=430;
    private EditText voiceTarget43;
    private void voiceButton43(LinearLayout parent, EditText target){
        int index=parent.indexOfChild(target);
        ViewGroup.LayoutParams original=target.getLayoutParams();
        parent.removeView(target);
        LinearLayout line=horizontal(); line.setGravity(Gravity.CENTER_VERTICAL);
        parent.addView(line,index,original);
        line.addView(target,new LinearLayout.LayoutParams(0,-2,1));
        View mic=new View(this){
            final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
            @Override protected void onDraw(Canvas canvas){
                float x=getWidth()/2f,y=getHeight()/2f;
                pen.setColor(BLUE);pen.setStyle(Paint.Style.FILL);
                canvas.drawRoundRect(x-dp(5),y-dp(12),x+dp(5),y+dp(3),dp(5),dp(5),pen);
                pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(dp(2));pen.setStrokeCap(Paint.Cap.ROUND);
                canvas.drawArc(x-dp(9),y-dp(9),x+dp(9),y+dp(8),0,180,false,pen);
                canvas.drawLine(x,y+dp(8),x,y+dp(12),pen);
                canvas.drawLine(x-dp(5),y+dp(12),x+dp(5),y+dp(12),pen);
            }
        };
        mic.setBackground(shape(darkMode?0xff293e60:0xffe5ecfa,10));
        mic.setContentDescription("Голосовой ввод");mic.setFocusable(true);
        LinearLayout.LayoutParams mp=new LinearLayout.LayoutParams(dp(48),dp(48));mp.setMargins(dp(6),0,0,0);line.addView(mic,mp);
        mic.setOnClickListener(v->startVoice43(target));
    }
    private void startVoice43(EditText target){
        if(voiceTarget43!=null)return;
        Intent intent=new Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL,android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE,"ru-RU");
        intent.putExtra(android.speech.RecognizerIntent.EXTRA_PROMPT,"Говорите по-русски");
        intent.putExtra(android.speech.RecognizerIntent.EXTRA_MAX_RESULTS,1);
        voiceTarget43=target;tracking421=false;
        try{startActivityForResult(intent,VOICE_REQUEST43);}
        catch(ActivityNotFoundException|SecurityException ex){voiceTarget43=null;toast("Голосовой ввод недоступен. Проверь сервис распознавания речи и доступ к микрофону.");}
        catch(RuntimeException ex){voiceTarget43=null;toast("Не удалось запустить распознавание речи");}
    }
    private void voiceResult43(int result,Intent data){
        EditText target=voiceTarget43;voiceTarget43=null;
        if(target==null||!target.isAttachedToWindow()||result==RESULT_CANCELED)return;
        if(result!=RESULT_OK||data==null){toast("Речь не распознана. Попробуй ещё раз.");return;}
        ArrayList<String> results=data.getStringArrayListExtra(android.speech.RecognizerIntent.EXTRA_RESULTS);
        if(results==null||results.isEmpty()||results.get(0)==null||results.get(0).trim().isEmpty()){toast("Речь не распознана. Попробуй ещё раз.");return;}
        String spoken=results.get(0).trim();
        LinearLayout panel=vertical();panel.setPadding(dp(16),dp(8),dp(16),dp(8));
        EditText review=new EditText(this);styleInput(review);review.setText(spoken);review.setMinLines(2);panel.addView(review);
        AlertDialog.Builder builder=dialog4().setTitle("Распознанный текст").setView(panel).setNegativeButton("Отмена",null)
            .setPositiveButton("Добавить",(d,w)->applyVoice43(target,review.getText().toString(),false));
        if(target.getText().length()>0)builder.setNeutralButton("Заменить",(d,w)->applyVoice43(target,review.getText().toString(),true));
        builder.show();
    }
    private void applyVoice43(EditText target,String spoken,boolean replace){
        if(!target.isAttachedToWindow()||spoken.trim().isEmpty())return;
        String old=target.getText().toString();
        target.setText(replace||old.isEmpty()?spoken:old+(Character.isWhitespace(old.charAt(old.length()-1))?"":" ")+spoken);
        target.setSelection(target.length());
    }

    private void styleInput(EditText e) {
        GradientDrawable d = shape(MagicDesign.input(darkMode), MagicDesign.INPUT_RADIUS);

        d.setStroke(dp(1), MagicDesign.border(darkMode));
        e.setBackground(d);
        e.setTextColor(DARK);
        e.setHintTextColor(MUTED);
        e.setPadding(dp(10), dp(6), dp(10), dp(6));
        e.setMinHeight(dp(44));
    }

    private EditText field(
        LinearLayout layout, String label, String value) {

        layout.addView(text(label, 13, true));

        EditText e = new EditText(this);
        e.setTextSize(15);
        e.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        e.setText(value);
        styleInput(e);

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);

        p.setMargins(0, 0, 0, dp(5));
        layout.addView(e, p);
        if(Arrays.asList("Неисправность","Список проделанных работ","Комментарий","Работа / комплектующее").contains(label))voiceButton43(layout,e);

        return e;
    }

    private Spinner spinner(
        LinearLayout layout, String label,
        String[] values, String selected) {

        layout.addView(text(label, 13, true));

        Spinner s = new Spinner(this);

        ArrayAdapter<String> a = new ArrayAdapter<>(
            this, android.R.layout.simple_spinner_item,
            values);

        a.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item);

        s.setAdapter(a);
        s.setBackgroundTintList(null);

        s.setSelection(Math.max(
            0, Arrays.asList(values).indexOf(selected)));

        s.setMinimumHeight(dp(44));
        s.setPadding(dp(8), 0, dp(8), 0);
        // Preserve the native dropdown arrow via the original spinner background.
        s.setPopupBackgroundDrawable(shape(surface, 8));
        layout.addView(s);

        return s;
    }

    private String formatDate(Date date, String pattern) {
        return magicDates180.format480(date,pattern);
    }

    private final MagicDates magicDates180=new MagicDates();
    private Date parseDate(String value){return magicDates180.parse(value);}

    private Calendar parseCalendar(String value) {
        Calendar cal = Calendar.getInstance();
        Date d = parseDate(value);

        if (d != null) cal.setTime(d);

        return cal;
    }

    private void pickDate(EditText target, boolean withTime) {
        Calendar cal = parseCalendar(
            target.getText().toString());

        new DatePickerDialog(
            this, (view, year, month, day) -> {

                cal.set(Calendar.DAY_OF_MONTH, 1);
                cal.set(Calendar.YEAR, year);
                cal.set(Calendar.MONTH, month);
                cal.set(Calendar.DAY_OF_MONTH, day);

                if (withTime) {

                    new TimePickerDialog(
                        this, (tv, hour, minute) -> {

                            cal.set(Calendar.HOUR_OF_DAY, hour);
                            cal.set(Calendar.MINUTE, minute);

                            target.setText(formatDate(
                                cal.getTime(),
                                "dd.MM.yyyy HH:mm"));
                        },
                        cal.get(Calendar.HOUR_OF_DAY),
                        cal.get(Calendar.MINUTE), true).show();

                } else {
                    target.setText(formatDate(
                        cal.getTime(), "dd.MM.yyyy"));
                }
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)).show();
    }


    private String report37(JSONObject o){
        return "ТЕХНИЧЕСКОЕ ЗАКЛЮЧЕНИЕ\n"+orderNumber(o)+" от "+o.optString("date")+"\nУстройство: "+o.optString("device")+"\nЗаявленная неисправность: "+o.optString("problem")+"\nСтатус: "+o.optString("status")+"\nВыполненные работы: "+o.optString("notes")+"\nСтоимость: "+money(refused(o)?received(o):o.optDouble("price",0));
    }
    // 4.22.2: inline work pricing; the old separate calculator is removed.
    private final class WorkFinance4222 {
        final LinearLayout rows;
        final EditText price, notes;
        final boolean master;
        final int orderIndex;
        final String account=uid48;
        final ArrayList<EditText[]> fields=new ArrayList<>();
        ArrayList<String> appliedLines=new ArrayList<>();
        boolean pending, applied, ready;
        final TextView info;
        final boolean compact476;
        LinearLayout quickActions435;
        boolean manualPayment435,paymentChoice435,rowsEdited435;
        String initialNotes435="",initialFree435="",workSum435="0";
        final ArrayList<String> initialLines435=new ArrayList<>();
        Runnable onRowsChanged;
        WorkFinance4222(LinearLayout parent,EditText price,EditText notes,boolean master,int index,JSONObject old){this(parent,price,notes,master,index,old,false);}
        WorkFinance4222(LinearLayout parent,EditText price,EditText notes,boolean master,int index,JSONObject old,boolean compact476){
            this.compact476=compact476;this.price=price;this.notes=notes;this.master=master;this.orderIndex=index;
            LinearLayout section=vertical();parent.addView(section,0,new LinearLayout.LayoutParams(-1,-2));
            TextView title=text(compact476?"Выполненные работы":"Работы и стоимость",15,true);title.setTextColor(accent455(3));section.addView(title);
            info=muted(compact476?"Сумма работ · 0 ₽":"Добавьте работы с ценами. Список и сумма заполняются автоматически.",12);if(!compact476)section.addView(info);
            rows=vertical();section.addView(rows,new LinearLayout.LayoutParams(-1,-2));
            for(OrderWorkLines4222.Item item:OrderWorkLines4222.parse(notes.getText().toString())){
                appliedLines.add(item.original);addRow(item.name,item.amount);
            }
            applied=!appliedLines.isEmpty();
            JSONArray draft=index<0?old.optJSONArray("workDraft4222"):null;
            if(draft!=null){rows.removeAllViews();fields.clear();for(int i=0;i<draft.length();i++){JSONObject item=draft.optJSONObject(i);if(item!=null)addRow(item.optString("name"),item.optString("amount"));}pending=true;}
            ensureFirstRow();
            Button add=button455("+ Добавить работу",()->{
                if(!allowed()){toast("Нет прав на изменение работ и стоимости");return;}
                // Reuse an empty placeholder, rather than creating redundant empty rows.
                for(EditText[] pair:fields)if(blank(pair)){pair[0].requestFocus();return;}
                addRow("","");fields.get(fields.size()-1)[0].requestFocus();
            });add.setTextSize(14);
            if(compact476){add.setTextSize(13);add.setMinHeight(dp(44));add.setMinimumHeight(dp(44));add.setPadding(dp(6),0,dp(6),0);LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-1,-2);ap.topMargin=dp(3);quickActions435=horizontal();quickActions435.setGravity(Gravity.CENTER_VERTICAL);section.addView(quickActions435,ap);quickActions435.addView(add,new LinearLayout.LayoutParams(0,dp(44),1));line454(section);info.setTextSize(14);info.setTextColor(DARK);section.addView(info);
                initialNotes435=notes.getText().toString();initialLines435.addAll(appliedLines);initialFree435=MagicFinish435.freeText(initialNotes435,initialLines435);notes.setText(initialFree435);
                try{workSum435=OrderWorkLines4222.build(OrderWorkLines4222.parse(initialNotes435)).total;}catch(IllegalArgumentException ignored){pending=true;}
                manualPayment435=hasWork()&&MagicFinish435.keepManual(price.getText().toString(),workSum435,master);
                if(!master&&hasWork()&&!pending&&price.length()==0)price.setText(workSum435);
                showSum435();
            }
            else section.addView(add);
            ready=true;lockTotal();if(pending)apply(false);
        }
        boolean allowed(){return account.equals(uid48)&&cloudOwner48!=master&&can48(orderIndex<0?"ordersCreate":"ordersEdit")&&(!master||(tfRight496("tfEditPrice496")&&right495("editNotes495")));}
        boolean blank(EditText[] pair){return pair[0].getText().toString().trim().isEmpty()&&pair[1].getText().toString().trim().isEmpty();}
        boolean hasWork(){for(EditText[] pair:fields)if(!blank(pair))return true;return false;}
        void ensureFirstRow(){if(fields.isEmpty())addRow("","");}
        void lockTotal(){boolean enabled=allowed()&&(!hasWork()||(compact476&&manualPayment435));price.setEnabled(enabled);price.setFocusable(enabled);price.setFocusableInTouchMode(enabled);price.setClickable(enabled);price.setAlpha(enabled?1f:.8f);}
        void showSum435(){if(compact476){info.setText(pending?"Заполните название и цену каждой работы":"Сумма работ · "+money(Double.parseDouble(workSum435)));info.setTextColor(pending?RED:DARK);}}
        void observePayment435(){
            if(!compact476||!master||rowsEdited435||paymentChoice435||!hasWork())return;
            if(price.hasFocus()){paymentChoice435=true;return;}
            boolean manual=MagicFinish435.keepManual(price.getText().toString(),workSum435,master);
            if(manualPayment435!=manual){manualPayment435=manual;lockTotal();}
        }
        void togglePayment435(){
            if(!compact476||!allowed()||!hasWork())return;
            paymentChoice435=true;manualPayment435=!manualPayment435;lockTotal();
            if(!manualPayment435){pending=true;apply(true);}else if(price.length()==0&&!pending)price.setText(workSum435);
        }
        String finishNotes435(){return MagicFinish435.notes(initialNotes435,initialFree435,initialLines435,notes.getText().toString(),appliedLines);}

        EditText input(String hint,String value,boolean amount){
            EditText e=new EditText(MainActivity.this);e.setTextColor(DARK);e.setHintTextColor(MUTED);e.setBackground(shape(darkMode?0xff30353e:0xfff4f5f8,9));
            e.setInputType(amount?InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL:InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
            e.setSingleLine(true);compactInput4221(e);e.setHint(hint);e.setContentDescription(hint);e.setText(value);return e;
        }
        void addRow(String name,String amount){
            LinearLayout row=horizontal();row.setGravity(Gravity.CENTER_VERTICAL);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(compact476?3:4);rows.addView(row,lp);
            EditText work=input("Название услуги",name,false),cost=input("Цена, ₽",amount,true);
            row.addView(work,new LinearLayout.LayoutParams(0,dp(44),2.2f));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,dp(44),1f);cp.leftMargin=dp(5);row.addView(cost,cp);
            TextView remove=text("×",23,true);remove.setTextColor(RED);remove.setGravity(Gravity.CENTER);remove.setContentDescription("Удалить работу");remove.setBackground(shape(soft455(5),9));LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(dp(44),dp(44));rp.leftMargin=dp(4);row.addView(remove,rp);
            EditText[] pair={work,cost};fields.add(pair);
            TextWatcher w=new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){changed();}public void afterTextChanged(Editable e){}};
            work.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){
                // If a manual total already exists, transfer it to the first named service.
                if(ready&&!compact476&&allowed()&&!applied&&appliedLines.isEmpty()&&fields.size()==1&&cost.length()==0&&!s.toString().trim().isEmpty()&&price.length()>0){
                    ready=false;try{cost.setText(price.getText().toString().trim());}finally{ready=true;}
                }
                changed();
            }public void afterTextChanged(Editable e){}});cost.addTextChangedListener(w);
            remove.setOnClickListener(v->{if(!allowed())return;fields.remove(pair);rows.removeView(row);ensureFirstRow();changed();});
        }
        void changed(){if(!ready)return;if(compact476)rowsEdited435=true;pending=true;lockTotal();apply(false);if(!compact476&&draftCapture!=null)draftCapture.run();if(onRowsChanged!=null)onRowsChanged.run();}
        boolean apply(boolean showError){
            if(!pending)return true;
            if(!allowed()){if(showError)toast("Нет прав на изменение работ и стоимости");return false;}
            try{
                ArrayList<OrderWorkLines4222.Item> items=new ArrayList<>();
                for(EditText[] pair:fields)if(!blank(pair))items.add(new OrderWorkLines4222.Item(pair[0].getText().toString(),pair[1].getText().toString(),null));
                // A completely empty placeholder is not an order item. Preserve a legacy/manual total.
                if(items.isEmpty()&&!applied&&appliedLines.isEmpty()){
                    pending=false;if(compact476){workSum435="0";showSum435();}else info.setText("Добавьте работы с ценами. Список и сумма заполняются автоматически.");lockTotal();if(!compact476&&draftCapture!=null)draftCapture.run();return true;
                }
                OrderWorkLines4222.Result result=OrderWorkLines4222.build(items);
                String next=compact476?MagicFinish435.notes(initialNotes435,initialFree435,initialLines435,notes.getText().toString(),result.lines):OrderWorkLines4222.merge(notes.getText().toString(),appliedLines,result.lines);
                if(next.length()>TEAM_TEXT494)throw new IllegalArgumentException("Слишком длинный список работ");
                appliedLines=new ArrayList<>(result.lines);pending=false;applied=!result.lines.isEmpty();
                if(compact476){workSum435=result.total;showSum435();if(!manualPayment435&&!price.getText().toString().equals(result.total))price.setText(result.total);}
                else{if(!notes.getText().toString().equals(next))notes.setText(next);if(!price.getText().toString().equals(result.total))price.setText(result.total);info.setText("Всего работ: "+items.size()+" · "+money(Double.parseDouble(result.total)));}lockTotal();
                if(!compact476&&draftCapture!=null)draftCapture.run();return true;
            }catch(IllegalArgumentException e){if(compact476)showSum435();else info.setText("Заполните название и корректную цену каждой работы");if(showError)toast("Заполни название и цену каждой работы");return false;}
        }
        JSONArray draft(){if(!pending)return null;JSONArray a=new JSONArray();for(EditText[] pair:fields){JSONObject j=new JSONObject();try{j.put("name",pair[0].getText().toString());j.put("amount",pair[1].getText().toString());a.put(j);}catch(Exception ignored){}}return a;}
        // Manual notes remain editable. Re-read formatted rows when reopening the finance panel.
        void refresh(){if(pending)return;ArrayList<OrderWorkLines4222.Item> now=OrderWorkLines4222.parse(notes.getText().toString());ArrayList<String> lines=new ArrayList<>();for(OrderWorkLines4222.Item item:now)lines.add(item.original);if(lines.equals(appliedLines)){ensureFirstRow();return;}ready=false;rows.removeAllViews();fields.clear();appliedLines=lines;applied=!lines.isEmpty();for(OrderWorkLines4222.Item item:now)addRow(item.name,item.amount);ensureFirstRow();ready=true;lockTotal();}
    }

    private ArrayList<String> phoneNumbers(String value){return MagicSearch.phoneNumbers(value);}

    private String collectPhones(ArrayList<EditText> fields) {
        ArrayList<String> numbers = new ArrayList<>();
        for (EditText field : fields) {
            for(String n:phoneNumbers(field.getText().toString()))numbers.add(prettyPhone4(n));
        }
        return MagicMultiContact430.join(numbers);
    }

    private void phonesChanged430(LinearLayout container){
        Object cb=container.getTag();if(cb instanceof Runnable)((Runnable)cb).run();
        if(draftCapture!=null)draftCapture.run();
    }
    private void addPhoneField(LinearLayout container, ArrayList<EditText> fields, String value) {
        LinearLayout line = vertical();
        container.addView(line);
        final boolean primary=fields.isEmpty();
        EditText input = field453(line, primary ? "Основной телефон" : "Дополнительный телефон", prettyPhone4(value));
        input.setInputType(InputType.TYPE_CLASS_PHONE);
        if(container instanceof OrderPhones4981){
            compactLabel4221((TextView)line.getChildAt(0));compactInput4221(input);input.setSingleLine(true);
            line.removeView(input);LinearLayout pair=horizontal();pair.setGravity(Gravity.CENTER_VERTICAL);line.addView(pair,new LinearLayout.LayoutParams(-1,dp(44)));
            View pick=new ContactBook4981();pick.setBackground(shape(soft455(0),9));pick.setContentDescription(primary?"Выбрать контакт":"Добавить номер из контактов");pick.setFocusable(true);pick.setOnClickListener(v->{OrderPhones4981 c=(OrderPhones4981)container;Runnable action=primary?c.pick:c.append;if(action!=null)action.run();});
            LinearLayout.LayoutParams iconParams=new LinearLayout.LayoutParams(dp(44),dp(44));iconParams.setMargins(0,0,dp(4),0);pair.addView(pick,iconParams);pair.addView(input,new LinearLayout.LayoutParams(0,dp(44),1));input.setSingleLine(true);input.setTextSize(15);input.setPadding(dp(8),0,dp(5),0);
            if(!primary){
                TextView menu=text("⋮",23,true);menu.setTextColor(BLUE);menu.setGravity(Gravity.CENTER);menu.setContentDescription("Действия с дополнительным номером");menu.setFocusable(true);pair.addView(menu,new LinearLayout.LayoutParams(dp(44),dp(44)));
                menu.setOnClickListener(v->{if(!cloudOwner48||!editing)return;String[] options={"Сделать основным","Копировать номер","Удалить номер"};dialog4().setTitle("Дополнительный телефон").setItems(options,(d,w)->{
                    if(!editing||!cloudOwner48||!fields.contains(input)||!container.isAttachedToWindow())return;
                    if(w==0){int index=fields.indexOf(input);if(index<=0||input.getText().toString().trim().isEmpty()){toast("Сначала укажите номер");return;}
                        dialog4().setTitle("Изменить основной номер?").setMessage("Основной номер используется для группировки клиентов. Старые заказы с другим основным номером останутся в прежней карточке. Номера в этом заказе сохранятся.").setNegativeButton("Отмена",null).setPositiveButton("Изменить",(dd,ww)->{if(!editing||!cloudOwner48||!fields.contains(input)||!container.isAttachedToWindow())return;String old=fields.get(0).getText().toString(),next=input.getText().toString();fields.get(0).setText(next);input.setText(old);phonesChanged430(container);}).show();}
                    else if(w==1)copyPhone430(input.getText().toString());
                    else {fields.remove(input);container.removeView(line);phonesChanged430(container);}
                }).show();});
            }
        }
        input.setOnFocusChangeListener((v,focused)->{if(!focused){String old=input.getText().toString();String formatted=prettyPhones4(old);if(!old.equals(formatted))input.setText(formatted);}});
        fields.add(input);
        input.addTextChangedListener(new TextWatcher(){ public void beforeTextChanged(CharSequence s,int st,int c,int a){} public void onTextChanged(CharSequence s,int st,int b,int c){phonesChanged430(container);} public void afterTextChanged(Editable e){} });
    }

    private void fillPhones(LinearLayout container, ArrayList<EditText> fields, String value) {
        container.removeAllViews();fields.clear();
        ArrayList<String> numbers = phoneNumbers(MagicMultiContact430.join(phoneNumbers(value)));
        if (numbers.isEmpty()) numbers.add("");
        for (String number : numbers) addPhoneField(container, fields, number);
        phonesChanged430(container);
    }
    private void copyPhone430(String value){
        ArrayList<String> numbers=phoneNumbers(value);if(numbers.isEmpty()){toast("Телефон не указан");return;}
        if(numbers.size()==1){copyValue499(numbers.get(0));return;}
        String[] choices=numbers.toArray(new String[0]);dialog4().setTitle("Копировать номер").setItems(choices,(d,w)->copyValue499(choices[w])).setNegativeButton("Отмена",null).show();
    }

    private void clearContactTarget() {
        contactName = null; contactAddress = null;
        contactPhoneContainer = null; contactPhones = null; contactAppend430=false;
    }

    private static final int CONTACT_PERMISSION431 = 431;
    private boolean contactPermission431(){return checkSelfPermission(android.Manifest.permission.READ_CONTACTS)==android.content.pm.PackageManager.PERMISSION_GRANTED;}
    @Override public void onRequestPermissionsResult(int requestCode,String[] permissions,int[] results){
        super.onRequestPermissionsResult(requestCode,permissions,results);
        if(requestCode==35){MagicSmartReminder.refresh(this);return;}
        if(requestCode==SHARE_STORAGE184){if(results.length>0&&results[0]==android.content.pm.PackageManager.PERMISSION_GRANTED)shareApp182();else toast("Для сохранения ZIP нужно разрешение на Загрузки");return;}
        if(requestCode==CONTACT_PERMISSION431 && editing && contactName!=null) openContactPicker(!contactPermission431());
    }
    private void openContactPicker(boolean phoneOnly) {
        if(!phoneOnly && !contactPermission431()){
            requestPermissions(new String[]{android.Manifest.permission.READ_CONTACTS},CONTACT_PERMISSION431);return;
        }
        try {
            hideKeyboard();
            Intent intent = new Intent(Intent.ACTION_PICK, phoneOnly
                ? android.provider.ContactsContract.CommonDataKinds.Phone.CONTENT_URI
                : android.provider.ContactsContract.Contacts.CONTENT_URI);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivityForResult(intent, phoneOnly ? CONTACT_PHONE_REQUEST : CONTACT_REQUEST);
        } catch (Exception e) {
            clearContactTarget();
            toast("Не удалось открыть контакты");
        }
    }

    private void importPickedContact(Uri uri, boolean phoneOnly) {
        if (!editing || contactName == null || contactPhones == null) {
            clearContactTarget(); return;
        }
        String name = "", address = "";
        LinkedHashSet<String> numbers = new LinkedHashSet<>();
        if (phoneOnly) {
            try (android.database.Cursor c = getContentResolver().query(uri,
                    new String[]{"display_name", "data1"}, null, null, null)) {
                if (c != null && c.moveToFirst()) {
                    name = c.getString(0);
                    String number = c.getString(1);
                    if (number != null && !number.trim().isEmpty()) numbers.add(number.trim());
                }
            } catch (Exception e) { clearContactTarget(); toast("Не удалось прочитать контакт"); return; }
        } else {
            long contactId=-1;
            try (android.database.Cursor c=getContentResolver().query(uri,new String[]{"display_name","_id"},null,null,null)){
                if(c!=null && c.moveToFirst()){name=c.getString(0);contactId=c.getLong(1);}
            } catch(Exception e){log36("contact identity",e);}
            if(contactId>=0){
                String[] args={Long.toString(contactId)};
                try(android.database.Cursor c=getContentResolver().query(android.provider.ContactsContract.CommonDataKinds.Phone.CONTENT_URI,new String[]{"data1"},"contact_id=?",args,null)){
                    if(c!=null)while(c.moveToNext()){String n=c.getString(0);if(n!=null&&!n.trim().isEmpty())numbers.add(n.trim());}
                }catch(Exception e){log36("contact phones",e);}
                try(android.database.Cursor c=getContentResolver().query(android.provider.ContactsContract.CommonDataKinds.StructuredPostal.CONTENT_URI,new String[]{"data1"},"contact_id=?",args,null)){
                    if(c!=null)while(c.moveToNext()){String v=c.getString(0);if(v!=null&&!v.trim().isEmpty()){address=v.trim();break;}}
                }catch(Exception e){log36("contact address",e);}
            }
            if (numbers.isEmpty()) {
                dialog4().setTitle("Выбор телефона")
                    .setMessage("Телефоны контакта недоступны или отсутствуют. Можно выбрать номер непосредственно из телефонной книги.")
                    .setPositiveButton("Выбрать номер", (d,w) -> openContactPicker(true))
                    .setNegativeButton("Отмена", (d,w) -> clearContactTarget())
                    .setOnCancelListener(d -> clearContactTarget()).show();
                return;
            }
        }
        final String importedName = name == null ? "" : name;
        final String importedAddress = address;
        final String[] choices = numbers.toArray(new String[0]);
        if (choices.length == 0) { clearContactTarget(); toast("Номер телефона не найден"); return; }
        final boolean[] selected = new boolean[choices.length];
        Arrays.fill(selected, true);
        AlertDialog.Builder dialog = dialog4()
            .setTitle(importedName.isEmpty() ? "Импорт контакта" : importedName)
            .setNegativeButton("Отмена", (d,w) -> clearContactTarget())
            .setOnCancelListener(d -> clearContactTarget())
            .setPositiveButton("Импортировать", (d,w) -> {
                ArrayList<String> picked = new ArrayList<>();
                for (int i=0; i<choices.length; i++) if (selected[i]) picked.add(choices[i]);
                if (editing && cloudOwner48 && cloudAllowed48 && !blocked36 && contactName != null && contactPhoneContainer != null && contactPhoneContainer.isAttachedToWindow() && !picked.isEmpty()) {
                    if(contactAppend430){
                        ArrayList<String> merged=phoneNumbers(collectPhones(contactPhones));merged.addAll(picked);
                        fillPhones(contactPhoneContainer,contactPhones,MagicMultiContact430.join(merged));
                    }else{
                        if (!importedName.isEmpty()) contactName.setText(importedName);
                        fillPhones(contactPhoneContainer, contactPhones, android.text.TextUtils.join("; ", picked));
                        if (!importedAddress.isEmpty()) contactAddress.setText(importedAddress);
                    }
                    toast("Контакт импортирован");
                }
                clearContactTarget();
            });
        if (choices.length > 1) dialog.setMultiChoiceItems(choices, selected, (d,i,checked) -> selected[i] = checked);
        else dialog.setMessage("Телефон: " + choices[0] + (contactAppend430?"\nНомер будет добавлен к существующим.":"\nИмпорт заменит заполненные данные клиента."));
        dialog.show();
    }

    private void callClient(String phone) {
        ArrayList<String> numbers = phoneNumbers(phone);
        if (numbers.size() > 1) {
            String[] choices = numbers.toArray(new String[0]);
            dialog4().setTitle("Выберите телефон")
                .setItems(choices, (d, i) -> callClient(choices[i]))
                .setNegativeButton("Отмена", null).show();
            return;
        }
        if (numbers.size() == 1) phone = numbers.get(0);
        phone = phone.trim();

        if (phone.isEmpty()) {
            toast("Телефон клиента не указан");
            return;
        }

        try {
            startActivity(new Intent(
                Intent.ACTION_DIAL,
                Uri.fromParts("tel", phone, null)));

        } catch (Exception e) {
            toast("Не удалось открыть приложение телефона");
        }
    }

    private void openAddress(String address) {
        address = address.trim();

        if (address.isEmpty()) {
            toast("Адрес клиента не указан");
            return;
        }

        try {
            Intent intent = new Intent(
                Intent.ACTION_VIEW,
                Uri.parse("geo:0,0?q=" +
                    Uri.encode(address)));

            startActivity(intent);

        } catch (Exception e) {

            try {
                Intent browser = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(
                        "https://yandex.ru/maps/?text=" +
                        Uri.encode(address)));

                startActivity(browser);

            } catch (Exception ex) {
                toast("Не удалось открыть карту");
            }
        }
    }

    private void confirmExitEditor() {
        if(draftCapture!=null){draftCapture.run();dialog4().setTitle("Закрыть редактор?").setMessage("Черновик сохранён").setNegativeButton("Продолжить",null).setNeutralButton("Удалить черновик",(d,w)->{prefs().edit().remove("draft34").commit();exitEditor4141();}).setPositiveButton("Закрыть",(d,w)->{exitEditor4141();}).show();return;}
        final Runnable save181=editorSave181;
        final View exitView181=editorView181;
        dialog4()
            .setTitle("Закрыть редактор?")
            .setMessage(
                "Несохранённые изменения будут потеряны.")
            .setNegativeButton("Продолжить", null)
            .setNeutralButton("Сохранить", (d,w)->{if(editing&&save181!=null&&save181==editorSave181)save181.run();})
            .setPositiveButton("Закрыть", (d, w) -> {
                if(editing&&editorView181==exitView181)exitEditor4141();
            }).show();
    }

    private boolean resumeDraft34;
    private void editOrder(int index) {
        editOrder(index, null);
    }

    private int accent455(int k){if(k==0&&studioAccent423!=0)return BLUE;return (darkMode?new int[]{0xff9abcf4,0xff80cdcb,0xffe4b777,0xff8cd6a6,0xffc3a9ee,0xffffaaa4}:new int[]{0xff28569a,0xff287d80,0xff98601d,0xff237d49,0xff7654a4,0xffb42318})[k];}
    private int soft455(int k){if(k==0&&studioAccent423!=0)return studioSecondary423();return (darkMode?new int[]{0xff293d58,0xff233f41,0xff443829,0xff233e30,0xff39304c,0xff492b35}:new int[]{0xffe5edfa,0xffe3f1f1,0xfffdf0df,0xffe4f3e9,0xffeee8f7,0xfffce8e8})[k];}
    private LinearLayout section455(LinearLayout parent,String label,int k){
        LinearLayout c=card(parent);c.setPadding(dp(12),dp(12),dp(12),dp(12));
        LinearLayout h=horizontal();h.setGravity(Gravity.CENTER_VERTICAL);View icon=new AccentIcon455(k);icon.setBackground(shape(soft455(k),9));h.addView(icon,new LinearLayout.LayoutParams(dp(36),dp(36)));TextView title=text(label,17,true);title.setTextColor(accent455(k));title.setPadding(dp(10),0,0,0);h.addView(title,new LinearLayout.LayoutParams(0,-2,1));c.addView(h);return c;
    }
    private class AccentIcon455 extends View {final int k;final Paint p=new Paint(3);AccentIcon455(int k){super(MainActivity.this);this.k=k;}protected void onDraw(Canvas c){super.onDraw(c);c.save();c.translate(getWidth()/2f,getHeight()/2f);float z=Math.min(getWidth(),getHeight())/36f;c.scale(z,z);p.setColor(accent455(k));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);if(k==0){c.drawCircle(0,-5,4,p);c.drawArc(-9,1,9,16,180,180,false,p);}else if(k==1){c.drawCircle(0,-3,6,p);c.drawCircle(0,-3,2,p);c.drawLine(-5,1,0,9,p);c.drawLine(5,1,0,9,p);}else if(k==2){c.drawLine(-7,8,3,-2,p);c.drawArc(-1,-10,10,1,0,270,false,p);c.drawLine(3,-2,8,-7,p);}else if(k==3){c.drawRoundRect(-10,-7,10,7,2,2,p);c.drawRoundRect(3,-3,11,3,1,1,p);}else if(k==4){c.drawCircle(0,0,9,p);c.drawLine(0,-5,0,0,p);c.drawLine(0,0,4,3,p);}else{c.drawCircle(0,0,9,p);c.drawLine(-4,0,4,0,p);}c.restore();}}
    private Button button455(String label,Runnable action){Button b=secondary(label,action);b.setBackground(shape(soft455(0),10));b.setMinHeight(dp(48));b.setGravity(Gravity.CENTER);return b;}
    
    
    private void line454(LinearLayout p){View v=new View(this);v.setBackgroundColor(darkMode?0xff394353:0xffe4e9f0);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(1));lp.setMargins(0,dp(3),0,dp(3));p.addView(v,lp);}
    
    private Button action453(String label,Runnable action){Button b=secondary(label,action);b.setBackgroundColor(android.graphics.Color.TRANSPARENT);b.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);b.setPadding(dp(8),0,dp(8),0);b.setMinHeight(dp(48));b.setLayoutParams(new LinearLayout.LayoutParams(-1,-2));return b;}
    private EditText field453(LinearLayout parent,String label,String value){
        if(parent.getChildCount()>0)line454(parent);TextView l=muted(label,12);parent.addView(l);EditText e=new EditText(this);e.setTextSize(16);e.setTypeface(Typeface.create("sans-serif",Typeface.NORMAL));e.setTextColor(DARK);e.setHintTextColor(MUTED);e.setHint("Указать");e.setText(value);e.setBackground(shape(darkMode?0xff30353e:0xfff4f5f8,9));e.setPadding(dp(10),dp(9),dp(10),dp(9));e.setMinHeight(dp(48));parent.addView(e,new LinearLayout.LayoutParams(-1,-2));if(Arrays.asList("Неисправность","Список проделанных работ","Комментарий").contains(label))voiceButton43(parent,e);return e;
    }
    private Spinner spinner453(LinearLayout parent,String label,String[] values,String selected){
        if(parent.getChildCount()>0)line454(parent);parent.addView(muted(label,12));Spinner sp=new Spinner(this);ArrayAdapter<String> adapter=new ArrayAdapter<String>(this,android.R.layout.simple_spinner_item,values){@Override public View getView(int pos,View convert,ViewGroup p){TextView v=(TextView)super.getView(pos,convert,p);v.setText(values[pos].isEmpty()?"Выбрать  ›":values[pos]+"  ›");v.setTextColor(BLUE);v.setTextSize(15);v.setTypeface(Typeface.create("sans-serif",Typeface.NORMAL));v.setMinHeight(dp(40));v.setGravity(Gravity.CENTER_VERTICAL);return v;}};adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);sp.setAdapter(adapter);sp.setSelection(Math.max(0,Arrays.asList(values).indexOf(selected)));sp.setBackground(shape(darkMode?0xff30353e:0xfff4f5f8,9));sp.setPadding(dp(8),0,dp(8),0);sp.setPopupBackgroundDrawable(shape(surface,8));sp.setMinimumHeight(dp(48));parent.addView(sp,new LinearLayout.LayoutParams(-1,-2));return sp;
    }
    // 4.22.1: compact order editor; existing data fields and listeners remain authoritative.
    private void compactCard4221(LinearLayout card){
        card.setPadding(dp(10),dp(7),dp(10),dp(7));
        LinearLayout.LayoutParams lp=(LinearLayout.LayoutParams)card.getLayoutParams();
        lp.setMargins(0,dp(3),0,dp(3));card.setLayoutParams(lp);
    }
    private LinearLayout orderSection4221(LinearLayout parent,String title,int color){
        LinearLayout c=section455(parent,title,color);compactCard4221(c);
        LinearLayout h=(LinearLayout)c.getChildAt(0);
        View icon=h.getChildAt(0);icon.setLayoutParams(new LinearLayout.LayoutParams(dp(28),dp(28)));
        TextView label=(TextView)h.getChildAt(1);label.setTextSize(15);label.setPadding(dp(7),0,0,0);
        View divider=new View(this);divider.setBackgroundColor(darkMode?0xff394353:0xffe4e9f0);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(1));lp.setMargins(0,dp(3),0,dp(3));c.addView(divider,lp);
        return c;
    }
    private LinearLayout orderRow4221(LinearLayout parent){
        LinearLayout r=horizontal();r.setGravity(Gravity.TOP);parent.addView(r,new LinearLayout.LayoutParams(-1,-2));return r;
    }
    private LinearLayout orderColumn4221(LinearLayout row,float weight,boolean second){
        LinearLayout col=vertical();LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,weight);
        if(second)lp.leftMargin=dp(7);row.addView(col,lp);return col;
    }
    private void compactLabel4221(TextView v){v.setTextSize(12);v.setPadding(0,dp(2),0,dp(1));}
    private void compactInput4221(EditText e){
        e.setTextSize(14);e.setPadding(dp(8),dp(5),dp(8),dp(5));e.setMinHeight(dp(44));e.setMinimumHeight(dp(44));
        e.setIncludeFontPadding(false);
    }
    // Magic Adaptive Text: native wrap-content measurement, no manual height or text watcher.
    // The surrounding order ScrollView handles vertical scrolling; the field fits its own text.
    private void adaptiveOrderText4311(EditText e){
        e.setSingleLine(false);
        e.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_CAP_SENTENCES|InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        e.setHorizontallyScrolling(false);
        e.setEllipsize(null);
        e.setGravity(Gravity.TOP|Gravity.START);
        e.setMinLines(2);
        e.setMaxLines(Integer.MAX_VALUE);
        e.setVerticalScrollBarEnabled(false);
        e.setHorizontalScrollBarEnabled(false);
        ViewGroup.LayoutParams lp=e.getLayoutParams();
        lp.height=ViewGroup.LayoutParams.WRAP_CONTENT;
        e.setLayoutParams(lp);
        if(e.getParent() instanceof LinearLayout){
            LinearLayout row=(LinearLayout)e.getParent();
            if(row.getOrientation()==LinearLayout.HORIZONTAL)row.setGravity(Gravity.TOP);
        }
    }
    private EditText orderField4221(LinearLayout parent,String label,String value,boolean multiline){
        // Each field has a separate container, so legacy dividers cannot add vertical space.
        LinearLayout field=vertical();parent.addView(field,new LinearLayout.LayoutParams(-1,-2));
        EditText e=field453(field,label,value);compactLabel4221((TextView)field.getChildAt(0));compactInput4221(e);
        if(multiline)adaptiveOrderText4311(e);
        else e.setSingleLine(true);
        if(e.getParent()!=field && e.getParent() instanceof LinearLayout){
            LinearLayout line=(LinearLayout)e.getParent();View mic=line.getChildAt(1);
            LinearLayout.LayoutParams mp=new LinearLayout.LayoutParams(dp(44),dp(44));mp.leftMargin=dp(5);mic.setLayoutParams(mp);
        }
        return e;
    }
    private Spinner orderSpinner4221(LinearLayout parent,String label,String[] values,String selected){
        LinearLayout field=vertical();parent.addView(field,new LinearLayout.LayoutParams(-1,-2));
        Spinner sp=spinner453(field,label,values,selected);compactLabel4221((TextView)field.getChildAt(0));
        ArrayAdapter<String> adapter=new ArrayAdapter<String>(this,android.R.layout.simple_spinner_item,values){
            @Override public View getView(int pos,View convert,ViewGroup p){TextView v=(TextView)super.getView(pos,convert,p);v.setText(values[pos].isEmpty()?"Выбрать  ›":values[pos]+"  ›");v.setTextColor(BLUE);v.setTextSize(14);v.setTypeface(Typeface.create("sans-serif",Typeface.NORMAL));v.setMinHeight(dp(44));v.setGravity(Gravity.CENTER_VERTICAL);v.setSingleLine(true);v.setEllipsize(android.text.TextUtils.TruncateAt.END);v.setIncludeFontPadding(false);return v;}
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);sp.setAdapter(adapter);sp.setSelection(Math.max(0,Arrays.asList(values).indexOf(selected)));
        sp.setPadding(dp(8),0,dp(4),0);sp.setMinimumHeight(dp(44));sp.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(44)));return sp;
    }
    private class OrderPhones4981 extends LinearLayout {
        Runnable pick,append;
        OrderPhones4981(){super(MainActivity.this);setOrientation(LinearLayout.VERTICAL);}
    }
    private class ContactBook4981 extends View {
        final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
        ContactBook4981(){super(MainActivity.this);}
        @Override protected void onDraw(Canvas c){super.onDraw(c);c.save();c.translate(getWidth()/2f,getHeight()/2f);float scale=Math.min(getWidth(),getHeight())/48f;c.scale(scale,scale);pen.setColor(BLUE);pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(1.9f);pen.setStrokeCap(Paint.Cap.ROUND);pen.setStrokeJoin(Paint.Join.ROUND);c.drawRoundRect(-10,-13,11,13,3,3,pen);for(int y=-8;y<=8;y+=8)c.drawLine(-13,y,-9,y,pen);c.drawCircle(1,-4,3.3f,pen);c.drawArc(-6,1,8,13,190,160,false,pen);c.restore();}
    }
    private String assigneeLabel4981(String[] selected,boolean master){
        if(master)return "Я (мастер)";
        return (selected[0].isEmpty()?"Не назначен":uid48.equals(selected[0])?"Я (владелец)":selected[1].isEmpty()?shortUid48(selected[0]):selected[1])+"  ▾";
    }
    private boolean assignmentEditorAlive4981(String account,TextView target){return cloudOwner48&&cloudAllowed48&&editing&&account.equals(uid48)&&!isDestroyed()&&target.isAttachedToWindow();}
    private void showAssignee4981(String[] selected,TextView target,String account,Map<String,String> active){
        if(!assignmentEditorAlive4981(account,target))return;
        ArrayList<String> ids=new ArrayList<>(),labels=new ArrayList<>();ids.add(account);labels.add("Я (владелец)");ids.add("");labels.add("Не назначен");
        ArrayList<String> keys=new ArrayList<>(active.keySet());keys.sort((a,b)->active.get(a).compareToIgnoreCase(active.get(b)));
        for(String key:keys){ids.add(key);labels.add(active.get(key)+(virtual4312(profiles495.get(key))?" · виртуальный":""));}
        dialog4().setTitle("Исполнитель").setSingleChoiceItems(labels.toArray(new String[0]),ids.indexOf(selected[0]),(d,w)->{if(assignmentEditorAlive4981(account,target)){selected[0]=ids.get(w);selected[1]=selected[0].isEmpty()?"":active.getOrDefault(selected[0],labels.get(w));target.setText(assigneeLabel4981(selected,false));if(draftCapture!=null)draftCapture.run();}d.dismiss();}).setNegativeButton("Отмена",null).show();
    }
    private void chooseAssignee4981(String[] selected,TextView target,String account){
        if(!assignmentEditorAlive4981(account,target))return;
        if(!prefs().getBoolean("cloudImported49",false)||!hasInternet48()){toast("Список активных мастеров доступен при подключении к Firebase");showAssignee4981(selected,target,account,Collections.emptyMap());return;}
        target.setEnabled(false);target.setText("Загрузка…");
        db48.collection("users").get(Source.SERVER).addOnCompleteListener(u->{
            if(!assignmentEditorAlive4981(account,target))return;
            if(!u.isSuccessful()){target.setEnabled(true);target.setText(assigneeLabel4981(selected,false));toast("Не удалось загрузить мастеров");return;}
            db48.collection("licenses").get(Source.SERVER).addOnCompleteListener(l->{
                if(!assignmentEditorAlive4981(account,target))return;target.setEnabled(true);target.setText(assigneeLabel4981(selected,false));
                if(!l.isSuccessful()){toast("Не удалось проверить лицензии");return;}
                Map<String,DocumentSnapshot> licenses=new HashMap<>();for(DocumentSnapshot lic:l.getResult().getDocuments())licenses.put(lic.getId(),lic);
                Map<String,String> active=new HashMap<>();for(DocumentSnapshot user:u.getResult().getDocuments())if("master".equals(user.getString("role"))){profiles495.put(user.getId(),user);if(archived4241(user))forgetMasterChoice4241(user.getId());if(assignable4312(user,licenses.get(user.getString("licenseHash"))))active.put(user.getId(),masterName495(user));}
                showAssignee4981(selected,target,account,active);
            });
        });
    }
    private void editOrder(int index, JSONObject client) { editOrder(index,client,false); }
    private void editOrder(int index, JSONObject client, boolean finishOrder498) {
        final boolean masterForm=!cloudOwner48;
        if(finishOrder498 && (!masterForm || !can48("ordersEdit") || (!right495("editStatus495") && !"Выполнен".equals(orders.optJSONObject(index)==null?"":orders.optJSONObject(index).optString("status"))))){toast("Завершение запрещено правами доступа");return;}
        if(masterForm&&index<0){toast("Создание заказов доступно владельцу");return;}

        if(!can48(index<0?"ordersCreate":"ordersEdit")){toast("Действие запрещено лицензией");return;}
        // Keep the originating order when creating a duplicate.
        if(index>=0&&deleted401(orders.optJSONObject(index))){archiveDialog401(orders.optJSONObject(index));return;}
        rememberList41(); rememberScroll4();
        if(!editing&&page.equals("Заказы")&&mainScroll!=null)orderScroll=mainScroll.getScrollY();
        if(index<0 && prefs().contains("draft34") && !resumeDraft34){
            final JSONObject requested=duplicateDraft;duplicateDraft=null;
            dialog4().setTitle("Найден незавершённый заказ").setItems(new String[]{"Продолжить заполнение","Удалить черновик и создать новый"},(d,w)->{
                if(w==0){try{duplicateDraft=new JSONObject(prefs().getString("draft34","{}"));resumeDraft34=true;editOrder(-1,null);}catch(Exception e){toast("Не удалось открыть черновик");}}
                else{prefs().edit().remove("draft34").commit();duplicateDraft=requested;editOrder(-1,client);}
            }).show();return;
        }
        final boolean restoringAssignment4981=resumeDraft34;
        final String fromChat4140=index<0?orderFormRoom4140:null;
        final String fromEpoch4140=orderFormEpoch4140;orderFormRoom4140=null;
        resumeDraft34=false;
        JSONObject old = index < 0 ?
            (duplicateDraft == null ? new JSONObject() : duplicateDraft) : orders.optJSONObject(index);
        duplicateDraft=null;

        if (old == null) return;
        final String teamIdForm=old.optString("cloudId49"),teamAccountForm=uid48,teamOwnerForm=old.optString("teamOwner494");
        final long teamRevForm=old.optLong("teamRevision494",-1);
        final JSONObject teamDraftForm=masterForm?teamEntry494(teamIdForm):null;
        final boolean rejectedForm=teamDraftForm!=null&&"rejected".equals(teamDraftForm.optString("state"));
        if(masterForm&&(teamRevForm<0||teamOwnerForm.isEmpty()||teamIdForm.isEmpty())){toast("Сначала получи актуальную заявку из облака");return;}
        if(masterForm&&teamDraftForm!=null&&!rejectedForm&&!"queued".equals(teamDraftForm.optString("state"))){toast(teamState494(teamDraftForm));return;}


        if (index < 0 && client != null) {

            try {
                old.put("name", client.optString("name"));
                old.put("phone", client.optString("phone"));
                old.put("address", client.optString("address"));
                old.put("source", "Повторный клиент");

            } catch (Exception ignored) {}
        }

        draftCapture=null;
        hideKeyboard();
        editing = true;

        LinearLayout editor = vertical();
        editorView181=editor;editorSave181=null;editorTeamId181=masterForm?teamIdForm:"";
        editor.setBackgroundColor(BG);
        setContentView(editor);
        enterMotion47("editor|"+index,editor);

        LinearLayout header=horizontal();header.setGravity(Gravity.CENTER_VERTICAL);header.setPadding(dp(12),dp(2),dp(12),dp(3));
        TextView back=text("Отмена",14,true);back.setMinHeight(dp(48));back.setGravity(Gravity.CENTER_VERTICAL);back.setTextColor(BLUE);back.setOnClickListener(v->confirmExitEditor());
        String editorTitle=index<0?(client==null?"Новый заказ":"Повторный заказ"):"Заказ "+orderNumber(old);
        TextView title4221=text(editorTitle,18,true);title4221.setGravity(Gravity.CENTER);title4221.setMaxLines(2);title4221.setAutoSizeTextTypeUniformWithConfiguration(12,18,1,android.util.TypedValue.COMPLEX_UNIT_SP);
        TextView topSave451=text(finishOrder498?("Выполнен".equals(old.optString("status"))?"Сохранить изменения":"Закрыть заказ"):"Сохранить",14,true);topSave451.setTextColor(BLUE);topSave451.setGravity(Gravity.CENTER_VERTICAL|Gravity.END);topSave451.setMinHeight(dp(48));topSave451.setMaxLines(2);
        int side4221=finishOrder498?96:78;
        header.addView(back,new LinearLayout.LayoutParams(dp(side4221),dp(48)));header.addView(title4221,new LinearLayout.LayoutParams(0,dp(48),1));header.addView(topSave451,new LinearLayout.LayoutParams(dp(side4221),dp(48)));editor.addView(header);

        ScrollView scroll = new ScrollView(this);
        LinearLayout form = vertical();
        form.setPadding(dp(10),0,dp(10),dp(4));
        scroll.setClipToPadding(false);scroll.addView(form);

        editor.addView(scroll,
            new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout clientCard=orderSection4221(form,"Клиент",0);
        LinearLayout clientHeading4981=(LinearLayout)clientCard.getChildAt(0);
        EditText name=orderField4221(clientCard,"Имя клиента",old.optString("name"),false);

        name.setSingleLine(true);

        OrderPhones4981 phoneContainer = new OrderPhones4981();
        clientCard.addView(phoneContainer,new LinearLayout.LayoutParams(-1,-2));
        ArrayList<EditText> phones = new ArrayList<>();
        fillPhones(phoneContainer, phones, old.optString("phone"));
        if(cloudOwner48){Button addPhone430=action453("+ Добавить номер телефона",()->{
            if(!editing||!cloudOwner48||!phoneContainer.isAttachedToWindow()||!can48(index<0?"ordersCreate":"ordersEdit"))return;
            for(EditText field:phones)if(field.getText().toString().trim().isEmpty()){field.requestFocus();return;}
            addPhoneField(phoneContainer,phones,"");phones.get(phones.size()-1).requestFocus();phonesChanged430(phoneContainer);
        });addPhone430.setTextSize(13);clientCard.addView(addPhone430);}


        LinearLayout location454=orderSection4221(form,"Адрес и обслуживание",1);
        LinearLayout locationRow4221=orderRow4221(location454);
        LinearLayout addressCol4221=orderColumn4221(locationRow4221,1.1f,false),sourceCol4221=orderColumn4221(locationRow4221,0.9f,true);
        EditText address=orderField4221(addressCol4221,"Адрес",old.optString("address"),false);

        phoneContainer.pick=()->{
            if(!cloudOwner48||!editing||!can48(index<0?"ordersCreate":"ordersEdit"))return;
            contactName=name; contactAddress=address;
            contactPhoneContainer=phoneContainer; contactPhones=phones;contactAppend430=false;
            openContactPicker(false);
        };

        phoneContainer.append=()->{
            if(!cloudOwner48||!editing||!can48(index<0?"ordersCreate":"ordersEdit"))return;
            contactName=name;contactAddress=address;contactPhoneContainer=phoneContainer;contactPhones=phones;contactAppend430=true;openContactPicker(true);
        };
        Spinner source=orderSpinner4221(sourceCol4221,"Источник клиента",sources,old.optString("source"));

        if (index < 0) {
            TextView existing4981=text("Мои клиенты",13,true);existing4981.setTextColor(BLUE);existing4981.setGravity(Gravity.CENTER_VERTICAL);existing4981.setMinHeight(dp(44));existing4981.setOnClickListener(v->chooseClient(name,phoneContainer,phones,address,source));clientHeading4981.addView(existing4981,new LinearLayout.LayoutParams(-2,-2));
        }

        LinearLayout repeat = vertical(); clientCard.addView(repeat);
        final String[] lastRepeat = {null};
        Runnable refreshRepeat = () -> {
            String entered = collectPhones(phones);
            if (entered.equals(lastRepeat[0])) return;
            lastRepeat[0] = entered; repeat.removeAllViews();
            ArrayList<Integer> matches = new ArrayList<>();
            Set<String> enteredNumbers498=MagicSearch.exactPhones498(entered);
            if(enteredNumbers498.isEmpty())return;
            Map<Integer,Long> matchTimes498=new HashMap<>();
            double total = 0;
            for (int j=orders.length()-1;j>=0;j--) {
                if(j==index) continue;
                JSONObject candidate=orders.optJSONObject(j); if(candidate==null) continue;
                boolean match=MagicSearch.intersectsPhones498(candidate.optString("phone"),enteredNumbers498);
                if(match){ matches.add(j);matchTimes498.put(j,effectiveTime441(candidate));if(!deleted401(candidate)) total+=received(candidate); }
            }
            if(matches.isEmpty()) return;
            matches.sort((a,b)->Long.compare(matchTimes498.get(b),matchTimes498.get(a)));
            JSONObject latest=orders.optJSONObject(matches.get(0));
            final double repeatTotal4221=total;
            Button repeatButton4221=action453("Повторный клиент · "+matches.size()+"  ›",()->{
                dialog4().setTitle("Повторный клиент: "+latest.optString("name"))
                    .setMessage("Заказов: "+matches.size()+" • Выручка: "+money(repeatTotal4221)+"\nПоследнее обращение: "+effectiveLabel441(latest))
                    .setPositiveButton("Заполнить",(d,w)->{name.setText(latest.optString("name"));address.setText(latest.optString("address"));ArrayList<String> merged=phoneNumbers(latest.optString("phone"));merged.addAll(phoneNumbers(collectPhones(phones)));fillPhones(phoneContainer,phones,MagicMultiContact430.join(merged));})
                    .setNeutralButton("Заказы",(d,w)->{LinearLayout history=vertical();ScrollView sc=new ScrollView(this);sc.addView(history);for(int j:matches){JSONObject item=orders.optJSONObject(j);if(item==null)continue;history.addView(text(orderNumber(item)+" • "+item.optString("date")+"\n"+item.optString("problem")+" • "+(deleted401(item)?"Удалён":item.optString("status")),14,false));history.addView(orderAmounts442(item));}dialog4().setTitle("Предыдущие заказы").setView(sc).setPositiveButton("Закрыть",null).show();})
                    .setNegativeButton("Закрыть",null).show();
            });repeatButton4221.setTextSize(13);repeat.addView(repeatButton4221);
        };
        if(index<0){ phoneContainer.setTag(refreshRepeat); phoneContainer.getViewTreeObserver().addOnGlobalLayoutListener(()->refreshRepeat.run()); refreshRepeat.run(); }
        LinearLayout orderCard=orderSection4221(form,"Устройство и ремонт",2);
        LinearLayout repairRow4221=orderRow4221(orderCard);
        LinearLayout dateCol4221=orderColumn4221(repairRow4221,1.05f,false),deviceCol4221=orderColumn4221(repairRow4221,0.95f,true);
        Spinner type=orderSpinner4221(location454,
            "Вид обслуживания",
            new String[]{
                "Выезд на дом", "Удалённо", "У мастера"
            }, old.optString("type",index<0?prefs().getString("lastType34","Выезд на дом"):"Выезд на дом"));

        ArrayList<String> deviceTypes = new ArrayList<>(Arrays.asList(
            "", "Ноутбук", "ПК", "Моноблок", "Планшет", "Телефон"));
        String previousDevice = old.optString("device");
        if (!previousDevice.isEmpty() && !deviceTypes.contains(previousDevice)) deviceTypes.add(previousDevice);
        Spinner device=orderSpinner4221(deviceCol4221,"Устройство / модель",deviceTypes.toArray(new String[0]),previousDevice);
        EditText problem=orderField4221(orderCard,"Неисправность",old.optString("problem"),true);

        String dateValue = old.optString("date");
        if (index < 0 && dateValue.isEmpty()) {
            dateValue = formatDate(
                new Date(), "dd.MM.yyyy HH:mm");
        }

        EditText date=orderField4221(dateCol4221,"Дата и время",dateValue,false);date.setTextSize(13);

        date.setFocusable(false);
        date.setOnClickListener(v -> pickDate(date, true));

        date.setTextColor(BLUE);

        LinearLayout statusCard455=vertical();statusCard455.setBackground(shape(surface,MagicDesign.CARD_RADIUS));
        LinearLayout.LayoutParams statusLp4221=new LinearLayout.LayoutParams(-1,-2);statusLp4221.setMargins(0,dp(3),0,dp(3));form.addView(statusCard455,0,statusLp4221);compactCard4221(statusCard455);
        LinearLayout topRow4221=orderRow4221(statusCard455);
        LinearLayout statusInput498=orderColumn4221(topRow4221,1,false),assigneeRow4981=orderColumn4221(topRow4221,1,true);
        final String[] assignment4981={masterForm?uid48:index<0&&!restoringAssignment4981?uid48:old.optString("assignedUid493",""),masterForm?"Я (мастер)":index<0&&!restoringAssignment4981?"Я (владелец)":old.optString("assignedName493","")};
        if(fromChat4140!=null&&cloudOwner48){assignment4981[0]=fromChat4140;assignment4981[1]=chatNames411.getOrDefault(fromChat4140,"Мастер");}
        final String[] formStatuses=masterForm?(!isActive(old.optString("status"))?new String[]{old.optString("status")}:Arrays.copyOf(statuses,6)):statuses;
        Spinner status=orderSpinner4221(statusInput498,"Статус заказа",formStatuses,old.optString("status"));
        TextView assigneeCaption4221=muted("Исполнитель",12);compactLabel4221(assigneeCaption4221);assigneeRow4981.addView(assigneeCaption4221);
        TextView assigneeText4981=text(assigneeLabel4981(assignment4981,masterForm),14,true);assigneeText4981.setTextColor(BLUE);assigneeText4981.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);assigneeText4981.setSingleLine(true);assigneeText4981.setEllipsize(android.text.TextUtils.TruncateAt.END);assigneeText4981.setPadding(dp(8),0,dp(4),0);assigneeText4981.setBackground(shape(darkMode?0xff30353e:0xfff4f5f8,9));assigneeRow4981.addView(assigneeText4981,new LinearLayout.LayoutParams(-1,dp(44)));
        if(!masterForm){View.OnClickListener pickAssignee4221=v->{if(assigneeText4981.isEnabled())chooseAssignee4981(assignment4981,assigneeText4981,teamAccountForm);};assigneeRow4981.setOnClickListener(pickAssignee4221);assigneeText4981.setOnClickListener(pickAssignee4221);}

        if(finishOrder498&&Arrays.asList(formStatuses).contains("Выполнен"))status.setSelection(Arrays.asList(formStatuses).indexOf("Выполнен"));
        if (!masterForm && refusalEditIndex == index) { status.setSelection(Arrays.asList(statuses).indexOf("Отказ от ремонта")); refusalEditIndex = -2; }
        LinearLayout refusalCard = section455(form, "Отказ от ремонта",5);
        Spinner refusalReason = spinner453(refusalCard, "Причина отказа", new String[]{"Не устроила стоимость", "Ремонт нецелесообразен", "Клиент передумал", "Нет необходимых запчастей", "Купил новую технику", "Обратился к другому мастеру", "Другая причина"}, old.optString("refusalReason"));
        EditText refusalComment = field453(refusalCard,"Комментарий",old.optString("refusalComment"));
        adaptiveOrderText4311(refusalComment);
        EditText refusalPaid = field453(refusalCard,"Оплата диагностики / выезда, ₽",old.optString("refusalPaid","0"));
        refusalPaid.setInputType(8194);
        status.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){ public void onNothingSelected(android.widget.AdapterView<?> p) {} public void onItemSelected(android.widget.AdapterView<?> p, View v,int pos,long id){ refusalCard.setVisibility("Отказ от ремонта".equals(formStatuses[pos]) ? View.VISIBLE : View.GONE); if(draftCapture!=null)draftCapture.run(); }});
        refusalCard.setVisibility("Отказ от ремонта".equals(status.getSelectedItem().toString()) ? View.VISIBLE : View.GONE);
        // The footer is a sibling of the weighted form ScrollView: it never scrolls away.
        LinearLayout bottom=vertical();bottom.setBackgroundColor(BG);bottom.setPadding(dp(10),0,dp(10),dp(3));editor.addView(bottom,new LinearLayout.LayoutParams(-1,-2));
        LinearLayout panel498=card(bottom);compactCard4221(panel498);
        LinearLayout summary498=horizontal();summary498.setGravity(Gravity.CENTER_VERTICAL);panel498.addView(summary498,new LinearLayout.LayoutParams(-1,-2));
        View wallet498=new AccentIcon455(3);wallet498.setBackground(shape(soft455(3),9));summary498.addView(wallet498,new LinearLayout.LayoutParams(dp(28),dp(28)));
        TextView financeTitle4221=text("Финансы",15,true);financeTitle4221.setTextColor(accent455(3));financeTitle4221.setPadding(dp(7),0,0,0);summary498.addView(financeTitle4221,new LinearLayout.LayoutParams(0,-2,1));
        if(index>=0&&!masterForm){
            Button delete4221=secondary("Удалить",()->delete401(Collections.singleton(old.optLong("id"))));
            delete4221.setTextSize(12);delete4221.setTextColor(RED);delete4221.setBackground(shape(darkMode?0xff492b35:0xfffef2f2,9));delete4221.setPadding(dp(6),0,dp(6),0);delete4221.setMinimumWidth(0);delete4221.setMinWidth(0);delete4221.setContentDescription("Удалить заказ");
            LinearLayout.LayoutParams deleteLp4221=new LinearLayout.LayoutParams(-2,dp(44));deleteLp4221.rightMargin=dp(5);summary498.addView(delete4221,deleteLp4221);
        }
        Button toggle498=button455("Подробнее  ›",()->{});toggle498.setTextSize(13);toggle498.setPadding(dp(8),0,dp(8),0);toggle498.setMinHeight(dp(44));toggle498.setMinWidth(0);toggle498.setMinimumWidth(0);summary498.addView(toggle498,new LinearLayout.LayoutParams(-2,dp(44)));
        LinearLayout financeTotals4221=horizontal();financeTotals4221.setGravity(Gravity.CENTER_VERTICAL);panel498.addView(financeTotals4221,new LinearLayout.LayoutParams(-1,-2));
        LinearLayout result498=orderColumn4221(financeTotals4221,1.15f,false),amounts498=orderColumn4221(financeTotals4221,1.85f,true);
        TextView summaryLabel498=muted(masterForm?"Заработок мастера":"Чистый доход",11);result498.addView(summaryLabel498);
        TextView summaryProfit498=text("—",21,true);summaryProfit498.setTextColor(accent455(3));summaryProfit498.setAutoSizeTextTypeUniformWithConfiguration(11,21,1,android.util.TypedValue.COMPLEX_UNIT_SP);result498.addView(summaryProfit498,new LinearLayout.LayoutParams(-1,dp(28)));
        amounts498.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout receivedCol4221=orderColumn4221(amounts498,1,false),costCol4221=orderColumn4221(amounts498,1,true);
        receivedCol4221.addView(muted("Получено",11));costCol4221.addView(muted("Расходы",11));
        TextView summaryPrice498=text("—",15,true),summaryCost498=text("—",15,true);
        for(TextView t:new TextView[]{summaryPrice498,summaryCost498}){t.setSingleLine(true);t.setAutoSizeTextTypeUniformWithConfiguration(10,15,1,android.util.TypedValue.COMPLEX_UNIT_SP);}
        receivedCol4221.addView(summaryPrice498,new LinearLayout.LayoutParams(-1,dp(28)));costCol4221.addView(summaryCost498,new LinearLayout.LayoutParams(-1,dp(28)));
        // Bound the expanded editor when the keyboard or a small screen reduces space.
        ScrollView financeScroll498=new ScrollView(this){
            @Override protected void onMeasure(int w,int h){
                int limit=dp(280);int mode=View.MeasureSpec.getMode(h);
                if(mode!=View.MeasureSpec.UNSPECIFIED)limit=Math.min(limit,View.MeasureSpec.getSize(h));
                super.onMeasure(w,View.MeasureSpec.makeMeasureSpec(Math.max(0,limit),View.MeasureSpec.AT_MOST));
            }
        };
        financeScroll498.setFillViewport(false);panel498.addView(financeScroll498,new LinearLayout.LayoutParams(-1,-2));
        LinearLayout financeCard=vertical();financeCard.setPadding(0,dp(4),0,0);financeScroll498.addView(financeCard);
        financeScroll498.setVisibility(View.GONE);
        final WorkFinance4222[] workFinance4222={null};
        final Runnable expandFinance498=()->{if(workFinance4222[0]!=null)workFinance4222[0].refresh();financeScroll498.setVisibility(View.VISIBLE);amounts498.setVisibility(View.GONE);toggle498.setText("Свернуть  ⌄");};
        final Runnable collapseFinance498=()->{if(workFinance4222[0]!=null&&!workFinance4222[0].apply(true))return;hideKeyboard();financeCard.clearFocus();form.requestFocus();financeScroll498.setVisibility(View.GONE);amounts498.setVisibility(View.VISIBLE);toggle498.setText("Подробнее  ›");};
        toggle498.setOnClickListener(v->{if(financeScroll498.getVisibility()==View.VISIBLE)collapseFinance498.run();else expandFinance498.run();});

        LinearLayout financeInputs4222=orderRow4221(financeCard);
        LinearLayout priceCol4222=orderColumn4221(financeInputs4222,1,false),expenseCol4222=orderColumn4221(financeInputs4222,1,true);
        EditText price=orderField4221(priceCol4222,"Взял с клиента, ₽",old.optBoolean("priceSpecified",old.has("price")&&!old.isNull("price"))?old.optString("price"):"",false);
        EditText expense=orderField4221(expenseCol4222,"Расходы, ₽",old.optString("expense"),false);

        price.setInputType(8194);
        expense.setInputType(8194);

        TextView profit=summaryProfit498;

        final String[] financeBase496={"",""};
        Runnable updateProfit = () -> {
            summaryPrice498.setText(financeSummary498(price,!masterForm||balanceRight497("price")));
            summaryCost498.setText(financeSummary498(expense,!masterForm||balanceRight497("cost")));
            try {
                if(masterForm){double confirmed=balanceValue497(old,"reward");boolean changed=!price.getText().toString().equals(financeBase496[0])||!expense.getText().toString().equals(financeBase496[1]);double preview=changed?calculatedReward498(old,price.length()==0?Double.NaN:number(price),expense.length()==0?Double.NaN:number(expense)):confirmed;profit.setText(!balanceRight497("reward")?"Скрыто":balanceMoney497(preview));return;}
                double result = number(price) - number(expense);
                profit.setText(money(result));

                profit.setTextColor(
                    result > 0 ? accent455(3) : result < 0 ? RED : MUTED);

            } catch (Exception e) {
                profit.setText("—");
                profit.setTextColor(MUTED);
            }
        };

        TextWatcher watcher = new TextWatcher() {

            public void beforeTextChanged(
                CharSequence s, int start,
                int count, int after) {}

            public void onTextChanged(
                CharSequence s, int start,
                int before, int count) {

                updateProfit.run();
            }

            public void afterTextChanged(Editable e) {}
        };

        price.addTextChangedListener(watcher);
        expense.addTextChangedListener(watcher);
        updateProfit.run();

        LinearLayout extraCard = orderCard;

        EditText notes=orderField4221(extraCard,"Список проделанных работ",old.optString("notes"),true);
        financeCard.addView(button455("Готово",collapseFinance498));
        


        form.removeView(refusalCard);form.addView(refusalCard);


        if(index<0){
            draftCapture=()->{try{JSONObject d=new JSONObject();
                d.put("name",name.getText().toString());d.put("phone",collectPhones(phones));d.put("address",address.getText().toString());d.put("type",type.getSelectedItem().toString());d.put("device",device.getSelectedItem().toString());d.put("problem",problem.getText().toString());d.put("date",date.getText().toString());d.put("status",status.getSelectedItem().toString());d.put("source",source.getSelectedItem().toString());d.put("price",price.getText().toString());d.put("priceSpecified",price.length()>0);d.put("expense",expense.getText().toString());d.put("notes",notes.getText().toString());d.put("refusalReason",refusalReason.getSelectedItem().toString());d.put("refusalComment",refusalComment.getText().toString());d.put("refusalPaid",refusalPaid.getText().toString());
                d.put("assignedUid493",assignment4981[0]);d.put("assignedName493",assignment4981[1]);
                if(old.optJSONArray("calc37")!=null)d.put("calc37",old.optJSONArray("calc37"));
                if(workFinance4222[0]!=null){JSONArray draftWorks=workFinance4222[0].draft();if(draftWorks!=null)d.put("workDraft4222",draftWorks);}
                String value=d.toString();if(!value.equals(prefs().getString("draft34","")))prefs().edit().putString("draft34",value).commit();
            }catch(Exception ignored){}};
            final Runnable capture=draftCapture;
            TextWatcher dw=new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){capture.run();}public void afterTextChanged(Editable e){}};
            for(EditText e:new EditText[]{name,address,problem,date,price,expense,notes,refusalComment,refusalPaid})e.addTextChangedListener(dw);
            form.getViewTreeObserver().addOnGlobalLayoutListener(()->{if(draftCapture==capture)capture.run();});
            for(Spinner sp:new Spinner[]{type,device,source,refusalReason})sp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onNothingSelected(AdapterView<?> p){}public void onItemSelected(AdapterView<?> p,View v,int pos,long id){if(draftCapture==capture)capture.run();}});
            capture.run();
        }
        if(masterForm){
            lockForm496(clientCard);lockForm496(location454);lockForm496(date);lockForm496(device);lockForm496(refusalCard);
            clientCard.setEnabled(true);
            price.setText("");expense.setText("");refusalPaid.setText("—");profit.setText("—");
            tfPrepareInput496(price,financeBase496,0,teamIdForm,teamRevForm,"price","tfViewPrice496","tfEditPrice496",teamDraftForm);
            tfPrepareInput496(expense,financeBase496,1,teamIdForm,teamRevForm,"cost","tfViewCost496","tfEditCost496",teamDraftForm);
            updateProfit.run();
            if(rejectedForm){
                if(right495("editProblem495"))problem.setText(teamDraftForm.optString("problem",old.optString("problem")));
                if(right495("editNotes495"))notes.setText(teamDraftForm.optString("notes",old.optString("notes")));
                String proposed=teamDraftForm.optString("status",old.optString("status"));
                if(right495("editStatus495")&&validStatus494(old.optString("status"),proposed))status.setSelection(Arrays.asList(formStatuses).indexOf(proposed));
                form.addView(muted("Предыдущая правка не применена. Проверь данные перед повторным сохранением.",13));
                form.addView(secondary("Удалить черновик",()->{if(!teamAccountForm.equals(uid48)||cloudOwner48)return;try{JSONObject q=teamQueue494();JSONObject entry=q.optJSONObject(teamIdForm);if(entry!=null&&"rejected".equals(entry.optString("state"))){q.remove(teamIdForm);if(!prefs().edit().putString(TEAM_QUEUE494,q.toString()).commit())throw new IOException();hideKeyboard();render();}}catch(Exception e){toast("Не удалось удалить черновик");}}));
            }
            if(!right495("editProblem495"))lockField496(orderCard,problem);
            if(!right495("editNotes495"))lockField496(orderCard,notes);
            if(finishOrder498&&Arrays.asList(formStatuses).contains("Выполнен"))status.setSelection(Arrays.asList(formStatuses).indexOf("Выполнен"));
            if(finishOrder498||!right495("editStatus495")||!isActive(old.optString("status")))lockForm496(status);
            for(int j=0;j<form.getChildCount();j++){View child=form.getChildAt(j);if(child instanceof Button&&"Удалить заказ".contentEquals(((Button)child).getText()))lockForm496(child);}
        }
        // Only users allowed to edit both the charged amount and notes get the inline work list.
        if(!masterForm||(tfRight496("tfEditPrice496")&&right495("editNotes495")))workFinance4222[0]=new WorkFinance4222(financeCard,price,notes,masterForm,index,old);
        if(draftCapture!=null)draftCapture.run();
        final boolean[] allowDuplicate={false}, duplicateDialog181={false};
        final String editorAccount181=uid48;
        final java.util.function.BooleanSupplier liveEditor181=()->editing&&editorView181==editor&&editor.isAttachedToWindow()&&editorAccount181.equals(uid48)&&cloudAllowed48&&!blocked36;
        final Runnable[] saveAction=new Runnable[1];
        saveAction[0]=() -> {
            if(!liveEditor181.getAsBoolean()||duplicateDialog181[0])return;
            if(!can48(index<0?"ordersCreate":"ordersEdit")){toast("Сохранение запрещено лицензией");return;}
            if(!masterForm&&archived4241(profiles495.get(assignment4981[0]))&&(index<0||!assignment4981[0].equals(old.optString("assignedUid493")))){toast("Мастер в корзине. Выберите другого исполнителя.");return;}
            if(workFinance4222[0]!=null&&!workFinance4222[0].apply(true)){expandFinance498.run();return;}

            if(masterForm){try{if("Выполнен".equals(status.getSelectedItem().toString())){if(!"Выполнен".equals(old.optString("status"))&&!right495("editStatus495")){toast("Нет права закрывать заказ");return;}if(right495("editNotes495")&&notes.getText().toString().trim().isEmpty()){toast("Укажи проделанные работы");return;}if(tfRight496("tfEditPrice496")&&price.getText().toString().trim().isEmpty()){expandFinance498.run();price.requestFocus();toast("Укажи стоимость заказа (0, если бесплатно)");return;}if(tfRight496("tfEditCost496")&&expense.getText().toString().trim().isEmpty()){expandFinance498.run();expense.requestFocus();toast("Укажи расходы (0, если их нет)");return;}}JSONObject fin=new JSONObject();EditText[] inputs={price,expense};String[] fs={"priceCents496","costCents496"},rs={"tfEditPrice496","tfEditCost496"};for(int i=0;i<inputs.length;i++){String v=inputs[i].getText().toString().trim();if(tfRight496(rs[i])&&!v.isEmpty()){long cents=tfInputCents496(v);if(financeBase496[i].isEmpty()||cents!=tfInputCents496(financeBase496[i]))fin.put(fs[i],cents);}}saveTeamForm496(teamIdForm,teamAccountForm,teamRevForm,teamOwnerForm,status.getSelectedItem().toString(),problem.getText().toString(),notes.getText().toString(),fin);}catch(Exception e){toast("Проверь финансовые суммы");}return;}

            if (parseDate(date.getText().toString()) == null && (index<0 || !date.getText().toString().equals(old.optString("date")))) {

                toast("Выбери корректную дату заказа");
                return;
            }

            try {
                JSONObject o = new JSONObject(old.toString());
                // Дублирование создаёт НОВЫЙ облачный документ, а не заменяет оригинал.
                if(index<0){o.remove("cloudId49");o.remove("assignedUid493");o.remove("assignedName493");o.remove("tfReceiptCents496");o.remove("tfReceiptMaster496");}

                o.put("assignedUid493",assignment4981[0]);o.put("assignedName493",assignment4981[0].isEmpty()?"":assignment4981[0].equals(uid48)?"Я сам":assignment4981[1]);
                o.put("name", name.getText().toString().trim());
                o.put("phone", collectPhones(phones));
                o.put("address", address.getText().toString().trim());
                o.put("type", type.getSelectedItem().toString());
                o.put("device", device.getSelectedItem().toString());
                o.put("problem", problem.getText().toString());
                String chosenDate441=date.getText().toString();
                // This field is the planned service date, never the actual closure timestamp.
                o.put("date",chosenDate441);
                if(index<0){o.remove("status");o.remove("completedAt");}
                recordStatus(o, status.getSelectedItem().toString());
                if (refused(o)) { o.put("refusalReason",refusalReason.getSelectedItem().toString()); o.put("refusalComment",refusalComment.getText().toString()); o.put("refusalPaid",number(refusalPaid)); }
                o.put("source", source.getSelectedItem().toString());
                o.put("price", number(price));
                o.put("priceSpecified", !price.getText().toString().trim().isEmpty());
                o.put("expense", number(expense));

                o.remove("workDraft4222"); // Incomplete form rows are local draft data only.
                o.put("notes", notes.getText().toString());
                o.put("updatedAt", System.currentTimeMillis());

                if(index<0 && !allowDuplicate[0]){int match=duplicateIndex(o);if(match>=0){JSONObject existing=orders.optJSONObject(match);duplicateDialog181[0]=true;AlertDialog duplicate181=dialog4().setTitle("Возможный дубликат").setMessage(orderNumber(existing)+" • "+existing.optString("name")+"\n"+existing.optString("problem")).setNegativeButton("Отмена",null).setNeutralButton("Открыть заказ",(d,w)->{if(!liveEditor181.getAsBoolean())return;if(draftCapture!=null)draftCapture.run();draftCapture=null;editOrder(match);}).setPositiveButton("Создать новый",(d,w)->{duplicateDialog181[0]=false;if(!liveEditor181.getAsBoolean())return;allowDuplicate[0]=true;saveAction[0].run();}).create();duplicate181.setOnDismissListener(d->duplicateDialog181[0]=false);duplicate181.show();return;}}
                if (index < 0) {
                    o.put("id", nextId++);
                    o.put("createdAt", System.currentTimeMillis());
                    orders.put(o);

                } else {
                    orders.put(index, o);
                }

                if (!selectedClient.isEmpty()) {
                    selectedClient = clientKey(o);
                }

                save();
                if(index<0&&fromChat4140!=null&&fromChat4140.equals(o.optString("assignedUid493")))stageOrderChat4140(o,fromChat4140,fromEpoch4140);
                if(index<0){draftCapture=null;prefs().edit().remove("draft34").putString("lastType34",o.optString("type")).commit();}
                hideKeyboard();
                render();
                toast("Заказ сохранён");
                if(index<0&&returnNew4141)restoreChat4141();

            } catch (Exception e) {
                toast("Проверь стоимость и расходы");
            }
        };
        final boolean[] saved35={false};
        Runnable commit451=()->{if(saved35[0]||!liveEditor181.getAsBoolean()||duplicateDialog181[0])return;saved35[0]=true;try{saveAction[0].run();}finally{if(liveEditor181.getAsBoolean())saved35[0]=false;}};editorSave181=commit451;topSave451.setOnClickListener(v->commit451.run());
        if(masterForm&&finishOrder498){Button done=button("Выполнен".equals(old.optString("status"))?"Сохранить изменения":"Сохранить и закрыть заказ",commit451);form.addView(done);}

        

        form.setFocusableInTouchMode(true);
        form.requestFocus();
        if(finishOrder498)expandFinance498.run();
    }

    private String financeSummary498(EditText e,boolean visible){
        if(!visible)return "Скрыто";
        if(e.getText().toString().trim().isEmpty())return "—";
        try{return money(number(e));}catch(Exception ignored){return "—";}
    }

    private double number(EditText e) {

        String s = e.getText().toString().trim()
            .replace(" ", "")
            .replace("\u00a0", "")
            .replace("\u202f", "")
            .replace(",", ".");

        if (s.isEmpty()) return 0;

        double n = Double.parseDouble(s);

        if (n > MAX_MONEY36 || n < 0 || Double.isNaN(n) ||
            Double.isInfinite(n)) {

            throw new IllegalArgumentException();
        }

        return n;
    }

    // =====================================
    // КЛИЕНТСКАЯ БАЗА 2.4
    // =====================================

    private String normalizePhone(String phone){return MagicSearch.normalizePhone(phone);}
    private boolean matchesPhone(String phone,String query){return MagicSearch.matchesPhone(phone,query);}

    private String clientKey(JSONObject o) {

        ArrayList<String> numbers = phoneNumbers(o.optString("phone"));
        String phone = numbers.isEmpty() ? "" : normalizePhone(numbers.get(0));

        if (!phone.isEmpty()) {
            return "phone:" + phone;
        }

        if (o.optString("name").trim().isEmpty() && o.optString("address").trim().isEmpty()) {
            return "order:" + o.optString("id");
        }
        return "name:" +
            o.optString("name").trim()
                .toLowerCase(Locale.ROOT) + "|" +
            o.optString("address").trim()
                .toLowerCase(Locale.ROOT);
    }

    private LinkedHashMap<String, ArrayList<Integer>> groups4;
    private LinkedHashMap<String, ArrayList<Integer>>
        clientGroups() {
        if(groups4!=null)return groups4;

        LinkedHashMap<String, ArrayList<Integer>> groups =
            new LinkedHashMap<>();

        for (int i = orders.length() - 1; i >= 0; i--) {

            JSONObject o = orders.optJSONObject(i);

            if (o == null) continue;

            String key = clientKey(o);

            if (!groups.containsKey(key)) {
                groups.put(key, new ArrayList<>());
            }

            groups.get(key).add(i);
        }

        groups4=groups; return groups;
    }

    private String clientPhones430(ArrayList<Integer> ids){
        ArrayList<String> numbers=new ArrayList<>();for(int i:ids){JSONObject o=orders.optJSONObject(i);if(o!=null&&!deleted401(o))numbers.addAll(phoneNumbers(o.optString("phone")));}
        return MagicMultiContact430.join(numbers);
    }
    private double clientRevenue(ArrayList<Integer> ids) {
        double total = 0;

        for (int index : ids) {
            JSONObject o = orders.optJSONObject(index);

            if (o != null && !deleted401(o)) {
                total += (completed458(o)||refused(o))?balanceValue497(o,"reward"):0;
            }
        }

        return total;
    }

    private void clients() {

        content.addView(muted("Всего клиентов: "+clientCount411(false),13));
        LinearLayout searchRow44=horizontal();
        EditText search = new EditText(this);

        search.setSingleLine(true);
        search.setTextSize(14);
        search.setHint("Имя, телефон или адрес");
        search.setText(clientSearch);

        styleInput(search);
        searchRow44.addView(search,new LinearLayout.LayoutParams(0,dp(44),1)); TextView sortButton44=text("↕",24,true);sortButton44.setGravity(Gravity.CENTER);sortButton44.setTextColor(BLUE);sortButton44.setBackground(shape(surface,10));sortButton44.setContentDescription("Сортировка клиентов");searchRow44.addView(sortButton44,new LinearLayout.LayoutParams(dp(48),dp(48)));content.addView(searchRow44);
        int sort44=clientSort44();content.addView(muted("Сортировка: "+CLIENT_SORT44[sort44],12));sortButton44.setOnClickListener(v->{hideKeyboard();final int[] choice={clientSort44()};dialog4().setTitle("Сортировка клиентов").setSingleChoiceItems(CLIENT_SORT44,choice[0],(d,i)->choice[0]=i).setNegativeButton("Отмена",null).setPositiveButton("Применить",(d,i)->{prefs().edit().putInt("clientSort44",choice[0]).apply();selectedClients411.clear();render();}).show();});
        LinearLayout list = vertical();
        content.addView(list);

        fillClients(list);

        search.addTextChangedListener(new TextWatcher() {

            public void beforeTextChanged(
                CharSequence s, int start,
                int count, int after) {}

            public void onTextChanged(
                CharSequence s, int start,
                int before, int count) {

                clientSearch = s.toString();
                if(selectingClients411()){selectedClients411.clear();render();}else debounce41(()->fillClients(list));
            }

            public void afterTextChanged(Editable e) {}
        });

        content.setFocusableInTouchMode(true);
        content.requestFocus();
    }

    private static final String[] CLIENT_SORT44={"По имени: А–Я","По имени: Я–А","Последние обращения","Давние обращения","Больше заказов","Меньше заказов","Больше выручка","Меньше выручка"};
    private int clientSort44(){return Math.max(0,Math.min(7,prefs().getInt("clientSort44",2)));}
    private long clientDate44(ArrayList<Integer> ids){long max=0;for(int i:ids){JSONObject o=orders.optJSONObject(i);if(o==null)continue;max=Math.max(max,effectiveTime441(o));}return max;}
    private boolean clientMatch44(String value,String q){return MagicSearch.matchesWords(value,MagicSearch.words(q));}
    private void fillClients(LinearLayout list) {
        visibleClients411.clear();

        list.removeAllViews(); ArrayList<java.util.function.Consumer<LinearLayout>> rows=new ArrayList<>();

        String q = clientSearch.trim()
            .toLowerCase(Locale.ROOT);

        final String[] words180=MagicSearch.words(q);final String phoneQuery180=MagicSearch.phoneQuery(q);
        ArrayList<Map.Entry<String,ArrayList<Integer>>> sorted44=new ArrayList<>(clientGroups().entrySet());
        final int mode44=clientSort44();final java.text.Collator collator44=java.text.Collator.getInstance(new Locale("ru","RU"));
        Map<String,Integer> counts44=new HashMap<>();Map<String,Long> dates44=new HashMap<>();Map<String,Double> revenues44=new HashMap<>();Map<String,String> names44=new HashMap<>();
        for(Map.Entry<String,ArrayList<Integer>> e:sorted44){ArrayList<Integer> live=clientLive4310(e.getKey());dates44.put(e.getKey(),clientDate44(live));revenues44.put(e.getKey(),clientRevenue(live));counts44.put(e.getKey(),live.size());JSONObject o=orders.optJSONObject(live.isEmpty()?e.getValue().get(0):live.get(0));names44.put(e.getKey(),o==null?"":o.optString("name"));}
        sorted44.sort((a,b)->{String x=a.getKey(),y=b.getKey();int c;switch(mode44/2){case 0:c=collator44.compare(names44.get(x),names44.get(y));break;case 1:c=Long.compare(dates44.get(y),dates44.get(x));break;case 2:c=Integer.compare(counts44.get(y),counts44.get(x));break;default:c=Double.compare(revenues44.get(y),revenues44.get(x));}if(mode44%2==1)c=-c;return c==0?x.compareTo(y):c;});
        for (Map.Entry<String, ArrayList<Integer>> entry : sorted44) {

            String key = entry.getKey();
            if(clientDeleted411(key))continue;
            ArrayList<Integer> ids = entry.getValue();

            JSONObject o = orders.optJSONObject(ids.get(0));

            if (o == null) continue;

            boolean matches = q.isEmpty();

            if(!matches)for (int index : ids) {

                JSONObject item = orders.optJSONObject(index);

                if (item == null) continue;

                String searchable =
                    item.optString("name") + " " +
                    item.optString("phone") + " " +
                    item.optString("address");

                if (MagicSearch.matchesWords(searchable,words180) ||
                    MagicSearch.matchesPhoneDigits(item.optString("phone"),phoneQuery180)) {

                    matches = true;
                    break;
                }
            }

            if (!matches) continue;

            visibleClients411.add(key);
            rows.add(parent->clientCard4310(parent,key));
        }

        rows41(list,rows,"Клиенты не найдены");
    }

    // Crystal client cards: use existing client identity and permissions, never snapshot indices in actions.
    private ArrayList<Integer> clientLive4310(String key){
        ArrayList<Integer> live=new ArrayList<>(),group=clientGroups().get(key);
        if(group!=null)for(int i:group){JSONObject o=orders.optJSONObject(i);if(o!=null&&!deleted401(o)&&key.equals(clientKey(o)))live.add(i);}
        live.sort((a,b)->MagicClientExperience4310.compare(effectiveTime441(orders.optJSONObject(a)),a,effectiveTime441(orders.optJSONObject(b)),b));
        return live;
    }
    private boolean clientAccess4310(String account,int session,String key){
        return expressSessionValid433(account,session)&&can48("clientsView")&&!clientDeleted411(key)&&clientGroups().containsKey(key)&&page.equals("Клиенты")&&selectedClient.isEmpty()&&!editing&&detailOrder451<0;
    }
    private boolean clientAction4310(String account,int session,String key){
        if(!clientAccess4310(account,session,key)){toast("Клиент недоступен или обновился");return false;}
        if(selectingClients411()){toggleClient411(key,false);return false;}
        return true;
    }
    private void clientContact4310(String account,int session,String key,boolean copy){
        if(!clientAction4310(account,session,key))return;
        ArrayList<String> numbers=phoneNumbers(clientPhones430(clientLive4310(key)));
        if(numbers.isEmpty()){toast("Телефон не указан");return;}
        java.util.function.Consumer<String> action=n->{
            if(!clientAction4310(account,session,key))return;
            if(!phoneNumbers(clientPhones430(clientLive4310(key))).contains(n)){toast("Номер изменился");return;}
            if(copy)copyPhone430(n);else callClient(n);
        };
        if(numbers.size()==1){action.accept(numbers.get(0));return;}
        String[] choices=numbers.toArray(new String[0]);dialog4().setTitle(copy?"Копировать номер":"Выберите телефон").setItems(choices,(d,i)->action.accept(choices[i])).setNegativeButton("Отмена",null).show();
    }
    private void clientRepeat4310(String account,int session,String key){
        if(!clientAction4310(account,session,key)||!cloudOwner48||!can48("ordersCreate"))return;
        ArrayList<Integer> live=clientLive4310(key);if(live.isEmpty()){toast("Нет доступных заказов клиента");return;}
        JSONObject latest=orders.optJSONObject(live.get(0));
        try{JSONObject seed=new JSONObject();seed.put("name",latest.optString("name"));seed.put("address",latest.optString("address"));seed.put("phone",clientPhones430(live));hideKeyboard();editOrder(-1,seed);}catch(Exception e){toast("Не удалось открыть заказ");}
    }
    private FrameLayout clientPhoneButton4310(int icon,String label,Runnable action){
        FrameLayout b=new FrameLayout(this);b.setBackground(shape(studioSecondary423(),9));b.addView(new NavIcon(icon,BLUE),new FrameLayout.LayoutParams(dp(19),dp(19),Gravity.CENTER));b.setContentDescription(label);b.setFocusable(true);b.setOnClickListener(v->action.run());feedback47(b);return b;
    }
    private void clientCard4310(LinearLayout parent,String key){
        ArrayList<Integer> ids=clientGroups().get(key);if(ids==null||ids.isEmpty()||clientDeleted411(key))return;
        ArrayList<Integer> live=clientLive4310(key);JSONObject o=orders.optJSONObject(live.isEmpty()?ids.get(0):live.get(0));if(o==null)return;
        final String account=uid48;final int session=expressSession433;
        final boolean selection=selectingClients411();
        LinearLayout c=card(parent);c.setPadding(dp(10),dp(8),dp(10),dp(8));
        LinearLayout.LayoutParams cp=(LinearLayout.LayoutParams)c.getLayoutParams();cp.topMargin=dp(2);cp.bottomMargin=dp(2);c.setLayoutParams(cp);
        if(selection&&selectedClients411.contains(key))c.setBackground(shape(studioSecondary423(),MagicDesign.CARD_RADIUS));
        View.OnClickListener open=v->{if(!clientAction4310(account,session,key))return;hideKeyboard();push466();selectedClient=key;render();};
        View.OnLongClickListener hold=v->{if(clientAccess4310(account,session,key)){toggleClient411(key,false);return true;}return false;};
        c.setOnClickListener(open);c.setOnLongClickListener(hold);
        LinearLayout header=horizontal();header.setGravity(Gravity.CENTER_VERTICAL);
        if(selection){CheckBox check=new CheckBox(this);check.setChecked(selectedClients411.contains(key));header.addView(check);check.setOnClickListener(v->{if(clientAccess4310(account,session,key))toggleClient411(key,false);});}
        String name=o.optString("name").trim(),address=o.optString("address").trim(),all=clientPhones430(live);
        ArrayList<String> numbers=phoneNumbers(all);String title=MagicClientExperience4310.title(name,address,numbers.isEmpty()?"":prettyPhone4(numbers.get(0)));
        LinearLayout titleBox=vertical();TextView titleView=compactText437(title,15,true);titleBox.addView(titleView);
        if(!address.isEmpty()&&!address.equalsIgnoreCase(title))titleBox.addView(compactMuted437(address,12));
        header.addView(titleBox,new LinearLayout.LayoutParams(0,-2,1));
        LinearLayout amount=vertical();amount.setGravity(Gravity.END);amount.setPadding(dp(6),0,0,0);
        double net=clientRevenue(live);TextView sum=compactText437(balanceLabel497(net,"reward"),14,true);sum.setTextColor(balanceRight497("reward")&&Double.isFinite(net)?(net<0?RED:GREEN):MUTED);amount.addView(sum);amount.addView(compactMuted437("Чистый доход",10));header.addView(amount,new LinearLayout.LayoutParams(-2,-2));header.addView(compactMuted437(" ›",18));c.addView(header);header.setOnClickListener(open);header.setOnLongClickListener(hold);
        if(!numbers.isEmpty()){
            LinearLayout phone=expressInfo431(c,new NavIcon(5,BLUE),prettyPhone4(numbers.get(0))+(numbers.size()>1?"  +"+(numbers.size()-1):""),14,true);((TextView)phone.getChildAt(1)).setTextColor(BLUE);
            if(!selection){for(int i=0;i<2;i++){final boolean copy=i==0;FrameLayout action=clientPhoneButton4310(copy?7:5,copy?"Копировать телефон":"Позвонить",()->clientContact4310(account,session,key,copy));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(44),dp(44));lp.leftMargin=dp(3);phone.addView(action,lp);}}
            phone.setOnClickListener(open);phone.setOnLongClickListener(hold);
        }else c.addView(compactMuted437("Телефон не указан",12));
        LinearLayout meta=horizontal();meta.setGravity(Gravity.CENTER_VERTICAL);meta.setPadding(0,dp(3),0,dp(3));
        meta.addView(compactMuted437(count452(live.size()),12),new LinearLayout.LayoutParams(0,-2,1));long date=clientDate44(live);meta.addView(compactMuted437(date>0?"Последний: "+formatDate(new Date(date),"dd.MM.yyyy"):"Нет даты обращения",12));c.addView(meta);meta.setOnClickListener(open);meta.setOnLongClickListener(hold);
        if(selection)return;
        line454(c);
        LinearLayout toggle=horizontal();toggle.setGravity(Gravity.CENTER_VERTICAL);toggle.setMinimumHeight(dp(44));toggle.setPadding(dp(6),0,dp(6),0);toggle.setBackground(shape(studioSecondary423(),9));toggle.setFocusable(true);
        TextView label=compactText437("История обслуживания · "+live.size(),13,true);label.setTextColor(BLUE);toggle.addView(label,new LinearLayout.LayoutParams(0,-2,1));TextView arrow=compactText437("⌄",18,true);arrow.setTextColor(BLUE);toggle.addView(arrow);c.addView(toggle);
        LinearLayout details=vertical();details.setVisibility(View.GONE);c.addView(details);
        toggle.setContentDescription("Раскрыть историю обслуживания");
        toggle.setOnClickListener(v->{if(!clientAction4310(account,session,key))return;boolean show=details.getVisibility()!=View.VISIBLE;details.removeAllViews();if(show)clientHistory4310(details,account,session,key,MagicClientExperience4310.PAGE_SIZE);details.setVisibility(show?View.VISIBLE:View.GONE);arrow.setText(show?"⌃":"⌄");toggle.setContentDescription(show?"Свернуть историю обслуживания":"Раскрыть историю обслуживания");});feedback47(toggle);
    }
    private void clientHistory4310(LinearLayout details,String account,int session,String key,int limit){
        details.removeAllViews();ArrayList<Integer> live=clientLive4310(key);int end=Math.min(limit,live.size());
        if(end==0)details.addView(compactMuted437("Нет доступных заказов",12));
        for(int pos=0;pos<end;pos++){
            JSONObject o=orders.optJSONObject(live.get(pos));if(o==null)continue;
            final long id=o.optLong("id",-1);final String orderKey=orderKey432(o);
            LinearLayout row=horizontal();row.setGravity(Gravity.CENTER_VERTICAL);row.setMinimumHeight(dp(44));row.setPadding(dp(5),dp(4),dp(5),dp(4));
            LinearLayout left=vertical();String[] fault=MagicExpress431.fault(o.optString("device"),o.optString("problem"));left.addView(compactText437(fault[0],13,true));long t=effectiveTime441(o);left.addView(compactMuted437((t>0?formatDate(new Date(t),"dd.MM.yyyy"):"Дата не указана")+" · "+o.optString("status"),11));row.addView(left,new LinearLayout.LayoutParams(0,-2,1));
            if(balanceRight497("price")&&(completed458(o)||refused(o))){TextView price=compactText437(balanceLabel497(balanceValue497(o,"price"),"price"),12,true);price.setTextColor(GREEN);price.setPadding(dp(4),0,0,0);row.addView(price);}row.addView(compactMuted437(" ›",16));
            row.setFocusable(true);row.setOnClickListener(v->{if(!clientAction4310(account,session,key))return;int i=expressIndex431(account,session,id,orderKey);JSONObject fresh=orders.optJSONObject(i);if(i<0||fresh==null||deleted401(fresh)||!key.equals(clientKey(fresh))){toast("Заказ недоступен или обновился");return;}hideKeyboard();openOrder451(i);});details.addView(row);if(pos+1<end)line454(details);
        }
        if(end<live.size())details.addView(action453("Показать ещё · "+(live.size()-end),()->{if(clientAction4310(account,session,key))clientHistory4310(details,account,session,key,MagicClientExperience4310.nextLimit(limit));}));
        if(cloudOwner48&&can48("ordersCreate")&&!live.isEmpty())details.addView(action453("+ Новый заказ для клиента",()->clientRepeat4310(account,session,key)));
    }

    private void clientStat465(LinearLayout parent,String label,String value,int kind,int color){
        if(parent.getChildCount()>0)line454(parent);LinearLayout row=horizontal();row.setGravity(Gravity.CENTER_VERTICAL);row.setMinimumHeight(dp(44));row.addView(new HomeIcon393(kind,color),new LinearLayout.LayoutParams(dp(24),dp(24)));TextView name=text(label,15,false);name.setPadding(dp(8),0,dp(4),0);row.addView(name,new LinearLayout.LayoutParams(0,-2,1));TextView amount=text(value,18,true);amount.setGravity(Gravity.END);amount.setMaxWidth(dp(160));row.addView(amount);parent.addView(row);
    }
    private void clientDetails(String key) {

        ArrayList<Integer> ids = clientGroups().get(key);

        Button back465=action453(
            "‹ Назад", () -> {
                onBackPressed();
            });back465.setTextColor(link456());content.addView(back465);

        if (ids == null || ids.isEmpty()) {
            empty(content, "Клиент не найден");
            return;
        }

        JSONObject client =
            orders.optJSONObject(ids.get(0));

        if (client == null) return;

        String name = client.optString("name");
        String allPhone430=clientPhones430(ids);final String phone=allPhone430.isEmpty()?client.optString("phone"):allPhone430;
        String address = client.optString("address");

        int completed = 0;
        int active = 0;


        double revenue = 0;
        double costs = 0;

        Date firstDate = null;
        Date lastDate = null;

        for (int index : ids) {

            JSONObject o = orders.optJSONObject(index);
            if (o == null) continue;

            String s = o.optString("status");

            if (!deleted401(o) && s.equals("Выполнен")) {
                completed++;
                revenue += balanceValue497(o,"price");

            } else if (!deleted401(o) && refused(o)) {
                revenue += balanceValue497(o,"price");
            } else if (isActive(s)) {
                if(!deleted401(o))active++;
            }

            if (!deleted401(o)) costs += balanceValue497(o,"cost");



            Date d = effectiveDate441(o);

            if (d != null) {

                if (firstDate == null ||
                    d.before(firstDate)) {

                    firstDate = d;
                }

                if (lastDate == null ||
                    d.after(lastDate)) {

                    lastDate = d;
                }
            }
        }

        LinearLayout header465=vertical();header465.setGravity(Gravity.CENTER_HORIZONTAL);header465.setPadding(0,dp(4),0,dp(12));
        FrameLayout avatar465=new FrameLayout(this);avatar465.setBackground(shape(darkMode?0xff293e60:0xffdfe7f4,32));
        FrameLayout.LayoutParams icon465=new FrameLayout.LayoutParams(dp(36),dp(36),Gravity.CENTER);avatar465.addView(new NavIcon(2,darkMode?0xff82b5ff:BLUE),icon465);header465.addView(avatar465,new LinearLayout.LayoutParams(dp(64),dp(64)));
        String heading465=!name.trim().isEmpty()?name:!address.trim().isEmpty()?address:!phone.trim().isEmpty()?prettyPhones4(phone):"Клиент без контактов";
        TextView headingView465=center456(heading465,26,true);headingView465.setPadding(0,dp(8),0,dp(4));header465.addView(headingView465,new LinearLayout.LayoutParams(-1,-2));
        if(firstDate!=null){TextView meta465=center456("Клиент с "+formatDate(firstDate,"dd.MM.yyyy"),13,false);meta465.setTextColor(MUTED);header465.addView(meta465,new LinearLayout.LayoutParams(-1,-2));}content.addView(header465);
        LinearLayout actions=horizontal();actions.setPadding(0,0,0,dp(4));
        if(!phone.isEmpty())action456(actions,"Звонок",5,()->callClient(phone));
        if(!address.isEmpty())action456(actions,"Карта",6,()->openAddress(address));
        if(!phone.isEmpty())action456(actions,"Копия",8,()->copyPhone430(phone));
        action456(actions,"Заказ",10,()->{try{JSONObject seed=new JSONObject(client.toString());seed.put("phone",phone);editOrder(-1,seed);}catch(Exception e){toast("Не удалось открыть заказ");}});content.addView(actions);
        LinearLayout fin=card(content);fin.setPadding(dp(12),dp(10),dp(12),dp(10));double net=clientRevenue(ids);
        fin.addView(muted("Чистый доход",13));TextView netText=text(balanceLabel497(net,"reward"),30,true);netText.setTextColor(net<0?RED:net>0?GREEN:DARK);netText.setMaxLines(2);fin.addView(netText);line454(fin);
        LinearLayout totals=horizontal(),grossBox=vertical(),costBox=vertical();grossBox.addView(muted("Общий доход",13));grossBox.addView(text(balanceLabel497(revenue,"price"),18,true));costBox.addView(muted("Расходы",13));TextView costText=text(balanceLabel497(costs,"cost"),18,true);costText.setTextColor(RED);costBox.addView(costText);totals.addView(grossBox,new LinearLayout.LayoutParams(0,-2,1));totals.addView(costBox,new LinearLayout.LayoutParams(0,-2,1));fin.addView(totals);
        LinearLayout info=card(content);for(String n:phoneNumbers(phone))value456(info,"Телефон из заказов",prettyPhone4(n),true);value456(info,"Адрес",address,false);if(firstDate!=null)value456(info,"Первое обращение",formatDate(firstDate,"dd.MM.yyyy"),false);if(lastDate!=null)value456(info,"Последнее обращение",formatDate(lastDate,"dd.MM.yyyy"),false);if(cloudOwner48&&can48("ordersEdit")){for(int i:ids){JSONObject target=orders.optJSONObject(i);if(target==null||deleted401(target))continue;final long targetId=target.optLong("id");info.addView(action453("Изменить номера в последнем заказе ›",()->{int current=navOrderIndex466(targetId);JSONObject fresh=orders.optJSONObject(current);if(cloudOwner48&&can48("ordersEdit")&&fresh!=null&&!deleted401(fresh))editOrder(current);else toast("Заказ недоступен");}));break;}}
        if(info.getChildCount()==0)content.removeView(info);
        content.addView(text("Статистика клиента",19,true));LinearLayout stats465=card(content);
        clientStat465(stats465,"Всего заказов",String.valueOf(ids.size()),9,link456());
        clientStat465(stats465,"Выполнено",String.valueOf(completed),5,GREEN);
        clientStat465(stats465,"Активные заказы",String.valueOf(active),4,link456());
        clientStat465(stats465,"Средний чек",balanceLabel497(MagicFinance.averageNet(net,completed),"reward"),6,link456());
        content.addView(text("История заказов",19,true));

        ArrayList<Integer> sorted =
            new ArrayList<>(ids);

        Collections.sort(sorted, (a, b) -> {

            JSONObject oa = orders.optJSONObject(a);
            JSONObject ob = orders.optJSONObject(b);

            Date da = effectiveDate441(oa);

            Date db = effectiveDate441(ob);

            long ta = da == null ? Long.MIN_VALUE : da.getTime();
            long tb = db == null ? Long.MIN_VALUE : db.getTime();

            int compare = Long.compare(tb, ta);

            return compare != 0 ?
                compare : Integer.compare(b, a);
        });

        for (int index : sorted) {
            showOrder(content, index);
        }
    }

    private void copyValue(String label, String value) {

        android.content.ClipboardManager clipboard =
            (android.content.ClipboardManager)
            getSystemService(CLIPBOARD_SERVICE);

        if (clipboard != null) {

            clipboard.setPrimaryClip(
                ClipData.newPlainText(label, value));

            toast(label + " скопирован");
        }
    }

    private void chooseClient(
        EditText name, LinearLayout phoneContainer, ArrayList<EditText> phones,
        EditText address, Spinner source) {

        ArrayList<JSONObject> clients = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();

        for (ArrayList<Integer> ids :
             clientGroups().values()) {

            JSONObject o =
                orders.optJSONObject(ids.get(0));

            if (o == null) continue;

            try{JSONObject copy=new JSONObject(o.toString());String merged=clientPhones430(ids);if(!merged.isEmpty())copy.put("phone",merged);o=copy;}catch(Exception ignored){}
            clients.add(o);
            labels.add(o.optString("name") + "\n" + o.optString("phone"));
        }

        if (clients.isEmpty()) {
            toast("Клиентов пока нет");
            return;
        }

        LinearLayout form = vertical();
        form.setPadding(dp(16), dp(8), dp(16), dp(8));

        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setHint("Имя или телефон");
        styleInput(search);

        form.addView(search);

        ListView list = new ListView(this);

        form.addView(list,
            new LinearLayout.LayoutParams(-1, dp(300)));

        ArrayList<Integer> positions = new ArrayList<>();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            this,
            android.R.layout.simple_list_item_1,
            new ArrayList<String>());

        list.setAdapter(adapter);

        Runnable update = () -> {

            String q = search.getText().toString()
                .trim().toLowerCase(Locale.ROOT);

            positions.clear();
            adapter.clear();

            for (int i = 0; i < clients.size(); i++) {

                JSONObject o = clients.get(i);

                if (labels.get(i).toLowerCase(Locale.ROOT)
                    .contains(q) ||
                    matchesPhone(o.optString("phone"), q)) {

                    positions.add(i);
                    adapter.add(labels.get(i));
                }
            }

            adapter.notifyDataSetChanged();
        };

        update.run();

        AlertDialog dialog = dialog4()
            .setTitle("Выбор клиента")
            .setView(form)
            .setNegativeButton("Отмена", null)
            .create();

        search.addTextChangedListener(new TextWatcher() {

            public void beforeTextChanged(
                CharSequence s, int start,
                int count, int after) {}

            public void onTextChanged(
                CharSequence s, int start,
                int before, int count) {

                update.run();
            }

            public void afterTextChanged(Editable e) {}
        });

        list.setOnItemClickListener((p, v, position, id) -> {

            JSONObject o = clients.get(
                positions.get(position));

            name.setText(o.optString("name"));
            fillPhones(phoneContainer, phones, o.optString("phone"));
            address.setText(o.optString("address"));
            source.setSelection(2);

            dialog.dismiss();
        });

        dialog.show();
    }

    // =====================================
    // ФИНАНСЫ
    // =====================================

    private long startOfDay(long time) {

        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(time);

        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);

        return c.getTimeInMillis();
    }

    private long[] periodRange() {

        Calendar c = Calendar.getInstance();

        c.setTimeInMillis(startOfDay(
            System.currentTimeMillis()));

        long start;
        long end;

        switch (period) {

            case "Сегодня":
                start = c.getTimeInMillis();
                c.add(Calendar.DAY_OF_YEAR, 1);
                end = c.getTimeInMillis();
                break;

            case "Неделя":

                int offset =
                    (c.get(Calendar.DAY_OF_WEEK) + 5) % 7;

                c.add(Calendar.DAY_OF_YEAR, -offset);
                start = c.getTimeInMillis();
                c.add(Calendar.DAY_OF_YEAR, 7);
                end = c.getTimeInMillis();
                break;

            case "Месяц":
                c.set(Calendar.DAY_OF_MONTH, 1);
                start = c.getTimeInMillis();
                c.add(Calendar.MONTH, 1);
                end = c.getTimeInMillis();
                break;

            case "Год":
                c.set(Calendar.DAY_OF_YEAR, 1);
                start = c.getTimeInMillis();
                c.add(Calendar.YEAR, 1);
                end = c.getTimeInMillis();
                break;

            case "Свой период":
                return new long[]{customStart, customEnd};

            default:
                return new long[]{
                    Long.MIN_VALUE, Long.MAX_VALUE};
        }

        return new long[]{start, end};
    }

    

    private void choosePeriod() {

        dialog4()
            .setTitle("Отчётный период")
            .setItems(periods, (dialog, which) -> {

                if (which == 5) {

                    chooseCustomPeriod();

                } else {

                    period = periods[which];
                    savePeriod();
                    render();
                }
            })
            .setNegativeButton("Отмена", null)
            .show();
    }

    private void chooseCustomPeriod() {

        LinearLayout form = vertical();

        form.setPadding(dp(18), dp(8), dp(18), dp(12));

        Calendar c = Calendar.getInstance();
        c.set(Calendar.DAY_OF_MONTH, 1);

        String startValue = formatDate(
            c.getTime(), "dd.MM.yyyy");

        String endValue = formatDate(
            new Date(), "dd.MM.yyyy");

        if (customStart > 0 &&
            customEnd < Long.MAX_VALUE) {

            startValue = formatDate(
                new Date(customStart), "dd.MM.yyyy");

            endValue = formatDate(
                new Date(customEnd - 1), "dd.MM.yyyy");
        }

        EditText from = field(form,
            "Дата начала", startValue);

        EditText to = field(form,
            "Дата окончания", endValue);

        from.setFocusable(false);
        to.setFocusable(false);

        from.setOnClickListener(v -> pickDate(from, false));
        to.setOnClickListener(v -> pickDate(to, false));

        AlertDialog d = dialog4()
            .setTitle("Свой период")
            .setView(form)
            .setNegativeButton("Отмена", null)
            .setPositiveButton("Применить", null)
            .create();

        d.show();

        d.getButton(AlertDialog.BUTTON_POSITIVE)
            .setOnClickListener(v -> {

                Date a = parseDate(from.getText().toString());
                Date b = parseDate(to.getText().toString());

                if (a == null || b == null ||
                    a.getTime() > b.getTime()) {

                    toast("Проверь даты периода");
                    return;
                }

                customStart = startOfDay(a.getTime());

                Calendar end = Calendar.getInstance();

                end.setTimeInMillis(startOfDay(b.getTime()));
                end.add(Calendar.DAY_OF_YEAR, 1);

                customEnd = end.getTimeInMillis();

                period = "Свой период";

                savePeriod();
                d.dismiss();
                render();
            });
    }

    private boolean expenseScreen42=false;
    private boolean detail443=false;
    private boolean homeDetail458=false;
    private String query443="";
    private int filter443=0, sort443=0;
    private long[] range443;
    private String expenseCategory42="Все категории";
    private long expenseFrom42=Long.MIN_VALUE, expenseTo42=Long.MAX_VALUE;
    private static class Totals42 {
        double revenue, orderCosts, extraCosts, completedProfit463, teamRewards; boolean worker; double workerNet; int completed, undated;
        double costs(){return orderCosts+extraCosts;}
        double profit(){return worker?workerNet:revenue-costs()-teamRewards;}
        double averageNet174(){return MagicFinance.averageNet(profit(),completed);}
    }
    private boolean matches42(Date d,long[] r){return r[0]==Long.MIN_VALUE&&r[1]==Long.MAX_VALUE || d!=null&&d.getTime()>=r[0]&&d.getTime()<r[1];}
    private boolean orderIncluded443(JSONObject o,long[] r){return o!=null&&!deleted401(o)&&matches42(effectiveDate441(o),r);}
    private boolean extraIncluded443(JSONObject e,long[] r){return e!=null&&matches42(parseDate(e.optString("date")),r);}
    private Totals42 totals42(long[] r, TreeMap<Long,double[]> buckets,int unit){
        return totals42(r,buckets,unit,false);
    }
    private boolean completed458(JSONObject o){return o!=null&&"Выполнен".equals(o.optString("status"));}
    private Totals42 totals42(long[] r, TreeMap<Long,double[]> buckets,int unit,boolean completedOnly){
        Totals42 t=new Totals42();t.worker=!cloudOwner48;boolean scoped=cloudOwner48&&"Финансы".equals(page)&&(!expenseScreen42||detail443&&!homeDetail458)&&!completedOnly;
        JSONObject tfRows=cloudOwner48?tfState().optJSONObject("rows"):null;
        for(int i=0;i<orders.length();i++){
            JSONObject o=orders.optJSONObject(i);if(o==null||deleted401(o))continue;
            Date d=effectiveDate441(o);if(d==null)t.undated++;
            if(scoped&&!financeOrder173(o))continue;
            if(!matches42(d,r)||(completedOnly&&!completed458(o)&&!refused(o)))continue;
            if(!cloudOwner48){if(completed458(o)||refused(o)){double g=balanceValue497(o,"price"),c=balanceValue497(o,"cost"),w=balanceValue497(o,"reward");t.revenue+=g;t.orderCosts+=c;t.workerNet+=w;if(completed458(o)){t.completed++;t.completedProfit463+=g;}if(!Double.isNaN(g)&&!Double.isNaN(c))bucket42(buckets,d,unit,g,c);}continue;}
            JSONObject accrual=tfRows==null?null:tfRows.optJSONObject(tfOrder(o));double reward=accrual==null?0:accrual.optLong("reward")/100.0;t.teamRewards+=reward;
            double cost=o.optDouble("expense",0), income=0;t.orderCosts+=cost;
            if(o.optString("status").equals("Выполнен")||refused(o)){income=received(o);t.revenue+=income;if(!refused(o)){t.completed++;t.completedProfit463+=income-cost-reward;}}
            bucket42(buckets,d,unit,income,cost);
        }
        for(int i=0;i<expenses.length();i++){
            JSONObject e=expenses.optJSONObject(i);if(e==null||(scoped&&!financeExtra173()))continue;Date d=parseDate(e.optString("date"));if(!matches42(d,r))continue;
            double cost=e.optDouble("amount",0);t.extraCosts+=cost;bucket42(buckets,d,unit,0,cost);
        }return t;
    }
    private long bucketKey42(long time,int unit){Calendar c=Calendar.getInstance();c.setTimeInMillis(startOfDay(time));if(unit==Calendar.HOUR_OF_DAY){Calendar a=Calendar.getInstance();a.setTimeInMillis(time);c.set(Calendar.HOUR_OF_DAY,a.get(Calendar.HOUR_OF_DAY));}else if(unit==Calendar.MONTH)c.set(Calendar.DAY_OF_MONTH,1);else if(unit==Calendar.YEAR)c.set(Calendar.DAY_OF_YEAR,1);return c.getTimeInMillis();}
    private void bucket42(TreeMap<Long,double[]> map,Date d,int unit,double income,double cost){if(map==null||d==null)return;long key=bucketKey42(d.getTime(),unit);double[] v=map.get(key);if(v==null){v=new double[2];map.put(key,v);}v[0]+=income;v[1]+=cost;}
    
    private void financeInfo42(int undated){if(!cloudOwner48){dialog4().setTitle("Как считаются финансы").setMessage("Средний чек: чистый заработок за выбранный период / количество выполненных заказов. При отсутствии выполненных заказов — 0 ₽. Заработок — вознаграждение по условиям сотрудничества. При гибкой ставке сначала из суммы каждого заказа вычитаются его расходы, затем ставка выбирается по чистому доходу и применяется ко всей этой сумме. Порог включается в новую ставку. Текущие условия не меняют условия уже закрытых заказов. Неподтверждённые суммы не заменяются нулём.").setPositiveButton("Закрыть",null).show();return;}dialog4().setTitle("Как считаются финансы").setMessage("Выручка: выполненные заказы и оплаченные отказы. Расходы по заказам учитываются независимо от статуса. Удалённые заказы исключены. Период определяется датой завершения или отказа; для активных заказов — датой заказа. Налоги учитываются при внесении в расходы. Не дублируйте расходы по заказам. Средний чек: чистый заработок за выбранный период / количество выполненных заказов. При отсутствии выполненных заказов — 0 ₽. Вознаграждения мастеров вычитаются из заработка владельца. Общие дополнительные расходы относятся к владельцу, не распределяются между мастерами. Средний чек учитывает все составляющие чистого заработка за выбранный период, включая дополнительные расходы и оплаченные отказы. График включает только записи с корректной датой."+(undated>0?"\nЗаказов без даты: "+undated+" (учитываются за всё время).":"")).setPositiveButton("Закрыть",null).show();}
    
    private void widget462(LinearLayout row,String label,String value,int kind,int color,int tint,Runnable action,boolean left){
        LinearLayout tile=vertical();tile.setPadding(dp(12),dp(10),dp(12),dp(10));tile.setBackground(shape(surface,20));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);lp.setMargins(left?0:dp(4),dp(4),left?dp(4):0,dp(4));row.addView(tile,lp);
        View icon=new FinanceIcon462(kind,color);icon.setBackground(shape(tint,9));tile.addView(icon,new LinearLayout.LayoutParams(dp(32),dp(32)));TextView name=muted(label,13);name.setPadding(0,dp(6),0,0);tile.addView(name);TextView amount=text(value+(action==null?"":"  ›"),24,true);amount.setTextColor(kind==1?color:DARK);amount.setMaxLines(2);amount.setAutoSizeTextTypeUniformWithConfiguration(12,24,1,android.util.TypedValue.COMPLEX_UNIT_SP);tile.addView(amount,new LinearLayout.LayoutParams(-1,dp(48)));if(action!=null){tile.setOnClickListener(v->action.run());tile.setFocusable(true);}
    }
    private class FinanceIcon462 extends View{
        final int kind,color;final Paint p=new Paint(3);FinanceIcon462(int k,int c){super(MainActivity.this);kind=k;color=c;}
        protected void onDraw(Canvas c){super.onDraw(c);c.save();float z=Math.min(getWidth(),getHeight())/32f;c.translate(getWidth()/2f,getHeight()/2f);c.scale(z,z);p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.8f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);if(kind==0||kind==1){int d=kind==0?-1:1;c.drawLine(-6*d,6*d,6*d,-6*d,p);c.drawLine(6*d,-6*d,0,-6*d,p);c.drawLine(6*d,-6*d,6*d,0,p);}else if(kind==2){c.drawCircle(0,0,9,p);c.drawLine(-4,0,-1,3,p);c.drawLine(-1,3,5,-4,p);}else{c.drawRoundRect(-10,-7,10,7,2,2,p);c.drawRoundRect(3,-3,10,3,1,1,p);c.drawPoint(6,0,p);}c.restore();}
    }
    
    private int financeSection173=0,financeMonth173=Integer.MIN_VALUE;
    private String financeMaster173="";
    private boolean financeOrder173(JSONObject o){return !cloudOwner48||tfScope==0||financeMaster173.equals(tfMaster(o));}
    private boolean financeExtra173(){return !cloudOwner48||tfScope==0||financeMaster173.isEmpty();}
    private Calendar financeCalendar173(){Calendar c=Calendar.getInstance();int key=financeMonth173==Integer.MIN_VALUE?c.get(Calendar.YEAR)*12+c.get(Calendar.MONTH):financeMonth173;c.clear();c.set(key/12,key%12,1);return c;}
    private long[] financeRange173(){Calendar c=financeCalendar173();long start=c.getTimeInMillis();c.add(Calendar.MONTH,1);return new long[]{start,c.getTimeInMillis()};}
    private String financeMonthLabel173(){String[] names={"Январь","Февраль","Март","Апрель","Май","Июнь","Июль","Август","Сентябрь","Октябрь","Ноябрь","Декабрь"};Calendar c=financeCalendar173();return names[c.get(Calendar.MONTH)]+" "+c.get(Calendar.YEAR);}
    private void financeMove173(int delta){Calendar c=financeCalendar173();c.add(Calendar.MONTH,delta);if(c.get(Calendar.YEAR)<1900||c.get(Calendar.YEAR)>2100)return;financeMonth173=c.get(Calendar.YEAR)*12+c.get(Calendar.MONTH);render();}
    private void financePickMonth173(){Calendar c=financeCalendar173();LinearLayout form=vertical();form.setPadding(dp(16),0,dp(16),0);NumberPicker month=new NumberPicker(this),year=new NumberPicker(this);month.setMinValue(1);month.setMaxValue(12);month.setDisplayedValues(new String[]{"Январь","Февраль","Март","Апрель","Май","Июнь","Июль","Август","Сентябрь","Октябрь","Ноябрь","Декабрь"});month.setValue(c.get(Calendar.MONTH)+1);year.setMinValue(1900);year.setMaxValue(2100);year.setValue(c.get(Calendar.YEAR));LinearLayout row=horizontal();row.addView(month,new LinearLayout.LayoutParams(0,-2,1));row.addView(year,new LinearLayout.LayoutParams(0,-2,1));form.addView(row);dialog4().setTitle("Выбрать месяц").setView(form).setNegativeButton("Отмена",null).setPositiveButton("Применить",(d,w)->{financeMonth173=year.getValue()*12+month.getValue()-1;render();}).show();}
    private void financeMonthBar173(long[] r){LinearLayout c=card(content),row=horizontal();c.setPadding(dp(8),dp(4),dp(8),dp(6));row.setGravity(Gravity.CENTER_VERTICAL);Button prev=action453("‹",()->financeMove173(-1)),next=action453("›",()->financeMove173(1));prev.setGravity(Gravity.CENTER);next.setGravity(Gravity.CENTER);prev.setContentDescription("Предыдущий месяц");next.setContentDescription("Следующий месяц");row.addView(prev,new LinearLayout.LayoutParams(dp(44),-2));Button label=action453(financeMonthLabel173()+"  ▾",()->financePickMonth173());label.setGravity(Gravity.CENTER);row.addView(label,new LinearLayout.LayoutParams(0,-2,1));row.addView(next,new LinearLayout.LayoutParams(dp(44),-2));c.addView(row);c.addView(center456(formatDate(new Date(r[0]),"dd.MM.yyyy")+" — "+formatDate(new Date(r[1]-1),"dd.MM.yyyy"),12,false));}
    private void financeTabs173(String[] names,int selected,java.util.function.IntConsumer change){LinearLayout row=horizontal();row.setPadding(dp(3),dp(3),dp(3),dp(3));row.setBackground(shape(darkMode?0xff38383a:0xffe5e8ef,18));for(int i=0;i<names.length;i++){final int n=i;TextView t=center456(names[i],13,i==selected);t.setTextColor(i==selected?link456():MUTED);if(i==selected)t.setBackground(shape(surface,15));t.setGravity(Gravity.CENTER);t.setMaxLines(2);t.setOnClickListener(v->change.accept(n));row.addView(t,new LinearLayout.LayoutParams(0,dp(42),1));}content.addView(row);}
    private LinkedHashMap<String,String> financeMasters173(){LinkedHashMap<String,String> names=new LinkedHashMap<>();names.put("","Я — владелец");for(DocumentSnapshot u:profiles495.values())if("master".equals(u.getString("role"))&&!uid48.equals(u.getId()))names.put(u.getId(),masterName495(u));for(int i=0;i<orders.length();i++){JSONObject o=orders.optJSONObject(i);if(o!=null&&!tfMaster(o).isEmpty()&&!names.containsKey(tfMaster(o)))names.put(tfMaster(o),assignedLabel495(o));}return names;}
    private void financeMasterDialog173(){if(!cloudOwner48||!cloudAllowed48)return;LinkedHashMap<String,String> names=financeMasters173();ArrayList<String> ids=new ArrayList<>(names.keySet());dialog4().setTitle("Выбор по мастеру").setItems(names.values().toArray(new String[0]),(d,w)->{if(!cloudOwner48||!cloudAllowed48)return;financeMaster173=ids.get(w);tfScope=1;render();}).setNegativeButton("Отмена",null).show();}
    private void financeChooseMaster173(){if(!cloudOwner48||!cloudAllowed48)return;if(db48==null){financeMasterDialog173();return;}final String account=uid48;db48.collection("users").get(Source.SERVER).addOnCompleteListener(t->{if(!cloudOwner48||!cloudAllowed48||!account.equals(uid48)||!"Финансы".equals(page)||expenseScreen42||isDestroyed())return;if(t.isSuccessful()){for(DocumentSnapshot u:t.getResult().getDocuments())if("master".equals(u.getString("role")))profiles495.put(u.getId(),u);}else toast("Нет связи: показаны известные мастера");financeMasterDialog173();});}
    private void financeDetails173(long[] r){if(!cloudOwner48)return;push466();range443=r.clone();homeDetail458=false;detail443=true;expenseScreen42=true;query443="";filter443=0;sort443=0;positions41.remove("Финансы||false||detail443");render();}
    private void financeExtraScreen173(){if(!cloudOwner48||!financeExtra173())return;push466();detail443=false;expenseScreen42=true;expenseCategory42="Все категории";expenseFrom42=Long.MIN_VALUE;expenseTo42=Long.MAX_VALUE;render();}
    private class FinanceRing173 extends View{final double fraction;final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);FinanceRing173(double f){super(MainActivity.this);fraction=f;setContentDescription("Доля чистого заработка");}protected void onDraw(Canvas c){super.onDraw(c);float x=getWidth()/2f,y=getHeight()/2f,r=Math.max(1,Math.min(x,y)-dp(9));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(10));p.setColor(darkMode?0xff40516b:0xffe4e9f2);c.drawCircle(x,y,r,p);if(Double.isFinite(fraction)&&fraction>=0&&fraction<=1){p.setColor(RED);c.drawCircle(x,y,r,p);p.setColor(GREEN);c.drawArc(x-r,y-r,x+r,y+r,-90,(float)(360*fraction),false,p);}p.setStyle(Paint.Style.FILL);p.setColor(DARK);p.setTextAlign(Paint.Align.CENTER);p.setTextSize(dp(15));c.drawText(Double.isFinite(fraction)?String.format(new Locale("ru","RU"),"%.1f%%",100*fraction):"—",x,y+dp(5),p);}}
    // Magic Daily Finance: read-only grouping, no modifications to the financial ledger.
    private String financeRenderedDay479="";
    private void dailyMetric479(LinearLayout row,String label,String value,int color){
        LinearLayout cell=vertical();cell.setPadding(dp(4),dp(2),dp(4),dp(2));cell.setGravity(Gravity.CENTER);
        TextView caption=center456(label,12,false);caption.setTextColor(MUTED);cell.addView(caption);
        TextView amount=center456(value,21,true);amount.setTextColor(color);amount.setMaxLines(2);amount.setAutoSizeTextTypeUniformWithConfiguration(11,21,1,android.util.TypedValue.COMPLEX_UNIT_SP);cell.addView(amount,new LinearLayout.LayoutParams(-1,dp(37)));
        row.addView(cell,new LinearLayout.LayoutParams(0,-2,1));
    }
    private boolean dailyShareRight479(){return cloudOwner48||balanceRight497("price")&&balanceRight497("cost")&&balanceRight497("reward");}
    private String dailyShareLabel479(double value){return !dailyShareRight479()?"Скрыто":!Double.isFinite(value)?"Нет данных":money(value);}
    private void dailyCommission479(LinearLayout parent){
        if(!commissionRight4271())return;
        LinearLayout c=card(parent);String label="Подробнее";
        if(uid48.equals(balanceAccount497)&&masterCommissionKnown4271&&masterCommission4271!=null&&!masterCommission4271.isEmpty())try{
            TeamFinance496.Terms terms=tfTerms(commissionJson4271(masterCommission4271));
            if(terms.mode==TeamFinance496.Mode.NET_TIERS){int lo=10000,hi=0;for(int bp:terms.rates){lo=Math.min(lo,10000-bp);hi=Math.max(hi,10000-bp);}label=(lo==hi?percent427(lo):percent427(lo)+"–"+percent427(hi))+" владельцу";}
            else if(terms.mode==TeamFinance496.Mode.NET_PERCENT||terms.mode==TeamFinance496.Mode.GROSS_PERCENT)label=percent427(10000-terms.basisPoints)+" владельцу";
            else label="Фиксированная сумма";
        }catch(Exception ignored){}
        LinearLayout body=vertical();body.setVisibility(View.GONE);
        financeLine451(c,"Моя процентная ставка",label,link456(),()->body.setVisibility(body.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE));
        c.addView(body);
        if(!uid48.equals(balanceAccount497)||!masterCommissionKnown4271)body.addView(muted("Условия ожидают синхронизации",13));
        else{try{commissionConditions4271(body,masterCommission4271==null||masterCommission4271.isEmpty()?null:commissionJson4271(masterCommission4271));}catch(Exception ex){body.addView(muted("Условия недоступны",13));}body.addView(muted("Текущие условия установлены владельцем · только просмотр",12));}
    }
    private String dailyRate479(JSONObject o,JSONObject state,double gross,double cost){
        if(!dailyShareRight479()||!Double.isFinite(gross)||!Double.isFinite(cost))return "";
        try{
            JSONObject terms;
            if(cloudOwner48){JSONObject a=state.optJSONObject("allocation"),al=a==null?null:a.optJSONObject(tfOrder(o));if(al!=null&&al.has("override"))return "Индивидуальная сумма";JSONObject frozen=state.optJSONObject("frozen");terms=frozen==null?null:frozen.optJSONObject(tfOrder(o));}
            else{Map<String,Object> policy=rewardPolicies498.get(policyKey498(o));if(policy==null)return "";if(policy.get("override") instanceof Number)return "Индивидуальная сумма";Object raw=policy.get("closed");terms=raw instanceof Map?commissionJson4271((Map<?,?>)raw):null;}
            if(terms==null)return "";TeamFinance496.Terms t=tfTerms(terms);
            if(t.mode==TeamFinance496.Mode.NET_PERCENT||t.mode==TeamFinance496.Mode.NET_TIERS)return percent427(10000-t.rate(tfCents(gross),tfCents(cost)))+" владельцу";
        }catch(Exception ignored){}
        return "";
    }
    // Shared read-only entry for the in-app report and the widget. No new accounting.
    private MagicDailyFinance.Entry dailyEntry490(JSONObject o,JSONObject state,JSONObject rows){
            double g=balanceValue497(o,"price"),c=balanceValue497(o,"cost"),earned,share;
            String master=cloudOwner48?tfMaster(o):"";
            if(cloudOwner48){JSONObject row=rows==null?null:rows.optJSONObject(tfOrder(o));
                if(master.isEmpty()){earned=g-c;share=0;}
                else if(row!=null&&master.equals(row.optString("master"))){earned=g-c-row.optLong("reward")/100.0;share=earned;}
                else{earned=g-c;share=g==0?0:Double.NaN;}
            }else{earned=balanceValue497(o,"reward");share=MagicDailyFinance.ownerShare(g,c,earned,commissionPolicyVisible427(o));}
        return new MagicDailyFinance.Entry(o.optLong("id",-1),orderNumber(o),master,dailyRate479(o,state,g,c),g,c,earned,share);
    }
    private final Runnable widgetUpdate490=()->publishWidgets490();
    private void queueWidgets490(){try{if(!MagicLiveWidgets.installed(this))return;cloudHandler48.removeCallbacks(widgetUpdate490);cloudHandler48.postDelayed(widgetUpdate490,250);}catch(Exception e){android.util.Log.w("MagicWidgets","Cannot schedule widget refresh",e);}}
    private void publishWidgets490(){
        if(!cloudAllowed48||!localReady48||blocked36||!MagicLiveWidgets.access(this)||!MagicLiveWidgets.installed(this))return;
        try{java.time.ZoneId zone=java.time.ZoneId.systemDefault();java.time.LocalDate today=java.time.LocalDate.now(zone);long from=today.atStartOfDay(zone).toInstant().toEpochMilli(),to=today.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli();
            MagicDailyFinance.Day day=new MagicDailyFinance.Day();JSONObject state=cloudOwner48?netLedger499():null,rows=state==null?null:state.optJSONObject("rows");
            for(int j=0;j<orders.length();j++){JSONObject o=orders.optJSONObject(j);if(o!=null&&MagicDailyFinance.included(completed458(o),deleted401(o),o.optLong("completedAt"),from,to))day.add(dailyEntry490(o,state,rows),cloudOwner48);}
            boolean missing=!cloudOwner48&&orders.length()==0&&!prefs().contains("orders");
            String earned=missing?"Нет данных":balanceLabel497(day.earned,"reward"),share=missing?"Нет данных":dailyShareLabel479(day.share);
            MagicLiveWidgets.publish(this,uid48,ReminderReceiver.scope(this),earned,share,day.entries.size(),chatValid411()&&!chatLatest411.isEmpty()?chatUnread411():-1,cloudOwner48&&can48("ordersCreate"));
        }catch(Exception e){MagicLiveWidgets.invalidateFinance(this,uid48);android.util.Log.w("MagicWidgets","Widget snapshot unavailable",e);}
    }
    private boolean widgetToday490(JSONObject o){Date d=parseDate(o.optString("date"));return d!=null&&MagicWidgetPolicy.sameDay(d.getTime(),System.currentTimeMillis(),java.time.ZoneId.systemDefault());}
    private void openWidget490(Intent i){
        if(i==null||!MagicLiveWidgets.ACTION.equals(i.getAction())||!cloudAllowed48||!localReady48||blocked36)return;
        String action=i.getStringExtra("widgetAction490");if(action==null)return;
        i.removeExtra("widgetAction490");if(!MagicLiveWidgets.validIntent(this,i)||!uid48.equals(i.getStringExtra("widgetUid490"))||!ReminderReceiver.scope(this).equals(i.getStringExtra("widgetScope490"))||!MagicLiveWidgets.access(this))return;
        if(editing){toast("Сначала завершите редактирование заказа");return;}
        if(chatOpen411())closeChatList186();
        switch(action){
            case "home":switch421("Главная",false);break;
            case "finance":financeMonth173=Integer.MIN_VALUE;tfScope=0;financeSection173=0;switch421("Финансы",false);if("Финансы".equals(page)&&detailOrder451<0)render();break;
            case "chats":openMessenger411();break;
            case "create":if(cloudOwner48&&can48("ordersCreate"))editOrder(-1);else toast("Создание доступно владельцу");break;
            case "orders":case "today":push466();detailOrder451=-1;workerFilter495="*";settings39="";page="Заказы";filter="today".equals(action)?"Сегодня":"Все заказы";searchQuery="";orderScroll=0;warrantyScreen=false;selected401.clear();prefs().edit().putString("filter34",filter).apply();invalidate473();render();break;
            case "order":case "call":case "route":long id=i.getLongExtra("widgetOrder490",-1);String key=i.getStringExtra("widgetKey490");int index=navOrderIndex466(id);JSONObject o=orders.optJSONObject(index);
                if(o==null||deleted401(o)||!MagicWidgetPolicy.matches(key,MagicLiveWidgets.key(o),id,o.optLong("id"))||!MagicLiveWidgets.orderAvailable(this,key,id)){toast("Заказ недоступен или изменён. Обновите список.");break;}
                if("call".equals(action)){callClient(o.optString("phone"));break;}if("route".equals(action)){if("Выезд на дом".equals(o.optString("type"))&&!o.optString("address").trim().isEmpty())openAddress(o.optString("address"));else toast("Адрес выезда не указан");break;}openOrder451(index);break;
        }
    }
    private void dailyReports479(long[] range){
        if(!cloudAllowed48)return;
        final java.time.ZoneId zone=java.time.ZoneId.systemDefault();
        java.time.LocalDate today=java.time.LocalDate.now(zone);
        TreeMap<java.time.LocalDate,MagicDailyFinance.Day> days=new TreeMap<>(Collections.reverseOrder());
        JSONObject state=cloudOwner48?netLedger499():null,rows=state==null?null:state.optJSONObject("rows");int missing=0;
        for(int i=0;i<orders.length();i++){
            JSONObject o=orders.optJSONObject(i);if(o==null||deleted401(o)||!completed458(o)||!financeOrder173(o))continue;
            long at=o.optLong("completedAt",0);
            if(at<=0){if(matches42(effectiveDate441(o),range))missing++;continue;}
            if(!MagicDailyFinance.included(true,false,at,range[0],range[1]))continue;
            java.time.LocalDate key=MagicDailyFinance.day(at,zone);
            MagicDailyFinance.Day day=days.get(key);if(day==null){day=new MagicDailyFinance.Day();days.put(key,day);}
            day.add(dailyEntry490(o,state,rows),cloudOwner48);
        }
        Calendar selected=financeCalendar173();boolean current=selected.get(Calendar.YEAR)==today.getYear()&&selected.get(Calendar.MONTH)==today.getMonthValue()-1;
        if(current){MagicDailyFinance.Day d=days.get(today);if(d==null)d=new MagicDailyFinance.Day();
            LinearLayout c=card(content);financeLine451(c,"Итоги за сегодня",count452(d.entries.size()),DARK,null);line452(c);
            LinearLayout row=horizontal();c.addView(row);
            dailyMetric479(row,cloudOwner48?"Мой доход":"Мой заработок",balanceLabel497(d.earned,"reward"),d.earned<0?RED:GREEN);
            dailyMetric479(row,cloudOwner48?"От команды":"Владельцу",dailyShareLabel479(d.share),link456());
            if(cloudOwner48){financeLine451(c,"Личные / без назначения",money(d.personal),DARK,null);dailyTeam479(c,d);}
            else if(dailyShareRight479()&&Double.isFinite(d.share)){final double sum=d.share;c.addView(secondary("Копировать отчисления",()->{if(cloudAllowed48&&dailyShareRight479())copyValue("Сумма отчислений",java.math.BigDecimal.valueOf(sum).setScale(2,java.math.RoundingMode.HALF_UP).stripTrailingZeros().toPlainString());}));}
        }
        content.addView(text("Ежедневные отчёты",18,true));
        if(days.isEmpty())content.addView(muted("Нет выполненных заказов с датой закрытия за выбранный месяц",13));
        else{
            LinearLayout list=card(content);int index=0;
            for(Map.Entry<java.time.LocalDate,MagicDailyFinance.Day> e:days.entrySet()){
                if(index++>0)line452(list);MagicDailyFinance.Day d=e.getValue();java.time.LocalDate date=e.getKey();
                String dateText=date.format(java.time.format.DateTimeFormatter.ofPattern("d MMMM",new Locale("ru","RU")));
                String label=(date.equals(today)?"Сегодня, ":date.equals(today.minusDays(1))?"Вчера, ":"")+dateText;
                LinearLayout header=horizontal();header.setGravity(Gravity.CENTER_VERTICAL);header.setMinimumHeight(dp(54));
                LinearLayout left=vertical();left.addView(text(label,14,true));left.addView(muted(count452(d.entries.size()),12));header.addView(left,new LinearLayout.LayoutParams(0,-2,1));
                LinearLayout right=vertical();right.setGravity(Gravity.END);TextView income=text(balanceLabel497(d.earned,"reward"),16,true);income.setTextColor(d.earned<0?RED:GREEN);right.addView(income);TextView share=text((cloudOwner48?"От команды: ":"Владельцу: ")+dailyShareLabel479(d.share),12,false);share.setTextColor(link456());right.addView(share);header.addView(right,new LinearLayout.LayoutParams(-2,-2));
                TextView arrow=text("  ⌄",16,false);arrow.setTextColor(MUTED);header.addView(arrow);list.addView(header);
                LinearLayout details=vertical();details.setVisibility(View.GONE);list.addView(details);header.setContentDescription(label+", подробнее");
                header.setOnClickListener(v->{boolean open=details.getVisibility()!=View.VISIBLE;if(open&&details.getChildCount()==0)dailyDetails479(details,d);details.setVisibility(open?View.VISIBLE:View.GONE);arrow.setText(open?"  ⌃":"  ⌄");});
            }
        }
        if(missing>0)content.addView(muted("Без сохранённой даты закрытия: "+missing+". В дневные отчёты не включены.",12));
        content.addView(muted("Только выполненные заказы по дате закрытия. Месячные итоги могут включать оплаченные отказы и другие расходы. Отчисления — начисления, не подтверждение перевода. Если начисление не найдено в реестре, доля команды не подменяется нулём.",12));
    }
    // Split the existing monthly net, including its original cost/refusal treatment.
    private void dailyOwnerMonth479(LinearLayout parent,long[] range,Totals42 totals){
        JSONObject rows=netLedger499().optJSONObject("rows");double team=0;
        for(int i=0;i<orders.length();i++){
            JSONObject o=orders.optJSONObject(i);if(o==null||deleted401(o)||!financeOrder173(o)||tfMaster(o).isEmpty()||!orderIncluded443(o,range))continue;
            JSONObject a=rows==null?null:rows.optJSONObject(tfOrder(o));
            double reward=a==null?0:a.optLong("reward")/100.0;
            team+=received(o)-o.optDouble("expense",0)-reward;
        }
        line452(parent);financeLine451(parent,"Личный доход / общие расходы",money(totals.profit()-team),DARK,null);
        financeLine451(parent,"Результат заказов команды",money(team),link456(),null);
    }
    private void dailyTeam479(LinearLayout parent,MagicDailyFinance.Day day){
        LinkedHashMap<String,MagicDailyFinance.Day> team=new LinkedHashMap<>();
        for(MagicDailyFinance.Entry e:day.entries){if(e.master.isEmpty())continue;MagicDailyFinance.Day item=team.get(e.master);if(item==null){item=new MagicDailyFinance.Day();team.put(e.master,item);}item.add(e,true);}
        if(team.isEmpty())return;
        LinearLayout body=vertical();body.setVisibility(View.GONE);financeLine451(parent,"Подробнее по мастерам",String.valueOf(team.size()),link456(),()->body.setVisibility(body.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE));parent.addView(body);
        Map<String,String> names=financeMasters173();for(Map.Entry<String,MagicDailyFinance.Day> e:team.entrySet()){MagicDailyFinance.Day d=e.getValue();financeLine451(body,names.getOrDefault(e.getKey(),"Мастер")+" · "+count452(d.entries.size()),dailyShareLabel479(d.share),link456(),null);}
    }
    private void dailyDetails479(LinearLayout p,MagicDailyFinance.Day d){
        line452(p);financeLine451(p,"Взято с клиентов",balanceLabel497(d.gross,"price"),DARK,null);financeLine451(p,"Расходы по заказам",balanceLabel497(d.cost,"cost"),RED,null);
        if(cloudOwner48){financeLine451(p,"Личные / без назначения",money(d.personal),DARK,null);dailyTeam479(p,d);}
        p.addView(muted(cloudOwner48?"Доход по заказам":"Отчисления по заказам",12));
        for(MagicDailyFinance.Entry e:d.entries){LinearLayout row=horizontal();row.setGravity(Gravity.CENTER_VERTICAL);row.setMinimumHeight(dp(44));LinearLayout left=vertical();left.addView(text("Заказ "+e.label,14,true));String sub=balanceRight497("price")&&balanceRight497("cost")&&Double.isFinite(e.gross)&&Double.isFinite(e.cost)?money(e.gross-e.cost):"";if(!e.rate.isEmpty())sub+=(sub.isEmpty()?"":" · ")+e.rate;if(!sub.isEmpty())left.addView(muted(sub,12));row.addView(left,new LinearLayout.LayoutParams(0,-2,1));TextView amount=text(cloudOwner48?balanceLabel497(e.earned,"reward"):dailyShareLabel479(e.share),14,true);amount.setTextColor(link456());row.addView(amount);p.addView(row);
            row.setOnClickListener(v->{if(!cloudAllowed48)return;int i=navOrderIndex466(e.id);if(i>=0)openOrder451(i);else toast("Заказ недоступен");});
        }
        if(!cloudOwner48&&dailyShareRight479()&&Double.isFinite(d.share))p.addView(secondary("Копировать отчисления",()->{if(cloudAllowed48&&dailyShareRight479())copyValue("Сумма отчислений",java.math.BigDecimal.valueOf(d.share).setScale(2,java.math.RoundingMode.HALF_UP).stripTrailingZeros().toPlainString());}));
    }
    private void finance(){
        if(expenseScreen42){if(detail443)details443();else expenses42();return;}
        financeRenderedDay479=java.time.LocalDate.now().toString();
        long[] r=financeRange173();financeMonthBar173(r);
        if(cloudOwner48){financeTabs173(new String[]{"Все","Выбор по мастеру"},tfScope,n->{if(n==0){tfScope=0;render();}else financeChooseMaster173();});if(tfScope!=0){LinearLayout c=card(content);c.addView(muted("Исполнитель",12));c.addView(secondary(financeMasters173().getOrDefault(financeMaster173,"Мастер")+"  ▾",()->financeChooseMaster173()));}}
        int unit=Calendar.DAY_OF_YEAR;TreeMap<Long,double[]> data=new TreeMap<>();Totals42 t=totals42(r,financeSection173==1?data:null,unit);
        int green=darkMode?0xff6dd99a:GREEN,red=darkMode?0xffff6961:RED;
        LinearLayout hero=card(content);pearl496(hero);hero.setPadding(dp(12),dp(12),dp(12),dp(12));hero.addView(center456("Чистый заработок",14,false));TextView profit=center456(balanceLabel497(t.profit(),"reward"),40,true);profit.setTextColor(t.profit()<0?red:green);profit.setMaxLines(2);profit.setAutoSizeTextTypeUniformWithConfiguration(16,40,1,android.util.TypedValue.COMPLEX_UNIT_SP);hero.addView(profit,new LinearLayout.LayoutParams(-1,dp(58)));hero.addView(center456(cloudOwner48&&tfScope!=0&&!financeMaster173.isEmpty()?"Прибыль владельца по заказам мастера":"За выбранный месяц",12,false));
        line452(hero);LinearLayout tiles=horizontal();hero.addView(tiles);
        dailyMetric479(tiles,"Взято с клиентов",balanceLabel497(t.revenue,"price"),DARK);
        dailyMetric479(tiles,"Средний чек",balanceLabel497(t.averageNet174(),"reward"),DARK);
        LinearLayout counts=card(content);financeLine451(counts,"Выполнено заказов",String.valueOf(t.completed),DARK,null);line452(counts);financeLine451(counts,"Расходы",balanceLabel497(t.costs(),"cost"),red,cloudOwner48?()->financeDetails173(r):null);
        if(!cloudOwner48&&balanceRight497("reward")&&balanceRight497("price")&&balanceRight497("cost")){double ownerShare=0;int included=0,unknown=0;for(int i=0;i<orders.length();i++){JSONObject o=orders.optJSONObject(i);if(!orderIncluded443(o,r)||!(completed458(o)||refused(o)))continue;double g=balanceValue497(o,"price"),c=balanceValue497(o,"cost"),w=balanceValue497(o,"reward");if(commissionPolicyVisible427(o)&&Double.isFinite(g)&&Double.isFinite(c)&&Double.isFinite(w)){ownerShare+=Math.max(0,g-c-w);included++;}else unknown++;}line452(counts);financeLine451(counts,unknown==0?"Отчисления владельцу":"Отчисления (доступные данные)",included==0&&unknown>0?"Нет данных":money(ownerShare),red,null);}
        if(cloudOwner48)dailyOwnerMonth479(counts,r,t);
        if(!cloudOwner48)dailyCommission479(content);
        boolean analytics=balanceRight497("price")&&balanceRight497("cost")&&Double.isFinite(t.revenue)&&Double.isFinite(t.costs());
        if(!cloudOwner48&&!analytics){dailyReports479(r);content.addView(secondary("ⓘ  Как считаются финансы",()->financeInfo42(t.undated)));return;}
        if(!cloudOwner48&&financeSection173==2)financeSection173=0;
        financeTabs173(cloudOwner48?new String[]{"Обзор","Аналитика","Расходы"}:new String[]{"Обзор","Аналитика"},financeSection173,n->{financeSection173=n;render();});
        if(financeSection173==0){dailyReports479(r);if(cloudOwner48&&balanceRight497("reward")&&analytics&&Double.isFinite(t.profit())){LinearLayout c=card(content);c.addView(text("Распределение средств",17,true));LinearLayout row=horizontal();row.setGravity(Gravity.CENTER_VERTICAL);double fraction=t.revenue>0?t.profit()/t.revenue:Double.NaN;row.addView(new FinanceRing173(fraction),new LinearLayout.LayoutParams(dp(100),dp(100)));LinearLayout labels=vertical();labels.setPadding(dp(12),0,0,0);financeLine451(labels,"Чистый заработок",money(t.profit()),green,null);financeLine451(labels,"Расходы",money(t.costs()),red,null);if(cloudOwner48&&t.teamRewards!=0)financeLine451(labels,"Вознаграждения",money(t.teamRewards),MUTED,null);row.addView(labels,new LinearLayout.LayoutParams(0,-2,1));c.addView(row);}}
        else if(financeSection173==1&&analytics){LinearLayout chart=card(content);chart.addView(text("Движение финансов",18,true));chart.addView(muted("Выручка и расходы · по дням",12));ArrayList<Long> keys=new ArrayList<>();Calendar c=financeCalendar173();while(c.getTimeInMillis()<r[1]){keys.add(c.getTimeInMillis());c.add(Calendar.DAY_OF_YEAR,1);}chart.addView(new FinanceChart42(keys,data,unit),new LinearLayout.LayoutParams(-1,dp(165)));chart.addView(muted("Синий — выручка    Красный — расходы",12));if(cloudOwner48){Calendar current=financeCalendar173(),today=Calendar.getInstance();boolean currentMonth=current.get(Calendar.YEAR)==today.get(Calendar.YEAR)&&current.get(Calendar.MONTH)==today.get(Calendar.MONTH);Calendar prev=(Calendar)current.clone();prev.add(Calendar.MONTH,-1);long prevStart=prev.getTimeInMillis();long[] rr=r.clone();Calendar prevEnd=(Calendar)prev.clone();prevEnd.add(Calendar.MONTH,1);if(currentMonth){int days=Math.min(today.get(Calendar.DAY_OF_MONTH),prev.getActualMaximum(Calendar.DAY_OF_MONTH));prev.add(Calendar.DAY_OF_MONTH,days);prevEnd=prev;Calendar end=(Calendar)current.clone();end.add(Calendar.DAY_OF_MONTH,days);rr[1]=end.getTimeInMillis();}Totals42 now=currentMonth?totals42(rr,null,unit):t,p=totals42(new long[]{prevStart,prevEnd.getTimeInMillis()},null,unit);LinearLayout compare=card(content);compare.addView(text("Сравнение периодов",17,true));compare.addView(muted(formatDate(new Date(prevStart),"dd.MM.yyyy")+" — "+formatDate(new Date(prevEnd.getTimeInMillis()-1),"dd.MM.yyyy")+(currentMonth?" · одинаковое число дней":""),12));compare42(compare,"Выручка",now.revenue,p.revenue);compare42(compare,"Расходы",now.costs(),p.costs());compare42(compare,"Прибыль",now.profit(),p.profit());}}
        else if(financeSection173==2&&cloudOwner48){LinearLayout c=card(content);c.addView(text("Расходы за месяц",17,true));financeLine451(c,"По заказам",money(t.orderCosts),red,()->financeDetails173(r));line452(c);financeLine451(c,"Дополнительные",money(t.extraCosts),red,financeExtra173()?()->financeExtraScreen173():null);if(!financeExtra173())c.addView(muted("Общие расходы учитываются у владельца",12));if(financeExtra173())content.addView(button("+ Добавить расход",()->editExpense(-1)));}
        content.addView(secondary("ⓘ  Как считаются финансы",()->financeInfo42(t.undated)));
    }
    private class Cost443 {
        final JSONObject item; final int index; final boolean order; final Date date; final double amount;
        Cost443(JSONObject j,int i,boolean o){item=j;index=i;order=o;date=o?effectiveDate441(j):parseDate(j.optString("date"));amount=j.optDouble(o?"expense":"amount",0);}
        long time(){return date==null?Long.MIN_VALUE:date.getTime();}
        String searchable(){String a=order?orderNumber(item)+" "+item.optString("address")+" "+item.optString("problem")+" "+item.optString("notes")+" "+item.optString("device")+" "+item.optString("calc37"):item.optString("category")+" "+item.optString("note");return a;}
    }
    private void details443(){
        long[] r=range443==null?periodRange():range443;
        Totals42 t=totals42(r,null,Calendar.DAY_OF_YEAR,homeDetail458);
        content.addView(secondary("‹  К финансам",()->onBackPressed()));
        LinearLayout summary=card(content);summary.addView(muted(r[0]==Long.MIN_VALUE?"Всё время":formatDate(new Date(r[0]),"dd.MM.yyyy")+" — "+formatDate(new Date(r[1]-1),"dd.MM.yyyy"),13));
        summary.addView(text("Всего расходов",16,true));TextView total=text(balanceLabel497(t.costs(),"cost"),28,true);total.setTextColor(RED);summary.addView(total);
        summary.addView(muted("По заказам: "+money(t.orderCosts),14));summary.addView(muted("Дополнительные: "+money(t.extraCosts),14));
        LinearLayout controls=card(content);String[] filters={"Все","По заказам","Дополнительные"};
        controls.addView(secondary(filters[filter443]+" ▾",()->dialog4().setTitle("Виды расходов").setItems(filters,(d,w)->{filter443=w;render();}).show()));
        String[] sorts={"Дата: новые сначала","Дата: старые сначала","Сумма: больше сначала","Сумма: меньше сначала"};
        controls.addView(secondary(sorts[sort443]+" ▾",()->dialog4().setTitle("Сортировка").setItems(sorts,(d,w)->{sort443=w;render();}).show()));
        EditText q=field(controls,"Поиск расходов",query443);q.setSingleLine(true);
        ArrayList<Cost443> all=new ArrayList<>();
        for(int i=0;i<orders.length();i++){JSONObject o=orders.optJSONObject(i);if(orderIncluded443(o,r)&&(homeDetail458||financeOrder173(o))&&(!homeDetail458||completed458(o))&&o.optDouble("expense",0)!=0)all.add(new Cost443(o,i,true));}
        for(int i=0;i<expenses.length();i++){JSONObject e=expenses.optJSONObject(i);if((homeDetail458||financeExtra173())&&extraIncluded443(e,r)&&e.optDouble("amount",0)!=0)all.add(new Cost443(e,i,false));}
        TextView filtered=muted("",13);controls.addView(filtered);
        Runnable fill=()->{ArrayList<Cost443> selected=new ArrayList<>();double sum=0;for(Cost443 x:all){if((filter443==1&&!x.order)||(filter443==2&&x.order)||!clientMatch44(x.searchable(),query443))continue;selected.add(x);sum+=x.amount;}
            filtered.setText("Показано: "+selected.size()+" · "+money(sum));
            Collections.sort(selected,(a,b)->sort443==0?Long.compare(b.time(),a.time()):sort443==1?Long.compare(a.time(),b.time()):sort443==2?Double.compare(b.amount,a.amount):Double.compare(a.amount,b.amount));
            ArrayList<java.util.function.Consumer<LinearLayout>> rows=new ArrayList<>();
            if(sort443<2){Map<String,Double> sums=new HashMap<>();for(Cost443 x:selected){String day=x.date==null?"Без даты":formatDate(x.date,"dd.MM.yyyy");sums.put(day,sums.getOrDefault(day,0.0)+x.amount);}String last="";for(Cost443 x:selected){String day=x.date==null?"Без даты":formatDate(x.date,"dd.MM.yyyy");if(!day.equals(last)){final String label=day+" · "+money(sums.get(day));rows.add(p->p.addView(muted(label,13)));last=day;}rows.add(p->costRow443(p,x));}}
            else for(Cost443 x:selected)rows.add(p->costRow443(p,x));
            rows41(content,rows,"За выбранный период расходов нет");};
        fill.run();q.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){query443=s.toString();debounce41(fill);}public void afterTextChanged(Editable e){}});
    }
    private void costRow443(LinearLayout parent,Cost443 x){
        if(!x.order){expenseRow42(parent,x.index);return;}
        JSONObject o=x.item;LinearLayout c=card(parent);LinearLayout row=horizontal(), labels=vertical();labels.addView(text(orderNumber(o)+" · "+o.optString("status"),14,true));labels.addView(muted(o.optString("address"),13));labels.addView(muted(o.optString("device")+" · "+o.optString("problem"),13));row.addView(labels,new LinearLayout.LayoutParams(0,-2,1));TextView amount=text(money(x.amount),16,true);amount.setTextColor(RED);row.addView(amount);c.addView(row);c.addView(muted(x.date==null?"Без даты":formatDate(x.date,"dd.MM.yyyy HH:mm"),12));
        JSONArray calc=o.optJSONArray("calc37");if(calc!=null&&calc.length()>0){double parts=0;for(int i=0;i<calc.length();i++){JSONObject j=calc.optJSONObject(i);if(j==null)continue;double cost=j.optDouble("cost",0);if(cost==0)continue;parts+=cost;String name=j.optString("name").trim();c.addView(muted((name.isEmpty()?"Позиция":name)+" · "+money(cost),13));}if(Math.abs(parts-x.amount)>0.005)c.addView(muted("Расшифровка: "+money(parts)+"; расхождение: "+money(x.amount-parts)+". Учтена сумма заказа.",12));}else c.addView(muted("Расходы по заказу",13));
        c.addView(secondary("Открыть заказ ›",()->openOrder451(x.index)));
    }
    private void compare42(LinearLayout p,String label,double now,double before){LinearLayout row=horizontal();LinearLayout l=vertical();l.addView(text(label,14,true));l.addView(muted(money(before)+" → "+money(now),12));row.addView(l,new LinearLayout.LayoutParams(0,-2,1));String delta=before==0?(now==0?"0%":"—"):String.format(new Locale("ru","RU"),"%+.1f%%",100*(now-before)/Math.abs(before));TextView v=text(delta,15,true);v.setTextColor(now==before?MUTED:((now>before)!=label.equals("Расходы")?GREEN:RED));row.addView(v);p.addView(row);}
    private class FinanceChart42 extends View{
        final ArrayList<Long> keys;final TreeMap<Long,double[]> data;final int unit;final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        FinanceChart42(ArrayList<Long> k,TreeMap<Long,double[]> d,int u){super(MainActivity.this);keys=k;data=d;unit=u;setContentDescription("График выручки и расходов по датам");}
        private String axis44(double v){return v>=1000000?String.format(new Locale("ru","RU"),"%.1f млн",v/1000000):v>=1000?String.format(new Locale("ru","RU"),"%.1f тыс.",v/1000):String.format(new Locale("ru","RU"),"%.0f",v);}
        protected void onDraw(Canvas c){super.onDraw(c);float left=dp(66),right=getWidth()-dp(8),top=dp(25),bottom=getHeight()-dp(28);if(right<=left||bottom<=top)return;if(keys.isEmpty()){p.setColor(MUTED);p.setTextSize(dp(13));p.setTextAlign(Paint.Align.CENTER);c.drawText("Нет данных за период",getWidth()/2f,getHeight()/2f,p);return;}int n=Math.min(12,keys.size());double[][] values=new double[n][2];double max=1;for(int i=0;i<keys.size();i++){double[] v=data.get(keys.get(i));if(v!=null){int j=i*n/keys.size();values[j][0]+=v[0];values[j][1]+=v[1];max=Math.max(max,Math.max(values[j][0],values[j][1]));}}double magnitude=Math.pow(10,Math.floor(Math.log10(max)));max=Math.ceil(max/magnitude*2)*magnitude/2;p.setTextSize(dp(10));p.setTextAlign(Paint.Align.RIGHT);for(int i=0;i<=4;i++){float y=bottom-(bottom-top)*i/4;p.setColor(darkMode?0xff40516b:0xffe3e9f2);c.drawLine(left,y,right,y,p);p.setColor(MUTED);c.drawText(axis44(max*i/4),left-dp(4),y+dp(3),p);}float step=(right-left)/n;for(int i=0;i<n;i++){float x=left+step*(i+.5f),w=step*.30f;for(int j=0;j<2;j++){p.setColor(j==0?BLUE:RED);float h=(float)(values[i][j]/max*(bottom-top));float bx=x+(j==0?-w-dp(1):dp(1));if(h>0)c.drawRoundRect(bx,bottom-h,bx+w,bottom,dp(2),dp(2),p);String amount=money(values[i][j]);p.setTextAlign(Paint.Align.CENTER);if(p.measureText(amount)+dp(4)<=step/2)c.drawText(amount,bx+w/2,bottom-h-dp(4),p);}if(i==0||i==n-1||i%Math.max(1,(n+2)/4)==0){p.setColor(MUTED);p.setTextAlign(Paint.Align.CENTER);int idx=(i*keys.size()+n-1)/n;String label=formatDate(new Date(keys.get(idx)),unit==Calendar.HOUR_OF_DAY?"HH:mm":unit==Calendar.YEAR?"yyyy":unit==Calendar.MONTH?"MM.yy":"dd.MM");if(p.measureText(label)<=step*Math.max(1,(n+2)/4))c.drawText(label,x,bottom+dp(16),p);}}}

    }
    private void expenses42(){
        content.addView(secondary("‹  К финансам",()->onBackPressed()));long[] base=financeRange173();long[] r={Math.max(base[0],expenseFrom42),Math.min(base[1],expenseTo42)};
        LinearLayout filters=card(content);filters.addView(muted("Период: "+financeMonthLabel173(),12));filters.addView(secondary(expenseCategory42+" ▾",()->{ArrayList<String> options=new ArrayList<>();options.add("Все категории");options.addAll(Arrays.asList(categories));for(int i=0;i<expenses.length();i++){JSONObject e=expenses.optJSONObject(i);if(e!=null&&!options.contains(e.optString("category")))options.add(e.optString("category"));}dialog4().setTitle("Категория").setItems(options.toArray(new String[0]),(d,w)->{expenseCategory42=options.get(w);render();}).show();}));filters.addView(secondary(expenseFrom42==Long.MIN_VALUE?"Фильтр по датам":formatDate(new Date(expenseFrom42),"dd.MM.yyyy")+" — "+formatDate(new Date(expenseTo42-1),"dd.MM.yyyy"),()->expenseDates42()));filters.addView(secondary("Сбросить фильтры",()->{expenseCategory42="Все категории";expenseFrom42=Long.MIN_VALUE;expenseTo42=Long.MAX_VALUE;render();}));
        ArrayList<Integer> ids=new ArrayList<>();HashMap<Integer,Long> dates=new HashMap<>();double sum=0;for(int i=0;i<expenses.length();i++){JSONObject e=expenses.optJSONObject(i);if(e==null)continue;Date d=parseDate(e.optString("date"));if(!matches42(d,r)||!expenseCategory42.equals("Все категории")&&!expenseCategory42.equals(e.optString("category")))continue;ids.add(i);dates.put(i,d==null?Long.MIN_VALUE:d.getTime());sum+=e.optDouble("amount",0);}ids.sort((a,b)->Long.compare(dates.get(b),dates.get(a)));
        LinearLayout total=card(content);total.addView(muted("Дополнительные расходы · "+ids.size(),13));TextView v=text(money(sum),26,true);v.setTextColor(RED);total.addView(v);content.addView(button("+ Добавить расход",()->editExpense(-1)));
        ArrayList<java.util.function.Consumer<LinearLayout>> rows=new ArrayList<>();String last="";for(int index:ids){JSONObject e=expenses.optJSONObject(index);String date=dates.get(index)==Long.MIN_VALUE?"Без даты":formatDate(new Date(dates.get(index)),"dd.MM.yyyy");if(!date.equals(last)){rows.add(p->p.addView(muted(date,13)));last=date;}rows.add(p->expenseRow42(p,index));}rows41(content,rows,"Расходов нет");
    }
    private void expenseRow42(LinearLayout parent,int index){JSONObject e=expenses.optJSONObject(index);if(e==null)return;LinearLayout c=card(parent),row=horizontal(),labels=vertical();String category=e.optString("category");String symbol=category.equals("Реклама Авито")?"↗":category.equals("Транспорт")?"⇄":category.equals("Материалы")?"▣":category.equals("Инструменты")?"⚒":category.equals("Связь")?"☎":"₽";TextView icon=text(symbol,21,true);icon.setGravity(Gravity.CENTER);icon.setTextColor(BLUE);icon.setBackground(shape(darkMode?0xff34445e:0xffeaf0ff,10));row.addView(icon,new LinearLayout.LayoutParams(dp(42),dp(42)));labels.setPadding(dp(10),0,dp(6),0);labels.addView(text(category,15,true));if(!e.optString("note").trim().isEmpty())labels.addView(muted(e.optString("note"),12));row.addView(labels,new LinearLayout.LayoutParams(0,-2,1));TextView amount=text("−"+money(e.optDouble("amount",0)),15,true);amount.setTextColor(RED);row.addView(amount);c.addView(row);c.setOnClickListener(v->editExpense(index));}
    private void expenseDates42(){LinearLayout f=vertical();f.setPadding(dp(16),0,dp(16),0);EditText a=field(f,"С",expenseFrom42==Long.MIN_VALUE?formatDate(new Date(),"dd.MM.yyyy"):formatDate(new Date(expenseFrom42),"dd.MM.yyyy"));EditText b=field(f,"По",expenseTo42==Long.MAX_VALUE?formatDate(new Date(),"dd.MM.yyyy"):formatDate(new Date(expenseTo42-1),"dd.MM.yyyy"));a.setFocusable(false);b.setFocusable(false);a.setOnClickListener(v->pickDate(a,false));b.setOnClickListener(v->pickDate(b,false));AlertDialog d=dialog4().setTitle("Даты расходов").setView(f).setNegativeButton("Отмена",null).setPositiveButton("Применить",null).create();d.show();d.getButton(-1).setOnClickListener(v->{Date x=parseDate(a.getText().toString()),y=parseDate(b.getText().toString());if(x==null||y==null||x.after(y)){toast("Проверь даты");return;}expenseFrom42=startOfDay(x.getTime());Calendar c=Calendar.getInstance();c.setTimeInMillis(startOfDay(y.getTime()));c.add(Calendar.DAY_OF_YEAR,1);expenseTo42=c.getTimeInMillis();d.dismiss();render();});}

    private void editExpense(int index) {
        if(!can48("financeView")){toast("Расходы недоступны для этой лицензии");return;}

        JSONObject old = index < 0 ?
            new JSONObject() : expenses.optJSONObject(index);

        if (old == null) return;

        LinearLayout form = vertical();

        form.setPadding(dp(18), dp(8), dp(18), dp(16));

        ScrollView scroll = new ScrollView(this);
        scroll.addView(form);

        Spinner category = spinner(form,
            "Категория", categories,
            old.optString("category"));

        EditText amount = field(form,
            "Сумма, ₽", old.optString("amount"));

        amount.setInputType(8194);

        EditText date = field(form,
            "Дата расхода",
            old.optString("date",
                formatDate(new Date(), "dd.MM.yyyy")));

        date.setFocusable(false);
        date.setOnClickListener(v -> pickDate(date, false));

        EditText note = field(form,
            "Комментарий", old.optString("note"));

        note.setMinLines(2);

        AlertDialog.Builder builder =
            dialog4()

                .setTitle(index < 0 ?
                    "Новый расход" : "Редактирование расхода")

                .setView(scroll)
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Сохранить", null);

        if (index >= 0) {

            builder.setNeutralButton(
                "Удалить", (d, w) ->

                    dialog4()

                        .setTitle("Удалить расход?")
                        .setNegativeButton("Отмена", null)

                        .setPositiveButton("Удалить", (a, b) -> {

                            expenses.remove(index);
                            save();
                            render();
                            toast("Расход удалён");

                        }).show());
        }

        AlertDialog dialog = builder.create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            .setOnClickListener(v -> {

                try {
                    double value = number(amount);

                    if (value <= 0) {
                        amount.setError(
                            "Укажи сумму больше нуля");

                        return;
                    }

                    if (parseDate(
                        date.getText().toString()) == null) {

                        toast("Выбери дату расхода");
                        return;
                    }

                    JSONObject e =
                        new JSONObject(old.toString());

                    e.put("category",
                        category.getSelectedItem().toString());

                    e.put("amount", value);
                    e.put("date", date.getText().toString());
                    e.put("note", note.getText().toString());

                    if (index < 0) {

                        e.put("id", UUID.randomUUID().toString());
                        expenses.put(e);

                    } else {

                        expenses.put(index, e);
                    }

                    save();
                    dialog.dismiss();
                    render();
                    toast("Расход сохранён");

                } catch (Exception e) {

                    amount.setError("Проверь сумму");
                }
            });
    }

    private void pair(
        String a, String av, String b, String bv) {

        LinearLayout r = horizontal();
        r.setGravity(Gravity.TOP);
        content.addView(r);

        tile(r, a, av);
        tile(r, b, bv);
    }

    private void tile(
        LinearLayout r, String label, String value) {

        LinearLayout c = vertical();

        c.setBackground(shape(surface, 14));
        c.setPadding(dp(10), dp(7), dp(10), dp(7));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(0, -2, 1);

        p.setMargins(dp(3), dp(5), dp(3), dp(5));

        r.addView(c, p);
        c.addView(muted(label, 13));

        TextView t = text(value, 21, true);
        if (label.equals("Все расходы")) t.setTextColor(RED);
        else if (label.equals("Выручка")) t.setTextColor(BLUE);

        t.setMaxLines(2);

        if (android.os.Build.VERSION.SDK_INT >= 26) {

            t.setAutoSizeTextTypeUniformWithConfiguration(
                12, 21, 1,
                android.util.TypedValue.COMPLEX_UNIT_SP);
        }

        c.addView(t);
        if(page.equals("Главная")&&label.equals("Активные"))c.setOnClickListener(v->openFilter35("Активные"));
        if(page.equals("Главная")&&label.equals("Выполнено"))c.setOnClickListener(v->openFilter35("Выполнен"));
    }

    // =====================================
    // НАСТРОЙКИ И РЕЗЕРВНОЕ КОПИРОВАНИЕ
    // =====================================

    private boolean homeVisible(int i) { return prefs().getBoolean("home26_"+i,true); }
    private void quickAction(LinearLayout row, String title, int kind, Runnable action) {
        int accent = darkMode ? 0xff9dbfff : 0xff28569a;
        LinearLayout item = vertical();
        item.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        item.setMinimumHeight(dp(48));
        item.setPadding(dp(1), dp(2), dp(1), dp(2));
        android.widget.FrameLayout iconBox = new android.widget.FrameLayout(this);
        iconBox.setBackground(shape(darkMode ? 0xff293e60 : 0xffe5ecfa, 10));
        iconBox.addView(new NavIcon(kind, accent), new android.widget.FrameLayout.LayoutParams(dp(24), dp(24), Gravity.CENTER));
        item.addView(iconBox, new LinearLayout.LayoutParams(dp(42), dp(42)));
        TextView t = text(title, 11, false);
        t.setTextColor(accent);
        t.setGravity(Gravity.CENTER);
        t.setMaxLines(2);
        if(getResources().getConfiguration().fontScale<=1.05f){t.setMaxLines(1);t.setAutoSizeTextTypeUniformWithConfiguration(8,11,1,android.util.TypedValue.COMPLEX_UNIT_SP);}
        t.setBreakStrategy(android.text.Layout.BREAK_STRATEGY_SIMPLE);
        t.setPadding(0, dp(3), 0, 0);
        item.addView(t, new LinearLayout.LayoutParams(-1, -2));
        item.setContentDescription(title);
        item.setFocusable(true);
        row.addView(item, new LinearLayout.LayoutParams(0, -2, 1));
        item.setOnClickListener(v -> action.run());
    }
    private JSONObject duplicateDraft;
    private void duplicateOrder(int index) {
        if(!can48("ordersCreate")){toast("Создание заказов пока доступно владельцу");return;}
        JSONObject original=orders.optJSONObject(index); if(original==null)return;
        try {
            duplicateDraft=new JSONObject(original.toString());
            duplicateDraft.remove("id"); duplicateDraft.remove("createdAt"); duplicateDraft.remove("updatedAt"); duplicateDraft.remove("completedAt"); duplicateDraft.remove("refusalReason"); duplicateDraft.remove("refusalComment"); duplicateDraft.remove("refusalPaid");
            duplicateDraft.put("date",formatDate(new Date(),"dd.MM.yyyy HH:mm"));
            duplicateDraft.put("status","Новый"); duplicateDraft.put("expense",0); duplicateDraft.put("warranty", ""); duplicateDraft.remove("scheduledDate"); duplicateDraft.remove("warrantyTerm37");duplicateDraft.remove("warrantyUnit37");duplicateDraft.remove("warrantyParent37");duplicateDraft.remove("calc37");
            editOrder(-1);
        } catch(Exception e) { duplicateDraft=null; toast("Не удалось создать копию"); }
    }
    private void autoBackup() {
        if (!cloudOwner48 || blocked36 || !prefs().getBoolean("auto26",true)) return;
        String day=formatDate(new Date(),"yyyy-MM-dd");
        if(day.equals(prefs().getString("backupDay26",""))) return;
        try {
            JSONObject b=snapshot36();
            File dir=backupDir48(); if(!dir.exists()&&!dir.mkdirs())throw new IOException();
            android.util.AtomicFile file=new android.util.AtomicFile(new File(dir,"MasterPRO_"+day+".json"));
            space36(b.toString().length()*4L); FileOutputStream out=file.startWrite(); try {out.write(b.toString(2).getBytes("UTF-8")); file.finishWrite(out);} catch(Exception e){file.failWrite(out);throw e;}
            prefs().edit().putString("backupDay26",day).remove("backupError36").apply();
            File[] files=dir.listFiles((d,n)->n.startsWith("MasterPRO_")&&n.endsWith(".json")); if(files!=null){Arrays.sort(files); for(int i=0;i<files.length-7;i++)files[i].delete();}
        } catch(Exception e){log36("autoBackup",e);prefs().edit().putBoolean("backupError36",true).apply();toast("Ошибка автоматической копии");}
    }
    
    private File dailyExport;
    private String settings39 = "";
    private void openSettings39(String name) { if(name.equals(settings39))return;
        if(name.equals("Резервное копирование")&&!can48("backupExport")&&!can48("backupImport")){toast("Резервное копирование запрещено лицензией");return;}
        if(name.equals("Корзина")&&!can48("ordersDelete")){toast("Корзина закрыта владельцем");return;}
        if(name.equals("Корзина"))trashClientTab4172=false;
        if(name.equals("Управление доступом")&&!cloudOwner48){toast("Доступно только владельцу");return;}
        push466();settings39=name;render(); }
    private long lastBackup44(){long latest=0;File[] files=backupDir48().listFiles((d,n)->n.endsWith(".json"));if(files!=null)for(File f:files)if(f.isFile()&&f.length()>0)latest=Math.max(latest,f.lastModified());String uri=prefs().getString("manualBackupUri44","");if(!uri.isEmpty())try(android.database.Cursor c=getContentResolver().query(Uri.parse(uri),new String[]{android.provider.OpenableColumns.SIZE},null,null,null)){if(c!=null&&c.moveToFirst()&&(c.isNull(0)||c.getLong(0)>0))latest=Math.max(latest,prefs().getLong("manualBackupTime44",0));}catch(Exception ignored){}return latest;}
    private void settingsRow39(LinearLayout group, int kind, String name, String description) {
        if(group.getChildCount()>0){ View line=new View(this); line.setBackgroundColor(darkMode?0xff394353:0xffe4e9f0); group.addView(line,new LinearLayout.LayoutParams(-1,dp(1))); }
        LinearLayout row=horizontal(); row.setPadding(0,dp(10),0,dp(10)); row.setMinimumHeight(dp(48));
        android.util.TypedValue ripple=new android.util.TypedValue(); if(getTheme().resolveAttribute(android.R.attr.selectableItemBackground,ripple,true)) row.setBackgroundResource(ripple.resourceId);
        View icon=new SettingsIcon39(kind);icon.setBackground(shape(darkMode?0xff293e60:kind==3?0xfffff2dc:kind==4?0xffe7f3eb:0xffe5ecfa,8)); row.addView(icon,new LinearLayout.LayoutParams(dp(30),dp(30)));
        LinearLayout labels=vertical(); labels.setPadding(dp(12),0,dp(8),0); labels.addView(text(name,16,true)); if(name.equals("Резервное копирование")){long last=lastBackup44();long age=System.currentTimeMillis()-last;TextView status=text(last==0?"Резервная копия отсутствует":formatDate(new Date(last),"dd.MM.yyyy HH:mm"),13,true);status.setTextColor(last==0||age>=7*86400000L?attentionColor44(7):age>=86400000L?attentionColor44(3):GREEN);labels.addView(status);if(last>0)labels.addView(muted("Последняя успешная копия",12));}else if(name.equals("Корзина")||name.equals("Оформление")) labels.addView(muted(description,12)); row.addView(labels,new LinearLayout.LayoutParams(0,-2,1));
        TextView arrow=muted("›",26); row.addView(arrow); row.setContentDescription(name+". "+description); row.setFocusable(true); row.setOnClickListener(v->openSettings39(name)); group.addView(row);
    }
    private LinearLayout settingsGroup39(String name){ TextView label=muted(name,13); label.setPadding(dp(4),dp(10),0,dp(3)); content.addView(label); return card(content); }
    // Profile photos are stored separately from permissions and order data.
    private String ownAvatarKey187(){return cloudOwner48?"@owner":uid48;}
    private boolean avatarAccess187(String account){return cloudAllowed48&&localReady48&&!blocked36&&db48!=null&&!isDestroyed()&&!account.isEmpty()&&account.equals(uid48)&&(cloudOwner48||elapsed493()<leaseDeadline493);}
    private boolean avatarEdit187(String account,String key){return avatarAccess187(account)&&key!=null&&!key.isEmpty()&&(cloudOwner48||key.equals(uid48)&&!"@owner".equals(key));}
    private final Map<String,AvatarWatch187> avatarWatches187=new HashMap<>();
    private final android.util.LruCache<String,Bitmap> avatarCache195=new android.util.LruCache<String,Bitmap>(4*1024*1024){
        @Override protected int sizeOf(String key,Bitmap value){return value.getAllocationByteCount();}
    };
    private final Map<String,Long> avatarCacheAt195=new HashMap<>();
    private String avatarCacheKey195(String account,String key){return account+":"+key;}
    private Bitmap avatarCached195(String account,String key){
        if(!avatarAccess187(account)||key==null||key.isEmpty())return null;
        String id=avatarCacheKey195(account,key);Long at=avatarCacheAt195.get(id);
        if(at==null||android.os.SystemClock.elapsedRealtime()-at>30000L){avatarCache195.remove(id);avatarCacheAt195.remove(id);return null;}
        return avatarCache195.get(id);
    }
    private void rememberAvatar195(String account,String key,Bitmap photo){
        if(!avatarAccess187(account))return;String id=avatarCacheKey195(account,key);
        if(photo==null){avatarCache195.remove(id);avatarCacheAt195.remove(id);return;}
        avatarCache195.put(id,photo);avatarCacheAt195.put(id,android.os.SystemClock.elapsedRealtime());
        avatarCacheAt195.keySet().retainAll(avatarCache195.snapshot().keySet());
    }
    private String avatarPickAccount187="",avatarPickKey187="";
    private boolean avatarBusy187;
    private int avatarEpoch187;
    private final class AvatarWatch187 {
        final Set<AvatarImage187> views=new HashSet<>();ListenerRegistration listener;Bitmap photo;Blob decoded480;
    }
    private final class AvatarImage187 extends ImageView {
        final String key,account;
        AvatarImage187(String k){super(MainActivity.this);key=k;account=uid48;setScaleType(ScaleType.CENTER_CROP);setBackground(shape(Color.TRANSPARENT,100));setOutlineProvider(new ViewOutlineProvider(){@Override public void getOutline(View v,Outline o){o.setOval(0,0,v.getWidth(),v.getHeight());}});setClipToOutline(true);setVisibility(INVISIBLE);setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);}
        void photo(Bitmap b){setImageBitmap(b);setVisibility(b==null?INVISIBLE:VISIBLE);}
        @Override protected void onAttachedToWindow(){super.onAttachedToWindow();if(!avatarAccess187(account)||key==null||key.isEmpty())return;AvatarWatch187 w=avatarWatches187.get(key);if(w==null){w=new AvatarWatch187();w.photo=avatarCached195(account,key);avatarWatches187.put(key,w);final AvatarWatch187 entry=w;w.listener=db48.collection("profileAvatars187").document(key).addSnapshotListener((doc,error)->{if(avatarWatches187.get(key)!=entry||!avatarAccess187(account))return;if(error!=null||doc==null){entry.photo=null;entry.decoded480=null;}else{try{Blob data=doc.exists()?doc.getBlob("jpeg"):null;if(!Objects.equals(data,entry.decoded480)||data!=null&&entry.photo==null){entry.photo=MagicAvatar187.decode(data==null?null:data.toBytes());entry.decoded480=data;}else if(data==null)entry.photo=null;}catch(RuntimeException ex){entry.photo=null;entry.decoded480=null;}}rememberAvatar195(account,key,entry.photo);for(AvatarImage187 v:new ArrayList<>(entry.views))v.photo(entry.photo);});}w.views.add(this);photo(w.photo);}
        @Override protected void onDetachedFromWindow(){AvatarWatch187 w=avatarWatches187.get(key);if(w!=null&&w.views.remove(this)&&w.views.isEmpty()){final AvatarWatch187 idle=w;cloudHandler48.postDelayed(()->{if(avatarWatches187.get(key)==idle&&idle.views.isEmpty()){if(idle.listener!=null)idle.listener.remove();avatarWatches187.remove(key);}},1000L);}photo(null);super.onDetachedFromWindow();}
    }
    private void stopAvatars187(){avatarEpoch187++;for(AvatarWatch187 w:avatarWatches187.values()){if(w.listener!=null)w.listener.remove();for(AvatarImage187 v:w.views)v.photo(null);}avatarWatches187.clear();avatarCache195.evictAll();avatarCacheAt195.clear();avatarPickAccount187="";avatarPickKey187="";avatarBusy187=false;}
    private void avatarMenu187(String key){if(!avatarEdit187(uid48,key)||avatarBusy187)return;final String account=uid48;dialog4().setTitle("Аватар профиля").setItems(new String[]{"Выбрать фотографию","Удалить аватар"},(d,i)->{if(!avatarEdit187(account,key)||avatarBusy187)return;if(i==0){avatarPickAccount187=account;avatarPickKey187=key;Intent pick=new Intent(Intent.ACTION_OPEN_DOCUMENT);pick.addCategory(Intent.CATEGORY_OPENABLE);pick.setType("image/*");try{startActivityForResult(pick,84187);}catch(Exception ex){avatarPickAccount187="";avatarPickKey187="";toast("Не удалось открыть галерею");}}else dialog4().setTitle("Удалить аватар?").setNegativeButton("Отмена",null).setPositiveButton("Удалить",(x,y)->writeAvatar187(account,key,null)).show();}).show();}
    private void avatarResult187(int result,Intent data){String account=avatarPickAccount187,key=avatarPickKey187;avatarPickAccount187="";avatarPickKey187="";if(result!=RESULT_OK||data==null||data.getData()==null||!avatarEdit187(account,key)||avatarBusy187)return;Uri uri=data.getData();final int epoch=avatarEpoch187;avatarBusy187=true;new Thread(()->{try{byte[] jpeg=MagicAvatar187.prepare(getContentResolver(),uri);runOnUiThread(()->{if(epoch!=avatarEpoch187||!avatarEdit187(account,key))return;avatarBusy187=false;writeAvatar187(account,key,jpeg);});}catch(Exception ex){runOnUiThread(()->{if(epoch==avatarEpoch187&&avatarAccess187(account)){avatarBusy187=false;toast("Не удалось обработать фотографию");}});}},"mp-avatar187").start();}
    private void writeAvatar187(String account,String key,byte[] jpeg){if(!avatarEdit187(account,key)||avatarBusy187)return;avatarBusy187=true;final int epoch=avatarEpoch187;DocumentReference ref=db48.collection("profileAvatars187").document(key);db48.runTransaction(tx->{tx.get(ref);if(jpeg==null)tx.delete(ref);else{Map<String,Object> fields=new HashMap<>();fields.put("jpeg",Blob.fromBytes(jpeg));fields.put("at",FieldValue.serverTimestamp());tx.set(ref,fields);}return null;}).addOnCompleteListener(t->{if(epoch!=avatarEpoch187||!avatarAccess187(account))return;avatarBusy187=false;toast(t.isSuccessful()?(jpeg==null?"Аватар удалён":"Аватар сохранён"):"Не удалось сохранить аватар. Проверьте сеть и правила Firebase.");});}

    private void accountSettings48(){
        LinearLayout photo=card(content);photo.setGravity(Gravity.CENTER);photo.addView(avatar496(80,ownAvatarKey187()),new LinearLayout.LayoutParams(dp(80),dp(80)));photo.addView(center456("Фото профиля",16,true));photo.addView(secondary("Изменить аватар",()->avatarMenu187(ownAvatarKey187())));
        LinearLayout c=card(content);c.addView(text("Google-аккаунт",19,true));
        c.addView(muted(signedUser48==null?"Не подключён":signedUser48.getEmail(),15));
        c.addView(text(cloudOwner48?"Владелец · полный доступ":"Мастер · лицензия",16,true));
        if(!cloudOwner48&&cloudExpiry48<Long.MAX_VALUE)c.addView(muted("Лицензия до "+formatDate(new Date(cloudExpiry48),"dd.MM.yyyy HH:mm"),14));
        c.addView(muted("UID: "+uid48,12));c.addView(secondary("Копировать UID",()->copyUid48()));
        c.addView(button("Выйти из аккаунта",()->dialog4().setTitle("Выход из Мастер PRO")
            .setMessage("Локальные данные сохранятся, но рабочий экран закроется до следующего входа.")
            .setNegativeButton("Отмена",null).setPositiveButton("Выйти",(d,w)->logout48()).show()));
    }
    private final Map<String,Boolean> defaults48(){
        HashMap<String,Boolean> p=new HashMap<>();
        for(String key:RIGHTS48)p.put(key,key.equals("ordersEdit")||key.equals("clientsView")||key.startsWith("edit"));
        return p;
    }
    private String newKey48(){
        byte[] random=new byte[16];new SecureRandom().nextBytes(random);
        StringBuilder raw=new StringBuilder("MP");for(byte b:random)raw.append(String.format(Locale.US,"%02X",b&255));
        StringBuilder formatted=new StringBuilder("MP");for(int i=2;i<raw.length();i+=4)formatted.append('-').append(raw.substring(i,i+4));
        return formatted.toString();
    }
    private void createLicense48(){
        if(!cloudOwner48)return;
        EditText days=new EditText(this);days.setSingleLine(true);days.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);days.setText("30");days.setHint("Количество дней");
        LinearLayout wrapper=vertical();wrapper.setPadding(dp(18),0,dp(18),0);wrapper.addView(days);
        dialog4().setTitle("Новая лицензия мастера").setMessage("Укажи срок лицензии в днях (1–3650). Ключ показывается только после создания.")
            .setView(wrapper).setNegativeButton("Отмена",null).setPositiveButton("Создать",(d,w)->{
                try{int count=Integer.parseInt(days.getText().toString().trim());if(count<1||count>3650)throw new NumberFormatException();
                    String code=newKey48(),hash=sha48(code.replace("-",""));
                    Map<String,Object> fields=new HashMap<>();fields.put("status","active");fields.put("boundUid",null);
                    fields.put("createdAt",FieldValue.serverTimestamp());fields.put("redeemedAt",null);
                    fields.put("createdBy",uid48);fields.put("expiresAt",new Timestamp(new Date(System.currentTimeMillis()+TimeUnit.DAYS.toMillis(count))));
                    fields.put("permissions",defaults48());
                    db48.collection("licenses").document(hash).set(fields).addOnCompleteListener(t->{
                        if(!t.isSuccessful()){toast("Не удалось создать лицензию");return;}
                        TextView codeText=text(code,17,true);codeText.setTextIsSelectable(true);codeText.setPadding(dp(14),dp(14),dp(14),dp(14));
                        dialog4().setTitle("Лицензия создана").setMessage("Скопируй ключ сейчас. В облаке хранится только его хеш; повторно посмотреть этот ключ нельзя.")
                            .setView(codeText).setNegativeButton("Закрыть",(a,b)->render())
                            .setPositiveButton("Скопировать",(a,b)->{((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Лицензия Мастер PRO",code));toast("Ключ скопирован");render();}).show();
                    });
                }catch(NumberFormatException e){toast("Укажи срок от 1 до 3650 дней");}
            }).show();
    }
    // 4.31.2: stable executor UID, no Firebase Auth account and no license until provisioning.
    private boolean virtual4312(DocumentSnapshot u){return u!=null&&MagicVirtualMaster4312.isVirtual(u.getId(),Boolean.TRUE.equals(u.getBoolean("virtual4312")));}
    private boolean assignable4312(DocumentSnapshot u,DocumentSnapshot l){return u!=null&&MagicVirtualMaster4312.assignable("master".equals(u.getString("role")),"active".equals(u.getString("status")),virtual4312(u),active495(u,l));}
    private boolean pushMaster4312(com.google.firebase.firestore.Transaction tx,String id)throws FirebaseFirestoreException{
        if(!MagicVirtualMaster4312.reserved(id))return true;
        DocumentSnapshot target=tx.get(db48.collection("users").document(id));
        return target.exists()&&!virtual4312(target)&&"active".equals(target.getString("status"));
    }
    private boolean virtualBusy4312;
    // 4.31.3: one branded, scrollable master editor instead of two system alerts.
    private void addMaster4312(){
        if(!cloudOwner48||!cloudAllowed48||virtualBusy4312)return;
        final String account=uid48,route=settings39;
        final Dialog dlg=new HapticDialog4231(this,darkMode?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout shell=vertical();shell.setBackgroundColor(BG);shell.setFocusableInTouchMode(true);
        LinearLayout header=horizontal();header.setGravity(Gravity.CENTER_VERTICAL);header.setPadding(dp(8),dp(6),dp(12),dp(6));
        Button cancel=action453("‹ Назад",()->{if(!virtualBusy4312)dlg.dismiss();});cancel.setTextColor(link456());header.addView(cancel,new LinearLayout.LayoutParams(-2,dp(48)));
        TextView title=text("Добавить мастера",20,true);title.setGravity(Gravity.CENTER_VERTICAL);header.addView(title,new LinearLayout.LayoutParams(0,-2,1));shell.addView(header);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setClipToPadding(false);scroll.setVerticalScrollBarEnabled(false);
        LinearLayout body=vertical();body.setPadding(dp(12),dp(4),dp(12),dp(12));scroll.addView(body,new ScrollView.LayoutParams(-1,-2));shell.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        body.addView(muted("Тип профиля",13));
        LinearLayout types=horizontal();types.setGravity(Gravity.TOP);body.addView(types,new LinearLayout.LayoutParams(-1,-2));
        LinearLayout ordinary=masterTypeCard4313(false),virtual=masterTypeCard4313(true);
        LinearLayout.LayoutParams left=new LinearLayout.LayoutParams(0,-1,1);left.rightMargin=dp(4);types.addView(ordinary,left);
        LinearLayout.LayoutParams right=new LinearLayout.LayoutParams(0,-1,1);right.leftMargin=dp(4);types.addView(virtual,right);
        LinearLayout explanation=card(body);TextView hint=muted("Выбери тип профиля мастера.",14);explanation.addView(hint);
        LinearLayout form=section455(body,"Данные мастера",0);line454(form);
        EditText name=masterField4313(form,"Имя мастера *","Указать имя",android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        EditText phone=masterField4313(form,"Телефон · необязательно","+7",android.text.InputType.TYPE_CLASS_PHONE);
        EditText spec=masterField4313(form,"Специализация · необязательно","Например, ремонт ПК",android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        form.setVisibility(View.GONE);
        LinearLayout footer=vertical();footer.setBackgroundColor(surface);footer.setPadding(dp(12),dp(4),dp(12),dp(8));shell.addView(footer);
        final int[] choice={-1};
        Button submit=button("Продолжить",()->{});submit.setEnabled(false);submit.setAlpha(.55f);footer.addView(submit,new LinearLayout.LayoutParams(-1,dp(48)));
        final View[] controls={cancel,ordinary,virtual,name,phone,spec};
        java.util.function.IntConsumer select=which->{
            if(!adminAlive495(account)||!route.equals(settings39)||virtualBusy4312)return;
            choice[0]=which;masterTypeSelected4313(ordinary,which==0);masterTypeSelected4313(virtual,which==1);
            form.setVisibility(which==1?View.VISIBLE:View.GONE);
            hint.setText(which==1?"Без регистрации и лицензии. Заказы и финансы ведёшь ты. Комиссию можно настроить в профиле.":"Мастер работает в приложении. На следующем шаге создаётся лицензия.");
            submit.setText(which==1?"Создать мастера":"Продолжить");submit.setEnabled(true);submit.setAlpha(1f);
            if(which==0){View focus=dlg.getCurrentFocus();if(focus instanceof EditText){((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(focus.getWindowToken(),0);focus.clearFocus();}shell.requestFocus();}
        };
        ordinary.setOnClickListener(v->select.accept(0));virtual.setOnClickListener(v->select.accept(1));
        submit.setOnClickListener(v->{
            if(!adminAlive495(account)||!route.equals(settings39)||virtualBusy4312||choice[0]<0)return;
            if(choice[0]==0){dlg.dismiss();createLicense48();return;}
            if(!hasInternet48()){toast("Для создания мастера нужен интернет");return;}
            String n=name.getText().toString().trim(),ph=phone.getText().toString().trim(),sp=spec.getText().toString().trim();
            if(!MagicVirtualMaster4312.validName(n)){name.setError("Укажи имя (1–120 символов)");return;}
            if(ph.length()>120||sp.length()>2000){toast("Слишком длинное поле");return;}
            final String id=MagicVirtualMaster4312.newId();final DocumentReference ref=db48.collection("users").document(id);
            Map<String,Object> fields=new HashMap<>();fields.put("role","master");fields.put("status","active");fields.put("virtual4312",true);fields.put("displayName495",n);fields.put("phone495",ph);fields.put("specialty495",sp);fields.put("createdAt",FieldValue.serverTimestamp());
            virtualBusy4312=true;setMasterFormBusy4313(dlg,controls,submit,true);
            db48.runTransaction(tx->{if(tx.get(ref).exists())throw new IllegalStateException("UID collision");tx.set(ref,fields);return null;}).addOnCompleteListener(t->{
                virtualBusy4312=false;if(!adminAlive495(account)||!route.equals(settings39)){if(dlg.isShowing())dlg.dismiss();return;}
                if(!t.isSuccessful()){setMasterFormBusy4313(dlg,controls,submit,false);toast("Не удалось создать профиль. Проверьте интернет и Firebase Rules.");return;}
                dlg.dismiss();toast("Виртуальный мастер создан. Настрой процент в профиле.");teamOpen496("master",id);
            });
        });
        dlg.setContentView(shell);dlg.setCanceledOnTouchOutside(false);shell.requestFocus();dlg.show();
        Window w=dlg.getWindow();if(w!=null){w.setBackgroundDrawableResource(android.R.color.transparent);w.setLayout(-1,-1);w.setStatusBarColor(BG);w.setNavigationBarColor(surface);w.getDecorView().setSystemUiVisibility(darkMode?0:View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN|WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);}
    }
    private LinearLayout masterTypeCard4313(boolean virtual){
        LinearLayout tile=vertical();tile.setGravity(Gravity.CENTER_HORIZONTAL);tile.setPadding(dp(8),dp(12),dp(8),dp(12));tile.setMinimumHeight(dp(118));tile.setFocusable(true);tile.setClickable(true);feedback47(tile);
        FrameLayout icon=new FrameLayout(this);icon.setBackground(shape(studioSecondary423(),MagicDesign.INPUT_RADIUS));
        View glyph=virtual?new NavIcon(2,BLUE):new MasterIcon424(6,BLUE);glyph.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);icon.addView(glyph,new FrameLayout.LayoutParams(dp(24),dp(24),Gravity.CENTER));tile.addView(icon,new LinearLayout.LayoutParams(dp(42),dp(42)));
        TextView label=text(virtual?"Виртуальный":"Обычный",15,true);label.setGravity(Gravity.CENTER);label.setPadding(0,dp(6),0,dp(2));tile.addView(label,new LinearLayout.LayoutParams(-1,-2));
        TextView description=muted(virtual?"Без приложения":"С приложением",12);description.setGravity(Gravity.CENTER);tile.addView(description,new LinearLayout.LayoutParams(-1,-2));
        tile.setContentDescription(virtual?"Виртуальный мастер, без приложения":"Обычный мастер, с приложением");masterTypeSelected4313(tile,false);return tile;
    }
    private void masterTypeSelected4313(LinearLayout tile,boolean selected){
        GradientDrawable bg=shape(selected?studioSecondary423():surface,MagicDesign.CARD_RADIUS);bg.setStroke(dp(selected?2:1),selected?BLUE:MagicDesign.border(darkMode));tile.setBackground(bg);tile.setSelected(selected);((TextView)tile.getChildAt(1)).setTextColor(selected?BLUE:DARK);
    }
    private EditText masterField4313(LinearLayout form,String label,String hint,int type){
        TextView caption=muted(label,13);caption.setPadding(0,dp(6),0,dp(3));form.addView(caption,new LinearLayout.LayoutParams(-1,-2));
        EditText e=new EditText(this);e.setSingleLine(true);e.setInputType(type);e.setTextSize(studioText423(16));e.setTypeface(Typeface.create("sans-serif",Typeface.NORMAL));styleInput(e);e.setBackground(shape(MagicDesign.input(darkMode),MagicDesign.INPUT_RADIUS));e.setHint(hint);e.setContentDescription(label);e.setMinHeight(dp(48));form.addView(e,new LinearLayout.LayoutParams(-1,-2));return e;
    }
    private void setMasterFormBusy4313(Dialog dlg,View[] controls,Button submit,boolean busy){
        dlg.setCancelable(!busy);for(View v:controls)v.setEnabled(!busy);submit.setEnabled(!busy);submit.setAlpha(busy?.55f:1f);submit.setText(busy?"Создаём профиль…":"Создать мастера");
    }
    private void linkVirtual4312(DocumentSnapshot u){
        if(!cloudOwner48||!cloudAllowed48||!virtual4312(u)||archived4241(u))return;
        final String id=u.getId();TextView uid=text(id,14,true);uid.setTextIsSelectable(true);uid.setPadding(dp(16),dp(8),dp(16),dp(8));
        dialog4().setTitle("Подключение аккаунта").setMessage("UID сохраняется. Для подключения нового Google-аккаунта администратор использует tools/link_virtual4312.mjs по инструкции релиза. Не создавай отдельный профиль и не выдавай ключ до привязки.").setView(uid).setNegativeButton("Закрыть",null).setPositiveButton("Копировать UID",(d,w)->{((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("UID мастера",id));toast("UID скопирован");}).show();
    }
    private String shortUid48(String value){return value==null||value.isEmpty()?"Не активирована":value.length()>14?value.substring(0,14)+"…":value;}
    // 4.9.5: management UI uses existing users, licenses and server lease receipts.
    private String workerFilter495="*", teamFilter495="Все", teamSearch495="", teamSort495="Имя";
    private final Map<String,DocumentSnapshot> profiles495=new HashMap<>();
    private boolean right495(String k){return can48("ordersEdit")&&Boolean.TRUE.equals(cloudRights48.get(k));}
    private boolean allowedFields495(Map<String,Boolean> rights,String a,String b,String c,String x,String y,String z){return (a.equals(x)||Boolean.TRUE.equals(rights.get("editStatus495")))&&(b.equals(y)||Boolean.TRUE.equals(rights.get("editProblem495")))&&(c.equals(z)||Boolean.TRUE.equals(rights.get("editNotes495")));}
    private String masterName495(DocumentSnapshot u){String n=u.getString("displayName495");if(n==null||n.trim().isEmpty())n=u.getString("email");return n==null||n.trim().isEmpty()?shortUid48(u.getId()):n;}
    private String assignedLabel495(JSONObject o){String id=o.optString("assignedUid493");if(id.isEmpty())return "Не назначен";if(id.equals(uid48))return "Я сам";DocumentSnapshot u=profiles495.get(id);return u==null?o.optString("assignedName493",shortUid48(id)):masterName495(u);}
    private boolean matchWorker495(JSONObject o){return !cloudOwner48||"*".equals(workerFilter495)||workerFilter495.equals(o.optString("assignedUid493"));}
    
    private String filterName495(){if("*".equals(workerFilter495))return "Все";if(workerFilter495.isEmpty())return "Не назначены";if(uid48.equals(workerFilter495))return "Я сам";DocumentSnapshot u=profiles495.get(workerFilter495);if(u!=null)return masterName495(u);for(int i=0;i<orders.length();i++){JSONObject o=orders.optJSONObject(i);if(o!=null&&workerFilter495.equals(o.optString("assignedUid493")))return assignedLabel495(o);}return shortUid48(workerFilter495);}
    private void chooseFilter495(){LinkedHashMap<String,String> m=new LinkedHashMap<>();m.put("*","Все исполнители");m.put(uid48,"Я сам");m.put("","Не назначены");for(DocumentSnapshot u:profiles495.values())m.put(u.getId(),masterName495(u));for(int i=0;i<orders.length();i++){JSONObject o=orders.optJSONObject(i);if(o!=null&&!o.optString("assignedUid493").isEmpty()&&!m.containsKey(o.optString("assignedUid493")))m.put(o.optString("assignedUid493"),assignedLabel495(o));}ArrayList<String> ids=new ArrayList<>(m.keySet());dialog4().setTitle("Исполнитель").setItems(m.values().toArray(new String[0]),(d,w)->{workerFilter495=ids.get(w);selected401.clear();orderScroll=0;invalidate473();render();}).show();}
    // active, completed, all currently assigned (excluding trash)
    private int[] stats495(String uid){int[] a=new int[3];for(int i=0;i<orders.length();i++){JSONObject o=orders.optJSONObject(i);if(o==null||deleted401(o)||!uid.equals(o.optString("assignedUid493")))continue;a[2]++;if(isActive(o.optString("status")))a[0]++;if("Выполнен".equals(o.optString("status")))a[1]++;}return a;}
    // One pass per team refresh; no cache across mutations or accounts.
    private Map<String,int[]> teamStats498(){Map<String,int[]> stats=new HashMap<>();for(int i=0;i<orders.length();i++){JSONObject o=orders.optJSONObject(i);if(o==null||deleted401(o))continue;String status=o.optString("status");MagicPerformance498.addStat(stats,o.optString("assignedUid493"),isActive(status),"Выполнен".equals(status));}return stats;}
    private boolean adminAlive495(String account){return cloudAllowed48&&cloudOwner48&&account.equals(uid48)&&!isDestroyed()&&page.equals("Настройки")&&("Управление доступом".equals(settings39)||settings39.startsWith("team496/"));}
    private boolean active495(DocumentSnapshot u,DocumentSnapshot l){return !virtual4312(u)&&l!=null&&"active".equals(u.getString("status"))&&"active".equals(l.getString("status"))&&u.getId().equals(l.getString("boundUid"))&&l.getTimestamp("expiresAt")!=null&&l.getTimestamp("expiresAt").toDate().getTime()>System.currentTimeMillis();}
    private long expiryMillis495(DocumentSnapshot l){Timestamp t=l==null?null:l.getTimestamp("expiresAt");return t==null?0:t.toDate().getTime();}
    private String expiry495(DocumentSnapshot l){Timestamp t=l==null?null:l.getTimestamp("expiresAt");return t==null?"Нет лицензии":formatDate(t.toDate(),"dd.MM.yyyy HH:mm");}
    private String last495(Timestamp t){return t==null?"Нет подтверждённой связи":formatDate(t.toDate(),"dd.MM.yyyy HH:mm");}
    private void adminSettings48(){
        if(!cloudOwner48)return;
        LinearLayout panel=vertical();content.addView(panel);panel.addView(muted("Загрузка команды…",14));final String account=uid48;
        db48.collection("users").get(Source.SERVER).addOnCompleteListener(u->{if(!adminAlive495(account)||!panel.isAttachedToWindow())return;if(!u.isSuccessful()){panel.removeAllViews();panel.addView(muted("Нет связи с Firebase. Локальная база доступна.",14));panel.addView(secondary("Повторить",()->render()));return;}
            db48.collection("licenses").get(Source.SERVER).addOnCompleteListener(l->{if(!adminAlive495(account)||!panel.isAttachedToWindow())return;if(!l.isSuccessful()){panel.removeAllViews();panel.addView(muted("Не удалось загрузить лицензии",14));panel.addView(secondary("Повторить",()->render()));return;}
                db48.collection("accessLeases").get(Source.SERVER).addOnCompleteListener(a->{if(!adminAlive495(account)||!panel.isAttachedToWindow())return;Map<String,Timestamp> seen=new HashMap<>();if(a.isSuccessful())for(DocumentSnapshot d:a.getResult().getDocuments())seen.put(d.getId(),d.getTimestamp("checkedAt"));profiles495.clear();for(DocumentSnapshot d:u.getResult().getDocuments())if("master".equals(d.getString("role")))profiles495.put(d.getId(),d);Map<String,DocumentSnapshot> licenses=new HashMap<>();for(DocumentSnapshot d:l.getResult().getDocuments())licenses.put(d.getId(),d);licenses496.clear();licenses496.putAll(licenses);seen496.clear();seen496.putAll(seen);drawTeam495(panel,licenses,seen);});
            });
        });
    }
    private void drawTeam495(LinearLayout panel,Map<String,DocumentSnapshot> licenses,Map<String,Timestamp> seen){
        panel.removeAllViews();int active=0,archived=0;for(DocumentSnapshot u:profiles495.values()){if(archived4241(u)){archived++;forgetMasterChoice4241(u.getId());continue;}if(assignable4312(u,licenses.get(u.getString("licenseHash"))))active++;}int visible=profiles495.size()-archived;
        LinearLayout summary=compactTeamCard4253(panel),summaryRow=horizontal();summaryRow.setGravity(Gravity.CENTER_VERTICAL);
        teamCounter4253(summaryRow,"Всего",visible,2,link456());teamDivider4253(summaryRow);teamCounter4253(summaryRow,"Доступны",active,4,GREEN);teamDivider4253(summaryRow);teamCounter4253(summaryRow,"Нет доступа",visible-active,4,RED);summary.addView(summaryRow);
        LinearLayout searchRow=horizontal();EditText search=new EditText(this);styleInput(search);search.setSingleLine(true);search.setTextSize(14);search.setHint("Поиск мастеров");search.setText(teamSearch495);searchRow.addView(search,new LinearLayout.LayoutParams(0,dp(44),1));View sortIcon=new OrderIcon391(0);sortIcon.setBackground(shape(surface,12));sortIcon.setContentDescription("Сортировка и нагрузка");LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(dp(48),dp(44));ip.leftMargin=dp(8);searchRow.addView(sortIcon,ip);panel.addView(searchRow);
        sortIcon.setOnClickListener(v->teamOpen496("sort",""));
        TextView heading=muted("Сотрудники ("+visible+")",13);heading.setPadding(dp(2),dp(6),0,dp(2));panel.addView(heading);
        LinearLayout list=vertical();panel.addView(list);Runnable refresh=()->{list.removeAllViews();Map<String,int[]> stats=teamStats498();String needle=teamSearch495.toLowerCase(Locale.ROOT);ArrayList<DocumentSnapshot> users=new ArrayList<>(profiles495.values());users.sort((a,b)->{if("Загруженность".equals(teamSort495))return Integer.compare(MagicPerformance498.stat(stats,b.getId())[0],MagicPerformance498.stat(stats,a.getId())[0]);if("Срок лицензии".equals(teamSort495))return Long.compare(expiryMillis495(licenses.get(a.getString("licenseHash"))),expiryMillis495(licenses.get(b.getString("licenseHash"))));if("Последняя связь".equals(teamSort495)){Timestamp x=seen.get(a.getId()),y=seen.get(b.getId());return Long.compare(y==null?0:y.toDate().getTime(),x==null?0:x.toDate().getTime());}return masterName495(a).compareToIgnoreCase(masterName495(b));});
            for(DocumentSnapshot u:users){if(archived4241(u))continue;DocumentSnapshot l=licenses.get(u.getString("licenseHash"));boolean ok=assignable4312(u,l);if("Активные".equals(teamFilter495)&&!ok||"Нет доступа".equals(teamFilter495)&&ok)continue;String hay=masterName495(u)+" "+u.getString("email")+" "+u.getString("phone495");if(!hay.toLowerCase(Locale.ROOT).contains(needle))continue;drawCompactMaster4253(list,u,l,seen.get(u.getId()),ok,MagicPerformance498.stat(stats,u.getId()));}
            heading.setText("Сотрудники ("+list.getChildCount()+")");
            if(list.getChildCount()==0)list.addView(muted("Мастера не найдены",13));};
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){teamSearch495=s.toString();refresh.run();}public void afterTextChanged(Editable e){}});
        refresh.run();
        LinearLayout versions=compactTeamCard4253(panel);versions.setBackground(shape(studioSecondary423(),MagicDesign.CARD_RADIUS));compactTeamRow4253(versions,"Версии приложений команды","",10,link456(),()->teamVersions416());
        TextView management=muted("Управление",13);management.setPadding(dp(2),dp(4),0,0);panel.addView(management);LinearLayout manage=compactTeamCard4253(panel);
        compactTeamRow4253(manage,"Лицензии",String.valueOf(licenses.size()),8,link456(),()->teamOpen496("licenses",""));line454(manage);
        compactTeamRow4253(manage,"Добавить мастера","",2,link456(),()->addMaster4312());line454(manage);
        compactTeamRow4253(manage,"Корзина мастеров",String.valueOf(archived),11,RED,()->teamOpen496("archive",""));
    }
    // 4.25.3: compact owner team list; original data sources and actions are reused.
    private LinearLayout compactTeamCard4253(LinearLayout parent){
        LinearLayout c=card(parent);c.setPadding(dp(10),dp(6),dp(10),dp(6));return c;
    }
    private void teamDivider4253(LinearLayout row){
        View divider=new View(this);divider.setBackgroundColor(darkMode?0xff394353:0xffe4e9f0);row.addView(divider,new LinearLayout.LayoutParams(dp(1),dp(34)));
    }
    private void teamCounter4253(LinearLayout row,String label,int count,int kind,int color){
        LinearLayout col=vertical();col.setGravity(Gravity.CENTER);col.setPadding(dp(2),0,dp(2),0);
        LinearLayout top=horizontal();top.setGravity(Gravity.CENTER);top.addView(new TeamIcon498(kind,color),new LinearLayout.LayoutParams(dp(22),dp(22)));
        TextView n=text(String.valueOf(count),21,true);n.setPadding(dp(5),0,0,0);top.addView(n);col.addView(top);
        TextView caption=muted(label,11);caption.setGravity(Gravity.CENTER);col.addView(caption);row.addView(col,new LinearLayout.LayoutParams(0,-2,1));
    }
    private View teamQuick4253(String label,int kind,Runnable click){
        FrameLayout b=new FrameLayout(this);b.setBackground(shape(studioSecondary423(),10));b.setContentDescription(label);b.setFocusable(true);
        b.addView(new TeamIcon498(kind,link456()),new FrameLayout.LayoutParams(dp(20),dp(20),Gravity.CENTER));feedback47(b);b.setOnClickListener(v->click.run());return b;
    }
    private void teamStat4253(LinearLayout row,String label,String value,int kind,int color){
        LinearLayout item=horizontal();item.setGravity(Gravity.CENTER_VERTICAL|Gravity.CENTER);item.setPadding(dp(2),0,dp(2),0);
        View icon=kind==8?new MasterIcon424(8,color):new TeamIcon498(kind,color);item.addView(icon,new LinearLayout.LayoutParams(dp(16),dp(16)));
        TextView t=text((label.isEmpty()?"":label+": ")+value,11,false);t.setTextColor(color);t.setPadding(dp(3),0,0,0);item.addView(t,new LinearLayout.LayoutParams(-2,-2));
        // Allow narrow screens and large amounts to wrap instead of clipping.
        t.setMaxWidth(dp(125));if(label.isEmpty())item.setContentDescription("Заработок мастера: "+value);row.addView(item,new LinearLayout.LayoutParams(0,-2,1));
    }
    private void drawCompactMaster4253(LinearLayout list,DocumentSnapshot u,DocumentSnapshot l,Timestamp seen,boolean ok,int[] a){
        LinearLayout c=compactTeamCard4253(list),row=horizontal();row.setGravity(Gravity.CENTER_VERTICAL);
        row.addView(avatar496(42,u.getId()),new LinearLayout.LayoutParams(dp(42),dp(42)));
        LinearLayout labels=vertical();labels.setPadding(dp(8),0,dp(4),0);TextView name=text(masterName495(u),15,true);name.setMaxLines(2);name.setEllipsize(android.text.TextUtils.TruncateAt.END);labels.addView(name);
        String specialty=field495(u,"specialty495");if(!specialty.isEmpty()){TextView spec=muted(specialty,12);spec.setMaxLines(2);spec.setEllipsize(android.text.TextUtils.TruncateAt.END);labels.addView(spec);}
        TextView st=text(virtual4312(u)?"Виртуальный · без приложения":ok?"● Доступ активен":"● Нет доступа",11,false);int color=virtual4312(u)?link456():ok?GREEN:RED;st.setTextColor(color);st.setBackground(shape(Studio423.blend(surface,color,darkMode?18:9),8));st.setPadding(dp(5),dp(2),dp(5),dp(2));labels.addView(st,new LinearLayout.LayoutParams(-2,-2));row.addView(labels,new LinearLayout.LayoutParams(0,-2,1));
        row.addView(teamQuick4253("Открыть профиль мастера",12,()->masterCard495(u,l,seen)),new LinearLayout.LayoutParams(dp(44),dp(44)));
        LinearLayout.LayoutParams menuLp=new LinearLayout.LayoutParams(dp(44),dp(44));menuLp.leftMargin=dp(4);row.addView(teamQuick4253("Действия мастера",13,()->teamMenu4253(u,l,seen)),menuLp);c.addView(row);line454(c);
        LinearLayout metrics=horizontal();metrics.setGravity(Gravity.CENTER_VERTICAL);teamStat4253(metrics,"Активные",String.valueOf(a[0]),14,MUTED);teamDivider4253(metrics);teamStat4253(metrics,"Выполнено",String.valueOf(a[1]),15,MUTED);teamDivider4253(metrics);
        long earned=tfSum(tfState(),u.getId(),"reward",null);teamStat4253(metrics,"",tfMoney(earned),8,earned<0?RED:GREEN);c.addView(metrics);c.setOnClickListener(v->masterCard495(u,l,seen));
    }
    private void teamMenu4253(DocumentSnapshot u,DocumentSnapshot l,Timestamp seen){
        if(!cloudOwner48||!cloudAllowed48)return;ArrayList<String> names=new ArrayList<>();ArrayList<Runnable> actions=new ArrayList<>();
        names.add("Открыть профиль");actions.add(()->masterCard495(u,l,seen));names.add("Изменить профиль");actions.add(()->teamOpen496("edit",u.getId()));
        if(l!=null){names.add("Лицензия");actions.add(()->manageLicense48(l));names.add("Права доступа");actions.add(()->permissionsDialog48(l));}
        dialog4().setTitle(masterName495(u)).setItems(names.toArray(new String[0]),(d,w)->actions.get(w).run()).setNegativeButton("Закрыть",null).show();
    }
    private void compactTeamRow4253(LinearLayout parent,String label,String value,int kind,int color,Runnable click){
        LinearLayout row=horizontal();row.setGravity(Gravity.CENTER_VERTICAL);row.setMinimumHeight(dp(44));row.addView(new TeamIcon498(kind,color),new LinearLayout.LayoutParams(dp(23),dp(23)));
        TextView name=text(label,14,false);name.setPadding(dp(8),0,dp(4),0);row.addView(name,new LinearLayout.LayoutParams(0,-2,1));
        if(!value.isEmpty()){TextView n=text(value,14,true);n.setTextColor(color);n.setBackground(shape(Studio423.blend(surface,color,darkMode?18:9),8));n.setPadding(dp(8),dp(3),dp(8),dp(3));row.addView(n);}row.addView(muted("  ›",19));feedback47(row);row.setOnClickListener(v->click.run());parent.addView(row);
    }

    

    private class TeamIcon498 extends View {
        final int kind,color;final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
        TeamIcon498(int kind,int color){super(MainActivity.this);this.kind=kind;this.color=color;}
        @Override protected void onDraw(Canvas c){super.onDraw(c);c.save();c.scale(getWidth()/24f,getHeight()/24f);pen.setColor(color);pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(1.7f);pen.setStrokeCap(Paint.Cap.ROUND);pen.setStrokeJoin(Paint.Join.ROUND);
            if(kind==2){c.drawCircle(9,7,3,pen);c.drawArc(2,12,16,24,180,180,false,pen);c.drawLine(2,18,2,21,pen);c.drawLine(2,21,16,21,pen);c.drawArc(14,4,21,10,-90,180,false,pen);c.drawArc(15,12,23,23,-90,90,false,pen);}
            else if(kind==8){c.drawCircle(8,8,5,pen);c.drawLine(12,12,21,21,pen);c.drawLine(17,17,20,14,pen);c.drawLine(19,19,22,16,pen);}
            else if(kind==10){c.drawLine(12,3,12,15,pen);c.drawLine(7,10,12,15,pen);c.drawLine(12,15,17,10,pen);c.drawLine(4,16,4,21,pen);c.drawLine(4,21,20,21,pen);c.drawLine(20,21,20,16,pen);}
            else if(kind==11){c.drawLine(3,6,21,6,pen);c.drawRoundRect(6,6,18,22,2,2,pen);c.drawRoundRect(9,2,15,6,1,1,pen);c.drawLine(10,10,10,18,pen);c.drawLine(14,10,14,18,pen);}
            else if(kind==12){c.drawCircle(9,6,3,pen);c.drawArc(2,11,16,24,180,180,false,pen);c.drawLine(2,17,2,21,pen);c.drawLine(2,21,12,21,pen);c.drawCircle(18,17,4,pen);c.drawCircle(18,17,1,pen);for(int i=0;i<8;i++){double a=i*Math.PI/4;c.drawLine((float)(18+4*Math.cos(a)),(float)(17+4*Math.sin(a)),(float)(18+5.4*Math.cos(a)),(float)(17+5.4*Math.sin(a)),pen);}}
            else if(kind==13){pen.setStyle(Paint.Style.FILL);for(int y=5;y<=19;y+=7)c.drawCircle(12,y,1.7f,pen);}
            else if(kind==14){c.drawRoundRect(3,7,21,21,2,2,pen);c.drawRoundRect(8,3,16,7,1,1,pen);c.drawLine(3,12,21,12,pen);}
            else if(kind==15){c.drawCircle(12,12,9,pen);c.drawLine(7,12,10,15,pen);c.drawLine(10,15,17,8,pen);}
            else {Path path=new Path();path.moveTo(12,2);path.lineTo(21,6);path.lineTo(21,12);path.quadTo(21,18,12,22);path.quadTo(3,18,3,12);path.lineTo(3,6);path.close();c.drawPath(path,pen);if(color==RED){c.drawLine(8,8,16,16,pen);c.drawLine(16,8,8,16,pen);}else{c.drawLine(7,12,10,15,pen);c.drawLine(10,15,17,8,pen);}}c.restore();}
    }
    private String field495(DocumentSnapshot u,String key){String v=u.getString(key);return v==null?"":v;}
    private final Map<String,DocumentSnapshot> licenses496=new HashMap<>();
    private final Map<String,Timestamp> seen496=new HashMap<>();
    private void pearl496(LinearLayout p){GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,darkMode?new int[]{0xff363b48,0xff2d323e,0xff242833}:new int[]{0xffffffff,0xffedf0f8,0xffdce1f0});g.setCornerRadius(dp(24));p.setBackground(g);p.setPadding(dp(16),dp(18),dp(16),dp(18));}
    private View avatar496(int size,String key){FrameLayout frame=new FrameLayout(this);frame.setBackground(shape(darkMode?0xff293e60:0xffe1eafa,size/2));frame.addView(new NavIcon(2,link456()),new FrameLayout.LayoutParams(dp(size/2),dp(size/2),Gravity.CENTER));frame.addView(new AvatarImage187(key),new FrameLayout.LayoutParams(-1,-1));return frame;}
    
    private String teamKind496(){return settings39.split("/",-1)[1];}
    private String teamId496(){String[] a=settings39.split("/",-1);return a.length>2?a[2]:"";}
    private String teamTitle496(){switch(teamKind496()){case "master":return "";case "edit":return "Профиль мастера";case "licenses":return "Лицензии";case "license":return "Управление лицензией";case "rights":return "Права доступа";case "sort":return "Фильтры и сортировка";case "archive":return "Корзина мастеров";default:return "Мои мастера";}}
    private void teamOpen496(String kind,String id){if(!cloudOwner48||!cloudAllowed48)return;hideKeyboard();openSettings39("team496/"+kind+"/"+id);}
    private void masterCard495(DocumentSnapshot u,DocumentSnapshot l,Timestamp seen){if(!cloudOwner48)return;profiles495.put(u.getId(),u);if(l!=null)licenses496.put(l.getId(),l);if(seen!=null)seen496.put(u.getId(),seen);teamOpen496("master",u.getId());}
    private void manageLicense48(DocumentSnapshot l){if(!cloudOwner48)return;licenses496.put(l.getId(),l);teamOpen496("license",l.getId());}
    private void permissionsDialog48(DocumentSnapshot l){if(!cloudOwner48)return;licenses496.put(l.getId(),l);teamOpen496("rights",l.getId());}
    private void teamPage496(){String kind=teamKind496(),id=teamId496();LinearLayout bar=horizontal();Button back=action453("‹ Назад",()->onBackPressed());bar.addView(back,new LinearLayout.LayoutParams(0,-2,1));if(kind.equals("master")){
            back.setTextColor(link456());
            LinearLayout brand=horizontal();brand.setGravity(Gravity.CENTER);TextView brandName=text("Мастер",16,true);brand.addView(brandName);TextView pro=text("PRO",11,true);pro.setTextColor(Color.WHITE);pro.setBackground(shape(Studio423.primary(studioAccent423),5));pro.setPadding(dp(4),dp(2),dp(4),dp(2));LinearLayout.LayoutParams proLp=new LinearLayout.LayoutParams(-2,-2);proLp.leftMargin=dp(4);brand.addView(pro,proLp);bar.addView(brand,new LinearLayout.LayoutParams(0,-2,1.2f));
            Button edit=action453("Изменить",()->teamOpen496("edit",id));edit.setTextColor(link456());edit.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);edit.setPadding(0,0,dp(2),0);bar.addView(edit,new LinearLayout.LayoutParams(0,-2,1));}content.addView(bar);
        if(kind.equals("archive")){drawArchive4241();return;}
        if(kind.equals("licenses")){final String account=uid48,route=settings39;LinearLayout target=vertical();content.addView(target);target.addView(muted("Загрузка…",13));db48.collection("licenses").get(Source.SERVER).addOnCompleteListener(t->{if(!teamAlive496(account,route,target))return;if(!t.isSuccessful()){teamError496(target);return;}target.removeAllViews();for(DocumentSnapshot l:t.getResult().getDocuments()){String bound=l.getString("boundUid");LinearLayout c=card(target);c.addView(text("Ключ #"+l.getId().substring(0,Math.min(10,l.getId().length())).toUpperCase(Locale.ROOT),15,true));c.addView(muted(("active".equals(l.getString("status"))?"Активна":"Заблокирована")+" · "+expiry495(l),12));c.addView(muted(bound==null?"Не активирована":profiles495.containsKey(bound)?masterName495(profiles495.get(bound)):shortUid48(bound),12));c.setOnClickListener(v->manageLicense48(l));}target.addView(button("Создать лицензию",()->createLicense48()));});return;}
        if(kind.equals("sort")){LinearLayout filters=card(content);filters.addView(text("Доступ",17,true));for(String state:new String[]{"Все","Активные","Нет доступа"})filters.addView(action453(state+(state.equals(teamFilter495)?"   ✓":""),()->{teamFilter495=state;render();}));LinearLayout c=card(content);c.addView(text("Сортировка",17,true));for(String option:new String[]{"Имя","Загруженность","Срок лицензии","Последняя связь"}){c.addView(action453(option+(option.equals(teamSort495)?"   ✓":""),()->{teamSort495=option;render();}));line452(c);}LinearLayout cap=card(content);cap.addView(text("Ориентир нагрузки",17,true));for(int n:new int[]{3,5,7,10,15})cap.addView(action453(n+" заказов"+(prefs().getInt("capacity495",5)==n?"   ✓":""),()->{prefs().edit().putInt("capacity495",n).apply();render();}));return;}
        final LinearLayout target=vertical();content.addView(target);target.addView(muted("Загрузка…",14));final String route=settings39,account=uid48;
        if(kind.equals("master")||kind.equals("edit")){db48.collection("users").document(id).get(Source.SERVER).addOnCompleteListener(t->{if(!teamAlive496(account,route,target))return;if(!t.isSuccessful()||!t.getResult().exists()){teamError496(target);return;}DocumentSnapshot u=t.getResult();profiles495.put(id,u);if(kind.equals("edit")){drawEdit496(target,u);return;}String hash=u.getString("licenseHash");if(hash==null||hash.isEmpty()){drawMaster496(target,u,null);return;}db48.collection("licenses").document(hash).get(Source.SERVER).addOnCompleteListener(l->{if(!teamAlive496(account,route,target))return;if(!l.isSuccessful()){teamError496(target);return;}DocumentSnapshot lic=l.getResult().exists()?l.getResult():null;if(lic!=null)licenses496.put(hash,lic);drawMaster496(target,u,lic);});});}
        else db48.collection("licenses").document(id).get(Source.SERVER).addOnCompleteListener(t->{if(!teamAlive496(account,route,target))return;if(!t.isSuccessful()||!t.getResult().exists()){teamError496(target);return;}DocumentSnapshot l=t.getResult();licenses496.put(id,l);if(kind.equals("rights"))drawRights496(target,l);else drawLicense496(target,l);});
    }
    // 4.24.1: archive state is authoritative in users/{uid}. Never delete a profile, license or history.
    private boolean archiveBusy4241;
    private boolean archived4241(DocumentSnapshot u){return u!=null&&"archived".equals(u.getString("status"));}
    private void forgetMasterChoice4241(String id){
        JSONObject cache=cachedMasters493();if(cache.has(id)){cache.remove(id);prefs().edit().putString("teamMasters493",cache.toString()).apply();}
    }
    private void drawArchive4241(){
        final String account=uid48,route=settings39;
        LinearLayout target=vertical();content.addView(target);target.addView(muted("Загрузка корзины…",14));
        db48.collection("users").whereEqualTo("status","archived").get(Source.SERVER).addOnCompleteListener(t->{
            if(!teamAlive496(account,route,target))return;
            if(!t.isSuccessful()){teamError496(target);return;}
            target.removeAllViews();target.addView(muted("Профили хранятся бессрочно. Доступ закрыт до восстановления.",13));
            ArrayList<DocumentSnapshot> archived=new ArrayList<>();
            for(DocumentSnapshot u:t.getResult().getDocuments())if("master".equals(u.getString("role"))){archived.add(u);profiles495.put(u.getId(),u);forgetMasterChoice4241(u.getId());}
            archived.sort((a,b)->Long.compare(archiveTime4241(b),archiveTime4241(a)));
            if(archived.isEmpty()){LinearLayout empty=card(target);empty.addView(center456("Корзина пуста",18,true));empty.addView(center456("Удалённые мастера появятся здесь",13,false));return;}
            for(DocumentSnapshot u:archived){
                LinearLayout c=card(target),row=horizontal();row.setGravity(Gravity.CENTER_VERTICAL);row.addView(avatar496(44,u.getId()),new LinearLayout.LayoutParams(dp(44),dp(44)));
                LinearLayout labels=vertical();labels.setPadding(dp(10),0,dp(6),0);labels.addView(text(masterName495(u),17,true));labels.addView(muted(field495(u,"specialty495"),12));TextView closed=muted("● Доступ закрыт",12);closed.setTextColor(RED);labels.addView(closed);row.addView(labels,new LinearLayout.LayoutParams(0,-2,1));row.addView(muted("›",22));c.addView(row);row.setOnClickListener(v->teamOpen496("master",u.getId()));
                line452(c);c.addView(muted("Удалён: "+last495(u.getTimestamp("archivedAt4241")),13));int[] counts=stats495(u.getId());c.addView(muted("Активные: "+counts[0]+" · Выполнено: "+counts[1],13));
                Button restore=secondary("Восстановить мастера",()->confirmRestore4241(u));restore.setTextColor(GREEN);c.addView(restore);
            }
        });
    }
    private long archiveTime4241(DocumentSnapshot u){Timestamp t=u.getTimestamp("archivedAt4241");return t==null?0:t.toDate().getTime();}
    private void confirmArchive4241(DocumentSnapshot u){
        if(!cloudOwner48||!cloudAllowed48||archiveBusy4241||archived4241(u))return;
        if(!hasInternet48()){toast("Для перемещения в корзину нужен интернет");return;}
        final String account=uid48,route=settings39,id=u.getId();archiveBusy4241=true;
        db48.collection("teamOrders").document(id).collection("orders").get(Source.SERVER).addOnCompleteListener(t->{
            archiveBusy4241=false;if(!adminAlive495(account)||!route.equals(settings39))return;
            if(!t.isSuccessful()){toast("Не удалось проверить заказы мастера. Повторите позже.");return;}
            int remote=0;for(DocumentSnapshot o:t.getResult().getDocuments()){String status=o.getString("status");if(status!=null&&isActive(status))remote++;}
            int active=Math.max(remote,stats495(id)[0]);
            String msg=masterName495(u)+(virtual4312(u)?" будет перемещён в корзину. Профиль, заказы и финансы сохранятся; новые назначения недоступны до восстановления.":" будет перемещён в корзину. Доступ будет закрыт. Профиль, лицензия, заказы, финансы и переписка сохранятся. Восстановление доступно в любое время.");
            if(active>0)msg+="\n\nЕсть незавершённые заказы (не менее "+active+"). Можно перейти к заказам и переназначить их или оставить за мастером. Выполненные заказы не изменятся.";
            AlertDialog.Builder confirm=dialog4().setTitle("Удалить мастера?").setMessage(msg).setNegativeButton("Отмена",null).setPositiveButton(active>0?"Оставить и удалить":"Удалить",(d,w)->changeArchive4241(u,true));
            if(active>0)confirm.setNeutralButton("К заказам",(d,w)->{if(!adminAlive495(account)||!route.equals(settings39))return;push466();workerFilter495=id;settings39="";page="Заказы";filter="Активные";searchQuery="";selected401.clear();invalidate473();render();});confirm.show();
        });
    }
    private void confirmRestore4241(DocumentSnapshot u){
        if(!cloudOwner48||!cloudAllowed48||archiveBusy4241||!archived4241(u))return;
        dialog4().setTitle("Восстановить мастера?").setMessage(masterName495(u)+(virtual4312(u)?" вернётся в список доступных исполнителей. История заказов и финансов сохранится.":" вернётся в список мастеров с прежним профилем и правами. Доступ возобновится, если он был активен и лицензия действительна. Истёкшую лицензию нужно продлить.")).setNegativeButton("Отмена",null).setPositiveButton("Восстановить",(d,w)->changeArchive4241(u,false)).show();
    }
    private void changeArchive4241(DocumentSnapshot u,boolean archive){
        if(!cloudOwner48||!cloudAllowed48||archiveBusy4241||db48==null||!hasInternet48()){toast("Для операции нужен интернет");return;}
        final String account=uid48,id=u.getId();if(account.equals(id))return;final String route=settings39;archiveBusy4241=true;
        final DocumentReference ref=db48.collection("users").document(id);
        db48.runTransaction(tx->{
            DocumentSnapshot current=tx.get(ref);if(!current.exists()||!"master".equals(current.getString("role")))throw new IllegalStateException("Not a master");
            if(archived4241(current)==archive)return null;
            Map<String,Object> fields=new HashMap<>();
            if(archive){String old=current.getString("status");fields.put("archivePreviousStatus4241",old==null||old.isEmpty()?"blocked":old);fields.put("status","archived");fields.put("archivedAt4241",FieldValue.serverTimestamp());fields.put("archivedBy4241",account);}
            else {String old=current.getString("archivePreviousStatus4241");fields.put("status",old==null||old.isEmpty()||"archived".equals(old)?"blocked":old);fields.put("archivePreviousStatus4241",FieldValue.delete());fields.put("archivedAt4241",FieldValue.delete());fields.put("archivedBy4241",FieldValue.delete());}
            tx.update(ref,fields);if(archive)tx.delete(db48.collection("workPushDevices413").document(id));return null;
        }).addOnCompleteListener(t->{
            archiveBusy4241=false;if(!cloudOwner48||!cloudAllowed48||!account.equals(uid48)||isDestroyed())return;
            if(!t.isSuccessful()){toast("Операция не выполнена. Проверьте соединение и Firebase Rules.");return;}
            forgetMasterChoice4241(id);profiles495.remove(id);refreshChatRoster411();
            toast(archive?"Мастер перемещён в корзину":"Мастер восстановлен");
            if(adminAlive495(account)&&route.equals(settings39)){if(teamKind496().equals("master"))onBackPressed();else render();}
        });
    }
    private boolean teamAlive496(String account,String route,View target){return adminAlive495(account)&&route.equals(settings39)&&target.isAttachedToWindow();}
    private void teamError496(LinearLayout p){p.removeAllViews();LinearLayout c=card(p);c.addView(muted("Нет связи с Firebase или запись недоступна.",14));c.addView(secondary("Повторить",()->render()));}
    // 4.24.0 Magic Master Profile: presentation only. All existing handlers and data sources are retained.
    private void drawMaster496(LinearLayout p,DocumentSnapshot u,DocumentSnapshot l){
        p.removeAllViews();
        LinearLayout hero=vertical();hero.setGravity(Gravity.CENTER);hero.setPadding(0,dp(4),0,dp(9));hero.setBackground(new MasterWave424());
        FrameLayout avatar=new FrameLayout(this);avatar.addView(avatar496(76,u.getId()),new FrameLayout.LayoutParams(dp(76),dp(76),Gravity.CENTER));
        if(avatarEdit187(uid48,u.getId())){
            FrameLayout editPhoto=new FrameLayout(this);editPhoto.setBackground(shape(surface,15));View camera=new MasterIcon424(9,link456());editPhoto.addView(camera,new FrameLayout.LayoutParams(dp(19),dp(19),Gravity.CENTER));avatar.addView(editPhoto,new FrameLayout.LayoutParams(dp(28),dp(28),Gravity.BOTTOM|Gravity.RIGHT));avatar.setContentDescription("Изменить аватар");avatar.setFocusable(true);avatar.setOnClickListener(v->avatarMenu187(u.getId()));feedback47(avatar);
        }
        hero.addView(avatar,new LinearLayout.LayoutParams(dp(82),dp(82)));
        String name=field495(u,"displayName495"),spec=field495(u,"specialty495");TextView nameView=center456(name.isEmpty()?"Мастер":name,24,true);nameView.setPadding(dp(4),dp(3),dp(4),0);hero.addView(nameView,new LinearLayout.LayoutParams(-1,-2));
        TextView specialty=center456(spec.isEmpty()?"Мастер":spec,14,false);specialty.setTextColor(MUTED);hero.addView(specialty,new LinearLayout.LayoutParams(-1,-2));
        boolean active=active495(u,l);boolean virtual=virtual4312(u);int statusColor=archived4241(u)?RED:virtual?link456():active?GREEN:RED;TextView status=center456(archived4241(u)?"● В корзине · доступ закрыт":virtual?"Виртуальный · управляется владельцем":active?"● Доступ активен":"● Нет доступа",13,true);status.setTextColor(statusColor);status.setBackground(shape(Studio423.blend(surface,statusColor,darkMode?18:12),14));status.setPadding(dp(10),dp(4),dp(10),dp(4));LinearLayout.LayoutParams stLp=new LinearLayout.LayoutParams(-2,-2);stLp.topMargin=dp(4);hero.addView(status,stLp);p.addView(hero,new LinearLayout.LayoutParams(-1,-2));
        LinearLayout actions=horizontal();String phone=field495(u,"phone495");
        if(!phone.isEmpty())action456(actions,"Звонок",5,()->callClient(phone));
        action456(actions,"Заказы",1,()->{push466();workerFilter495=u.getId();settings39="";page="Заказы";filter="Все заказы";searchQuery="";selected401.clear();invalidate473();render();});
        if(l!=null&&!virtual){action456(actions,"Лицензия",8,()->manageLicense48(l));action456(actions,"Права",4,()->permissionsDialog48(l));}if(virtual)action456(actions,"Финансы",8,()->openSettings39("tf496/master/"+u.getId()));p.addView(actions,new LinearLayout.LayoutParams(-1,-2));
        commissionCard427(p,u);
        int[] a=stats495(u.getId());LinearLayout stats=card(p);stats.setPadding(dp(12),dp(8),dp(12),dp(8));LinearLayout statTitle=horizontal();statTitle.setGravity(Gravity.CENTER);statTitle.addView(masterIconBadge424(7),new LinearLayout.LayoutParams(dp(26),dp(26)));TextView title=text("Всего назначено заявок",13,false);title.setPadding(dp(8),0,0,0);statTitle.addView(title);stats.addView(statTitle);stats.addView(center456(""+a[2],30,true));line454(stats);
        LinearLayout counts=horizontal();String[] labels={"Активные","Выполнено"};int[] colors={link456(),GREEN};for(int i=0;i<2;i++){if(i==1){View split=new View(this);split.setBackgroundColor(Studio423.blend(surface,MUTED,20));counts.addView(split,new LinearLayout.LayoutParams(dp(1),dp(28)));}LinearLayout col=vertical();TextView count=center456(""+a[i],23,true);count.setTextColor(colors[i]);col.addView(count);TextView caption=center456(labels[i],12,false);caption.setTextColor(MUTED);col.addView(caption);counts.addView(col,new LinearLayout.LayoutParams(0,-2,1));}stats.addView(counts);
        LinearLayout info=card(p);info.setPadding(dp(12),dp(6),dp(12),dp(6));
        if(!virtual)masterInfo424(info,0,"Электронная почта",field495(u,"email"),true);masterInfo424(info,1,"Телефон",phone,true);masterInfo424(info,2,"Специализация",spec,false);masterInfo424(info,3,"Примечание",field495(u,"note495"),false);masterInfo424(info,4,"Загруженность",Math.round(a[0]*100f/Math.max(1,prefs().getInt("capacity495",5)))+"%",false);if(!virtual){masterInfo424(info,5,"Последнее подключение",last495(seen496.get(u.getId())),false);masterInfo424(info,6,"Лицензия действует до",expiry495(l),false);}
        boolean inArchive=archived4241(u);
        if(inArchive)masterInfo424(info,5,"Дата удаления",last495(u.getTimestamp("archivedAt4241")),false);
        LinearLayout management=card(p);
        if(virtual&&!inArchive){management.addView(secondary("Подключить реальный аккаунт",()->linkVirtual4312(u)));management.addView(muted("Подключение через администратора Firebase с сохранением UID и истории.",12));}
        Button archiveAction=secondary(inArchive?"Восстановить мастера":"Переместить в корзину",()->{if(inArchive)confirmRestore4241(u);else confirmArchive4241(u);});archiveAction.setTextColor(inArchive?GREEN:RED);management.addView(archiveAction);
        management.addView(muted(virtual?"Профиль, заказы и финансы сохраняются в корзине.":inArchive?"Профиль и история сохранены. Срок лицензии не заморожен.":"Доступ будет закрыт, профиль и история сохранятся.",12));
    }
    // 4.27.1: settings use owner percent in UI, master basis points in the ledger.
    private JSONObject currentCommission427(JSONObject state,String master){JSONObject terms=state.optJSONObject("terms");return terms==null?null:terms.optJSONObject(master);}
    private String percent427(int bp){return java.math.BigDecimal.valueOf(bp,2).stripTrailingZeros().toPlainString().replace('.',',')+"%";}
    private String commissionRange4271(long[] limits,int i){return i==0?"До "+tfMoney(limits[1]):i==limits.length-1?"От "+tfMoney(limits[i]):"От "+tfMoney(limits[i])+" до "+tfMoney(limits[i+1]);}
    private void commissionConditions4271(LinearLayout block,JSONObject t){
        if(t==null){block.addView(muted("Условия не настроены",13));return;}
        try{TeamFinance496.Terms terms=tfTerms(t);
            if(terms.mode==TeamFinance496.Mode.FIXED){financeLine451(block,"Прежняя оплата за заказ",tfMoney(terms.fixed),DARK,null);return;}
            if(terms.mode==TeamFinance496.Mode.NET_TIERS){block.addView(muted("Гибкие условия · чистый доход заказа",12));for(int i=0;i<terms.limits.length;i++){line454(block);LinearLayout r=horizontal();r.setGravity(Gravity.CENTER_VERTICAL);TextView range=muted(commissionRange4271(terms.limits,i),12);r.addView(range,new LinearLayout.LayoutParams(0,-2,1.3f));commissionShare427(r,percent427(10000-terms.rates[i]),"Владельцу",link456());commissionShare427(r,percent427(terms.rates[i]),"Мастеру",GREEN);block.addView(r);}}
            else{block.addView(muted(terms.mode==TeamFinance496.Mode.GROSS_PERCENT?"От общей стоимости · прежние условия":"Фиксированный процент · чистый доход заказа",12));line454(block);LinearLayout split=horizontal();commissionShare427(split,percent427(10000-terms.basisPoints),"Владельцу",link456());commissionShare427(split,percent427(terms.basisPoints),"Мастеру",GREEN);block.addView(split);}
        }catch(Exception ex){block.addView(muted("Не удалось прочитать условия",13));}
    }
    private void commissionCard427(LinearLayout parent,DocumentSnapshot u){
        JSONObject t=currentCommission427(tfState(),u.getId());LinearLayout block=card(parent);block.setPadding(dp(12),dp(10),dp(12),dp(10));
        LinearLayout row=horizontal();row.setGravity(Gravity.CENTER_VERTICAL);row.addView(masterIconBadge424(4),new LinearLayout.LayoutParams(dp(34),dp(34)));
        LinearLayout labels=vertical();labels.setPadding(dp(8),0,dp(4),0);labels.addView(text("Процент от заказов",15,true));labels.addView(muted("Отчисления владельцу",12));row.addView(labels,new LinearLayout.LayoutParams(0,-2,1));
        String value=t==null?"—":"NET_TIERS".equals(t.optString("mode"))?"Гибкий":"FIXED".equals(t.optString("mode"))?"—":percent427(10000-t.optInt("bp"));TextView rate=text(value,19,true);rate.setTextColor(link456());row.addView(rate);TextView arrow=text(" ›",22,false);arrow.setTextColor(link456());row.addView(arrow);block.addView(row);
        commissionConditions4271(block,t);
        if(!archived4241(u)){block.setFocusable(true);block.setContentDescription("Настроить процент от заказов для "+masterName495(u));block.setOnClickListener(v->commissionDialog427(u.getId(),masterName495(u)));feedback47(block);}
    }
    private void commissionShare427(LinearLayout row,String value,String label,int color){LinearLayout column=vertical();TextView v=center456(value,19,true);v.setTextColor(color);column.addView(v);TextView l=center456(label,11,false);l.setTextColor(MUTED);column.addView(l);row.addView(column,new LinearLayout.LayoutParams(0,-2,1));}
    private EditText commissionField4271(LinearLayout parent,String label,String value){EditText e=field(parent,label,value);e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);e.setSingleLine(true);return e;}
    private static int commissionInput427(String s){java.math.BigDecimal v=new java.math.BigDecimal(s.trim().replace(',','.'));int bp=v.movePointRight(2).intValueExact();if(bp<0||bp>10000)throw new IllegalArgumentException("Percent");return bp;}
    private static long commissionMoneyInput4271(String s){long n=new java.math.BigDecimal(s.trim().replace(',','.')).movePointRight(2).longValueExact();if(n<0||n>100000000000000L)throw new IllegalArgumentException("Amount");return n;}
    private String commissionNumber4271(long n){return java.math.BigDecimal.valueOf(n,2).stripTrailingZeros().toPlainString();}
    // 4.27.2: compact Premium cards, with manually editable amounts and rates.
    private final class CommissionEditor4271 {
        final LinearLayout panel=vertical(),fixedPanel=vertical(),tierPanel=vertical(),tierRows=vertical();
        final ArrayList<TierCard> cards=new ArrayList<>();
        final EditText exact,amount;
        final TextView fixedOwner,fixedWorker,amountLabel,applied,owner,worker,error;
        final View[] fixedBar,exampleBar;
        final Button fixedMode,tierMode,add;
        boolean flexible;
        CommissionEditor4271(String name,JSONObject existing){
            flexible=existing!=null&&"NET_TIERS".equals(existing.optString("mode"));
            int initial=existing!=null&&!flexible&&!"FIXED".equals(existing.optString("mode"))?10000-existing.optInt("bp"):3000;
            TeamFinance496.Terms saved=flexible?tfTerms(existing):null;
            if(saved!=null)initial=10000-saved.rates[0];
            panel.setPadding(dp(14),dp(2),dp(14),dp(4));panel.setFocusableInTouchMode(true);
            panel.addView(muted(name+" · индивидуальные условия",12));
            LinearLayout modes=horizontal();modes.setPadding(dp(3),dp(3),dp(3),dp(3));modes.setBackground(shape(studioSecondary423(),12));
            fixedMode=secondary("Фиксированный",()->switchMode(false));tierMode=secondary("Гибкий",()->switchMode(true));
            for(Button b:new Button[]{fixedMode,tierMode}){b.setTextSize(12);b.setMinHeight(dp(40));b.setMinimumHeight(dp(40));b.setPadding(dp(4),0,dp(4),0);modes.addView(b,new LinearLayout.LayoutParams(0,-2,1));}panel.addView(modes);
            panel.addView(fixedPanel);LinearLayout fixed=compactCard(fixedPanel),fixedEdit=vertical();
            fixed.addView(editHeader("Любая сумма заказа",fixedEdit,"Изменить фиксированный процент"));
            LinearLayout fixedSplit=horizontal();fixedOwner=share(fixedSplit,"Владельцу",link456(),false);fixedWorker=share(fixedSplit,"Мастеру",GREEN,true);fixed.addView(fixedSplit);fixedBar=bar(fixed);
            exact=commissionField4271(fixedEdit,"Владельцу, %",commissionNumber4271(initial));fixedEdit.setVisibility(View.GONE);fixed.addView(fixedEdit);
            panel.addView(tierPanel);tierPanel.addView(tierRows);add=secondary("+ Добавить условие",this::appendTier);add.setTextSize(13);tierPanel.addView(add);
            LinearLayout example=compactCard(panel),amountEdit=vertical(),head=horizontal();
            TextView exampleTitle=text("Проверка расчёта",13,true);head.addView(exampleTitle,new LinearLayout.LayoutParams(0,-2,1));amountLabel=text("",13,true);amountLabel.setTextColor(link456());head.addView(amountLabel);head.addView(editButton(amountEdit,"Изменить сумму примера"),new LinearLayout.LayoutParams(dp(44),dp(44)));example.addView(head);
            amount=commissionField4271(amountEdit,"Чистый доход заказа, ₽","6500");amountEdit.setVisibility(View.GONE);example.addView(amountEdit);applied=muted("",11);example.addView(applied);line454(example);
            LinearLayout split=horizontal();owner=share(split,"Владельцу",link456(),false);worker=share(split,"Мастеру",GREEN,true);example.addView(split);exampleBar=bar(example);
            error=muted("",12);error.setTextColor(RED);error.setVisibility(View.GONE);panel.addView(error);panel.addView(muted("Новые ставки — для незакрытых заказов. Закрытые не пересчитываются.",11));
            if(saved!=null){for(int i=0;i<saved.limits.length;i++)addTier(commissionNumber4271(saved.limits[i]),commissionNumber4271(10000-saved.rates[i]),false);}
            else{addTier("0",commissionNumber4271(initial),false);addTier("",commissionNumber4271(initial),true);}
            watch(exact,this::preview);watch(amount,this::preview);switchMode(flexible);panel.requestFocus();
        }
        LinearLayout compactCard(LinearLayout parent){LinearLayout c=card(parent);c.setPadding(dp(12),dp(4),dp(12),dp(9));GradientDrawable bg=shape(surface,12);bg.setStroke(dp(1),MagicDesign.border(darkMode));c.setBackground(bg);return c;}
        Button editButton(LinearLayout fields,String desc){Button b=secondary("✎",()->{boolean open=fields.getVisibility()!=View.VISIBLE;fields.setVisibility(open?View.VISIBLE:View.GONE);if(!open){fields.clearFocus();panel.requestFocus();hideEditorKeyboard();}});b.setContentDescription(desc);b.setTextSize(19);b.setMinHeight(dp(44));b.setMinimumWidth(0);b.setPadding(0,0,0,0);b.setBackgroundColor(Color.TRANSPARENT);b.setTextColor(link456());return b;}
        LinearLayout editHeader(String title,LinearLayout fields,String desc){LinearLayout h=horizontal();h.addView(text(title,13,true),new LinearLayout.LayoutParams(0,-2,1));h.addView(editButton(fields,desc),new LinearLayout.LayoutParams(dp(44),dp(44)));return h;}
        TextView share(LinearLayout row,String label,int color,boolean right){LinearLayout col=vertical();col.setGravity(right?Gravity.END:Gravity.START);TextView value=text("—",20,true);value.setTextColor(color);col.addView(value);col.addView(muted(label,11));row.addView(col,new LinearLayout.LayoutParams(0,-2,1));return value;}
        View[] bar(LinearLayout parent){LinearLayout b=horizontal();b.setBackground(shape(studioSecondary423(),4));View left=new View(MainActivity.this),right=new View(MainActivity.this);left.setBackground(shape(link456(),4));right.setBackground(shape(GREEN,4));b.addView(left,new LinearLayout.LayoutParams(0,dp(5),1));b.addView(right,new LinearLayout.LayoutParams(0,dp(5),1));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(5));lp.topMargin=dp(5);parent.addView(b,lp);return new View[]{left,right};}
        void paintBar(View[] b,int ownerBp){b[0].setLayoutParams(new LinearLayout.LayoutParams(0,dp(5),ownerBp));b[1].setLayoutParams(new LinearLayout.LayoutParams(0,dp(5),10000-ownerBp));}
        void clearBar(View[] b){b[0].setLayoutParams(new LinearLayout.LayoutParams(0,dp(5),0));b[1].setLayoutParams(new LinearLayout.LayoutParams(0,dp(5),0));}
        void hideEditorKeyboard(){InputMethodManager manager=(InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);if(manager!=null&&panel.getWindowToken()!=null)manager.hideSoftInputFromWindow(panel.getWindowToken(),0);}
        void watch(EditText e,Runnable action){e.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){action.run();}public void afterTextChanged(Editable e){}});}
        void switchMode(boolean value){if(flexible!=value){panel.requestFocus();hideEditorKeyboard();}flexible=value;fixedPanel.setVisibility(value?View.GONE:View.VISIBLE);tierPanel.setVisibility(value?View.VISIBLE:View.GONE);fixedMode.setBackground(shape(value?studioSecondary423():surface,9));fixedMode.setTextColor(value?MUTED:link456());tierMode.setBackground(shape(value?surface:studioSecondary423(),9));tierMode.setTextColor(value?link456():MUTED);preview();}
        void appendTier(){if(cards.size()>=10){toast("Не более 10 условий");return;}String rate=cards.get(cards.size()-1).rate.getText().toString();addTier("",rate,true);preview();}
        void addTier(String from,String ownerRate,boolean open){TierCard t=new TierCard(cards.isEmpty(),from,ownerRate,open);cards.add(t);watch(t.threshold,this::preview);watch(t.rate,this::preview);if(t.upper!=null)watch(t.upper,()->{if(cards.size()<2)return;EditText next=cards.get(1).threshold;String value=t.upper.getText().toString();if(!value.equals(next.getText().toString()))next.setText(value);});}
        final class TierCard {
            final LinearLayout block,fields;final TextView range,ownerPct,workerPct;final EditText threshold,rate,upper;final View[] shares;final Button remove;
            TierCard(boolean first,String from,String ownerRate,boolean open){block=compactCard(tierRows);fields=vertical();LinearLayout h=horizontal();range=text("",13,true);h.addView(range,new LinearLayout.LayoutParams(0,-2,1));h.addView(editButton(fields,"Изменить условие"),new LinearLayout.LayoutParams(dp(44),dp(44)));block.addView(h);
                LinearLayout split=horizontal();ownerPct=share(split,"Владельцу",link456(),false);workerPct=share(split,"Мастеру",GREEN,true);block.addView(split);shares=bar(block);
                LinearLayout inputs=horizontal(),a=vertical(),b=vertical();threshold=commissionField4271(first?vertical():a,"Порог, ₽",from);threshold.setHint("Введите сумму");if(first){threshold.setEnabled(false);upper=commissionField4271(a,"До, ₽","");upper.setHint("Введите сумму");}else upper=null;rate=commissionField4271(b,"Владельцу, %",ownerRate);LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(0,-2,1);ap.rightMargin=dp(8);inputs.addView(a,ap);inputs.addView(b,new LinearLayout.LayoutParams(0,-2,1));fields.addView(inputs);
                remove=secondary("Удалить условие",()->{if(cards.size()<=2||cards.indexOf(this)<=0)return;cards.remove(this);tierRows.removeView(block);panel.requestFocus();hideEditorKeyboard();preview();});remove.setTextColor(RED);fields.addView(remove);fields.setVisibility(open?View.VISIBLE:View.GONE);block.addView(fields);}
        }
        JSONObject terms() throws JSONException {if(!flexible)return new JSONObject().put("mode","NET_PERCENT").put("bp",10000-commissionInput427(exact.getText().toString())).put("fixed",0);
            JSONArray tiers=new JSONArray();long previous=-1;for(int i=0;i<cards.size();i++){TierCard t=cards.get(i);long from=commissionMoneyInput4271(t.threshold.getText().toString());if((i==0&&from!=0)||from<=previous)throw new IllegalArgumentException("Пороги должны строго возрастать");previous=from;tiers.put(new JSONObject().put("from",from).put("bp",10000-commissionInput427(t.rate.getText().toString())));}JSONObject t=new JSONObject().put("mode","NET_TIERS").put("bp",0).put("fixed",0).put("tiers",tiers);tfTerms(t);return t;}
        void showRate(TextView left,TextView right,View[] bars,String input){try{int bp=commissionInput427(input);left.setText(percent427(bp));right.setText(percent427(10000-bp));paintBar(bars,bp);}catch(Exception ex){left.setText("—");right.setText("—");clearBar(bars);}}
        void showError(String msg){error.setText(msg);error.setVisibility(msg.isEmpty()?View.GONE:View.VISIBLE);}
        void preview(){showRate(fixedOwner,fixedWorker,fixedBar,exact.getText().toString());if(cards.size()>1){EditText upper=cards.get(0).upper;String next=cards.get(1).threshold.getText().toString();if(!next.equals(upper.getText().toString()))upper.setText(next);}for(int i=0;i<cards.size();i++){TierCard t=cards.get(i);t.remove.setVisibility(i>0&&cards.size()>2?View.VISIBLE:View.GONE);showRate(t.ownerPct,t.workerPct,t.shares,t.rate.getText().toString());try{long from=commissionMoneyInput4271(t.threshold.getText().toString());String desc=i==0?"До "+tfMoney(commissionMoneyInput4271(cards.get(1).threshold.getText().toString())):"От "+tfMoney(from)+(i+1<cards.size()?" до "+tfMoney(commissionMoneyInput4271(cards.get(i+1).threshold.getText().toString())):"");t.range.setText(desc);}catch(Exception ex){t.range.setText(i==0?"Начальный диапазон":"Условие "+(i+1)+" · укажите порог");}}add.setEnabled(cards.size()<10);
            try{amountLabel.setText(tfMoney(commissionMoneyInput4271(amount.getText().toString())));}catch(Exception ex){amountLabel.setText("—");}
            try{TeamFinance496.Terms t=tfTerms(terms());long sum=commissionMoneyInput4271(amount.getText().toString()),w=t.reward(sum,0,null);int rate=t.rate(sum,0);applied.setText("Ставка владельца: "+percent427(10000-rate));owner.setText(tfMoney(sum-w));worker.setText(tfMoney(w));paintBar(exampleBar,10000-rate);showError("");}catch(Exception ex){applied.setText("Ставка владельца: —");owner.setText("—");worker.setText("—");clearBar(exampleBar);showError("Проверьте сумму, проценты (0–100%) и возрастающие пороги.");}}
    }
    private void commissionDialog427(String master,String name){
        if(!cloudOwner48||!cloudAllowed48)return;DocumentSnapshot profile=profiles495.get(master);if(profile!=null&&archived4241(profile)){toast("Мастер в корзине");return;}final String account=uid48;JSONObject existing=currentCommission427(tfState(),master);
        final CommissionEditor4271 editor;try{editor=new CommissionEditor4271(name,existing);}catch(Exception ex){toast("Не удалось открыть условия");return;}
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(false);scroll.addView(editor.panel);AlertDialog dialog=dialog4().setTitle("Процент от заказов").setView(scroll).setNegativeButton("Отмена",null).setPositiveButton("Сохранить",null).create();dialog.show();if(dialog.getWindow()!=null)dialog.getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{if(!cloudOwner48||!cloudAllowed48||!account.equals(uid48)||isDestroyed())return;try{JSONObject terms=editor.terms();if(saveCommission427(master,terms)){dialog.dismiss();render();}}catch(Exception e){editor.showError("Проверьте проценты (0–100%) и возрастающие пороги.");}});
    }
    private boolean saveCommission427(String master,JSONObject next){
        if(!cloudOwner48||!cloudAllowed48||master.isEmpty())return false;DocumentSnapshot profile=profiles495.get(master);if(profile!=null&&archived4241(profile)){toast("Мастер в корзине");return false;}
        if(!hasInternet48()||!ownerSyncReady491||ownerSyncBusy491||ownerSyncConflict491||teamApplyBusy494||!pendingCloud491.isEmpty()||deferredOrders491!=null){toast("Сначала завершите синхронизацию заказов");return false;}
        if(tfCloudBusy496||!sha48(tfState().toString()).equals(prefs().getString("tfCloudHash496",""))){tfSyncLedger496();toast("Синхронизация финансов. Повторите сохранение после её завершения");return false;}
        try{tfTerms(next);JSONObject state=tfReconcile(),old=currentCommission427(state,master);if(old!=null&&old.toString().equals(next.toString())){toast("Условия не изменились");return true;}
            JSONObject history=tfObject(state,"commissionHistory427");JSONArray versions=history.optJSONArray(master);if(versions==null){versions=new JSONArray();versions.put(new JSONObject().put("from",0L).put("terms",old==null?JSONObject.NULL:new JSONObject(old.toString())));history.put(master,versions);}
            JSONObject frozen=tfObject(state,"frozen"),legacy=tfObject(state,"legacy");for(int i=0;i<orders.length();i++){JSONObject o=orders.optJSONObject(i);if(o==null||!master.equals(tfMaster(o))||!(completed458(o)||refused(o)))continue;JSONObject f=frozen.optJSONObject(tfOrder(o));if(f==null||!master.equals(f.optString("master")))legacy.put(tfOrder(o),true);}
            long stamp=System.currentTimeMillis();if(versions.length()>0)stamp=Math.max(stamp,versions.getJSONObject(versions.length()-1).optLong("from")+1);versions.put(new JSONObject().put("from",stamp).put("terms",new JSONObject(next.toString())));tfObject(state,"terms").put(master,next);
            tfCommit(tfReconcileState(state));invalidate473();tfNextPublish496=0;tfSyncLedger496();toast("Условия сохранены · синхронизация");return true;
        }catch(Exception e){log36("commission4271",e);toast("Не удалось сохранить условия");return false;}
    }
    private JSONObject closingTerms427(JSONObject state,JSONObject o,String master){
        JSONObject history=state.optJSONObject("commissionHistory427");JSONArray versions=history==null?null:history.optJSONArray(master);if(versions==null)return currentCommission427(state,master);
        long closed=o.optLong("completedAt",0);if(closed<=0)return null;
        for(int i=versions.length()-1;i>=0;i--){JSONObject entry=versions.optJSONObject(i);if(entry!=null&&entry.optLong("from",Long.MAX_VALUE)<=closed)return entry.optJSONObject("terms");}return null;
    }
    private View masterIconBadge424(int kind){FrameLayout tile=new FrameLayout(this);tile.setBackground(shape(studioSecondary423(),8));tile.addView(new MasterIcon424(kind,link456()),new FrameLayout.LayoutParams(dp(17),dp(17),Gravity.CENTER));tile.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);return tile;}
    private void masterInfo424(LinearLayout parent,int kind,String label,String value,boolean link){
        if(value==null||value.trim().isEmpty())return;
        if(parent.getChildCount()>0){View rule=new View(this);rule.setBackgroundColor(Studio423.blend(surface,MUTED,16));LinearLayout.LayoutParams ruleLp=new LinearLayout.LayoutParams(-1,dp(1));ruleLp.leftMargin=dp(34);parent.addView(rule,ruleLp);}
        LinearLayout row=horizontal();row.setMinimumHeight(dp(33));row.setPadding(0,dp(3),0,dp(3));row.addView(masterIconBadge424(kind),new LinearLayout.LayoutParams(dp(26),dp(26)));TextView key=muted(label,12);key.setPadding(dp(8),0,dp(5),0);row.addView(key,new LinearLayout.LayoutParams(0,-2,1));TextView v=text(value,13,false);v.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);if(link)v.setTextColor(link456());v.setBreakStrategy(android.text.Layout.BREAK_STRATEGY_SIMPLE);row.addView(v,new LinearLayout.LayoutParams(0,-2,1.35f));parent.addView(row,new LinearLayout.LayoutParams(-1,-2));
    }
    private final class MasterWave424 extends android.graphics.drawable.Drawable {
        private final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
        @Override public void draw(Canvas c){android.graphics.Rect b=getBounds();float w=b.width(),h=b.height();if(w<=0||h<=0)return;c.save();c.translate(b.left,b.top);pen.setColor(Studio423.blend(BG,BLUE,darkMode?8:6));Path path=new Path();path.moveTo(0,h*.62f);path.cubicTo(w*.30f,h*.18f,w*.49f,h*.97f,w*.77f,h*.47f);path.quadTo(w*.91f,h*.22f,w,h*.28f);path.lineTo(w,h);path.lineTo(0,h);path.close();c.drawPath(path,pen);c.restore();}
        @Override public void setAlpha(int a){pen.setAlpha(a);}
        @Override public void setColorFilter(android.graphics.ColorFilter f){pen.setColorFilter(f);}
        @Override public int getOpacity(){return android.graphics.PixelFormat.TRANSLUCENT;}
    }
    private final class MasterIcon424 extends View {
        final int kind,color;final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
        MasterIcon424(int k,int co){super(MainActivity.this);kind=k;color=co;setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);}
        @Override protected void onDraw(Canvas c){super.onDraw(c);c.save();float z=Math.min(getWidth(),getHeight())/24f;c.translate((getWidth()-24*z)/2f,(getHeight()-24*z)/2f);c.scale(z,z);pen.setColor(color);pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(1.7f);pen.setStrokeCap(Paint.Cap.ROUND);pen.setStrokeJoin(Paint.Join.ROUND);Path q=new Path();switch(kind){
            case 0:c.drawRoundRect(3,5,21,19,2,2,pen);q.moveTo(4,7);q.lineTo(12,13);q.lineTo(20,7);c.drawPath(q,pen);break;
            case 1:q.moveTo(5,3);q.lineTo(9,3);q.lineTo(11,8);q.lineTo(8,10);q.quadTo(10,15,14,16);q.lineTo(16,13);q.lineTo(21,15);q.lineTo(21,19);q.quadTo(20,22,16,21);q.quadTo(3,17,3,6);q.close();c.drawPath(q,pen);break;
            case 2:q.moveTo(12,3);q.lineTo(22,8);q.lineTo(12,13);q.lineTo(2,8);q.close();q.moveTo(3,12);q.lineTo(12,17);q.lineTo(21,12);q.moveTo(3,16);q.lineTo(12,21);q.lineTo(21,16);c.drawPath(q,pen);break;
            case 3:c.drawRoundRect(3,4,21,18,4,4,pen);c.drawLine(7,18,5,22,pen);c.drawLine(5,22,12,18,pen);for(int x=8;x<=16;x+=4)c.drawPoint(x,11,pen);break;
            case 4:c.drawCircle(7,7,3,pen);c.drawCircle(17,17,3,pen);c.drawLine(5,19,19,5,pen);break;
            case 5:c.drawRoundRect(3,5,21,21,2,2,pen);c.drawLine(7,3,7,8,pen);c.drawLine(17,3,17,8,pen);c.drawLine(3,10,21,10,pen);break;
            case 6:q.moveTo(12,2);q.lineTo(21,6);q.lineTo(21,12);q.quadTo(21,18,12,22);q.quadTo(3,18,3,12);q.lineTo(3,6);q.close();c.drawPath(q,pen);c.drawLine(12,8,12,15,pen);break;
            case 7:pen.setStrokeWidth(3);c.drawLine(5,20,5,13,pen);c.drawLine(12,20,12,8,pen);c.drawLine(19,20,19,3,pen);break;
            case 8:c.drawOval(8,3,22,9,pen);c.drawLine(8,6,8,9,pen);c.drawLine(22,6,22,15,pen);c.drawArc(8,7,22,13,0,180,false,pen);c.drawArc(8,12,22,18,0,90,false,pen);c.drawOval(2,10,15,16,pen);c.drawLine(2,13,2,19,pen);c.drawLine(15,13,15,19,pen);c.drawArc(2,13,15,19,0,180,false,pen);c.drawArc(2,16,15,22,0,180,false,pen);break;
            case 9:q.moveTo(3,7);q.lineTo(7,7);q.lineTo(9,4);q.lineTo(15,4);q.lineTo(17,7);q.lineTo(21,7);q.lineTo(21,20);q.lineTo(3,20);q.close();c.drawPath(q,pen);c.drawCircle(12,13,3.5f,pen);break;
        }c.restore();}
    }
    private void drawEdit496(LinearLayout p,DocumentSnapshot u){p.removeAllViews();LinearLayout c=card(p);String[] keys={"displayName495","phone495","specialty495","note495"},labels={"Имя","Телефон","Специализация","Примечание"};EditText[] fields=new EditText[4];for(int i=0;i<4;i++){c.addView(muted(labels[i],13));fields[i]=new EditText(this);styleInput(fields[i]);fields[i].setText(field495(u,keys[i]));fields[i].setHint(labels[i]);c.addView(fields[i]);if(i<3)line452(c);}final String account=uid48,route=settings39;Button save=button("Сохранить",()->{if(!teamAlive496(account,route,p))return;Map<String,Object> data=new HashMap<>();for(int i=0;i<4;i++){String value=fields[i].getText().toString().trim();if(value.length()>2000){toast("Слишком длинное поле");return;}if(i==0&&virtual4312(u)&&!MagicVirtualMaster4312.validName(value)){toast("Укажи имя (1–120 символов)");return;}data.put(keys[i],value);}u.getReference().update(data).addOnCompleteListener(t->{if(teamAlive496(account,route,p)){toast(t.isSuccessful()?"Профиль сохранён":"Не удалось сохранить");if(t.isSuccessful())onBackPressed();}});});p.addView(save);}
    private void drawLicense496(LinearLayout p,DocumentSnapshot l){p.removeAllViews();boolean active="active".equals(l.getString("status"));long expiry=expiryMillis495(l);LinearLayout hero=card(p);pearl496(hero);TextView st=center456(active?(expiry>System.currentTimeMillis()?"Активна":"Срок истёк"):"Заблокирована",23,true);st.setTextColor(active&&expiry>System.currentTimeMillis()?GREEN:RED);hero.addView(st);hero.addView(center456(Math.max(0,(long)Math.ceil((expiry-System.currentTimeMillis())/86400000.0))+" дн.",32,true));hero.addView(center456("До "+expiry495(l),13,false));LinearLayout c=card(p);c.addView(text("Продление лицензии",17,true));LinearLayout row=horizontal();for(int days:new int[]{7,30,90}){Button b=secondary("+"+days,()->extend496(l,days));row.addView(b,new LinearLayout.LayoutParams(0,-2,1));}c.addView(row);c.addView(action453("Установить дату окончания ›",()->{Calendar cal=Calendar.getInstance();new DatePickerDialog(this,(v,y,m,day)->{Calendar end=Calendar.getInstance();end.clear();end.set(y,m,day,23,59,59);if(end.getTimeInMillis()<=System.currentTimeMillis()){toast("Выбери будущую дату");return;}licenseUpdate495(l,"expiresAt",new Timestamp(end.getTime()));},cal.get(Calendar.YEAR),cal.get(Calendar.MONTH),cal.get(Calendar.DAY_OF_MONTH)).show();}));line452(c);c.addView(action453("Права доступа ›",()->permissionsDialog48(l)));Button block=secondary(active?"Заблокировать доступ":"Разблокировать",()->dialog4().setTitle(active?"Заблокировать мастера?":"Восстановить доступ?").setNegativeButton("Отмена",null).setPositiveButton("Подтвердить",(a,b)->licenseUpdate495(l,"status",active?"blocked":"active")).show());block.setTextColor(active?RED:GREEN);p.addView(block);}
    private void extend496(DocumentSnapshot l,int days){final String account=uid48;db48.runTransaction(tx->{DocumentSnapshot current=tx.get(l.getReference());Timestamp old=current.getTimestamp("expiresAt");long base=Math.max(System.currentTimeMillis(),old==null?0:old.toDate().getTime());tx.update(l.getReference(),"expiresAt",new Timestamp(new Date(base+TimeUnit.DAYS.toMillis(days))));return null;}).addOnCompleteListener(t->{if(adminAlive495(account)){toast(t.isSuccessful()?"Лицензия продлена":"Не удалось продлить");render();}});}
    private void drawRights496(LinearLayout p,DocumentSnapshot l){p.removeAllViews();String[] keys={"ordersEdit","editStatus495","editProblem495","editNotes495","clientsView","tfEarn496","tfViewPrice496","tfViewCost496","tfEditPrice496","tfEditCost496"};String[] captions={"Редактировать назначенные заявки","Изменять статус","Редактировать неисправность","Проделанные работы и комментарии","Просматривать карточки клиентов","Просмотр собственного заработка","Просмотр стоимости заказа","Просмотр расходов заказа","Изменение стоимости заказа","Изменение расходов заказа"};Map<String,Boolean> old=rights493(l);Switch[] toggles=new Switch[keys.length];LinearLayout c=card(p);c.addView(text("Работа с заявками",17,true));for(int i=0;i<keys.length;i++){Switch sw=new Switch(this);sw.setText(captions[i]);sw.setTextSize(15);sw.setTextColor(DARK);sw.setPadding(0,dp(8),0,dp(8));sw.setMinimumHeight(dp(52));sw.setChecked(Boolean.TRUE.equals(old.get(keys[i])));toggles[i]=sw;c.addView(sw,new LinearLayout.LayoutParams(-1,-2));if(i<keys.length-1)line452(c);}p.addView(button("Сохранить права доступа",()->{Map<String,Object> data=new HashMap<>();for(String key:RIGHTS48)data.put(key,false);for(int i=0;i<keys.length;i++)data.put(keys[i],toggles[i].isChecked());licenseUpdate495(l,"permissions",data);}));}
    private void licenseUpdate495(DocumentSnapshot l,String key,Object value){if(!cloudOwner48||!cloudAllowed48)return;final String account=uid48;l.getReference().update(key,value).addOnCompleteListener(t->{if(adminAlive495(account)){toast(t.isSuccessful()?"Изменения сохранены":"Ошибка сохранения");render();}});}
    // 4.9 / этап I: только первоначальный импорт. Никакой фоновой перезаписи
    // существующей локальной базы данными сервера на этом этапе нет.
    private boolean importing49;
    private static final class ImportItem49 {
        final DocumentReference ref;
        final Map<String,Object> data;
        ImportItem49(DocumentReference r,Map<String,Object> d){ref=r;data=d;}
    }
    private DocumentReference ownerState49(){
        return db48.collection("ownerData").document(uid48).collection("meta").document("state");
    }
    private String deviceId49(){
        String id=prefs().getString("cloudDevice49","");
        if(!id.isEmpty())return id;
        id=UUID.randomUUID().toString();
        if(!prefs().edit().putString("cloudDevice49",id).commit())throw new IllegalStateException("Не удалось записать идентификатор устройства");
        return id;
    }

    // 4.9.1: очередь несинхронизированных изменений хранится отдельно от JSON базы.
    // Серверные версии проверяются транзакциями: более старые записи не затирают новые.
    private ListenerRegistration ownerOrders491,ownerExpenses491,ownerClients491;
    private final Map<String,String> lastLocal491=new HashMap<>();
    private final LinkedHashMap<String,Long> pendingCloud491=new LinkedHashMap<>();
    private final Map<String,Long> versionsCloud491=new HashMap<>();
    private final Set<String> conflicts435=new HashSet<>();
    // A failed record must not monopolize the owner queue. Cooldowns are transient, not data.
    private final Map<String,Long> retryAt4151=new HashMap<>();
    private final Map<String,Integer> retryCount4151=new HashMap<>();
    private void postpone4151(String key,String message){
        int n=Math.min(5,retryCount4151.getOrDefault(key,0)+1);
        retryCount4151.put(key,n);
        retryAt4151.put(key,android.os.SystemClock.elapsedRealtime()+Math.min(300000L,15000L*(1L<<(n-1))));
        ownerSyncMessage491=message;refreshSyncLabel491();
        cloudHandler48.post(()->sendPending491());
    }
    private final Map<String,String> bases435=new HashMap<>();
    private boolean resolving435;
    private boolean hasConflict435(){return ownerSyncConflict491||!conflicts435.isEmpty();}
    private boolean applyingCloud491,baselineReady491,ownerSyncReady491,ownerSyncBusy491,ownerSyncConflict491;
    private boolean initialOrders491,initialExpenses491,initialClients491,ownerSameDevice491;
    private String ownerSyncMessage491="Ожидание соединения",syncOwnerUid491="";
    private TextView syncStatusLabel491;
    private void refreshSyncLabel491(){
        syncLog434();
        if(syncStatusLabel491!=null)syncStatusLabel491.setText("Состояние: "+ownerSyncMessage491+". Ожидают отправки: "+pendingCloud491.size());
    }
    private final Runnable ownerPulse491=new Runnable(){@Override public void run(){
        if(!cloudOwner48||!cloudAllowed48||!localReady48||isFinishing())return;
        if(!hasInternet48()){ownerSyncMessage491="Без интернета · изменения сохранены локально";refreshSyncLabel491();cloudHandler48.postDelayed(this,20000);return;}
        if(ownerOrders491==null&&!ownerSyncStarting491&&!ownerSyncConflict491)startOwnerSync491();
        applyDeferred491();sendPending491();startOwnerTeam494();processOwnerTeam494();cloudHandler48.postDelayed(this,20000);
    }};
    private Map<String,String> currentLocal491(){
        HashMap<String,String> map=new HashMap<>();
        for(int i=0;i<orders.length();i++){
            JSONObject o=orders.optJSONObject(i);
            if(o!=null&&!o.optString("cloudId49","").isEmpty())map.put("o:"+o.optString("cloudId49"),o.toString());
        }
        for(int i=0;i<expenses.length();i++){
            JSONObject o=expenses.optJSONObject(i);
            if(o!=null&&!o.optString("cloudId49","").isEmpty())map.put("e:"+o.optString("cloudId49"),o.toString());
        }
        map.put("c:deletedClients",deletedClients411.toString());
        return map;
    }
    private void baselineLocal491(){
        lastLocal491.clear();lastLocal491.putAll(currentLocal491());baselineReady491=true;
    }
    private void ensureIds491() throws JSONException{
        for(int i=0;i<orders.length();i++){
            JSONObject o=orders.optJSONObject(i);
            if(o!=null&&o.optString("cloudId49","").isEmpty())o.put("cloudId49",UUID.randomUUID().toString());
        }
        for(int i=0;i<expenses.length();i++){
            JSONObject o=expenses.optJSONObject(i);
            if(o!=null&&o.optString("cloudId49","").isEmpty())o.put("cloudId49",UUID.randomUUID().toString());
        }
    }
    private boolean loadQueue491(){
        retryAt4151.clear();retryCount4151.clear();
        pendingCloud491.clear();versionsCloud491.clear();conflicts435.clear();bases435.clear();
        try{
            JSONObject p=new JSONObject(prefs().getString("cloudPending491","{}"));
            Iterator<String> keys=p.keys();while(keys.hasNext()){String k=keys.next();pendingCloud491.put(k,p.getLong(k));}
            JSONObject v=new JSONObject(prefs().getString("cloudRevisions491","{}"));
            keys=v.keys();while(keys.hasNext()){String k=keys.next();versionsCloud491.put(k,v.getLong(k));}
            try{JSONObject b=new JSONObject(prefs().getString("syncBases435","{}"));keys=b.keys();while(keys.hasNext()){String k=keys.next();if(pendingCloud491.containsKey(k))bases435.put(k,b.getString(k));}}catch(Exception ignored){bases435.clear();}
            return true;
        }catch(Exception e){
            log36("syncQueueLoad491",e);
            pendingCloud491.clear();versionsCloud491.clear();conflicts435.clear();bases435.clear();
            ownerSyncMessage491="Повреждена очередь синхронизации. Передача остановлена";
            return false;
        }
    }
    private boolean persistQueue491(){
        try{
            if(!writeQueueToEditor491(prefs().edit()).commit())
                throw new IOException("Не сохранилась очередь");
            return true;
        }catch(Exception e){
            log36("syncQueue491",e);ownerSyncMessage491="Не удалось сохранить очередь. Синхронизация остановлена";
            ownerSyncReady491=false;ownerSyncConflict491=true;
            return false;
        }
    }
    private SharedPreferences.Editor writeQueueToEditor491(SharedPreferences.Editor editor) throws JSONException{
        JSONObject p=new JSONObject(),v=new JSONObject();
        for(Map.Entry<String,Long> e:pendingCloud491.entrySet())p.put(e.getKey(),e.getValue());
        for(Map.Entry<String,Long> e:versionsCloud491.entrySet())v.put(e.getKey(),e.getValue());
        JSONObject b=new JSONObject();for(Map.Entry<String,String> e:bases435.entrySet())if(pendingCloud491.containsKey(e.getKey()))b.put(e.getKey(),e.getValue());
        return editor.putString("cloudPending491",p.toString()).putString("cloudRevisions491",v.toString()).putString("syncBases435",b.toString());
    }
    private void markLocalChanges491(){
        if(!baselineReady491){baselineLocal491();return;}
        Map<String,String> now=currentLocal491();
        for(Map.Entry<String,String> e:now.entrySet()){
            if(!e.getValue().equals(lastLocal491.get(e.getKey()))&&!pendingCloud491.containsKey(e.getKey()))
                {String k=e.getKey();pendingCloud491.put(k,versionsCloud491.getOrDefault(k,0L));if(ownerSyncReady491&&versionsCloud491.containsKey(k)&&lastLocal491.containsKey(k))bases435.put(k,lastLocal491.get(k));}
        }
        for(String key:lastLocal491.keySet()){
            if(!now.containsKey(key)&&!pendingCloud491.containsKey(key))
                {pendingCloud491.put(key,versionsCloud491.getOrDefault(key,0L));if(ownerSyncReady491&&versionsCloud491.containsKey(key))bases435.put(key,lastLocal491.get(key));}
        }
    }
    private void stopOwnerSync491(){
        stopOwnerTeam494();
        if(ownerOrders491!=null){ownerOrders491.remove();ownerOrders491=null;}
        if(ownerExpenses491!=null){ownerExpenses491.remove();ownerExpenses491=null;}
        if(ownerClients491!=null){ownerClients491.remove();ownerClients491=null;}
        cloudHandler48.removeCallbacks(ownerPulse491);
        ownerSyncReady491=false;ownerSyncBusy491=false;
        ownerSyncStarting491=false;
        initialOrders491=initialExpenses491=initialClients491=false;
        deferredOrders491=null;deferredExpenses491=null;deferredClients491=null;
    }
    private boolean ownerSyncStarting491;
    private QuerySnapshot deferredOrders491,deferredExpenses491;
    private DocumentSnapshot deferredClients491;
    private void startOwnerSync491(){
        if(!cloudOwner48||!cloudAllowed48||!localReady48||ownerSyncConflict491||ownerSyncStarting491||ownerOrders491!=null||!hasInternet48())return;
        ownerSyncStarting491=true;
        final String account=uid48;
        if(!account.equals(syncOwnerUid491)){
            syncOwnerUid491=account;baselineReady491=false;
            lastLocal491.clear();
            if(!loadQueue491()){ownerSyncStarting491=false;ownerSyncConflict491=true;return;}
        }
        if(!baselineReady491)baselineLocal491();
        ownerState49().get(Source.SERVER).addOnCompleteListener(t->{
            ownerSyncStarting491=false;
            if(!cloudOwner48||!cloudAllowed48||!account.equals(uid48))return;
            DocumentSnapshot state=t.isSuccessful()?t.getResult():null;
            if(state==null||!state.exists()||!"ready".equals(state.getString("phase"))){
                ownerSyncMessage491="Перенос не подтверждён или нет соединения";refreshSyncLabel491();return;
            }
            ownerSameDevice491=deviceId49().equals(state.getString("device"));
            prefs().edit().putBoolean("cloudImported49",true).apply();
            ownerSyncMessage491="Подключаем обновления…";
            refreshSyncLabel491();
            DocumentReference base=db48.collection("ownerData").document(account);
            ownerOrders491=base.collection("orders").addSnapshotListener(MetadataChanges.INCLUDE,(snap,error)->{
                if(!cloudOwner48||!account.equals(uid48))return;
                if(error!=null){ownerSyncMessage491="Ошибка получения заказов";refreshSyncLabel491();return;}
                if(snap==null||snap.getMetadata().isFromCache())return;
                NotificationWorker.observe(this,account,true,snap);deferredOrders491=snap;applyDeferred491();openNotice4972(getIntent());
            });
            ownerExpenses491=base.collection("expenses").addSnapshotListener(MetadataChanges.INCLUDE,(snap,error)->{
                if(!cloudOwner48||!account.equals(uid48))return;
                if(error!=null){ownerSyncMessage491="Ошибка получения расходов";refreshSyncLabel491();return;}
                if(snap==null||snap.getMetadata().isFromCache())return;
                deferredExpenses491=snap;applyDeferred491();
            });
            ownerClients491=base.collection("meta").document("deletedClients").addSnapshotListener(MetadataChanges.INCLUDE,(snap,error)->{
                if(!cloudOwner48||!account.equals(uid48))return;
                if(error!=null){ownerSyncMessage491="Ошибка получения карточек клиентов";refreshSyncLabel491();return;}
                if(snap==null||snap.getMetadata().isFromCache())return;
                deferredClients491=snap;applyDeferred491();
            });
            cloudHandler48.removeCallbacks(ownerPulse491);cloudHandler48.postDelayed(ownerPulse491,20000);
        });
    }
    private long revision491(DocumentSnapshot doc){
        Long n=doc==null?null:doc.getLong("revision");return n==null?0:n;
    }
    private void notePending491(String key,long expected){
        if(!pendingCloud491.containsKey(key))pendingCloud491.put(key,expected);
    }
    private JSONArray mergeArray491(JSONArray local,QuerySnapshot remote,String prefix) throws Exception{
        LinkedHashMap<String,JSONObject> server=new LinkedHashMap<>();
        HashSet<String> removed=new HashSet<>();
        HashSet<String> knownBefore=new HashSet<>(versionsCloud491.keySet());
        HashMap<String,Long> revisions=new HashMap<>();
        boolean first=prefix.equals("o:")?!initialOrders491:!initialExpenses491;
        for(DocumentSnapshot doc:remote.getDocuments()){
            String key=prefix+doc.getId();
            long rev=revision491(doc);
            revisions.put(doc.getId(),rev);
            if(!pendingCloud491.containsKey(key))versionsCloud491.put(key,rev);
            if(Boolean.TRUE.equals(doc.getBoolean("deleted"))){removed.add(doc.getId());continue;}
            String payload=doc.getString("json");
            if(payload==null)throw new IOException("Пустая запись в облаке");
            JSONObject o=new JSONObject(payload);
            if(prefix.equals("o:"))applyLive497(o,doc);
            if(!doc.getId().equals(o.optString("cloudId49")))throw new IOException("Идентификаторы облачной записи расходятся");
            if(o.toString().getBytes("UTF-8").length>900000)throw new IOException("Слишком большая облачная запись");
            server.put(doc.getId(),o);
        }
        JSONArray out=new JSONArray();HashSet<String> seen=new HashSet<>();
        for(int i=0;i<local.length();i++){
            JSONObject old=local.optJSONObject(i);if(old==null)continue;
            String id=old.optString("cloudId49","");String key=prefix+id;
            if(id.isEmpty()){out.put(old);continue;}
            if(!seen.add(id))throw new IOException("Повторяющийся облачный идентификатор");
            if(pendingCloud491.containsKey(key)){out.put(old);continue;}
            if(removed.contains(id))continue;
            JSONObject incoming=server.get(id);
            if(incoming==null){out.put(old);notePending491(key,versionsCloud491.getOrDefault(key,0L));continue;}
            // Если после импорта 4.9 этот же телефон успел изменить старую
            // запись, сохраняем правку локально при первом подключении.
            // В дальнейшем изменения из облака применяются по ревизии.
            if(ownerSameDevice491&&first&&!knownBefore.contains(key)
                    &&revisions.getOrDefault(id,0L)==0
                    &&!old.toString().equals(incoming.toString())){
                out.put(old);notePending491(key,0);continue;
            }
            out.put(incoming);
        }
        for(Map.Entry<String,JSONObject> e:server.entrySet())if(!seen.contains(e.getKey())&&!pendingCloud491.containsKey(prefix+e.getKey()))out.put(e.getValue());
        return out;
    }
    private void applyDeferred491(){
        if(!cloudOwner48||!cloudAllowed48||!localReady48||editing||dragging471||settling471||applyingCloud491||ownerSyncConflict491||resolving435)return;
        if(deferredOrders491==null&&deferredExpenses491==null&&deferredClients491==null)return;
        // Первый полный снимок всех коллекций нужен до любых отправок.
        if(!initialOrders491&&deferredOrders491==null)return;
        if(!initialExpenses491&&deferredExpenses491==null)return;
        if(!initialClients491&&deferredClients491==null)return;
        boolean changed=false;
        applyingCloud491=true;
        JSONArray originalOrders=orders,originalExpenses=expenses;
        JSONObject originalClients=deletedClients411;
        long originalNextId=nextId;
        int originalNavIndex=detailOrder451;
        Map<String,Long> previousVersions=new HashMap<>(versionsCloud491);
        LinkedHashMap<String,Long> previousPending=new LinkedHashMap<>(pendingCloud491);
        try{
            JSONArray nextOrders=orders,nextExpenses=expenses;
            JSONObject nextDeleted=deletedClients411;
            if(deferredOrders491!=null){
                nextOrders=mergeArray491(orders,deferredOrders491,"o:");
                if(!nextOrders.toString().equals(orders.toString()))changed=true;
            }
            if(deferredExpenses491!=null){
                nextExpenses=mergeArray491(expenses,deferredExpenses491,"e:");
                if(!nextExpenses.toString().equals(expenses.toString()))changed=true;
            }
            if(deferredClients491!=null){
                DocumentSnapshot doc=deferredClients491;
                String incoming=doc.getString("json");
                if(incoming!=null&&!pendingCloud491.containsKey("c:deletedClients")){
                    JSONObject parsed=new JSONObject(incoming);
                    if(!parsed.toString().equals(deletedClients411.toString())){
                        if(ownerSameDevice491&&!initialClients491&&!versionsCloud491.containsKey("c:deletedClients")&&revision491(doc)==0)
                            notePending491("c:deletedClients",0);
                        else {nextDeleted=parsed;changed=true;}
                    }
                }
                versionsCloud491.put("c:deletedClients",revision491(doc));
            }
            long max=0;Set<Long> ids=new HashSet<>();
            for(int i=0;i<nextOrders.length();i++){
                JSONObject o=nextOrders.optJSONObject(i);if(o==null)continue;
                long id=o.optLong("id");
                if(id<=0||id==Long.MAX_VALUE||!ids.add(id))throw new IOException("Некорректный или повторяющийся номер заказа; объединение остановлено");
                max=Math.max(max,id);
            }
            validateBackup(nextOrders);validateExpenses(nextExpenses);
            if(changed){
                // Копия делается именно из СТАРОЙ локальной базы.
                writeLocal36("before-live-491-"+System.currentTimeMillis()+".json");
                long openedNavId=navOrderId466(detailOrder451);
                orders=nextOrders;expenses=nextExpenses;deletedClients411=nextDeleted;
                detailOrder451=navOrderIndex466(openedNavId);
                nextId=Math.max(nextId,max+1);
                save();
            }
            else baselineLocal491();
            if(deferredOrders491!=null){initialOrders491=true;deferredOrders491=null;}
            if(deferredExpenses491!=null){initialExpenses491=true;deferredExpenses491=null;}
            if(deferredClients491!=null){initialClients491=true;deferredClients491=null;}
            persistQueue491();
            if(initialOrders491&&initialExpenses491&&initialClients491&&!ownerSyncConflict491){
                ownerSyncReady491=true;ownerSyncMessage491=conflicts435.isEmpty()?"Подключено к Firebase":"Есть конфликтующие записи";prefs().edit().putLong("syncConfirmed434",System.currentTimeMillis()).apply();
                cloudHandler48.post(()->{sendPending491();startOwnerTeam494();processOwnerTeam494();});
            }
        }catch(Exception e){log36("liveMerge491",e);ownerSyncMessage491="Конфликт данных. Локальная база сохранена";
            orders=originalOrders;expenses=originalExpenses;deletedClients411=originalClients;nextId=originalNextId;detailOrder451=originalNavIndex;
            versionsCloud491.clear();versionsCloud491.putAll(previousVersions);
            pendingCloud491.clear();pendingCloud491.putAll(previousPending);bases435.clear();
            ownerSyncReady491=false;ownerSyncConflict491=true;
        }finally{applyingCloud491=false;refreshSyncLabel491();}
        if(changed&&ownerSyncReady491&&!editing&&!paused473){render();openReminder35(getIntent());}
    }
    private DocumentReference docForKey491(String key){
        DocumentReference base=db48.collection("ownerData").document(uid48);
        if(key.startsWith("o:"))return base.collection("orders").document(key.substring(2));
        if(key.startsWith("e:"))return base.collection("expenses").document(key.substring(2));
        return base.collection("meta").document("deletedClients");
    }
    private void sendPending491(){
        flushOrderChat4140();
        if(!cloudOwner48||!cloudAllowed48||!ownerSyncReady491||ownerSyncBusy491||teamApplyBusy494||ownerSyncConflict491||resolving435||pendingCloud491.isEmpty()||!hasInternet48())return;
        final String account=uid48;
        retryAt4151.keySet().retainAll(pendingCloud491.keySet());retryCount4151.keySet().retainAll(pendingCloud491.keySet());
        long now=android.os.SystemClock.elapsedRealtime();
        String candidate=null;for(String k:pendingCloud491.keySet())if(!conflicts435.contains(k)&&retryAt4151.getOrDefault(k,0L)<=now){candidate=k;break;}if(candidate==null)return;
        final String key=candidate;
        final long baseVersion=pendingCloud491.get(key);
        final String payload=currentLocal491().get(key);
        final long legacyId;
        if(payload!=null)try{
            if(payload.getBytes("UTF-8").length>900000)throw new IOException();
        }catch(Exception e){postpone4151(key,"Документ слишком большой. Сохранён локально; остальные записи продолжают отправку");return;}
        try{legacyId=key.startsWith("o:")&&payload!=null?new JSONObject(payload).getLong("id"):0;}
        catch(Exception e){postpone4151(key,"Некорректный номер заявки. Запись сохранена локально");return;}
        ownerSyncBusy491=true;
        final DocumentReference ref=docForKey491(key);
        final java.util.concurrent.atomic.AtomicBoolean notify274=new java.util.concurrent.atomic.AtomicBoolean(false);
        db48.runTransaction(tx->{
            notify274.set(false);
            DocumentSnapshot existing=tx.get(ref);
            long rev=revision491(existing);
            if(rev!=baseVersion){
                // The previous commit may have succeeded immediately before the process was killed.
                if(baseVersion<Long.MAX_VALUE&&rev==baseVersion+1&&existing.exists()&&existing.get("live497")==null&&existing.get("priceCents496")==null&&existing.get("costCents496")==null&&
                    Boolean.TRUE.equals(existing.getBoolean("deleted"))==(payload==null)&&
                    Objects.equals(existing.getString("json"),payload==null?"":payload)){
                    String target=existing.getString("teamUid");notify274.set(key.startsWith("o:")&&target!=null&&!target.isEmpty()&&pushMaster4312(tx,target));return rev;
                }
                throw new FirebaseFirestoreException("Конфликт версий",FirebaseFirestoreException.Code.ABORTED);
            }
            Map<String,Object> data=new HashMap<>();
            data.put("json",payload==null?"":payload);
            data.put("deleted",payload==null);data.put("revision",rev+1);
            data.put("updatedAt",FieldValue.serverTimestamp());data.put("schema",1);
            if(key.startsWith("o:")){
                if(payload!=null)data.put("legacyId",legacyId);
                try{
                    String prior=existing.exists()?existing.getString("teamUid"):null;
                    JSONObject order=payload==null?null:new JSONObject(payload);
                    String next=order==null||deleted401(order)?"":order.optString("assignedUid493","");
                    if(account.equals(next))next="";
                    boolean notifyMaster=!next.isEmpty()&&pushMaster4312(tx,next);
                    data.put("teamUid",next);
                    String id=key.substring(2);
                    JSONObject beforeHistory=null;
                    if(existing.exists()&&!Boolean.TRUE.equals(existing.getBoolean("deleted"))&&existing.getString("json")!=null){beforeHistory=new JSONObject(existing.getString("json"));applyLive497(beforeHistory,existing);}
                    Map<String,Object> history=ownerHistory410(beforeHistory,order,account,rev+1);
                    if(history!=null){
                        if(!next.isEmpty()){
                            history.put("target274",next);
                            history.put("assignment274",!next.equals(prior));
                            notify274.set(notifyMaster&&(!next.equals(prior)||history.containsKey("changes274")||history.containsKey("priceAfter")||history.containsKey("costAfter")));
                        }
                        tx.set(historyRef410(ref).document("owner_"+(rev+1)),history);
                    }
                    if(prior!=null&&!prior.isEmpty()&&!prior.equals(next))tx.delete(teamRef493(prior,id));
                    if(!next.isEmpty()){tx.set(teamRef493(next,id),projection493(order,account,rev+1));tfWriteOrderViews496(tx,next,id,order,rev+1);}
                }catch(Exception e){throw new FirebaseFirestoreException("Некорректное назначение",FirebaseFirestoreException.Code.INVALID_ARGUMENT);}
            }
            tx.set(ref,data);return rev+1;
        }).addOnCompleteListener(t->{
            ownerSyncBusy491=false;
            if(!cloudOwner48||!account.equals(uid48))return;
            if(!t.isSuccessful()){
                Exception e=t.getException();
                if(e instanceof FirebaseFirestoreException&&((FirebaseFirestoreException)e).getCode()==FirebaseFirestoreException.Code.ABORTED){
                    conflicts435.add(key);
                    ownerSyncMessage491="Конфликт отдельной записи. Остальная очередь продолжает отправку";
                    cloudHandler48.post(()->sendPending491());
                    autoResolve435(key);
                }else {String code=e instanceof FirebaseFirestoreException?((FirebaseFirestoreException)e).getCode().name():"UNKNOWN";postpone4151(key,"Ошибка отправки ("+code+"). Повторим позже");return;}
                refreshSyncLabel491();
                return;
            }
            retryAt4151.remove(key);retryCount4151.remove(key);
            long newRev=t.getResult()==null?baseVersion+1:t.getResult();
            if(notify274.get())ChatPushService413.dispatchOrder274(this,account,account,key.substring(2),"owner_"+newRev);
            versionsCloud491.put(key,newRev);
            String current=currentLocal491().get(key);
            if(Objects.equals(payload,current))pendingCloud491.remove(key);
            else pendingCloud491.put(key,newRev);
            bases435.remove(key);conflicts435.remove(key);
            if(!persistQueue491()){refreshSyncLabel491();return;}
            ownerSyncMessage491=!conflicts435.isEmpty()?"Есть конфликтующие записи":pendingCloud491.isEmpty()?"Все изменения отправлены":"Отправляем изменения…";prefs().edit().putLong("syncConfirmed434",System.currentTimeMillis()).apply();
            refreshSyncLabel491();
            cloudHandler48.post(()->sendPending491());
        });
    }
    private DocumentReference teamRef493(String master,String id){return db48.collection("teamOrders").document(master).collection("orders").document(id);}
    private Map<String,Object> projection493(JSONObject order,String owner,long revision) throws JSONException{
        Map<String,Object> out=new HashMap<>();
        // Explicit allowlist. Do not copy financial fields, calculator, refusal payment or internal metadata.
        for(String k:new String[]{"cloudId49","name","phone","address","type","device","problem","date","status","notes"})out.put(k,order.optString(k,""));
        out.put("legacyId",order.getLong("id"));out.put("createdAtLocal",order.optLong("createdAt",0));out.put("completedAtLocal",order.optLong("completedAt",0));
        out.put("ownerUid",owner);out.put("revision",revision);out.put("updatedAt",FieldValue.serverTimestamp());
        return out;
    }
    
    private void chooseType433(String account,int session,long id,String key,JSONObject order){
        if(!cloudOwner48||!can48("ordersEdit"))return;
        String[] choices={"Выезд на дом","Удалённо","У мастера"};
        dialog4().setTitle("Вид обслуживания").setSingleChoiceItems(choices,Arrays.asList(choices).indexOf(order.optString("type")),(d,w)->{
            d.dismiss();int i=expressIndex431(account,session,id,key);if(i<0||!cloudOwner48||!can48("ordersEdit")){toast("Заказ или права изменились");return;}
            JSONObject old=orders.optJSONObject(i);if(choices[w].equals(old.optString("type")))return;
            try{JSONObject changed=new JSONObject(old.toString());changed.put("type",choices[w]);changed.put("updatedAt",System.currentTimeMillis());orders.put(i,changed);try{save();}catch(Exception e){orders.put(i,old);throw e;}render();toast("Вид обслуживания обновлён");}catch(Exception e){toast("Не удалось сохранить вид обслуживания");}
        }).setNegativeButton("Отмена",null).show();
    }
    private void chooseMaster493(long id){chooseMaster493(id,false);}
    private void chooseMaster493(long id,boolean fromList){
        if(!cloudOwner48||!cloudAllowed48)return;
        if(!prefs().getBoolean("cloudImported49",false)){toast("Сначала выполни первый перенос базы");return;}
        final String account=uid48;final int session=expressSession433;JSONObject order=orders.optJSONObject(navOrderIndex466(id));if(order==null)return;final String key=orderKey432(order);
        if(!hasInternet48()){showMasterChoice493(id,account,cachedMasters493(),session,key,fromList);return;}
        db48.collection("users").get(Source.SERVER).addOnCompleteListener(u->{
            if(!cloudOwner48||expressIndex431(account,session,id,key)<0)return;
            if(!u.isSuccessful()){showMasterChoice493(id,account,cachedMasters493(),session,key,fromList);return;}
            db48.collection("licenses").get(Source.SERVER).addOnCompleteListener(l->{
                if(!cloudOwner48||expressIndex431(account,session,id,key)<0)return;
                if(!l.isSuccessful()){showMasterChoice493(id,account,cachedMasters493(),session,key,fromList);return;}
                Map<String,DocumentSnapshot> licenses=new HashMap<>();for(DocumentSnapshot lic:l.getResult().getDocuments())licenses.put(lic.getId(),lic);
                JSONObject cache=new JSONObject();
                for(DocumentSnapshot user:u.getResult().getDocuments()){
                    if("master".equals(user.getString("role")))profiles495.put(user.getId(),user);if(!"master".equals(user.getString("role"))||!"active".equals(user.getString("status")))continue;
                    DocumentSnapshot lic=licenses.get(user.getString("licenseHash"));
                    if(!assignable4312(user,lic))continue;
                    String label=masterName495(user)+" · "+stats495(user.getId())[0]+" акт.";try{cache.put(user.getId(),label);}catch(JSONException ignored){}
                }
                prefs().edit().putString("teamMasters493",cache.toString()).apply();showMasterChoice493(id,account,cache,session,key,fromList);
            });
        });
    }
    private JSONObject cachedMasters493(){try{return new JSONObject(prefs().getString("teamMasters493","{}"));}catch(Exception e){return new JSONObject();}}
    private void showMasterChoice493(long id,String account,JSONObject masters,int session,String key,boolean fromList){
        if(!cloudOwner48||!can48("ordersEdit")||expressIndex431(account,session,id,key)<0||(!fromList&&(detailOrder451<0||orders.optJSONObject(detailOrder451)==null||orders.optJSONObject(detailOrder451).optLong("id")!=id)))return;
        ArrayList<String> ids=new ArrayList<>(),labels=new ArrayList<>();ids.add("");labels.add("Не назначен (отозвать)");ids.add(account);labels.add("Я сам");
        ArrayList<String> keys=new ArrayList<>();Iterator<String> it=masters.keys();while(it.hasNext())keys.add(it.next());Collections.sort(keys,(a,b)->masters.optString(a).compareToIgnoreCase(masters.optString(b)));
        for(String k:keys){if(archived4241(profiles495.get(k)))continue;ids.add(k);labels.add(masters.optString(k,k)+(virtual4312(profiles495.get(k))?" · виртуальный":""));}
        JSONObject current=orders.optJSONObject(expressIndex431(account,session,id,key));
        dialog4().setTitle(hasInternet48()?"Ответственный мастер":"Ответственный мастер · офлайн").setSingleChoiceItems(labels.toArray(new String[0]),ids.indexOf(current.optString("assignedUid493")),(d,w)->{d.dismiss();assign493(id,account,ids.get(w),labels.get(w).replaceFirst(" · виртуальный$","").replaceFirst(" · [0-9]+ акт\\.$",""),session,key,fromList);}).setNegativeButton("Отмена",null).show();
    }
    private void assign493(long id,String account,String assignee,String name,int session,String key,boolean fromList){
        if(!cloudOwner48||!can48("ordersEdit")||expressIndex431(account,session,id,key)<0){toast("Заказ или права изменились");return;}
        if(archived4241(profiles495.get(assignee))){toast("Мастер находится в корзине");return;}
        for(int i=0;i<orders.length();i++){
            JSONObject old=orders.optJSONObject(i);if(old==null||old.optLong("id")!=id||deleted401(old))continue;
            if(assignee.equals(old.optString("assignedUid493")))return;
            try{JSONObject changed=new JSONObject(old.toString());changed.put("assignedUid493",assignee);changed.put("assignedName493",assignee.isEmpty()?"":name);changed.put("updatedAt",System.currentTimeMillis());orders.put(i,changed);
                try{save();}catch(Exception e){orders.put(i,old);throw e;}
                if(!fromList)detailOrder451=i;render();toast("Назначение сохранено. Будет отправлено при синхронизации.");
            }catch(Exception e){toast("Не удалось сохранить назначение");}return;
        }
    }
        // 4.9.4: a master submits a limited edit request, never writes the private owner JSON.
    // The owner's online client applies the request and its projection in one transaction.
    private static final String TEAM_QUEUE494="teamPending494";
    private static final int TEAM_TEXT494=16000;
    private boolean masterBusy494,teamApplyBusy494;
    private int teamEpoch494,ownerTeamEpoch494;
    private long nextTeamPoll494;
    private String pollCursor494="";
    private ListenerRegistration ownerTeamListener494;
    private final LinkedHashMap<String,DocumentSnapshot> ownerTeamPending494=new LinkedHashMap<>();
    private JSONObject teamQueue494() throws JSONException{return new JSONObject(prefs().getString(TEAM_QUEUE494,"{}"));}
    private String readQueueScope480,readQueueRaw480;private JSONObject readQueue480;
    private JSONObject readTeamEntry480(String id){try{String raw=prefs().getString(TEAM_QUEUE494,"{}");if(readQueue480==null||!Objects.equals(readQueueScope480,scopedPrefs48)||!Objects.equals(readQueueRaw480,raw)){readQueue480=new JSONObject(raw);readQueueScope480=scopedPrefs48;readQueueRaw480=raw;}return readQueue480.optJSONObject(id);}catch(Exception e){readQueue480=null;log36("teamQueue494",e);return null;}}
    private JSONObject teamEntry494(String id){try{return teamQueue494().optJSONObject(id);}catch(Exception e){log36("teamQueue494",e);return null;}}
    private int teamIndex494(String id){for(int i=0;i<orders.length();i++){JSONObject o=orders.optJSONObject(i);if(o!=null&&id.equals(o.optString("cloudId49")))return i;}return -1;}
    private boolean validStatus494(String before,String after){
        if(!Arrays.asList(statuses).contains(after))return false;
        if(before.equals(after))return true;
        if("Отменён".equals(before)||"Отказ от ремонта".equals(before))return false;
        return !"Отменён".equals(after)&&!"Отказ от ремонта".equals(after);
    }
    private void overlayTeam494(JSONObject order,JSONObject patch) throws JSONException{
        String status=patch.getString("status");
        if(!status.equals(order.optString("status"))){recordStatus(order,status);if("Выполнен".equals(status))order.put("completedAt",patch.getLong("changedAtLocal"));}
        order.put("problem",patch.getString("problem"));order.put("notes",patch.getString("notes"));
    }
    private String teamState494(JSONObject q){if(q==null)return "Назначено вам";switch(q.optString("state")){case "rejected":return "Изменения не приняты. Откройте черновик и проверьте актуальные данные.";case "accepted":return "Сохранено в Firebase · обновляем карточку";case "sent":return "Перенос сохранённой правки в Live Sync";case "sending":return "Синхронизация с Firebase…";default:return !q.optBoolean("direct497")&&(q.has("priceCents496")||q.has("costCents496"))?"Финансовая правка в очереди":"Изменения сохранены · ожидают отправки";}}
    
    private void lockForm496(View v){
        v.setEnabled(false);v.setClickable(false);v.setFocusable(false);
        if(v instanceof ViewGroup&&!(v instanceof Spinner)){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++)lockForm496(g.getChildAt(i));}
        else v.setAlpha(0.55f);
    }
    private void lockField496(LinearLayout parent,EditText field){if(field.getParent() instanceof LinearLayout && field.getParent()!=parent)lockForm496((View)field.getParent());else lockForm496(field);}
    private void editTeam494(String id){
        int index=teamIndex494(id);if(index>=0)editOrder(index,null);
    }
    private void saveTeamForm496(String id,String account,long rev,String owner,String s,String p,String n,JSONObject fin){
        if(!account.equals(uid48)||!can48("ordersEdit")||cloudOwner48){hideKeyboard();render();return;}
            if(p.length()>TEAM_TEXT494||n.length()>TEAM_TEXT494){toast("Слишком длинный текст (до 16000 символов в поле)");return;}
            try{
                int current=teamIndex494(id);JSONObject live=orders.optJSONObject(current);if(live==null||live.optLong("teamRevision494",-1)!=rev){hideKeyboard();render();toast("Заявка обновилась. Открой её снова");return;}
                JSONObject queue=teamQueue494();JSONObject prior=queue.optJSONObject(id);if(prior!=null&&!"rejected".equals(prior.optString("state"))&&!"queued".equals(prior.optString("state"))){toast(teamState494(prior));nextTeamPoll494=0;pumpMaster494();return;}
                if(!allowedFields495(cloudRights48,prior!=null?prior.optString("baseStatus",live.optString("status")):live.optString("status"),prior!=null?prior.optString("baseProblem",live.optString("problem")):live.optString("problem"),prior!=null?prior.optString("baseNotes",live.optString("notes")):live.optString("notes"),s,p,n)){toast("Права изменились: открой заявку заново");return;}
                if(!validStatus494(prior!=null&&"queued".equals(prior.optString("state"))?prior.optString("baseStatus"):live.optString("status"),s)){toast("Этот статус меняет владелец");return;}
                JSONObject patch=new JSONObject();patch.put("requestId",account+"_"+UUID.randomUUID());patch.put("ownerUid",owner);patch.put("baseRevision",rev);patch.put("status",s);patch.put("problem",p);patch.put("notes",n);long changedAt499=System.currentTimeMillis();if(prior!=null&&"queued".equals(prior.optString("state"))&&"Выполнен".equals(s)&&"Выполнен".equals(prior.optString("status"))&&!"Выполнен".equals(prior.optString("baseStatus")))changedAt499=prior.optLong("changedAtLocal",changedAt499);patch.put("changedAtLocal",changedAt499);patch.put("state","queued");patch.put("direct497",true);for(String k:TF_EDIT_FIELDS496){if(fin.has(k))patch.put(k,fin.getLong(k));else if(prior!=null&&"queued".equals(prior.optString("state"))&&prior.has(k))patch.put(k,prior.getLong(k));}
                // Preserve base values for rollback if the owner rejects the edit.
                patch.put("baseStatus",live.optString("status"));patch.put("baseProblem",live.optString("problem"));patch.put("baseNotes",live.optString("notes"));patch.put("baseCompletedAt",live.optLong("completedAt",0));
                if(prior!=null&&"queued".equals(prior.optString("state"))){for(String k:new String[]{"baseStatus","baseProblem","baseNotes","baseCompletedAt"})patch.put(k,prior.get(k));}
                JSONArray updated=new JSONArray(orders.toString());overlayTeam494(updated.getJSONObject(current),patch);queue.put(id,patch);
                if(!prefs().edit().putString("orders",updated.toString()).putString(TEAM_QUEUE494,queue.toString()).commit())throw new IOException("Не удалось сохранить очередь");
                orders=updated;groups4=null;invalidate473();hideKeyboard();render();toast("Правка сохранена на телефоне");nextTeamPoll494=0;pumpMaster494();
            }catch(Exception e){log36("teamEdit494",e);toast("Не удалось сохранить изменения");}
    }
    private void restoreTeamBase494(JSONObject o,JSONObject patch) throws JSONException{
        if(o.optLong("teamRevision494",-1)!=patch.optLong("baseRevision",-2))return;
        o.put("status",patch.getString("baseStatus"));o.put("problem",patch.getString("baseProblem"));o.put("notes",patch.getString("baseNotes"));
        long done=patch.optLong("baseCompletedAt",0);if(done>0)o.put("completedAt",done);else o.remove("completedAt");
    }
    private boolean masterCurrent494(String account,int epoch){return !isDestroyed()&&cloudAllowed48&&!cloudOwner48&&account.equals(uid48)&&teamEpoch494==epoch&&localReady48;}
    private void receipt494(String id,String requestId,String state,long resultRevision){
        try{
            JSONObject q=teamQueue494();JSONObject p=q.optJSONObject(id);if(p==null||!requestId.equals(p.optString("requestId")))return;
            if("pending".equals(state)&&"sent".equals(p.optString("state")))return;
            if("rejected".equals(p.optString("state")))return;
            JSONArray replacement=new JSONArray(orders.toString());int i=teamIndex494(id);
            if("rejected".equals(state)){p.put("state","rejected");if(i>=0)restoreTeamBase494(replacement.getJSONObject(i),p);}
            else if("accepted".equals(state)){if(i<0||replacement.getJSONObject(i).optLong("teamRevision494",-1)>=resultRevision)q.remove(id);else {p.put("state","accepted");p.put("resultRevision",resultRevision);}}
            else p.put("state","sent");
            if(!prefs().edit().putString(TEAM_QUEUE494,q.toString()).putString("orders",replacement.toString()).commit())throw new IOException();
            boolean changed=!orders.toString().equals(replacement.toString());orders=replacement;queueWidgets490();if(changed){groups4=null;invalidate473();}
            if(!paused473&&!dragging471&&!settling471&&!editing&&(!"sent".equals(state)||detailOrder451==i))render();
            if("rejected".equals(state)){toast("Правка не принята: заявка или права изменились. Черновик сохранён");stopTeam493();startTeam493();}
        }catch(Exception e){log36("receipt494",e);toast("Не удалось сохранить состояние отправки");}
    }

    // 4.9.7.1: private JSON is untouched by masters. Rules validate the atomic overlay
    // against the assigned projection. The owner merges it on every server snapshot.
    private void applyLive497(JSONObject o,DocumentSnapshot doc) throws JSONException {
        Long price=doc.getLong("priceCents496"),cost=doc.getLong("costCents496");
        if(price!=null){o.put("price",price/100.0);o.put("priceSpecified",true);}if(cost!=null)o.put("expense",cost/100.0);
        Object raw=doc.get("live497");if(!(raw instanceof Map))return;
        Map<?,?> m=(Map<?,?>)raw;
        String status=(String)m.get("status");
        if(!status.equals(o.optString("status")))recordStatus(o,status);
        o.put("problem",(String)m.get("problem"));o.put("notes",(String)m.get("notes"));
        long done=((Number)m.get("completedAtLocal")).longValue();
        if(done>0)o.put("completedAt",done);else o.remove("completedAt");
        Timestamp stamp=doc.getTimestamp("updatedAt");if(stamp!=null)o.put("updatedAt",Math.max(o.optLong("updatedAt",0),stamp.toDate().getTime()));
    }
    private long priceRevision497(String id,long fallback){JSONObject o=orders.optJSONObject(teamIndex494(id));return o==null?fallback:o.optLong("priceRevision497",fallback);}
    private void sendLive497(String id,String rid,String account,int epoch,JSONObject p) throws JSONException {
        final long base=p.getLong("baseRevision"),changed=p.getLong("changedAtLocal");final String owner=p.getString("ownerUid"),status=p.getString("status"),problem=p.getString("problem"),notes=p.getString("notes");
        final DocumentReference team=teamRef493(account,id),priv=db48.collection("ownerData").document(owner).collection("orders").document(id);
        db48.runTransaction(tx->{
            DocumentSnapshot doc=tx.get(team);
            if(!doc.exists()||!owner.equals(doc.getString("ownerUid")))throw new FirebaseFirestoreException("Assignment changed",FirebaseFirestoreException.Code.FAILED_PRECONDITION);
            long rev=revision491(doc);
            if(rid.equals(doc.getString("liveRequest497"))&&rev==base+1)return rev;
            if(rev!=base)throw new FirebaseFirestoreException("Revision changed",FirebaseFirestoreException.Code.FAILED_PRECONDITION);
            String before=doc.getString("status");
            Long oldDone=doc.getLong("completedAtLocal");long done=oldDone==null?0:oldDone;
            if(!status.equals(before)&&"Выполнен".equals(status))done=Math.max(1,Math.min(changed,System.currentTimeMillis()));
            else if(!status.equals(before)&&!"Выполнен".equals(status))done=0;
            Long priceRev=doc.getLong("priceRevision497"); Long costRev=doc.getLong("costRevision498");
            Map<String,Object> overlay=new HashMap<>();overlay.put("status",status);overlay.put("problem",problem);overlay.put("notes",notes);overlay.put("completedAtLocal",done);overlay.put("requestId",rid);
            Map<String,Object> shared=new HashMap<>();shared.put("status",status);shared.put("problem",problem);shared.put("notes",notes);shared.put("completedAtLocal",done);shared.put("liveRequest497",rid);shared.put("priceRevision497",priceRev==null?base:priceRev);shared.put("revision",base+1);shared.put("updatedAt",FieldValue.serverTimestamp());
            Map<String,Object> hidden=new HashMap<>();hidden.put("live497",overlay);hidden.put("revision",base+1);hidden.put("updatedAt",FieldValue.serverTimestamp());
            shared.put("costRevision498",costRev==null?(priceRev==null?base:priceRev):costRev);
            Map<String,Object> history=historyBase410(account,base+1,"master");
            history.put("statusBefore",before);history.put("statusAfter",status);
            history.put("problemChanged",!Objects.equals(problem,doc.getString("problem")));
            history.put("notesChanged",!Objects.equals(notes,doc.getString("notes")));
            if(!Objects.equals(problem,doc.getString("problem"))){history.put("problemBefore274",doc.getString("problem"));history.put("problemAfter274",problem);}
            if(!Objects.equals(notes,doc.getString("notes"))){history.put("notesBefore274",doc.getString("notes"));history.put("notesAfter274",notes);}
            // All reads precede all writes. An edit-only permission does not grant a read.
            for(int j=0;j<TF_EDIT_FIELDS496.length;j++){
                String k=TF_EDIT_FIELDS496[j];String kind=j==0?"price":"cost";
                if(!p.has(k))continue;
                if(balanceRight497(kind)){
                    DocumentSnapshot oldMoney=tx.get(tfOrderView496(account,id,kind));
                    Long old=oldMoney.getLong("cents");if(old!=null)history.put(kind+"Before",old);
                }
                history.put(kind+"After",p.optLong(k,-1));
            }
            for(int j=0;j<TF_EDIT_FIELDS496.length;j++){
                String k=TF_EDIT_FIELDS496[j];if(!p.has(k))continue;
                long cents=p.optLong(k,-1);if(cents<0||cents>100000000000000L)throw new FirebaseFirestoreException("Invalid amount",FirebaseFirestoreException.Code.INVALID_ARGUMENT);
                String kind=j==0?"price":"cost";String revisionKey=j==0?"priceRevision497":"costRevision498";
                shared.put(revisionKey,base+1);hidden.put(k,cents);
                Map<String,Object> moneyDoc=new HashMap<>();moneyDoc.put("cents",cents);moneyDoc.put("revision",base+1);moneyDoc.put("updatedAt",FieldValue.serverTimestamp());
                tx.set(tfOrderView496(account,id,kind),moneyDoc);
            }
            tx.update(team,shared);tx.update(priv,hidden);
            tx.set(historyRef410(priv).document(rid),history);return base+1;
        }).addOnCompleteListener(t->{
            if(!masterCurrent494(account,epoch))return;masterBusy494=false;
            if(t.isSuccessful()){
                long rev=t.getResult();
                ChatPushService413.dispatchOrder274(this,account,owner,id,rid);
                try{
                    JSONObject queue=teamQueue494(),entry=queue.optJSONObject(id);
                    if(entry==null||!rid.equals(entry.optString("requestId")))return;
                    receipt494(id,rid,"accepted",rev);balanceNext497=0;balanceRefresh497();
                }catch(Exception e){log36("live497Receipt",e);}
            }else{
                Exception e=t.getException();
                if(denied493(e)||(e instanceof FirebaseFirestoreException&&((FirebaseFirestoreException)e).getCode()==FirebaseFirestoreException.Code.FAILED_PRECONDITION)){
                    // A retry can observe a completed transaction; never blindly overwrite.
                    receipt494(id,rid,"rejected",0);
                }
            }
        });
    }

    private void pumpMaster494(){
        if(!cloudAllowed48||cloudOwner48||!localReady48||blocked36||masterBusy494||paused473||checking493||lastCheckElapsed493==0||!hasInternet48()||elapsed493()>=leaseDeadline493||elapsed493()<nextTeamPoll494)return;
        try{
            JSONObject q=teamQueue494();ArrayList<String> keys=new ArrayList<>();Iterator<String> it=q.keys();while(it.hasNext()){String k=it.next();JSONObject p=q.getJSONObject(k);if(!"rejected".equals(p.optString("state"))&&!"accepted".equals(p.optString("state")))keys.add(k);}
            if(keys.isEmpty())return;Collections.sort(keys);String selected=keys.get(0);for(String k:keys)if(k.compareTo(pollCursor494)>0){selected=k;break;}pollCursor494=selected;
            final String id=selected;JSONObject p=q.getJSONObject(id);final String rid=p.getString("requestId"),account=uid48;final int epoch=teamEpoch494;
            // Poll one receipt at a time; a request is idempotent even after process death.
            if("queued".equals(p.optString("state"))){p.put("state","sending");if(!prefs().edit().putString(TEAM_QUEUE494,q.toString()).commit())throw new IOException("Не удалось записать состояние отправки");}
            nextTeamPoll494=elapsed493()+("sent".equals(p.optString("state"))?60000:15000);masterBusy494=true;
            if(p.optBoolean("direct497")){sendLive497(id,rid,account,epoch,p);return;}
            DocumentReference ref=db48.collection("teamEdits").document(rid);
            Map<String,Object> data=new HashMap<>();data.put("masterUid",account);data.put("ownerUid",p.getString("ownerUid"));data.put("orderId",id);data.put("baseRevision",p.getLong("baseRevision"));data.put("status",p.getString("status"));data.put("problem",p.getString("problem"));data.put("notes",p.getString("notes"));data.put("changedAtLocal",p.getLong("changedAtLocal"));data.put("state","pending");data.put("createdAt",FieldValue.serverTimestamp());for(String k:TF_EDIT_FIELDS496)if(p.has(k))data.put(k,p.getLong(k));
            ref.get(Source.SERVER).addOnCompleteListener(t->{
                if(!masterCurrent494(account,epoch))return;
                if(!t.isSuccessful()){masterBusy494=false;return;}
                DocumentSnapshot existing=t.getResult();if(existing!=null&&existing.exists()&&!"pending".equals(existing.getString("state"))){masterBusy494=false;Long r=existing.getLong("resultRevision");receipt494(id,rid,existing.getString("state"),r==null?0:r);return;}
                try{
                    JSONObject migrated=teamQueue494();JSONObject entry=migrated.optJSONObject(id);
                    if(entry==null||!rid.equals(entry.optString("requestId"))){masterBusy494=false;return;}
                    entry.put("direct497",true);entry.put("state","sending");
                    if(!prefs().edit().putString(TEAM_QUEUE494,migrated.toString()).commit())throw new IOException();
                    sendLive497(id,rid,account,epoch,entry);
                }catch(Exception migrationError){masterBusy494=false;log36("migrate498",migrationError);}return;
                /* legacy submission disabled in 4.9.7.1c */
                /*
                if(!can48("ordersEdit")||!tfPatchRights496(cloudRights48,p)||!allowedFields495(cloudRights48,p.optString("baseStatus"),p.optString("baseProblem"),p.optString("baseNotes"),p.optString("status"),p.optString("problem"),p.optString("notes"))){masterBusy494=false;receipt494(id,rid,"rejected",0);return;}
                db48.runTransaction(tx->{DocumentSnapshot already=tx.get(ref);if(already.exists())return false;tx.set(ref,data);return true;}).addOnCompleteListener(sent->{
                    if(!masterCurrent494(account,epoch))return;masterBusy494=false;
                    if(sent.isSuccessful()){if(Boolean.TRUE.equals(sent.getResult()))receipt494(id,rid,"pending",0);else nextTeamPoll494=0;}
                    else if(denied493(sent.getException())){ // could be a lost assignment, stale revision, or revoked permission
                        // First verify there is no committed request before rejecting locally.
                        ref.get(Source.SERVER).addOnSuccessListener(check->{if(masterCurrent494(account,epoch)&&!check.exists())receipt494(id,rid,"rejected",0);});
                    }
                }); */
            });
        }catch(Exception e){masterBusy494=false;log36("pumpMaster494",e);}
    }
    private void stopOwnerTeam494(){ownerTeamEpoch494++;if(ownerTeamListener494!=null){ownerTeamListener494.remove();ownerTeamListener494=null;}ownerTeamPending494.clear();teamApplyBusy494=false;}
    private void startOwnerTeam494(){
        if(!cloudOwner48||!cloudAllowed48||!ownerSyncReady491||ownerTeamListener494!=null||!hasInternet48())return;
        final String account=uid48;final int epoch=ownerTeamEpoch494;
        ownerTeamListener494=db48.collection("teamEdits").whereEqualTo("state","pending").limit(20).addSnapshotListener(MetadataChanges.INCLUDE,(snap,error)->{
            if(!cloudOwner48||!cloudAllowed48||!account.equals(uid48)||epoch!=ownerTeamEpoch494)return;
            if(error!=null){stopOwnerTeam494();ownerSyncMessage491="Не удалось получить правки мастеров";refreshSyncLabel491();return;}
            if(snap==null||snap.getMetadata().isFromCache()||snap.getMetadata().hasPendingWrites())return;
            ownerTeamPending494.clear();for(DocumentSnapshot doc:snap.getDocuments())ownerTeamPending494.put(doc.getId(),doc);processOwnerTeam494();
        });
    }
    private void rejectRequest494(Transaction tx,DocumentReference ref,String reason){tx.update(ref,"state","rejected","reason",reason,"resolvedAt",FieldValue.serverTimestamp());}
    private void processOwnerTeam494(){
        if(!cloudOwner48||!cloudAllowed48||!ownerSyncReady491||ownerSyncConflict491||ownerSyncBusy491||resolving435||teamApplyBusy494||!pendingCloud491.isEmpty()||editing||dragging471||settling471||deferredOrders491!=null||!hasInternet48()||ownerTeamPending494.isEmpty())return;
        final String account=uid48;final int epoch=ownerTeamEpoch494;DocumentSnapshot picked=ownerTeamPending494.values().iterator().next();final DocumentReference request=picked.getReference();teamApplyBusy494=true;
        db48.runTransaction(tx->{
            DocumentSnapshot edit=tx.get(request);if(!edit.exists()||!"pending".equals(edit.getString("state")))return false;
            String master=edit.getString("masterUid"),id=edit.getString("orderId");Long base=edit.getLong("baseRevision");
            if(master==null||master.isEmpty()||id==null||id.isEmpty()||base==null||!account.equals(edit.getString("ownerUid"))){rejectRequest494(tx,request,"invalid");return false;}
            DocumentReference privateOrder=db48.collection("ownerData").document(account).collection("orders").document(id), team=teamRef493(master,id);
            DocumentSnapshot doc=tx.get(privateOrder),projection=tx.get(team),user=tx.get(db48.collection("users").document(master));
            String hash=user.getString("licenseHash");DocumentSnapshot lic=hash==null||hash.length()!=64?null:tx.get(db48.collection("licenses").document(hash));
            if(lic==null||!"master".equals(user.getString("role"))||!"active".equals(user.getString("status"))||!"active".equals(lic.getString("status"))||!master.equals(lic.getString("boundUid"))||lic.getTimestamp("expiresAt")==null||lic.getTimestamp("expiresAt").toDate().getTime()<=System.currentTimeMillis()||!Boolean.TRUE.equals(rights493(lic).get("ordersEdit"))){rejectRequest494(tx,request,"access");return false;}
            if(!doc.exists()||Boolean.TRUE.equals(doc.getBoolean("deleted"))||!master.equals(doc.getString("teamUid"))||!projection.exists()||revision491(doc)!=base||revision491(projection)!=base||!account.equals(projection.getString("ownerUid"))){rejectRequest494(tx,request,"conflict");return false;}
            final Map<String,Object> data,projected;final long next;
            try{
                JSONObject o=new JSONObject(doc.getString("json"));applyLive497(o,doc);JSONObject beforeHistory=new JSONObject(o.toString());String status=edit.getString("status"),problem=edit.getString("problem"),notes=edit.getString("notes");Long changed=edit.getLong("changedAtLocal");Timestamp created=edit.getTimestamp("createdAt");
                if(deleted401(o)||!master.equals(o.optString("assignedUid493"))||!id.equals(o.optString("cloudId49"))||status==null||!validStatus494(o.optString("status"),status)||problem==null||notes==null||problem.length()>TEAM_TEXT494||notes.length()>TEAM_TEXT494||changed==null||changed<=0||created==null){rejectRequest494(tx,request,"invalid");return false;}
                if(!allowedFields495(rights493(lic),o.optString("status"),o.optString("problem"),o.optString("notes"),status,problem,notes)){rejectRequest494(tx,request,"access");return false;}
                long stamp=Math.min(changed,created.toDate().getTime());if(!status.equals(o.optString("status"))){recordStatus(o,status);if("Выполнен".equals(status))o.put("completedAt",stamp);}
                o.put("problem",problem);o.put("notes",notes);
                if(edit.contains("receiptCents496")){rejectRequest494(tx,request,"invalid");return false;}Map<String,Boolean> fr=rights493(lic);for(int j=0;j<TF_EDIT_FIELDS496.length;j++){String k=TF_EDIT_FIELDS496[j];if(!edit.contains(k))continue;Long v=edit.getLong(k);if(!Boolean.TRUE.equals(fr.get(TF_EDIT_RIGHTS496[j]))||v==null||v<0||v>100000000000000L){rejectRequest494(tx,request,"access");return false;}if(j==0){if(refused(o)){rejectRequest494(tx,request,"invalid");return false;}o.put("price",v/100.0);o.put("priceSpecified",true);}else o.put("expense",v/100.0);}
                o.put("updatedAt",Math.max(o.optLong("updatedAt",0),stamp));String payload=o.toString();if(payload.getBytes("UTF-8").length>900000){rejectRequest494(tx,request,"size");return false;}
                JSONArray validate=new JSONArray();validate.put(o);validateBackup(validate);
                next=base+1;data=new HashMap<>();data.put("json",payload);data.put("revision",next);data.put("updatedAt",FieldValue.serverTimestamp());data.put("live497",FieldValue.delete());data.put("priceCents496",FieldValue.delete());data.put("costCents496",FieldValue.delete());
                projected=projection493(o,account,next);
                Map<String,Object> history=ownerHistory410(beforeHistory,o,master,next);
                if(history!=null)tx.set(historyRef410(privateOrder).document("legacy_"+next),history);
            }catch(Exception e){rejectRequest494(tx,request,"invalid");return false;}
            tx.update(privateOrder,data);tx.set(team,projected);try{tfWriteOrderViews496(tx,master,id,new JSONObject((String)data.get("json")),next);}catch(JSONException e){throw new FirebaseFirestoreException("Finance JSON",FirebaseFirestoreException.Code.INVALID_ARGUMENT);}tx.update(request,"state","accepted","resultRevision",next,"resolvedAt",FieldValue.serverTimestamp());return true;
        }).addOnCompleteListener(t->{
            if(!cloudOwner48||!cloudAllowed48||!account.equals(uid48)||epoch!=ownerTeamEpoch494||isDestroyed())return;teamApplyBusy494=false;
            if(t.isSuccessful()){ownerTeamPending494.remove(request.getId());if(Boolean.TRUE.equals(t.getResult())){ownerSyncMessage491="Получены изменения мастера";refreshSyncLabel491();}cloudHandler48.postDelayed(()->{applyDeferred491();sendPending491();processOwnerTeam494();},500);}
            else{ownerSyncMessage491="Правка мастера ожидает повторной проверки";refreshSyncLabel491();}
        });
    }

    private void startTeam493(){
        if(!cloudAllowed48||cloudOwner48||teamListener493!=null||!localReady48)return;
        final String account=uid48;final int epoch=teamEpoch494;
        teamListener493=db48.collection("teamOrders").document(account).collection("orders").addSnapshotListener(MetadataChanges.INCLUDE,(snap,error)->{
            if(!masterCurrent494(account,epoch))return;
            if(error!=null){if(denied493(error))reject493("Нет доступа","Сервер закрыл доступ к назначенным заявкам.");else stopTeam493();return;}
            if(snap==null||snap.getMetadata().isFromCache()||snap.getMetadata().hasPendingWrites())return;
            NotificationWorker.observe(this,account,false,snap);deferredTeam493=snap;applyTeam493();openNotice4972(getIntent());
        });
    }
    private void applyTeam493(){
        if(!cloudAllowed48||cloudOwner48||!localReady48||deferredTeam493==null||elapsed493()>=leaseDeadline493||blocked36)return;
        if(dragging471||settling471){return;}
        try{
            JSONArray incoming=new JSONArray();HashSet<Long> ids=new HashSet<>();HashSet<String> assignedIds=new HashSet<>();long max=0;JSONObject queue=teamQueue494();
            for(DocumentSnapshot doc:deferredTeam493.getDocuments()){
                JSONObject o=new JSONObject();for(String k:new String[]{"cloudId49","name","phone","address","type","device","problem","date","status","notes"}){String v=doc.getString(k);o.put(k,v==null?"":v);}
                Long id=doc.getLong("legacyId");if(id==null||id<=0||id==Long.MAX_VALUE||!ids.add(id)||!doc.getId().equals(o.optString("cloudId49")))throw new IOException("Некорректный ID заявки");
                o.put("id",id);max=Math.max(max,id);o.put("price",0);o.put("expense",0);o.put("priceSpecified",false);
                Long created=doc.getLong("createdAtLocal"),done=doc.getLong("completedAtLocal");if(created!=null&&created>0)o.put("createdAt",created);if(done!=null&&done>0)o.put("completedAt",done);
                long revision=revision491(doc);Long finRevision=doc.getLong("priceRevision497");o.put("priceRevision497",finRevision==null?revision:finRevision);Long costRevision=doc.getLong("costRevision498");o.put("costRevision498",costRevision==null?(finRevision==null?revision:finRevision):costRevision);String owner=doc.getString("ownerUid");if(owner==null||owner.isEmpty())throw new IOException("Не указан владелец заявки");
                String cloudId=doc.getId();assignedIds.add(cloudId);o.put("teamRevision494",revision);o.put("teamOwner494",owner);
                JSONObject patch=queue.optJSONObject(cloudId);
                if(patch!=null){String state=patch.optString("state");
                    if(("accepted".equals(state)&&revision>=patch.optLong("resultRevision",Long.MAX_VALUE))||(patch.optBoolean("direct497")&&patch.optString("requestId").equals(doc.getString("liveRequest497"))&&revision==patch.optLong("baseRevision",-1)+1))queue.remove(cloudId);
                    else if(!"rejected".equals(state)&&revision==patch.optLong("baseRevision",-1)&&owner.equals(patch.optString("ownerUid")))overlayTeam494(o,patch);
                }
                incoming.put(o);
            }
            // Revocation must also discard local pending edits for the withdrawn assignment.
            ArrayList<String> removed=new ArrayList<>();Iterator<String> pending=queue.keys();while(pending.hasNext()){String id=pending.next();if(!assignedIds.contains(id))removed.add(id);}for(String id:removed)queue.remove(id);
            validateBackup(incoming);deferredTeam493=null;
            if(incoming.toString().equals(orders.toString())&&queue.toString().equals(prefs().getString(TEAM_QUEUE494,"{}")))return;
            // Commit the replacement snapshot first. Missing orders are revoked, not archived.
            if(!prefs().edit().putString("orders",incoming.toString()).putString(TEAM_QUEUE494,queue.toString()).putString("expenses","[]").putString("deletedClients411","{}").putLong("nextId",max+1).commit())throw new IOException("Не удалось сохранить назначенные заявки");
            String openedId=detailOrder451>=0&&orders.optJSONObject(detailOrder451)!=null?orders.optJSONObject(detailOrder451).optString("cloudId49"):"";
            boolean keepEditor181=false;
            if(editing&&editorView181!=null&&editorView181.isAttachedToWindow()&&!editorTeamId181.isEmpty()){
                JSONObject current181=orders.optJSONObject(teamIndex494(editorTeamId181));
                for(int i=0;current181!=null&&i<incoming.length();i++){
                    JSONObject next181=incoming.optJSONObject(i);
                    if(next181!=null&&editorTeamId181.equals(next181.optString("cloudId49"))){keepEditor181=current181.toString().equals(next181.toString());break;}
                }
            }
            if(!keepEditor181)dismissTeamDialogs493();orders=incoming;queueWidgets490();expenses=new JSONArray();deletedClients411=new JSONObject();nextId=max+1;
            invalidate473();groups4=null;detailOrder451=openedId.isEmpty()?-1:teamIndex494(openedId);balanceNext497=0;selected401.clear();
            if(keepEditor181)return;
            if(!openedId.isEmpty()&&detailOrder451<0){if(!pop466())render();if(!returnChat4141.isEmpty()&&history466.size()<=returnDepth4141)restoreChat4141();}
            else render();
            openReminder35(getIntent());
        }catch(Exception e){log36("team493",e);deferredTeam493=null;clearLease493(uid48);retryGate493=true;showCloudGate48("Ошибка базы мастера","Не удалось безопасно обновить назначенные заявки. Повтори проверку.");scheduleAccess493();}
    }
    private String version434(){try{return getPackageManager().getPackageInfo(getPackageName(),0).versionName;}catch(Exception e){return "Не определена";}}
    private String build434(){try{android.content.pm.PackageInfo i=getPackageManager().getPackageInfo(getPackageName(),0);return String.valueOf(android.os.Build.VERSION.SDK_INT>=28?i.getLongVersionCode():i.versionCode);}catch(Exception e){return "—";}}
    private boolean systemCenter434(){return "Корзина".equals(settings39)||"О приложении".equals(settings39)||"Резервное копирование".equals(settings39)||"Синхронизация".equals(settings39);}
    private LinearLayout hero434(String label,String value,int color){LinearLayout c=card(content);pearl496(c);c.addView(center456(label,14,false));TextView v=center456(value,26,true);v.setTextColor(color);c.addView(v);return c;}
    private void row434(LinearLayout c,int kind,String label,String value,int color){if(c.getChildCount()>0)line454(c);LinearLayout r=horizontal();r.setGravity(Gravity.CENTER_VERTICAL);r.setPadding(0,dp(7),0,dp(7));View icon=new SettingsIcon39(kind);r.addView(icon,new LinearLayout.LayoutParams(dp(30),dp(30)));TextView t=text(label,14,false);t.setPadding(dp(9),0,dp(8),0);r.addView(t,new LinearLayout.LayoutParams(0,-2,1));TextView v=text(value,13,true);v.setTextColor(color);v.setGravity(Gravity.END);v.setMaxWidth(dp(160));r.addView(v);c.addView(r);}
    // 4.16.0 Magic Auto Update. All file/network work off the UI thread.
    private boolean updateBusy416,updateChecking416,cleanupBusy417;
    private long cleanupAt417; private String cleanupAccount417=""; private String cleanupState417="Не проверено";
    private MagicUpdate416.Meta testMeta417;
    private long updateLastCheck416;
    private String updateAccount416="",updatePrompt416="",updateReported416="";
    private MagicUpdate416.Meta updateMeta416;
    private File updateReady416;
    private String updateReadyAccount416="";
    private AlertDialog updateDialog416;
    private boolean updateAlive416(String account){return cloudAllowed48&&localReady48&&!isDestroyed()&&!isFinishing()&&account.equals(uid48);}
    private MagicUpdate416 updater416(){return new MagicUpdate416(this,db48);}
    private void checkUpdate416(boolean manual){
        if(!cloudAllowed48||!localReady48||blocked36||db48==null||paused473||updateChecking416||updateBusy416||cleanupBusy417)return;
        if(!hasInternet48()){if(manual)toast("Нет интернета. Работа доступна без обновления.");return;}
        String account=uid48;long now=android.os.SystemClock.elapsedRealtime();
        if(!account.equals(updateAccount416)){updateAccount416=account;updatePrompt416="";updateMeta416=null;testMeta417=null;updateLastCheck416=0;}
        if(!manual&&updateLastCheck416!=0&&now-updateLastCheck416<60000)return;
        updateLastCheck416=now;updateChecking416=true;
        MagicUpdate416 u=updater416();if(!account.equals(updateReported416)){updateReported416=account;u.report(account).addOnSuccessListener(v->{if(updateAlive416(account)&&!version434().equals(prefs().getString("reportedVersion417",""))){prefs().edit().putString("reportedVersion417",version434()).apply();updateHistory417("Установленная версия подтверждена: "+version434());}}).addOnFailureListener(e->{if(account.equals(updateReported416))updateReported416="";});}
        u.pointer().get(Source.SERVER).addOnCompleteListener(t->{if(!updateAlive416(account)||paused473){updateChecking416=false;return;}if(!t.isSuccessful()){updateChecking416=false;updateLastCheck416=0;if(manual)toast("Не удалось проверить обновления");return;}
            try{MagicUpdate416.Meta publicMeta=MagicUpdate416.Meta.read(t.getResult());if(cloudOwner48){u.testPointer().get(Source.SERVER).addOnCompleteListener(x->{updateChecking416=false;if(!updateAlive416(account)||!cloudOwner48)return;if(!x.isSuccessful()){if(manual)toast("Не удалось проверить тестовую публикацию");return;}try{testMeta417=MagicUpdate416.Meta.read(x.getResult());finishCheck417(account,u,testMeta417!=null?testMeta417:publicMeta,manual);if(updateMeta416==null||updateMeta416.code<=u.installedCode())autoClean417(false);}catch(Exception e){if(manual)toast("Некорректные данные обновления");}});}else{updateChecking416=false;testMeta417=null;finishCheck417(account,u,publicMeta,manual);}}catch(Exception e){updateChecking416=false;if(manual)toast("Некорректные данные обновления");}});
    }
    private void finishCheck417(String account,MagicUpdate416 u,MagicUpdate416.Meta m,boolean manual){updateMeta416=m;if(manual&&"О приложении".equals(settings39))render();if(m==null||m.code<=u.installedCode()){if(manual)toast("Установлена актуальная версия");return;}if(manual||!m.id.equals(updatePrompt416)){if(editing&&!manual){updateLastCheck416=0;return;}showUpdate416(account,m);}}
    private void autoClean417(boolean manual){if(!cloudOwner48||!cloudAllowed48||updateBusy416||cleanupBusy417||!hasInternet48())return;String account=uid48;long now=android.os.SystemClock.elapsedRealtime();if(!manual&&account.equals(cleanupAccount417)&&cleanupAt417!=0&&(cleanupState417.startsWith("Очистка завершена")||now-cleanupAt417<900000))return;cleanupAccount417=account;cleanupAt417=now;cleanupBusy417=true;MagicUpdate416 u=updater416();new Thread(()->{String result;try{int n=u.sweep(account);result="Очистка завершена · удалено: "+n;}catch(Exception e){result="Очистка не подтверждена · повтор при подключении";}final String status=result;runOnUiThread(()->{cleanupBusy417=false;if(!ownerAlive413(account))return;cleanupState417=status;if(manual)toast(status);if("О приложении".equals(settings39)||"Диагностика системы".equals(settings39))render();});},"mp-update-clean").start();}
    private void updateHistory417(String event){String old=prefs().getString("updateHistory417","");String next=formatDate(new Date(),"dd.MM.yyyy HH:mm")+" · "+event+"\n"+old;prefs().edit().putString("updateHistory417",next.substring(0,Math.min(next.length(),16000))).apply();}
    private void updateSection416(){LinearLayout c=card(content);c.addView(text("Обновления приложения",18,true));row434(c,7,"Установленная версия",version434(),BLUE);MagicUpdate416.Meta m=updateMeta416;row434(c,7,"Опубликованная версия",m==null?"Не проверена / отсутствует":m.version+(testMeta417!=null?" · тест":""),DARK);c.addView(secondary("Проверить обновления",()->checkUpdate416(true)));if(m!=null&&m.code>updater416().installedCode())c.addView(button("Обновить приложение",()->showUpdate416(uid48,m)));if(cloudOwner48){if(m!=null)row434(c,7,"Размер активного APK",storageSize432(m.size),BLUE);c.addView(muted(cleanupState417,12));c.addView(button("Загрузить обновление (ZIP / APK)",()->pickUpdate416()));c.addView(secondary("Очистить устаревшие APK",()->autoClean417(true)));c.addView(secondary("Версии команды",()->teamVersions416()));c.addView(secondary("Журнал обновлений на устройстве",()->dialog4().setTitle("Журнал обновлений").setMessage(prefs().getString("updateHistory417","Нет событий")).setPositiveButton("Закрыть",null).show()));if(testMeta417!=null&&testMeta417.code==updater416().installedCode())c.addView(button("Открыть обновление мастерам",()->runUpdate416("Публикация для команды",(u,a,p)->{u.promote(a);return null;},f->{updateHistory417("Тестовая версия открыта команде");cleanupAt417=0;checkUpdate416(true);})));if(m!=null)c.addView(secondary("Отменить публикацию",()->dialog4().setTitle("Снять обновление?").setMessage("Установленные версии не изменятся.").setNegativeButton("Отмена",null).setPositiveButton("Снять",(d,w)->runUpdate416("Снятие обновления",(u,a,p)->{u.withdraw(a,m);return null;},f->{updateMeta416=null;testMeta417=null;updateHistory417("Публикация снята");cleanupAt417=0;checkUpdate416(true);})).show()));}}
    private void pickUpdate416(){if(!cloudOwner48)return;if(updateBusy416||cleanupBusy417){toast("Дождитесь завершения текущей операции");return;}Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("*/*");try{startActivityForResult(i,MagicUpdate416.PICK);}catch(Exception e){toast("Не удалось открыть выбор APK или ZIP");}}
    private interface UpdateJob416 {File run(MagicUpdate416 u,String account,MagicUpdate416.Progress p)throws Exception;}
    private interface UpdateDone416 {void run(File f);}
    private void runUpdate416(String title,UpdateJob416 job,UpdateDone416 done){if(updateBusy416||cleanupBusy417||!cloudAllowed48){toast("Дождитесь завершения текущей операции");return;}updateBusy416=true;String account=uid48;MagicUpdate416 u=updater416();LinearLayout panel=vertical();panel.setPadding(dp(24),dp(12),dp(24),dp(20));TextView percent=text("0%",18,true);panel.addView(percent);ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(100);panel.addView(bar,new LinearLayout.LayoutParams(-1,dp(16)));AlertDialog progress=dialog4().setTitle(title).setView(panel).setCancelable(false).create();progress.show();new Thread(()->{File f=null;Exception error=null;try{f=job.run(u,account,n->runOnUiThread(()->{if(!isDestroyed()){bar.setProgress(n);percent.setText(n+"%");}}));}catch(Exception e){error=e;}final File result=f;final Exception fail=error;runOnUiThread(()->{updateBusy416=false;if(!isDestroyed())progress.dismiss();if(!updateAlive416(account)){if(result!=null)result.delete();return;}if(fail!=null){log36("update416",fail);updatePrompt416="";toast("Операция не завершена. Проверьте сеть, APK и свободное место.");dialog4().setTitle("Обновление не выполнено").setMessage(fail.getMessage()==null?"Повторите попытку в разделе «О приложении».":fail.getMessage()).setPositiveButton("Закрыть",null).show();return;}done.run(result);});},"mp-update").start();}
    private void inspectUpdate416(Uri uri){if(!cloudOwner48)return;runUpdate416("Подготовка APK / ZIP",(u,a,p)->{File f=u.copy(uri);try{u.verify(f);p.set(100);return f;}catch(Exception e){f.delete();throw e;}},f->{try{android.content.pm.PackageInfo info=updater416().verify(f);LinearLayout panel=vertical();panel.setPadding(dp(20),dp(8),dp(20),dp(12));panel.addView(text("Версия "+info.versionName+" · "+MagicUpdate416.code(info),18,true));panel.addView(muted(String.format(Locale.ROOT,"%.1f МиБ · Подпись совпадает",f.length()/1048576.0),13));EditText notes=new EditText(this);styleInput(notes);notes.setHint("Что нового");notes.setFilters(new InputFilter[]{new InputFilter.LengthFilter(2000)});panel.addView(notes);Switch mandatory=new Switch(this);mandatory.setText("Обязательное обновление");mandatory.setTextColor(DARK);mandatory.setChecked(true);panel.addView(mandatory);Switch testing=new Switch(this);testing.setText("Сначала только владельцу");testing.setTextColor(DARK);panel.addView(testing);panel.addView(muted("Тестовая публикация заменяет текущую: мастера получат её только после открытия доступа.",12));AlertDialog d=dialog4().setTitle("Новое обновление").setView(panel).setNegativeButton("Отмена",(x,y)->f.delete()).setPositiveButton("Опубликовать",(x,y)->{if(!cloudOwner48){f.delete();return;}final String description=notes.getText().toString().trim();final boolean required=mandatory.isChecked(),trial=testing.isChecked();runUpdate416("Публикация APK",(u,a,p)->{try{u.publish(a,f,description,required,trial,p);return null;}finally{f.delete();}},unused->{updateHistory417("Опубликована версия "+info.versionName+(trial?" (тест)":""));cleanupAt417=0;toast("Обновление опубликовано");checkUpdate416(true);});}).create();d.setOnCancelListener(x->f.delete());d.show();}catch(Exception e){f.delete();toast("APK не прошёл проверку");}});}
    private void showUpdate416(String account,MagicUpdate416.Meta m){if(!updateAlive416(account)||updateBusy416||paused473||(updateDialog416!=null&&updateDialog416.isShowing()))return;updatePrompt416=m.id;LinearLayout panel=vertical();panel.setPadding(dp(24),dp(10),dp(24),dp(12));ImageView mark=new ImageView(this);mark.setImageResource(R.drawable.masterpro_brand_mark);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(72),dp(72));lp.gravity=Gravity.CENTER;panel.addView(mark,lp);panel.addView(center456("Мастер PRO "+m.version,22,true));panel.addView(center456(version434()+" → "+m.version,14,false));panel.addView(muted(String.format(Locale.ROOT,"%.1f МиБ",m.size/1048576.0),13));panel.addView(text(m.notes.isEmpty()?"Новая версия приложения":m.notes,15,false));panel.addView(muted("Android попросит подтвердить установку. Данные сохраняются при обновлении поверх приложения.",13));AlertDialog.Builder b=dialog4().setTitle(m.required?"Требуется обновление":"Доступно обновление").setView(panel).setPositiveButton("Обновить",(d,w)->downloadUpdate416(account,m));if(!m.required)b.setNegativeButton("Позже",null);else b.setCancelable(false);updateDialog416=b.create();updateDialog416.show();}
    private void downloadUpdate416(String account,MagicUpdate416.Meta m){if(!updateAlive416(account))return;runUpdate416("Загрузка обновления",(u,a,p)->u.download(a,m,p),f->{updateHistory417("APK загружен: "+m.version);if(updateReady416!=null)updateReady416.delete();updateReady416=f;updateReadyAccount416=account;installUpdate416();});}
    private void installUpdate416(){if(updateReady416==null||!updateAlive416(updateReadyAccount416))return;try{if(!getPackageManager().canRequestPackageInstalls()){dialog4().setTitle("Разрешение установки").setMessage("Разрешите установку из Мастер PRO, затем подтвердите обновление.").setNegativeButton("Отмена",null).setPositiveButton("Открыть настройки",(d,w)->{try{startActivityForResult(new Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+getPackageName())),MagicUpdate416.PERMISSION);}catch(Exception e){toast("Откройте настройки установки вручную");}}).show();return;}updater416().install(updateReady416);}catch(Exception e){toast("Не удалось запустить установку APK");updatePrompt416="";}}
    private void teamVersions416(){if(!cloudOwner48)return;String account=uid48;db48.collection(MagicUpdate416.VERSIONS).get(Source.SERVER).addOnCompleteListener(t->{if(!updateAlive416(account)||!cloudOwner48)return;if(!t.isSuccessful()){toast("Не удалось получить версии команды");return;}LinearLayout panel=vertical();panel.setPadding(dp(20),dp(8),dp(20),dp(12));Map<String,DocumentSnapshot> map=new HashMap<>();for(DocumentSnapshot d:t.getResult())map.put(d.getId(),d);row434(panel,7,"Владелец",version434(),BLUE);for(DocumentSnapshot u:profiles495.values()){if(virtual4312(u))continue;DocumentSnapshot d=map.get(u.getId());String v=d==null?"Нет сведений":d.getString("version");Long code=d==null?null:d.getLong("code");if(code!=null&&updateMeta416!=null&&testMeta417==null&&code<updateMeta416.code)v+=" · обновить";if(d!=null&&d.getTimestamp("at")!=null)v+=" · "+formatDate(d.getTimestamp("at").toDate(),"dd.MM HH:mm");row434(panel,7,masterName495(u),v==null?"Нет сведений":v,DARK);}ScrollView sc=new ScrollView(this);sc.addView(panel);dialog4().setTitle("Версии приложений команды").setView(sc).setPositiveButton("Закрыть",null).show();});}
    private void about434(){LinearLayout h=card(content);pearl496(h);h.setGravity(Gravity.CENTER);ImageView logo=new ImageView(this);logo.setImageResource(R.drawable.masterpro_brand_mark);h.addView(logo,new LinearLayout.LayoutParams(dp(88),dp(88)));h.addView(center456("Мастер PRO",28,true));h.addView(center456("Управление заказами и командой",14,false));h.addView(center456("Magic Compact Team · "+version434(),14,true));LinearLayout c=card(content);row434(c,7,"Версия приложения",version434(),BLUE);row434(c,7,"Номер сборки",build434(),DARK);row434(c,4,"Облачная платформа","Firebase Firestore",DARK);row434(c,0,"Платформа","Android "+android.os.Build.VERSION.RELEASE,DARK);row434(c,5,"Тариф проекта","Spark (настроен)",DARK);updateSection416();LinearLayout a=card(content);a.addView(secondary("История обновлений",()->dialog4().setTitle("История обновлений").setMessage("4.20.2 · Magic Media Design\n4.20.1 · Magic Live Wave\n4.20.0 · Magic Messenger Ultra\n4.19.7 · Magic Unified Swipe\n4.19.6 · Magic Frame Stability\n4.19.5 · Magic Smooth Motion\n4.19.4 · Magic Gesture Control\n4.19.3 · Magic Voice Feedback\n4.19.2 · Magic Interactive Motion\n4.19.1 · Magic Custom Navigation\n4.19.0 · Magic Motion\n4.18.9 · Magic Telegram Style\n4.18.8 · Magic Messenger Pro\n4.18.7 · Magic Profile\n4.18.6 · Magic Navigation\n4.18.5 · Magic Login Info\n4.18.4 · Magic Downloads Share\n4.18.3 · Magic Share Fix\n4.18.2 · Magic App Share\n4.18.1 · Magic Reliability\n4.18.0 · Magic Performance 2.0\n4.17.6 · Magic Deep Chat\n4.17.5 · Magic Client Report & Finance Consistency\n4.17.4 · Magic Finance Fix\n4.17.3 · Magic Finance Pro\n4.17.2 · Magic Smart Trash\n4.17.1 · Magic Update 2.0\n4.17.0 · Magic Diagnostics (в составе 4.17.1)\n4.16.3 · Magic Update Test\n4.16.2 · Magic Launch Polish\n4.16.1 · Magic ZIP Update\n4.16.0 · Magic Auto Update\n4.15.4 · Magic Welcome\n4.15.3 · Magic Security & Quality\n4.15.2 · Magic Security (в составе 4.15.3)\n4.15.1 · Magic Stability\n4.15.0 · Magic Performance\n4.14.6 · Magic Navigation Pro\n4.14.5 · Magic Design System\n4.14.4 · Magic Master Access\n4.14.3 · Magic Order Cards\n4.14.2 · Magic Unified Chat Style\n4.14.1 · Magic Chat Navigation\n4.14.0 · Magic Order Connect\n4.13.9 · Magic Identity 2\n4.13.6 · Magic Unified Launch\n4.13.5 · Magic Smart Sync\n4.13.4 · Magic System Center\n4.13.3 · Magic Identity\n4.13.2 · Magic Storage Pro\n4.13.1 · Magic Photo Zoom\n4.13.0 · Magic Attachments\n4.12.0 · Magic Voice\n4.11.5 · Magic Messenger UI Pro\n4.11.3 · Magic Messenger Notifications").setPositiveButton("Закрыть",null).show()));a.addView(secondary("Возможности приложения",()->dialog4().setTitle("Мастер PRO").setMessage("Заказы, клиенты, финансы, управление командой, рабочий мессенджер, голосовые сообщения, фото, документы и уведомления. Рабочая база хранится на устройстве и синхронизируется с Firestore при доступном соединении. Переписка хранится в облаке; резервные копии рабочих данных — отдельно на устройстве или в выбранном файле.").setPositiveButton("Закрыть",null).show()));}
    private String diagnosticAccount417="",diagnosticExport417="",diagnosticReport417="";
    private boolean diagnosticBusy417;
    private long diagnosticAt417;
    private LinkedHashMap<String,String> diagnosticRows417=new LinkedHashMap<>();
    private void diagnosticScreen417(){
        if(!cloudOwner48)return;
        if(!uid48.equals(diagnosticAccount417)){diagnosticAccount417=uid48;diagnosticRows417.clear();diagnosticReport417="";diagnosticAt417=0;}
        LinearLayout h=hero434("Magic Diagnostics",diagnosticBusy417?"Проверка…":diagnosticAt417==0?"Диагностика системы":"Результаты проверки",BLUE);
        h.addView(center456(diagnosticAt417==0?"Запустите проверку сервисов":formatDate(new Date(diagnosticAt417),"dd.MM.yyyy HH:mm:ss"),13,false));
        LinearLayout c=card(content);c.addView(text("Состояние компонентов",18,true));
        if(diagnosticRows417.isEmpty())c.addView(muted("Проверка не проводилась",13));
        for(Map.Entry<String,String> e:diagnosticRows417.entrySet())row434(c,4,e.getKey(),e.getValue(),DARK);
        LinearLayout s=card(content);s.addView(text("Облачное хранилище",18,true));
        long chatBytes=0;boolean chatKnown=storageResult432!=null&&uid48.equals(storageAccount432);if(chatKnown)for(StorageRoom432 room:storageResult432)chatBytes+=room.total();
        row434(s,4,"Рабочие данные на устройстве",storageSize432(localWorkingBytes417()),DARK);
        row434(s,4,"Переписка и вложения",chatKnown?storageSize432(chatBytes):"Не рассчитано",DARK);
        row434(s,4,"Последний активный APK",updateMeta416==null?"Не проверен / отсутствует":storageSize432(updateMeta416.size),BLUE);
        s.addView(muted("Оценка по доступным данным, не полный объём Firestore. Лимит Spark 1 ГиБ; индексы и остальные коллекции не учтены.",12));
        s.addView(secondary("Открыть облачное хранилище",()->openSettings39("Облачное хранилище")));
        Button run=button("Запустить диагностику",()->runDiagnostics417());run.setEnabled(!diagnosticBusy417);content.addView(run);
        Button saveReport=secondary("Выгрузить технический отчёт",()->{if(diagnosticReport417.isEmpty())return;diagnosticExport417=diagnosticReport417;Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("text/plain");i.putExtra(Intent.EXTRA_TITLE,"Master-PRO-diagnostics.txt");try{startActivityForResult(i,8417);}catch(Exception e){diagnosticExport417="";toast("Не удалось открыть сохранение отчёта");}});saveReport.setEnabled(!diagnosticBusy417&&!diagnosticReport417.isEmpty());content.addView(saveReport);
        content.addView(muted("Отчёт без имён, адресов, телефонов, токенов, ключей и текстов переписки.",12));
    }
    private long localWorkingBytes417(){long n=0;for(String key:new String[]{"orders","expenses","deletedClients411",TF2})n+=prefs().getString(key,"").getBytes(java.nio.charset.StandardCharsets.UTF_8).length;return n;}
    private void runDiagnostics417(){
        if(!cloudOwner48||!cloudAllowed48||diagnosticBusy417)return;final String account=uid48;diagnosticAccount417=account;diagnosticBusy417=true;diagnosticReport417="";diagnosticRows417.clear();
        final LinkedHashMap<String,String> result=new LinkedHashMap<>();
        result.put("Версия",version434()+" / "+build434());result.put("Android",android.os.Build.VERSION.RELEASE);result.put("Сеть",hasInternet48()?"Доступна":"Нет подключения");result.put("Локальная база",localReady48&&!blocked36?"Загружена":"Недоступна / заблокирована");result.put("Очередь синхронизации",String.valueOf(pendingCloud491.size()));result.put("Конфликты",hasConflict435()?"Есть":"Не обнаружены");result.put("Синхронизация",ownerSyncReady491?"Инициализирована":"Не готова");
        long last=prefs().getLong("syncConfirmed434",0);result.put("Последний ответ синхронизации",last>0?formatDate(new Date(last),"dd.MM HH:mm:ss"):"Нет сведений");
        android.app.NotificationManager nm=getSystemService(android.app.NotificationManager.class);android.app.NotificationChannel ch=nm==null?null:nm.getNotificationChannel(ChatPushService413.CHANNEL);result.put("Уведомления Android",nm!=null&&nm.areNotificationsEnabled()&&(ch==null||ch.getImportance()!=android.app.NotificationManager.IMPORTANCE_NONE)?"Разрешены":"Отключены");
        result.put("Рабочие данные (локальный JSON)",storageSize432(localWorkingBytes417()));long chatBytes=0;if(storageResult432!=null&&account.equals(storageAccount432)){for(StorageRoom432 room:storageResult432)chatBytes+=room.total();result.put("Переписка (оценка)",storageSize432(chatBytes));}else result.put("Переписка (оценка)","Не рассчитана");
        final DocumentReference ref=ownerState49();final MagicUpdate416 u=updater416();final long localFree=getCacheDir().getUsableSpace();final String push=ChatPushService413.diagnostics(this,account);render();
        new Thread(()->{
            try{u.guard(account);DocumentSnapshot d=MagicUpdate416.waitFor(ref.get(Source.SERVER));result.put("Firestore",d.exists()?"Сервер ответил":"Ответил, документ отсутствует");}catch(Exception e){result.put("Firestore","Нет подтверждения сервера");}
            java.net.HttpURLConnection conn=null;try{conn=(java.net.HttpURLConnection)new java.net.URL("https://masterpro-notifications.power199448.workers.dev/notify").openConnection();conn.setRequestMethod("HEAD");conn.setInstanceFollowRedirects(false);conn.setConnectTimeout(8000);conn.setReadTimeout(8000);int code=conn.getResponseCode();result.put("Cloudflare","HTTP "+code+" (доступность, не доставка)");}catch(Exception e){result.put("Cloudflare","Нет ответа");}finally{if(conn!=null)conn.disconnect();}
            try{u.guard(account);MagicUpdate416.Meta cur=u.current(),trial=u.test();List<MagicUpdate416.Meta> files=u.inventory();long active=0,other=0;int stale=0;for(MagicUpdate416.Meta m:files){if(MagicUpdate416.same(cur,m.id)||MagicUpdate416.same(trial,m.id))active+=m.size;else{other+=m.size;stale++;}}result.put("Обновления",trial!=null?"Тест: "+trial.version:cur!=null?"Опубликовано: "+cur.version:"Нет публикации");result.put("Активные APK (метаданные)",storageSize432(active));result.put("Другие записи обновлений",stale+" · до "+storageSize432(other));}catch(Exception e){result.put("Обновления","Не удалось проверить каталог");}
            result.put("Свободное место устройства",storageSize432(localFree));
            runOnUiThread(()->{diagnosticBusy417=false;if(!ownerAlive413(account)||!account.equals(diagnosticAccount417))return;diagnosticRows417=result;diagnosticAt417=System.currentTimeMillis();StringBuilder b=new StringBuilder("MASTER PRO — техническая диагностика\n").append(formatDate(new Date(diagnosticAt417),"dd.MM.yyyy HH:mm:ss")).append("\n");for(Map.Entry<String,String> e:result.entrySet())b.append(e.getKey()).append(": ").append(e.getValue()).append('\n');b.append("\nУведомления:\n").append(push).append("\n\nРазмеры приблизительные; доставка push не подтверждается HTTP-ответом.\n");diagnosticReport417=b.toString();if("Настройки".equals(page)&&"Диагностика системы".equals(settings39))render();});
        },"mp-diagnostics").start();
    }
    private File[] copies434(){File[] f=backupDir48().listFiles((d,n)->n.endsWith(".json"));if(f==null)return new File[0];Arrays.sort(f,(a,b)->Long.compare(b.lastModified(),a.lastModified()));return f;}
    private void backup434(){File[] fs=copies434();File latest=null;long stamp=0;for(File f:fs)try{JSONObject b=readLocal36(f);checkCopy36(b);if(b.optLong("createdAt",f.lastModified())>stamp){stamp=b.optLong("createdAt",f.lastModified());latest=f;}}catch(Exception ignored){}LinearLayout h=hero434("Последняя проверенная локальная копия",latest==null?"Нет копии":formatDate(new Date(stamp),"dd.MM.yyyy HH:mm"),latest==null?attentionColor44(7):GREEN);if(latest!=null)h.addView(center456(String.format(Locale.US,"%.1f КБ · На устройстве",latest.length()/1024.0),13,false));if(prefs().getBoolean("backupError36",false))h.addView(muted("Последнее автоматическое копирование завершилось ошибкой",13));LinearLayout c=card(content);row434(c,7,"Заказы",String.valueOf(orders.length()),DARK);row434(c,7,"Клиенты",String.valueOf(clientCount411(false)),DARK);row434(c,7,"Доп. расходы",String.valueOf(expenses.length()),DARK);if(cloudOwner48){LinearLayout a=card(content);Switch sw=new Switch(this);sw.setText("Ежедневная копия при запуске");sw.setTextColor(DARK);sw.setChecked(prefs().getBoolean("auto26",true));a.addView(sw);sw.setOnCheckedChangeListener((v,on)->{prefs().edit().putBoolean("auto26",on).apply();if(on){autoBackup();render();}});a.addView(muted("До 7 ежедневных копий; страховочные копии хранятся отдельно.",12));}if(can48("backupExport")){content.addView(button("Создать резервную копию",()->{try{writeLocal36("manual-"+System.currentTimeMillis()+".json");toast("Локальная копия создана");render();}catch(Exception e){log36("manualBackup434",e);toast("Не удалось создать копию");}}));content.addView(secondary("Экспорт в файл",()->createBackup()));}if(can48("backupExport")||can48("backupImport"))content.addView(secondary("История резервных копий · "+fs.length,()->backupHistory434()));if(can48("backupImport"))content.addView(secondary("Восстановить из файла",()->selectBackup()));content.addView(muted("Копии содержат персональные данные. Переписка и вложения не включаются. При восстановлении облачная база может измениться.",12));}
    private void backupHistory434(){File[] fs=copies434();if(fs.length==0){toast("Копий пока нет");return;}String[] names=new String[fs.length];for(int i=0;i<fs.length;i++)names[i]=formatDate(new Date(fs[i].lastModified()),"dd.MM.yyyy HH:mm")+" · "+String.format(Locale.US,"%.1f КБ",fs[i].length()/1024.0)+"\n"+fs[i].getName();dialog4().setTitle("История резервных копий").setItems(names,(d,i)->{File f=fs[i];try{JSONObject b=readLocal36(f);checkCopy36(b);AlertDialog.Builder a=dialog4().setTitle("Копия проверена").setMessage(names[i]+"\nЗаказов: "+b.getJSONArray("orders").length()+"\nРасходов: "+(b.optJSONArray("expenses")==null?0:b.optJSONArray("expenses").length())).setNegativeButton("Закрыть",null);if(can48("backupImport"))a.setPositiveButton("Просмотр и восстановление",(x,w)->preview36(b));if(can48("backupExport"))a.setNeutralButton("Экспорт",(x,w)->{dailyExport=f;Intent intent=new Intent(Intent.ACTION_CREATE_DOCUMENT);intent.addCategory(Intent.CATEGORY_OPENABLE);intent.setType("application/json");intent.putExtra(Intent.EXTRA_TITLE,f.getName());try{startActivityForResult(intent,203);}catch(Exception e){dailyExport=null;toast("Ошибка экспорта");}});a.show();}catch(Exception e){toast("Копия повреждена или несовместима");}}).show();}
    private String syncLastEvent434=""; private String syncLogAccount434="";
    private void syncLog434(){if(!cloudOwner48||!localReady48)return;String event=ownerSyncMessage491+" · очередь: "+pendingCloud491.size();if(event.equals(syncLastEvent434)&&uid48.equals(syncLogAccount434))return;syncLastEvent434=event;syncLogAccount434=uid48;String old=prefs().getString("syncLog434","");String next=formatDate(new Date(),"dd.MM HH:mm:ss")+" · "+event+"\n"+old;prefs().edit().putString("syncLog434",next.substring(0,Math.min(12000,next.length()))).apply();}
    private void cloudSyncSettings49(){boolean online=hasInternet48();int waiting=pendingCloud491.size(),rejected=0;boolean queueOk=true;if(!cloudOwner48){waiting=0;try{JSONObject q=teamQueue494();Iterator<String> it=q.keys();while(it.hasNext()){String st=q.getJSONObject(it.next()).optString("state");if("rejected".equals(st))rejected++;else if(!"accepted".equals(st))waiting++;}}catch(Exception e){queueOk=false;}}String status=!online?"Нет интернета":cloudOwner48&&hasConflict435()?"Конфликт синхронизации":!queueOk?"Ошибка очереди":rejected>0?"Есть отклонённые правки":waiting>0?"Ожидают отправки":cloudOwner48&&ownerSyncReady491?"Очередь пуста":"Проверка подключения";LinearLayout h=hero434("Magic Cloud",status,(!online||hasConflict435()||rejected>0)?attentionColor44(3):BLUE);syncStatusLabel491=muted(cloudOwner48?ownerSyncMessage491+" · Ожидают отправки: "+pendingCloud491.size():"Назначенные заявки синхронизируются при подключении",13);h.addView(syncStatusLabel491);long last=prefs().getLong("syncConfirmed434",0);h.addView(center456(last==0?"Подтверждение сервера ещё не записано":"Последнее подтверждение: "+formatDate(new Date(last),"dd.MM HH:mm:ss"),12,false));LinearLayout c=card(content);row434(c,4,"Сеть",online?"Доступна":"Нет сети",online?GREEN:attentionColor44(3));TextView server=muted("Firestore: проверка…",13);c.addView(server);row434(c,4,"Локальная база",localReady48&&!blocked36?"Доступна":"Недоступна",localReady48&&!blocked36?GREEN:attentionColor44(7));row434(c,4,"Ожидают отправки",queueOk?String.valueOf(waiting):"Неизвестно",waiting>0?attentionColor44(3):DARK);row434(c,5,"Конфликты",cloudOwner48?(hasConflict435()?"Обнаружен":"Не обнаружен"):queueOk?String.valueOf(rejected):"Неизвестно",hasConflict435()||rejected>0?attentionColor44(3):DARK);LinearLayout data=card(content);data.addView(text("Локальные рабочие данные",17,true));row434(data,7,cloudOwner48?"Заказы":"Назначенные заявки",String.valueOf(orders.length()),DARK);if(cloudOwner48){row434(data,7,"Клиенты",String.valueOf(clientCount411(false)),DARK);row434(data,7,"Доп. расходы",String.valueOf(expenses.length()),DARK);}content.addView(button("Синхронизировать сейчас",()->retrySync434()));if(cloudOwner48&&hasConflict435())content.addView(secondary("Разрешить конфликт",()->checkConflict434()));content.addView(secondary("Журнал синхронизации",()->dialog4().setTitle("Журнал синхронизации").setMessage(prefs().getString("syncLog434","События ещё не записаны")).setPositiveButton("Закрыть",null).show()));content.addView(secondary("Диагностика уведомлений",()->dialog4().setTitle("Уведомления").setMessage(ChatPushService413.diagnostics(this,uid48)).setPositiveButton("Закрыть",null).show()));content.addView(secondary("Технические ошибки",()->journal36()));final String account=uid48;if(!online){server.setText("Firestore: не проверен без сети");return;}DocumentReference ref=cloudOwner48?ownerState49():db48.collection("users").document(account);ref.get(Source.SERVER).addOnCompleteListener(t->{if(!account.equals(uid48)||!server.isAttachedToWindow())return;server.setText(t.isSuccessful()?"Firestore: сервер ответил":"Firestore: нет подтверждения сервера");if(cloudOwner48&&t.isSuccessful()&&(!t.getResult().exists()||!"ready".equals(t.getResult().getString("phase")))){Button b=button("Первый перенос / продолжить перенос",()->confirmImport49());if(!prefs().getBoolean("cloudImported49",false))c.addView(b);}if(t.isSuccessful())prefs().edit().putLong("syncConfirmed434",System.currentTimeMillis()).apply();});syncLog434();}
    private void retrySync434(){if(!hasInternet48()){toast("Нет интернета");return;}if(!cloudOwner48){nextTeamPoll494=0;pumpMaster494();render();return;}if(hasConflict435()){checkConflict434();return;}if(ownerSyncBusy491||teamApplyBusy494||ownerSyncStarting491){toast("Синхронизация уже выполняется");return;}retryAt4151.clear();retryCount4151.clear();stopOwnerSync491();startOwnerSync491();toast("Запрошена повторная синхронизация");render();}
    private static boolean same435(Object a,Object b){
        if(a==b)return true;if(a==null||b==null)return false;
        if(a instanceof JSONObject&&b instanceof JSONObject){JSONObject x=(JSONObject)a,y=(JSONObject)b;if(x.length()!=y.length())return false;Iterator<String> it=x.keys();while(it.hasNext()){String k=it.next();if(!y.has(k)||!same435(x.opt(k),y.opt(k)))return false;}return true;}
        if(a instanceof JSONArray&&b instanceof JSONArray){JSONArray x=(JSONArray)a,y=(JSONArray)b;if(x.length()!=y.length())return false;for(int i=0;i<x.length();i++)if(!same435(x.opt(i),y.opt(i)))return false;return true;}
        if(a instanceof Number&&b instanceof Number)return Double.compare(((Number)a).doubleValue(),((Number)b).doubleValue())==0;
        return a.equals(b);
    }
    private static final Set<String> SAFE435=new HashSet<>(Arrays.asList("name","phone","address","device","problem","notes","type","date"));
    private String remote435(String key,DocumentSnapshot doc)throws Exception{
        if(!doc.exists()||Boolean.TRUE.equals(doc.getBoolean("deleted")))return null;
        String raw=doc.getString("json");if(raw==null)throw new IOException("Нет содержимого записи");
        JSONObject o=new JSONObject(raw);if(key.startsWith("o:"))applyLive497(o,doc);return o.toString();
    }
    private String autoMerge435(String key,String local,String remote)throws Exception{
        String base=bases435.get(key);if(base==null||local==null||remote==null||!key.startsWith("o:"))return null;
        JSONObject b=new JSONObject(base),l=new JSONObject(local),r=new JSONObject(remote),out=new JSONObject(remote);if(deleted401(l)||deleted401(r)||deleted401(b))return null;
        Set<String> fields=new HashSet<>();Iterator<String> it=b.keys();while(it.hasNext())fields.add(it.next());it=l.keys();while(it.hasNext())fields.add(it.next());
        for(String k:fields){if("updatedAt".equals(k))continue;Object bv=b.opt(k),lv=l.opt(k),rv=r.opt(k);if(same435(bv,lv))continue;if(same435(lv,rv))continue;if(!SAFE435.contains(k)||!same435(bv,rv))return null;if(l.has(k))out.put(k,lv);else out.remove(k);}
        return out.toString();
    }
    private void autoResolve435(String key){
        if(!bases435.containsKey(key)||resolving435||!cloudOwner48||ownerSyncConflict491)return;
        final String account=uid48,local=currentLocal491().get(key);final Long base=pendingCloud491.get(key);if(base==null)return;
        resolving435=true;docForKey491(key).get(Source.SERVER).addOnCompleteListener(task->{resolving435=false;
            try{if(task.isSuccessful()&&account.equals(uid48)&&cloudOwner48&&!ownerSyncBusy491&&!editing&&Objects.equals(base,pendingCloud491.get(key))&&Objects.equals(local,currentLocal491().get(key))){DocumentSnapshot doc=task.getResult();String remote=remote435(key,doc),merged=autoMerge435(key,local,remote);if(merged!=null)resolve435(account,key,base,local,doc,merged,false);}}catch(Exception e){log36("autoMerge435",e);}finally{sendPending491();}
        });
    }
    private void checkConflict434(){
        if(!cloudOwner48||!hasInternet48()||resolving435||ownerSyncBusy491||teamApplyBusy494){toast("Дождитесь окончания текущей операции");return;}
        if(ownerSyncConflict491){toast("Защита локальной базы активна. Проверьте технический журнал");return;}
        if(pendingCloud491.isEmpty()){toast("Очередь недоступна. Проверьте журнал; база не изменена");return;}
        final String account=uid48;final LinkedHashMap<String,Long> queue=new LinkedHashMap<>(pendingCloud491);final Map<String,String> local=currentLocal491();
        ArrayList<com.google.android.gms.tasks.Task<DocumentSnapshot>> tasks=new ArrayList<>();for(String k:queue.keySet())tasks.add(docForKey491(k).get(Source.SERVER));
        com.google.android.gms.tasks.Tasks.whenAllComplete(tasks).addOnCompleteListener(done->{
            if(!account.equals(uid48)||!cloudOwner48||ownerSyncBusy491||!queue.equals(pendingCloud491)||!local.equals(currentLocal491())){toast("Данные изменились, повторите проверку");return;}
            int i=0;for(String k:queue.keySet()){com.google.android.gms.tasks.Task<DocumentSnapshot> t=tasks.get(i++);if(!t.isSuccessful()){toast("Сервер не подтвердил данные");return;}DocumentSnapshot doc=t.getResult();if(revision491(doc)!=queue.get(k)){try{showConflict435(account,k,queue.get(k),local.get(k),doc);}catch(Exception e){log36("showConflict435",e);toast("Не удалось прочитать редакции");}return;}}
            if(ownerSyncConflict491){toast("Нет различий ревизий. Проверьте журнал; защита базы сохранена");return;}conflicts435.clear();sendPending491();render();
        });
    }
    private String field435(String k){switch(k){case "name":return "Клиент";case "phone":return "Телефон";case "address":return "Адрес";case "device":return "Устройство";case "problem":return "Неисправность";case "notes":return "Примечания";case "type":return "Тип заказа";case "date":return "Дата";case "price":return "Стоимость";case "expense":return "Расходы";case "status":return "Статус";case "updatedAt":return "Время изменения";case "completedAt":return "Время завершения";case "assignedName493":return "Мастер";default:return k;}}
    private String value435(Object o){return o==null||o==JSONObject.NULL?"—":String.valueOf(o);}
    private void showConflict435(String account,String key,long base,String local,DocumentSnapshot doc)throws Exception{
        String remote=remote435(key,doc);String label=key.startsWith("o:")?"Заказ №"+new JSONObject(local!=null?local:remote!=null?remote:"{}").optLong("id"):key.startsWith("e:")?"Расход":"Карточки клиентов";
        LinearLayout body=vertical();body.setPadding(dp(18),dp(8),dp(18),dp(12));body.addView(muted(label+" · телефон "+base+" / облако "+revision491(doc),14));
        if(local!=null&&remote!=null){JSONObject l=new JSONObject(local),r=new JSONObject(remote);Set<String> fields=new TreeSet<>();Iterator<String> it=l.keys();while(it.hasNext())fields.add(it.next());it=r.keys();while(it.hasNext())fields.add(it.next());
            for(String k:fields)if(!same435(l.opt(k),r.opt(k))){LinearLayout c=card(body);c.addView(text(field435(k),14,true));c.addView(muted("Телефон: "+value435(l.opt(k)),13));c.addView(muted("Облако: "+value435(r.opt(k)),13));}
        }else body.addView(muted("Одна из редакций удалена. Выберите её только после проверки.",14));
        body.addView(button("Принять облачную редакцию",()->confirmResolve435(account,key,base,local,doc,remote,true)));
        body.addView(secondary("Сохранить локальную редакцию",()->confirmResolve435(account,key,base,local,doc,local,false)));
        if(local!=null&&remote!=null&&key.startsWith("o:")){JSONObject l=new JSONObject(local),r=new JSONObject(remote),merged=new JSONObject(remote);LinearLayout choices=card(body);choices.addView(text("Объединение независимых полей",16,true));choices.addView(muted("Остальные поля, включая связанные финансовые данные и статус, сохраняются из облака.",13));for(String k:SAFE435){if(same435(l.opt(k),r.opt(k)))continue;CheckBox cb=new CheckBox(this);cb.setText("Взять с телефона: "+field435(k)+" — "+value435(l.opt(k)));choices.addView(cb);cb.setOnCheckedChangeListener((v,on)->{try{JSONObject from=on?l:r;if(from.has(k))merged.put(k,from.opt(k));else merged.remove(k);}catch(Exception e){log36("choice435",e);}});}choices.addView(button("Сохранить объединённую редакцию",()->confirmResolve435(account,key,base,local,doc,merged.toString(),false)));}
        android.widget.ScrollView scroll=new android.widget.ScrollView(this);scroll.addView(body);AlertDialog a=dialog4().setTitle("Разрешение конфликта").setView(scroll).setNegativeButton("Закрыть",null).create();a.show();
    }
    private void confirmResolve435(String account,String key,long base,String local,DocumentSnapshot doc,String chosen,boolean accept){dialog4().setTitle("Подтвердить редакцию").setMessage("Будут сохранены обе исходные редакции в страховочном файле. Выбранная редакция будет применена после повторной проверки сервера.").setNegativeButton("Отмена",null).setPositiveButton("Подтвердить",(d,w)->resolve435(account,key,base,local,doc,chosen,accept)).show();}
    private void resolve435(String account,String key,long base,String local,DocumentSnapshot doc,String chosen,boolean accept){
        if(!account.equals(uid48)||!cloudOwner48||resolving435||ownerSyncBusy491||teamApplyBusy494||ownerSyncConflict491||editing||!Objects.equals(base,pendingCloud491.get(key))||!Objects.equals(local,currentLocal491().get(key))){toast("Данные изменились. Повторите проверку");return;}resolving435=true;
        docForKey491(key).get(Source.SERVER).addOnCompleteListener(t->{try{
            if(!t.isSuccessful()||!account.equals(uid48)||!cloudOwner48||ownerSyncBusy491||teamApplyBusy494||ownerSyncConflict491||editing||!Objects.equals(base,pendingCloud491.get(key))||!Objects.equals(local,currentLocal491().get(key))||revision491(t.getResult())!=revision491(doc)){toast("Редакция изменилась. Повторите проверку");return;}
            String remote=remote435(key,t.getResult());writeLocal36("before-smart-sync-"+System.currentTimeMillis()+".json");
            JSONObject archive=snapshot36();archive.put("conflictKey435",key);archive.put("local435",local==null?JSONObject.NULL:local);archive.put("remote435",remote==null?JSONObject.NULL:remote);archive.put("remoteRevision435",revision491(doc));
            File folder=new File(backupDir48(),"conflicts");if(!folder.exists()&&!folder.mkdirs())throw new IOException();android.util.AtomicFile af=new android.util.AtomicFile(new File(folder,"conflict-"+System.currentTimeMillis()+".json"));FileOutputStream out=af.startWrite();try{out.write(archive.toString().getBytes("UTF-8"));af.finishWrite(out);}catch(Exception e){af.failWrite(out);throw e;}
            JSONArray nextOrders=orders,nextExpenses=expenses;JSONObject nextClients=deletedClients411;
            if(key.startsWith("c:")){if(chosen==null)throw new IOException();nextClients=new JSONObject(chosen);}else{JSONArray src=key.startsWith("o:")?orders:expenses,arr=new JSONArray();boolean found=false;for(int j=0;j<src.length();j++){JSONObject item=src.getJSONObject(j);if(key.substring(2).equals(item.optString("cloudId49"))){found=true;if(chosen!=null)arr.put(new JSONObject(chosen));}else arr.put(item);}if(!found&&chosen!=null)arr.put(new JSONObject(chosen));if(key.startsWith("o:"))nextOrders=arr;else nextExpenses=arr;}
            validateBackup(nextOrders);validateExpenses(nextExpenses);Set<Long> ids=new HashSet<>();long max=0;for(int j=0;j<nextOrders.length();j++){long id=nextOrders.getJSONObject(j).optLong("id");if(id<=0||id==Long.MAX_VALUE||!ids.add(id))throw new IOException("Повтор номера");max=Math.max(max,id);}
            stopOwnerSync491();orders=nextOrders;expenses=nextExpenses;deletedClients411=nextClients;nextId=Math.max(nextId,max+1);versionsCloud491.put(key,revision491(doc));
            // Accept cloud without writing it back. Other choices use the existing revision-checked transaction.
            if(accept)pendingCloud491.remove(key);else pendingCloud491.put(key,revision491(doc));bases435.remove(key);conflicts435.remove(key);ownerSyncConflict491=false;applyingCloud491=true;try{save();}finally{applyingCloud491=false;}ownerSyncMessage491="Редакция сохранена, проверяем отправку";startOwnerSync491();render();toast("Редакция сохранена");
        }catch(Exception e){log36("resolve435",e);toast("Не удалось разрешить конфликт. Проверьте журнал");}finally{resolving435=false;sendPending491();}});
    }


    private void confirmImport49(){
        if(!cloudOwner48||!cloudAllowed48||importing49)return;
        dialog4().setTitle("Перенос базы в Firebase")
            .setMessage("Сначала в памяти приложения будет сохранена резервная копия. Затем в облако загрузятся все существующие заявки и расходы. Локальная база не удаляется. Не закрывай приложение до завершения.")
            .setNegativeButton("Отмена",null).setPositiveButton("Начать",(d,w)->prepareImport49()).show();
    }
    private void prepareImport49(){
        if(importing49||!cloudOwner48||!cloudAllowed48)return;
        importing49=true;
        final String account=uid48;
        final String device;
        final ArrayList<ImportItem49> items=new ArrayList<>();
        final int ordersTotal=orders.length(),expensesTotal=expenses.length();
        final long[] largestOrder={0};
        try{
            // Снимок пишется ДО присвоения облачных идентификаторов.
            writeLocal36("before-cloud-49-"+System.currentTimeMillis()+".json");
            device=deviceId49();
            boolean changed=false;
            DocumentReference base=db48.collection("ownerData").document(account);
            for(int i=0;i<orders.length();i++){
                JSONObject item=orders.getJSONObject(i);
                String cloudId=item.optString("cloudId49","");
                if(cloudId.isEmpty()){cloudId=UUID.randomUUID().toString();item.put("cloudId49",cloudId);changed=true;}
                long localId=item.optLong("id");largestOrder[0]=Math.max(largestOrder[0],localId);
                if(item.toString().getBytes("UTF-8").length>900000)throw new IOException("Заказ превышает лимит Firestore");
                Map<String,Object> map=new HashMap<>();map.put("json",item.toString());map.put("legacyId",localId);
                map.put("updatedAt",FieldValue.serverTimestamp());map.put("schema",1);
                items.add(new ImportItem49(base.collection("orders").document(cloudId),map));
            }
            for(int i=0;i<expenses.length();i++){
                JSONObject item=expenses.getJSONObject(i);
                String cloudId=item.optString("cloudId49","");
                if(cloudId.isEmpty()){cloudId=UUID.randomUUID().toString();item.put("cloudId49",cloudId);changed=true;}
                if(item.toString().getBytes("UTF-8").length>900000)throw new IOException("Расход превышает лимит Firestore");
                Map<String,Object> map=new HashMap<>();map.put("json",item.toString());
                map.put("updatedAt",FieldValue.serverTimestamp());map.put("schema",1);
                items.add(new ImportItem49(base.collection("expenses").document(cloudId),map));
            }
            if(deletedClients411.toString().getBytes("UTF-8").length>900000)throw new IOException("История клиентов превышает лимит Firestore");
            Map<String,Object> clients=new HashMap<>();clients.put("json",deletedClients411.toString());
            clients.put("updatedAt",FieldValue.serverTimestamp());clients.put("schema",1);
            items.add(new ImportItem49(base.collection("meta").document("deletedClients"),clients));
            if(changed)save();
        }catch(Exception e){importing49=false;log36("cloud49prepare",e);toast("Не удалось подготовить копию. Данные не отправлены.");return;}

        TextView progress=text("Подключение к Firestore…",15,false);progress.setPadding(dp(20),dp(15),dp(20),dp(15));
        AlertDialog loading=dialog4().setTitle("Перенос в облако").setView(progress).setCancelable(false)
            .setNegativeButton("Завершить позже",(d,w)->{
                importing49=false;
                toast("Перенос приостановлен. Можно продолжить позже.");
            }).create();
        loading.show();
        final DocumentReference state=ownerState49();
        db48.runTransaction(tx->{
            DocumentSnapshot existing=tx.get(state);
            if(existing.exists()){
                if("ready".equals(existing.getString("phase")))
                    throw new FirebaseFirestoreException("Облачная база уже готова",FirebaseFirestoreException.Code.FAILED_PRECONDITION);
                if(!device.equals(existing.getString("device")))
                    throw new FirebaseFirestoreException("Перенос выполнялся с другого устройства",FirebaseFirestoreException.Code.PERMISSION_DENIED);
            }else{
                Map<String,Object> init=new HashMap<>();init.put("phase","importing");init.put("schema",1);
                init.put("device",device);init.put("startedAt",FieldValue.serverTimestamp());
                tx.set(state,init);
            }
            return null;
        }).addOnCompleteListener(t->{
            if(!importing49)return;
            if(!t.isSuccessful()){
                finishImport49(loading,"Перенос не начат. Облачная база уже создана либо нет доступа к серверу.",false);return;
            }
            uploadImport49(items,0,ordersTotal,expensesTotal,largestOrder[0],account,state,loading,progress);
        });
    }
    private void uploadImport49(List<ImportItem49> items,int start,int ordersTotal,int expensesTotal,long maxId,
                                 String account,DocumentReference state,AlertDialog loading,TextView progress){
        if(!importing49)return;
        if(!cloudOwner48||!cloudAllowed48||!account.equals(uid48)){
            finishImport49(loading,"Аккаунт изменился. При следующем входе повтори перенос.",false);return;
        }
        if(start>=items.size()){
            progress.setText("Проверяем количество записей на сервере…");
            db48.collection("ownerData").document(account).collection("orders").count().get(AggregateSource.SERVER)
                .addOnCompleteListener(o->{
                    if(!importing49)return;
                    if(!o.isSuccessful()||o.getResult()==null||o.getResult().getCount()!=ordersTotal){
                        finishImport49(loading,"Не удалось подтвердить количество заказов. Повтори перенос.",false);return;
                    }
                    db48.collection("ownerData").document(account).collection("expenses").count().get(AggregateSource.SERVER)
                        .addOnCompleteListener(e->{
                            if(!importing49)return;
                            if(!e.isSuccessful()||e.getResult()==null||e.getResult().getCount()!=expensesTotal){
                                finishImport49(loading,"Не удалось подтвердить количество расходов. Повтори перенос.",false);return;
                            }
                            Map<String,Object> ready=new HashMap<>();ready.put("phase","ready");
                            ready.put("orderCount",ordersTotal);ready.put("expenseCount",expensesTotal);
                            ready.put("nextOrderId",Math.max(nextId,maxId+1));ready.put("completedAt",FieldValue.serverTimestamp());
                            state.update(ready).addOnCompleteListener(done->{
                                if(!importing49)return;
                                if(done.isSuccessful()){
                                    prefs().edit().putBoolean("cloudImported49",true).apply();
                                    startOwnerSync491();
                                    finishImport49(loading,"Все старые записи перенесены. Локальная база сохранена. Обновления из облака подключаются автоматически.",true);
                                }else finishImport49(loading,"Данные загружены, но подтверждение не записано. Повтори проверку.",false);
                            });
                        });
                });
            return;
        }
        final int end=Math.min(start+10,items.size());
        progress.setText("Загружено записей: "+start+" из "+items.size());
        WriteBatch batch=db48.batch();
        for(int i=start;i<end;i++)batch.set(items.get(i).ref,items.get(i).data);
        batch.commit().addOnCompleteListener(t->{
            if(!importing49)return;
            if(t.isSuccessful())uploadImport49(items,end,ordersTotal,expensesTotal,maxId,account,state,loading,progress);
            else finishImport49(loading,"Соединение прервалось. Резервная и локальная базы сохранены. Повтори перенос.",false);
        });
    }
    private void finishImport49(AlertDialog dialog,String message,boolean success){
        importing49=false;
        if(dialog.isShowing())dialog.dismiss();
        if(isFinishing()||isDestroyed())return;
        dialog4().setTitle(success?"Перенос завершён":"Перенос не завершён")
            .setMessage(message).setPositiveButton("Хорошо",(d,w)->{if(cloudAllowed48)render();}).show();
    }
    private void settings() {
        if(settings39.isEmpty()){
            LinearLayout brand=horizontal(); brand.setBackground(shape(0xff193a70,16)); brand.setPadding(dp(12),dp(12),dp(12),dp(12));
            ImageView logo=new ImageView(this); logo.setImageResource(R.drawable.masterpro_brand_mark); logo.setBackground(shape(0xfff4f7fc,14)); brand.addView(logo,new LinearLayout.LayoutParams(dp(48),dp(48)));
            LinearLayout labels=vertical(); labels.setPadding(dp(12),0,0,0); TextView name=text("Мастер PRO",22,true); name.setTextColor(WHITE); labels.addView(name); TextView ver=text("Версия "+version434()+" Magic Design Studio",12,false); ver.setTextColor(0xffc7d7ef); labels.addView(ver); brand.addView(labels,new LinearLayout.LayoutParams(0,-2,1)); content.addView(brand);
            LinearLayout accountGroup=settingsGroup39("Google Cloud");settingsRow39(accountGroup,4,"Учётная запись","Google · "+(cloudOwner48?"Владелец":"Мастер"));
            if(cloudOwner48)settingsRow39(accountGroup,4,"Управление доступом","Мастера, лицензии и блокировка");
            if(cloudOwner48){settingsRow39(accountGroup,4,"Облачное хранилище","Оценка и очистка переписки");settingsRow39(accountGroup,4,"Диагностика системы","Состояние сервисов и технический отчёт");}
            settingsRow39(accountGroup,4,"Синхронизация",cloudOwner48?"Автоматически · Firebase Firestore":"Назначенные заявки · Team Sync");
            LinearLayout g=settingsGroup39("Персонализация");
            settingsRow39(g,0,"Оформление","Тема и главный экран");
            g=settingsGroup39("Управление"); settingsRow39(g,3,"Напоминания","Уведомления о заказах"); settingsRow39(g,3,"Распознавание речи","Magic Voice Intelligence · Whisper"); if(can48("ordersDelete"))settingsRow39(g,8,"Корзина","Заказы: "+trashOrders403().size()+" · Клиенты: "+clientCount411(true)); g=settingsGroup39("Данные и безопасность"); if(can48("backupExport")||can48("backupImport"))settingsRow39(g,4,"Резервное копирование","Создание и восстановление копий"); settingsRow39(g,5,"Безопасность","Защита и сохранность данных");
            g=settingsGroup39("Информация"); settingsRow39(g,7,"О приложении","Версия и информация о программе"); return;
        }
        if(settings39.startsWith("tf496/")){tfPage();return;}
        if(settings39.startsWith("team496/")){if(cloudOwner48)teamPage496();return;}
        if(settings39.equals("Управление доступом")){if(cloudOwner48)adminSettings48();return;}
        if(!systemCenter434())content.addView(settings39.equals("Облачное хранилище")?action453("‹ Все настройки",()->onBackPressed()):secondary("‹ Все настройки",()->onBackPressed()));
        if(settings39.equals("Учётная запись")){accountSettings48();return;}
        if(settings39.equals("Управление доступом")){if(cloudOwner48)adminSettings48();return;}
        if(settings39.equals("Синхронизация")){cloudSyncSettings49();return;}
        if(settings39.equals("Диагностика системы")){if(cloudOwner48)diagnosticScreen417();return;}
        if(settings39.equals("Облачное хранилище")){if(cloudOwner48)storageScreen413();return;}
        if(settings39.equals("Напоминания")){reminderSettings482();return;}
        if(settings39.equals("Распознавание речи")){sttSettings491();return;}
        if(settings39.equals("Корзина")){smartTrash4172();return;}
        if(settings39.equals("Удалённые заказы")){content.addView(secondary("‹ Корзина",()->onBackPressed()));trashScreen403();return;}
        if(settings39.equals("Удалённые клиенты")){content.addView(secondary("‹ Корзина",()->onBackPressed()));trashClientsScreen411();return;}
        if(settings39.equals("Резервное копирование")){backup434();return;}
        if(settings39.equals("О приложении")){about434();return;}
        if(settings39.equals("Оформление")||settings39.equals("Главный экран")){
            appearance469(); return;
        }
        LinearLayout c=card(content); c.addView(text(settings39,19,true));
        switch(settings39){
            case "Безопасность":
                c.addView(muted("Данные хранятся локально. При восстановлении проверяется резервная копия. Храните внешнюю копию в безопасном месте.",14));
                c.addView(muted("Последняя ежедневная копия: "+prefs().getString("backupDay26","нет"),14));
                if(prefs().getBoolean("backupError36",false)) c.addView(text("Последнее копирование завершилось ошибкой",14,true));
                c.addView(button("Резервное копирование",()->openSettings39("Резервное копирование"))); c.addView(secondary("Журнал ошибок",()->openSettings39("Журнал ошибок"))); break;
            case "Журнал ошибок": c.addView(muted("Локальный технический журнал: просмотр, экспорт и очистка.",14)); c.addView(button("Открыть журнал",()->journal36())); break;
            case "О приложении":
                break;
        }
    }
    private void appearance469(){
        LinearLayout themes=settingsGroup39("Тема приложения");
        String current=studioTheme423();
        String[] names={"Светлая","Тёмная","Системная","AMOLED","По расписанию"};
        String[] symbols={"☀","☾","▣","●","◷"};
        for(int i=0;i<names.length;i++){
            if(i>0)line454(themes);
            final String choice=names[i];
            LinearLayout row=horizontal(); row.setMinimumHeight(dp(48));
            TextView icon=text(symbols[i],22,false); icon.setTextColor(BLUE);
            row.addView(icon,new LinearLayout.LayoutParams(dp(36),-2));
            row.addView(text(choice,16,false),new LinearLayout.LayoutParams(0,-2,1));
            boolean checked=choice.equals(current);
            TextView mark=text(checked?"✓":"",22,true); mark.setTextColor(BLUE); row.addView(mark);
            row.setContentDescription(choice+(checked?", выбрана":"")); row.setFocusable(true);
            row.setOnClickListener(v->{if(!choice.equals(studioTheme423())){studioPrefs423().edit().putString("theme",choice).apply();recreate();}});
            themes.addView(row,new LinearLayout.LayoutParams(-1,-2));
        }
        studioPanel423();
        LinearLayout blocks=settingsGroup39("Главный экран");
        String[] labels={"Финансовая сводка","Счётчики заказов","Заказы за месяц"};
        for(int i=0;i<homeBlockIds433.length;i++){
            if(i>0)line454(blocks);
            final int id=homeBlockIds433[i];
            Switch toggle=new Switch(this); toggle.setText(labels[i]); toggle.setTextColor(DARK);
            toggle.setTextSize(16); toggle.setMinHeight(dp(48)); toggle.setSwitchPadding(dp(12));
            toggle.setChecked(homeVisible(id));
            toggle.setThumbTintList(android.content.res.ColorStateList.valueOf(WHITE));
            toggle.setTrackTintList(new android.content.res.ColorStateList(new int[][]{new int[]{android.R.attr.state_checked},new int[]{}},new int[]{0xff34c759,darkMode?0xff636366:0xffd1d1d6}));
            toggle.setOnCheckedChangeListener((v,on)->prefs().edit().putBoolean("home26_"+id,on).apply());
            blocks.addView(toggle,new LinearLayout.LayoutParams(-1,-2));
        }
    }
    private void studioChoice423(LinearLayout parent,String label,String[] names,int selected,java.util.function.IntConsumer choose){
        if(parent.getChildCount()>0)line454(parent);
        LinearLayout row=horizontal();row.setMinimumHeight(dp(48));row.addView(text(label,15,false),new LinearLayout.LayoutParams(0,-2,1));TextView value=text(names[Math.max(0,Math.min(names.length-1,selected))]+" ›",13,true);value.setTextColor(BLUE);row.addView(value);row.setFocusable(true);row.setOnClickListener(v->dialog4().setTitle(label).setSingleChoiceItems(names,selected,(d,i)->{d.dismiss();choose.accept(i);}).setNegativeButton("Отмена",null).show());parent.addView(row);
    }
    private void studioSet423(String key,int value){studioPrefs423().edit().putInt(key,value).apply();recreate();}
    private void reminderSetting482(SharedPreferences p,String key,boolean value){if(!MagicSmartReminder.allowed(this,uid48)||p!=MagicSmartReminder.settings(this,uid48))return;p.edit().putBoolean(key,value).apply();MagicSmartReminder.refresh(this);render();}
    private void reminderSettings482(){
        final String account=uid48;final SharedPreferences p=MagicSmartReminder.settings(this,account);MagicSmartReminder.channel(this);
        boolean enabled=p.getBoolean("enabled",true);LinearLayout top=card(content);studioToggle423(top,"Умные напоминания",enabled,on->reminderSetting482(p,"enabled",on));
        if(cloudOwner48){Switch team=studioToggle423(top,"Также по заявкам команды",p.getBoolean("team",false),on->reminderSetting482(p,"team",on));team.setEnabled(enabled);}
        top.addView(muted("Напоминания на этом телефоне · не изменяют заказы и права доступа",12));
        content.addView(muted("АВТОМАТИЧЕСКИЕ НАПОМИНАНИЯ",12));LinearLayout c=card(content);
        for(int i=0;i<5;i++){final int kind=i;boolean on=p.getBoolean("kind"+i,true);Switch sw=studioToggle423(c,MagicReminderPolicy.LABELS[i],on,v->reminderSetting482(p,"kind"+kind,v));sw.setEnabled(enabled);
            int value=p.getInt("minutes"+i,MagicReminderPolicy.DEFAULTS[i]);TextView interval=text((i<2?"За ":"Через ")+value+(i<3?" мин.":" дн.")+"  ›",13,true);interval.setTextColor(link456());interval.setPadding(0,0,0,dp(8));c.addView(interval);interval.setEnabled(enabled&&on);interval.setOnClickListener(v->{if(!enabled||!on)return;LinearLayout f=vertical();f.setPadding(dp(16),dp(8),dp(16),0);EditText e=field(f,kind<3?"Минуты (1–1440)":"Дни (1–365)",String.valueOf(value));e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);AlertDialog d=dialog4().setTitle(MagicReminderPolicy.LABELS[kind]).setView(f).setNegativeButton("Отмена",null).setPositiveButton("Сохранить",null).create();d.show();d.getButton(-1).setOnClickListener(x->{try{int n=Integer.parseInt(e.getText().toString());if(n!=MagicReminderPolicy.limit(kind,n))throw new IllegalArgumentException();if(!account.equals(uid48)||!MagicSmartReminder.allowed(this,account)){d.dismiss();return;}p.edit().putInt("minutes"+kind,n).apply();MagicSmartReminder.refresh(this);d.dismiss();render();}catch(Exception ex){toast("Проверь интервал");}});});}
        Switch manual=studioToggle423(c,"Ручные напоминания",p.getBoolean("manual",true),on->reminderSetting482(p,"manual",on));manual.setEnabled(enabled);c.addView(muted("«Напомнить» в карточке заказа — дата, время и текст",12));
        content.addView(muted("РЕЖИМ УВЕДОМЛЕНИЙ",12));LinearLayout mode=card(content);boolean quiet=p.getBoolean("quiet",true);studioToggle423(mode,"Тихие часы",quiet,on->reminderSetting482(p,"quiet",on));
        for(String key:new String[]{"quietStart","quietEnd"}){boolean start=key.equals("quietStart");int t=p.getInt(key,start?1320:480);TextView row=text((start?"С ":"До ")+String.format(Locale.ROOT,"%02d:%02d  ›",t/60,t%60),15,false);row.setMinHeight(dp(40));row.setGravity(Gravity.CENTER_VERTICAL);mode.addView(row);row.setEnabled(quiet);row.setOnClickListener(v->new TimePickerDialog(this,(picker,h,m)->{if(!account.equals(uid48)||!MagicSmartReminder.allowed(this,account))return;int n=h*60+m;if(n==p.getInt(start?"quietEnd":"quietStart",start?480:1320)){toast("Время начала и окончания должно отличаться");return;}p.edit().putInt(key,n).apply();MagicSmartReminder.refresh(this);render();},t/60,t%60,true).show());}
        mode.addView(secondary("Звук и вибрация",()->{try{startActivity(new Intent(android.provider.Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS).putExtra(android.provider.Settings.EXTRA_APP_PACKAGE,getPackageName()).putExtra(android.provider.Settings.EXTRA_CHANNEL_ID,MagicSmartReminder.CHANNEL));}catch(Exception e){toast("Открой настройки уведомлений Android");}}));
        mode.addView(secondary("Проверка разрешений Android",()->reminderPermissions482()));mode.addView(muted("При тихих часах уведомления откладываются; прошедшие выезды не показываются как предстоящие. Срок работы и ожидания считается с момента обнаружения статуса. Фоновая синхронизация и Android могут задерживать доставку.",12));
    }
    private void reminderPermissions482(){boolean notifications=MagicSmartReminder.permitted(this);AlarmManager alarm=(AlarmManager)getSystemService(ALARM_SERVICE);boolean exact=android.os.Build.VERSION.SDK_INT<31||alarm.canScheduleExactAlarms();LinearLayout f=vertical();f.setPadding(dp(16),dp(8),dp(16),0);f.addView(text("Уведомления: "+(notifications?"разрешены":"отключены"),15,true));f.addView(text("Точные будильники: "+(exact?"разрешены":"нет · возможна задержка"),15,false));f.addView(secondary("Настройки уведомлений",()->{if(android.os.Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=android.content.pm.PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},35);else startActivity(new Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(android.provider.Settings.EXTRA_APP_PACKAGE,getPackageName()));}));if(android.os.Build.VERSION.SDK_INT>=31&&!exact)f.addView(secondary("Разрешить точные будильники",()->{try{startActivity(new Intent("android.settings.REQUEST_SCHEDULE_EXACT_ALARM",Uri.parse("package:"+getPackageName())));}catch(Exception e){toast("Настройка недоступна");}}));dialog4().setTitle("Разрешения Android").setView(f).setPositiveButton("Готово",null).show();}
    private Switch studioToggle423(LinearLayout parent,String title,boolean value,java.util.function.Consumer<Boolean> action){
        if(parent.getChildCount()>0)line454(parent);Switch sw=new Switch(this);sw.setText(title);sw.setTextColor(DARK);sw.setTextSize(15);sw.setMinHeight(dp(48));sw.setChecked(value);sw.setOnCheckedChangeListener((v,on)->action.accept(on));parent.addView(sw);return sw;
    }
    private void studioTime423(LinearLayout parent,String label,String key,int fallback){
        int value=studioPrefs423().getInt(key,fallback);if(parent.getChildCount()>0)line454(parent);LinearLayout row=horizontal();row.setMinimumHeight(dp(48));row.addView(text(label,15,false),new LinearLayout.LayoutParams(0,-2,1));TextView t=text(String.format(Locale.ROOT,"%02d:%02d ›",value/60,value%60),15,true);t.setTextColor(BLUE);row.addView(t);row.setOnClickListener(v->new TimePickerDialog(this,(picker,h,m)->{int next=h*60+m;String other=key.equals("night")?"day":"night";if(next==studioPrefs423().getInt(other,key.equals("night")?420:1320)){toast("Время начала и окончания должно отличаться");return;}studioPrefs423().edit().putInt(key,next).apply();recreate();},value/60,value%60,true).show());parent.addView(row);
    }
    private void studioPalette423(){
        LinearLayout panel=vertical();panel.setPadding(dp(16),dp(8),dp(16),dp(8));final int[] selection={studioAccent423};RadioGroup options=new RadioGroup(this);TextView preview=text("Мастер PRO · + Новый заказ",17,true);preview.setGravity(Gravity.CENTER);preview.setPadding(dp(10),dp(14),dp(10),dp(14));preview.setTextColor(WHITE);preview.setBackground(shape(Studio423.primary(selection[0]),12));panel.addView(preview);
        for(int i=0;i<Studio423.NAMES.length;i++){RadioButton rb=new RadioButton(this);rb.setId(4230+i);rb.setText(Studio423.NAMES[i]);rb.setTextColor(Studio423.accent(i,darkMode));rb.setButtonTintList(android.content.res.ColorStateList.valueOf(Studio423.accent(i,darkMode)));rb.setMinHeight(dp(44));options.addView(rb);}options.check(4230+selection[0]);options.setOnCheckedChangeListener((g,id)->{selection[0]=Studio423.clamp(id-4230,5);preview.setBackground(shape(Studio423.primary(selection[0]),12));});panel.addView(options);ScrollView scroll=new ScrollView(this);scroll.addView(panel);dialog4().setTitle("Цветовая схема").setView(scroll).setNegativeButton("Отмена",null).setPositiveButton("Применить",(d,w)->studioSet423("accent",selection[0])).show();
    }
    private void studioStatuses423(){
        LinearLayout panel=vertical();panel.setPadding(dp(16),dp(4),dp(16),dp(8));for(String status:statuses){LinearLayout row=horizontal();row.setMinimumHeight(dp(48));TextView t=text(status,15,true);t.setTextColor(statusColor(status));row.addView(t,new LinearLayout.LayoutParams(0,-2,1));TextView arrow=text("›",20,false);arrow.setTextColor(MUTED);row.addView(arrow);row.setOnClickListener(v->{String[] names=new String[7];names[0]="Стандартный";System.arraycopy(Studio423.NAMES,0,names,1,6);dialog4().setTitle(status).setSingleChoiceItems(names,studioPrefs423().getInt("status."+status,-1)+1,(d,i)->{studioPrefs423().edit().putInt("status."+status,i-1).apply();t.setTextColor(statusColor(status));d.dismiss();}).setNegativeButton("Отмена",null).show();});panel.addView(row);line454(panel);}ScrollView scroll=new ScrollView(this);scroll.addView(panel);dialog4().setTitle("Цвета статусов заказов").setView(scroll).setPositiveButton("Готово",(d,w)->{invalidate473();render();}).show();
    }
    private void studioPanel423(){
        if("По расписанию".equals(studioTheme423())){LinearLayout schedule=settingsGroup39("Расписание темы");studioTime423(schedule,"Тёмная с","night",1320);studioTime423(schedule,"Светлая с","day",420);schedule.addView(muted("Автопереключение на основном экране, без прерывания редактирования заказов или воспроизведения голосовых.",12));}
        LinearLayout style=settingsGroup39("Magic Design Studio");
        LinearLayout palette=horizontal();palette.setMinimumHeight(dp(48));palette.addView(text("Цветовая схема",15,false),new LinearLayout.LayoutParams(0,-2,1));View dot=new View(this);dot.setBackground(shape(BLUE,10));palette.addView(dot,new LinearLayout.LayoutParams(dp(20),dp(20)));TextView label=text("  "+Studio423.NAMES[studioAccent423]+" ›",13,true);label.setTextColor(BLUE);palette.addView(label);palette.setOnClickListener(v->studioPalette423());style.addView(palette);
        studioChoice423(style,"Плотность списков",new String[]{"Компактная","Стандартная","Крупная"},studioDensity423,i->studioSet423("density",i));
        studioChoice423(style,"Размер текста",new String[]{"Компактный","Стандартный","Крупный"},studioFont423,i->studioSet423("font",i));
        studioChoice423(style,"Иконки навигации",new String[]{"Контурные","Заполненные"},studioFilled423?1:0,i->{studioPrefs423().edit().putBoolean("filled",i==1).apply();recreate();});
        studioChoice423(style,"Фон приложения",new String[]{"Стандартный","Холодный","Тёплый","Magic Pattern"},studioBackdrop423,i->studioSet423("background",i));
        if(studioAmoled423)style.addView(muted("AMOLED имеет приоритет над выбранным фоном.",12));
        line454(style);TextView statusesRow=text("Цвета статусов заказов  ›",15,false);statusesRow.setMinHeight(dp(48));statusesRow.setGravity(Gravity.CENTER_VERTICAL);statusesRow.setOnClickListener(v->studioStatuses423());style.addView(statusesRow);
        LinearLayout motion=settingsGroup39("Управление интерфейсом");
        Switch hapticSwitch=studioToggle423(motion,"Тактильная отдача",studioHaptic423,on->{studioHaptic423=on;studioPrefs423().edit().putBoolean("haptic",on).apply();if(on)hapticTest4231();});
        hapticSwitch.setTag(HAPTIC_CONTROL_4231);hapticSwitch.setHapticFeedbackEnabled(false);
        Button hapticTest=secondary("Проверить вибрацию",this::hapticTest4231);hapticTest.setTag(HAPTIC_CONTROL_4231);motion.addView(hapticTest);
        studioToggle423(motion,"Анимации переходов",studioMotion423,on->{studioMotion423=on;studioPrefs423().edit().putBoolean("motion",on).apply();});
        motion.addView(muted("Плотность меняет списки заказов и клиентов. Компактная форма заказа сохраняет размеры полей. Настройки хранятся на устройстве.",12));
        LinearLayout reset=settingsGroup39("Сброс оформления");reset.addView(secondary("Вернуть оригинальный Magic Design",()->dialog4().setTitle("Сброс оформления").setMessage("Вернуть стандартные цвета, тему, размеры, иконки и анимации? Заказы, переписки и настройки главного экрана не изменятся.").setNegativeButton("Отмена",null).setPositiveButton("Сбросить",(d,w)->{studioPrefs423().edit().clear().putString("theme","Системная").apply();recreate();}).show()));
    }
    private class SettingsIcon39 extends View {
        final int kind; final Paint pen=new Paint(3);
        SettingsIcon39(int kind){super(MainActivity.this);this.kind=kind;}
        void line(Canvas c,float a,float b,float x,float y){c.drawLine(a,b,x,y,pen);}
        @Override protected void onDraw(Canvas c){super.onDraw(c); c.save(); c.scale(getWidth()/42f,getHeight()/42f); c.translate(9,9); pen.setColor(studioAccent423==0?(darkMode?0xff93c5fd:0xff28569a):BLUE); pen.setStrokeWidth(1.8f); pen.setStrokeCap(Paint.Cap.ROUND); pen.setStrokeJoin(Paint.Join.ROUND); pen.setStyle(Paint.Style.STROKE);
            Path p=new Path(); switch(kind){
            case 0: c.drawOval(2,2,22,22,pen); c.drawCircle(8,8,1.5f,pen); c.drawCircle(15,6,1.5f,pen); c.drawCircle(18,12,1.5f,pen); c.drawCircle(7,16,1.5f,pen); break;
            case 1: c.drawRoundRect(2,3,22,21,2,2,pen); line(c,2,9,22,9); line(c,10,9,10,21); break;
            case 2: p.moveTo(4,2);p.lineTo(20,13);p.lineTo(13,14);p.lineTo(10,22);p.close();c.drawPath(p,pen);break;
            case 3: p.moveTo(4,18);p.lineTo(6,14);p.lineTo(6,9);p.cubicTo(6,1,18,1,18,9);p.lineTo(18,14);p.lineTo(20,18);p.close();c.drawPath(p,pen);c.drawArc(9,17,15,23,0,180,false,pen);break;
            case 4: c.drawOval(3,2,21,8,pen);line(c,3,5,3,19);line(c,21,5,21,19);c.drawArc(3,9,21,15,0,180,false,pen);c.drawArc(3,16,21,22,0,180,false,pen);break;
            case 5: p.moveTo(12,2);p.lineTo(21,6);p.lineTo(21,12);p.quadTo(21,18,12,22);p.quadTo(3,18,3,12);p.lineTo(3,6);p.close();c.drawPath(p,pen);line(c,8,12,11,15);line(c,11,15,17,9);break;
            case 6: c.drawRoundRect(4,2,20,22,2,2,pen);for(int y=7;y<=17;y+=5)line(c,8,y,16,y);break;
            case 8: line(c,3,6,21,6);line(c,9,3,15,3);line(c,5,6,6,22);line(c,19,6,18,22);line(c,6,22,18,22);line(c,10,10,10,18);line(c,14,10,14,18);break;
            default: c.drawCircle(12,12,10,pen);line(c,12,11,12,17);c.drawCircle(12,7,0.7f,pen);break;
            } c.restore();
        }
    }

    private void createBackup() {
        if(!can48("backupExport")){toast("Экспорт запрещён лицензией");return;}

        Intent intent = new Intent(
            Intent.ACTION_CREATE_DOCUMENT);

        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");

        intent.putExtra(Intent.EXTRA_TITLE,
            "MasterPRO_" + formatDate(
                new Date(), "yyyy-MM-dd_HH-mm-ss") + ".json");

        try {

            startActivityForResult(intent, BACKUP_REQUEST);

        } catch (Exception e) {

            toast("Не удалось открыть выбор файла");
        }
    }

    private void selectBackup() {
        if(!can48("backupImport")){toast("Импорт запрещён лицензией");return;}

        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);

        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");

        try {

            startActivityForResult(intent, RESTORE_REQUEST);

        } catch (Exception e) {

            toast("Не удалось открыть выбор файла");
        }
    }

    @Override
    protected void onActivityResult(
        int requestCode, int resultCode, Intent data) {

        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode==84187){avatarResult187(resultCode,data);return;}
        if(requestCode==8417){String report=diagnosticExport417;diagnosticExport417="";if(resultCode==RESULT_OK&&data!=null&&data.getData()!=null&&cloudOwner48&&!report.isEmpty()&&uid48.equals(diagnosticAccount417)){try(OutputStream out=getContentResolver().openOutputStream(data.getData(),"wt")){if(out==null)throw new IOException();out.write(report.getBytes(java.nio.charset.StandardCharsets.UTF_8));toast("Отчёт сохранён");}catch(Exception e){toast("Не удалось сохранить отчёт");}}return;}
        if(requestCode==MagicUpdate416.PICK){if(resultCode==RESULT_OK&&data!=null&&data.getData()!=null&&cloudAllowed48&&cloudOwner48)inspectUpdate416(data.getData());return;}
        if(requestCode==MagicUpdate416.PERMISSION){if(getPackageManager().canRequestPackageInstalls())installUpdate416();return;}
        if(!cloudAllowed48||!localReady48)return;
        if((requestCode==BACKUP_REQUEST||requestCode==203)&&!can48("backupExport"))return;
        if(requestCode==RESTORE_REQUEST&&!can48("backupImport"))return;
        if(requestCode>=7413&&requestCode<=7416){attachmentResult413(requestCode,resultCode,data);return;}
        if(requestCode==VOICE_REQUEST43){voiceResult43(resultCode,data);return;}
        if (requestCode == CONTACT_REQUEST || requestCode == CONTACT_PHONE_REQUEST) {
            if (resultCode == RESULT_OK && data != null && data.getData() != null)
                importPickedContact(data.getData(), requestCode == CONTACT_PHONE_REQUEST);
            else clearContactTarget();
            return;
        }
        if(requestCode==203){
            File f=dailyExport; dailyExport=null;
            if(resultCode==RESULT_OK && data!=null && data.getData()!=null && f!=null){
                try(InputStream in=new FileInputStream(f); OutputStream out=getContentResolver().openOutputStream(data.getData(),"wt")){
                    if(out==null)throw new IOException(); byte[] buf=new byte[8192]; int n; while((n=in.read(buf))!=-1)out.write(buf,0,n); toast("Копия сохранена");
                }catch(Exception e){toast("Ошибка экспорта копии");}
            } return;
        }

        if (resultCode != RESULT_OK ||
            data == null || data.getData() == null) {
            if(blocked36)recovery36();

            return;
        }

        Uri uri = data.getData();

        if (requestCode == BACKUP_REQUEST) {

            exportBackup(uri);

        } else if (requestCode == RESTORE_REQUEST) {

            importBackup(uri);
        }
    }

    private void exportBackup(Uri uri) {

        try {

            JSONObject backup = new JSONObject();

            backup.put("app", "MasterPRO");
            backup.put("version", 2);
            backup.put("createdAt", System.currentTimeMillis());
            backup.put("nextId", nextId);
            backup.put("orders", orders);
            backup.put("expenses", expenses);
            backup.put("deletedClients411",deletedClients411);
            if(cloudOwner48&&prefs().contains(TF2))backup.put(TF2,tfState());

            try (OutputStream out =
                getContentResolver().openOutputStream(uri, "wt")) {

                if (out == null) throw new IOException();

                out.write(
                    backup.toString(2).getBytes("UTF-8"));

                out.flush();
            }

            try{getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception ignored){}
            prefs().edit().putString("manualBackupUri44",uri.toString()).putLong("manualBackupTime44",backup.optLong("createdAt")).apply();
            toast("Резервная копия успешно сохранена");

        } catch (Exception e) {

            toast("Ошибка создания резервной копии");
        }
    }

    private void importBackup(Uri uri) {

        try {

            ByteArrayOutputStream buffer =
                new ByteArrayOutputStream();

            try (InputStream in =
                getContentResolver().openInputStream(uri)) {

                if (in == null) throw new IOException();

                byte[] bytes = new byte[4096];
                int count;

                while ((count = in.read(bytes)) != -1) {

                    if (buffer.size() + count >
                        10 * 1024 * 1024) {

                        throw new IOException(
                            "Файл слишком большой");
                    }

                    buffer.write(bytes, 0, count);
                }
            }

            JSONObject backup = new JSONObject(
                buffer.toString("UTF-8"));

            preview36(backup);
        } catch(Exception e){log36("import",e);toast("Некорректный файл резервной копии");if(blocked36)recovery36();}
    }
    private void checkCopy36(JSONObject b) throws Exception {
        if(b.has(TF2))tfValidate496(b.getJSONObject(TF2));
        int v=b.optInt("version");if(!"MasterPRO".equals(b.optString("app"))||(v!=1&&v!=2))throw new IOException();
        JSONArray arr=b.getJSONArray("orders");validateBackup(arr);Set<Long> ids=new HashSet<>();for(int i=0;i<arr.length();i++){long id=arr.getJSONObject(i).optLong("id",0);if(id==Long.MAX_VALUE||(id>0&&!ids.add(id)))throw new IOException();}validateExpenses(v==2?b.getJSONArray("expenses"):new JSONArray());if(b.has("deletedClients411")){JSONObject dc=b.getJSONObject("deletedClients411");Iterator<String> it=dc.keys();while(it.hasNext())if(dc.getLong(it.next())<=0)throw new IOException();}
    }
    private void commitRestored491(JSONArray restored,JSONArray restoredExpenses,JSONObject restoredClients,long restoredNext,JSONObject restoredFinance) throws Exception{
        String finance=cloudOwner48?tfRestored496(restored,restoredFinance).toString():null;
        if(!cloudOwner48||!prefs().getBoolean("cloudImported49",false)){
            SharedPreferences.Editor restoreEditor=prefs().edit().putString("orders",restored.toString()).putString("deletedClients411",restoredClients.toString()).putString("expenses",restoredExpenses.toString()).putLong("nextId",restoredNext);
            if(finance!=null)restoreEditor.putString(TF2,finance);
            if(!restoreEditor.commit())throw new IOException();
            return;
        }
        if(!baselineReady491)baselineLocal491();
        JSONArray originalOrders=orders,originalExpenses=expenses;
        JSONObject originalClients=deletedClients411;
        long originalNext=nextId;
        LinkedHashMap<String,Long> previousPending=new LinkedHashMap<>(pendingCloud491);
        try{
            orders=restored;expenses=restoredExpenses;deletedClients411=restoredClients;nextId=restoredNext;
            ensureIds491();markLocalChanges491();bases435.clear();
            // Если исходная база повреждена, также отмечаем на удаление
            // известные облачные записи, которых нет в восстановленном файле.
            Map<String,String> restoredMap=currentLocal491();
            for(String key:versionsCloud491.keySet())
                if((key.startsWith("o:")||key.startsWith("e:"))&&!restoredMap.containsKey(key))
                    notePending491(key,versionsCloud491.getOrDefault(key,0L));
            SharedPreferences.Editor e=prefs().edit().putString("orders",orders.toString())
                .putString("expenses",expenses.toString()).putString("deletedClients411",deletedClients411.toString())
                .putLong("nextId",nextId);
            if(finance!=null)e.putString(TF2,finance);
            if(!writeQueueToEditor491(e).commit())throw new IOException("Не удалось записать восстановленную базу");
        }catch(Exception e){
            orders=originalOrders;expenses=originalExpenses;deletedClients411=originalClients;nextId=originalNext;
            pendingCloud491.clear();pendingCloud491.putAll(previousPending);bases435.clear();
            throw e;
        }
    }
    private void preview36(JSONObject b){
        try{
            checkCopy36(b);JSONArray a=b.getJSONArray("orders"), ex=b.optInt("version")==2?b.getJSONArray("expenses"):new JSONArray();
            double income=0,cost=0;Set<String> clients=new HashSet<>();int active=0,done=0,refusedCount=0;
            for(int i=0;i<a.length();i++){JSONObject o=a.getJSONObject(i);clients.add(clientKey(o));if(deleted401(o))continue;income+=received(o);cost+=o.optDouble("expense",0);if(isActive(o.optString("status")))active++;if(refused(o))refusedCount++;if("Выполнен".equals(o.optString("status")))done++;}
            for(int i=0;i<ex.length();i++)cost+=ex.getJSONObject(i).getDouble("amount");
            String msg="Дата: "+formatDate(new Date(b.optLong("createdAt")),"dd.MM.yyyy HH:mm")+"\nЗаказов: "+a.length()+"\nАктивных: "+active+"\nВыполнено: "+done+"\nОтказов: "+refusedCount+"\nКлиентов: "+clients.size()+"\nВыручка: "+money(income)+"\nРасходы: "+money(cost)+"\nПрибыль: "+money(income-cost)+"\n\nДанные будут заменены.";
            if(cloudOwner48&&prefs().getBoolean("cloudImported49",false))msg+="\nВнимание: восстановление может изменить облачные записи и затронуть работу мастеров. Проверьте актуальность копии.";
            if(blocked36)msg+="\nОсновная база повреждена; исправную копию текущей базы создать невозможно.";
            dialog4().setTitle("Резервная копия проверена").setMessage(msg).setNegativeButton("Отмена",(d,w)->{if(blocked36)recovery36();}).setPositiveButton("Восстановить",(d,w)->{
                try{
                    if(!blocked36)writeLocal36("before-restore-"+System.currentTimeMillis()+".json");
                    long id=Math.max(nextId,b.optLong("nextId",1));space36((a.toString().length()+ex.toString().length())*4L);
                    commitRestored491(a,ex,b.has("deletedClients411")?b.getJSONObject("deletedClients411"):new JSONObject(),id,b.optJSONObject(TF2));
                    blocked36=false;recreate();
                }catch(Exception e){log36("restore",e);toast("Восстановление не выполнено");if(blocked36)recovery36();}
            }).show();
        }catch(Exception e){log36("validate",e);toast("Копия несовместима или повреждена");if(blocked36)recovery36();}
    }
    private void journal36(){
        String data="Ошибок не обнаружено";try{File f=new File(getFilesDir(),"technical36.log");if(f.exists()){try(FileInputStream in=new FileInputStream(f)){byte[] bytes=new byte[(int)Math.min(f.length(),65536)];int n=in.read(bytes);if(n>0)data=new String(bytes,0,n,"UTF-8");}}}catch(Exception ignored){}
        final String report=data;
        dialog4().setTitle("Журнал технических ошибок").setMessage(data).setPositiveButton("Закрыть",null).setNeutralButton("Экспорт",(d,w)->{Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");i.putExtra(Intent.EXTRA_TEXT,report);startActivity(Intent.createChooser(i,"Экспорт журнала"));}).setNegativeButton("Очистить",(d,w)->dialog4().setMessage("Очистить журнал?").setPositiveButton("Да",(x,y)->new File(getFilesDir(),"technical36.log").delete()).setNegativeButton("Нет",null).show()).show();
    }

    private void validateBackup(JSONArray restored)
        throws JSONException {

        for (int i = 0; i < restored.length(); i++) {

            JSONObject o = restored.getJSONObject(i);

            if (!Arrays.asList(statuses).contains(
                    o.optString("status"))) {

                throw new IllegalArgumentException();
            }

            double price = o.getDouble("price");
            double expense = o.getDouble("expense");

            double paid=o.optDouble("refusalPaid",0);
            if (!Double.isFinite(paid)||paid<0||paid>MAX_MONEY36||price>MAX_MONEY36||expense>MAX_MONEY36||price < 0 || expense < 0 ||
                Double.isNaN(price) || Double.isNaN(expense) ||
                Double.isInfinite(price) ||
                Double.isInfinite(expense)) {

                throw new IllegalArgumentException();
            }
        }
    }

    private void validateExpenses(JSONArray restored)
        throws JSONException {

        for (int i = 0; i < restored.length(); i++) {

            JSONObject e = restored.getJSONObject(i);

            double amount = e.getDouble("amount");

            if (amount > MAX_MONEY36 || amount <= 0 ||
                Double.isNaN(amount) ||
                Double.isInfinite(amount) ||
                parseDate(e.optString("date")) == null ||
                e.optString("category").trim().isEmpty()) {

                throw new IllegalArgumentException();
            }
        }
    }

    // Stage 1: pure financial domain. No live writes or changes to cloud permissions.
    // Stage 2 local owner prototype. Never publish these private values to master projections.
    private static final String TF2="teamFinance496Local";
    private void tfValidate496(JSONObject s) throws Exception {
        for(String key:new String[]{"terms","frozen","allocation","legacy","rows"})if(s.has(key))s.getJSONObject(key);
        for(String key:new String[]{"terms","frozen"}){JSONObject a=s.optJSONObject(key);if(a!=null){Iterator<String> it=a.keys();while(it.hasNext())tfTerms(a.getJSONObject(it.next()));}}
        JSONObject a=s.optJSONObject("allocation");if(a!=null){Iterator<String> it=a.keys();while(it.hasNext()){JSONObject x=a.getJSONObject(it.next());for(String k:new String[]{"override"})if(x.has(k))TeamFinance496.nonnegative(x.getLong(k));}}
        if(s.has("commissionHistory427")){JSONObject history=s.getJSONObject("commissionHistory427");Iterator<String> masters=history.keys();while(masters.hasNext()){JSONArray versions=history.getJSONArray(masters.next());long last=-1;for(int i=0;i<versions.length();i++){JSONObject v=versions.getJSONObject(i);long from=v.getLong("from");if(from<=last||!v.has("terms"))throw new IllegalArgumentException("Commission history");last=from;if(!v.isNull("terms"))tfTerms(v.getJSONObject("terms"));}}}
    }
    private JSONObject tfRestored496(JSONArray restored,JSONObject incoming) throws Exception {
        JSONObject current=tfState(),result=incoming==null?new JSONObject(current.toString()):new JSONObject(incoming.toString());
        tfValidate496(result);tfValidate496(current);
        if(incoming==null){JSONObject legacy=tfObject(result,"legacy"),frozen=tfObject(result,"frozen");for(int i=0;i<restored.length();i++){JSONObject o=restored.getJSONObject(i);String id=tfOrder(o);if((completed458(o)||refused(o))&&!frozen.has(id))legacy.put(id,true);}}
        JSONArray old=orders;try{orders=restored;return tfReconcileState(result);}finally{orders=old;}
    }
    private boolean tfCloudBusy496=false;
    private String tfCloudStatus496="Финансовый реестр ожидает синхронизации";
    private boolean tfEmpty496(JSONObject s){for(String k:new String[]{"terms","frozen","allocation","rows","commissionHistory427"}){JSONObject a=s.optJSONObject(k);if(a!=null&&a.length()>0)return false;}return true;}
    private void tfSyncLedger496(){
        if(tfCloudBusy496||editing||!cloudOwner48||!cloudAllowed48||!hasInternet48())return;
        final String account=uid48,scope=scopedPrefs48;final int epoch=accessEpoch493;
        final JSONObject local=tfState();final String snapshot=local.toString(),hash=sha48(snapshot),base=prefs().getString("tfCloudHash496","");
        // A manifest and numbered chunks are committed atomically. Legacy inline ledgers remain readable.
        final java.util.List<String> chunks=new ArrayList<>();
        for(int pos=0;pos<snapshot.length();){int end=Math.min(snapshot.length(),pos+180000);if(end<snapshot.length()&&Character.isHighSurrogate(snapshot.charAt(end-1)))end--;chunks.add(snapshot.substring(pos,end));pos=end;}
        if(snapshot.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>7500000||chunks.size()>48){tfCloudStatus496="Реестр превышает безопасный размер транзакции; локальная база сохранена";return;}
        final CollectionReference collection=db48.collection("ownerData").document(account).collection("finance496");
        final DocumentReference ref=collection.document("ledger");
        tfCloudBusy496=true;
        db48.runTransaction(tx->{
            DocumentSnapshot doc=tx.get(ref);String remote=doc.getString("json");int oldCount=0;
            if(doc.exists()&&remote==null){Long count=doc.getLong("parts");String expected=doc.getString("hash");if(count==null||count<1||count>48||expected==null)throw new FirebaseFirestoreException("Invalid finance manifest",FirebaseFirestoreException.Code.ABORTED);oldCount=count.intValue();StringBuilder joined=new StringBuilder();for(int i=0;i<oldCount;i++){DocumentSnapshot part=tx.get(collection.document("part_"+i));String value=part.getString("json");if(value==null||!expected.equals(part.getString("hash")))throw new FirebaseFirestoreException("Missing finance part",FirebaseFirestoreException.Code.ABORTED);joined.append(value);}remote=joined.toString();if(!sha48(remote).equals(expected))throw new FirebaseFirestoreException("Finance checksum mismatch",FirebaseFirestoreException.Code.ABORTED);}
            if(remote!=null){String remoteHash=sha48(remote);if(remoteHash.equals(hash))return snapshot;if(!remoteHash.equals(base)){if(hash.equals(base)||(base.isEmpty()&&tfEmpty496(local)))return remote;throw new FirebaseFirestoreException("Finance conflict",FirebaseFirestoreException.Code.ABORTED);}}else if(!base.isEmpty())throw new FirebaseFirestoreException("Finance missing",FirebaseFirestoreException.Code.ABORTED);
            for(int i=0;i<chunks.size();i++){Map<String,Object> part=new HashMap<>();part.put("json",chunks.get(i));part.put("hash",hash);part.put("updatedAt",FieldValue.serverTimestamp());tx.set(collection.document("part_"+i),part);}
            for(int i=chunks.size();i<oldCount;i++)tx.delete(collection.document("part_"+i));
            Map<String,Object> data=new HashMap<>();data.put("parts",chunks.size());data.put("hash",hash);data.put("updatedAt",FieldValue.serverTimestamp());tx.set(ref,data);return snapshot;
        }).addOnCompleteListener(result->{tfCloudBusy496=false;if(!current493(account,epoch)||!scope.equals(scopedPrefs48)||!cloudOwner48)return;
            if(!result.isSuccessful()){tfCloudStatus496="Финансовый реестр не синхронизирован: конфликт или ошибка сети";return;}
            try{String synced=result.getResult();JSONObject state=new JSONObject(synced);tfValidate496(state);SharedPreferences.Editor e=prefs().edit();if(!synced.equals(snapshot)){if(!tfState().toString().equals(snapshot)){tfCloudStatus496="Конфликт финансов: локальные изменения сохранены";return;}writeLocal36("before-finance-sync-"+System.currentTimeMillis()+".json");e.putString(TF2,tfReconcileState(state).toString());}e.putString("tfCloudHash496",sha48(synced));if(!e.commit())throw new IOException();tfCloudStatus496="Финансовый реестр синхронизирован";if(!sha48(synced).equals(base))tfNextPublish496=0;if(!synced.equals(snapshot)){tfNextPublish496=0;invalidate473();if(!editing&&!dragging471&&!settling471)render();}}catch(Exception ex){log36("financeSync496",ex);tfCloudStatus496="Ошибка сохранения финансового реестра";}
        });
    }

    private JSONObject tfState() {try{return new JSONObject(prefs().getString(TF2,"{}"));}catch(JSONException e){throw new IllegalStateException(e);}}
    private JSONObject tfObject(JSONObject root,String key) throws JSONException {JSONObject x=root.optJSONObject(key);if(x==null){x=new JSONObject();root.put(key,x);}return x;}
    private long tfCents(double x){return TeamFinance496.cents(java.math.BigDecimal.valueOf(x).toPlainString());}
    private String tfMoney(long x){return money(x/100.0);}
    private String tfMaster(JSONObject o){String s=o.optString("assignedUid493");return s.equals(uid48)?"":s;}
    private String tfOrder(JSONObject o){return Long.toString(o.optLong("id"));}
    private TeamFinance496.Terms tfTerms(JSONObject t){
        TeamFinance496.Mode mode=TeamFinance496.Mode.valueOf(t.optString("mode","NET_PERCENT"));
        if(mode!=TeamFinance496.Mode.NET_TIERS)return new TeamFinance496.Terms(mode,t.optInt("bp",0),t.optLong("fixed",0));
        try{JSONArray a=t.getJSONArray("tiers");long[] from=new long[a.length()];int[] rates=new int[a.length()];for(int i=0;i<a.length();i++){JSONObject v=a.getJSONObject(i);from[i]=v.getLong("from");rates[i]=v.getInt("bp");}return new TeamFinance496.Terms(mode,0,0,from,rates);}catch(JSONException e){throw new IllegalArgumentException("Invalid tiers",e);}
    }
    private Map<String,Object> commissionMap4271(JSONObject t){Map<String,Object> a=new HashMap<>();if(t==null)return a;TeamFinance496.Terms terms=tfTerms(t);a.put("mode",terms.mode.name());a.put("bp",terms.basisPoints);a.put("fixed",terms.fixed);if(terms.mode==TeamFinance496.Mode.NET_TIERS){ArrayList<Map<String,Object>> tiers=new ArrayList<>();for(int i=0;i<terms.limits.length;i++){Map<String,Object> tier=new HashMap<>();tier.put("from",terms.limits[i]);tier.put("bp",terms.rates[i]);tiers.add(tier);}a.put("tiers",tiers);}return a;}
    private JSONObject commissionJson4271(Map<?,?> m){try{JSONObject t=new JSONObject().put("mode",m.get("mode")).put("bp",m.get("bp")).put("fixed",m.get("fixed"));if("NET_TIERS".equals(t.optString("mode"))){Object raw=m.get("tiers");if(!(raw instanceof List))throw new IllegalArgumentException();JSONArray a=new JSONArray();for(Object x:(List<?>)raw){if(!(x instanceof Map))throw new IllegalArgumentException();Map<?,?> tier=(Map<?,?>)x;a.put(new JSONObject().put("from",tier.get("from")).put("bp",tier.get("bp")));}t.put("tiers",a);}tfTerms(t);return t;}catch(Exception ex){throw new IllegalArgumentException("Invalid commission",ex);}}

    private void tfInit() throws JSONException,IOException {if(!cloudOwner48)return;if(prefs().contains(TF2)){JSONObject state=tfState();String before=state.toString();tfCleanLite(state);if(!before.equals(state.toString())&&!prefs().edit().putString(TF2,state.toString()).commit())throw new IOException("Finance migration");return;}JSONObject s=new JSONObject(),legacy=tfObject(s,"legacy");for(int i=0;i<orders.length();i++){JSONObject o=orders.optJSONObject(i);if(o!=null&&(completed458(o)||refused(o)))legacy.put(tfOrder(o),true);}if(!prefs().edit().putString(TF2,s.toString()).commit())throw new IOException("Finance init");}
    private void tfCleanLite(JSONObject state){state.remove("payments");JSONObject a=state.optJSONObject("allocation"),rows=state.optJSONObject("rows");if(a!=null){Iterator<String> it=a.keys();while(it.hasNext()){JSONObject v=a.optJSONObject(it.next());if(v!=null){v.remove("receipts");v.remove("costs");}}}if(rows!=null){Iterator<String> it=rows.keys();while(it.hasNext()){JSONObject v=rows.optJSONObject(it.next());if(v!=null){v.remove("balance");v.remove("allocationConflict");}}}}
    private JSONObject tfReconcile() throws JSONException {return tfReconcileState(tfState());}
    private JSONObject tfReconcileState(JSONObject s) throws JSONException {s.remove("payments");JSONObject legacy=tfObject(s,"legacy"),terms=tfObject(s,"terms"),frozen=tfObject(s,"frozen"),alloc=tfObject(s,"allocation"),rows=new JSONObject();Iterator<String> allocations=alloc.keys();while(allocations.hasNext()){JSONObject item=alloc.optJSONObject(allocations.next());if(item!=null){item.remove("receipts");item.remove("costs");}}for(int i=0;i<orders.length();i++){JSONObject o=orders.optJSONObject(i);if(o==null)continue;String id=tfOrder(o),m=tfMaster(o);boolean done=completed458(o)||refused(o);if(!done){if(!deleted401(o)){legacy.remove(id);frozen.remove(id);}continue;}if(deleted401(o)||legacy.optBoolean(id)||m.isEmpty())continue;JSONObject t=frozen.optJSONObject(id);if(t==null||!m.equals(t.optString("master"))){JSONObject current=closingTerms427(s,o,m);if(current==null)continue;t=new JSONObject(current.toString());t.put("master",m);frozen.put(id,t);}if(received(o)<=0)continue;JSONObject a=alloc.optJSONObject(id);if(a==null)a=new JSONObject();long gross=tfCents(received(o)),cost=tfCents(o.optDouble("expense",0));long reward=tfTerms(t).reward(gross,cost,a.has("override")?a.getLong("override"):null);JSONObject row=new JSONObject();row.put("master",m).put("reward",reward).put("profit",gross-cost-reward);Date d=effectiveDate441(o);row.put("at",d==null?0:d.getTime());rows.put(id,row);}s.put("rows",rows);return s;}
    private void tfCommit(JSONObject s) throws IOException {if(!cloudOwner48||!cloudAllowed48)throw new IllegalStateException("Owner only");if(!prefs().edit().putString(TF2,s.toString()).commit())throw new IOException("Finance save");}
    private long tfSum(JSONObject s,String m,String key,long[] range){JSONObject rows=s.optJSONObject("rows");long sum=0;if(rows!=null){Iterator<String> it=rows.keys();while(it.hasNext()){JSONObject r=rows.optJSONObject(it.next());if(r==null||(!m.isEmpty()&&!m.equals(r.optString("master"))))continue;long at=r.optLong("at");if(range!=null&&(at<range[0]||at>=range[1]))continue;sum=Math.addExact(sum,r.optLong(key));}}return sum;}
    
    private void tfPage(){String[] route=settings39.split("/",-1);if(route.length!=3||!cloudOwner48)return;String m=route[2];content.addView(action453("‹ Назад",()->onBackPressed()));JSONObject s=tfState();if(route[1].equals("terms")){tfTermsPage(m,s);return;}
        DocumentSnapshot u=profiles495.get(m);LinearLayout identity=vertical();identity.setGravity(Gravity.CENTER);identity.addView(avatar496(64,m),new LinearLayout.LayoutParams(dp(64),dp(64)));identity.addView(center456(u==null?"Мастер":masterName495(u),24,true));content.addView(identity);
        LinearLayout tabs=horizontal();for(String p:new String[]{"Сегодня","Неделя","Месяц","Год","Всё время"}){Button b=action453(p.equals("Всё время")?"Всё":p,()->{tfMasterPeriod=p;render();});b.setTextSize(11);b.setTextColor(p.equals(tfMasterPeriod)?link456():MUTED);tabs.addView(b,new LinearLayout.LayoutParams(0,-2,1));}content.addView(tabs);
        String old=period;long[] r;try{period=tfMasterPeriod;r=periodRange();}finally{period=old;}
        long gross=0,cost=0,reward=tfSum(s,m,"reward",r),profit=0,completedReward=0;int count=0;
        for(int i=0;i<orders.length();i++){JSONObject o=orders.optJSONObject(i);if(o==null||!m.equals(tfMaster(o))||!orderIncluded443(o,r))continue;gross+=tfCents(received(o));cost+=tfCents(o.optDouble("expense",0));if(completed458(o)){count++;JSONObject rows=s.optJSONObject("rows"),row=rows==null?null:rows.optJSONObject(tfOrder(o));if(row!=null)completedReward+=row.optLong("reward");}}
        profit=gross-cost-reward;LinearLayout hero=card(content);pearl496(hero);hero.addView(center456("Заработок мастера",14,false));TextView earned=center456(tfMoney(reward),32,true);earned.setTextColor(GREEN);hero.addView(earned);line452(hero);hero.addView(center456("Мой заработок",14,false));TextView mine=center456(tfMoney(profit),26,true);mine.setTextColor(profit<0?RED:GREEN);hero.addView(mine);
        int green=darkMode?0xff6dd99a:GREEN,red=darkMode?0xffff6961:RED,blue=link456(),tint=darkMode?0xff293e60:0xffe4ebf7;LinearLayout a=horizontal(),b=horizontal();content.addView(a);content.addView(b);widget462(a,"Общий доход",tfMoney(gross),0,green,darkMode?0xff203d30:0xffe4f3e9,null,true);widget462(a,"Расходы",tfMoney(cost),1,red,darkMode?0xff492c30:0xfffce9e9,null,false);widget462(b,"Выполнено заказов",String.valueOf(count),2,blue,tint,null,true);widget462(b,"Средний заработок",tfMoney(count==0?0:Math.round((double)completedReward/count)),3,blue,tint,null,false);
        JSONObject terms=s.optJSONObject("terms"),t=terms==null?null:terms.optJSONObject(m);LinearLayout conditions=card(content);conditions.addView(text("Условия сотрудничества",17,true));commissionConditions4271(conditions,t);content.addView(button("Условия вознаграждения",()->openSettings39("tf496/terms/"+m)));}
    private void tfTermsPage(String m,JSONObject s){DocumentSnapshot u=profiles495.get(m);LinearLayout c=card(content);c.addView(muted("Условия отчислений настраиваются в профиле мастера.",14));c.addView(button("Настроить процент",()->commissionDialog427(m,u==null?"Мастер":masterName495(u))));}

    private int tfScope=0;
    private String tfMasterPeriod="Месяц";

    private void tfOrderCard(LinearLayout parent,JSONObject o){JSONObject s=tfState(),rows=s.optJSONObject("rows"),a=rows==null?null:rows.optJSONObject(tfOrder(o));long gross=tfCents(refused(o)?received(o):o.optDouble("price",0)),cost=tfCents(o.optDouble("expense",0));LinearLayout c=card(parent);pearl496(c);c.addView(center456("Финансы заказа · команда",14,true));if(a!=null){TextView v=center456(tfMoney(a.optLong("profit")),32,true);v.setTextColor(a.optLong("profit")<0?RED:GREEN);c.addView(center456("Прибыль владельца",12,false));c.addView(v);value456(c,"Заработок мастера",tfMoney(a.optLong("reward")),false);JSONObject frozen=s.optJSONObject("frozen"),t=frozen==null?null:frozen.optJSONObject(tfOrder(o));JSONObject allocations=s.optJSONObject("allocation"),al=allocations==null?null:allocations.optJSONObject(tfOrder(o));commissionApplied4271(c,t,gross,cost,al!=null&&al.has("override"));}else{JSONObject terms=s.optJSONObject("terms"),t=terms==null?null:terms.optJSONObject(tfMaster(o));if(t!=null&&!completed458(o)&&!refused(o)){long w=tfTerms(t).reward(gross,cost,null);value456(c,"Предварительный заработок",tfMoney(w),false);value456(c,"Предварительная прибыль",tfMoney(gross-cost-w),false);}else c.addView(muted("Нет начисления",13));}c.addView(action453("Индивидуальное вознаграждение ›",()->tfAllocation(o)));}
    private void tfAllocation(JSONObject o){if(!cloudOwner48||tfMaster(o).isEmpty())return;String id=tfOrder(o);JSONObject all=tfState().optJSONObject("allocation"),a=all==null?null:all.optJSONObject(id);LinearLayout f=vertical();EditText override=field(f,"Индивидуальное вознаграждение, ₽",a!=null&&a.has("override")?String.valueOf(a.optLong("override")/100.0):"");dialog4().setTitle("Вознаграждение за заказ").setView(f).setNegativeButton("Отмена",null).setPositiveButton("Сохранить",(d,w)->{try{JSONObject x=new JSONObject();String ov=override.getText().toString().trim();if(!ov.isEmpty())x.put("override",TeamFinance496.nonnegative(TeamFinance496.cents(ov.replace(',','.'))));JSONObject fresh=tfState();tfObject(fresh,"allocation").put(id,x);tfCommit(tfReconcileState(fresh));save();renderOrder451();}catch(Exception e){toast("Проверь сумму вознаграждения");}}).show();}
    // Separate owner-written views; never expose the private local ledger or owner orders.
    private static final String[] TF_EDIT_FIELDS496={"priceCents496","costCents496"};
    private static final String[] TF_EDIT_RIGHTS496={"tfEditPrice496","tfEditCost496"};
    private long tfInputCents496(String value){long n=TeamFinance496.cents(value.replace(',','.'));if(n<0||n>100000000000000L)throw new IllegalArgumentException();return n;}
    private boolean tfPatchRights496(Map<String,Boolean> rights,JSONObject patch){if(patch.has("receiptCents496"))return false;for(int i=0;i<TF_EDIT_FIELDS496.length;i++)if(patch.has(TF_EDIT_FIELDS496[i])&&!Boolean.TRUE.equals(rights.get(TF_EDIT_RIGHTS496[i])))return false;return true;}
    private DocumentReference tfOrderView496(String m,String id,String kind){return teamRef493(m,id).collection("finance496").document(kind);}
    private void tfWriteOrderViews496(Transaction tx,String m,String id,JSONObject o,long revision){long[] values={tfCents(refused(o)?received(o):o.optDouble("price",0)),tfCents(o.optDouble("expense",0))};String[] kinds={"price","cost"};for(int i=0;i<kinds.length;i++){Map<String,Object> d=new HashMap<>();d.put("cents",values[i]);d.put("revision",revision);d.put("updatedAt",FieldValue.serverTimestamp());tx.set(tfOrderView496(m,id,kinds[i]),d);}Map<String,Object> policy=rewardPolicy498(o,m,tfState());if(policy!=null)tx.set(tfOrderView496(m,id,"policy498"),policy);else tx.delete(tfOrderView496(m,id,"policy498"));}
    private void tfPrepareInput496(EditText e,String[] baseline,int index,String id,long revision,String kind,String viewRight,String editRight,JSONObject draft){
        tfPrepareInput496(e,baseline,index,id,revision,kind,viewRight,editRight,draft,()->editing);
    }
    private void tfPrepareInput496(EditText e,String[] baseline,int index,String id,long revision,String kind,String viewRight,String editRight,JSONObject draft,java.util.function.BooleanSupplier alive){
        boolean write=tfRight496(editRight)&&can48("ordersEdit"),read=tfRight496(viewRight);e.setEnabled(write);e.setFocusable(write);e.setFocusableInTouchMode(write);e.setClickable(write);e.setAlpha(write?1f:0.55f);e.setHint(write?"Новая сумма (пусто — без изменений)":"—");
        if(write&&draft!=null&&draft.has(TF_EDIT_FIELDS496[index]))e.setText(java.math.BigDecimal.valueOf(draft.optLong(TF_EDIT_FIELDS496[index]),2).toPlainString());
        if(read&&e.length()==0){JSONObject order=orders.optJSONObject(teamIndex494(id));if(order!=null){double value=balanceValue497(order,kind);if(!Double.isNaN(value)){baseline[index]=java.math.BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();e.setText(baseline[index]);}}}
        if(!read||!hasInternet48())return;String account=uid48;tfOrderView496(account,id,kind).get(Source.SERVER).addOnSuccessListener(doc->{if(!account.equals(uid48)||!tfRight496(viewRight)||!alive.getAsBoolean()||!e.isAttachedToWindow()||!doc.exists()||doc.getLong("revision")==null||doc.getLong("revision")!=financeRevision498(orders.optJSONObject(teamIndex494(id)),kind,revision)||e.length()!=0)return;Long cents=doc.getLong("cents");if(cents==null)return;String value=java.math.BigDecimal.valueOf(cents,2).toPlainString();baseline[index]=value;e.setText(value);});
    }
    private Map<String,Object> rewardPolicy498(JSONObject o,String master,JSONObject state){
        JSONObject terms=state.optJSONObject("terms"),active=terms==null?null:terms.optJSONObject(master),frozen=state.optJSONObject("frozen"),closed=frozen==null?null:frozen.optJSONObject(tfOrder(o));
        JSONObject legacy=state.optJSONObject("legacy");boolean done=completed458(o)||refused(o);
        if(!done)closed=active;
        else if(legacy!=null&&legacy.optBoolean(tfOrder(o)))closed=null;
        else if(closed==null||!master.equals(closed.optString("master")))closed=closingTerms427(state,o,master);
        if(active==null&&closed==null)return null;
        Map<String,Object> policy=new HashMap<>();
        for(int i=0;i<2;i++){JSONObject t=i==0?active:closed;if(t==null)continue;String k=i==0?"active":"closed";policy.put(k,commissionMap4271(t));}
        JSONObject allocations=state.optJSONObject("allocation"),al=allocations==null?null:allocations.optJSONObject(tfOrder(o));if(al!=null&&al.has("override"))policy.put("override",al.optLong("override"));
        return policy;
    }
    private void commissionApplied4271(LinearLayout block,JSONObject t,long gross,long cost,boolean override){if(t==null)return;try{TeamFinance496.Terms terms=tfTerms(t);if(override){financeLine451(block,"Начисление","Индивидуальная сумма",MUTED,null);return;}if(terms.mode==TeamFinance496.Mode.NET_PERCENT||terms.mode==TeamFinance496.Mode.NET_TIERS)financeLine451(block,"Применённая ставка владельца",percent427(10000-terms.rate(gross,cost)),link456(),null);}catch(Exception ignored){}}
    private final Map<String,Map<String,Object>> rewardPolicies498=new HashMap<>();
    private final Map<String,String> publishedPolicies498=new HashMap<>();
    private String policyKey498(JSONObject o){return uid48+":"+o.optString("cloudId49");}
    private boolean commissionPolicyVisible427(JSONObject o){Map<String,Object> policy=rewardPolicies498.get(policyKey498(o));if(policy==null)return false;Object raw=policy.get(completed458(o)||refused(o)?"closed":"active");return raw instanceof Map&&Arrays.asList("NET_PERCENT","NET_TIERS").contains(((Map<?,?>)raw).get("mode"));}
    private double calculatedReward498(JSONObject o,double gross,double cost){
        if(Double.isNaN(gross)||Double.isNaN(cost))return Double.NaN;
        Map<String,Object> policy=rewardPolicies498.get(policyKey498(o));if(policy==null)return Double.NaN;
        Object raw=policy.get("Выполнен".equals(o.optString("status"))||refused(o)?"closed":"active");if(!(raw instanceof Map))return Double.NaN;
        try{Map<?,?> t=(Map<?,?>)raw;TeamFinance496.Terms terms=tfTerms(commissionJson4271(t));Object override=policy.get("override");return terms.reward(tfCents(gross),tfCents(cost),override instanceof Number?((Number)override).longValue():null)/100.0;}catch(Exception e){return Double.NaN;}
    }
    private final Map<String,Long> balance497=new HashMap<>();
    private final Map<String,String> publishedBalance497=new HashMap<>();
    private String balanceAccount497="";
    private Map<String,Object> masterCommission4271;
    private boolean masterCommissionKnown4271=false;
    private boolean commissionRight4271(){return tfRight496("tfEarn496")||tfRight496("tfViewPrice496")||tfRight496("tfViewCost496");}
    
    private long balanceNext497=0;
    private boolean balanceBusy497=false;
    private long financeRevision498(JSONObject o,String kind,long fallback){if(o==null)return fallback;if("reward".equals(kind))return o.optLong("teamRevision494",fallback);long p=o.optLong("priceRevision497",fallback);return "cost".equals(kind)?o.optLong("costRevision498",p):p;}
    private String balanceKey497(JSONObject o,String kind){return uid48+":"+o.optString("cloudId49")+":"+financeRevision498(o,kind,o.optLong("teamRevision494"))+":"+kind;}
    private boolean balanceRight497(String kind){return cloudOwner48||tfRight496(kind.equals("reward")?"tfEarn496":kind.equals("price")?"tfViewPrice496":"tfViewCost496");}
    private double balanceValue497(JSONObject o,String kind){
        if(cloudOwner48){if(kind.equals("price"))return refused(o)?received(o):o.optDouble("price",0);if(kind.equals("cost"))return o.optDouble("expense",0);return ownerNet497(o);}
        if(!balanceRight497(kind))return Double.NaN;
        if("reward".equals(kind)){Long confirmed=balance497.get(balanceKey497(o,kind));if((completed458(o)||refused(o))&&confirmed!=null)return confirmed/100.0;double computed=calculatedReward498(o,balanceValue497(o,"price"),balanceValue497(o,"cost"));if(!Double.isNaN(computed))return computed;}
        if(!"reward".equals(kind)){JSONObject q=readTeamEntry480(o.optString("cloudId49"));String field="price".equals(kind)?"priceCents496":"costCents496";if(q!=null&&!"rejected".equals(q.optString("state"))&&q.has(field))return q.optLong(field)/100.0;}
        Long v=balance497.get(balanceKey497(o,kind));return v==null?Double.NaN:v/100.0;
    }
    private String balanceMoney497(double x){return Double.isNaN(x)?"—":money(x);}
    private String balanceLabel497(double x,String kind){return !balanceRight497(kind)?"Скрыто":Double.isNaN(x)?"Нет данных":money(x);}
    private String netLedgerRaw499,netLedgerScope499;
    private JSONObject netLedger499;
    // Read-only cache: never expose the object to ledger mutation methods.
    private synchronized JSONObject netLedger499(){String raw=prefs().getString(TF2,"{}");if(netLedger499==null||!scopedPrefs48.equals(netLedgerScope499)||!raw.equals(netLedgerRaw499)){try{netLedger499=new JSONObject(raw);netLedgerRaw499=raw;netLedgerScope499=scopedPrefs48;}catch(JSONException e){throw new IllegalStateException(e);}}return netLedger499;}
    private double ownerNet497(JSONObject o){double g=refused(o)?received(o):o.optDouble("price",0),c=o.optDouble("expense",0);JSONObject s=netLedger499(),rows=s.optJSONObject("rows"),a=rows==null?null:rows.optJSONObject(tfOrder(o));if(a!=null)return a.optLong("profit")/100.0;if(!tfMaster(o).isEmpty()&&isActive(o.optString("status"))){JSONObject terms=s.optJSONObject("terms"),t=terms==null?null:terms.optJSONObject(tfMaster(o));if(t!=null){JSONObject allocations=s.optJSONObject("allocation"),al=allocations==null?null:allocations.optJSONObject(tfOrder(o));return (tfCents(g)-tfCents(c)-tfTerms(t).reward(tfCents(g),tfCents(c),al!=null&&al.has("override")?al.optLong("override"):null))/100.0;}}return g-c;}
    private void balancePublish497(String master,JSONObject state){
        JSONObject rows=state.optJSONObject("rows");
        for(int i=0;i<orders.length();i++){JSONObject o=orders.optJSONObject(i);if(o==null||deleted401(o)||!master.equals(tfMaster(o)))continue;String id=o.optString("cloudId49");Long revision=versionsCloud491.get("o:"+id);if(id.isEmpty()||revision==null||revision<=0)continue;JSONObject a=rows==null?null:rows.optJSONObject(tfOrder(o));long reward=a==null?0:a.optLong("reward");if(isActive(o.optString("status"))){JSONObject terms=state.optJSONObject("terms"),t=terms==null?null:terms.optJSONObject(master);JSONObject allocations=state.optJSONObject("allocation"),al=allocations==null?null:allocations.optJSONObject(tfOrder(o));if(t!=null)reward=tfTerms(t).reward(tfCents(o.optDouble("price",0)),tfCents(o.optDouble("expense",0)),al!=null&&al.has("override")?al.optLong("override"):null);}
            String policyKey=uid48+":"+master+":"+id;Map<String,Object> policy=rewardPolicy498(o,master,state);String policyFP=String.valueOf(policy);
            if(!policyFP.equals(publishedPolicies498.get(policyKey))){publishedPolicies498.put(policyKey,policyFP);DocumentReference ref=tfOrderView496(master,id,"policy498");(policy==null?ref.delete():ref.set(policy)).addOnFailureListener(e->{if(policyFP.equals(publishedPolicies498.get(policyKey)))publishedPolicies498.remove(policyKey);});}
            String key=uid48+":"+master+":"+id,fp=revision+":"+reward;if(fp.equals(publishedBalance497.get(key)))continue;Map<String,Object> d=new HashMap<>();d.put("revision",revision);d.put("cents",reward);d.put("updatedAt",FieldValue.serverTimestamp());publishedBalance497.put(key,fp);tfOrderView496(master,id,"reward").set(d).addOnFailureListener(e->{if(fp.equals(publishedBalance497.get(key)))publishedBalance497.remove(key);});
        }
    }
    private void balanceRefresh497(){
        if(cloudOwner48||!cloudAllowed48||!hasInternet48())return;
        String account=uid48; if(!account.equals(balanceAccount497)){balance497.clear();rewardPolicies498.clear();masterCommission4271=null;masterCommissionKnown4271=false;balanceAccount497=account;balanceNext497=0;balanceBusy497=false;}
        if(balanceBusy497||elapsed493()<balanceNext497)return;balanceNext497=elapsed493()+30000;balanceBusy497=true;
        final int epoch=teamEpoch494;final Map<String,Long> fresh=new HashMap<>();final Map<String,Map<String,Object>> policies=new HashMap<>();final ArrayList<com.google.android.gms.tasks.Task<?>> tasks=new ArrayList<>();
        final java.util.concurrent.atomic.AtomicReference<Map<String,Object>> commission=new java.util.concurrent.atomic.AtomicReference<>();final boolean[] commissionKnown={false};
        if(commissionRight4271())tasks.add(tfView496(account,"commission4271").get(Source.SERVER).addOnSuccessListener(doc->{if(masterCurrent494(account,epoch)&&commissionRight4271()){commissionKnown[0]=doc.exists();if(doc.exists()){Map<String,Object> d=doc.getData();if(d!=null){d=new HashMap<>(d);d.remove("updatedAt");commission.set(d);}}}}));
        for(int i=0;i<orders.length();i++){JSONObject o=orders.optJSONObject(i);if(o==null)continue;String id=o.optString("cloudId49");long revision=o.optLong("teamRevision494");if(id.isEmpty())continue;if(balanceRight497("reward")){String pk=policyKey498(o);tasks.add(tfOrderView496(account,id,"policy498").get(Source.SERVER).addOnSuccessListener(doc->{if(masterCurrent494(account,epoch)&&balanceRight497("reward")&&doc.exists())policies.put(pk,doc.getData());}));}for(String kind:new String[]{"price","cost","reward"}){if(!balanceRight497(kind))continue;long expectedRevision=financeRevision498(o,kind,revision);String key=balanceKey497(o,kind);tasks.add(tfOrderView496(account,id,kind).get(Source.SERVER).addOnSuccessListener(doc->{if(masterCurrent494(account,epoch)&&balanceRight497(kind)&&doc.exists()&&Objects.equals(doc.getLong("revision"),expectedRevision)&&doc.getLong("cents")!=null)fresh.put(key,doc.getLong("cents"));}));}}
        com.google.android.gms.tasks.Tasks.whenAllComplete(tasks).addOnCompleteListener(t->{if(!masterCurrent494(account,epoch))return;balanceBusy497=false;boolean changed=!fresh.equals(balance497)||!policies.equals(rewardPolicies498)||masterCommissionKnown4271!=commissionKnown[0]||!Objects.equals(masterCommission4271,commission.get());masterCommissionKnown4271=commissionKnown[0];masterCommission4271=commission.get();if(changed){balanceVersion499++;invalidate473();}balance497.clear();balance497.putAll(fresh);rewardPolicies498.clear();rewardPolicies498.putAll(policies);queueWidgets490();if(changed&&!editing&&!dragging471&&!settling471)render();});
    }
    private boolean tfRight496(String key){return cloudAllowed48&&!cloudOwner48&&elapsed493()<leaseDeadline493&&Boolean.TRUE.equals(cloudRights48.get(key));}
    private DocumentReference tfView496(String master,String kind){return db48.collection("teamFinance496").document(master).collection("views").document(kind);}
    private final Map<String,String> tfPublished496=new HashMap<>();
    private final Set<String> tfPublishing496=new HashSet<>();
    private long tfNextPublish496=0;
    private void tfAuto496(){
        if(!cloudOwner48||!cloudAllowed48||!ownerSyncReady491||ownerSyncConflict491||ownerSyncBusy491||resolving435||teamApplyBusy494||!pendingCloud491.isEmpty()||!hasInternet48()||elapsed493()<tfNextPublish496)return;
        tfNextPublish496=elapsed493()+30000;
        tfSyncLedger496();
        if(!sha48(tfState().toString()).equals(prefs().getString("tfCloudHash496","")))return;
        JSONObject state=tfState();Set<String> masters=new HashSet<>(profiles495.keySet());
        JSONObject terms=state.optJSONObject("terms");if(terms!=null){Iterator<String> it=terms.keys();while(it.hasNext())masters.add(it.next());}
        JSONObject frozen=state.optJSONObject("frozen");if(frozen!=null){Iterator<String> it=frozen.keys();while(it.hasNext()){JSONObject x=frozen.optJSONObject(it.next());if(x!=null&&!x.optString("master").isEmpty())masters.add(x.optString("master"));}}
        for(String m:masters)tfPublish496(m,true);
    }
    private void tfPublish496(String master){tfPublish496(master,false);}
    private void tfPublish496(String master,boolean automatic){
        if(!sha48(tfState().toString()).equals(prefs().getString("tfCloudHash496",""))){if(!automatic)toast("Сначала синхронизируй финансовый реестр");return;}
        if(!cloudAllowed48||!cloudOwner48||master.isEmpty()||!hasInternet48()){toast("Для публикации нужен интернет и доступ владельца");return;}
        final String account=uid48;
        final String key=account+":"+master;
        if(tfPublishing496.contains(key))return;
        try{
            JSONObject state=tfReconcile();
            balancePublish497(master,state);
            Map<String,Object> earn=new HashMap<>();
            ArrayList<Map<String,Object>> accruals=new ArrayList<>();
            JSONObject rows=state.optJSONObject("rows");
            if(rows!=null){Iterator<String> it=rows.keys();while(it.hasNext()){String id=it.next();JSONObject r=rows.optJSONObject(id);if(r==null||!master.equals(r.optString("master")))continue;Map<String,Object> item=new HashMap<>();item.put("order",id);item.put("at",r.optLong("at"));item.put("reward",r.optLong("reward"));accruals.add(item);}}
            accruals.sort((a,b)->Long.compare((Long)b.get("at"),(Long)a.get("at")));
            Map<String,Object> totals=new HashMap<>(),counts=new HashMap<>();
            String previous=period;try{for(String name:new String[]{"Сегодня","Неделя","Месяц","Год","Всё время"}){period=name;long[] range=periodRange();long n=0;for(Map<String,Object> item:accruals){long at=(Long)item.get("at");if(at>=range[0]&&at<range[1])n++;}totals.put(name,tfSum(state,master,"reward",range));counts.put(name,n);}}finally{period=previous;}
            earn.put("totals",totals);earn.put("counts",counts);
            earn.put("total",tfSum(state,master,"reward",null));earn.put("rows",new ArrayList<>(accruals.subList(0,Math.min(30,accruals.size()))));
            JSONObject terms=state.optJSONObject("terms"),t=terms==null?null:terms.optJSONObject(master);
            if(t!=null){earn.put("mode",t.optString("mode"));earn.put("bp",t.optInt("bp"));earn.put("fixed",t.optLong("fixed"));}
            Map<String,Object> commission=commissionMap4271(t);String fingerprint=earn.toString()+"|"+commission.toString();
            if(automatic&&fingerprint.equals(tfPublished496.get(key)))return;
            earn.put("updatedAt",FieldValue.serverTimestamp());
            WriteBatch batch=db48.batch();batch.set(tfView496(master,"earn"),earn);commission.put("updatedAt",FieldValue.serverTimestamp());batch.set(tfView496(master,"commission4271"),commission);
            tfPublishing496.add(key);
            batch.commit().addOnCompleteListener(result->{tfPublishing496.remove(key);if(result.isSuccessful())tfPublished496.put(key,fingerprint);if(!automatic&&cloudAllowed48&&cloudOwner48&&account.equals(uid48))toast(result.isSuccessful()?"Сводка опубликована":"Не удалось опубликовать сводку");});
        }catch(Exception e){log36("financePublish",e);toast("Не удалось подготовить финансовую сводку");}
    }
    static final class TeamFinance496 {
        enum Mode { NET_PERCENT, GROSS_PERCENT, FIXED, NET_TIERS }
        static long cents(String rubles) {
            return new java.math.BigDecimal(rubles).setScale(2, java.math.RoundingMode.HALF_UP).movePointRight(2).longValueExact();
        }
        static long nonnegative(long n) { if(n<0) throw new IllegalArgumentException("Negative money"); return n; }
        static String id(String s) { if(s==null||s.trim().isEmpty())throw new IllegalArgumentException("Missing ID");return s; }
        static final class Terms {
            final Mode mode; final int basisPoints; final long fixed; final long[] limits; final int[] rates;
            Terms(Mode mode,int basisPoints,long fixed){this(mode,basisPoints,fixed,new long[0],new int[0]);}
            Terms(Mode mode,int basisPoints,long fixed,long[] limits,int[] rates){this.mode=Objects.requireNonNull(mode);if(basisPoints<0||basisPoints>10000)throw new IllegalArgumentException("Percent");this.basisPoints=basisPoints;this.fixed=nonnegative(fixed);this.limits=limits.clone();this.rates=rates.clone();if(mode==Mode.NET_TIERS){if(limits.length<2||limits.length>10||limits.length!=rates.length||limits[0]!=0)throw new IllegalArgumentException("Tiers");long last=-1;for(int i=0;i<limits.length;i++){if(limits[i]<=last||limits[i]>100000000000000L||rates[i]<0||rates[i]>10000)throw new IllegalArgumentException("Tier");last=limits[i];}}}
            int rate(long gross,long cost){if(mode!=Mode.NET_TIERS)return basisPoints;long net=Math.max(0,gross-cost);for(int i=limits.length-1;i>=0;i--)if(net>=limits[i])return rates[i];throw new IllegalStateException("Tiers");}
            long reward(long gross,long cost,Long override){
                nonnegative(gross);nonnegative(cost);if(override!=null)nonnegative(override);
                if(gross==0)return 0;
                if(override!=null)return override;
                if(mode==Mode.FIXED)return fixed;
                long base=mode==Mode.NET_PERCENT||mode==Mode.NET_TIERS?Math.max(0,gross-cost):gross;
                return java.math.BigDecimal.valueOf(base).multiply(java.math.BigDecimal.valueOf(rate(gross,cost))).divide(java.math.BigDecimal.valueOf(10000),0,java.math.RoundingMode.HALF_UP).longValueExact();
            }
        }

    }


        // 4.11.0: work messenger, isolated from order synchronization.
    private Dialog messenger411;
    private ListenerRegistration chatMessages411, chatReceipt411;
    private final Map<String,ListenerRegistration> chatSummaries411=new HashMap<>();
    private String chatOwnName411="Мастер";
    private boolean chatRosterBusy411;
    private long chatReadSent411;
    private final Map<String,DocumentSnapshot> chatLatest411=new HashMap<>();
    private final LinkedHashMap<String,String> chatNames411=new LinkedHashMap<>();
    private LinearLayout chatList411;
    private String chatRoom411="", chatAccount411="";
    private TextView chatTitle411;
    private String chatSearch411="";
    private String chatFilter414="";
    private LinearLayout searchHeader415;
    private View normalHeader415, jump415;
    private EditText searchInput415;
    private TextView searchCount415;
    private final ArrayList<View> matches415=new ArrayList<>();
    private int match415=-1;
    private boolean searching415;
    private long chatScrollToken190;
    private boolean chatBottomPending190;
    private void cancelChatScroll190(){chatScrollToken190++;chatBottomPending190=false;}
    private boolean nearBottom415(){return chatBottomPending190||chatScroll411==null||chatBubbles411==null||chatBubbles411.getHeight()-chatScroll411.getHeight()-chatScroll411.getScrollY()<dp(80);}
    private void queueChatScroll190(int y){
        final ScrollView sc=chatScroll411;final LinearLayout bubbles=chatBubbles411;
        if(sc==null||bubbles==null)return;
        final long token=++chatScrollToken190;chatBottomPending190=y<0;
        final ViewTreeObserver observer=sc.getViewTreeObserver();
        observer.addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener(){
            @Override public boolean onPreDraw(){
                if(observer.isAlive())observer.removeOnPreDrawListener(this);else if(sc.getViewTreeObserver().isAlive())sc.getViewTreeObserver().removeOnPreDrawListener(this);
                if(token==chatScrollToken190&&sc==chatScroll411&&bubbles==chatBubbles411&&chatOpen411()&&!chatRoom411.isEmpty()){
                    int max=Math.max(0,bubbles.getHeight()-sc.getHeight());sc.scrollTo(0,y<0?max:Math.min(y,max));chatBottomPending190=false;jumpState415();scheduleVisibleRead4218();
                }return true;
            }
        });sc.invalidate();
    }
    private void jumpState415(){if(jump415!=null)jump415.setVisibility(!searching415&&(!latestPage188()||!nearBottom415())?View.VISIBLE:View.GONE);}
    private void jumpBottom415(){queueChatScroll190(-1);}
    private View chatTool415(int kind,String desc,Runnable run){View v=(kind==4||kind==7||kind==8||kind==9)?new MagicChatGlyph492(this,kind==4?"back":kind==7?"search":kind==8?"up":"down",link456(),24):new NoticeIcon4973(kind,link456());v.setContentDescription(desc);v.setFocusable(true);v.setOnClickListener(x->run.run());feedback47(v);return v;}
    private void showSearch415(boolean open){
        if(normalHeader415==null||searchHeader415==null)return;
        searching415=open;normalHeader415.setVisibility(open?View.GONE:View.VISIBLE);searchHeader415.setVisibility(open?View.VISIBLE:View.GONE);
        if(open){hideEmoji189();searchInput415.requestFocus();searchInput415.post(()->((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showSoftInput(searchInput415,InputMethodManager.SHOW_IMPLICIT));}
        else{((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(searchInput415.getWindowToken(),0);searchInput415.setText("");chatFilter414="";match415=-1;drawChatMessages411(false);}
        jumpState415();
    }
    private void selectMatch415(int delta){cancelChatScroll190();if(matches415.isEmpty()){match415=-1;if(searchCount415!=null)searchCount415.setText("0");return;}match415=(match415+delta+matches415.size())%matches415.size();if(searchCount415!=null)searchCount415.setText((match415+1)+"/"+matches415.size());final View row=matches415.get(match415);final ScrollView sc=chatScroll411;sc.post(()->{if(sc==chatScroll411&&row.getParent()==chatBubbles411)sc.smoothScrollTo(0,Math.max(0,row.getTop()-sc.getHeight()/3));});}

    // Magic Messenger Pro: scoped shared pin pointers and direct message navigation.
    private DocumentSnapshot anchor188;
    private String target188="";
    private long jumpRequest188;private long unreadSince188=-1;
    private final Map<String,View> messageRows188=new HashMap<>();
    private boolean latestPage188(){return anchor188==null&&history4176.isLatest();}
    private void scrollMessage188(String id){
        View row=messageRows188.get(id);ScrollView sc=chatScroll411;
        if(row==null||sc==null)return;
        cancelChatScroll190();sc.post(()->{if(sc!=chatScroll411||row.getParent()!=chatBubbles411)return;sc.smoothScrollTo(0,Math.max(0,row.getTop()-sc.getHeight()/3));row.setAlpha(.55f);row.animate().alpha(1f).setDuration(450).start();});
    }
    private void jumpMessage188(String id){
        if(!chatOpen411()||roomClearing413||id==null||!id.matches("[A-Za-z0-9]{20}"))return;
        if(messageRows188.containsKey(id)&&messageRows188.get(id).getParent()==chatBubbles411){scrollMessage188(id);return;}
        final String account=uid48,room=chatRoom411;final long request=++jumpRequest188;
        chatRef411(room).collection("messages").document(id).get(Source.SERVER).addOnCompleteListener(t->{
            if(request!=jumpRequest188||!activeRoom413(account,room)||roomClearing413)return;
            if(!t.isSuccessful()){toast("Не удалось открыть сообщение");return;}
            DocumentSnapshot d=t.getResult();if(!d.exists()||Boolean.TRUE.equals(d.getBoolean("deleted"))||d.getTimestamp("at")==null){toast("Сообщение удалено или недоступно");return;}
            if(searching415)showSearch415(false);history4176.clear();anchor188=d;target188=id;openChatPage4176();
        });
    }
    private String preview188(DocumentSnapshot d){String q=d==null?null:d.getString("text");return q==null||q.isEmpty()?"Сообщение":q.substring(0,Math.min(180,q.length()));}
    private void beginReply188(DocumentSnapshot d){if(!chatOpen411()||roomClearing413||voiceRecorder412!=null||Boolean.TRUE.equals(d.getBoolean("deleted")))return;hideEmoji189();chatReply414(d);if(chatInput411!=null){chatInput411.requestFocus();((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showSoftInput(chatInput411,InputMethodManager.SHOW_IMPLICIT);}}
    private final class SwipeReply188 extends LinearLayout {
        private final DocumentSnapshot message;private final boolean enabled;private float sx,sy;private boolean tracking,drag,armed,hapticSent;private final android.graphics.Paint replyPaint421=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        SwipeReply188(DocumentSnapshot d,boolean allow){super(MainActivity.this);message=d;enabled=allow;setOrientation(HORIZONTAL);}
        @Override protected void dispatchDraw(android.graphics.Canvas canvas){super.dispatchDraw(canvas);if(!drag||getChildCount()==0)return;View child=getChildAt(0);float dx=child.getTranslationX();if(Math.abs(dx)<dp(18))return;float x=dx>0?child.getLeft()+dp(16):child.getRight()-dp(16);float y=child.getTop()+child.getHeight()/2f;replyPaint421.setStyle(android.graphics.Paint.Style.FILL);replyPaint421.setColor(link456());replyPaint421.setAlpha(armed?255:130);canvas.drawCircle(x,y,dp(12),replyPaint421);replyPaint421.setColor(WHITE);replyPaint421.setStyle(android.graphics.Paint.Style.STROKE);replyPaint421.setStrokeWidth(dp(2));replyPaint421.setStrokeCap(android.graphics.Paint.Cap.ROUND);float n=dp(5);canvas.drawLine(x+n,y-n/2,x-n,y-n/2,replyPaint421);canvas.drawLine(x-n,y-n/2,x-n/4,y-n,replyPaint421);canvas.drawLine(x-n,y-n/2,x-n/4,y,replyPaint421);canvas.drawLine(x+n,y-n/2,x+n,y+n,replyPaint421);}
        @Override public boolean onInterceptTouchEvent(MotionEvent e){if(!selected420.isEmpty()){if(e.getActionMasked()==MotionEvent.ACTION_DOWN){sx=e.getX();sy=e.getY();tracking=true;}return true;}if(!enabled)return super.onInterceptTouchEvent(e);switch(e.getActionMasked()){
            case MotionEvent.ACTION_DOWN:sx=e.getX();sy=e.getY();tracking=true;drag=false;armed=false;hapticSent=false;break;
            case MotionEvent.ACTION_MOVE:float dx=e.getX()-sx,dy=e.getY()-sy;if(Math.abs(dy)>dp(12)&&Math.abs(dy)>Math.abs(dx))tracking=false;if(tracking&&Math.abs(dx)>dp(14)&&Math.abs(dx)>Math.abs(dy)*1.6f){drag=true;getParent().requestDisallowInterceptTouchEvent(true);return true;}break;
            case MotionEvent.ACTION_CANCEL:case MotionEvent.ACTION_POINTER_DOWN:case MotionEvent.ACTION_UP:tracking=false;break;
        }return super.onInterceptTouchEvent(e);}
        @Override public boolean onTouchEvent(MotionEvent e){if(!selected420.isEmpty()){if(e.getActionMasked()==MotionEvent.ACTION_MOVE&&(Math.abs(e.getX()-sx)>dp(12)||Math.abs(e.getY()-sy)>dp(12)))tracking=false;if(e.getActionMasked()==MotionEvent.ACTION_UP&&tracking)toggleSelection420(message);return true;}if(!drag)return super.onTouchEvent(e);float dx=e.getX()-sx,dy=e.getY()-sy;View b=getChildCount()>0?getChildAt(0):null;switch(e.getActionMasked()){
            case MotionEvent.ACTION_MOVE:if(b!=null)b.setTranslationX(Math.max(-dp(70),Math.min(dp(70),dx)));boolean now=Math.abs(dx)>=dp(52);if(now&&!hapticSent){hapticSent=true;studioHaptics4231.pulse(this,StudioHaptics4231.ACTION);}armed=now;invalidate();return true;
            case MotionEvent.ACTION_UP:if(b!=null)b.animate().translationX(0).setDuration(120).start();drag=false;tracking=false;if(Math.abs(dx)>=dp(52)&&Math.abs(dx)>Math.abs(dy)*1.4f){beginReply188(message);}armed=false;invalidate();return true;
            case MotionEvent.ACTION_CANCEL:case MotionEvent.ACTION_POINTER_DOWN:if(b!=null)b.setTranslationX(0);drag=false;tracking=false;armed=false;invalidate();return true;
        }return true;}
    }
    private LinearLayout pinnedBar188;private TextView pinnedText188;private ListenerRegistration pinsWatch188,pinMessageWatch188;
    private final ArrayList<DocumentSnapshot> pins188=new ArrayList<>();private String pinsEpoch188=null,selectedPin188="";private boolean pinBusy188;
    private CollectionReference pinsRef188(String room){return chatRef411(room).collection("pins188");}
    private void stopPins188(){if(pinsWatch188!=null)pinsWatch188.remove();if(pinMessageWatch188!=null)pinMessageWatch188.remove();pinsWatch188=null;pinMessageWatch188=null;pinsEpoch188=null;pins188.clear();selectedPin188="";pinBusy188=false;if(pinnedBar188!=null)pinnedBar188.setVisibility(View.GONE);pinnedBar188=null;pinnedText188=null;}
    private void refreshPins188(String account,String room,String epoch,boolean clearing){
        String key=epoch==null?"":epoch;
        if(clearing){if(pinsWatch188!=null)pinsWatch188.remove();if(pinMessageWatch188!=null)pinMessageWatch188.remove();pinsWatch188=null;pinMessageWatch188=null;pinsEpoch188=null;pins188.clear();selectedPin188="";if(pinnedBar188!=null)pinnedBar188.setVisibility(View.GONE);return;}
        if(key.equals(pinsEpoch188)&&pinsWatch188!=null)return;
        if(pinsWatch188!=null)pinsWatch188.remove();if(pinMessageWatch188!=null)pinMessageWatch188.remove();pinMessageWatch188=null;pins188.clear();selectedPin188="";pinsEpoch188=key;if(pinnedBar188!=null)pinnedBar188.setVisibility(View.GONE);
        pinsWatch188=pinsRef188(room).whereEqualTo("epoch",key).limit(50).addSnapshotListener((snap,error)->{
            if(!activeRoom413(account,room)||!key.equals(pinsEpoch188)||roomClearing413||pinnedBar188==null)return;
            if(error!=null||snap==null){pinnedBar188.setVisibility(View.GONE);return;}
            pins188.clear();pins188.addAll(snap.getDocuments());pins188.sort((a,b)->Long.compare(chatMillis411(b.getTimestamp("at")),chatMillis411(a.getTimestamp("at"))));
            if(pins188.isEmpty()){selectedPin188="";if(pinMessageWatch188!=null)pinMessageWatch188.remove();pinMessageWatch188=null;pinnedBar188.setVisibility(View.GONE);return;}
            String next=pins188.get(0).getId();for(DocumentSnapshot d:pins188)if(d.getId().equals(selectedPin188))next=selectedPin188;
            showPin188(account,room,next);
        });
    }
    private boolean pinned188(String id){for(DocumentSnapshot d:pins188)if(id.equals(d.getId()))return true;return false;}
    private void showPin188(String account,String room,String id){
        if(pinnedBar188==null)return;boolean same=id.equals(selectedPin188)&&pinMessageWatch188!=null;
        selectedPin188=id;pinnedBar188.setVisibility(View.VISIBLE);if(same)return;
        if(pinMessageWatch188!=null)pinMessageWatch188.remove();pinnedText188.setText("Закреплено · загрузка…");
        pinMessageWatch188=chatRef411(room).collection("messages").document(id).addSnapshotListener((d,e)->{
            if(!activeRoom413(account,room)||!id.equals(selectedPin188)||roomClearing413||pinnedText188==null)return;
            pinnedText188.setText(e!=null||d==null||!d.exists()||Boolean.TRUE.equals(d.getBoolean("deleted"))?"Сообщение недоступно · можно открепить":preview188(d));
        });
    }
    private void choosePin188(){if(pins188.isEmpty())return;ArrayList<DocumentSnapshot> copy=new ArrayList<>(pins188);String[] labels=new String[copy.size()];for(int i=0;i<labels.length;i++)labels[i]="Закрепление "+(i+1)+" · "+(copy.get(i).getTimestamp("at")==null?"":formatDate(copy.get(i).getTimestamp("at").toDate(),"dd.MM HH:mm"));if(chatSnapshot411!=null)for(int i=0;i<copy.size();i++)for(DocumentSnapshot d:chatSnapshot411.getDocuments())if(d.getId().equals(copy.get(i).getId())){labels[i]=preview188(d);break;}final String account=uid48,room=chatRoom411;dialog4().setTitle("Закреплённые сообщения (до 50)").setItems(labels,(d,i)->{if(activeRoom413(account,room)){String id=copy.get(i).getId();showPin188(account,room,id);jumpMessage188(id);}}).setNeutralButton("Открепить выбранное",(d,i)->{if(activeRoom413(account,room)&&!selectedPin188.isEmpty())changePin188(selectedPin188,false);}).setNegativeButton("Закрыть",null).show();}
    private void changePin188(String id,boolean add){
        if(!groupPin4217(chatRoom411)){toast("Закреплять могут администраторы группы");return;}
        if(!chatOpen411()||roomClearing413||pinBusy188||pinsEpoch188==null||id==null||!id.matches("[A-Za-z0-9]{20}")){toast("Дождитесь подключения к чату");return;}
        if(add&&pins188.size()>=50&&!pinned188(id)){toast("Открепите одно из сообщений (50 закреплений)");return;}
        final String account=uid48,room=chatRoom411,epoch=pinsEpoch188;pinBusy188=true;
        DocumentReference pin=pinsRef188(room).document(id),message=chatRef411(room).collection("messages").document(id),reset=resetRef413(room);
        db48.runTransaction(tx->{DocumentSnapshot lock=tx.get(reset);String current=lock.getString("epoch");if(Boolean.TRUE.equals(lock.getBoolean("clearing"))||!epoch.equals(current==null?"":current))throw new IllegalStateException("epoch");if(add){DocumentSnapshot d=tx.get(message);if(!d.exists()||Boolean.TRUE.equals(d.getBoolean("deleted")))throw new IllegalStateException("message");Map<String,Object> data=new HashMap<>();data.put("epoch",epoch);data.put("at",FieldValue.serverTimestamp());tx.set(pin,data);}else tx.delete(pin);return null;}).addOnCompleteListener(t->{if(activeRoom413(account,room)){pinBusy188=false;toast(t.isSuccessful()?(add?"Сообщение закреплено":"Сообщение откреплено"):"Не удалось изменить закрепление");}});
    }
    private boolean localChatPin188(String room){return chatPrefs411().getBoolean("localPin188_"+room,false);}
    private TextView chatReplyBar414;
    private DocumentSnapshot chatReply414;
    private String chatDraftKey414(String room){return "draft414_"+room;}
    private void chatReply414(DocumentSnapshot d){
        chatReply414=d;
        if(!chatRoom411.isEmpty()){android.content.SharedPreferences.Editor edit=chatPrefs411().edit();if(d==null)edit.remove(chatDraftKey414(chatRoom411)+"_reply");else edit.putString(chatDraftKey414(chatRoom411)+"_reply",d.getId());edit.apply();}
        if(chatReplyBar414!=null){chatReplyBar414.setText(d==null?"":"Ответ: "+preview188(d)+"   ×");chatReplyBar414.setVisibility(d==null?View.GONE:View.VISIBLE);}
    }
    private void chatMenu414(DocumentSnapshot d){
        if(!selected420.isEmpty()){toggleSelection420(d);return;}
        if(!chatOpen411()||Boolean.TRUE.equals(d.getBoolean("deleted")))return;
        final String room=chatRoom411, account=uid48;
        boolean mine=account.equals(d.getString("sender"));
        ArrayList<String> actions=new ArrayList<>(Arrays.asList("Реакция","Выбрать","Ответить","Копировать","Переслать"));
        if(isVoice412(d)||isAttachment413(d))actions.remove("Копировать");
        if(isOrderChat4140(d)){actions.remove("Переслать");actions.remove("Копировать");}
        actions.add(pinned188(d.getId())?"Открепить":"Закрепить");
        if(mine){if(!isVoice412(d)&&!isAttachment413(d)&&!isOrderChat4140(d))actions.add("Редактировать");actions.add("Удалить");}
        chatActionMenu421(d,actions,i->{
            if(!chatOpen411()||!room.equals(chatRoom411)||!account.equals(uid48))return;
            String value=d.getString("text");if(value==null)value="";
            switch(actions.get(i)){
                case "Реакция":reactionPicker420(d);break;
                case "Выбрать":toggleSelection420(d);break;
                case "Ответить":beginReply188(d);break;
                case "Закрепить":changePin188(d.getId(),true);break;
                case "Открепить":changePin188(d.getId(),false);break;
                case "Копировать":copyValue499(value);break;
                case "Переслать":if(isAttachment413(d)){forwardAttachment413(d);break;}if(isVoice412(d)){forwardVoice412(d);break;}final String forward="Пересланное сообщение: "+value;ArrayList<String> rooms=new ArrayList<>(chatNames411.keySet());String[] names=new String[rooms.size()];for(int j=0;j<names.length;j++)names[j]=chatNames411.get(rooms.get(j));dialog4().setTitle("Переслать в чат").setItems(names,(x,j)->{if(chatOpen411()&&account.equals(uid48)){openChatRoom411(rooms.get(j));chatInput411.setText(forward.substring(0,Math.min(4000,forward.length())));chatInput411.setSelection(chatInput411.length());}}).show();break;
                case "Редактировать":EditText e=new EditText(this);styleInput(e);e.setFilters(new InputFilter[]{new InputFilter.LengthFilter(4000)});e.setText(value);dialog4().setTitle("Редактировать сообщение").setView(e).setNegativeButton("Отмена",null).setPositiveButton("Сохранить",(x,j)->{String v=e.getText().toString().trim();if(!v.isEmpty()&&account.equals(uid48))chatChange414(room,d,v,false);}).show();break;
                case "Удалить":dialog4().setTitle("Переместить сообщение в корзину?").setMessage("У всех участников сообщение исчезнет. Восстановить его можно в течение 7 дней.").setNegativeButton("Отмена",null).setPositiveButton("Удалить",(x,j)->{if(account.equals(uid48))chatChange414(room,d,"Сообщение удалено",true);}).show();break;
            }
        });
    }
    private void chatActionMenu421(DocumentSnapshot message,ArrayList<String> actions,java.util.function.IntConsumer action){
        final Dialog menu=new HapticDialog4231(this);LinearLayout panel=vertical();panel.setBackground(shape(surface,20));panel.setPadding(dp(10),dp(8),dp(10),dp(8));
        LinearLayout emojis=horizontal();emojis.setGravity(Gravity.CENTER);for(String emoji:new String[]{"👍","❤️","🔥","😂","😮","😢","👎","✅"}){TextView cell=text(emoji,22,false);cell.setTextColor(darkMode?Color.WHITE:Color.BLACK);cell.setAlpha(1f);cell.setGravity(Gravity.CENTER);emojis.addView(cell,new LinearLayout.LayoutParams(0,dp(44),1));cell.setOnClickListener(v->{menu.dismiss();if(chatOpen411()&&messageRows188.containsKey(message.getId()))react420(message,emoji);});}panel.addView(emojis);
        TextView preview=text(preview188(message),14,false);preview.setMaxLines(3);preview.setPadding(dp(12),dp(8),dp(12),dp(8));preview.setBackground(shape(darkMode?0xff292e36:0xffedf3fa,12));panel.addView(preview);
        String[] labels={"Выбрать","Ответить","Копировать","Переслать","Закрепить","Открепить","Редактировать","Удалить"};String[] glyphs={"check","reply","copy","forward","pin","pin","edit","trash"};
        ScrollView scroll=new ScrollView(this);LinearLayout rows=vertical();scroll.addView(rows);for(int i=0;i<actions.size();i++){final int index=i;String name=actions.get(i);if(name.equals("Реакция"))continue;int pos=Arrays.asList(labels).indexOf(name);LinearLayout item=horizontal();item.setGravity(Gravity.CENTER_VERTICAL);item.setPadding(dp(10),0,dp(10),0);item.setMinimumHeight(dp(42));int color=name.equals("Удалить")?RED:link456();if(pos>=0){MagicChatGlyph492 icon=new MagicChatGlyph492(this,glyphs[pos],color,21);icon.setFocusable(false);item.addView(icon,new LinearLayout.LayoutParams(dp(34),dp(42)));}TextView label=text(name,15,false);label.setTextColor(color);item.addView(label,new LinearLayout.LayoutParams(0,-2,1));feedback47(item);rows.addView(item);item.setOnClickListener(v->{menu.dismiss();action.accept(index);});}panel.addView(scroll,new LinearLayout.LayoutParams(-1,Math.min(dp(340),dp(42)*Math.max(1,actions.size()-1))));
        menu.setContentView(panel);Window w=menu.getWindow();if(w!=null){w.setBackgroundDrawableResource(android.R.color.transparent);w.addFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND);w.setDimAmount(.40f);}menu.show();if(w!=null)w.setLayout(Math.min(dp(340),getResources().getDisplayMetrics().widthPixels-dp(24)),-2);
    }
    private void chatActionMenu415(ArrayList<String> actions,java.util.function.IntConsumer action){
        final Dialog menu=new HapticDialog4231(this);LinearLayout panel=vertical();panel.setBackground(shape(surface,20));panel.setPadding(dp(8),dp(6),dp(8),dp(6));
        for(int i=0;i<actions.size();i++){final int index=i;TextView item=text(actions.get(i),16,false);item.setGravity(Gravity.CENTER_VERTICAL);item.setPadding(dp(16),0,dp(16),0);item.setTextColor(actions.get(i).equals("Удалить")?RED:link456());feedback47(item);item.setMinHeight(dp(48));item.setPadding(dp(16),dp(8),dp(16),dp(8));panel.addView(item,new LinearLayout.LayoutParams(-1,-2));item.setOnClickListener(v->{menu.dismiss();action.accept(index);});}
        menu.setContentView(panel);Window w=menu.getWindow();if(w!=null){w.setBackgroundDrawableResource(android.R.color.transparent);w.setLayout(dp(250),-2);}menu.show();if(w!=null)w.setLayout(dp(250),-2);
    }
    private Dialog trashDialog4216;
    private static final long TRASH_WINDOW4216=7L*24*60*60*1000;
    private void chatChange414(String room,DocumentSnapshot d,String value,boolean deleted){
        if(deleted){changeTrash4216(room,d.getId(),0,()->{});return;}
        DocumentReference ref=chatRef411(room);DocumentReference message=ref.collection("messages").document(d.getId());final String account=uid48;
        db48.runTransaction(tx->{DocumentSnapshot current=tx.get(message),summary=tx.get(ref);if(!account.equals(uid48)||!account.equals(current.getString("sender"))||Boolean.TRUE.equals(current.getBoolean("deleted")))throw new IllegalStateException("message");Map<String,Object> changes=new HashMap<>();changes.put("text",value);changes.put("editedAt",FieldValue.serverTimestamp());changes.put("deleted",false);tx.update(message,changes);if(d.getId().equals(summary.getString("messageId")))tx.update(ref,changes);return null;}).addOnFailureListener(e->toast("Не удалось изменить сообщение"));
    }
    // 0 = move, 1 = restore, 2 = permanently remove payload. Keep tombstone for history compatibility.
    private void changeTrash4216(String room,String id,int operation,Runnable done){
        final String account=uid48; if(!activeRoom413(account,room)||roomClearing413)return;
        DocumentReference ref=chatRef411(room), message=ref.collection("messages").document(id), reset=resetRef413(room);
        db48.runTransaction(tx->{
            DocumentSnapshot current=tx.get(message),summary=tx.get(ref),lock=tx.get(reset);
            String epoch=lock.getString("epoch"), itemEpoch=current.getString("epoch413");
            if(!account.equals(uid48)||!current.exists()||!account.equals(current.getString("sender"))||Boolean.TRUE.equals(lock.getBoolean("clearing"))||!Objects.equals(epoch==null?"":epoch,itemEpoch==null?"":itemEpoch))throw new IllegalStateException("access");
            boolean deleted=Boolean.TRUE.equals(current.getBoolean("deleted"));Timestamp at=current.getTimestamp("trashAt4216");
            Map<String,Object> changes=new HashMap<>(), summaryChanges=new HashMap<>();
            if(operation==0){if(deleted||at!=null)throw new IllegalStateException("deleted");changes.put("trashText4216",current.getString("text"));changes.put("trashAt4216",FieldValue.serverTimestamp());summaryChanges.put("deleted",true);summaryChanges.put("text","Сообщение удалено");}
            else {if(!deleted||at==null||current.getString("trashText4216")==null)throw new IllegalStateException("trash");changes.put("trashText4216",FieldValue.delete());changes.put("trashAt4216",FieldValue.delete());
                if(operation==1){if(System.currentTimeMillis()-chatMillis411(at)>=TRASH_WINDOW4216)throw new IllegalStateException("expired");summaryChanges.put("deleted",false);summaryChanges.put("text",current.getString("trashText4216"));}
                else {changes.put("purged4216",true);Long n=current.getLong("fileParts413");if(n!=null)for(int i=0;i<n&&i<9;i++)tx.delete(ref.collection("files413").document(id+"_"+i));for(String key:ATTACH_KEYS413)if(current.contains(key))changes.put(key,FieldValue.delete());for(String key:new String[]{"audio412","duration412","voiceWave420","replyText","replyId","orderId4140","reactions420"})if(current.contains(key))changes.put(key,FieldValue.delete());}
            }
            if(operation!=2){summaryChanges.put("editedAt",FieldValue.serverTimestamp());changes.putAll(summaryChanges);}
            tx.update(message,changes);if(operation!=2&&id.equals(summary.getString("messageId")))tx.update(ref,summaryChanges);return null;
        }).addOnCompleteListener(t->{if(!activeRoom413(account,room))return;if(!t.isSuccessful()){toast("Операция не выполнена. Проверьте сеть, права и срок хранения.");return;}if(operation!=1&&id.equals(voicePlayingId412)&&room.equals(voiceRoom4212))stopVoicePlayer412();toast(operation==0?"Сообщение в корзине":operation==1?"Сообщение восстановлено":"Содержимое удалено окончательно");done.run();});
    }
    private long trashBytes4216(DocumentSnapshot d){Long size=d.getLong("fileSize413");long n=size==null?0:size;for(String k:new String[]{"audio412","fileThumb413","voiceWave420"}){Blob b=d.getBlob(k);if(b!=null)n+=b.toBytes().length;}String body=d.getString("trashText4216");return n+(body==null?0:body.getBytes(java.nio.charset.StandardCharsets.UTF_8).length);}
    private void openTrash4216(String room){
        final String account=uid48; if(!activeRoom413(account,room))return;
        if(trashDialog4216!=null)trashDialog4216.dismiss();final Dialog dialog=new HapticDialog4231(this);trashDialog4216=dialog;dialog.setOnDismissListener(v->{if(trashDialog4216==dialog)trashDialog4216=null;});LinearLayout shell=vertical();shell.setBackgroundColor(BG);shell.setPadding(dp(16),dp(12),dp(16),dp(12));
        LinearLayout header=horizontal();header.setGravity(Gravity.CENTER_VERTICAL);header.addView(attachmentIcon413("‹","Назад",()->dialog.dismiss()),new LinearLayout.LayoutParams(dp(44),dp(44)));header.addView(text("Корзина сообщений",20,true),new LinearLayout.LayoutParams(0,-2,1));shell.addView(header);
        shell.addView(muted("Ваши удалённые у всех сообщения. Восстановление — 7 дней. Файлы занимают место до окончательной очистки.",13));
        ScrollView scroll=new ScrollView(this);LinearLayout list=vertical();scroll.addView(list);shell.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));dialog.setContentView(shell);dialog.show();Window w=dialog.getWindow();if(w!=null){w.setBackgroundDrawableResource(android.R.color.transparent);w.setLayout(-1,-1);}
        trashPage4216(dialog,list,account,room,null,0,0);
    }
    private void trashPage4216(Dialog dialog,LinearLayout list,String account,String room,DocumentSnapshot cursor,int count,long bytes){
        if(!dialog.isShowing()||!activeRoom413(account,room))return;
        TextView status=muted("Загрузка…",13);list.addView(status);
        Query q=chatRef411(room).collection("messages").orderBy("trashAt4216",Query.Direction.DESCENDING).limit(30);if(cursor!=null)q=q.startAfter(cursor);
        q.get(Source.SERVER).addOnCompleteListener(t->{if(!dialog.isShowing()||!activeRoom413(account,room))return;list.removeView(status);if(!t.isSuccessful()){list.addView(noticeAction4973("Повторить загрузку",()->{list.removeAllViews();trashPage4216(dialog,list,account,room,null,0,0);}));return;}
            int found=count;long total=bytes;List<DocumentSnapshot> docs=t.getResult().getDocuments();
            for(DocumentSnapshot d:docs){Timestamp at=d.getTimestamp("trashAt4216");if(!account.equals(d.getString("sender"))||!Boolean.TRUE.equals(d.getBoolean("deleted"))||at==null)continue;found++;long size=trashBytes4216(d);total+=size;long left=TRASH_WINDOW4216-(System.currentTimeMillis()-chatMillis411(at));LinearLayout item=card(list);String title=d.getString("trashText4216");if(d.getString("fileName413")!=null)title=d.getString("fileName413");TextView body=text(title==null?"Сообщение":title,15,true);body.setMaxLines(3);item.addView(body);item.addView(muted((left>0?"Осталось: "+Math.max(1,(left+86399999L)/86400000L)+" дн.":"Срок восстановления истёк")+" · "+storageSize432(size),12));
                Runnable refresh=()->{if(dialog.isShowing()){list.removeAllViews();trashPage4216(dialog,list,account,room,null,0,0);}};
                if(left>0)item.addView(noticeAction4973("Восстановить",()->changeTrash4216(room,d.getId(),1,refresh)));
                TextView purge=noticeAction4973("Удалить окончательно",()->dialog4().setTitle("Удалить без восстановления?").setMessage("Содержимое сообщения и его вложения будут удалены.").setNegativeButton("Отмена",null).setPositiveButton("Удалить",(a,b)->changeTrash4216(room,d.getId(),2,refresh)).show());purge.setTextColor(RED);item.addView(purge);
            }
            final int n=found;final long sum=total;TextView info=muted("Загружено: "+n+" · содержимое: "+storageSize432(sum),12);list.addView(info);
            if(docs.size()==30){TextView next=noticeAction4973("Загрузить ещё",()->{list.removeView(info);trashPage4216(dialog,list,account,room,docs.get(docs.size()-1),n,sum);});list.addView(next);next.setOnClickListener(v->{list.removeView(next);list.removeView(info);trashPage4216(dialog,list,account,room,docs.get(docs.size()-1),n,sum);});}else if(n==0)list.addView(muted("Корзина пуста",14));
        });
    }

    private Timestamp chatOtherRead411;
    private QuerySnapshot chatSnapshot411;
    private int chatLimit411=40;
    private final MagicChatHistory<DocumentSnapshot> history4176=new MagicChatHistory<>();
    private long chatPageGeneration4176;
    private boolean chatPageReady4176, chatPageLoading4176, chatPageFirst4176;
    private void openChatPage4176(){
        clearSelection420();if(!chatOpen411()||chatRoom411.isEmpty())return;
        jumpRequest188++;
        cancelChatScroll190();
        chatPageReady4176=false;chatPageLoading4176=true;chatPageFirst4176=true;
        chatSnapshot411=null;matches415.clear();match415=-1;
        messageRows188.clear();chatBubbles411.removeAllViews();chatState411.setText("Загрузка истории…");
        listenChat411(chatRoom411);
    }
    private void latestChat4176(){anchor188=null;target188="";history4176.clear();openChatPage4176();}
    private void olderChat4176(boolean search){
        if(!chatPageReady4176||chatPageLoading4176||chatSnapshot411==null||chatSnapshot411.size()<chatLimit411)return;
        if(search){if(chatFilter414.isEmpty())return;history4176.beginSearch();}else history4176.cancelSearch();
        advanceChat4176();
    }
    private void advanceChat4176(){
        List<DocumentSnapshot> docs=chatSnapshot411.getDocuments();
        if(docs.size()<chatLimit411)return;
        DocumentSnapshot last=docs.get(docs.size()-1);
        if(last.getTimestamp("at")==null||last.getMetadata().hasPendingWrites()){history4176.cancelSearch();toast("Дождитесь синхронизации сообщений");return;}
        target188="";history4176.older(last);openChatPage4176();
    }
    private void newerChat4176(){target188="";history4176.newer();openChatPage4176();}

    // Presence means recently confirmed foreground activity, not licence status.
    private volatile boolean presenceForeground412=false;
    private volatile int presenceGeneration412=0;
    private String presenceAccount412="";
    private long presenceLastBeat412=0;
    private final Map<String,ListenerRegistration> presenceWatches412=new HashMap<>();
    private final Map<String,Timestamp> presenceTimes412=new HashMap<>();
    // Last server-confirmed visit survives the transition to offline.
    private final Map<String,Timestamp> presenceLastVisit4242=new HashMap<>();
    private final Map<String,Boolean> presenceStates412=new HashMap<>();
    private String presenceKey412(String room){return cloudOwner48?room:"owner";}
    private boolean presenceOnline412(String room){
        Timestamp t=presenceTimes412.get(room);if(t==null)return false;
        long age=System.currentTimeMillis()-t.toDate().getTime();return age>=-15000L&&age<120000L;
    }
    private void presenceRefresh412(){
        boolean changed=false;
        for(String room:new ArrayList<>(presenceWatches412.keySet())){boolean now=presenceOnline412(room);if(!Objects.equals(presenceStates412.put(room,now),now))changed=true;}
        if(chatOpen411()){
            if(chatRoom411.isEmpty()){if(changed)queueChatList498();}
            else if(!multiRoom4217(chatRoom411)&&normalHeader415!=null){
                boolean online=presenceOnline412(chatRoom411);
                View dot=normalHeader415.findViewWithTag("presence412_"+chatRoom411);
                if(changed&&dot!=null)dot.setBackground(shape(online?0xff22c55e:0xff9ca3af,5));
                TextView sub=normalHeader415.findViewWithTag("chatPresenceSubtitle189");
                if(sub!=null&&remoteStatus420.isEmpty()){
                    String value=online?"в сети":chatSubtitle411(chatRoom411);
                    if(!value.contentEquals(sub.getText()))sub.setText(value);
                    int color=online?link456():MUTED;if(sub.getCurrentTextColor()!=color)sub.setTextColor(color);
                }
            }
        }
    }
    private void watchPresence412(String room){
        if(multiRoom4217(room)||presenceWatches412.containsKey(room))return;
        final String account=uid48;
        presenceWatches412.put(room,db48.collection("workPresence412").document(presenceKey412(room)).addSnapshotListener(MetadataChanges.INCLUDE,(d,e)->{
            if(!chatValid411()||!account.equals(uid48)||!chatNames411.containsKey(room))return;
            if(e==null&&d!=null&&!d.getMetadata().isFromCache()&&!d.getMetadata().hasPendingWrites()){
                Timestamp at=d.exists()?d.getTimestamp("at"):null;
                if(at!=null)presenceLastVisit4242.put(room,at);else presenceLastVisit4242.remove(room);
                if(at!=null&&Boolean.TRUE.equals(d.getBoolean("active")))presenceTimes412.put(room,at);else presenceTimes412.remove(room);
            }else{
                // A cached or failed read cannot prove online; retain only confirmed history.
                presenceTimes412.remove(room);
            }
            presenceRefresh412();
        }));
    }
    private void unwatchPresence412(String room){ListenerRegistration r=presenceWatches412.remove(room);if(r!=null)r.remove();presenceTimes412.remove(room);presenceLastVisit4242.remove(room);presenceStates412.remove(room);}
    private void writePresence412(String key,boolean active,int generation){
        if(db48==null||key.isEmpty())return;
        DocumentReference ref=db48.collection("workPresence412").document(key);
        // Firestore transactions fail offline instead of replaying a stale online signal later.
        db48.runTransaction(tx->{if(generation!=presenceGeneration412||active!=presenceForeground412&&active)return null;Map<String,Object> data=new HashMap<>();data.put("active",active);data.put("at",FieldValue.serverTimestamp());tx.set(ref,data);return null;});
    }
    private final Runnable presenceTick412=new Runnable(){public void run(){
        if(!presenceForeground412||!cloudAllowed48||blocked36||uid48.isEmpty())return;
        String key=cloudOwner48?"owner":uid48;
        long now=android.os.SystemClock.elapsedRealtime();
        if(!key.equals(presenceAccount412)||presenceLastBeat412==0||now-presenceLastBeat412>=45000L){presenceAccount412=key;presenceLastBeat412=now;writePresence412(key,true,presenceGeneration412);}
        presenceRefresh412();cloudHandler48.postDelayed(this,10000L);
    }};
    private void startPresence412(){if(!presenceForeground412||!cloudAllowed48||uid48.isEmpty())return;cloudHandler48.removeCallbacks(presenceTick412);presenceTick412.run();}
    private void stopPresence412(){cloudHandler48.removeCallbacks(presenceTick412);int g=++presenceGeneration412;String key=presenceAccount412;presenceAccount412="";presenceLastBeat412=0;if(!key.isEmpty())writePresence412(key,false,g);}
    // Magic Team Chat: server-confirmed membership, existing message UI and storage.
    private ListenerRegistration groupsWatch4217;
    private final Map<String,DocumentSnapshot> groups4217=new HashMap<>();
    private boolean groupRoom4217(String room){return room!=null&&room.startsWith("g4217_");}
    private boolean multiRoom4217(String room){return "team".equals(room)||groupRoom4217(room);}
    private List<String> groupIds4217(DocumentSnapshot d,String field){ArrayList<String> out=new ArrayList<>();if(d!=null){Object raw=d.get(field);if(raw instanceof List)for(Object x:(List<?>)raw)if(x instanceof String)out.add((String)x);}return out;}
    private boolean groupPin4217(String room){return !groupRoom4217(room)||cloudOwner48||groupIds4217(groups4217.get(room),"admins").contains(uid48);}
    private void stopGroups4217(){if(groupsWatch4217!=null)groupsWatch4217.remove();groupsWatch4217=null;groups4217.clear();}
    private void watchGroups4217(){if(groupsWatch4217!=null||!chatValid411())return;final String account=uid48;Query q=db48.collection("workGroups4217");if(!cloudOwner48)q=q.whereArrayContains("members",account);groupsWatch4217=q.addSnapshotListener(MetadataChanges.INCLUDE,(snap,error)->{if(!chatValid411()||!account.equals(uid48))return;if(error!=null&&!denied493(error))return;if(error==null&&(snap==null||snap.getMetadata().isFromCache()))return;Map<String,DocumentSnapshot> next=new HashMap<>();if(error==null)for(DocumentSnapshot d:snap.getDocuments())if(groupRoom4217(d.getId())&&(cloudOwner48||groupIds4217(d,"members").contains(account)))next.put(d.getId(),d);for(String room:new ArrayList<>(groups4217.keySet()))if(!next.containsKey(room)){chatNames411.remove(room);chatLatest411.remove(room);stopUnreadWatch4273(room);ListenerRegistration old=chatSummaries411.remove(room);if(old!=null)old.remove();if(room.equals(voiceRoom4212))stopVoicePlayer412();if(room.equals(chatRoom411)&&chatOpen411())showChatList411();deleteCacheTree413(new File(getCacheDir(),"mpattachments413/"+sha48(account)+"/"+sha48(room)));}groups4217.clear();groups4217.putAll(next);for(DocumentSnapshot d:next.values()){String name=d.getString("title");chatNames411.put(d.getId(),name==null?"Группа":name);chatSummary411(d.getId());}if(chatOpen411()&&groupRoom4217(chatRoom411)&&groups4217.containsKey(chatRoom411)&&normalHeader415!=null){if(chatTitle411!=null)chatTitle411.setText(chatNames411.get(chatRoom411));View sub=normalHeader415.findViewWithTag("chatPresenceSubtitle189");if(sub instanceof TextView)((TextView)sub).setText(chatSubtitle411(chatRoom411));}chatBadge411();queueChatList498();});}
    private String groupMemberName4217(String uid){
        if(uid.equals(uid48))return cloudOwner48?"Владелец":chatOwnName411;
        String name=chatNames411.get(uid);if(name!=null&&!name.trim().isEmpty()&&!uid.equals(uid48))return name;
        if(chatSnapshot411!=null)for(DocumentSnapshot d:chatSnapshot411.getDocuments())if(uid.equals(d.getString("sender"))){String n=d.getString("name");if(n!=null&&!n.trim().isEmpty())return n;}
        return "Участник · "+uid.substring(0,Math.min(6,uid.length()));
    }
    private void groupInfo4217(String room){
        DocumentSnapshot group=groups4217.get(room);if(group==null)return;final String account=uid48;
        List<String> members=groupIds4217(group,"members"),admins=groupIds4217(group,"admins");String owner=group.getString("owner");
        LinearLayout panel=vertical();panel.setPadding(dp(14),dp(8),dp(14),dp(8));panel.addView(muted("Участников: "+members.size(),13));
        AlertDialog[] current=new AlertDialog[1];
        for(String member:members){String name=member.equals(owner)?"Владелец":groupMemberName4217(member);LinearLayout row=horizontal();row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(0,dp(8),0,dp(8));TextView avatar=text(name.substring(0,1).toUpperCase(Locale.ROOT),17,true);avatar.setGravity(Gravity.CENTER);avatar.setTextColor(link456());avatar.setBackground(shape(darkMode?0xff2b3446:0xffe8f0ff,20));row.addView(avatar,new LinearLayout.LayoutParams(dp(40),dp(40)));LinearLayout labels=vertical();labels.setPadding(dp(10),0,0,0);labels.addView(text(name,15,true));labels.addView(muted(member.equals(owner)?"Владелец":admins.contains(member)?"Администратор":"Участник",12));row.addView(labels,new LinearLayout.LayoutParams(0,-2,1));
            if(!member.equals(account)&&!name.startsWith("Участник · ")){TextView mention=noticeAction4973("@",()->{if(activeRoom413(account,room)&&groups4217.containsKey(room)&&groupIds4217(groups4217.get(room),"members").contains(member)&&chatInput411!=null){insertQuick422("@"+name+" ");if(current[0]!=null)current[0].dismiss();}});row.addView(mention,new LinearLayout.LayoutParams(dp(48),dp(42)));}panel.addView(row);}
        ScrollView scroll=new ScrollView(this);scroll.addView(panel);current[0]=dialog4().setTitle(group.getString("title")).setView(scroll).setPositiveButton("Закрыть",null).create();current[0].show();
    }
    private void editGroup4217(String room){if(!cloudOwner48||!chatOpen411())return;final String account=uid48;DocumentSnapshot existing=room==null?null:groups4217.get(room);if(room!=null&&existing==null)return;LinearLayout panel=vertical();panel.setPadding(dp(16),dp(8),dp(16),dp(8));EditText name=new EditText(this);styleInput(name);name.setSingleLine(true);name.setHint("Название группы");name.setFilters(new InputFilter[]{new InputFilter.LengthFilter(80)});if(existing!=null)name.setText(existing.getString("title"));panel.addView(name);panel.addView(text("Участники и администраторы",14,true));List<String> prior=groupIds4217(existing,"members"),oldAdmins=groupIds4217(existing,"admins");ArrayList<String> ids=new ArrayList<>();for(String id:chatNames411.keySet())if(!multiRoom4217(id)&&!id.equals(account))ids.add(id);for(String id:prior)if(!id.equals(account)&&!ids.contains(id))ids.add(id);Collections.sort(ids,(a,b)->groupMemberName4217(a).compareToIgnoreCase(groupMemberName4217(b)));Map<String,CheckBox> checks=new LinkedHashMap<>(),admins=new LinkedHashMap<>();for(String id:ids){LinearLayout row=horizontal();CheckBox c=new CheckBox(this),a=new CheckBox(this);c.setText(groupMemberName4217(id));c.setTextColor(DARK);c.setChecked(prior.contains(id));a.setText("Админ");a.setTextColor(DARK);a.setChecked(oldAdmins.contains(id));a.setEnabled(c.isChecked());c.setOnCheckedChangeListener((v,on)->{a.setEnabled(on);if(!on)a.setChecked(false);});row.addView(c,new LinearLayout.LayoutParams(0,-2,1));row.addView(a);panel.addView(row);checks.put(id,c);admins.put(id,a);}ScrollView scroll=new ScrollView(this);scroll.addView(panel);AlertDialog dlg=dialog4().setTitle(existing==null?"Новая группа":"Управление группой").setView(scroll).setNegativeButton("Отмена",null).setPositiveButton("Сохранить",null).create();dlg.show();dlg.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener(v->{if(!chatOpen411()||!account.equals(uid48)||!cloudOwner48){dlg.dismiss();return;}String title=name.getText().toString().trim();ArrayList<String> members=new ArrayList<>(),roles=new ArrayList<>();members.add(account);for(String id:ids)if(checks.get(id).isChecked()){members.add(id);if(admins.get(id).isChecked())roles.add(id);}if(title.isEmpty()||members.size()<2||members.size()>20){toast("Название и от 1 до 19 мастеров");return;}String key=room==null?"g4217_"+UUID.randomUUID().toString().replace("-",""):room;Map<String,Object> data=new HashMap<>();data.put("title",title);data.put("owner",account);data.put("members",members);data.put("admins",roles);dlg.getButton(DialogInterface.BUTTON_POSITIVE).setEnabled(false);db48.collection("workGroups4217").document(key).set(data).addOnCompleteListener(t->{if(!account.equals(uid48))return;if(t.isSuccessful()){dlg.dismiss();toast("Группа сохранена");if(chatOpen411()&&key.equals(chatRoom411))showChatList411();}else{dlg.getButton(DialogInterface.BUTTON_POSITIVE).setEnabled(true);toast("Не удалось сохранить группу");}});});}
    private boolean chatValid411(){return cloudAllowed48&&!blocked36&&!isDestroyed()&&chatAccount411.equals(uid48)&&!uid48.isEmpty();}
    private boolean chatOpen411(){return chatValid411()&&messenger411!=null&&messenger411.isShowing();}
    private DocumentReference chatRef411(String room){return db48.collection("workChats411").document(room);}
    private String chatPrefsUid498;
    private android.content.SharedPreferences chatPrefsCache498;
    private synchronized android.content.SharedPreferences chatPrefs411(){String account=uid48;if(chatPrefsCache498==null||!Objects.equals(chatPrefsUid498,account)){chatPrefsUid498=account;chatPrefsCache498=getSharedPreferences("chat411_"+sha48(account),MODE_PRIVATE);}return chatPrefsCache498;}
    private synchronized void clearChatPrefs498(){chatPrefsUid498=null;chatPrefsCache498=null;}
    private long chatMillis411(Timestamp t){return t==null?0:t.toDate().getTime();}
    // 4.27.3: a tombstone is not an unread message. Keep the summary for previews,
    // but check the unread interval when the newest message is deleted or outgoing.
    private static boolean unreadIncoming4273(String account,String sender,boolean deleted,long at,long cursor){
        return sender!=null&&!sender.isEmpty()&&!account.equals(sender)&&!deleted&&at>cursor;
    }
    private boolean unreadMessage4273(DocumentSnapshot d,long cursor){
        return d!=null&&d.exists()&&unreadIncoming4273(uid48,d.getString("sender"),Boolean.TRUE.equals(d.getBoolean("deleted")),chatMillis411(d.getTimestamp("at")),cursor);
    }
    private static final class UnreadWatch4273 {
        final long cursor;
        boolean hasUnread;
        ListenerRegistration registration;
        UnreadWatch4273(long cursor){this.cursor=cursor;}
    }
    private final Map<String,UnreadWatch4273> unreadWatches4273=new HashMap<>();
    private void stopUnreadWatch4273(String room){
        UnreadWatch4273 watch=unreadWatches4273.remove(room);
        if(watch!=null&&watch.registration!=null)watch.registration.remove();
    }
    private void refreshUnreadWatch4273(String room){
        DocumentSnapshot last=chatLatest411.get(room);
        long cursor=chatPrefs411().getLong(room,0);
        if(!chatValid411()||!chatNames411.containsKey(room)||last==null||!last.exists()||chatMillis411(last.getTimestamp("at"))<=cursor||unreadMessage4273(last,cursor)){
            stopUnreadWatch4273(room);return;
        }
        UnreadWatch4273 existing=unreadWatches4273.get(room);
        if(existing!=null&&existing.cursor==cursor)return;
        stopUnreadWatch4273(room);
        final String account=uid48;
        final UnreadWatch4273 watch=new UnreadWatch4273(cursor);
        unreadWatches4273.put(room,watch);
        // Older messages need not contain a deleted field. Use the existing timestamp
        // index and inspect the flag locally instead of querying deleted == false.
        watch.registration=chatRef411(room).collection("messages")
            .whereGreaterThan("at",new Timestamp(new Date(cursor)))
            .addSnapshotListener(MetadataChanges.INCLUDE,(snap,error)->{
                if(!chatValid411()||!account.equals(uid48)||!chatNames411.containsKey(room)||unreadWatches4273.get(room)!=watch)return;
                if(error!=null){stopUnreadWatch4273(room);}
                else if(snap!=null){
                    boolean found=false;
                    for(DocumentSnapshot d:snap.getDocuments())if(unreadMessage4273(d,watch.cursor)){found=true;break;}
                    // Cache can be incomplete. Only confirmed results can clear a known unread interval.
                    if(found||!snap.getMetadata().isFromCache())watch.hasUnread=found;
                }
                chatBadge411();queueChatList498();
            });
    }
    private int chatUnread411(){int n=0;for(String room:chatNames411.keySet())if(chatUnreadRoom411(room))n++;return n;}
    private void chatBadge411(){queueWidgets490();int count=chatUnread411();updateChatBadge186(findViewById(android.R.id.content),count);if(messenger411!=null&&messenger411.isShowing())updateChatBadge186(messenger411.findViewById(android.R.id.content),count);}
    private void updateChatBadge186(View container,int count){if(container==null)return;View v=container.findViewWithTag("mp_chat411");if(v instanceof NoticeIcon4973)((NoticeIcon4973)v).count(count);}
    private void stopChatRoom411(){MagicChatSound493.end();hideEmoji189();sttCancel491();sttExpanded491.clear();sttStages491.clear();if(chatScroll411!=null)chatScroll411.removeCallbacks(readVisible4218);seenRead4218.clear();if(trashDialog4216!=null)trashDialog4216.dismiss();if(sharedMedia422!=null)sharedMedia422.dialog.dismiss();if(previewDialog420!=null)previewDialog420.dismiss();stopStatus420();selected420.clear();reactionRows420.clear();selectionBar420=null;waveGeneration420++;wavePending420.clear();waveCache420.evictAll();hideEmoji189();emojiPanel189=null;emojiButton189=null;emojiGrid189=null;cancelChatScroll190();stopPins188();anchor188=null;target188="";jumpRequest188++;messageRows188.clear();chatPageGeneration4176++;history4176.clear();chatPageReady4176=false;chatPageLoading4176=false;chatPageFirst4176=false;thumbnailCache4150.evictAll();deletedCacheHandled4150.clear();if(resetWatch413!=null){resetWatch413.remove();resetWatch413=null;}finishVoice412(false);voiceRows412.clear();voiceButton412=null;clearVoiceUi193();searching415=false;normalHeader415=null;searchHeader415=null;searchInput415=null;searchCount415=null;jump415=null;matches415.clear();match415=-1;chatReply414=null;chatReplyBar414=null;chatFilter414="";if(chatMessages411!=null){chatMessages411.remove();chatMessages411=null;}if(chatReceipt411!=null){chatReceipt411.remove();chatReceipt411=null;}chatSnapshot411=null;chatOtherRead411=null;chatReadSent411=0;chatRoom411="";}
    private void stopMessenger411(){cloudHandler48.removeCallbacks(chatListRefresh498);chatListQueued498=false;ownNameRequest498=null;stopGroups4217();stopVoicePlayer412();stopChatRoom411();for(ListenerRegistration r:chatSummaries411.values())r.remove();chatSummaries411.clear();for(String room:new ArrayList<>(unreadWatches4273.keySet()))stopUnreadWatch4273(room);for(String room:new ArrayList<>(presenceWatches412.keySet()))unwatchPresence412(room);chatLatest411.clear();chatNames411.clear();chatAccount411="";chatRosterBusy411=false;chatOwnName411="Мастер";Dialog d=messenger411;messenger411=null;if(d!=null)d.dismiss();chatList411=null;}
    private void chatSummary411(String room){if(chatSummaries411.containsKey(room))return;final String account=uid48;chatSummaries411.put(room,chatRef411(room).addSnapshotListener((doc,error)->{if(!chatValid411()||!account.equals(uid48)||!chatNames411.containsKey(room))return;if(error==null&&doc!=null){chatLatest411.put(room,doc);refreshUnreadWatch4273(room);chatBadge411();queueChatList498();}}));}
    private void startChatSummaries411(){if(!cloudAllowed48||uid48.isEmpty()||db48==null)return;if(uid48.equals(chatAccount411)&&!chatSummaries411.isEmpty())return;stopMessenger411();chatAccount411=uid48;chatNames411.put("team","Общий чат команды");chatSummary411("team");watchGroups4217();if(!cloudOwner48){chatNames411.put(uid48,"Владелец");chatSummary411(uid48);watchPresence412(uid48);refreshChatOwnName411();return;}refreshChatRoster411();}
    private Object ownNameRequest498;
    private void refreshChatOwnName411(){if(!chatValid411()||ownNameRequest498!=null)return;final String account=uid48;final Object token=new Object();ownNameRequest498=token;db48.collection("users").document(account).get(Source.SERVER).addOnCompleteListener(task->{if(ownNameRequest498!=token)return;ownNameRequest498=null;if(task.isSuccessful()&&chatValid411()&&account.equals(uid48)){DocumentSnapshot doc=task.getResult();String n=doc.getString("displayName495");String next181=n!=null&&!n.trim().isEmpty()&&n.length()<=100?n:"Мастер";if(!Objects.equals(chatOwnName411,next181)){chatOwnName411=next181;if(chatOpen411()&&chatSnapshot411!=null)drawChatMessages411(false);}}});}
    private void refreshChatRoster411(){if(!chatValid411()||!cloudOwner48||chatRosterBusy411)return;chatRosterBusy411=true;final String account=uid48;db48.collection("users").get(Source.SERVER).addOnCompleteListener(users->{if(!chatValid411()||!account.equals(uid48))return;if(!users.isSuccessful()){chatRosterBusy411=false;return;}db48.collection("licenses").get(Source.SERVER).addOnCompleteListener(licenses->{if(!chatValid411()||!account.equals(uid48))return;chatRosterBusy411=false;if(!licenses.isSuccessful())return;Map<String,DocumentSnapshot> byId=new HashMap<>();for(DocumentSnapshot l:licenses.getResult().getDocuments())byId.put(l.getId(),l);Set<String> active=new HashSet<>();active.add("team");for(DocumentSnapshot u:users.getResult().getDocuments())if("master".equals(u.getString("role"))){profiles495.put(u.getId(),u);if(archived4241(u))forgetMasterChoice4241(u.getId());}for(DocumentSnapshot u:users.getResult().getDocuments())if("master".equals(u.getString("role"))&&active495(u,byId.get(u.getString("licenseHash")))){active.add(u.getId());chatNames411.put(u.getId(),masterName495(u));chatSummary411(u.getId());watchPresence412(u.getId());}for(String room:new ArrayList<>(chatNames411.keySet()))if(!active.contains(room)&&!groupRoom4217(room)){chatNames411.remove(room);unwatchPresence412(room);chatLatest411.remove(room);stopUnreadWatch4273(room);ListenerRegistration old=chatSummaries411.remove(room);if(old!=null)old.remove();if(room.equals(chatRoom411)&&chatOpen411())showChatList411();}chatBadge411();queueChatList498();maybeOpenPushRoom413();});});}
    private String pendingPushRoom413="",pendingPushUid413="";
    private void openChatPush413(Intent intent){
        if(intent==null||!cloudAllowed48||!localReady48||blocked36)return;
        String room=intent.getStringExtra(ChatPushService413.ROOM),account=intent.getStringExtra(ChatPushService413.ACCOUNT);
        if(room==null||account==null)return;
        intent.removeExtra(ChatPushService413.ROOM);intent.removeExtra(ChatPushService413.ACCOUNT);
        if(!uid48.equals(account))return;
        pendingPushRoom413=room;pendingPushUid413=account;openMessenger411();maybeOpenPushRoom413();
    }
    private void maybeOpenPushRoom413(){
        if(pendingPushRoom413.isEmpty()||!uid48.equals(pendingPushUid413)||!chatOpen411()||!chatNames411.containsKey(pendingPushRoom413))return;
        String room=pendingPushRoom413;pendingPushRoom413="";pendingPushUid413="";if(!room.equals(chatRoom411))openChatRoom411(room);
    }
    private void openMessenger411(){if(!cloudAllowed48||blocked36)return;startChatSummaries411();if(cloudOwner48)refreshChatRoster411();else refreshChatOwnName411();if(messenger411!=null&&messenger411.isShowing())return;final Dialog d=new HapticDialog4231(this,android.R.style.Theme_Material_Light_NoActionBar){
        float gx,gy;boolean track,captured;int attempted;
        @Override public boolean dispatchTouchEvent(MotionEvent e){
            int a=e.getActionMasked();
            if(settling471&&swipeDialog192==this){if(a!=MotionEvent.ACTION_DOWN)return true;if(settle471!=null)settle471.end();return true;}
            if(dragging471&&swipeDialog192==this){
                if(a==MotionEvent.ACTION_MOVE)moveSwipe471(e.getX()-gx);
                else if(a==MotionEvent.ACTION_UP){moveSwipe471(e.getX()-gx);finishSwipe471(MagicSwipe192.commit(offset471,width471,dp(72)));}
                else if(a==MotionEvent.ACTION_CANCEL||a==MotionEvent.ACTION_POINTER_DOWN)finishSwipe471(false);
                return true;
            }
            ViewGroup frame=findViewById(android.R.id.content);
            LinearLayout shell=frame!=null&&frame.getChildCount()>0&&frame.getChildAt(0) instanceof LinearLayout?(LinearLayout)frame.getChildAt(0):null;
            if(a==MotionEvent.ACTION_DOWN){captured=false;attempted=0;gx=e.getX();gy=e.getY();track=gestureAccess194()&&chatRoom411.isEmpty()&&shell!=null&&gx>dp(24)&&gx<getResources().getDisplayMetrics().widthPixels-dp(24)&&!(getCurrentFocus() instanceof EditText)&&!gestureControl194(shell,e);if(track){View nav=shell.findViewWithTag(NAV_TAG191);if(nav==null)track=false;else{int[] xy=new int[2];nav.getLocationInWindow(xy);track=gy<xy[1];}}}
            else if(a==MotionEvent.ACTION_CANCEL||a==MotionEvent.ACTION_POINTER_DOWN){track=false;if(captured){captured=false;return true;}}
            else if(a==MotionEvent.ACTION_MOVE&&track){float dx=e.getX()-gx,dy=e.getY()-gy;if(!captured&&Math.abs(dy)>dp(12)&&Math.abs(dy)>Math.abs(dx))track=false;
                int step=dx<0?1:-1;if(track&&Math.abs(dx)>dp(12)&&Math.abs(dx)>1.8f*Math.abs(dy)&&gestureAccess194()&&gestureTarget194("Чаты",step)!=null&&chatRoom411.isEmpty()&&!captured){captured=true;MotionEvent cancel=MotionEvent.obtain(e);cancel.setAction(MotionEvent.ACTION_CANCEL);super.dispatchTouchEvent(cancel);cancel.recycle();return true;}}
            else if(a==MotionEvent.ACTION_UP&&track){track=false;float dx=e.getX()-gx,dy=e.getY()-gy;if(gestureAccess194()&&chatRoom411.isEmpty()&&Math.abs(dx)>dp(72)&&Math.abs(dx)>1.8f*Math.abs(dy)){String next=gestureTarget194("Чаты",dx>0?-1:1);if(next!=null){if(!captured){MotionEvent cancel=MotionEvent.obtain(e);cancel.setAction(MotionEvent.ACTION_CANCEL);super.dispatchTouchEvent(cancel);cancel.recycle();}captured=false;commitGesture194("Чаты",next,true);return true;}}}
            if(captured){if(a==MotionEvent.ACTION_UP)captured=false;return true;}
            return super.dispatchTouchEvent(e);
        }
        @Override public void onBackPressed(){if(swipeDialog192==this){cancelSwipe192();return;}if(!selected420.isEmpty()){clearSelection420();return;}if(voiceStarted193){voiceHaptic193(2);finishVoice412(false);return;}if(emojiOpen189()){hideEmoji189();return;}if(searching415){showSearch415(false);return;}if(!chatRoom411.isEmpty()){showChatList411();return;}super.onBackPressed();}};messenger411=d;d.setOnDismissListener(x->{if(swipeDialog192==d)cancelSwipe192();if(messenger411==d){stopChatRoom411();messenger411=null;chatList411=null;chatBadge411();syncMini4212();}});Window w=d.getWindow();if(w!=null){w.setWindowAnimations(0);w.setLayout(-1,-1);w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);w.setStatusBarColor(BG);w.setNavigationBarColor(BG);w.getDecorView().setSystemUiVisibility(darkMode?0:View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);}
        installChatList195(d);d.show();if(w!=null)w.setLayout(-1,-1);syncMini4212();
    }
    private LinearLayout chatShell411(String title,String subtitle,Runnable back,View leading){
        LinearLayout shell=vertical();
        shell.setBackgroundColor(BG);
        LinearLayout bar=horizontal();
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(10),dp(8),dp(10),dp(8));
        bar.addView(noticeAction4973("‹",back),new LinearLayout.LayoutParams(dp(44),dp(44)));
        if(leading!=null){
            LinearLayout.LayoutParams alp=new LinearLayout.LayoutParams(dp(44),dp(44));
            alp.setMargins(dp(6),0,dp(10),0);
            bar.addView(leading,alp);
        }
        LinearLayout labels=vertical();
        chatTitle411=text(title,18,true);chatTitle411.setMaxLines(1);chatTitle411.setEllipsize(android.text.TextUtils.TruncateAt.END);
        labels.addView(chatTitle411);
        if(subtitle!=null&&!subtitle.trim().isEmpty()){
            TextView sub=muted(subtitle,12);if(!chatRoom411.isEmpty()){sub.setTag("chatPresenceSubtitle189");if(presenceOnline412(chatRoom411)){sub.setText("в сети");sub.setTextColor(link456());}}
            sub.setPadding(0,dp(2),0,0);
            if(!chatRoom411.isEmpty()&&!multiRoom4217(chatRoom411)){
                sub.setMaxLines(2);sub.setEllipsize(android.text.TextUtils.TruncateAt.END);
            }
            labels.addView(sub);
        }
        bar.addView(labels,new LinearLayout.LayoutParams(0,-2,1));
        shell.addView(bar);
        return shell;
    }
    private String chatSubtitle411(String room){
        if(groupRoom4217(room))return "Группа · участников: "+groupIds4217(groups4217.get(room),"members").size();if("team".equals(room))return "Рабочая переписка команды";
        Timestamp seen=presenceLastVisit4242.get(room);
        return MagicPresence4242.lastVisit(seen==null?0L:seen.toDate().getTime(),System.currentTimeMillis(),java.time.ZoneId.systemDefault());
    }
    private String chatInitial411(String room){
        String name=chatNames411.get(room);
        if(name==null||name.trim().isEmpty())name="team".equals(room)?"Команда":"Мастер";
        name=name.trim();
        return name.substring(0,1).toUpperCase(new Locale("ru","RU"));
    }
    private View chatAvatar411(String room,int sizeDp){
        FrameLayout box=new FrameLayout(this);
        box.setBackground(shape(darkMode?0xff2b3446:0xffe8f0ff,sizeDp/2));
        if(multiRoom4217(room)){
            NoticeIcon4973 icon=new NoticeIcon4973(6,link456());
            FrameLayout.LayoutParams ip=new FrameLayout.LayoutParams(dp(Math.max(22,sizeDp-18)),dp(Math.max(22,sizeDp-18)),Gravity.CENTER);
            box.addView(icon,ip);
        }else{
            TextView t=new TextView(this);
            t.setText(chatInitial411(room));
            t.setTextColor(link456());
            t.setTextSize(sizeDp>=44?20:16);
            t.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
            t.setGravity(Gravity.CENTER);
            box.addView(t,new FrameLayout.LayoutParams(-1,-1));
            box.addView(new AvatarImage187(cloudOwner48?room:"@owner"),new FrameLayout.LayoutParams(-1,-1));
            {
                View dot=new View(this);
                dot.setTag("presence412_"+room);
                dot.setBackground(shape(presenceOnline412(room)?0xff22c55e:0xff9ca3af,5));
                FrameLayout.LayoutParams dp2=new FrameLayout.LayoutParams(dp(10),dp(10),Gravity.BOTTOM|Gravity.END);
                dp2.setMargins(0,0,dp(1),dp(1));
                box.addView(dot,dp2);
            }
        }
        return box;
    }
    private String chatPreview411(String room,DocumentSnapshot last){
        String draft=chatPrefs411().getString(chatDraftKey414(room),"");if(!draft.trim().isEmpty())return "Черновик: "+draft;
        if(last==null||!last.exists())return "Начать переписку";
        String preview=last.getString("text");
        if(preview==null||preview.trim().isEmpty())preview="Сообщение";
        String sender=last.getString("sender");
        if(uid48.equals(sender))return "Вы: "+preview;
        if(multiRoom4217(room)){
            String name=chatNames411.get(sender);
            if(name==null||name.trim().isEmpty())name=last.getString("name");
            if(name!=null&&!name.trim().isEmpty())return name+": "+preview;
        }
        return preview;
    }
    private String chatTime411(Timestamp at){return at==null?"":formatDate(at.toDate(),"HH:mm");}
    private boolean chatUnreadRoom411(String room){
        DocumentSnapshot last=chatLatest411.get(room);
        long cursor=chatPrefs411().getLong(room,0);
        if(last==null||!last.exists()||chatMillis411(last.getTimestamp("at"))<=cursor)return false;
        if(unreadMessage4273(last,cursor))return true;
        UnreadWatch4273 watch=unreadWatches4273.get(room);
        return watch!=null&&watch.cursor==cursor&&watch.hasUnread;
    }
    private View chatUnreadBadge411(int count){
        TextView t=new TextView(this);
        t.setText(count>99?"99+":String.valueOf(count));
        t.setTextColor(WHITE);
        t.setTextSize(11);
        t.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        t.setGravity(Gravity.CENTER);
        t.setBackground(shape(BLUE,10));
        t.setMinWidth(dp(20));
        t.setMinimumWidth(dp(20));
        t.setPadding(dp(5),0,dp(5),0);
        return t;
    }
    private String chatDayLabel411(Date d){
        String key=formatDate(d,"yyyy-MM-dd");
        String today=formatDate(new Date(),"yyyy-MM-dd");
        Calendar c=Calendar.getInstance();c.add(Calendar.DAY_OF_YEAR,-1);
        String yesterday=formatDate(c.getTime(),"yyyy-MM-dd");
        String label=new SimpleDateFormat("d MMMM",new Locale("ru","RU")).format(d);
        if(key.equals(today))return "Сегодня, "+label;
        if(key.equals(yesterday))return "Вчера, "+label;
        return label;
    }
    private View chatDayDivider411(String label){
        TextView t=muted(label,12);
        t.setPadding(dp(9),dp(3),dp(9),dp(3));
        t.setBackground(shape(darkMode?0xff34445a:0xffdce5f2,12));t.setTextColor(darkMode?0xffe0e9f5:0xff50617a);
        LinearLayout wrap=horizontal();wrap.setPadding(0,dp(8),0,dp(5));
        wrap.setGravity(Gravity.CENTER);
        wrap.addView(t);
        return wrap;
    }
    
    private void showChatList411(){
        if(!chatOpen411())return;
        cancelSwipe192();
        installChatList195(messenger411);
    }
    private void installChatList195(Dialog dialog){
        stopChatRoom411();chatTitle411=null;
        ChatPage195 candidate=handoffChat195;handoffChat195=null;
        boolean reuse=suppressMotion471&&candidate!=null&&candidate.valid();
        LinearLayout shell=reuse?candidate.shell:buildChatList192(false);
        chatList411=(LinearLayout)shell.findViewWithTag("chatList195");
        if(!reuse)fillChatList192(chatList411);
        shownChatStamp195=chatListStamp195();
        shell.setFocusableInTouchMode(true);dialog.setContentView(shell);shell.requestFocus();syncMini4212();
    }
    private LinearLayout buildChatList192(boolean preview){
        LinearLayout shell=vertical();shell.setBackgroundColor(BG);
        LinearLayout bar=profileHeader186("Чаты",null,true);bar.setPadding(dp(10),dp(8),dp(10),dp(8));shell.addView(bar);
        if(cloudOwner48){bar.addView(attachmentIcon413("⋮","Меню сообщений",()->chatActionMenu415(new ArrayList<>(Arrays.asList("Создать группу","Отправить последнюю установленную версию")),i->{if(i==0)editGroup4217(null);else shareApp182();})),new LinearLayout.LayoutParams(dp(44),dp(44)));}
        LinearLayout head=vertical();
        head.setPadding(dp(12),dp(2),dp(12),dp(6));
        EditText search=new EditText(this);
        styleInput(search);
        search.setHint("Поиск сообщений и мастеров");
        search.setText(chatSearch411);
        search.setSingleLine(true);
        search.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE);
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int b,int c){if(!search.isAttachedToWindow()||!chatOpen411()||!chatRoom411.isEmpty())return;chatSearch411=s==null?"":s.toString();drawChatList411();}public void afterTextChanged(Editable s){}});
        head.addView(search,new LinearLayout.LayoutParams(-1,dp(46)));
        shell.addView(head);
        ScrollView scroll=new ScrollView(this);
        LinearLayout list=vertical();
        list.setTag("chatList195");list.setPadding(dp(12),dp(0),dp(12),dp(12));
        scroll.addView(list);
        shell.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        shell.addView(navigation186(true));
        if(preview)fillChatList192(list);else chatList411=list;
        return shell;
    }
    private List<Object> shownChatStamp195=Collections.emptyList();
    private List<Object> chatListStamp195(){
        List<Object> stamp=new ArrayList<>();stamp.add(uid48);stamp.add(cloudOwner48);stamp.add(darkMode);stamp.add(chatSearch411);
        ArrayList<String> rooms=new ArrayList<>(chatNames411.keySet());Collections.sort(rooms);
        for(String room:rooms){DocumentSnapshot last=chatLatest411.get(room);
            stamp.add(Arrays.asList(room,chatNames411.get(room),chatPreview411(room,last),last==null?0L:chatMillis411(last.getTimestamp("at")),chatUnreadRoom411(room),localChatPin188(room),presenceOnline412(room),getSharedPreferences("chatNotify421",MODE_PRIVATE).getLong(uid48+":"+room,0)>System.currentTimeMillis()));
        }return stamp;
    }
    private boolean chatListQueued498;
    private final Runnable chatListRefresh498=()->{chatListQueued498=false;drawChatList411();};
    private void queueChatList498(){if(chatListQueued498||!chatOpen411()||!chatRoom411.isEmpty())return;chatListQueued498=true;cloudHandler48.post(chatListRefresh498);}
    private void drawChatList411(){
        if(!chatOpen411()||chatList411==null||!chatRoom411.isEmpty())return;
        cloudHandler48.removeCallbacks(chatListRefresh498);chatListQueued498=false;List<Object> stamp=chatListStamp195();if(stamp.equals(shownChatStamp195))return;
        fillChatList192(chatList411);shownChatStamp195=stamp;
    }
    private void fillChatList192(LinearLayout list){
        list.removeAllViews();
        ArrayList<String> rooms=new ArrayList<>(chatNames411.keySet());
        rooms.sort((a,b)->{if(a.equals(b))return 0;if(a.equals("team"))return -1;if(b.equals("team"))return 1;if(localChatPin188(a)!=localChatPin188(b))return localChatPin188(a)?-1:1;DocumentSnapshot x=chatLatest411.get(a),y=chatLatest411.get(b);return Long.compare(y==null?0:chatMillis411(y.getTimestamp("at")),x==null?0:chatMillis411(x.getTimestamp("at")));});
        String q=chatSearch411==null?"":chatSearch411.trim().toLowerCase(new Locale("ru","RU"));
        int shown=0;
        for(String room:rooms){
            DocumentSnapshot last=chatLatest411.get(room);
            String title=chatNames411.get(room);
            String preview=chatPreview411(room,last);
            if(!q.isEmpty()){
                String blob=((title==null?"":title)+" "+preview).toLowerCase(new Locale("ru","RU"));
                if(!blob.contains(q))continue;
            }
            shown++;
            LinearLayout c=card(list);
            c.setPadding(dp(12),dp(12),dp(12),dp(12));
            LinearLayout row=horizontal();
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.addView(chatAvatar411(room,48),new LinearLayout.LayoutParams(dp(48),dp(48)));
            LinearLayout info=vertical();
            info.setPadding(dp(12),0,dp(8),0);
            LinearLayout top=horizontal();
            TextView titleView=text((localChatPin188(room)?"⌑  ":"")+(title==null?"Чат":title),17,true);titleView.setMaxLines(1);titleView.setEllipsize(android.text.TextUtils.TruncateAt.END);
            top.addView(titleView,new LinearLayout.LayoutParams(0,-2,1));
            TextView time=muted(last==null?"":chatTime411(last.getTimestamp("at")),12);
            top.addView(time);
            info.addView(top);
            TextView p=muted(preview,13);
            p.setMaxLines(2);
            p.setEllipsize(android.text.TextUtils.TruncateAt.END);
            if(preview.startsWith("Черновик: "))p.setTextColor(RED);else if(chatUnreadRoom411(room))p.setTextColor(DARK);
            info.addView(p);
            row.addView(info,new LinearLayout.LayoutParams(0,-2,1));
            LinearLayout trail=vertical();
            trail.setGravity(Gravity.CENTER_HORIZONTAL);
            if(getSharedPreferences("chatNotify421",MODE_PRIVATE).getLong(uid48+":"+room,0)>System.currentTimeMillis())trail.addView(muted("♩×",12));if(chatUnreadRoom411(room))trail.addView(chatUnreadBadge411(1));
            TextView chevron=muted("›",22);
            chevron.setPadding(0,dp(4),0,0);
            trail.addView(chevron);
            row.addView(trail);
            c.addView(row);
            c.setOnClickListener(v->openChatRoom411(room));if(!"team".equals(room))c.setOnLongClickListener(v->{dialog4().setItems(new String[]{localChatPin188(room)?"Открепить чат":"Закрепить чат"},(d,i)->{if(chatOpen411()&&chatRoom411.isEmpty()){chatPrefs411().edit().putBoolean("localPin188_"+room,!localChatPin188(room)).apply();drawChatList411();}}).show();return true;});
        }
        if(shown==0){
            LinearLayout empty=card(list);
            empty.addView(text(q.isEmpty()?"Сообщений пока нет":"Ничего не найдено",17,true));
            empty.addView(muted(q.isEmpty()?"Переписка с мастерами и владельцем появится здесь.":"Попробуй изменить запрос поиска.",13));
        }
    }
    private LinearLayout chatBubbles411;private ScrollView chatScroll411;private EditText chatInput411;private TextView chatState411;
    private LinearLayout emojiPanel189;private MagicChatGlyph492 emojiButton189;private GridView emojiGrid189;private EditText emojiSearch492;private TextView emojiCaption492;private View[] emojiTabs492;private int emojiCategory492=1;private BaseAdapter emojiAdapter492;private List<MagicEmoji492.Entry> emojiCatalog492;private final ArrayList<MagicEmoji492.Entry> emojiVisible492=new ArrayList<>();private final Map<String,Boolean> emojiGlyphs492=new HashMap<>();private final Paint emojiPaint492=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final String[] emojiNames492={"Недавние","Эмоции","Люди и жесты","Компоненты","Природа","Еда","Путешествия","Занятия","Предметы и техника","Символы","Флаги"};
    private void hideEmoji189(){if(emojiSearch492!=null&&emojiSearch492.hasFocus()){((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(emojiSearch492.getWindowToken(),0);emojiSearch492.clearFocus();}if(emojiPanel189!=null)emojiPanel189.setVisibility(View.GONE);if(emojiButton189!=null){emojiButton189.glyph("smile");emojiButton189.setContentDescription("Открыть эмодзи");}}
    private boolean emojiOpen189(){return emojiPanel189!=null&&emojiPanel189.getVisibility()==View.VISIBLE;}
    private boolean emojiSupported492(String v){Boolean known=emojiGlyphs492.get(v);if(known==null){known=emojiPaint492.hasGlyph(v);emojiGlyphs492.put(v,known);}return known;}
    private List<MagicEmoji492.Entry> emojiCatalog492(){if(emojiCatalog492==null)try{emojiCatalog492=MagicEmoji492.read(getAssets().open("emoji492.tsv"));}catch(Exception e){emojiCatalog492=Collections.emptyList();toast("Не удалось открыть каталог эмодзи");}return emojiCatalog492;}
    private List<String> emojiRecents492(){ArrayList<String> list=new ArrayList<>();try{JSONArray a=new JSONArray(chatPrefs411().getString("emojiRecent492","[]"));for(int i=0;i<a.length()&&i<48;i++){String v=a.optString(i);if(!v.isEmpty())list.add(v);}}catch(Exception ignored){}return list;}
    private boolean emojiCanInsert492(){return chatOpen411()&&!roomClearing413&&voiceRecorder412==null&&chatInput411!=null&&chatInput411.isEnabled()&&emojiOpen189();}
    private void emojiInsert492(String value){if(!emojiCanInsert492())return;int a=chatInput411.getSelectionStart(),b=chatInput411.getSelectionEnd();if(a<0||b<0)a=b=chatInput411.length();int start=Math.min(a,b);Editable e=chatInput411.getText();if(e.length()-Math.abs(a-b)+value.length()>4000){toast("Достигнут лимит сообщения");return;}int before=e.length();e.replace(start,Math.max(a,b),value);int inserted=e.length()-before+Math.abs(a-b);chatInput411.setSelection(Math.min(e.length(),start+Math.max(0,inserted)));if(inserted<=0)return;studioHaptics4231.pulse(emojiGrid189,StudioHaptics4231.TAP);chatPrefs411().edit().putString("emojiRecent492",new JSONArray(MagicEmoji492.remember(emojiRecents492(),value)).toString()).apply();if(emojiCategory492==0&&emojiSearch492.length()==0)fillEmoji189(0);}
    private void emojiDelete492(){if(!emojiCanInsert492())return;int a=chatInput411.getSelectionStart(),b=chatInput411.getSelectionEnd();if(a<0||b<0)a=b=chatInput411.length();int start=Math.min(a,b),end=Math.max(a,b);if(start==end&&start>0){android.icu.text.BreakIterator it=android.icu.text.BreakIterator.getCharacterInstance(Locale.ROOT);it.setText(chatInput411.getText().toString());start=Math.max(0,it.preceding(start));}if(start<end){chatInput411.getText().delete(start,end);chatInput411.setSelection(start);studioHaptics4231.pulse(emojiGrid189,StudioHaptics4231.TAP);}}
    private TextView emojiCell492(){TextView t=new TextView(this);t.setTextColor(darkMode?Color.WHITE:Color.BLACK);t.setAlpha(1f);t.setTextSize(25);t.setTypeface(Typeface.DEFAULT);t.setGravity(Gravity.CENTER);t.setIncludeFontPadding(false);t.setSingleLine(true);return t;}
    private void emojiTones492(MagicEmoji492.Entry entry){List<String> tones=entry.tones();if(tones.isEmpty())return;final String account=uid48,room=chatRoom411;LinearLayout box=vertical();GridLayout grid=new GridLayout(this);grid.setColumnCount(6);box.addView(grid);AlertDialog dialog=dialog4().setTitle("Оттенок кожи").setView(box).setNegativeButton("Отмена",null).create();int i=0;for(String v:tones){if(!emojiSupported492(v))continue;TextView cell=emojiCell492();cell.setText(v);cell.setContentDescription(entry.name);GridLayout.LayoutParams lp=new GridLayout.LayoutParams(GridLayout.spec(i/6),GridLayout.spec(i%6,1f));lp.width=0;lp.height=dp(43);grid.addView(cell,lp);i++;cell.setOnClickListener(w->{dialog.dismiss();if(activeRoom413(account,room))emojiInsert492(v);});}if(i>1)dialog.show();}
    private void fillEmoji189(int category){if(emojiGrid189==null||emojiAdapter492==null)return;emojiCategory492=category;String q=emojiSearch492==null?"":emojiSearch492.getText().toString().trim();emojiVisible492.clear();List<MagicEmoji492.Entry> all=emojiCatalog492();if(q.isEmpty()&&category==0){for(String value:emojiRecents492())if(emojiSupported492(value))emojiVisible492.add(MagicEmoji492.recentEntry(value,all));}else for(MagicEmoji492.Entry e:all)if((!q.isEmpty()?MagicEmoji492.matches(e,q):e.group+1==category)&&emojiSupported492(e.value))emojiVisible492.add(e);for(int i=0;i<emojiTabs492.length;i++){emojiTabs492[i].setBackground(i==category&&q.isEmpty()?shape(darkMode?0xff344b69:0xffe1edfc,11):null);emojiTabs492[i].setSelected(i==category&&q.isEmpty());((MagicChatGlyph492)emojiTabs492[i]).setTextColor(i==category&&q.isEmpty()?link456():MUTED);}emojiCaption492.setText(emojiVisible492.isEmpty()?(q.isEmpty()?"Пока нет эмодзи":"Ничего не найдено"):(q.isEmpty()?emojiNames492[category]:"Результаты поиска")+" · "+emojiVisible492.size());emojiAdapter492.notifyDataSetChanged();emojiGrid189.setSelection(0);}
    private void toggleEmoji189(){if(!chatOpen411()||roomClearing413||voiceRecorder412!=null||chatInput411==null||emojiPanel189==null)return;InputMethodManager ime=(InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);if(emojiOpen189()){hideEmoji189();chatInput411.requestFocus();ime.showSoftInput(chatInput411,InputMethodManager.SHOW_IMPLICIT);}else{boolean follow=latestPage188()&&nearBottom415();ime.hideSoftInputFromWindow(chatInput411.getWindowToken(),0);emojiPanel189.setVisibility(View.VISIBLE);emojiButton189.glyph("keyboard");emojiButton189.setContentDescription("Открыть клавиатуру");fillEmoji189(emojiCategory492);if(follow)emojiPanel189.post(()->{if(emojiOpen189())jumpBottom415();});}}
    private LinearLayout buildEmoji189(){
        LinearLayout panel=vertical();panel.setBackgroundColor(surface);panel.setPadding(dp(6),dp(4),dp(6),dp(4));
        LinearLayout search=horizontal();search.setGravity(Gravity.CENTER_VERTICAL);search.setBackground(shape(darkMode?0xff292e36:0xfff2f5fa,12));MagicChatGlyph492 lens=new MagicChatGlyph492(this,"search",MUTED,19);search.addView(lens,new LinearLayout.LayoutParams(dp(32),dp(34)));emojiSearch492=new EditText(this);styleInput(emojiSearch492);emojiSearch492.setTextSize(13);emojiSearch492.setSingleLine(true);emojiSearch492.setHint("Поиск эмодзи");emojiSearch492.setPadding(0,0,0,0);emojiSearch492.setBackgroundColor(Color.TRANSPARENT);search.addView(emojiSearch492,new LinearLayout.LayoutParams(0,dp(36),1));MagicChatGlyph492 del=new MagicChatGlyph492(this,"delete",link456(),21);del.setContentDescription("Удалить последний символ сообщения");del.setOnClickListener(v->emojiDelete492());search.addView(del,new LinearLayout.LayoutParams(dp(42),dp(36)));panel.addView(search);
        HorizontalScrollView tabs=new HorizontalScrollView(this);tabs.setHorizontalScrollBarEnabled(false);LinearLayout categories=horizontal();emojiTabs492=new View[emojiNames492.length];String[] icons={"recent","smile","hand","hand","leaf","food","car","star","tech","heart","flag"};for(int i=0;i<icons.length;i++){final int n=i;MagicChatGlyph492 t=new MagicChatGlyph492(this,icons[i],MUTED,21);t.setContentDescription(emojiNames492[i]);emojiTabs492[i]=t;categories.addView(t,new LinearLayout.LayoutParams(dp(37),dp(39)));t.setOnClickListener(v->{emojiCategory492=n;if(emojiSearch492.length()>0)emojiSearch492.setText("");else fillEmoji189(n);});}tabs.addView(categories);panel.addView(tabs,new LinearLayout.LayoutParams(-1,dp(39)));emojiCaption492=muted("Эмоции",11);emojiCaption492.setPadding(dp(4),0,0,dp(2));panel.addView(emojiCaption492);
        emojiGrid189=new GridView(this);emojiGrid189.setNumColumns(7);emojiGrid189.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);emojiGrid189.setVerticalSpacing(dp(2));emojiGrid189.setHorizontalSpacing(dp(1));emojiGrid189.setSelector(new android.graphics.drawable.ColorDrawable(darkMode?0x337ab7ff:0x220078ed));emojiGrid189.setClipToPadding(false);
        emojiAdapter492=new BaseAdapter(){public int getCount(){return emojiVisible492.size();}public Object getItem(int p){return emojiVisible492.get(p);}public long getItemId(int p){return p;}public View getView(int p,View old,android.view.ViewGroup parent){TextView t=old instanceof TextView?(TextView)old:emojiCell492();MagicEmoji492.Entry e=emojiVisible492.get(p);t.setLayoutParams(new AbsListView.LayoutParams(-1,dp(42)));t.setText(e.value);t.setContentDescription(e.name);return t;}};
        emojiGrid189.setAdapter(emojiAdapter492);emojiGrid189.setOnItemClickListener((parent,v,pos,id)->{if(pos<emojiVisible492.size())emojiInsert492(emojiVisible492.get(pos).value);});emojiGrid189.setOnItemLongClickListener((parent,v,pos,id)->{if(pos>=emojiVisible492.size()||emojiVisible492.get(pos).tones().isEmpty())return false;emojiTones492(emojiVisible492.get(pos));return true;});panel.addView(emojiGrid189,new LinearLayout.LayoutParams(-1,dp(185)));
        emojiSearch492.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){if(emojiOpen189())fillEmoji189(emojiCategory492);}public void afterTextChanged(Editable e){}});emojiCategory492=1;panel.setVisibility(View.GONE);return panel;
    }

    private void openChatRoom411(String room){
        cancelSwipe192();
        if(!chatOpen411()||(groupRoom4217(room)&&!groups4217.containsKey(room)))return;
        stopChatRoom411();
        chatRoom411=room;
        // The interval listener may still be loading; the actual message page decides
        // whether the separator is needed, never a deleted summary alone.
        unreadSince188=chatPrefs411().getLong(room,0);
        refreshUnreadWatch4273(room);
        // Normal entry always starts on the newest page. Older history is opened explicitly.
        pendingChatScrollRoom466="";pendingChatScrollY466=-1;chatPageFirst4176=true;
        chatLimit411=MagicChatHistory.PAGE_SIZE;
        LinearLayout shell=chatShell411(chatNames411.get(room),chatSubtitle411(room),()->showChatList411(),chatAvatar411(room,44));
        normalHeader415=shell.getChildAt(0);
        LinearLayout bar=(LinearLayout)normalHeader415;bar.setBackground(shape(surface,24));bar.setPadding(dp(4),dp(3),dp(6),dp(3));LinearLayout.LayoutParams headerLp=new LinearLayout.LayoutParams(-1,-2);headerLp.setMargins(dp(6),dp(4),dp(6),dp(3));bar.setLayoutParams(headerLp);
        bar.removeViewAt(0);bar.addView(chatTool415(4,"Назад",()->showChatList411()),0,new LinearLayout.LayoutParams(dp(44),dp(44)));
        bar.addView(chatTool415(7,"Поиск",()->showSearch415(true)),new LinearLayout.LayoutParams(dp(44),dp(44)));
        TextView more413=attachmentIcon413("⋮","Меню чата",()->roomMenu413(room));bar.addView(more413,new LinearLayout.LayoutParams(dp(36),dp(44)));
        bar.getChildAt(1).setOnClickListener(v->shared420(room));bar.getChildAt(2).setOnClickListener(v->shared420(room));
        selectionBar420=horizontal();selectionBar420.setGravity(Gravity.CENTER_VERTICAL);selectionBar420.setVisibility(View.GONE);shell.addView(selectionBar420);
        searchHeader415=horizontal();searchHeader415.setGravity(Gravity.CENTER_VERTICAL);searchHeader415.setBackgroundColor(surface);searchHeader415.setPadding(dp(4),dp(4),dp(4),dp(4));
        searchHeader415.addView(chatTool415(4,"Закрыть поиск",()->showSearch415(false)),new LinearLayout.LayoutParams(dp(40),dp(44)));
        searchInput415=new EditText(this);styleInput(searchInput415);searchInput415.setSingleLine(true);searchInput415.setTextSize(15);searchInput415.setHint("Поиск в чате");searchInput415.setBackgroundColor(Color.TRANSPARENT);searchHeader415.addView(searchInput415,new LinearLayout.LayoutParams(0,dp(44),1));
        searchCount415=muted("",11);searchHeader415.addView(searchCount415);
        searchHeader415.addView(chatTool415(8,"Предыдущее совпадение",()->selectMatch415(-1)),new LinearLayout.LayoutParams(dp(34),dp(44)));
        searchHeader415.addView(chatTool415(9,"Следующее совпадение",()->selectMatch415(1)),new LinearLayout.LayoutParams(dp(34),dp(44)));
        searchInput415.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){history4176.cancelSearch();chatFilter414=s.toString().trim();match415=-1;drawChatMessages411(false);if(searching415&&!chatFilter414.isEmpty())selectMatch415(1);}public void afterTextChanged(Editable e){}});
        searchHeader415.setVisibility(View.GONE);shell.addView(searchHeader415);
        pinnedBar188=horizontal();pinnedBar188.setGravity(Gravity.CENTER_VERTICAL);pinnedBar188.setPadding(dp(12),dp(6),dp(8),dp(6));pinnedBar188.setBackground(shape(darkMode?0xff242c39:0xffe8eef6,16));
        LinearLayout pinLabels=vertical();TextView pinTitle=text("Закреплённое сообщение",11,true);pinTitle.setTextColor(link456());pinLabels.addView(pinTitle);pinnedText188=text("",13,false);pinnedText188.setMaxLines(1);pinnedText188.setEllipsize(android.text.TextUtils.TruncateAt.END);pinLabels.addView(pinnedText188);View pinLine=new View(this);pinLine.setBackground(shape(link456(),2));LinearLayout.LayoutParams accentPin=new LinearLayout.LayoutParams(dp(3),dp(34));accentPin.rightMargin=dp(9);pinnedBar188.addView(pinLine,accentPin);pinnedBar188.addView(pinLabels,new LinearLayout.LayoutParams(0,-2,1));pinLabels.setOnClickListener(v->jumpMessage188(selectedPin188));
        TextView pinMore=attachmentIcon413("⋯","Все закрепления",()->choosePin188());pinnedBar188.addView(pinMore,new LinearLayout.LayoutParams(dp(40),dp(40)));LinearLayout.LayoutParams pinLp=new LinearLayout.LayoutParams(-1,-2);pinLp.setMargins(dp(8),dp(3),dp(8),dp(3));shell.addView(pinnedBar188,pinLp);pinnedBar188.setVisibility(View.GONE);
        chatState411=muted("Загрузка…",12);
        chatState411.setPadding(dp(14),0,dp(14),dp(4));
        shell.addView(chatState411);
        chatScroll411=new ScrollView(this){@Override public void onWindowFocusChanged(boolean focus){super.onWindowFocusChanged(focus);if(focus&&this==chatScroll411)scheduleVisibleRead4218();}};
        chatScroll411.setFillViewport(true);chatScroll411.setVerticalScrollBarEnabled(false);
        chatBubbles411=vertical();
        chatBubbles411.setPadding(dp(8),dp(4),dp(8),dp(6));chatBubbles411.setGravity(Gravity.BOTTOM);
        chatScroll411.addView(chatBubbles411);
        FrameLayout history415=new FrameLayout(this);history415.setBackground(wallpaper422(appearanceValue422("wall422",room,0)));history415.addView(chatScroll411,new FrameLayout.LayoutParams(-1,-1));
        jump415=chatTool415(9,"К последнему сообщению",()->{if(latestPage188())jumpBottom415();else latestChat4176();});jump415.setBackground(shape(surface,22));jump415.setElevation(dp(3));
        FrameLayout.LayoutParams floating415=new FrameLayout.LayoutParams(dp(44),dp(44),Gravity.BOTTOM|Gravity.RIGHT);floating415.setMargins(0,0,dp(12),dp(12));history415.addView(jump415,floating415);jump415.setVisibility(View.GONE);
        TextView floatDate421=text("",12,true);floatDate421.setTextColor(WHITE);floatDate421.setBackground(shape(0xe0667b91,16));floatDate421.setPadding(dp(12),dp(5),dp(12),dp(5));floatDate421.setVisibility(View.GONE);FrameLayout.LayoutParams floatLp421=new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.CENTER_HORIZONTAL);floatLp421.topMargin=dp(8);history415.addView(floatDate421,floatLp421);
        Runnable hideDate421=()->floatDate421.setVisibility(View.GONE);
        chatScroll411.setOnScrollChangeListener((v,x,y,ox,oy)->{scheduleVisibleRead4218();jumpState415();if(y==oy||chatBubbles411==null)return;String day="";for(int i=0;i<chatBubbles411.getChildCount();i++){View child=chatBubbles411.getChildAt(i);Object tag=child.getTag();if(child.getBottom()>y&&tag instanceof String&&((String)tag).startsWith("date421:")){day=((String)tag).substring(8);break;}}if(!day.isEmpty()){if(!day.contentEquals(floatDate421.getText()))floatDate421.setText(day);floatDate421.setVisibility(View.VISIBLE);floatDate421.removeCallbacks(hideDate421);floatDate421.postDelayed(hideDate421,1300);}});
        chatScroll411.setOnTouchListener((v,e)->{if(e.getActionMasked()==MotionEvent.ACTION_MOVE&&chatBottomPending190)cancelChatScroll190();return false;});
        history415.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{
            if(v==history415&&chatScroll411!=null&&chatScroll411.getParent()==history415&&chatSnapshot411!=null&&latestPage188()&&!searching415&&b-t!=ob-ot&&ob>ot&&
                (chatBottomPending190||chatBubbles411.getHeight()-(ob-ot)-chatScroll411.getScrollY()<dp(80)))jumpBottom415();
            jumpState415();
        });
        shell.addView(history415,new LinearLayout.LayoutParams(-1,0,1));
        chatReplyBar414=muted("",12);chatReplyBar414.setTextColor(link456());chatReplyBar414.setBackground(shape(surface,12));chatReplyBar414.setPadding(dp(14),dp(9),dp(14),dp(9));chatReplyBar414.setMaxLines(2);chatReplyBar414.setVisibility(View.GONE);chatReplyBar414.setOnClickListener(v->chatReply414(null));shell.addView(chatReplyBar414);
        LinearLayout composeWrap=horizontal();
        composeWrap.setGravity(Gravity.CENTER_VERTICAL);composeWrap.setClipChildren(false);composeWrap.setClipToPadding(false);
        composeWrap.setPadding(dp(7),dp(4),dp(7),dp(6));
        LinearLayout compose=horizontal();
        compose.setGravity(Gravity.CENTER_VERTICAL);
        compose.setBackground(shape(surface,26));
        compose.setPadding(dp(6),dp(3),dp(6),dp(3));
        chatInput411=new EditText(this){@Override protected void onSelectionChanged(int start,int end){super.onSelectionChanged(start,end);if(this==chatInput411&&room.equals(chatRoom411)&&start>=0)chatPrefs411().edit().putInt(chatDraftKey414(room)+"_cursor",start).apply();}};
        styleInput(chatInput411);
        chatInput411.setBackgroundColor(Color.TRANSPARENT);
        chatInput411.setHint("Сообщение…");
        chatInput411.setMaxLines(4);
        chatInput411.setMinLines(1);
        chatInput411.setFilters(new InputFilter[]{new InputFilter.LengthFilter(4000)});
        final android.content.SharedPreferences drafts=chatPrefs411();final String draftKey=chatDraftKey414(room);
        int cursor421=drafts.getInt(draftKey+"_cursor",Integer.MAX_VALUE);chatInput411.setText(drafts.getString(draftKey,""));chatInput411.setSelection(Math.max(0,Math.min(cursor421,chatInput411.length())));
        chatInput411.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int b,int c){drafts.edit().putString(draftKey,s.toString()).apply();if(!voiceStarted193)typing420(s.length()>0);}public void afterTextChanged(Editable e){}});
        emojiButton189=new MagicChatGlyph492(this,"smile",link456(),24);emojiButton189.setContentDescription("Открыть эмодзи");feedback47(emojiButton189);emojiButton189.setOnClickListener(v->toggleEmoji189());compose.addView(emojiButton189,new LinearLayout.LayoutParams(dp(38),dp(44)));
        chatInput411.setOnClickListener(v->hideEmoji189());chatInput411.setTextSize(16);chatInput411.setPadding(dp(4),dp(6),dp(4),dp(6));
        compose.addView(chatInput411,new LinearLayout.LayoutParams(0,-2,1));
        compose.addView(attachmentClip413(),new LinearLayout.LayoutParams(dp(36),dp(44)));
        View send=voiceComposer412(room);
        LinearLayout.LayoutParams slp=new LinearLayout.LayoutParams(dp(44),dp(44));
        slp.setMargins(dp(5),0,0,0);
        voiceCompose193=compose;
        voiceNotice193=muted("",11);voiceNotice193.setGravity(Gravity.CENTER);voiceNotice193.setPadding(dp(8),dp(2),dp(8),dp(2));voiceNotice193.setVisibility(View.GONE);shell.addView(voiceNotice193);
        composeWrap.addView(compose,new LinearLayout.LayoutParams(0,-2,1));
        voiceRecordPanel193=buildVoiceRecord193();composeWrap.addView(voiceRecordPanel193,new LinearLayout.LayoutParams(0,-2,1));
        composeWrap.addView(send,slp);
        shell.addView(composeWrap);emojiPanel189=buildEmoji189();shell.addView(emojiPanel189);
        messenger411.setContentView(shell);
        shell.setFocusableInTouchMode(true);
        shell.requestFocus();
        listenChat411(room);
        watchReset413(room);watchStatus420(room);
        final String account421=uid48,reply421=drafts.getString(draftKey+"_reply","");if(reply421.matches("[A-Za-z0-9]{20}")){chatRef411(room).collection("messages").document(reply421).get(Source.SERVER).addOnSuccessListener(doc->{if(activeRoom413(account421,room)&&chatReply414==null&&reply421.equals(drafts.getString(draftKey+"_reply",""))&&!roomClearing413&&doc.exists()&&!Boolean.TRUE.equals(doc.getBoolean("deleted")))chatReply414(doc);});}
        if(!multiRoom4217(room)){
            String other=cloudOwner48?"master":"owner";
            chatReceipt411=chatRef411(room).collection("receipts").document(other).addSnapshotListener((doc,e)->{if(chatOpen411()&&room.equals(chatRoom411)&&e==null&&doc!=null){Timestamp read=doc.getTimestamp("readAt");if(!Objects.equals(chatOtherRead411,read)){chatOtherRead411=read;drawChatMessages411(false);}}});
        }
    }
    private final Set<String> soundPage493=new HashSet<>();
    private long soundToken493=-1,soundWatermark493;
    private void beginChatSound493(String room){
        soundPage493.clear();soundWatermark493=0;soundToken493=-1;MagicChatSound493.end();
        if(!paused473&&activeRoom413(uid48,room))soundToken493=MagicChatSound493.begin(this,uid48,room);
    }
    private void resumeChatSound493(){
        if(!chatOpen411()||chatRoom411.isEmpty())return;beginChatSound493(chatRoom411);
        if(chatSnapshot411!=null)observeChatSound493(uid48,chatRoom411,chatSnapshot411);
    }
    private void observeChatSound493(String account,String room,QuerySnapshot snap){
        if(paused473||!activeRoom413(account,room)||!latestPage188()||roomClearing413||soundToken493<0)return;
        if(snap.getMetadata().isFromCache()){MagicChatSound493.suspend(soundToken493);soundPage493.clear();soundWatermark493=0;return;}
        long newest=soundWatermark493;Set<String> next=new HashSet<>();
        for(DocumentSnapshot d:snap.getDocuments()){next.add(d.getId());if(!d.getMetadata().hasPendingWrites())newest=Math.max(newest,chatMillis411(d.getTimestamp("at")));}
        boolean armed=MagicChatSound493.baseline(soundToken493,soundWatermark493);
        if(armed)for(DocumentSnapshot d:snap.getDocuments()){
            long at=chatMillis411(d.getTimestamp("at"));String sender=d.getString("sender");
            if(!soundPage493.contains(d.getId())&&sender!=null&&!account.equals(sender)&&!d.getMetadata().hasPendingWrites()&&!Boolean.TRUE.equals(d.getBoolean("deleted"))&&at>0&&at>=soundWatermark493)
                MagicChatSound493.received(this,account,room,d.getId(),at,Boolean.TRUE.equals(d.getBoolean("silent4215")));
        }
        soundPage493.clear();soundPage493.addAll(next);soundWatermark493=newest;MagicChatSound493.baseline(soundToken493,newest);
    }
    private void listenChat411(String room){
        if(chatMessages411!=null)chatMessages411.remove();
        beginChatSound493(room);
        final long generation=++chatPageGeneration4176;
        final String account=uid48;
        Query query=chatRef411(room).collection("messages").orderBy("at",Query.Direction.DESCENDING);
        DocumentSnapshot cursor=history4176.cursor();if(cursor!=null)query=query.startAfter(cursor);else if(anchor188!=null)query=query.startAt(anchor188);
        chatMessages411=query.limit(chatLimit411).addSnapshotListener(MetadataChanges.INCLUDE,(snap,error)->{
            if(generation!=chatPageGeneration4176||!activeRoom413(account,room))return;
            if(error!=null){MagicChatSound493.suspend(soundToken493);soundPage493.clear();chatPageLoading4176=false;chatPageReady4176=false;history4176.cancelSearch();chatState411.setText("Не удалось загрузить историю · нажмите для повтора");chatState411.setOnClickListener(v->openChatPage4176());return;}
            if(snap==null||(groupRoom4217(room)&&snap.getMetadata().isFromCache()&&chatSnapshot411==null))return;
            observeChatSound493(account,room,snap);
            boolean first=chatSnapshot411==null;boolean follow=latestPage188()&&(first||nearBottom415());
            boolean server=!snap.getMetadata().isFromCache();boolean becameReady=server!=chatPageReady4176;
            boolean changed=first||becameReady||!snap.getDocumentChanges().isEmpty();
            if(!changed&&chatSnapshot411!=null){
                Map<String,Boolean> pending181=new HashMap<>();for(DocumentSnapshot d:chatSnapshot411.getDocuments())pending181.put(d.getId(),d.getMetadata().hasPendingWrites());
                for(DocumentSnapshot d:snap.getDocuments())if(!Objects.equals(pending181.get(d.getId()),d.getMetadata().hasPendingWrites())){changed=true;break;}
            }
            boolean reactionOnly=changed&&!first&&!becameReady&&reactionOnly420(chatSnapshot411,snap);
            if(!selected420.isEmpty()){for(DocumentSnapshot d:snap.getDocuments())if(selected420.containsKey(d.getId())){if(Boolean.TRUE.equals(d.getBoolean("deleted")))selected420.remove(d.getId());else selected420.put(d.getId(),d);}updateSelection420();}
            // Keep visibility bookkeeping bounded to the active page.
            Set<String> pageIds4220=new HashSet<>();for(DocumentSnapshot d:snap.getDocuments())pageIds4220.add(d.getId());seenRead4218.retainAll(pageIds4220);
            chatSnapshot411=snap;chatPageReady4176=server;chatPageLoading4176=false;
            chatState411.setOnClickListener(null);
            String state=(latestPage188()?"":(anchor188!=null?"Переход к сообщению · ":"История · страница "+history4176.page()+" · "))+(server?"":"Локальные данные · ожидание сети");
            chatState411.setText(state);chatState411.setPadding(dp(14),0,dp(14),state.isEmpty()?0:dp(4));
            if(reactionOnly){for(DocumentSnapshot d:snap.getDocuments())updateReaction420(d);}else if(changed){drawChatMessages411(follow&&!searching415);if(first&&searching415&&!chatFilter414.isEmpty()&&!matches415.isEmpty()){match415=-1;selectMatch415(1);}}
            if(server)scheduleVisibleRead4218();
            if(server&&history4176.searching()){
                if(!searching415||chatFilter414.isEmpty()){history4176.cancelSearch();return;}
                boolean found=false;for(DocumentSnapshot d:snap.getDocuments())if(sttMatches491(d)){found=true;break;}
                if(found){history4176.cancelSearch();match415=-1;selectMatch415(1);}
                else if(snap.size()>=chatLimit411&&history4176.nextSearchPage()){chatState411.setText("Поиск в старых сообщениях…");chatState411.post(()->{if(generation==chatPageGeneration4176&&activeRoom413(account,room)&&history4176.searching())advanceChat4176();});}
                else{history4176.cancelSearch();toast(snap.size()<chatLimit411?"Совпадений в оставшейся истории нет":"Совпадений на проверенных страницах нет. Можно продолжить поиск.");}
            }
        });
    }
    private final Set<String> seenRead4218=new HashSet<>();
    private final Runnable readVisible4218=()->markVisibleRead4218();
    private void scheduleVisibleRead4218(){
        if(chatScroll411==null||paused473||!chatOpen411())return;
        chatScroll411.removeCallbacks(readVisible4218);
        chatScroll411.postDelayed(readVisible4218,250);
    }
    private void markVisibleRead4218(){
        if(!chatOpen411()||paused473||chatScroll411==null||!chatScroll411.hasWindowFocus()||!chatScroll411.isShown()||chatSnapshot411==null||!chatPageReady4176||searching415||roomClearing413||chatBottomPending190)return;
        final String room=chatRoom411;
        long previous=chatPrefs411().getLong(room,0);
        List<DocumentSnapshot> docs=new ArrayList<>(chatSnapshot411.getDocuments());Collections.reverse(docs);
        if(docs.isEmpty())return;
        Rect viewport=new Rect();if(!chatScroll411.getGlobalVisibleRect(viewport))return;
        for(DocumentSnapshot d:docs){
            if(uid48.equals(d.getString("sender"))||Boolean.TRUE.equals(d.getBoolean("deleted"))||d.getMetadata().hasPendingWrites())continue;
            View row=messageRows188.get(d.getId());Rect visible=new Rect();
            if(row!=null&&row.getGlobalVisibleRect(visible)&&visible.intersect(viewport)&&visible.height()>=Math.min(row.getHeight(),dp(32)))seenRead4218.add(d.getId());
        }
        // A full page beginning beyond the saved cursor can hide older unread messages.
        // Do not move the receipt across that unknown gap. The explicit action is available.
        if(docs.size()>=chatLimit411&&chatMillis411(docs.get(0).getTimestamp("at"))>previous)return;
        Timestamp last=null;
        for(DocumentSnapshot d:docs){Timestamp at=d.getTimestamp("at");if(chatMillis411(at)<=previous||uid48.equals(d.getString("sender"))||Boolean.TRUE.equals(d.getBoolean("deleted")))continue;if(d.getMetadata().hasPendingWrites()||!seenRead4218.contains(d.getId()))break;last=at;}
        if(last!=null){saveRead4218(room,last);long cutoff=chatMillis411(last);for(DocumentSnapshot d:docs)if(chatMillis411(d.getTimestamp("at"))<=cutoff)seenRead4218.remove(d.getId());}
    }
    private void saveRead4218(String room,Timestamp ts){
        long latest=chatMillis411(ts);if(latest>chatPrefs411().getLong(room,0)){chatPrefs411().edit().putLong(room,latest).apply();refreshUnreadWatch4273(room);chatBadge411();}
        if(!multiRoom4217(room)&&latest>chatReadSent411){final long sent=latest;chatReadSent411=sent;Map<String,Object> data=new HashMap<>();data.put("readAt",ts);chatRef411(room).collection("receipts").document(cloudOwner48?"owner":"master").set(data).addOnFailureListener(e->{if(room.equals(chatRoom411)&&chatReadSent411==sent)chatReadSent411=0;});}
    }
    private void markAllRead4218(String room){
        final String account=uid48;dialog4().setTitle("Отметить всё прочитанным?").setMessage("Включая сообщения, которые ещё не были открыты.").setNegativeButton("Отмена",null).setPositiveButton("Прочитано",(a,b)->chatRef411(room).collection("messages").orderBy("at",Query.Direction.DESCENDING).limit(1).get(Source.SERVER).addOnCompleteListener(t->{if(!activeRoom413(account,room))return;if(!t.isSuccessful()){toast("Не удалось проверить сообщения");return;}if(!t.getResult().isEmpty()){Timestamp ts=t.getResult().getDocuments().get(0).getTimestamp("at");if(ts!=null){saveRead4218(room,ts);unreadSince188=-1;drawChatMessages411(false);}}})).show();
    }
    private int chatRenderedLimit4150;
    private final Set<String> deletedCacheHandled4150=new HashSet<>();
    private boolean sameChatGroup189(DocumentSnapshot a,DocumentSnapshot b){Timestamp x=a.getTimestamp("at"),y=b.getTimestamp("at");return x!=null&&y!=null&&Objects.equals(a.getString("sender"),b.getString("sender"))&&chatMillis411(y)-chatMillis411(x)>=0&&chatMillis411(y)-chatMillis411(x)<=120000&&formatDate(x.toDate(),"yyyy-MM-dd").equals(formatDate(y.toDate(),"yyyy-MM-dd"))&&!Boolean.TRUE.equals(a.getBoolean("deleted"))&&!Boolean.TRUE.equals(b.getBoolean("deleted"));}
    private void drawChatMessages411(boolean bottom){
        if(!chatOpen411()||chatSnapshot411==null||chatBubbles411==null)return;
        boolean follow190=latestPage188()&&!searching415&&(bottom||nearBottom415());
        chatRenderedLimit4150=chatLimit411;
        voiceRows412.clear();sttStages491.clear();reactionRows420.clear();int oldY=chatScroll411.getScrollY();matches415.clear();messageRows188.clear();chatBubbles411.removeAllViews();
        if(chatSnapshot411.size()>=chatLimit411&&chatPageReady4176){
            LinearLayout top=vertical();top.setGravity(Gravity.CENTER);
            top.addView(noticeAction4973("Предыдущие сообщения",()->olderChat4176(false)));
            if(searching415&&!chatFilter414.isEmpty())top.addView(noticeAction4973("Искать в более ранних сообщениях",()->olderChat4176(true)));
            chatBubbles411.addView(top);
        }
        List<DocumentSnapshot> docs=new ArrayList<>(chatSnapshot411.getDocuments());
        Collections.reverse(docs);
        String lastDay="",lastDayLabel498="";boolean unreadDivider188=false;View firstUnread421=null;
        for(int messageIndex=0;messageIndex<docs.size();messageIndex++){DocumentSnapshot d=docs.get(messageIndex);
            if(Boolean.TRUE.equals(d.getBoolean("deleted")))sttRemove491(d);
            if(Boolean.TRUE.equals(d.getBoolean("deleted"))&&(d.getTimestamp("trashAt4216")!=null||Boolean.TRUE.equals(d.getBoolean("purged4216")))){if(deletedCacheHandled4150.add(d.getId()))deleteCacheTree413(new File(getCacheDir(),"mpattachments413/"+sha48(uid48)+"/"+sha48(chatRoom411)+"/"+d.getId()));continue;}
            boolean groupedBefore=messageIndex>0&&sameChatGroup189(docs.get(messageIndex-1),d);
            boolean groupedAfter=messageIndex+1<docs.size()&&sameChatGroup189(d,docs.get(messageIndex+1));
            boolean matched=sttMatches491(d);
            Timestamp at=d.getTimestamp("at");
            String dayKey=at==null?"":formatDate(at.toDate(),"yyyy-MM-dd");
            if(!dayKey.equals(lastDay)&&at!=null){
                lastDayLabel498=chatDayLabel411(at.toDate());chatBubbles411.addView(chatDayDivider411(lastDayLabel498));
                lastDay=dayKey;
            }
            boolean mine=uid48.equals(d.getString("sender"));
            if(latestPage188()&&!unreadDivider188&&unreadSince188>=0&&unreadMessage4273(d,unreadSince188)){firstUnread421=chatDayDivider411("Непрочитанные сообщения");chatBubbles411.addView(firstUnread421);unreadDivider188=true;}
            if(!searching415&&selected420.isEmpty()&&albumPhoto4213(d)){
                ArrayList<DocumentSnapshot> album=new ArrayList<>();album.add(d);int j=messageIndex+1;
                while(j<docs.size()&&album.size()<10&&sameAlbum4213(d,docs.get(j))&&sameChatGroup189(d,docs.get(j))&&(mine||unreadSince188<0||(chatMillis411(d.getTimestamp("at"))>unreadSince188)==(chatMillis411(docs.get(j).getTimestamp("at"))>unreadSince188)))album.add(docs.get(j++));
                if(album.size()>1){View albumRow=albumRow4213(album,mine);if(at!=null)albumRow.setTag("date421:"+lastDayLabel498);chatBubbles411.addView(albumRow);for(DocumentSnapshot item:album)messageRows188.put(item.getId(),albumRow);messageIndex=j-1;continue;}
            }
            boolean rich=isOrderChat4140(d)||isAttachment413(d)||isVoice412(d);
            boolean deleted=Boolean.TRUE.equals(d.getBoolean("deleted"));boolean solid=mine&&!rich&&!deleted;
            LinearLayout row=new SwipeReply188(d,!isVoice412(d)&&!deleted);
            row.setGravity(mine?Gravity.RIGHT:Gravity.LEFT);
            row.setPadding(0,0,0,0);
            LinearLayout bubble=vertical();
            bubble.setPadding(dp(10),dp(6),dp(10),dp(6));
            int bubbleColor=solid?(darkMode?0xff185ab2:0xff0878ed):mine?(darkMode?0xff2c4366:0xffe0ebfb):darkMode?0xff292e36:0xffffffff;
            if(mine&&!deleted){int theme421=appearanceValue422("color421",chatRoom411,0);if(theme421>0&&theme421<4){int[] solidColors={0,0xff246195,0xff315b49,0xff634c83};int[] softColors={0,0xffd9edff,0xffd4efdf,0xffebddf9};bubbleColor=solid||darkMode?solidColors[theme421]:softColors[theme421];}}
            bubble.setBackground(MagicChatAppearance.bubble(bubbleColor,getResources().getDisplayMetrics().density,mine,!groupedAfter));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);
            lp.setMargins(dp(mine?36:0),dp(groupedBefore?1:4),dp(mine?0:36),dp(1));
            if(!mine&&multiRoom4217(chatRoom411)&&!groupedBefore){
                String sender=d.getString("sender");
                String name=chatNames411.get(sender);
                if(name==null||name.trim().isEmpty()){name=d.getString("name");if(name==null||name.trim().isEmpty())name="Мастер";}
                TextView who=muted(name,12);
                who.setTextColor(link456());
                bubble.addView(who);
            }
            if(Boolean.TRUE.equals(d.getBoolean("deleted"))&&deletedCacheHandled4150.add(d.getId()))deleteCacheTree413(new File(getCacheDir(),"mpattachments413/"+sha48(uid48)+"/"+sha48(chatRoom411)+"/"+d.getId()));
            String body=d.getString("text");
            TextView bodyView=text(body==null?"":body,appearanceValue422("font421",chatRoom411,15),false);bodyView.setPadding(0,0,0,0);
            bodyView.setMaxWidth(getResources().getDisplayMetrics().widthPixels-dp(120));if(solid)bodyView.setTextColor(WHITE);if(deleted){bodyView.setTextColor(MUTED);bodyView.setTextSize(12);bodyView.setTypeface(Typeface.DEFAULT,Typeface.ITALIC);}
            if(matched){String safeBody=body==null?"":body;android.text.SpannableString marked=new android.text.SpannableString(safeBody);String lower=safeBody.toLowerCase(Locale.ROOT),needle=chatFilter414.toLowerCase(Locale.ROOT);int pos=0;while((pos=lower.indexOf(needle,pos))>=0){int end=Math.min(safeBody.length(),pos+needle.length());if(pos<end)marked.setSpan(new android.text.style.BackgroundColorSpan(solid?0xff214b83:darkMode?0xff755a18:0xffffdf87),pos,end,33);pos+=needle.length();}bodyView.setText(marked);matches415.add(row);}
            bodyView.setTextIsSelectable(false);
            View.OnLongClickListener menu=v->{chatMenu414(d);return true;};bodyView.setOnLongClickListener(menu);bubble.setOnLongClickListener(menu);
            if(!deleted&&d.getString("replyText")!=null){TextView quote=muted("↪ "+d.getString("replyText"),12);quote.setMaxLines(2);quote.setEllipsize(android.text.TextUtils.TruncateAt.END);quote.setTextColor(solid?WHITE:link456());quote.setPadding(dp(8),dp(5),dp(8),dp(5));quote.setBackground(shape(solid?0xff287bdb:darkMode?0xff313947:0xffdce4ef,9));quote.setOnClickListener(v->jumpMessage188(d.getString("replyId")));quote.setOnLongClickListener(menu);bubble.addView(quote);}
            String tick=mine&&!deleted?(d.getMetadata().hasPendingWrites()?"  …":(chatOtherRead411!=null&&at!=null&&chatOtherRead411.compareTo(at)>=0?"  ✓✓":"  ✓")):"";
            TextView meta=muted(at==null?"…":chatTime411(at)+(d.getTimestamp("editedAt")!=null&&!Boolean.TRUE.equals(d.getBoolean("deleted"))?" · изм.":"")+tick,10);
            meta.setPadding(0,0,0,0);meta.setGravity(Gravity.RIGHT);meta.setSingleLine(true);
            if(solid)meta.setTextColor(0xffe0efff);else if(mine&&tick.contains("✓✓"))meta.setTextColor(link456());if(tick.contains("✓")){SpannableString stamp=new SpannableString(meta.getText());int from=stamp.length()-(tick.contains("✓✓")?2:1);stamp.setSpan(new MagicChatGlyph492.CheckSpan(tick.contains("✓✓")),from,stamp.length(),33);meta.setText(stamp);}
            int available=getResources().getDisplayMetrics().widthPixels-dp(90);
            if(isOrderChat4140(d)){bubble.addView(orderChatRow4140(d));bubble.addView(meta);}else if(isAttachment413(d)){bubble.addView(attachmentRow413(d));bubble.addView(meta);}else if(isVoice412(d)){bubble.addView(voiceRow412(d));bubble.addView(meta);}else if(body!=null&&!body.contains("\n")&&bodyView.getPaint().measureText(body)+meta.getPaint().measureText(meta.getText().toString())+dp(10)<available){
                LinearLayout inline=horizontal();inline.setGravity(Gravity.BOTTOM);inline.addView(bodyView,new LinearLayout.LayoutParams(-2,-2));LinearLayout.LayoutParams ml=new LinearLayout.LayoutParams(-2,-2);ml.leftMargin=dp(8);inline.addView(meta,ml);bubble.addView(inline);
            }else{bubble.addView(bodyView);bubble.addView(meta);}
            if(!deleted){LinearLayout reactions=horizontal();HorizontalScrollView reactionScroll=new HorizontalScrollView(this);reactionScroll.setHorizontalScrollBarEnabled(false);reactionScroll.addView(reactions);bubble.addView(reactionScroll,new LinearLayout.LayoutParams(-2,-2));reactionRows420.put(d.getId(),reactions);updateReaction420(d);GestureDetector gd=new GestureDetector(this,new GestureDetector.SimpleOnGestureListener(){@Override public boolean onDown(MotionEvent e){return true;}@Override public boolean onDoubleTap(MotionEvent e){react420(d,"👍");return true;}});if(!rich){bodyView.setOnTouchListener((v,e)->{gd.onTouchEvent(e);return false;});bodyView.setOnClickListener(v->{});}}
            row.addView(bubble,lp);if(!deleted){TextView check=text("○",19,true);check.setTag("selectionCheck420");check.setTextColor(link456());check.setGravity(Gravity.CENTER);row.addView(check,new LinearLayout.LayoutParams(dp(24),dp(34)));check.setText(selected420.containsKey(d.getId())?"✓":"○");check.setVisibility(selected420.isEmpty()?View.GONE:View.VISIBLE);}row.setBackgroundColor(selected420.containsKey(d.getId())?0x333390ec:Color.TRANSPARENT);
            if(at!=null)row.setTag("date421:"+lastDayLabel498);chatBubbles411.addView(row);messageRows188.put(d.getId(),row);
        }
        if(docs.isEmpty()){
            LinearLayout empty=card(chatBubbles411);
            empty.addView(text(latestPage188()?"Сообщений пока нет":"Более ранних сообщений нет",16,true));
            if(latestPage188())empty.addView(muted("Напиши первое сообщение в этот чат.",13));
        }
        if(!latestPage188()){
            LinearLayout nav=vertical();nav.setGravity(Gravity.CENTER);
            if(anchor188==null||!history4176.isLatest())nav.addView(noticeAction4973("Следующая страница",()->newerChat4176()));
            nav.addView(noticeAction4973("К последним сообщениям",()->latestChat4176()));chatBubbles411.addView(nav);
        }
        if(searchCount415!=null)searchCount415.setText(chatFilter414.isEmpty()?"":matches415.isEmpty()?"0":(Math.max(0,Math.min(match415,matches415.size()-1))+1)+"/"+matches415.size());
        if(!target188.isEmpty()&&chatPageReady4176){String target=target188;target188="";chatPageFirst4176=false;scrollMessage188(target);return;}
        if(chatPageFirst4176){chatPageFirst4176=false;if(!searching415){if(firstUnread421!=null){final View first=firstUnread421;final ScrollView sc=chatScroll411;cancelChatScroll190();final ViewTreeObserver observer=sc.getViewTreeObserver();observer.addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener(){public boolean onPreDraw(){if(observer.isAlive())observer.removeOnPreDrawListener(this);if(sc==chatScroll411&&first.getParent()==chatBubbles411)sc.scrollTo(0,first.getTop());scheduleVisibleRead4218();return true;}});sc.invalidate();}else jumpBottom415();return;}}
        if(follow190||bottom)jumpBottom415();else queueChatScroll190(oldY);
    }
    private void sendChat411(String room){sendChat4215(room,false);}
    private void sendChat4215(String room,boolean silent){
        publishStatus420("");
        if(!chatOpen411()||!room.equals(chatRoom411)||chatInput411==null)return;
        String body=chatInput411.getText().toString().trim();
        if(body.isEmpty()||body.length()>4000)return;
        if(expandQuick422(body))return;
        final String account=uid48;
        final EditText input=chatInput411;
        final DocumentSnapshot quoted=chatReply414;final String replyEpoch188=seenEpoch413;chatReply414(null);
        input.setText("");
        DocumentReference ref=chatRef411(room);
        DocumentReference msg=ref.collection("messages").document();
        Map<String,Object> data=new HashMap<>();
        data.put("sender",account);
        data.put("name",cloudOwner48?"Владелец":chatOwnName411);
        data.put("text",body);
        data.put("at",FieldValue.serverTimestamp());
        if(quoted!=null){String q=quoted.getString("text");if(q!=null&&!q.isEmpty()){data.put("replyId",quoted.getId());data.put("replyText",q.substring(0,Math.min(180,q.length())));}}
        Map<String,Object> summary=new HashMap<>(data);
        summary.put("messageId",msg.getId());
        if(silent)data.put("silent4215",true);
        commitChat413(room,account,msg,data,summary,null).addOnSuccessListener(v->ChatPushService413.dispatch(this,account,room,msg.getId())).addOnFailureListener(e->{if(chatOpen411()&&account.equals(uid48)&&room.equals(chatRoom411)){toast("Не удалось отправить сообщение");if(input==chatInput411&&input.getText().length()==0){input.setText(body);if(chatReply414==null&&quoted!=null&&Objects.equals(replyEpoch188,seenEpoch413)&&!roomClearing413)chatReply414(quoted);}}});
    }


    // Magic Voice: compressed AAC, bounded Firestore Blob, no external storage.
    private android.media.MediaRecorder voiceRecorder412;
    private android.media.MediaPlayer voicePlayer412;
    private File voiceFile412, voicePlayFile412;
    private long voiceStart412;
    private boolean voiceLocked412;
    private float voiceX412,voiceY412;
    private TextView voiceButton412,voiceStatus412;
    private TextView voiceTimer193,voiceNotice193;
    private View voiceCompose193,voiceRecordPanel193,voiceDot193,voiceCancel193;
    private android.animation.ObjectAnimator voicePulse193;
    private boolean voiceStarted193;
    private int voiceTouch193,voiceNoticeSeq193;
    private static final int VOICE_RED193=0xffd84449;
    private void voiceHaptic193(int kind){
        studioHaptics4231.pulse(voiceButton412,kind==0?StudioHaptics4231.ACTION:StudioHaptics4231.TAP);
    }
    private View buildVoiceRecord193(){
        LinearLayout panel=horizontal();panel.setGravity(Gravity.CENTER_VERTICAL);panel.setBackground(shape(surface,24));panel.setPadding(dp(10),dp(5),dp(5),dp(5));panel.setMinimumHeight(dp(48));
        LinearLayout labels=vertical();LinearLayout first=horizontal();first.setGravity(Gravity.CENTER_VERTICAL);
        voiceDot193=new View(this);voiceDot193.setBackground(shape(VOICE_RED193,5));LinearLayout.LayoutParams dotLp=new LinearLayout.LayoutParams(dp(9),dp(9));dotLp.rightMargin=dp(7);first.addView(voiceDot193,dotLp);
        voiceTimer193=text("0:00",15,true);voiceTimer193.setTextColor(VOICE_RED193);first.addView(voiceTimer193);
        TextView recording=muted("  Запись",11);first.addView(recording);labels.addView(first);
        voiceStatus412=muted("← Отмена · ↑ Фиксация",11);voiceStatus412.setMaxLines(1);voiceStatus412.setEllipsize(android.text.TextUtils.TruncateAt.END);labels.addView(voiceStatus412);
        panel.addView(labels,new LinearLayout.LayoutParams(0,-2,1));
        TextView cancel=text("×",23,true);cancel.setTextColor(VOICE_RED193);cancel.setGravity(Gravity.CENTER);cancel.setContentDescription("Отменить голосовую запись");cancel.setOnClickListener(v->{if(voiceStarted193){voiceHaptic193(2);finishVoice412(false);}});voiceCancel193=cancel;panel.addView(cancel,new LinearLayout.LayoutParams(dp(40),dp(40)));
        voiceStop420=new MagicChatGlyph492(this,"stop",link456(),19);voiceStop420.setGravity(Gravity.CENTER);voiceStop420.setContentDescription("Остановить и прослушать");voiceStop420.setVisibility(View.GONE);voiceStop420.setOnClickListener(v->{if(voiceLocked412){previewRequested420=true;finishVoice412(true);}});panel.addView(voiceStop420,new LinearLayout.LayoutParams(dp(36),dp(40)));
        liveWave420=new MagicLiveWave421(this,link456());labels.addView(liveWave420,new LinearLayout.LayoutParams(-1,dp(22)));
        panel.setVisibility(View.GONE);return panel;
    }
    private void stopVoicePulse193(){if(voicePulse193!=null){voicePulse193.cancel();voicePulse193=null;}if(voiceDot193!=null)voiceDot193.setAlpha(1f);}
    private void showVoiceRecording193(boolean recording){
        stopVoicePulse193();if(voiceCompose193!=null)voiceCompose193.setVisibility(recording?View.GONE:View.VISIBLE);
        if(voiceRecordPanel193!=null)voiceRecordPanel193.setVisibility(recording?View.VISIBLE:View.GONE);
        if(voiceButton412!=null){voiceButton412.animate().cancel();float scale=recording?1.10f:1f;if(motionEnabled47())voiceButton412.animate().scaleX(scale).scaleY(scale).setDuration(130).start();else{voiceButton412.setScaleX(scale);voiceButton412.setScaleY(scale);}}
        if(recording&&voiceDot193!=null&&motionEnabled47()){voicePulse193=android.animation.ObjectAnimator.ofFloat(voiceDot193,"alpha",1f,.35f);voicePulse193.setDuration(620);voicePulse193.setRepeatMode(android.animation.ValueAnimator.REVERSE);voicePulse193.setRepeatCount(android.animation.ValueAnimator.INFINITE);voicePulse193.start();}
    }
    private void hideVoiceNotice193(){voiceNoticeSeq193++;if(voiceNotice193!=null)voiceNotice193.setVisibility(View.GONE);}
    private void clearVoiceUi193(){stopVoicePulse193();hideVoiceNotice193();voiceCompose193=null;voiceRecordPanel193=null;voiceDot193=null;voiceCancel193=null;voiceTimer193=null;voiceStatus412=null;voiceNotice193=null;if(liveWave420!=null)liveWave420.reset(false);liveWave420=null;voiceTouch193=0;}
    private int beginVoiceNotice193(){hideVoiceNotice193();if(voiceNotice193!=null){voiceNotice193.setText("Отправка голосового…");voiceNotice193.setTextColor(link456());voiceNotice193.setVisibility(View.VISIBLE);}return voiceNoticeSeq193;}
    private void endVoiceNotice193(int token,boolean success){if(token!=voiceNoticeSeq193||voiceNotice193==null)return;final TextView notice=voiceNotice193;notice.setText(success?"✓ Голосовое отправлено":"Не удалось отправить голосовое");notice.setTextColor(success?GREEN:VOICE_RED193);voiceHandler412.postDelayed(()->{if(token==voiceNoticeSeq193&&notice==voiceNotice193)hideVoiceNotice193();},success?1000:2400);}

    private String voicePlayingId412;
    private float voiceSpeed412=1f;
    private final android.os.Handler voiceHandler412=new android.os.Handler(android.os.Looper.getMainLooper());
    private final Map<String,VoiceRow412> voiceRows412=new HashMap<>();
    private boolean isVoice412(DocumentSnapshot d){return d!=null&&!Boolean.TRUE.equals(d.getBoolean("deleted"))&&d.getBlob("audio412")!=null;}
    private String voiceTime412(long ms){long sec=Math.max(0,ms/1000);return String.format(Locale.ROOT,"%d:%02d",sec/60,sec%60);}
    private int voiceBlue492(){return darkMode?0xff397fd0:0xff0878ed;}
    private MagicChatGlyph492 voiceGlyph492(String name){MagicChatGlyph492 g=new MagicChatGlyph492(this,name,WHITE,21);g.setBackground(shape(voiceBlue492(),22));feedback47(g);return g;}
    private void updateVoiceButton412(){if(voiceButton412==null||chatInput411==null)return;boolean recording=voiceStarted193;boolean typing=chatInput411.length()>0;voiceButton412.setBackground(shape(recording?VOICE_RED193:voiceBlue492(),24));((MagicChatGlyph492)voiceButton412).glyph(recording?(voiceLocked412?"send":"mic"):typing?"send":"mic");voiceButton412.setContentDescription(recording?(voiceLocked412?"Отправить запись":"Идёт запись голосового сообщения"):typing?"Отправить сообщение":"Удерживайте для записи голосового сообщения");}
    private View voiceComposer412(String room){
        final Runnable sendOptions4215=()->{if(voiceTouch193!=2||!chatOpen411()||!room.equals(chatRoom411)||chatInput411==null||chatInput411.length()==0)return;voiceTouch193=0;final String account=uid48;studioHaptics4231.pulse(voiceButton412,StudioHaptics4231.ACTION);chatActionMenu415(new ArrayList<>(Arrays.asList("Отправить сейчас","Отправить без звука")),i->{if(activeRoom413(account,room))sendChat4215(room,i==1);});};
        
        voiceButton412=new MagicChatGlyph492(this,"mic",WHITE,24);voiceButton412.setBackground(shape(voiceBlue492(),24));voiceButton412.setFocusable(true);voiceButton412.setHapticFeedbackEnabled(true);updateVoiceButton412();
        chatInput411.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){updateVoiceButton412();}public void afterTextChanged(Editable e){}});
        voiceButton412.setOnLongClickListener(v->{if(chatInput411!=null&&chatInput411.length()>0&&!voiceStarted193){voiceTouch193=2;sendOptions4215.run();return true;}return false;});
        voiceButton412.setOnTouchListener((v,e)->{switch(e.getActionMasked()){
            case MotionEvent.ACTION_DOWN:
                voiceX412=e.getRawX();voiceY412=e.getRawY();v.getParent().requestDisallowInterceptTouchEvent(true);
                if(roomClearing413){voiceTouch193=0;return true;}
                if(voiceStarted193&&voiceLocked412){voiceTouch193=3;return true;}
                if(chatInput411.length()>0){voiceTouch193=2;v.postDelayed(sendOptions4215,android.view.ViewConfiguration.getLongPressTimeout());return true;}
                voiceTouch193=1;hideEmoji189();startVoice412();return true;
            case MotionEvent.ACTION_MOVE:
                if(voiceTouch193==1&&voiceStarted193&&!voiceLocked412){
                    int action=MagicVoiceGesture.action(e.getRawX()-voiceX412,e.getRawY()-voiceY412,dp(65));
                    if(action==MagicVoiceGesture.CANCEL){voiceTouch193=0;voiceHaptic193(2);finishVoice412(false);}
                    else if(action==MagicVoiceGesture.LOCK){voiceLocked412=true;if(voiceStop420!=null)voiceStop420.setVisibility(View.VISIBLE);voiceHaptic193(2);updateVoiceButton412();if(voiceStatus412!=null)voiceStatus412.setText("Запись закреплена · отправить →");}
                }else if((voiceTouch193==2||voiceTouch193==3)&&(Math.abs(e.getRawX()-voiceX412)>dp(28)||Math.abs(e.getRawY()-voiceY412)>dp(28))){voiceTouch193=0;v.removeCallbacks(sendOptions4215);}
                return true;
            case MotionEvent.ACTION_UP:
                v.removeCallbacks(sendOptions4215);v.getParent().requestDisallowInterceptTouchEvent(false);int touch=voiceTouch193;voiceTouch193=0;
                if(voiceStarted193&&((touch==1&&!voiceLocked412)||(touch==3&&voiceLocked412)))finishVoice412(true);
                else if(touch==2&&!voiceStarted193&&chatInput411.length()>0){studioHaptics4231.pulse(v,StudioHaptics4231.TAP);sendChat411(room);}
                return true;
            case MotionEvent.ACTION_CANCEL:
                v.removeCallbacks(sendOptions4215);v.getParent().requestDisallowInterceptTouchEvent(false);voiceTouch193=0;if(!voiceLocked412)finishVoice412(false);return true;
        }return true;});
        return voiceButton412;
    }
    private void startVoice412(){
        if(!chatOpen411()||chatRoom411.isEmpty()||voiceRecorder412!=null||roomClearing413)return;
        if(checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=android.content.pm.PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO},7412);toast("Разрешите микрофон и удерживайте кнопку снова");return;}
        stopVoicePlayer412();voiceStarted193=false;captureSamples420.clear();capturePeak421=captureTicks421=0;if(liveWave420!=null)liveWave420.reset(motionEnabled47());if(voiceStop420!=null)voiceStop420.setVisibility(View.GONE);
        try{voiceFile412=File.createTempFile("mp_voice_",".m4a",getCacheDir());android.media.MediaRecorder r=new android.media.MediaRecorder();voiceRecorder412=r;r.setAudioSource(android.media.MediaRecorder.AudioSource.MIC);r.setOutputFormat(android.media.MediaRecorder.OutputFormat.MPEG_4);r.setAudioEncoder(android.media.MediaRecorder.AudioEncoder.AAC);r.setAudioChannels(1);r.setAudioSamplingRate(16000);r.setAudioEncodingBitRate(24000);r.setOutputFile(voiceFile412.getAbsolutePath());r.setMaxDuration(180000);r.setMaxFileSize(700000);r.setOnInfoListener((a,what,extra)->{if(a==voiceRecorder412&&(what==800||what==801)){previewRequested420=true;finishVoice412(true);}});r.setOnErrorListener((a,what,extra)->{if(a==voiceRecorder412){finishVoice412(false);toast("Запись прервана");}});r.prepare();r.start();voiceStart412=android.os.SystemClock.elapsedRealtime();voiceStarted193=true;voiceLocked412=false;publishStatus420("recording");chatInput411.setEnabled(false);hideVoiceNotice193();updateVoiceButton412();showVoiceRecording193(true);updateVoiceTimer412();voiceHaptic193(0);
        }catch(Exception e){if(voiceRecorder412!=null)finishVoice412(false);else if(voiceFile412!=null){voiceFile412.delete();voiceFile412=null;}toast("Не удалось начать запись");}
    }
    private final Runnable voiceTick412=()->updateVoiceTimer412();
    private void updateVoiceTimer412(){voiceHandler412.removeCallbacks(voiceTick412);if(!voiceStarted193||voiceRecorder412==null)return;long elapsed=android.os.SystemClock.elapsedRealtime()-voiceStart412;if(elapsed>=180000){previewRequested420=true;finishVoice412(true);return;}if(voiceTimer193!=null){String time=voiceTime412(elapsed);if(!time.contentEquals(voiceTimer193.getText()))voiceTimer193.setText(time);}try{int amplitude=voiceRecorder412.getMaxAmplitude();if(liveWave420!=null)liveWave420.append(amplitude);capturePeak421=Math.max(capturePeak421,amplitude);if(++captureTicks421>=2){if(captureSamples420.size()<1000)captureSamples420.add(capturePeak421);capturePeak421=captureTicks421=0;}}catch(Exception ignored){}if(voiceStatus412!=null){String status=voiceLocked412?"Запись закреплена · отправить →":"← Отмена · ↑ Фиксация";if(!status.contentEquals(voiceStatus412.getText()))voiceStatus412.setText(status);}voiceHandler412.postDelayed(voiceTick412,100);}
    private void finishVoice412(boolean send){
        android.media.MediaRecorder r=voiceRecorder412;if(r==null)return;voiceRecorder412=null;publishStatus420("");boolean started=voiceStarted193;voiceStarted193=false;voiceTouch193=0;voiceHandler412.removeCallbacks(voiceTick412);if(started){try{capturePeak421=Math.max(capturePeak421,r.getMaxAmplitude());if(captureSamples420.size()<1000)captureSamples420.add(capturePeak421);}catch(Exception ignored){}}capturePeak421=captureTicks421=0;if(liveWave420!=null)liveWave420.reset(false);long duration=started?android.os.SystemClock.elapsedRealtime()-voiceStart412:0;boolean ok=started;
        if(started)try{r.stop();}catch(Exception e){ok=false;}try{r.release();}catch(Exception ignored){}File f=voiceFile412;voiceFile412=null;voiceLocked412=false;
        if(chatInput411!=null){chatInput411.setEnabled(!roomClearing413);chatInput411.setHint("Сообщение…");}updateVoiceButton412();showVoiceRecording193(false);
        try{if(send&&ok&&duration>=600&&f!=null&&f.length()>0&&f.length()<=700000&&chatOpen411()&&!roomClearing413&&chatNames411.containsKey(chatRoom411)){byte[] bytes=java.nio.file.Files.readAllBytes(f.toPath());Blob waveform=waveBlob420();if(previewRequested420){previewVoice420(bytes,Math.min(duration,180000),chatReply414,waveform);}else{sendVoice412(chatRoom411,Blob.fromBytes(bytes),Math.min(duration,180000),chatReply414,true,waveform);chatReply414(null);}}else if(send)toast("Запись слишком короткая или превышает лимит");}catch(Exception e){toast("Не удалось сохранить запись");}finally{previewRequested420=false;if(f!=null)f.delete();}
    }
    private void sendVoice412(String room,Blob audio,long duration,DocumentSnapshot quoted){sendVoice412(room,audio,duration,quoted,false);}
    private void sendVoice412(String room,Blob audio,long duration,DocumentSnapshot quoted,boolean feedback){sendVoice412(room,audio,duration,quoted,feedback,null);}
    private void sendVoice412(String room,Blob audio,long duration,DocumentSnapshot quoted,boolean feedback,Blob waveform){
        if(!chatOpen411()||!chatNames411.containsKey(room)||audio==null||roomClearing413)return;final String account=uid48;DocumentReference ref=chatRef411(room),msg=ref.collection("messages").document();Map<String,Object> data=new HashMap<>();data.put("sender",account);data.put("name",cloudOwner48?"Владелец":chatOwnName411);data.put("text","Голосовое сообщение");data.put("at",FieldValue.serverTimestamp());if(quoted!=null){String q=quoted.getString("text");if(q!=null&&!q.isEmpty()){data.put("replyId",quoted.getId());data.put("replyText",q.substring(0,Math.min(180,q.length())));}}Map<String,Object> summary=new HashMap<>(data);summary.put("messageId",msg.getId());data.put("audio412",audio);data.put("duration412",duration);if(waveform!=null)data.put("voiceWave420",waveform);
        final int notice=feedback?beginVoiceNotice193():-1;if(feedback){voiceHaptic193(1);if(voiceButton412!=null&&motionEnabled47()){voiceButton412.animate().cancel();voiceButton412.setScaleX(.88f);voiceButton412.setScaleY(.88f);voiceButton412.animate().scaleX(1f).scaleY(1f).setDuration(160).start();}}
        commitChat413(room,account,msg,data,summary,null).addOnSuccessListener(v->{if(feedback&&activeRoom413(account,room))endVoiceNotice193(notice,true);ChatPushService413.dispatch(this,account,room,msg.getId());}).addOnFailureListener(e->{if(account.equals(uid48)){if(feedback&&activeRoom413(account,room))endVoiceNotice193(notice,false);toast("Не удалось отправить голосовое сообщение");}});
    }
    private void forwardVoice412(DocumentSnapshot d){ArrayList<String> rooms=new ArrayList<>(chatNames411.keySet());String[] names=new String[rooms.size()];for(int i=0;i<names.length;i++)names[i]=chatNames411.get(rooms.get(i));final String account=uid48;dialog4().setTitle("Переслать голосовое").setItems(names,(x,i)->{if(chatOpen411()&&account.equals(uid48)){Long len=d.getLong("duration412");if(len!=null){sendVoice412(rooms.get(i),d.getBlob("audio412"),len,null,false,d.getBlob("voiceWave420"));openChatRoom411(rooms.get(i));}}}).show();}
    // Magic Voice Intelligence: local, room-scoped transcripts; no Firestore writes.
    private MagicVoiceText491.Job sttJob491;
    private String sttKey491="",sttStage491="";
    private final Set<String> sttExpanded491=new HashSet<>();
    private final Map<String,TextView> sttStages491=new HashMap<>();
    private SharedPreferences sttPrefs491(){return getSharedPreferences("voice491_"+sha48(uid48),MODE_PRIVATE);}
    private String sttPrefix491(){return sha48(chatRoom411)+"_";}
    private String sttKey491(DocumentSnapshot d){return sttPrefix491()+sha48(d.getId());}
    private String sttText491(DocumentSnapshot d){return chatValid411()&&isVoice412(d)?sttPrefs491().getString(sttKey491(d),""):"";}
    private boolean sttMatches491(DocumentSnapshot d){return !chatFilter414.isEmpty()&&!Boolean.TRUE.equals(d.getBoolean("deleted"))&&(MagicChatHistory.matches(d.getString("text"),chatFilter414)||MagicChatHistory.matches(sttText491(d),chatFilter414));}
    private void sttCancel491(){if(sttJob491!=null)sttJob491.stop();sttJob491=null;sttKey491="";sttStage491="";}
    private void sttClear491(){sttCancel491();sttExpanded491.clear();if(!uid48.isEmpty())sttPrefs491().edit().clear().commit();}
    private void sttRemove491(DocumentSnapshot d){String key=sttKey491(d);if(key.equals(sttKey491))sttCancel491();sttExpanded491.remove(key);SharedPreferences p=sttPrefs491();if(p.contains(key))p.edit().remove(key).apply();}
    private void sttReset491(){sttCancel491();sttExpanded491.clear();SharedPreferences p=sttPrefs491();SharedPreferences.Editor ed=p.edit();for(String k:p.getAll().keySet())if(k.startsWith(sttPrefix491()))ed.remove(k);ed.apply();}
    private DocumentSnapshot sttLive491(String id){if(chatSnapshot411==null)return null;for(DocumentSnapshot d:chatSnapshot411.getDocuments())if(id.equals(d.getId())&&isVoice412(d))return d;return null;}
    private void sttSave491(String key,String value){SharedPreferences p=sttPrefs491();SharedPreferences.Editor e=p.edit();Map<String,?> all=p.getAll();if(all.size()>=250&&!all.containsKey(key)){for(String k:all.keySet()){e.remove(k);break;}}e.putString(key,value).apply();}
    private void sttToggle491(DocumentSnapshot d){
        if(!chatOpen411()||roomClearing413||sttLive491(d.getId())==null)return;
        String key=sttKey491(d);if(key.equals(sttKey491)&&sttJob491!=null){sttCancel491();drawChatMessages411(false);return;}
        if(!sttText491(d).isEmpty()){if(!sttExpanded491.add(key))sttExpanded491.remove(key);drawChatMessages411(false);return;}
        if(sttJob491!=null){toast("Дождитесь завершения другой расшифровки");return;}
        if(!android.os.Process.is64Bit()){toast("Whisper требует 64-битное устройство");return;}
        int mode=MagicVoiceText491.mode(this);String account=uid48,room=chatRoom411,id=d.getId();
        if(!MagicVoiceText491.present(this,mode))dialog4().setTitle("Загрузить модель распознавания?").setMessage((mode==0?"Tiny · около 75 МиБ":"Base · около 141 МиБ")+"\nЗагрузка через интернет один раз. Голосовые сообщения не отправляются на сервер распознавания.").setNegativeButton("Отмена",null).setPositiveButton("Загрузить",(a,b)->sttStart491(account,room,id,mode,true)).show();
        else sttStart491(account,room,id,mode,false);
    }
    private void sttStart491(String account,String room,String id,int mode,boolean download){
        if(!activeRoom413(account,room)||roomClearing413||sttJob491!=null)return;DocumentSnapshot d=sttLive491(id);if(d==null)return;
        MagicVoiceText491.Job job=new MagicVoiceText491.Job();String key=sttKey491(d);sttJob491=job;sttKey491=key;sttStage491="Подготовка…";sttExpanded491.add(key);byte[] audio=d.getBlob("audio412").toBytes();Context app=getApplicationContext();drawChatMessages411(false);
        MagicVoiceText491.EXEC.execute(()->{String value=null,error=null;try{value=MagicVoiceText491.transcribe(app,audio,mode,job,status->runOnUiThread(()->{if(sttJob491==job&&activeRoom413(account,room)){sttStage491=status;TextView stage=sttStages491.get(key);if(stage!=null)stage.setText(status);}}),download);}catch(Exception|LinkageError|OutOfMemoryError e){error=e instanceof OutOfMemoryError?"Недостаточно оперативной памяти. Попробуйте Tiny.":e instanceof LinkageError?"Движок недоступен":e.getMessage();if(error==null||error.isEmpty())error="Не удалось распознать голосовое";}finally{Arrays.fill(audio,(byte)0);}
            final String result=value,why=error;runOnUiThread(()->{if(sttJob491!=job)return;sttJob491=null;sttKey491="";sttStage491="";if(!activeRoom413(account,room)||roomClearing413||job.cancel.get()||sttLive491(id)==null)return;if(result!=null){sttSave491(key,result);sttExpanded491.add(key);}else{sttExpanded491.remove(key);toast(why==null?"Не удалось распознать голосовое":why);}drawChatMessages411(false);});});
    }
    private void sttPanel491(LinearLayout parent,DocumentSnapshot d){
        String key=sttKey491(d),value=sttText491(d);boolean running=key.equals(sttKey491)&&sttJob491!=null;
        if(running){TextView stage=muted(sttStage491,12);stage.setPadding(0,dp(4),0,0);parent.addView(stage);sttStages491.put(key,stage);ProgressBar progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);progress.setIndeterminate(true);parent.addView(progress,new LinearLayout.LayoutParams(-1,dp(4)));return;}
        if(value.isEmpty()||!sttExpanded491.contains(key)&&!(searching415&&MagicChatHistory.matches(value,chatFilter414)))return;
        TextView label=muted("Расшифровка · возможны ошибки",10);label.setPadding(0,dp(4),0,dp(3));parent.addView(label);
        TextView body=text(value,14,false);body.setTextIsSelectable(true);parent.addView(body,new LinearLayout.LayoutParams(-1,-2));
        TextView copy=muted("Копировать текст",12);copy.setTextColor(link456());copy.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);copy.setMinHeight(dp(32));parent.addView(copy);copy.setOnClickListener(v->{if(chatOpen411()&&sttLive491(d.getId())!=null)copyValue499(value);});
    }
    private void sttSettings491(){
        LinearLayout c=card(content);c.addView(text("Magic Voice Intelligence",19,true));c.addView(muted("Локальное распознавание на устройстве · русский язык. Обработка бесплатная, после загрузки модели интернет не требуется.",13));
        if(!android.os.Process.is64Bit())c.addView(muted("Распознавание доступно только на 64-битных устройствах. Остальные функции работают как прежде.",13));
        for(int i=0;i<2;i++){final int mode=i;line454(c);TextView row=text((MagicVoiceText491.mode(this)==i?"✓  ":"○  ")+(i==0?"Быстрый — Tiny":"Точный — Base"),16,true);row.setTextColor(link456());row.setMinHeight(dp(42));row.setGravity(Gravity.CENTER_VERTICAL);c.addView(row);c.addView(muted((i==0?"74,1 МиБ":"141,1 МиБ")+" · "+(MagicVoiceText491.present(this,i)?"Загружена":"Загружается при первом использовании"),12));row.setOnClickListener(v->{MagicVoiceText491.mode(this,mode);render();});}
        LinearLayout data=card(content);data.addView(text("Локальные данные",16,true));data.addView(muted("Расшифровок: "+sttPrefs491().getAll().size()+" · хранятся только на этом телефоне",13));data.addView(secondary("Очистить кэш расшифровок",()->dialog4().setTitle("Очистить расшифровки?").setMessage("Голосовые сообщения и модели останутся.").setNegativeButton("Отмена",null).setPositiveButton("Очистить",(a,b)->{sttClear491();render();}).show()));
        data.addView(secondary("Удалить загруженные модели",()->dialog4().setTitle("Удалить модели?").setMessage("При следующей расшифровке потребуется новая загрузка.").setNegativeButton("Отмена",null).setPositiveButton("Удалить",(a,b)->{sttCancel491();Context app=getApplicationContext();MagicVoiceText491.EXEC.execute(()->{for(int i=0;i<2;i++)MagicVoiceText491.model(app,i).delete();runOnUiThread(()->{if(!isDestroyed()&&cloudAllowed48&&settings39.equals("Распознавание речи"))render();});});}).show()));
    }
    private class VoiceRow412 {MagicChatGlyph492 play;TextView time,speed;SeekBar seek;long duration;}
    private View voiceRow412(DocumentSnapshot d){return voiceRow412(d,false);}
    private View voiceRow412(DocumentSnapshot d,boolean media){VoiceRow412 r=new VoiceRow412();Long len=d.getLong("duration412");r.duration=len==null?0:len;LinearLayout line=horizontal();line.setLayoutParams(new LinearLayout.LayoutParams(media?-1:richChatWidth4142(),-2));line.setGravity(Gravity.CENTER_VERTICAL);r.play=voiceGlyph492("play");r.play.setContentDescription("Воспроизвести голосовое");line.addView(r.play,new LinearLayout.LayoutParams(dp(38),dp(38)));LinearLayout middle=vertical();middle.setPadding(dp(7),0,dp(3),0);MagicWave420 wave=new MagicWave420(this,darkMode?0xff8ec5ff:voiceBlue492(),darkMode?0xff7294b5:0xff789bc2);r.seek=wave;loadWave420(d,wave);r.seek.setMax(1000);r.seek.setProgressTintList(android.content.res.ColorStateList.valueOf(link456()));r.seek.setThumbTintList(android.content.res.ColorStateList.valueOf(link456()));middle.addView(r.seek,new LinearLayout.LayoutParams(-1,dp(28)));LinearLayout info=horizontal();info.setGravity(Gravity.CENTER_VERTICAL);r.time=muted(voiceTime412(r.duration),10);r.time.setSingleLine(true);info.addView(r.time,new LinearLayout.LayoutParams(0,-2,1));r.speed=text("1×",11,true);r.speed.setTextColor(link456());r.speed.setGravity(Gravity.CENTER);r.speed.setContentDescription("Скорость воспроизведения");info.addView(r.speed,new LinearLayout.LayoutParams(dp(35),dp(24)));middle.addView(info);line.addView(middle,new LinearLayout.LayoutParams(0,-2,1));r.play.setOnClickListener(v->{if(!media){playVoice412(d);return;}SharedMedia422 screen=sharedMedia422;if(screen==null)return;int g=screen.generation;if(chatRoom411.equals(voiceRoom4212)&&d.getId().equals(voicePlayingId412)){playVoice412(d);return;}d.getReference().get(Source.SERVER).addOnSuccessListener(live->{if(screen.valid(g)&&isVoice412(live))playVoice412(live);}).addOnFailureListener(e->toast("Не удалось загрузить запись"));});r.speed.setOnClickListener(v->{if(chatRoom411.equals(voiceRoom4212)&&d.getId().equals(voicePlayingId412)&&voicePlayer412!=null){voiceSpeed412=voiceSpeed412==1f?1.5f:voiceSpeed412==1.5f?2f:1f;try{if(voicePlayer412.isPlaying())voicePlayer412.setPlaybackParams(voicePlayer412.getPlaybackParams().setSpeed(voiceSpeed412));}catch(Exception ignored){}updateVoicePlayer412();}});r.seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}public void onProgressChanged(SeekBar s,int progress,boolean user){if(user&&chatRoom411.equals(voiceRoom4212)&&d.getId().equals(voicePlayingId412)&&voicePlayer412!=null)try{voicePlayer412.seekTo((int)(voicePlayer412.getDuration()*progress/1000L));}catch(Exception ignored){}}});if(!media)line.setOnLongClickListener(v->{chatMenu414(d);return true;});(media?mediaVoiceRows422:voiceRows412).put(d.getId(),r);refreshVoiceRow412(d.getId(),r);if(media)return line;String key=sttKey491(d);boolean busy=key.equals(sttKey491)&&sttJob491!=null;MagicChatGlyph492 trans=new MagicChatGlyph492(this,busy?"close":sttExpanded491.contains(key)&&!sttText491(d).isEmpty()?"up":"text",link456(),18);trans.setContentDescription(busy?"Отменить расшифровку":"Расшифровка голосового сообщения (Аа)");trans.setBackground(shape(darkMode?0xff313947:0xffdce7f6,8));line.addView(trans,new LinearLayout.LayoutParams(dp(32),dp(34)));feedback47(trans);trans.setOnClickListener(v->sttToggle491(d));LinearLayout wrap=vertical();wrap.setLayoutParams(new LinearLayout.LayoutParams(richChatWidth4142(),-2));wrap.addView(line);sttPanel491(wrap,d);return wrap;}
    private void playVoice412(DocumentSnapshot d){if(!chatOpen411()||!isVoice412(d))return;try{if(chatRoom411.equals(voiceRoom4212)&&d.getId().equals(voicePlayingId412)&&voicePlayer412!=null){if(voicePlayer412.isPlaying()){voicePlayer412.pause();releaseFocus4212();}else{if(!focusVoice4212())return;voicePlayer412.start();voicePlayer412.setPlaybackParams(voicePlayer412.getPlaybackParams().setSpeed(voiceSpeed412));}updateVoicePlayer412();return;}stopVoicePlayer412();voicePlayFile412=File.createTempFile("mp_play_",".m4a",getCacheDir());java.nio.file.Files.write(voicePlayFile412.toPath(),d.getBlob("audio412").toBytes());android.media.MediaPlayer player=new android.media.MediaPlayer();voicePlayer412=player;voicePlayingId412=d.getId();voiceRoom4212=chatRoom411;voiceAccount4212=uid48;voiceName4212=d.getString("name");if(voiceName4212==null||voiceName4212.isEmpty())voiceName4212=chatNames411.get(voiceRoom4212);if(!focusVoice4212()){stopVoicePlayer412();toast("Звук занят другим приложением");return;}player.setAudioAttributes(new android.media.AudioAttributes.Builder().setUsage(android.media.AudioAttributes.USAGE_MEDIA).setContentType(android.media.AudioAttributes.CONTENT_TYPE_SPEECH).build());player.setDataSource(voicePlayFile412.getAbsolutePath());player.setOnCompletionListener(x->{if(voicePlayer412==x)stopVoicePlayer412();});player.setOnErrorListener((x,a,b)->{if(voicePlayer412==x){stopVoicePlayer412();toast("Не удалось воспроизвести запись");}return true;});player.prepare();player.start();final android.media.MediaPlayer current=player;voiceWatch4212=d.getReference().addSnapshotListener((live,error)->{if(voicePlayer412==current&&(error!=null||live==null||!live.exists()||!isVoice412(live)))stopVoicePlayer412();});updateVoicePlayer412();}catch(Exception e){stopVoicePlayer412();toast("Не удалось воспроизвести запись");}}
    // 4.21.2: one activity-scoped voice player; never start another message automatically.
    private String voiceRoom4212="",voiceAccount4212="",voiceName4212="";
    private ListenerRegistration voiceWatch4212;
    private android.media.AudioFocusRequest voiceFocus4212;
    private LinearLayout mini4212;
    private TextView miniPlay4212,miniTime4212,miniSpeed4212;
    private SeekBar miniSeek4212;
    private boolean miniSeeking4212;
    private boolean focusVoice4212(){
        if(voiceFocus4212!=null)return true;
        android.media.AudioManager manager=(android.media.AudioManager)getSystemService(AUDIO_SERVICE);
        if(manager==null)return false;
        android.media.AudioFocusRequest request=new android.media.AudioFocusRequest.Builder(android.media.AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
            .setAudioAttributes(new android.media.AudioAttributes.Builder().setUsage(android.media.AudioAttributes.USAGE_MEDIA).setContentType(android.media.AudioAttributes.CONTENT_TYPE_SPEECH).build())
            .setOnAudioFocusChangeListener(change->{if(change<0&&voiceFocus4212!=null)stopVoicePlayer412();},voiceHandler412).build();
        if(manager.requestAudioFocus(request)!=android.media.AudioManager.AUDIOFOCUS_REQUEST_GRANTED)return false;
        voiceFocus4212=request;return true;
    }
    private void releaseFocus4212(){
        android.media.AudioFocusRequest request=voiceFocus4212;voiceFocus4212=null;
        if(request!=null){android.media.AudioManager manager=(android.media.AudioManager)getSystemService(AUDIO_SERVICE);if(manager!=null)manager.abandonAudioFocusRequest(request);}
    }
    private void removeMini4212(){
        if(mini4212!=null&&mini4212.getParent() instanceof ViewGroup)((ViewGroup)mini4212.getParent()).removeView(mini4212);
        mini4212=null;miniPlay4212=null;miniTime4212=null;miniSpeed4212=null;miniSeek4212=null;miniSeeking4212=false;
    }
    private void openMiniSource4212(){
        if(voicePlayer412==null||!chatValid411())return;
        String room=voiceRoom4212,id=voicePlayingId412;
        if(sharedMedia422!=null)sharedMedia422.dialog.dismiss();
        openMessenger411();if(!chatOpen411()||!chatNames411.containsKey(room))return;
        if(!room.equals(chatRoom411))openChatRoom411(room);
        jumpMessage188(id);
    }
    private LinearLayout miniHost4212(){
        if(sharedMedia422!=null)return null;
        ViewGroup frame=chatOpen411()?messenger411.findViewById(android.R.id.content):findViewById(android.R.id.content);
        if(frame==null||frame.getChildCount()==0||!(frame.getChildAt(0) instanceof LinearLayout))return null;
        // Original voice row is the controller when it is present on the current page.
        if(chatOpen411()&&voiceRoom4212.equals(chatRoom411)&&voiceRows412.containsKey(voicePlayingId412))return null;
        LinearLayout host=(LinearLayout)frame.getChildAt(0);
        if(host.getOrientation()!=LinearLayout.VERTICAL||host.getChildCount()==0)return null;
        // Keep the navigation's indexed root children intact.
        if(chatOpen411()&&chatRoom411.isEmpty()&&host.getChildCount()>1&&host.getChildAt(1) instanceof LinearLayout){LinearLayout head=(LinearLayout)host.getChildAt(1);if(head.getOrientation()==LinearLayout.VERTICAL)return head;}
        if(!chatOpen411()&&host==root&&host.getChildAt(0) instanceof LinearLayout){LinearLayout header=(LinearLayout)host.getChildAt(0);if(header.getOrientation()==LinearLayout.VERTICAL)return header;}
        return host;
    }
    private void syncMini4212(){
        if(voicePlayer412==null){removeMini4212();return;}
        if(dragging471||settling471||preparing473)return;
        LinearLayout host=miniHost4212();
        if(host==null){removeMini4212();return;}
        if(mini4212==null||mini4212.getParent()!=host){
            removeMini4212();mini4212=vertical();mini4212.setBackground(shape(surface,16));mini4212.setPadding(dp(8),dp(3),dp(8),dp(3));
            LinearLayout line=horizontal();line.setGravity(Gravity.CENTER_VERTICAL);mini4212.addView(line,new LinearLayout.LayoutParams(-1,-2));
            miniPlay4212=voiceGlyph492("pause");miniPlay4212.setContentDescription("Пауза или продолжение");line.addView(miniPlay4212,new LinearLayout.LayoutParams(dp(38),dp(38)));
            miniPlay4212.setOnClickListener(v->{try{if(voicePlayer412==null)return;if(voicePlayer412.isPlaying()){voicePlayer412.pause();releaseFocus4212();}else if(focusVoice4212()){voicePlayer412.start();voicePlayer412.setPlaybackParams(voicePlayer412.getPlaybackParams().setSpeed(voiceSpeed412));}updateVoicePlayer412();}catch(Exception ignored){stopVoicePlayer412();}});
            LinearLayout labels=vertical();labels.setPadding(dp(8),0,dp(4),0);TextView name=text(voiceName4212==null?"Голосовое сообщение":voiceName4212,13,true);name.setSingleLine(true);name.setEllipsize(android.text.TextUtils.TruncateAt.END);labels.addView(name);miniTime4212=muted("Голосовое сообщение",11);labels.addView(miniTime4212);line.addView(labels,new LinearLayout.LayoutParams(0,-2,1));labels.setOnClickListener(v->openMiniSource4212());labels.setContentDescription("Перейти к голосовому сообщению");
            miniSpeed4212=text("1×",12,true);miniSpeed4212.setGravity(Gravity.CENTER);miniSpeed4212.setTextColor(link456());line.addView(miniSpeed4212,new LinearLayout.LayoutParams(dp(42),dp(40)));miniSpeed4212.setOnClickListener(v->{if(voicePlayer412==null)return;voiceSpeed412=voiceSpeed412==1f?1.5f:voiceSpeed412==1.5f?2f:1f;try{if(voicePlayer412.isPlaying())voicePlayer412.setPlaybackParams(voicePlayer412.getPlaybackParams().setSpeed(voiceSpeed412));}catch(Exception ignored){}updateVoicePlayer412();});
            TextView close=text("×",24,true);close.setGravity(Gravity.CENTER);close.setContentDescription("Закрыть аудиоплеер");line.addView(close,new LinearLayout.LayoutParams(dp(40),dp(44)));close.setOnClickListener(v->stopVoicePlayer412());
            miniSeek4212=new SeekBar(this);miniSeek4212.setMax(1000);miniSeek4212.setContentDescription("Позиция воспроизведения");miniSeek4212.setProgressTintList(android.content.res.ColorStateList.valueOf(link456()));miniSeek4212.setThumbTintList(android.content.res.ColorStateList.valueOf(link456()));mini4212.addView(miniSeek4212,new LinearLayout.LayoutParams(-1,dp(22)));
            miniSeek4212.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onStartTrackingTouch(SeekBar b){miniSeeking4212=true;}public void onStopTrackingTouch(SeekBar b){miniSeeking4212=false;}public void onProgressChanged(SeekBar b,int progress,boolean user){if(user&&voicePlayer412!=null)try{voicePlayer412.seekTo((int)(voicePlayer412.getDuration()*progress/1000L));}catch(Exception ignored){}}});
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(dp(8),dp(2),dp(8),dp(2));ViewGroup frame=chatOpen411()?messenger411.findViewById(android.R.id.content):findViewById(android.R.id.content);
            boolean topLevel=frame!=null&&frame.getChildCount()>0&&frame.getChildAt(0)==host;
            host.addView(mini4212,topLevel?1:host.getChildCount(),lp);
        }
        try{((MagicChatGlyph492)miniPlay4212).glyph(voicePlayer412.isPlaying()?"pause":"play");miniSpeed4212.setText(voiceSpeed412==1f?"1×":voiceSpeed412==1.5f?"1,5×":"2×");miniTime4212.setText(voiceTime412(voicePlayer412.getCurrentPosition())+" / "+voiceTime412(voicePlayer412.getDuration()));if(!miniSeeking4212)miniSeek4212.setProgress((int)(1000L*voicePlayer412.getCurrentPosition()/Math.max(1,voicePlayer412.getDuration())));}catch(Exception ignored){}
    }
    private final Runnable voicePlayTick412=()->updateVoicePlayer412();
    private void refreshVoiceRow412(String id,VoiceRow412 r){boolean active=chatRoom411.equals(voiceRoom4212)&&id.equals(voicePlayingId412)&&voicePlayer412!=null;try{boolean playing=active&&voicePlayer412.isPlaying();r.play.glyph(playing?"pause":"play");r.play.setContentDescription(playing?"Пауза":"Воспроизвести голосовое");String speed=active?(voiceSpeed412==1f?"1×":voiceSpeed412==1.5f?"1,5×":"2×"):"1×";if(!speed.contentEquals(r.speed.getText()))r.speed.setText(speed);if(r.seek.isEnabled()!=active)r.seek.setEnabled(active);int position=active?voicePlayer412.getCurrentPosition():0;int progress=active?(int)(1000L*position/Math.max(1,voicePlayer412.getDuration())):0;if(r.seek.getProgress()!=progress)r.seek.setProgress(progress);String time=active?voiceTime412(position)+" / "+voiceTime412(r.duration):voiceTime412(r.duration);if(!time.contentEquals(r.time.getText()))r.time.setText(time);}catch(Exception ignored){}}
    private void updateVoicePlayer412(){voiceHandler412.removeCallbacks(voicePlayTick412);if(voicePlayer412!=null&&(!chatValid411()||!voiceAccount4212.equals(uid48)||!chatNames411.containsKey(voiceRoom4212))){stopVoicePlayer412();return;}syncMini4212();if(voicePlayer412!=null){if(chatRoom411.equals(voiceRoom4212)){VoiceRow412 row=voiceRows412.get(voicePlayingId412),media=mediaVoiceRows422.get(voicePlayingId412);if(row!=null)refreshVoiceRow412(voicePlayingId412,row);if(media!=null)refreshVoiceRow412(voicePlayingId412,media);}voiceHandler412.postDelayed(voicePlayTick412,100);}}
    private void stopVoicePlayer412(){voiceHandler412.removeCallbacks(voicePlayTick412);if(voiceWatch4212!=null){voiceWatch4212.remove();voiceWatch4212=null;}releaseFocus4212();removeMini4212();voiceRoom4212="";voiceAccount4212="";voiceName4212="";if(voicePlayer412!=null){try{voicePlayer412.release();}catch(Exception ignored){}voicePlayer412=null;}voicePlayingId412=null;voiceSpeed412=1f;if(voicePlayFile412!=null){voicePlayFile412.delete();voicePlayFile412=null;}for(Map.Entry<String,VoiceRow412> e:voiceRows412.entrySet())refreshVoiceRow412(e.getKey(),e.getValue());for(Map.Entry<String,VoiceRow412> e:mediaVoiceRows422.entrySet())refreshVoiceRow412(e.getKey(),e.getValue());}

    private class NoticeIcon4973 extends View {
        final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
        final int kind,color; int count;
        NoticeIcon4973(int kind,int color){super(MainActivity.this);this.kind=kind;this.color=color;}
        void count(int n){if(count==n&&getContentDescription()!=null)return;count=n;setContentDescription("Сообщения. Непрочитанных чатов: "+n);invalidate();}
        @Override protected void onDraw(Canvas c){super.onDraw(c);c.save();float unit=Math.min(getWidth(),getHeight())/48f;c.translate((getWidth()-48*unit)/2,(getHeight()-48*unit)/2);c.scale(unit,unit);pen.setColor(color);pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(2.4f);pen.setStrokeCap(Paint.Cap.ROUND);pen.setStrokeJoin(Paint.Join.ROUND);
            if(kind==1){c.drawRoundRect(13,13,35,37,3,3,pen);c.drawRoundRect(19,9,29,16,2,2,pen);c.drawLine(19,23,29,23,pen);c.drawLine(19,29,29,29,pen);}
            else if(kind==2){c.drawArc(12,12,36,36,-145,145,false,pen);c.drawArc(12,12,36,36,35,145,false,pen);c.drawLine(36,24,36,17,pen);c.drawLine(36,24,29,24,pen);c.drawLine(12,24,12,31,pen);c.drawLine(12,24,19,24,pen);}
            else if(kind==3){c.drawCircle(24,24,13,pen);c.drawLine(17,24,22,29,pen);c.drawLine(22,29,31,19,pen);}
            else if(kind==7){c.drawCircle(21,21,9,pen);c.drawLine(28,28,36,36,pen);}
            else if(kind==8){c.drawLine(14,28,24,18,pen);c.drawLine(24,18,34,28,pen);}
            else if(kind==9){c.drawLine(14,20,24,30,pen);c.drawLine(24,30,34,20,pen);}
            else if(kind==5){
                Path rear=new Path();rear.moveTo(25,19);rear.cubicTo(45,13,48,36,33,37);rear.lineTo(40,42);rear.lineTo(29,38);rear.cubicTo(22,38,17,33,17,29);pen.setColor(darkMode?0xff80baff:0xff359bf4);c.drawPath(rear,pen);
                Path front=new Path();front.moveTo(12,9);front.cubicTo(3,9,2,20,7,26);front.lineTo(5,34);front.lineTo(15,29);front.lineTo(25,29);front.cubicTo(39,29,39,9,25,9);front.close();pen.setStyle(Paint.Style.FILL);pen.setColor(studioFilled423?color:BG);c.drawPath(front,pen);pen.setStyle(Paint.Style.STROKE);pen.setColor(color);c.drawPath(front,pen);pen.setStyle(Paint.Style.FILL);if(studioFilled423)pen.setColor(surface);for(int i=0;i<3;i++)c.drawCircle(13+i*7,19,1.65f,pen);}
            else if(kind==6){c.drawCircle(18,20,5,pen);c.drawCircle(30,20,5,pen);c.drawCircle(24,16,5,pen);c.drawArc(10,23,26,37,180,180,false,pen);c.drawArc(22,23,38,37,180,180,false,pen);c.drawArc(14,19,34,39,180,180,false,pen);}
            else {c.drawLine(32,12,20,24,pen);c.drawLine(20,24,32,36,pen);c.drawLine(20,24,38,24,pen);}
            if(kind==5&&count>0){pen.setStyle(Paint.Style.FILL);pen.setColor(0xffe5484d);c.drawCircle(37,10,10,pen);pen.setColor(Color.WHITE);pen.setTextSize(count>99?8:11);pen.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));pen.setTextAlign(Paint.Align.CENTER);c.drawText(count>99?"99+":String.valueOf(count),37,10-(pen.ascent()+pen.descent())/2,pen);}
            c.restore();
        }
        @Override protected void onAttachedToWindow(){super.onAttachedToWindow();if(kind==5&&"mp_chat411".equals(getTag())&&cloudAllowed48){cloudHandler48.post(()->{if(isAttachedToWindow()){startChatSummaries411();count(chatUnread411());}});}}
    }
    private void openNotice4972(Intent intent){
        if(intent==null||!cloudAllowed48||!localReady48||editing||blocked36)return;
        String id=intent.getStringExtra(NotificationWorker.EXTRA);if(id==null)return;
        if(!uid48.equals(intent.getStringExtra(NotificationWorker.ACCOUNT))){intent.removeExtra(NotificationWorker.EXTRA);return;}
        int index=teamIndex494(id);if(index<0)return;
        JSONObject o=orders.optJSONObject(index);if(o==null||deleted401(o))return;
        intent.removeExtra(NotificationWorker.EXTRA);NotificationWorker.read(this,uid48,intent.getStringExtra("mp_notice_event"));openOrder451(index);
    }
    private Button noticeAction4973(String label,Runnable action){Button b=new Button(this);b.setAllCaps(false);b.setText(label);b.setTextSize(13);b.setTextColor(link456());b.setMinHeight(dp(44));b.setMinimumHeight(0);b.setMinWidth(0);b.setMinimumWidth(0);b.setPadding(dp(7),0,dp(7),0);b.setBackground(shape(darkMode?0xff293e60:0xffe6edf9,12));b.setElevation(0);b.setStateListAnimator(null);b.setOnClickListener(v->action.run());return b;}
    
    // 4.13.0: bounded attachments and owner-only physical chat cleanup.
    private static final int PART413=600000, DOC_MAX413=5*1024*1024, PHOTO_MAX413=500*1024;
    private static final String[] ATTACH_KEYS413={"fileKind413","fileName413","fileMime413","fileSize413","fileParts413","fileThumb413","fileCaption413","albumId4213","albumIndex4213","albumCount4213"};
    private static final String[] DOC_MIMES413={"application/pdf","application/msword","application/vnd.openxmlformats-officedocument.wordprocessingml.document","application/vnd.ms-excel","application/vnd.openxmlformats-officedocument.spreadsheetml.sheet","text/plain","text/csv","image/jpeg","image/png","image/webp"};
    private static final String[] DOC_EXT413={"pdf","doc","docx","xls","xlsx","txt","csv","jpg","png","webp"};
    private static final int PICK_PHOTOS413=7413,PICK_DOC413=7414,CAMERA413=7415,SAVE_FILE413=7416;
    private String pickRoom413="",pickAccount413="";
    private File cameraFile413,saveFile413;
    private String saveAccount413="";
    private ListenerRegistration resetWatch413;
    private boolean roomClearing413,cleaning413,storageScan413;
    private String seenEpoch413="";
    private TextView storageInfo413;
    private DocumentReference resetRef413(String room){return db48.collection("workChatReset413").document(room);}
    private DocumentReference guardRef413(){return db48.collection("system").document("chatStorage413");}
    private boolean activeRoom413(String account,String room){return chatOpen411()&&account.equals(uid48)&&room.equals(chatRoom411);}
    private boolean ownerAlive413(String account){return cloudAllowed48&&cloudOwner48&&!isDestroyed()&&account.equals(uid48);}
    private boolean isAttachment413(DocumentSnapshot d){return d!=null&&!Boolean.TRUE.equals(d.getBoolean("deleted"))&&d.getString("fileKind413")!=null;}
    private String size413(long n){if(n>=1024*1024)return String.format(Locale.ROOT,"%.1f МиБ",n/1048576d);return n>=1024?String.format(Locale.ROOT,"%.0f КБ",n/1024d):n+" Б";}
    private TextView attachmentIcon413(String value,String description,Runnable action){String icon=value.equals("⋮")?"more":value.equals("⋯")?"moreh":value.equals("‹")?"back":value.equals("↓")?"download":value.equals("×")?"close":null;TextView v=icon==null?text(value,24,false):new MagicChatGlyph492(this,icon,link456(),23);v.setTextColor(link456());v.setGravity(Gravity.CENTER);v.setContentDescription(description);v.setOnClickListener(x->action.run());feedback47(v);return v;}
    private View attachmentClip413(){MagicChatGlyph492 v=new MagicChatGlyph492(this,"clip",link456(),24);v.setContentDescription("Вложения");feedback47(v);v.setOnClickListener(x->attachmentMenu413());return v;}

    // Magic Order Connect: durable delivery after the existing owner sync commits.
    private String orderFormRoom4140,orderFormEpoch4140="";
    private boolean orderChatBusy4140;
    private boolean orderChatAllowed4140(){return chatOpen411()&&cloudOwner48&&cloudAllowed48&&!blocked36&&!roomClearing413&&!chatRoom411.isEmpty()&&!multiRoom4217(chatRoom411)&&chatNames411.containsKey(chatRoom411)&&!archived4241(profiles495.get(chatRoom411));}
    private boolean isOrderChat4140(DocumentSnapshot d){return !Boolean.TRUE.equals(d.getBoolean("deleted"))&&d.getString("orderId4140")!=null;}
    private void chooseOrderChat4140(){
        if(!orderChatAllowed4140())return;
        final String room=chatRoom411,account=uid48;
        if(!hasInternet48()||!prefs().getBoolean("cloudImported49",false)){toast("Для назначения из чата нужен интернет и облачная база");return;}
        resetRef413(room).get(Source.SERVER).addOnCompleteListener(t->{
            if(!activeRoom413(account,room)||!orderChatAllowed4140())return;
            if(!t.isSuccessful()||Boolean.TRUE.equals(t.getResult().getBoolean("clearing"))){toast("Чат недоступен");return;}
            final String epoch=t.getResult().getString("epoch")==null?"":t.getResult().getString("epoch");
            Dialog picker=new HapticDialog4231(this);LinearLayout shell=vertical();shell.setBackground(shape(BG,22));shell.setPadding(dp(14),dp(12),dp(14),dp(16));
            LinearLayout heading=horizontal();heading.setGravity(Gravity.CENTER_VERTICAL);heading.addView(chatTool415(4,"Назад",()->picker.dismiss()),new LinearLayout.LayoutParams(dp(40),dp(44)));heading.addView(text("Назначить заявку",21,true),new LinearLayout.LayoutParams(0,-2,1));shell.addView(heading);
            LinearLayout recipient=horizontal();recipient.setGravity(Gravity.CENTER_VERTICAL);recipient.setPadding(dp(12),dp(10),dp(12),dp(10));recipient.setBackground(shape(surface,16));recipient.addView(chatAvatar411(room,40),new LinearLayout.LayoutParams(dp(40),dp(40)));LinearLayout recipientText=vertical();recipientText.setPadding(dp(12),0,0,0);recipientText.addView(muted("Получатель",12));recipientText.addView(text(chatNames411.get(room),16,true));recipient.addView(recipientText,new LinearLayout.LayoutParams(0,-2,1));shell.addView(recipient);
            EditText search=new EditText(this);styleInput(search);search.setSingleLine(true);search.setHint("Номер, клиент, телефон…");LinearLayout.LayoutParams searchLp=new LinearLayout.LayoutParams(-1,dp(48));searchLp.setMargins(0,dp(12),0,dp(8));shell.addView(search,searchLp);
            shell.addView(secondary("+ Создать новую заявку",()->{if(!activeRoom413(account,room))return;if(prefs().contains("draft34")){toast("Сначала завершите сохранённый черновик заказа");return;}picker.dismiss();rememberChat4141(true);messenger411.dismiss();orderFormRoom4140=room;orderFormEpoch4140=epoch;editOrder(-1);}));
            ScrollView scroll=new ScrollView(this);LinearLayout rows=vertical();scroll.addView(rows);shell.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
            Runnable draw=()->{rows.removeAllViews();String q=search.getText().toString().trim().toLowerCase(Locale.ROOT);for(int i=orders.length()-1;i>=0;i--){JSONObject o=orders.optJSONObject(i);if(o==null||deleted401(o)||!isActive(o.optString("status")))continue;String label=orderNumber(o)+" · "+o.optString("name")+"\n"+o.optString("device")+" · "+o.optString("problem")+"\n"+o.optString("status")+" · "+assignedLabel495(o);if(!(label+" "+o.optString("phone")).toLowerCase(Locale.ROOT).contains(q))continue;final long id=o.optLong("id");LinearLayout item=horizontal();item.setGravity(Gravity.CENTER_VERTICAL);item.setPadding(dp(12),dp(12),dp(12),dp(12));item.setBackground(shape(surface,16));View icon=new OrderIcon391(o.optString("device").equals("Ноутбук")?1:2);icon.setBackground(shape(soft455(0),22));item.addView(icon,new LinearLayout.LayoutParams(dp(44),dp(44)));LinearLayout info=vertical();info.setPadding(dp(10),0,dp(8),0);info.addView(muted(orderNumber(o),12));info.addView(text(o.optString("name"),16,true));info.addView(text(o.optString("device")+" · "+o.optString("problem"),13,false));TextView status=text(o.optString("status")+" · "+assignedLabel495(o),12,true);status.setTextColor(BLUE);info.addView(status);item.addView(info,new LinearLayout.LayoutParams(0,-2,1));item.addView(muted("›",24));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(6),0,dp(3));rows.addView(item,lp);feedback47(item);item.setOnClickListener(v->confirmOrderChat4140(account,room,epoch,id,picker));}if(rows.getChildCount()==0)rows.addView(muted("Нет подходящих активных заказов",14));};
            search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){draw.run();}public void afterTextChanged(Editable e){}});draw.run();picker.setContentView(shell);picker.show();if(picker.getWindow()!=null){picker.getWindow().setBackgroundDrawableResource(android.R.color.transparent);picker.getWindow().setGravity(Gravity.BOTTOM);picker.getWindow().setLayout(-1,Math.min(dp(560),(int)(getResources().getDisplayMetrics().heightPixels*.76f)));picker.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);}
        });
    }
    private void confirmOrderChat4140(String account,String room,String epoch,long id,Dialog picker){
        if(!activeRoom413(account,room)||!orderChatAllowed4140())return;
        JSONObject found=null;for(int i=0;i<orders.length();i++){JSONObject o=orders.optJSONObject(i);if(o!=null&&o.optLong("id")==id)found=o;}if(found==null)return;
        Dialog confirm=new HapticDialog4231(this);LinearLayout panel=vertical();panel.setPadding(dp(18),dp(18),dp(18),dp(18));panel.setBackground(shape(surface,22));
        LinearLayout title=horizontal();title.setGravity(Gravity.CENTER_VERTICAL);title.addView(new NoticeIcon4973(1,link456()),new LinearLayout.LayoutParams(dp(42),dp(42)));title.addView(text("Назначить заявку?",20,true),new LinearLayout.LayoutParams(0,-2,1));panel.addView(title);
        LinearLayout summary=vertical();summary.setPadding(dp(14),dp(12),dp(14),dp(12));summary.setBackground(shape(soft455(0),14));summary.addView(muted(orderNumber(found),13));summary.addView(text(found.optString("problem"),17,true));summary.addView(muted("Текущий исполнитель",12));summary.addView(text(assignedLabel495(found),15,false));summary.addView(muted("Новый исполнитель",12));TextView target=text(chatNames411.get(room),17,true);target.setTextColor(BLUE);summary.addView(target);panel.addView(summary);
        LinearLayout actions=horizontal();actions.setPadding(0,dp(14),0,0);Button cancel=secondary("Отмена",()->confirm.dismiss());actions.addView(cancel,new LinearLayout.LayoutParams(0,-2,1));Button accept=button("Назначить",()->{
            confirm.dismiss();picker.dismiss();
            if(!activeRoom413(account,room)||!orderChatAllowed4140())return;
            for(int i=0;i<orders.length();i++){JSONObject old=orders.optJSONObject(i);if(old==null||old.optLong("id")!=id||deleted401(old)||!isActive(old.optString("status")))continue;try{JSONObject o=new JSONObject(old.toString());o.put("assignedUid493",room);o.put("assignedName493",chatNames411.get(room));o.put("updatedAt",System.currentTimeMillis());orders.put(i,o);try{save();}catch(Exception e){orders.put(i,old);throw e;}stageOrderChat4140(o,room,epoch);}catch(Exception e){toast("Не удалось сохранить назначение");}break;}
        });LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(0,-2,1);ap.setMargins(dp(8),0,0,0);actions.addView(accept,ap);panel.addView(actions);confirm.setContentView(panel);confirm.show();if(confirm.getWindow()!=null){confirm.getWindow().setBackgroundDrawableResource(android.R.color.transparent);confirm.getWindow().setLayout(Math.min(dp(420),getResources().getDisplayMetrics().widthPixels-dp(32)),-2);}
    }
    private void stageOrderChat4140(JSONObject o,String room,String epoch){
        try{String id=o.optString("cloudId49");if(id.isEmpty())throw new IOException();JSONObject q=new JSONObject(prefs().getString("orderChatOutbox4140","{}"));JSONObject entry=new JSONObject();entry.put("room",room);entry.put("epoch",epoch);entry.put("message",chatRef411(room).collection("messages").document().getId());q.put(id,entry);if(!prefs().edit().putString("orderChatOutbox4140",q.toString()).commit())throw new IOException();toast("Заявка сохранена. Карточка появится после подтверждения облаком");flushOrderChat4140();}catch(Exception e){toast("Назначение сохранено, карточка не поставлена в очередь");}
    }
    private void flushOrderChat4140(){
        if(orderChatBusy4140||!cloudOwner48||!cloudAllowed48||!localReady48||!ownerSyncReady491||db48==null||!hasInternet48()||blocked36)return;
        try{JSONObject q=new JSONObject(prefs().getString("orderChatOutbox4140","{}"));Iterator<String> keys=q.keys();while(keys.hasNext()){
            final String id=keys.next(),account=uid48;JSONObject e=q.getJSONObject(id);final String room=e.getString("room"),epoch=e.getString("epoch"),mid=e.getString("message");int ix=teamIndex494(id);JSONObject local=ix<0?null:orders.optJSONObject(ix);if(local==null||deleted401(local)||!room.equals(local.optString("assignedUid493"))){dropOrderChat4140(id,mid);continue;}if(pendingCloud491.containsKey("o:"+id))continue;
            final DocumentReference ref=chatRef411(room),msg=ref.collection("messages").document(mid),order=docForKey491("o:"+id);orderChatBusy4140=true;
            db48.runTransaction(tx->{DocumentSnapshot prior=tx.get(msg),reset=tx.get(resetRef413(room)),confirmed=tx.get(order);if(prior.exists())return 0;String current=reset.getString("epoch");if(!epoch.equals(current==null?"":current)||Boolean.TRUE.equals(reset.getBoolean("clearing")))return 0;if(!confirmed.exists()||Boolean.TRUE.equals(confirmed.getBoolean("deleted"))||!room.equals(confirmed.getString("teamUid")))return 0;Map<String,Object> data=new HashMap<>();data.put("sender",account);data.put("name","Владелец");data.put("text",String.format(Locale.ROOT,"Назначена заявка №%04d",confirmed.getLong("legacyId")));data.put("at",FieldValue.serverTimestamp());Map<String,Object> summary=new HashMap<>(data);summary.put("messageId",mid);data.put("orderId4140",id);if(!epoch.isEmpty())data.put("epoch413",epoch);tx.set(msg,data);tx.set(ref,summary);return 1;}).addOnCompleteListener(t->{orderChatBusy4140=false;if(!account.equals(uid48))return;if(t.isSuccessful()){dropOrderChat4140(id,mid);if(t.getResult()==1)ChatPushService413.dispatch(this,account,room,mid);cloudHandler48.post(()->flushOrderChat4140());}else log36("orderChat4140",t.getException());});return;
        }}catch(Exception e){log36("orderChat4140",e);}
    }
    private void dropOrderChat4140(String id,String mid){try{JSONObject q=new JSONObject(prefs().getString("orderChatOutbox4140","{}"));JSONObject e=q.optJSONObject(id);if(e!=null&&mid.equals(e.optString("message"))){q.remove(id);prefs().edit().putString("orderChatOutbox4140",q.toString()).commit();}}catch(Exception ex){log36("orderChat4140",ex);}}
    // Shared card for both roles; never read the master's placeholder price as real money.
    private int richChatWidth4142(){return Math.max(dp(120),Math.min(dp(248),getResources().getDisplayMetrics().widthPixels-dp(104)));}
    private JSONObject visibleOrderChat4142(String id){
        if(id==null||id.isEmpty()||!chatValid411())return null;
        int n=teamIndex494(id);JSONObject o=n<0?null:orders.optJSONObject(n);
        if(o==null||deleted401(o))return null;
        if(!cloudOwner48&&(elapsed493()>=leaseDeadline493||!uid48.equals(chatRoom411)||o.optString("teamOwner494").isEmpty()))return null;
        return o;
    }
    private String chatAssignee4142(JSONObject o){
        if(!cloudOwner48)return chatOwnName411;
        String id=o.optString("assignedUid493");
        if(id.isEmpty())return "Не назначен";
        if(uid48.equals(id))return "Владелец";
        String name=chatNames411.get(id);return name==null||name.trim().isEmpty()?assignedLabel495(o):name;
    }
    private View orderChatRow4140(DocumentSnapshot d){
        LinearLayout box=vertical();box.setLayoutParams(new LinearLayout.LayoutParams(richChatWidth4142(),-2));
        box.setPadding(dp(2),dp(4),dp(2),dp(2));
        LinearLayout heading=horizontal();heading.setGravity(Gravity.CENTER_VERTICAL);
        View mark=new View(this){final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);@Override protected void onDraw(Canvas c){super.onDraw(c);c.save();c.scale(getWidth()/24f,getHeight()/24f);p.setColor(link456());p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.6f);p.setStrokeJoin(Paint.Join.ROUND);p.setStrokeCap(Paint.Cap.ROUND);c.drawRoundRect(5,4,19,22,2,2,p);c.drawRoundRect(9,2,15,6,1,1,p);for(int y=10;y<=18;y+=4){c.drawLine(8,y,10,y,p);c.drawLine(12,y,16,y,p);}c.restore();}};
        heading.addView(mark,new LinearLayout.LayoutParams(dp(23),dp(23)));TextView title=text(d.getString("text"),14,true);title.setTextColor(link456());title.setPadding(dp(7),0,0,0);heading.addView(title,new LinearLayout.LayoutParams(0,-2,1));box.addView(heading);line454(box);
        final String id=d.getString("orderId4140");JSONObject o=visibleOrderChat4142(id);
        if(o==null){box.addView(muted("Заявка недоступна или ожидает синхронизации",12));return box;}
        TextView device=text(o.optString("device"),17,true);device.setPadding(0,dp(4),0,dp(2));box.addView(device);
        box.addView(text(o.optString("problem"),14,false));
        box.addView(muted(o.optString("type"),12));
        TextView assignee=muted("Исполнитель: "+chatAssignee4142(o),12);assignee.setPadding(0,dp(4),0,dp(4));box.addView(assignee);
        LinearLayout summary=horizontal();summary.setGravity(Gravity.CENTER_VERTICAL);
        TextView status=text(o.optString("status"),12,true);status.setTextColor(darkMode?0xffa9c8ff:0xff28569a);status.setBackground(shape(darkMode?0xff34445e:0xffc8dcf5,8));status.setPadding(dp(8),dp(5),dp(8),dp(5));summary.addView(status,new LinearLayout.LayoutParams(-2,-2));
        double price=balanceValue497(o,"price");TextView amount=text(balanceLabel497(price,"price"),12,true);amount.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);amount.setTextColor(balanceRight497("price")&&!Double.isNaN(price)?GREEN:MUTED);amount.setPadding(dp(4),0,0,0);summary.addView(amount,new LinearLayout.LayoutParams(0,-2,1));box.addView(summary);
        Button open=button("Открыть заявку ›",()->{if(visibleOrderChat4142(id)==null){toast("Заявка недоступна");return;}int n=teamIndex494(id);if(n<0)return;rememberChat4141(false);messenger411.dismiss();openOrder451(n);});open.setTextColor(WHITE);open.setBackground(shape(0xff28569a,12));box.addView(open);
        box.setOnLongClickListener(v->{chatMenu414(d);return true;});return box;
    }

    private void attachmentMenu413(){
        if(!chatOpen411()||roomClearing413||voiceRecorder412!=null)return;
        Dialog d=new HapticDialog4231(this);LinearLayout panel=vertical();panel.setBackground(shape(surface,20));panel.setPadding(dp(16),dp(12),dp(16),dp(20));TextView handle=muted("━━━━",12);handle.setGravity(Gravity.CENTER);panel.addView(handle);LinearLayout buttons=horizontal();buttons.setGravity(Gravity.CENTER);String[] labels=orderChatAllowed4140()?new String[]{"Камера","Галерея","Документ","Заявка"}:new String[]{"Камера","Галерея","Документ"};String[] icons={"📷","▧","▤","☷"};for(int i=0;i<labels.length;i++){final int n=i;LinearLayout item=vertical();item.setGravity(Gravity.CENTER);TextView icon=text(icons[i],26,true);icon.setTextColor(WHITE);icon.setGravity(Gravity.CENTER);icon.setBackground(shape(i==0?0xff28569a:i==1?0xff27875c:0xff7658b5,28));item.addView(icon,new LinearLayout.LayoutParams(dp(54),dp(54)));TextView label=text(labels[i],13,false);label.setGravity(Gravity.CENTER);item.addView(label);item.setPadding(0,dp(8),0,dp(8));buttons.addView(item,new LinearLayout.LayoutParams(0,-2,1));item.setOnClickListener(v->{d.dismiss();if(n==3)chooseOrderChat4140();else pickAttachment413(n);});}panel.addView(buttons);d.setContentView(panel);d.show();Window w=d.getWindow();if(w!=null){w.setBackgroundDrawableResource(android.R.color.transparent);w.setGravity(Gravity.BOTTOM);w.setLayout(-1,-2);}
    }
    private void pickAttachment413(int kind){if(!chatOpen411()||roomClearing413)return;pickRoom413=chatRoom411;pickAccount413=uid48;try{Intent intent;if(kind==0){File dir=new File(getCacheDir(),"mpcamera413");if(!dir.exists()&&!dir.mkdirs())throw new IOException();cameraFile413=File.createTempFile("camera_",".jpg",dir);Uri uri=androidx.core.content.FileProvider.getUriForFile(this,getPackageName()+".attachments413",cameraFile413);intent=new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);intent.putExtra(android.provider.MediaStore.EXTRA_OUTPUT,uri);intent.setClipData(ClipData.newRawUri("camera",uri));intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION);startActivityForResult(intent,CAMERA413);}else{intent=new Intent(Intent.ACTION_OPEN_DOCUMENT);intent.addCategory(Intent.CATEGORY_OPENABLE);intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);if(kind==1){intent.setType("image/*");intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true);}else{intent.setType("*/*");intent.putExtra(Intent.EXTRA_MIME_TYPES,DOC_MIMES413);}startActivityForResult(intent,kind==1?PICK_PHOTOS413:PICK_DOC413);}}catch(Exception e){if(cameraFile413!=null){cameraFile413.delete();cameraFile413=null;}toast("Не удалось открыть камеру или выбор файлов");}}
    private void attachmentResult413(int code,int result,Intent data){
        if(code==SAVE_FILE413){File f=saveFile413;saveFile413=null;if(result==RESULT_OK&&f!=null&&saveAccount413.equals(uid48)&&data!=null&&data.getData()!=null){Uri destination=data.getData();new Thread(()->{try(InputStream in=new FileInputStream(f);OutputStream out=getContentResolver().openOutputStream(destination,"wt")){if(out==null)throw new IOException();byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1)out.write(b,0,n);runOnUiThread(()->toast("Файл сохранён"));}catch(Exception e){runOnUiThread(()->toast("Не удалось сохранить файл"));}}).start();}return;}
        File camera=cameraFile413;if(code==CAMERA413)cameraFile413=null;final String account=pickAccount413,room=pickRoom413;if(result!=RESULT_OK||!activeRoom413(account,room)){if(code==CAMERA413&&camera!=null)camera.delete();return;}
        ArrayList<Uri> uris=new ArrayList<>();if(code==CAMERA413&&camera!=null)uris.add(Uri.fromFile(camera));else if(data!=null){if(data.getClipData()!=null){int count=data.getClipData().getItemCount();if(count>10){toast("Можно выбрать до 10 фотографий");return;}for(int i=0;i<count;i++)uris.add(data.getClipData().getItemAt(i).getUri());}else if(data.getData()!=null)uris.add(data.getData());}if(uris.isEmpty())return;
        final boolean photos=code!=PICK_DOC413;ProgressDialog progress=ProgressDialog.show(this,null,"Подготовка файлов…",true,false);new Thread(()->{ArrayList<Attachment413> files=new ArrayList<>();String failure=null;try{for(Uri uri:uris)files.add(prepareAttachment413(uri,photos));}catch(Exception e){failure=e.getMessage();if(failure==null)failure="Не удалось обработать файл";}finally{if(code==CAMERA413&&camera!=null)camera.delete();}final String error=failure;runOnUiThread(()->{progress.dismiss();if(!activeRoom413(account,room))return;if(error!=null){toast(error);return;}if(photos&&files.size()>1)previewAlbum4213(account,room,files);else previewAttachments413(account,room,files,0);});}).start();
    }
    private static class Attachment413 {String kind,name,mime,caption="",albumId="",sendId="";int albumIndex,albumCount;byte[] bytes,thumb;}
    private String displayName413(Uri uri){if("file".equals(uri.getScheme()))return new File(uri.getPath()).getName();try(android.database.Cursor c=getContentResolver().query(uri,new String[]{android.provider.OpenableColumns.DISPLAY_NAME},null,null,null)){if(c!=null&&c.moveToFirst()&&!c.isNull(0))return c.getString(0);}catch(Exception ignored){}return "document";}
    private String cleanName413(String s){s=s.replaceAll("[\\p{Cntrl}/\\\\]","_").trim();return s.isEmpty()?"document":s.substring(0,Math.min(140,s.length()));}
    private InputStream openInput413(Uri uri)throws IOException{InputStream in=getContentResolver().openInputStream(uri);if(in==null)throw new IOException("Не удалось прочитать файл");return in;}
    private byte[] readBounded413(Uri uri,int max)throws IOException{try(InputStream in=openInput413(uri);ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[16384];int n;while((n=in.read(b))!=-1){if(out.size()+n>max)throw new IOException("Документ превышает 5 МиБ");out.write(b,0,n);}if(out.size()==0)throw new IOException("Пустой файл");return out.toByteArray();}}
    private Attachment413 prepareAttachment413(Uri uri,boolean photo)throws IOException{Attachment413 a=new Attachment413();String name=displayName413(uri);if(!photo){String ext=name.contains(".")?name.substring(name.lastIndexOf('.')+1).toLowerCase(Locale.ROOT):"";if(ext.equals("jpeg"))ext="jpg";int i=Arrays.asList(DOC_EXT413).indexOf(ext);if(i<0)throw new IOException("Разрешены только документы и изображения");a.kind="document";a.name=cleanName413(name);a.mime=DOC_MIMES413[i];a.bytes=readBounded413(uri,DOC_MAX413);if(!validDocument413(ext,a.bytes))throw new IOException("Содержимое файла не соответствует расширению");return a;}
        BitmapFactory.Options bounds=new BitmapFactory.Options();bounds.inJustDecodeBounds=true;try(InputStream in=openInput413(uri)){BitmapFactory.decodeStream(in,null,bounds);}if(bounds.outWidth<=0||bounds.outHeight<=0)throw new IOException("Не удалось прочитать фотографию");BitmapFactory.Options options=new BitmapFactory.Options();options.inSampleSize=1;while(Math.max(bounds.outWidth,bounds.outHeight)/options.inSampleSize>3072)options.inSampleSize*=2;Bitmap image;try(InputStream in=openInput413(uri)){image=BitmapFactory.decodeStream(in,null,options);}if(image==null)throw new IOException("Не удалось прочитать фотографию");
        try{int orientation=1;try(InputStream in=openInput413(uri)){orientation=new android.media.ExifInterface(in).getAttributeInt(android.media.ExifInterface.TAG_ORIENTATION,1);}catch(Exception ignored){}Matrix m=new Matrix();switch(orientation){case 2:m.setScale(-1,1);break;case 3:m.setRotate(180);break;case 4:m.setScale(1,-1);break;case 5:m.setRotate(90);m.postScale(-1,1);break;case 6:m.setRotate(90);break;case 7:m.setRotate(-90);m.postScale(-1,1);break;case 8:m.setRotate(-90);break;}if(!m.isIdentity()){Bitmap rotated=Bitmap.createBitmap(image,0,0,image.getWidth(),image.getHeight(),m,true);if(rotated!=image){image.recycle();image=rotated;}}
        image=scalePhoto413(image,1920);byte[] b=jpeg413(image,85);while(b.length>PHOTO_MAX413){int quality=75;while(quality>=35&&b.length>PHOTO_MAX413){b=jpeg413(image,quality);quality-=10;}if(b.length<=PHOTO_MAX413)break;image=scalePhoto413(image,Math.max(160,(int)(Math.max(image.getWidth(),image.getHeight())*.8)));b=jpeg413(image,70);if(Math.max(image.getWidth(),image.getHeight())<=160&&b.length>PHOTO_MAX413)throw new IOException("Не удалось сжать фотографию");}a.bytes=b;Bitmap thumb=scalePhoto413(image.copy(Bitmap.Config.ARGB_8888,false),320);try{a.thumb=jpeg413(thumb,55);if(a.thumb.length>30000)a.thumb=jpeg413(thumb,30);if(a.thumb.length>30000)a.thumb=null;}finally{thumb.recycle();}a.kind="photo";a.mime="image/jpeg";a.name="Фото_"+System.currentTimeMillis()+".jpg";return a;}finally{image.recycle();}
    }
    private boolean validDocument413(String ext,byte[] b){if(b.length<1)return false;int n=b.length;if(ext.equals("pdf"))return n>=5&&b[0]=='%'&&b[1]=='P'&&b[2]=='D'&&b[3]=='F'&&b[4]=='-';if(ext.equals("docx")||ext.equals("xlsx"))return n>=4&&b[0]=='P'&&b[1]=='K'&&b[2]==3&&b[3]==4;if(ext.equals("doc")||ext.equals("xls"))return n>=8&&(b[0]&255)==208&&(b[1]&255)==207&&(b[2]&255)==17&&(b[3]&255)==224;if(ext.equals("jpg"))return n>=3&&(b[0]&255)==255&&(b[1]&255)==216&&(b[2]&255)==255;if(ext.equals("png"))return n>=8&&(b[0]&255)==137&&b[1]=='P'&&b[2]=='N'&&b[3]=='G';if(ext.equals("webp"))return n>=12&&b[0]=='R'&&b[1]=='I'&&b[2]=='F'&&b[3]=='F'&&b[8]=='W'&&b[9]=='E'&&b[10]=='B'&&b[11]=='P';if(ext.equals("txt")||ext.equals("csv")){if(n>=2&&((b[0]&255)==255&&(b[1]&255)==254||(b[0]&255)==254&&(b[1]&255)==255))return true;for(byte x:b)if(x==0)return false;return true;}return false;}
    private Bitmap scalePhoto413(Bitmap b,int max){int longest=Math.max(b.getWidth(),b.getHeight());if(longest<=max)return b;Bitmap scaled=Bitmap.createScaledBitmap(b,Math.max(1,Math.round(b.getWidth()*max/(float)longest)),Math.max(1,Math.round(b.getHeight()*max/(float)longest)),true);if(scaled!=b)b.recycle();return scaled;}
    private byte[] jpeg413(Bitmap b,int quality){ByteArrayOutputStream out=new ByteArrayOutputStream();b.compress(Bitmap.CompressFormat.JPEG,quality,out);return out.toByteArray();}

    // 4.21.3: each album item remains a normal attachment and retains its own permissions.
    private void previewAlbum4213(String account,String room,ArrayList<Attachment413> files){
        if(!activeRoom413(account,room)||files.isEmpty())return;
        LinearLayout panel=vertical();panel.setPadding(dp(16),dp(8),dp(16),dp(8));TextView count=text("",14,true);panel.addView(count);
        ScrollView scroll=new ScrollView(this);LinearLayout rows=vertical();scroll.addView(rows);panel.addView(scroll,new LinearLayout.LayoutParams(-1,dp(300)));
        EditText caption=new EditText(this);styleInput(caption);caption.setHint("Общая подпись");caption.setFilters(new InputFilter[]{new InputFilter.LengthFilter(500)});panel.addView(caption);
        AlertDialog dlg=dialog4().setTitle("Фотоальбом").setView(panel).setNegativeButton("Отмена",null).setPositiveButton("Отправить",null).create();
        Runnable render=new Runnable(){public void run(){rows.removeAllViews();count.setText("Фотографий: "+files.size()+" / 10");for(int i=0;i<files.size();i++){final int index=i;Attachment413 a=files.get(i);LinearLayout row=horizontal();row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(0,dp(4),0,dp(4));ImageView im=new ImageView(MainActivity.this);im.setScaleType(ImageView.ScaleType.CENTER_CROP);if(a.thumb!=null)im.setImageBitmap(BitmapFactory.decodeByteArray(a.thumb,0,a.thumb.length));row.addView(im,new LinearLayout.LayoutParams(dp(62),dp(62)));TextView info=text((i+1)+". Фото · "+size413(a.bytes.length),13,false);row.addView(info,new LinearLayout.LayoutParams(0,-2,1));for(int action=0;action<3;action++){final int op=action;TextView button=text(new String[]{"↑","↓","×"}[op],22,true);button.setTextColor(link456());button.setGravity(Gravity.CENTER);button.setContentDescription(new String[]{"Выше","Ниже","Удалить"}[op]);row.addView(button,new LinearLayout.LayoutParams(dp(36),dp(48)));button.setOnClickListener(v->{if(op==2)files.remove(index);else {int to=index+(op==0?-1:1);if(to>=0&&to<files.size())Collections.swap(files,index,to);}run();});}rows.addView(row);}if(dlg.isShowing())dlg.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(!files.isEmpty());}};
        dlg.show();render.run();dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{if(!activeRoom413(account,room)||files.isEmpty()){dlg.dismiss();return;}String id=UUID.randomUUID().toString();for(int i=0;i<files.size();i++){Attachment413 a=files.get(i);a.albumId=files.size()>1?id:"";a.albumIndex=i;a.albumCount=files.size();a.caption=i==0?caption.getText().toString().trim():"";}DocumentSnapshot quote=chatReply414;dlg.dismiss();sendAlbumNext4213(account,room,files,0,quote);});
    }
    private void sendAlbumNext4213(String account,String room,ArrayList<Attachment413> files,int index,DocumentSnapshot quote){if(!activeRoom413(account,room)||index>=files.size())return;sendAttachmentUI413(account,room,files.get(index),index==0?quote:null,()->sendAlbumNext4213(account,room,files,index+1,null));}
    private boolean albumPhoto4213(DocumentSnapshot d){String id=d.getString("albumId4213");return isAttachment413(d)&&"photo".equals(d.getString("fileKind413"))&&!Boolean.TRUE.equals(d.getBoolean("deleted"))&&id!=null&&id.matches("[a-f0-9-]{36}");}
    private boolean sameAlbum4213(DocumentSnapshot a,DocumentSnapshot b){return albumPhoto4213(a)&&albumPhoto4213(b)&&Objects.equals(a.getString("albumId4213"),b.getString("albumId4213"))&&Objects.equals(a.getString("sender"),b.getString("sender"));}
    private View albumRow4213(ArrayList<DocumentSnapshot> album,boolean mine){
        LinearLayout row=horizontal();row.setGravity(mine?Gravity.RIGHT:Gravity.LEFT);LinearLayout box=vertical();box.setPadding(dp(6),dp(5),dp(6),dp(5));box.setBackground(MagicChatAppearance.bubble(mine?(darkMode?0xff2c4366:0xffe0ebfb):surface,getResources().getDisplayMetrics().density,mine,true));int width=richChatWidth4142();LinearLayout.LayoutParams outer=new LinearLayout.LayoutParams(width+dp(12),-2);outer.setMargins(dp(mine?36:0),dp(4),dp(mine?0:36),dp(1));row.addView(box,outer);
        if(!mine&&multiRoom4217(chatRoom411))box.addView(muted(album.get(0).getString("name"),12));DocumentSnapshot first=album.get(0);if(first.getString("replyText")!=null){TextView quote=muted("↪ "+first.getString("replyText"),12);box.addView(quote);quote.setOnClickListener(v->jumpMessage188(first.getString("replyId")));}
        if(album.size()==3){int small=(width-dp(4))/3;int large=width-small-dp(4);LinearLayout line=horizontal();box.addView(line);LinearLayout left=albumTile4213(album.get(0),large,large,0);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(large,-2);lp.rightMargin=dp(4);line.addView(left,lp);LinearLayout right=vertical();line.addView(right,new LinearLayout.LayoutParams(small,-2));for(int i=1;i<3;i++){LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(small,-2);rp.bottomMargin=dp(4);right.addView(albumTile4213(album.get(i),small,Math.max(dp(40),(large-dp(4))/2),i),rp);}}
        else{int columns=album.size()>4?3:2;LinearLayout line=null;for(int i=0;i<album.size();i++){if(i%columns==0){line=horizontal();box.addView(line,new LinearLayout.LayoutParams(-1,-2));}int cell=(width-dp(4)*(columns-1))/columns;LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(cell,-2);lp.setMargins(0,0,i%columns==columns-1?0:dp(4),dp(4));line.addView(albumTile4213(album.get(i),cell,cell,i),lp);}}
        for(DocumentSnapshot d:album){String cap=d.getString("fileCaption413");if(cap!=null&&!cap.isEmpty()){box.addView(text(cap,14,false));break;}}DocumentSnapshot last=album.get(album.size()-1);Timestamp at=last.getTimestamp("at");TextView meta=muted(at==null?"…":chatTime411(at)+(mine?(last.getMetadata().hasPendingWrites()?" …":chatOtherRead411!=null&&chatOtherRead411.compareTo(at)>=0?" ✓✓":" ✓"):""),10);meta.setGravity(Gravity.RIGHT);box.addView(meta);row.setTag("date421:"+(at==null?"":chatDayLabel411(at.toDate())));return row;
    }
    private LinearLayout albumTile4213(DocumentSnapshot d,int width,int height,int index){LinearLayout tile=vertical();ImageView im=new ImageView(this);im.setScaleType(ImageView.ScaleType.CENTER_CROP);im.setBackground(shape(BG,8));im.setClipToOutline(true);Blob thumb=d.getBlob("fileThumb413");Bitmap bitmap=thumb==null?null:thumbnail4150(d,thumb);if(bitmap!=null)im.setImageBitmap(bitmap);else im.setImageResource(android.R.drawable.ic_menu_gallery);tile.addView(im,new LinearLayout.LayoutParams(width,height));im.setContentDescription("Фото "+(index+1));im.setOnClickListener(v->openAlbum4213(d));im.setOnLongClickListener(v->{chatMenu414(d);return true;});LinearLayout reactions=horizontal();HorizontalScrollView scroll=new HorizontalScrollView(this);scroll.setHorizontalScrollBarEnabled(false);scroll.addView(reactions);tile.addView(scroll,new LinearLayout.LayoutParams(-1,-2));reactionRows420.put(d.getId(),reactions);updateReaction420(d);return tile;}
    private void openAlbum4213(DocumentSnapshot chosen){final String account=uid48,room=chatRoom411;if(!activeRoom413(account,room))return;chatRef411(room).collection("messages").whereEqualTo("albumId4213",chosen.getString("albumId4213")).limit(30).get(Source.SERVER).addOnCompleteListener(t->{if(!activeRoom413(account,room))return;if(!t.isSuccessful()){toast("Не удалось загрузить альбом");return;}ArrayList<DocumentSnapshot> list=new ArrayList<>();for(DocumentSnapshot d:t.getResult().getDocuments())if(sameAlbum4213(chosen,d))list.add(d);list.sort(Comparator.comparingLong(d->{Long n=d.getLong("albumIndex4213");return n==null?0:n;}));int index=-1;for(int i=0;i<list.size();i++)if(list.get(i).getId().equals(chosen.getId()))index=i;if(index<0){toast("Фото недоступно");return;}showAlbumPhoto4213(account,room,list,index);});}
    private void showAlbumPhoto4213(String account,String room,ArrayList<DocumentSnapshot> list,int index){if(!activeRoom413(account,room)||index<0||index>=list.size())return;DocumentSnapshot d=list.get(index);loadAttachment413(d,f->{if(!activeRoom413(account,room))return;Bitmap bitmap=BitmapFactory.decodeFile(f.getAbsolutePath());if(bitmap==null){toast("Не удалось открыть фото");return;}Dialog dlg=new HapticDialog4231(this,android.R.style.Theme_Material_NoActionBar);LinearLayout shell=vertical();shell.setBackgroundColor(Color.BLACK);LinearLayout bar=horizontal();TextView back=text("‹",26,true),title=text((index+1)+" / "+list.size(),16,true),save=text("↓",24,true);for(TextView b:new TextView[]{back,title,save}){b.setTextColor(WHITE);b.setGravity(Gravity.CENTER);}bar.addView(back,new LinearLayout.LayoutParams(dp(48),dp(48)));bar.addView(title,new LinearLayout.LayoutParams(0,dp(48),1));bar.addView(save,new LinearLayout.LayoutParams(dp(48),dp(48)));back.setOnClickListener(v->dlg.dismiss());save.setOnClickListener(v->saveAttachment413(f,"image/jpeg"));shell.addView(bar);ZoomPhotoView image=new ZoomPhotoView(this,bitmap);java.util.function.IntConsumer page=delta->{int next=index+delta;if(next>=0&&next<list.size()){dlg.dismiss();showAlbumPhoto4213(account,room,list,next);}};image.setAlbumSwipe4213(page);shell.addView(image,new LinearLayout.LayoutParams(-1,0,1));LinearLayout nav=horizontal();for(int delta:new int[]{-1,1}){TextView button=text(delta<0?"‹ Назад":"Далее ›",15,true);button.setTextColor(WHITE);button.setGravity(Gravity.CENTER);button.setEnabled(index+delta>=0&&index+delta<list.size());button.setAlpha(button.isEnabled()?1f:.35f);nav.addView(button,new LinearLayout.LayoutParams(0,dp(48),1));button.setOnClickListener(v->page.accept(delta));}shell.addView(nav);dlg.setContentView(shell);dlg.show();if(dlg.getWindow()!=null)dlg.getWindow().setLayout(-1,-1);});}
    private void previewAttachments413(String account,String room,ArrayList<Attachment413> files,int index){if(!activeRoom413(account,room)||index>=files.size())return;Attachment413 a=files.get(index);LinearLayout panel=vertical();panel.setPadding(dp(16),dp(8),dp(16),dp(8));if(a.thumb!=null){ImageView image=new ImageView(this);image.setImageBitmap(BitmapFactory.decodeByteArray(a.thumb,0,a.thumb.length));image.setScaleType(ImageView.ScaleType.FIT_CENTER);panel.addView(image,new LinearLayout.LayoutParams(-1,dp(180)));}panel.addView(text(a.name,15,true));panel.addView(muted(size413(a.bytes.length),12));EditText caption=new EditText(this);styleInput(caption);caption.setHint("Подпись (необязательно)");caption.setFilters(new InputFilter[]{new InputFilter.LengthFilter(500)});caption.setText(a.caption);panel.addView(caption);AlertDialog dialog=dialog4().setTitle(files.size()>1?"Вложение "+(index+1)+" из "+files.size():"Отправить вложение?").setView(panel).setNegativeButton("Отмена",null).setPositiveButton("Отправить",null).create();dialog.setOnShowListener(v->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(x->{a.caption=caption.getText().toString().trim();dialog.dismiss();sendAttachmentUI413(account,room,a,chatReply414,()->previewAttachments413(account,room,files,index+1));}));dialog.show();}
    private com.google.android.gms.tasks.Task<Void> commitChat413(String room,String account,DocumentReference msg,Map<String,Object> data,Map<String,Object> summary,Attachment413 attachment){return commitChat413(room,account,msg,data,summary,attachment,null);}
    private com.google.android.gms.tasks.Task<Void> commitChat413(String room,String account,DocumentReference msg,Map<String,Object> data,Map<String,Object> summary,Attachment413 attachment,TransferState4214 transfer){final long soundSession=MagicChatSound493.token(account,room);final boolean soundSilent=Boolean.TRUE.equals(data.get("silent4215"));com.google.android.gms.tasks.Task<Void> commit=resetRef413(room).get(Source.SERVER).continueWithTask(t->{if(transfer!=null&&transfer.cancelled)throw new java.util.concurrent.CancellationException();if(!t.isSuccessful())throw t.getException();if(!account.equals(uid48)||!cloudAllowed48)throw new IllegalStateException("account");DocumentSnapshot reset=t.getResult();if(Boolean.TRUE.equals(reset.getBoolean("clearing")))throw new IllegalStateException("Чат очищается");String epoch=reset.getString("epoch");if(epoch!=null)data.put("epoch413",epoch);WriteBatch b=db48.batch();b.set(msg,data);b.set(chatRef411(room),summary);if(attachment!=null){for(int i=0,offset=0;offset<attachment.bytes.length;i++,offset+=PART413){Map<String,Object> chunk=new HashMap<>();chunk.put("messageId",msg.getId());chunk.put("index",i);chunk.put("bytes",Blob.fromBytes(Arrays.copyOfRange(attachment.bytes,offset,Math.min(attachment.bytes.length,offset+PART413))));b.set(chatRef411(room).collection("files413").document(msg.getId()+"_"+i),chunk);}}if(transfer!=null){transfer.submitted=true;transfer.dialog.setMessage("Передача в Firestore…\n"+transfer.detail+"\nОжидание подтверждения сервера. Процент передачи недоступен.");transfer.dialog.getButton(DialogInterface.BUTTON_NEGATIVE).setEnabled(false);}return b.commit();});commit.addOnSuccessListener(v->{if(!paused473&&activeRoom413(account,room))MagicChatSound493.sent(this,account,room,soundSession,soundSilent);});return commit;}
    private void sendAttachmentUI413(String account,String room,Attachment413 a,DocumentSnapshot quote,Runnable next){if(!activeRoom413(account,room))return;DocumentReference msg=chatRef411(room).collection("messages").document();if(!a.sendId.isEmpty())msg=chatRef411(room).collection("messages").document(a.sendId);else a.sendId=msg.getId();final DocumentReference target=msg;Map<String,Object> data=new HashMap<>();data.put("sender",account);data.put("name",cloudOwner48?"Владелец":chatOwnName411);data.put("text",a.kind.equals("photo")?"Фотография":"Документ: "+a.name);data.put("at",FieldValue.serverTimestamp());if(quote!=null&&quote.getString("text")!=null){String q=quote.getString("text");if(!q.isEmpty()){data.put("replyId",quote.getId());data.put("replyText",q.substring(0,Math.min(180,q.length())));}}Map<String,Object> summary=new HashMap<>(data);summary.put("messageId",msg.getId());data.put("fileKind413",a.kind);data.put("fileName413",a.name);data.put("fileMime413",a.mime);data.put("fileSize413",a.bytes.length);data.put("fileParts413",(a.bytes.length+PART413-1)/PART413);if(a.thumb!=null)data.put("fileThumb413",Blob.fromBytes(a.thumb));if(!a.caption.isEmpty())data.put("fileCaption413",a.caption);if(!a.albumId.isEmpty()){data.put("albumId4213",a.albumId);data.put("albumIndex4213",a.albumIndex);data.put("albumCount4213",a.albumCount);}TransferState4214 transfer=new TransferState4214();transfer.detail=a.name+" · "+size413(a.bytes.length)+(a.albumCount>1?" · Фото "+(a.albumIndex+1)+" из "+a.albumCount:"");ProgressDialog p=new ProgressDialog(this);transfer.dialog=p;p.setTitle("Отправка файла");p.setMessage("Проверка соединения…\n"+transfer.detail);p.setIndeterminate(true);p.setCancelable(false);p.setButton(DialogInterface.BUTTON_NEGATIVE,"Отменить",(DialogInterface.OnClickListener)null);p.show();p.getButton(DialogInterface.BUTTON_NEGATIVE).setOnClickListener(v->{if(!transfer.submitted){transfer.cancelled=true;p.dismiss();toast("Отправка отменена");}});commitChat413(room,account,target,data,summary,a,transfer).addOnCompleteListener(t->{if(!isDestroyed()&&!isFinishing())p.dismiss();if(transfer.cancelled)return;if(t.isSuccessful()){ChatPushService413.dispatch(this,account,room,target.getId());if(activeRoom413(account,room)){chatReply414(null);next.run();}}else if(activeRoom413(account,room)&&!isDestroyed()){verifyTransfer4214(account,room,a,quote,next,target);}});}
    private static class TransferState4214 {boolean cancelled,submitted;String detail;ProgressDialog dialog;}
    private void verifyTransfer4214(String account,String room,Attachment413 a,DocumentSnapshot quote,Runnable next,DocumentReference target){if(!activeRoom413(account,room)||isDestroyed()||isFinishing())return;target.get(Source.SERVER).addOnCompleteListener(check->{if(!activeRoom413(account,room)||isDestroyed()||isFinishing())return;if(check.isSuccessful()&&check.getResult().exists()){if(account.equals(check.getResult().getString("sender"))){chatReply414(null);next.run();}else toast("Конфликт идентификатора сообщения");return;}if(!check.isSuccessful()){dialog4().setTitle("Статус отправки неизвестен").setMessage("Сервер недоступен. Повторная отправка возможна только после проверки, чтобы не создать дубликат.").setNegativeButton("Закрыть",null).setPositiveButton("Проверить снова",(d,w)->verifyTransfer4214(account,room,a,quote,next,target)).show();return;}dialog4().setTitle("Не удалось отправить").setMessage("Файл не найден на сервере. Можно повторить отправку. Уже отправленные фотографии сохранены.").setNegativeButton("Отмена",null).setPositiveButton("Повторить",(d,w)->sendAttachmentUI413(account,room,a,quote,next)).show();});}
    private static final class Thumbnail4150 { final Blob blob; final Bitmap bitmap; final int encodedBytes; Thumbnail4150(Blob b,Bitmap m,int size){blob=b;bitmap=m;encodedBytes=size;} }
    private final android.util.LruCache<String,Thumbnail4150> thumbnailCache4150=new android.util.LruCache<String,Thumbnail4150>(8*1024*1024){@Override protected int sizeOf(String key,Thumbnail4150 entry){return entry.bitmap.getAllocationByteCount()+entry.encodedBytes;}};
    private Bitmap thumbnail4150(DocumentSnapshot d,Blob blob){String key=d.getId();Thumbnail4150 cached=thumbnailCache4150.get(key);if(cached!=null&&cached.blob.equals(blob))return cached.bitmap;byte[] bytes=blob.toBytes();Bitmap preview=BitmapFactory.decodeByteArray(bytes,0,bytes.length);if(preview!=null)thumbnailCache4150.put(key,new Thumbnail4150(blob,preview,bytes.length));return preview;}
    private View attachmentRow413(DocumentSnapshot d){LinearLayout box=vertical();int width=richChatWidth4142();box.setLayoutParams(new LinearLayout.LayoutParams(width,-2));Blob thumbnail=d.getBlob("fileThumb413");if(thumbnail!=null){Bitmap preview=thumbnail4150(d,thumbnail);if(preview!=null){ImageView photo=new ImageView(this);photo.setScaleType(ImageView.ScaleType.FIT_CENTER);photo.setImageBitmap(preview);photo.setBackground(shape(darkMode?0xff293e60:0xffe8edf4,12));photo.setClipToOutline(true);int height=Math.max(dp(70),Math.min(dp(260),Math.round(width*(float)preview.getHeight()/Math.max(1,preview.getWidth()))));box.addView(photo,new LinearLayout.LayoutParams(width,height));photo.setOnClickListener(v->openAttachment413(d));photo.setOnLongClickListener(v->{chatMenu414(d);return true;});if("photo".equals(d.getString("fileKind413"))){String photoCaption=d.getString("fileCaption413");if(photoCaption!=null&&!photoCaption.isEmpty())box.addView(text(photoCaption,14,false));box.setOnClickListener(v->openAttachment413(d));box.setOnLongClickListener(v->{chatMenu414(d);return true;});return box;}}}LinearLayout row=horizontal();row.setGravity(Gravity.CENTER_VERTICAL);TextView icon=text("▤",24,true);icon.setTextColor(link456());icon.setGravity(Gravity.CENTER);row.addView(icon,new LinearLayout.LayoutParams(dp(34),dp(42)));LinearLayout labels=vertical();TextView name=text("photo".equals(d.getString("fileKind413"))?"Фотография":d.getString("fileName413"),14,true);name.setMaxLines(2);labels.addView(name);Long size=d.getLong("fileSize413");labels.addView(muted(size413(size==null?0:size)+" · Открыть",11));row.addView(labels,new LinearLayout.LayoutParams(0,-2,1));TextView download=attachmentIcon413("↓","Открыть или сохранить",()->openAttachment413(d));row.addView(download,new LinearLayout.LayoutParams(dp(34),dp(42)));box.addView(row);String caption=d.getString("fileCaption413");if(caption!=null&&!caption.isEmpty())box.addView(text(caption,14,false));box.setOnClickListener(v->openAttachment413(d));row.setOnClickListener(v->openAttachment413(d));box.setOnLongClickListener(v->{chatMenu414(d);return true;});row.setOnLongClickListener(v->{chatMenu414(d);return true;});return box;}
    private File attachmentCache413(String account,String room,DocumentSnapshot d)throws IOException{File dir=new File(getCacheDir(),"mpattachments413/"+sha48(account)+"/"+sha48(room)+"/"+d.getId());if(!dir.exists()&&!dir.mkdirs())throw new IOException();return new File(dir,cleanName413(d.getString("fileName413")));}
    private void loadAttachment413(DocumentSnapshot d,java.util.function.Consumer<File> done){final String room=chatRoom411,account=uid48;if(!activeRoom413(account,room)||roomClearing413||!isAttachment413(d))return;Long expected=d.getLong("fileSize413"),parts=d.getLong("fileParts413");if(expected==null||expected<=0||expected>DOC_MAX413||parts==null||parts<1||parts>10){toast("Повреждённое вложение");return;}ProgressDialog p=new ProgressDialog(this);p.setTitle("Загрузка файла");p.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);p.setMax(parts.intValue());p.setCancelable(false);p.show();new Thread(()->{File f=null;try{DocumentSnapshot live=com.google.android.gms.tasks.Tasks.await(d.getReference().get(Source.SERVER),20,TimeUnit.SECONDS);if(!isAttachment413(live)||!account.equals(uid48))throw new IOException();f=attachmentCache413(account,room,d);if(!f.exists()||f.length()!=expected){File temp=new File(f.getParentFile(),".part_"+UUID.randomUUID());try(OutputStream out=new FileOutputStream(temp)){long total=0;for(int i=0;i<parts;i++){DocumentSnapshot chunk=com.google.android.gms.tasks.Tasks.await(chatRef411(room).collection("files413").document(d.getId()+"_"+i).get(Source.SERVER),25,TimeUnit.SECONDS);Blob blob=chunk.getBlob("bytes");if(blob==null||!d.getId().equals(chunk.getString("messageId"))||!Objects.equals(chunk.getLong("index"),(long)i))throw new IOException();byte[] bytes=blob.toBytes();total+=bytes.length;if(total>expected)throw new IOException();out.write(bytes);final int loaded=i+1;runOnUiThread(()->p.setProgress(loaded));}if(total!=expected)throw new IOException();}catch(Exception e){temp.delete();throw e;}if(!temp.renameTo(f)){temp.delete();throw new IOException();}}final File result=f;runOnUiThread(()->{p.dismiss();if(activeRoom413(account,room))done.accept(result);});}catch(Exception e){runOnUiThread(()->{p.dismiss();if(activeRoom413(account,room))toast("Не удалось загрузить файл");});}}).start();}
    private void openAttachment413(DocumentSnapshot d){if(albumPhoto4213(d)){openAlbum4213(d);return;}loadAttachment413(d,file->{if("photo".equals(d.getString("fileKind413")))photoViewer413(file,d.getString("fileMime413"));else dialog4().setTitle(d.getString("fileName413")).setItems(new String[]{"Открыть","Сохранить на телефон"},(x,i)->{if(i==0)externalAttachment413(file,d.getString("fileMime413"));else saveAttachment413(file,d.getString("fileMime413"));}).show();});}
    private void externalAttachment413(File f,String mime){try{Uri uri=androidx.core.content.FileProvider.getUriForFile(this,getPackageName()+".attachments413",f);Intent i=new Intent(Intent.ACTION_VIEW);i.setDataAndType(uri,mime);i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);i.setClipData(ClipData.newRawUri("file",uri));startActivity(Intent.createChooser(i,"Открыть документ"));}catch(Exception e){toast("Нет приложения для открытия файла");}}
    private void saveAttachment413(File f,String mime){try{saveFile413=f;saveAccount413=uid48;Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType(mime);i.putExtra(Intent.EXTRA_TITLE,f.getName());startActivityForResult(i,SAVE_FILE413);}catch(Exception e){saveFile413=null;toast("Не удалось открыть сохранение");}}
    private void photoViewer413(File f,String mime){Dialog dialog=new HapticDialog4231(this,android.R.style.Theme_Material_NoActionBar);LinearLayout shell=vertical();shell.setBackgroundColor(Color.BLACK);LinearLayout bar=horizontal();TextView back=text("‹",30,true);back.setTextColor(WHITE);back.setGravity(Gravity.CENTER);bar.addView(back,new LinearLayout.LayoutParams(dp(48),dp(48)));back.setOnClickListener(v->dialog.dismiss());TextView name=text("Фотография",17,true);name.setTextColor(WHITE);name.setGravity(Gravity.CENTER_VERTICAL);bar.addView(name,new LinearLayout.LayoutParams(0,dp(48),1));TextView save=text("↓",26,true);save.setTextColor(WHITE);save.setGravity(Gravity.CENTER);bar.addView(save,new LinearLayout.LayoutParams(dp(48),dp(48)));save.setOnClickListener(v->saveAttachment413(f,mime));shell.addView(bar);Bitmap bitmap=BitmapFactory.decodeFile(f.getAbsolutePath());if(bitmap==null){toast("Не удалось открыть фотографию");return;}ZoomPhotoView image=new ZoomPhotoView(this,bitmap);shell.addView(image,new LinearLayout.LayoutParams(-1,0,1));dialog.setContentView(shell);dialog.show();if(dialog.getWindow()!=null)dialog.getWindow().setLayout(-1,-1);}
    private void forwardAttachment413(DocumentSnapshot d){loadAttachment413(d,file->{ArrayList<String> rooms=new ArrayList<>(chatNames411.keySet());String[] names=new String[rooms.size()];for(int i=0;i<names.length;i++)names[i]=chatNames411.get(rooms.get(i));final String account=uid48;dialog4().setTitle("Переслать в чат").setItems(names,(x,i)->{if(!chatOpen411()||!account.equals(uid48))return;try{Attachment413 a=new Attachment413();a.kind=d.getString("fileKind413");a.name=d.getString("fileName413");a.mime=d.getString("fileMime413");a.caption=d.getString("fileCaption413")==null?"":d.getString("fileCaption413");a.bytes=java.nio.file.Files.readAllBytes(file.toPath());Blob thumb=d.getBlob("fileThumb413");a.thumb=thumb==null?null:thumb.toBytes();openChatRoom411(rooms.get(i));sendAttachmentUI413(account,rooms.get(i),a,null,()->{});}catch(Exception e){toast("Не удалось переслать файл");}}).show();});}
    private JSONArray quickData422(android.content.SharedPreferences p){try{return new JSONArray(p.getString("quick421","[]"));}catch(Exception e){return new JSONArray();}}
    private String quickText422(JSONArray data,int index){JSONObject o=data.optJSONObject(index);return o==null?data.optString(index):o.optString("body");}
    private String quickName422(JSONArray data,int index){JSONObject o=data.optJSONObject(index);return o==null?quickText422(data,index):o.optString("name",quickText422(data,index));}
    private void quickReplies421(String room){
        final String account=uid48;final android.content.SharedPreferences prefs=chatPrefs411();final JSONArray data=quickData422(prefs);
        LinearLayout panel=vertical();panel.setPadding(dp(16),dp(8),dp(16),dp(8));EditText search=new EditText(this);styleInput(search);search.setSingleLine(true);search.setHint("Поиск шаблонов");panel.addView(search);
        ScrollView scroll=new ScrollView(this);LinearLayout rows=vertical();scroll.addView(rows);panel.addView(scroll,new LinearLayout.LayoutParams(-1,dp(300)));
        AlertDialog d=dialog4().setTitle("Быстрые ответы").setView(panel).setNegativeButton("Закрыть",null).setPositiveButton("Добавить",(x,y)->editQuick422(room,account,prefs,data,-1)).create();
        Runnable render=()->{rows.removeAllViews();String filter=search.getText().toString().trim().toLowerCase(java.util.Locale.ROOT);for(int i=0;i<data.length();i++){final int index=i;String name=quickName422(data,i),body=quickText422(data,i);JSONObject o=data.optJSONObject(i);String shortcut=o==null?"":o.optString("shortcut");if(!(name+" "+body+" "+shortcut).toLowerCase(java.util.Locale.ROOT).contains(filter))continue;LinearLayout row=horizontal();row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(4),dp(8),dp(4),dp(8));LinearLayout labels=vertical();labels.addView(text(name,15,true));TextView desc=muted(body,13);desc.setMaxLines(2);desc.setEllipsize(android.text.TextUtils.TruncateAt.END);labels.addView(desc);if(!shortcut.isEmpty())labels.addView(muted(shortcut,12));row.addView(labels,new LinearLayout.LayoutParams(0,-2,1));labels.setOnClickListener(v->{if(activeRoom413(account,room)){insertQuick422(body);d.dismiss();}});TextView more=text("⋯",22,true);more.setGravity(Gravity.CENTER);row.addView(more,new LinearLayout.LayoutParams(dp(44),dp(44)));more.setOnClickListener(v->dialog4().setTitle(name).setItems(new String[]{"Редактировать","Переместить вверх","Переместить вниз","Удалить"},(z,k)->{if(!activeRoom413(account,room))return;if(k==0){d.dismiss();editQuick422(room,account,prefs,data,index);return;}if(k==3)data.remove(index);else{int target=index+(k==1?-1:1);if(target>=0&&target<data.length())try{Object old=data.get(index);data.put(index,data.get(target));data.put(target,old);}catch(Exception ignored){}}prefs.edit().putString("quick421",data.toString()).apply();d.dismiss();quickReplies421(room);}).show());rows.addView(row);View line=new View(this);line.setBackgroundColor(darkMode?0xff303946:0xffe2e8f0);rows.addView(line,new LinearLayout.LayoutParams(-1,dp(1)));}if(rows.getChildCount()==0)rows.addView(muted("Нет шаблонов",14));};
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence x,int st,int c,int a){}public void onTextChanged(CharSequence x,int st,int b,int c){render.run();}public void afterTextChanged(Editable e){}});render.run();d.show();
    }
    private void insertQuick422(String body){if(chatInput411==null)return;int a=chatInput411.getSelectionStart(),b=chatInput411.getSelectionEnd();int start=a<0?chatInput411.length():Math.min(a,b<0?a:b),end=b<0?start:Math.max(a,b);chatInput411.getText().replace(start,end,body);}
    private void editQuick422(String room,String account,android.content.SharedPreferences p,JSONArray data,int index){
        LinearLayout panel=vertical();panel.setPadding(dp(16),dp(8),dp(16),dp(8));EditText name=new EditText(this),shortcut=new EditText(this),body=new EditText(this);for(EditText field:new EditText[]{name,shortcut,body}){styleInput(field);panel.addView(field);}name.setHint("Название");name.setSingleLine(true);name.setFilters(new InputFilter[]{new InputFilter.LengthFilter(80)});shortcut.setHint("Сокращение, например /готово");shortcut.setSingleLine(true);shortcut.setFilters(new InputFilter[]{new InputFilter.LengthFilter(40)});body.setHint("Текст ответа");body.setMinLines(3);body.setFilters(new InputFilter[]{new InputFilter.LengthFilter(4000)});if(index>=0){name.setText(quickName422(data,index));body.setText(quickText422(data,index));JSONObject old=data.optJSONObject(index);if(old!=null)shortcut.setText(old.optString("shortcut"));}AlertDialog dialog=dialog4().setTitle("Шаблон ответа").setView(panel).setNegativeButton("Отмена",null).setPositiveButton("Сохранить",null).create();dialog.show();dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{if(!activeRoom413(account,room)){dialog.dismiss();return;}String n=name.getText().toString().trim(),q=shortcut.getText().toString().trim(),t=body.getText().toString().trim();if(n.isEmpty()||t.isEmpty()){toast("Укажите название и текст");return;}if(!q.isEmpty()&&!q.matches("/[\\p{L}\\p{N}_-]{1,39}")){toast("Сокращение: /слово без пробелов");return;}for(int i=0;i<data.length();i++){JSONObject o=data.optJSONObject(i);if(i!=index&&o!=null&&!q.isEmpty()&&q.equalsIgnoreCase(o.optString("shortcut"))){toast("Сокращение уже используется");return;}}try{JSONObject o=new JSONObject();o.put("name",n);o.put("shortcut",q);o.put("body",t);if(index<0)data.put(o);else data.put(index,o);p.edit().putString("quick421",data.toString()).apply();dialog.dismiss();quickReplies421(room);}catch(Exception e){toast("Не удалось сохранить шаблон");}});
    }
    private boolean expandQuick422(String body){if(!body.startsWith("/")||chatInput411==null)return false;JSONArray data=quickData422(chatPrefs411());for(int i=0;i<data.length();i++){JSONObject o=data.optJSONObject(i);if(o!=null&&body.equalsIgnoreCase(o.optString("shortcut"))){chatInput411.setText(o.optString("body"));chatInput411.setSelection(chatInput411.length());return true;}}return false;}
    private int appearanceValue422(String field,String room,int fallback){android.content.SharedPreferences p=chatPrefs411();return p.getInt(field+"_"+room,p.getInt(field+"_global",fallback));}
    private android.graphics.drawable.Drawable wallpaper422(int mode){return mode==1?new android.graphics.drawable.ColorDrawable(darkMode?0xff15191f:0xffedf1f7):MagicChatAppearance.wallpaper(getResources().getDisplayMetrics().density,darkMode);}
    private void applyAppearance422(String room){if(chatScroll411!=null&&chatScroll411.getParent() instanceof FrameLayout)((FrameLayout)chatScroll411.getParent()).setBackground(wallpaper422(appearanceValue422("wall422",room,0)));drawChatMessages411(false);}
    private void appearance421(String room){final String account=uid48;final android.content.SharedPreferences prefs=chatPrefs411();LinearLayout panel=vertical();panel.setPadding(dp(16),dp(8),dp(16),dp(8));LinearLayout preview=vertical();preview.setPadding(dp(10),dp(10),dp(10),dp(10));TextView incoming=text("Заказ готов?",15,false),outgoing=text("Да, всё проверил.",15,false);for(TextView t:new TextView[]{incoming,outgoing}){t.setPadding(dp(12),dp(8),dp(12),dp(8));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);lp.gravity=t==incoming?Gravity.LEFT:Gravity.RIGHT;lp.bottomMargin=dp(5);preview.addView(t,lp);}panel.addView(preview);panel.addView(text("Цвет исходящих сообщений",14,true));RadioGroup colors=new RadioGroup(this);String[] names={"Стандартный Magic Design","Синий","Зелёный","Фиолетовый"};for(int i=0;i<names.length;i++){RadioButton rb=new RadioButton(this);rb.setText(names[i]);rb.setTextColor(DARK);rb.setId(i+120);colors.addView(rb);}colors.check(120+Math.max(0,Math.min(3,appearanceValue422("color421",room,0))));panel.addView(colors);RadioGroup walls=new RadioGroup(this);walls.setOrientation(LinearLayout.HORIZONTAL);for(int i=0;i<2;i++){RadioButton rb=new RadioButton(this);rb.setText(i==0?"Magic Pattern":"Однотонный");rb.setTextColor(DARK);rb.setId(130+i);walls.addView(rb);}walls.check(130+Math.max(0,Math.min(1,appearanceValue422("wall422",room,0))));panel.addView(walls);TextView size=text("Размер текста",14,true);panel.addView(size);SeekBar font=new SeekBar(this);font.setMax(8);font.setProgress(Math.max(0,Math.min(8,appearanceValue422("font421",room,15)-12)));panel.addView(font);CheckBox all=new CheckBox(this);all.setText("Применить ко всем чатам");all.setTextColor(DARK);panel.addView(all);Runnable refresh=()->{int c=colors.getCheckedRadioButtonId()-120;int[] palette=darkMode?new int[]{0xff246195,0xff246195,0xff315b49,0xff634c83}:new int[]{0xffd9edff,0xffd9edff,0xffd4efdf,0xffebddf9};preview.setBackground(wallpaper422(walls.getCheckedRadioButtonId()-130));incoming.setBackground(shape(surface,14));outgoing.setBackground(shape(palette[Math.max(0,Math.min(3,c))],14));incoming.setTextColor(DARK);outgoing.setTextColor(darkMode?WHITE:0xff17212b);incoming.setTextSize(12+font.getProgress());outgoing.setTextSize(12+font.getProgress());size.setText("Размер текста: "+(12+font.getProgress())+" sp");};colors.setOnCheckedChangeListener((g,id)->refresh.run());walls.setOnCheckedChangeListener((g,id)->refresh.run());font.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar b,int n,boolean user){refresh.run();}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}});refresh.run();ScrollView scroll=new ScrollView(this);scroll.addView(panel);dialog4().setTitle("Оформление переписки").setView(scroll).setNegativeButton("Отмена",null).setNeutralButton("Сброс",(d,i)->{if(activeRoom413(account,room)){android.content.SharedPreferences.Editor e=prefs.edit();for(String field:new String[]{"color421","font421","wall422"}){if(all.isChecked()){for(String key:prefs.getAll().keySet())if(key.startsWith(field+"_"))e.remove(key);}else e.putInt(field+"_"+room,field.equals("font421")?15:0);}e.apply();applyAppearance422(room);}}).setPositiveButton("Применить",(d,i)->{if(activeRoom413(account,room)){android.content.SharedPreferences.Editor e=prefs.edit();if(all.isChecked()){for(String key:prefs.getAll().keySet())if(key.startsWith("color421_")||key.startsWith("font421_")||key.startsWith("wall422_"))e.remove(key);}String suffix=all.isChecked()?"global":room;e.putInt("color421_"+suffix,colors.getCheckedRadioButtonId()-120).putInt("font421_"+suffix,12+font.getProgress()).putInt("wall422_"+suffix,walls.getCheckedRadioButtonId()-130).apply();applyAppearance422(room);}}).show();}
    private void notificationSettings421(String room){final String account=uid48;final android.content.SharedPreferences prefs=getSharedPreferences("chatNotify421",MODE_PRIVATE);final String key=account+":"+room;LinearLayout panel=vertical();panel.setPadding(dp(16),dp(8),dp(16),dp(8));long until=prefs.getLong(key,0);String current=until==Long.MAX_VALUE?"Навсегда":until>System.currentTimeMillis()?"До "+formatDate(new Date(until),"dd.MM HH:mm"):"Включены";panel.addView(text("Состояние: "+current,14,true));String[] labels={"Без изменений","Включить","Отключить на 1 час","Отключить на 8 часов","Отключить на 2 дня","Отключить навсегда"};Spinner mute=new Spinner(this);mute.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,labels));panel.addView(mute);CheckBox sound=new CheckBox(this);sound.setText("Звук в чате и уведомлениях");sound.setTextColor(DARK);sound.setChecked(prefs.getBoolean(key+":sound",true));panel.addView(sound);
        TextView soundVolume496=text("Громкость звуков в чате: "+MagicChatSound493.volume496(this,account)+"%",14,true);panel.addView(soundVolume496);
        SeekBar volume496=new SeekBar(this);volume496.setMax(100);volume496.setProgress(MagicChatSound493.volume496(this,account));volume496.setContentDescription("Громкость звуков в открытых чатах");volume496.setProgressTintList(android.content.res.ColorStateList.valueOf(link456()));volume496.setThumbTintList(android.content.res.ColorStateList.valueOf(link456()));panel.addView(volume496);
        volume496.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}public void onProgressChanged(SeekBar b,int progress,boolean user){soundVolume496.setText("Громкость звуков в чате: "+progress+"%");}});
        panel.addView(muted("Для всех чатов этого аккаунта. 0% — без щелчков. Обычные уведомления не изменяются.",12));
        CheckBox vibration=new CheckBox(this);vibration.setText("Вибрация");vibration.setTextColor(DARK);vibration.setChecked(prefs.getBoolean(key+":vibration",true));panel.addView(vibration);CheckBox preview=new CheckBox(this);preview.setText("Предпросмотр сообщения");preview.setTextColor(DARK);preview.setChecked(prefs.getBoolean(key+":preview",true));panel.addView(preview);ScrollView settingsScroll496=new ScrollView(this);settingsScroll496.addView(panel);dialog4().setTitle("Уведомления чата").setView(settingsScroll496).setNegativeButton("Отмена",null).setPositiveButton("Сохранить",(d,i)->{if(!activeRoom413(account,room))return;android.content.SharedPreferences.Editor e=prefs.edit();long[] times={0,0,3600000L,28800000L,172800000L,Long.MAX_VALUE};int pick=mute.getSelectedItemPosition();if(pick>0)e.putLong(key,pick==1?0:pick==5?Long.MAX_VALUE:System.currentTimeMillis()+times[pick]);MagicChatSound493.setVolume496(this,account,volume496.getProgress());e.putBoolean(key+":sound",sound.isChecked()).putBoolean(key+":vibration",vibration.isChecked()).putBoolean(key+":preview",preview.isChecked()).apply();drawChatMessages411(false);}).show();}
    private void roomMenu413(String room){ArrayList<String> actions=new ArrayList<>(Arrays.asList("Общие материалы","Быстрые ответы","Оформление переписки","Уведомления чата","Корзина сообщений"));if(groupRoom4217(room)){actions.add("Участники группы");if(cloudOwner48){actions.add("Управление группой");actions.add("Пересоздать чат");}}else if(cloudOwner48){actions.add("Отправить последнюю установленную версию");actions.add("Пересоздать чат");}actions.add("Отметить всё прочитанным");final String account=uid48;chatActionMenu415(actions,i->{if(!chatOpen411()||!account.equals(uid48)||!room.equals(chatRoom411))return;if(i==actions.size()-1){markAllRead4218(room);return;}if(i==0)shared420(room);else if(i==1)quickReplies421(room);else if(i==2)appearance421(room);else if(i==3)notificationSettings421(room);else if(i==4)openTrash4216(room);else if(groupRoom4217(room)){if(i==5)groupInfo4217(room);else if(cloudOwner48&&i==6)editGroup4217(room);else if(cloudOwner48&&i==7)confirmClear413(room);}else if(cloudOwner48&&i==5)shareApp182();else if(cloudOwner48&&i==6)confirmClear413(room);});}
    private static final int SHARE_STORAGE184=8184;
    private void shareApp182(){
        if(!chatOpen411()||!cloudOwner48||!cloudAllowed48)return;
        if(android.os.Build.VERSION.SDK_INT<29&&checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)!=android.content.pm.PackageManager.PERMISSION_GRANTED){
            requestPermissions(new String[]{android.Manifest.permission.WRITE_EXTERNAL_STORAGE},SHARE_STORAGE184);return;
        }
        final String account=uid48;final Uri[] saved={null};
        runUpdate416("Сохранение установочного ZIP в Загрузки",(u,a,p)->{
            File f=u.shareInstalled(a,n->p.set(n*90/100));
            try{u.guard(a);saved[0]=MagicPublicShare.save(this,f);p.set(100);return null;}
            finally{f.delete();File parent=f.getParentFile();if(parent!=null)parent.delete();}
        },unused->{if(!ownerAlive413(account)||!chatOpen411()||saved[0]==null)return;openPublicShare184(saved[0]);});
    }
    private void openPublicShare184(Uri uri){
        try{
            Intent i=new Intent(Intent.ACTION_SEND);i.setType(MagicPublicShare.MIME);i.putExtra(Intent.EXTRA_STREAM,uri);
            ClipData clip=ClipData.newUri(getContentResolver(),"Установщик Мастер PRO",uri);
            i.setClipData(clip);i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            Intent chooser=Intent.createChooser(i,"Отправить скачанный ZIP мастеру");chooser.setClipData(clip);chooser.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(chooser);toast("ZIP сохранён в Загрузки");
        }catch(Exception e){log36("shareApp184",e);dialog4().setTitle("ZIP сохранён в Загрузки").setMessage("Не удалось открыть меню отправки. Откройте Загрузки и отправьте сохранённый ZIP через меню файла.").setPositiveButton("Открыть Загрузки",(d,w)->{try{startActivity(new Intent(android.app.DownloadManager.ACTION_VIEW_DOWNLOADS));}catch(Exception ignored){toast("Откройте Загрузки в файловом менеджере");}}).setNegativeButton("Закрыть",null).show();}
    }

    
    private void watchReset413(String room){roomClearing413=false;seenEpoch413=chatPrefs411().getString("resetEpoch413_"+room,"");final String account=uid48;resetWatch413=resetRef413(room).addSnapshotListener(MetadataChanges.INCLUDE,(d,e)->{if(e!=null||d==null||d.getMetadata().isFromCache()||!activeRoom413(account,room))return;String epoch=d.getString("epoch");boolean clearing=Boolean.TRUE.equals(d.getBoolean("clearing"));boolean resetChanged181=epoch!=null&&!epoch.equals(seenEpoch413);if(resetChanged181){sttReset491();unreadSince188=-1;cancelChatScroll190();seenEpoch413=epoch;chatPrefs411().edit().putString("resetEpoch413_"+room,epoch).remove(chatDraftKey414(room)).remove(room).apply();refreshUnreadWatch4273(room);chatBadge411();chatReply414(null);if(chatInput411!=null)chatInput411.setText("");deleteCacheTree413(new File(getCacheDir(),"mpattachments413/"+sha48(account)+"/"+sha48(room)));}boolean wasClearing=roomClearing413;roomClearing413=clearing;if(clearing||wasClearing||resetChanged181){beginChatSound493(room);if(!clearing&&chatSnapshot411!=null)observeChatSound493(account,room,chatSnapshot411);}refreshPins188(account,room,epoch,clearing);if(clearing){if(previewDialog420!=null)previewDialog420.dismiss();selected420.clear();updateSelection420();publishStatus420("");hideEmoji189();jumpRequest188++;target188="";history4176.cancelSearch();finishVoice412(false);if(room.equals(voiceRoom4212))stopVoicePlayer412();}else if((wasClearing||resetChanged181)&&!latestPage188())latestChat4176();if(chatInput411!=null)chatInput411.setEnabled(!clearing&&!voiceStarted193);if(voiceButton412!=null)voiceButton412.setEnabled(!clearing);if(clearing&&chatState411!=null)chatState411.setText("Чат очищается владельцем");});}
    private void deleteCacheTree413(File file){if(file.isDirectory()){File[] children=file.listFiles();if(children!=null)for(File child:children)deleteCacheTree413(child);}file.delete();}
    private void confirmClear413(String room){if(!cloudOwner48||cleaning413)return;if(storageScan413){toast("Дождитесь окончания расчёта");return;}dialog4().setTitle("Пересоздать чат?").setMessage("Вся переписка, фото, документы и голосовые будут удалены из облака у всех участников. Заказы и финансы не затронуты. Сохранённые вне приложения копии останутся. Отменить очистку нельзя.").setNegativeButton("Отмена",null).setPositiveButton("Пересоздать",(d,w)->beginClear413(room)).show();}
    private void beginClear413(String room){if(!cloudOwner48||cleaning413)return;cleaning413=true;final String account=uid48;ProgressDialog p=ProgressDialog.show(this,null,"Очистка чата…",true,false);DocumentReference lock=resetRef413(room);db48.runTransaction(tx->{DocumentSnapshot old=tx.get(lock);if(Boolean.TRUE.equals(old.getBoolean("clearing")))return old.getString("epoch");String epoch=UUID.randomUUID().toString();Map<String,Object> state=new HashMap<>();state.put("epoch",epoch);state.put("clearing",true);tx.set(lock,state);return epoch;}).addOnCompleteListener(t->{if(!t.isSuccessful()||!ownerAlive413(account)){finishClear413(p,false,room);return;}clearPages413(account,room,t.getResult(),0,p);});}
    private final String[] CLEAR_COLLECTIONS413={"files413","messages","receipts","pushClaims413","pins188","activity420"};
    private void clearPages413(String account,String room,String epoch,int stage,ProgressDialog p){if(!ownerAlive413(account)){finishClear413(p,false,room);return;}DocumentReference ref=chatRef411(room);if(stage>=CLEAR_COLLECTIONS413.length){WriteBatch end=db48.batch();end.delete(ref);end.update(resetRef413(room),"clearing",false);end.commit().addOnCompleteListener(t->finishClear413(p,t.isSuccessful(),room));return;}ref.collection(CLEAR_COLLECTIONS413[stage]).limit(stage<2?5:20).get(Source.SERVER).addOnCompleteListener(t->{if(!t.isSuccessful()||!ownerAlive413(account)){finishClear413(p,false,room);return;}if(t.getResult().isEmpty()){clearPages413(account,room,epoch,stage+1,p);return;}WriteBatch b=db48.batch();for(DocumentSnapshot d:t.getResult().getDocuments())b.delete(d.getReference());b.commit().addOnCompleteListener(w->{if(!w.isSuccessful()){finishClear413(p,false,room);return;}clearPages413(account,room,epoch,stage,p);});});}
    private void finishClear413(ProgressDialog p,boolean ok,String room){cleaning413=false;p.dismiss();if(!isDestroyed()){if(ok){storageResult432=null;storageTime432=0;toast("Чат пересоздан. Место освобождено.");if(chatOpen411()&&room.equals(chatRoom411))openChatRoom411(room);if(storageCurrent432(uid48))scanStorage413();}else dialog4().setTitle("Очистка не завершена").setMessage("Если чат заблокирован, повторите пересоздание после восстановления сети или суточного лимита Firebase. Уже удалённые данные не восстановятся.").setPositiveButton("Хорошо",null).show();}}
    private void storageRooms413(){if(!cloudOwner48)return;final String account=uid48;db48.collection("users").get(Source.SERVER).addOnCompleteListener(t->{if(!ownerAlive413(account))return;if(!t.isSuccessful()){toast("Не удалось получить чаты");return;}ArrayList<String> ids=new ArrayList<>(),names=new ArrayList<>();ids.add("team");names.add("Общий чат команды");for(DocumentSnapshot u:t.getResult().getDocuments())if("master".equals(u.getString("role"))){ids.add(u.getId());names.add(masterName495(u));}dialog4().setTitle("Выберите чат для очистки").setItems(names.toArray(new String[0]),(d,i)->confirmClear413(ids.get(i))).show();});}
    private static final long STORAGE_LIMIT432=1073741824L;
    private static final int[] STORAGE_COLORS432={0xff3478d5,0xffe4ab51,0xff36a287,0xff9676c9};
    private static final String[] STORAGE_LABELS432={"Фотографии","Документы","Голосовые","Сообщения"};
    private static final class StorageRoom432 {
        final String id,name; final long[] sizes=new long[4];
        StorageRoom432(String id,String name){this.id=id;this.name=name;}
        long total(){long n=0;for(long v:sizes)n+=v;return n;}
    }
    private LinearLayout storagePanel432;
    private String storageAccount432="";
    private ArrayList<StorageRoom432> storageResult432;
    private long storageTime432;
    private boolean storageCurrent432(String account){return ownerAlive413(account)&&"Настройки".equals(page)&&"Облачное хранилище".equals(settings39)&&storagePanel432!=null;}
    private String storageSize432(long n){return n>=1048576?String.format(new Locale("ru","RU"),"%.1f МиБ",n/1048576d):size413(n);}
    private View storageBar432(long[] values,long capacity,int height){
        View bar=new View(this){final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);final RectF bounds=new RectF();final Path clip=new Path();
            @Override protected void onDraw(Canvas c){super.onDraw(c);float w=getWidth(),h=getHeight();bounds.set(0,0,w,h);clip.reset();clip.addRoundRect(bounds,h/2,h/2,Path.Direction.CW);int save=c.save();c.clipPath(clip);paint.setColor(darkMode?0xff394353:0xffe4e9f1);c.drawRect(bounds,paint);float x=0;for(int i=0;i<values.length;i++){float next=Math.min(w,x+(float)(w*(double)values[i]/Math.max(1L,capacity)));paint.setColor(STORAGE_COLORS432[i%4]);c.drawRect(x,0,next,h,paint);x=next;}c.restoreToCount(save);}
        };bar.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(height)));return bar;
    }
    private void storageLegend432(LinearLayout parent,String label,String value,int color){LinearLayout r=horizontal();r.setPadding(0,dp(5),0,dp(5));View dot=new View(this);dot.setBackground(shape(color,3));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(11),dp(11));p.rightMargin=dp(10);r.addView(dot,p);r.addView(text(label,14,false),new LinearLayout.LayoutParams(0,-2,1));r.addView(text(value,14,true));parent.addView(r);}
    private void storageScreen413(){
        storagePanel432=vertical();content.addView(storagePanel432);storageInfo413=muted("",12);
        if(!uid48.equals(storageAccount432)){storageResult432=null;storageAccount432=uid48;storageTime432=0;}
        drawStorage432(storageScan413?"Расчёт…":"");
    }
    private void drawStorage432(String status){
        if(!storageCurrent432(uid48))return;
        LinearLayout panel=storagePanel432;panel.removeAllViews();LinearLayout top=card(panel);pearl496(top);top.addView(muted("Использовано перепиской",13));
        long[] sums=new long[4];long total=0;boolean known=storageResult432!=null;
        if(known)for(StorageRoom432 r:storageResult432){for(int i=0;i<4;i++)sums[i]+=r.sizes[i];total+=r.total();}
        LinearLayout heading=horizontal();TextView amount=text(known?storageSize432(total):"—",32,true);amount.setTextColor(BLUE);heading.setGravity(Gravity.CENTER_VERTICAL);heading.addView(amount,new LinearLayout.LayoutParams(0,-2,1));heading.addView(muted("из 1 ГиБ",13));top.addView(heading);
        top.addView(storageBar432(sums,STORAGE_LIMIT432,10));for(int i:new int[]{0,2,1,3})storageLegend432(top,STORAGE_LABELS432[i],known?storageSize432(sums[i]):"—",STORAGE_COLORS432[i]);
        storageLegend432(top,"Активный APK (по метаданным)",updateMeta416==null?"Не проверен / отсутствует":storageSize432(updateMeta416.size),0xff24a477);storageLegend432(top,"Переписка + известный APK",known?storageSize432(total+(updateMeta416==null?0:updateMeta416.size)):"—",BLUE);
        if(known){double percent=100d*total/STORAGE_LIMIT432;TextView note=muted(percent>=90?"90%+: ограничение новых вложений":percent>=85?"Рекомендуется очистить чаты":percent>=70?"Предупреждение о заполнении": "Занято по оценке: "+(percent>0&&percent<0.1?"менее 0,1%":String.format(new Locale("ru","RU"),"%.1f%%",percent)),12);if(percent>=70)note.setTextColor(RED);top.addView(note);}
        storageInfo413=muted(status.isEmpty()?(known?"Обновлено: "+new java.text.SimpleDateFormat("dd.MM HH:mm",new Locale("ru","RU")).format(new Date(storageTime432)):"Нажмите «Обновить», чтобы рассчитать объём."):status,12);top.addView(storageInfo413);
        Button refresh=action453(storageScan413?"Расчёт…":"↻ Обновить статистику",()->scanStorage413());refresh.setGravity(Gravity.CENTER);refresh.setEnabled(!storageScan413&&!cleaning413);top.addView(refresh);
        panel.addView(text("Использование по чатам",18,true));LinearLayout list=card(panel);
        if(!known||storageResult432.isEmpty())list.addView(muted(known?"Чатов нет":"Статистика появится после расчёта",13));
        else{ArrayList<StorageRoom432> sorted=new ArrayList<>(storageResult432);sorted.sort((a,b)->Long.compare(b.total(),a.total()));for(int j=0;j<sorted.size();j++){StorageRoom432 room=sorted.get(j);if(j>0)line452(list);LinearLayout row=horizontal();row.setPadding(0,dp(4),0,dp(4));row.setGravity(Gravity.CENTER_VERTICAL);TextView avatar=new TextView(this);avatar.setText("team".equals(room.id)?"":room.name.isEmpty()?"?":room.name.substring(0,1).toUpperCase(new Locale("ru","RU")));avatar.setTextSize(20);avatar.setGravity(Gravity.CENTER);avatar.setTextColor(link456());avatar.setBackground(shape(soft455(0),24));LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(dp(44),dp(44));ap.rightMargin=dp(12);if("team".equals(room.id)){FrameLayout group=new FrameLayout(this);group.setBackground(shape(soft455(0),22));group.addView(new TeamIcon498(2,link456()),new FrameLayout.LayoutParams(dp(24),dp(24),Gravity.CENTER));row.addView(group,ap);}else row.addView(avatar,ap);LinearLayout labels=vertical();LinearLayout title=horizontal();TextView n=text(room.name,15,true);n.setMaxLines(1);n.setEllipsize(android.text.TextUtils.TruncateAt.END);title.addView(n,new LinearLayout.LayoutParams(0,-2,1));title.addView(text(storageSize432(room.total()),13,true));labels.addView(title);labels.addView(storageBar432(new long[]{room.total()},Math.max(1,total),5));row.addView(labels,new LinearLayout.LayoutParams(0,-2,1));TextView arrow=new TextView(this);arrow.setText("›");arrow.setTextSize(24);arrow.setTextColor(MUTED);arrow.setPadding(dp(10),0,0,0);row.addView(arrow);list.addView(row);row.setOnClickListener(v->storageRoomDetail432(room));arrow.setOnClickListener(v->storageRoomDetail432(room));}}
        LinearLayout actions=card(panel);Button clean=action453("Очистка переписок ›",()->storageRooms413());clean.setEnabled(!storageScan413&&!cleaning413);clean.setTextColor(RED);actions.addView(clean);actions.addView(muted("Заказы, клиенты и финансы не затрагиваются.",12));panel.addView(muted("Firebase Spark · Бесплатный тариф\nОценка переписки и известного активного APK, без остальных коллекций, индексов и возможных остатков загрузок. Точный объём — в Firebase Console. Расчёт расходует лимит чтений.",11));
    }
    private void storageRoomDetail432(StorageRoom432 r){if(!storageCurrent432(uid48))return;LinearLayout p=vertical();p.setPadding(dp(20),dp(8),dp(20),dp(8));p.addView(text(storageSize432(r.total()),26,true));p.addView(storageBar432(r.sizes,Math.max(1,r.total()),12));for(int i:new int[]{0,2,1,3})storageLegend432(p,STORAGE_LABELS432[i],storageSize432(r.sizes[i]),STORAGE_COLORS432[i]);dialog4().setTitle(r.name).setView(p).setNegativeButton("Закрыть",null).setPositiveButton("Пересоздать чат",(d,w)->confirmClear413(r.id)).show();}
    private void scanStorage413(){
        if(!cloudOwner48||storageScan413||cleaning413||!storageCurrent432(uid48))return;storageScan413=true;final String account=uid48;drawStorage432("Расчёт… используется лимит чтений.");
        new Thread(()->{ArrayList<StorageRoom432> result=new ArrayList<>();String error=null;try{
            QuerySnapshot users=com.google.android.gms.tasks.Tasks.await(db48.collection("users").get(Source.SERVER),30,TimeUnit.SECONDS);result.add(new StorageRoom432("team","Общий чат команды"));for(DocumentSnapshot u:users.getDocuments())if("master".equals(u.getString("role")))result.add(new StorageRoom432(u.getId(),masterName495(u)));
            QuerySnapshot groups=com.google.android.gms.tasks.Tasks.await(db48.collection("workGroups4217").get(Source.SERVER),30,TimeUnit.SECONDS);for(DocumentSnapshot g:groups.getDocuments())result.add(new StorageRoom432(g.getId(),g.getString("title")));
            for(StorageRoom432 room:result){DocumentSnapshot cursor=null;while(true){if(!account.equals(uid48))throw new IllegalStateException("account");Query q=chatRef411(room.id).collection("messages").orderBy(FieldPath.documentId()).limit(20);if(cursor!=null)q=q.startAfter(cursor);QuerySnapshot batch=com.google.android.gms.tasks.Tasks.await(q.get(Source.SERVER),60,TimeUnit.SECONDS);if(batch.isEmpty())break;for(DocumentSnapshot d:batch.getDocuments()){String kind=d.getString("fileKind413");Long length=d.getLong("fileSize413");if(length!=null&&length>0){room.sizes["photo".equals(kind)?0:1]+=length;Blob thumb=d.getBlob("fileThumb413");if(thumb!=null)room.sizes[0]+=thumb.toBytes().length;}Blob audio=d.getBlob("audio412");if(audio!=null)room.sizes[2]+=audio.toBytes().length;String txt=d.getString("text");String trash=d.getString("trashText4216");if(trash!=null)room.sizes[3]+=trash.getBytes(java.nio.charset.StandardCharsets.UTF_8).length;room.sizes[3]+=512+(txt==null?0:txt.getBytes(java.nio.charset.StandardCharsets.UTF_8).length);cursor=d;}if(batch.size()<20)break;}}
        }catch(Exception e){error="Не удалось завершить расчёт. Проверьте интернет и лимиты Firebase.";}final String failure=error;runOnUiThread(()->{storageScan413=false;if(!ownerAlive413(account)){if(storageCurrent432(uid48))drawStorage432("");return;}if(failure!=null){if(storageCurrent432(account))drawStorage432(failure+(storageResult432!=null?" Показаны предыдущие данные.":""));return;}storageAccount432=account;storageResult432=result;storageTime432=System.currentTimeMillis();long total=0;for(StorageRoom432 r:result)total+=r.total();Map<String,Object> state=new HashMap<>();state.put("blocked",total>=STORAGE_LIMIT432*0.9);state.put("estimatedBytes",total);state.put("at",FieldValue.serverTimestamp());guardRef413().set(state).addOnFailureListener(e->toast("Не удалось обновить защиту вложений"));if(storageCurrent432(account))drawStorage432("");});}).start();
    }



    // Magic Messenger Ultra — additions scoped to the current conversation.
    private static final String[] REACTIONS420={"👍","❤️","🔥","😂","😮","😢","👎","✅"};
    private final Map<String,LinearLayout> reactionRows420=new HashMap<>();
    private Map<String,Object> reactions420(DocumentSnapshot d){Object value=d.get("reactions420");return value instanceof Map?new HashMap<>((Map<String,Object>)value):new HashMap<>();}
    private void reactionPicker420(DocumentSnapshot d){LinearLayout panel=vertical();panel.setPadding(dp(12),dp(6),dp(12),dp(6));AlertDialog picker=dialog4().setTitle("Реакция").setView(panel).setNegativeButton("Закрыть",null).create();for(int start=0;start<REACTIONS420.length;start+=4){LinearLayout line=horizontal();panel.addView(line);for(int i=start;i<Math.min(start+4,REACTIONS420.length);i++){String emoji=REACTIONS420[i];TextView e=text(emoji,26,false);e.setGravity(Gravity.CENTER);e.setContentDescription("Реакция "+emoji);if(emoji.equals(reactions420(d).get(uid48)))e.setBackground(shape(0xffc7dffa,18));line.addView(e,new LinearLayout.LayoutParams(0,dp(48),1));e.setOnClickListener(v->{picker.dismiss();react420(d,emoji);});}}picker.show();}
    private void react420(DocumentSnapshot d,String emoji){if(!chatOpen411()||roomClearing413||Boolean.TRUE.equals(d.getBoolean("deleted"))||!d.getReference().getParent().getParent().equals(chatRef411(chatRoom411)))return;String account=uid48,room=chatRoom411;LinearLayout row=reactionRows420.get(d.getId());studioHaptics4231.pulse(row,StudioHaptics4231.ACTION);DocumentReference ref=chatRef411(room).collection("messages").document(d.getId());db48.runTransaction(tx->{DocumentSnapshot fresh=tx.get(ref);if(!fresh.exists()||Boolean.TRUE.equals(fresh.getBoolean("deleted")))throw new IllegalStateException("message");Map<String,Object> m=reactions420(fresh);if(emoji.equals(m.get(account)))m.remove(account);else m.put(account,emoji);tx.update(ref,"reactions420",m);return null;}).addOnFailureListener(e->{if(activeRoom413(account,room))toast("Не удалось изменить реакцию");});}
    private String reactionName420(String person){String name=chatNames411.get(person);if(name!=null&&!person.equals(uid48))return name;if(chatSnapshot411!=null)for(DocumentSnapshot message:chatSnapshot411.getDocuments())if(person.equals(message.getString("sender"))&&message.getString("name")!=null)return message.getString("name");return "Участник";}
    private void updateReaction420(DocumentSnapshot d){LinearLayout row=reactionRows420.get(d.getId());if(row==null)return;Map<String,Object> m=reactions420(d);if(Objects.equals(row.getTag(),m))return;row.setTag(m);row.removeAllViews();for(String emoji:REACTIONS420){ArrayList<String> names=new ArrayList<>();for(Map.Entry<String,Object> e:m.entrySet())if(emoji.equals(e.getValue()))names.add(e.getKey().equals(uid48)?"Вы":reactionName420(e.getKey()));if(names.isEmpty())continue;TextView chip=text(emoji+" "+names.size(),12,true);chip.setPadding(dp(7),dp(3),dp(7),dp(3));chip.setBackground(shape(emoji.equals(m.get(uid48))?0xffc7dffa:surface,14));chip.setTextColor(emoji.equals(m.get(uid48))?0xff175aaa:DARK);row.addView(chip);if(emoji.equals(m.get(uid48))&&motionEnabled47()&&row.isAttachedToWindow()){chip.setScaleX(.85f);chip.setScaleY(.85f);chip.animate().scaleX(1f).scaleY(1f).setDuration(120).start();}chip.setOnClickListener(v->react420(d,emoji));chip.setOnLongClickListener(v->{dialog4().setTitle(emoji).setItems(names.toArray(new String[0]),null).show();return true;});}row.setVisibility(row.getChildCount()==0?View.GONE:View.VISIBLE);if(row.getParent() instanceof View)((View)row.getParent()).setVisibility(row.getChildCount()==0?View.GONE:View.VISIBLE);}
    private boolean reactionOnly420(QuerySnapshot old,QuerySnapshot next){if(old==null||old.size()!=next.size())return false;boolean diff=false;List<DocumentSnapshot> before=old.getDocuments(),after=next.getDocuments();for(int i=0;i<before.size();i++){DocumentSnapshot a=before.get(i),b=after.get(i);if(!a.getId().equals(b.getId())||a.getMetadata().hasPendingWrites()!=b.getMetadata().hasPendingWrites())return false;if(a.equals(b))continue;Map<String,Object> x=a.getData(),y=b.getData();if(x==null||y==null||!MagicPerformance498.equalExcept(x,y,"reactions420"))return false;diff|=!Objects.equals(x.get("reactions420"),y.get("reactions420"));}return diff;}
    private final LinkedHashMap<String,DocumentSnapshot> selected420=new LinkedHashMap<>();private LinearLayout selectionBar420;
    private void toggleSelection420(DocumentSnapshot d){boolean wasEmpty=selected420.isEmpty();if(searching415)showSearch415(false);if(Boolean.TRUE.equals(d.getBoolean("deleted")))return;if(selected420.containsKey(d.getId()))selected420.remove(d.getId());else if(selected420.size()<40)selected420.put(d.getId(),d);if(wasEmpty!=selected420.isEmpty())drawChatMessages411(false);updateSelection420();}
    private void clearSelection420(){boolean had=!selected420.isEmpty();selected420.clear();if(had)drawChatMessages411(false);updateSelection420();}
    private ArrayList<DocumentSnapshot> selectionSorted420(){ArrayList<DocumentSnapshot> docs=new ArrayList<>(selected420.values());docs.sort(Comparator.comparingLong(d->chatMillis411(d.getTimestamp("at"))));return docs;}
    private View chatGlyphAction492(String icon,String label,Runnable run){MagicChatGlyph492 v=new MagicChatGlyph492(this,icon,link456(),22);v.setContentDescription(label);feedback47(v);v.setOnClickListener(w->run.run());return v;}
    private void updateSelection420(){if(selectionBar420==null)return;boolean on=!selected420.isEmpty();selectionBar420.removeAllViews();selectionBar420.setVisibility(on?View.VISIBLE:View.GONE);if(normalHeader415!=null)normalHeader415.setVisibility(on?View.GONE:View.VISIBLE);for(Map.Entry<String,View> e:messageRows188.entrySet()){boolean chosen=selected420.containsKey(e.getKey());e.getValue().setBackgroundColor(chosen?0x333390ec:Color.TRANSPARENT);TextView check=e.getValue().findViewWithTag("selectionCheck420");if(check!=null){check.setText(chosen?"✓":"○");check.setVisibility(on?View.VISIBLE:View.GONE);}}if(!on)return;selectionBar420.addView(chatGlyphAction492("close","Отменить выделение",()->clearSelection420()),new LinearLayout.LayoutParams(dp(42),dp(44)));selectionBar420.addView(text(" "+selected420.size(),16,true),new LinearLayout.LayoutParams(0,-2,1));selectionBar420.addView(noticeAction4973("Копировать",()->{StringBuilder b=new StringBuilder();for(DocumentSnapshot d:selectionSorted420())if(!isVoice412(d)&&!isAttachment413(d)&&!isOrderChat4140(d))b.append(d.getString("text")).append('\n');if(b.length()>0)copyValue499(b.toString().trim());clearSelection420();}));selectionBar420.addView(chatGlyphAction492("forward","Переслать",()->forwardSelected420()),new LinearLayout.LayoutParams(dp(42),dp(44)));selectionBar420.addView(chatGlyphAction492("trash","Удалить",()->deleteSelected420()),new LinearLayout.LayoutParams(dp(42),dp(44)));}
    private void deleteSelected420(){ArrayList<DocumentSnapshot> docs=selectionSorted420();for(DocumentSnapshot d:docs)if(!uid48.equals(d.getString("sender"))){toast("Удалять можно только свои сообщения");return;}String room=chatRoom411,account=uid48;dialog4().setTitle("Переместить выбранные в корзину?").setMessage("Восстановление доступно автору в течение 7 дней.").setNegativeButton("Отмена",null).setPositiveButton("Удалить",(x,i)->{if(!activeRoom413(account,room))return;clearSelection420();for(DocumentSnapshot d:docs)chatChange414(room,d,"Сообщение удалено",true);}).show();}
    private void forwardSelected420(){ArrayList<DocumentSnapshot> docs=selectionSorted420();for(DocumentSnapshot d:docs)if(isOrderChat4140(d)){toast("Карточки заказов нельзя пересылать");return;}String account=uid48,source=chatRoom411;ArrayList<String> rooms=new ArrayList<>(chatNames411.keySet());String[] names=new String[rooms.size()];for(int i=0;i<names.length;i++)names[i]=chatNames411.get(rooms.get(i));dialog4().setTitle("Переслать в чат").setItems(names,(x,i)->{if(!activeRoom413(account,source))return;String dest=rooms.get(i);clearSelection420();forwardNext420(account,source,dest,docs,0);}).show();}
    private void forwardNext420(String account,String source,String dest,ArrayList<DocumentSnapshot> docs,int index){if(!activeRoom413(account,source)||roomClearing413)return;if(index>=docs.size()){toast("Сообщения пересланы");return;}DocumentSnapshot d=docs.get(index);if(isAttachment413(d)){loadAttachment413(d,file->{if(!activeRoom413(account,source))return;new Thread(()->{try{Attachment413 a=new Attachment413();a.kind=d.getString("fileKind413");a.name=d.getString("fileName413");a.mime=d.getString("fileMime413");a.caption=d.getString("fileCaption413")==null?"":d.getString("fileCaption413");a.bytes=java.nio.file.Files.readAllBytes(file.toPath());Blob thumb=d.getBlob("fileThumb413");a.thumb=thumb==null?null:thumb.toBytes();runOnUiThread(()->{if(activeRoom413(account,source))forwardFile420(account,source,dest,docs,index,a);});}catch(Exception e){runOnUiThread(()->toast("Не удалось переслать вложение"));}},"mp-forward420").start();});return;}d.getReference().get(Source.SERVER).addOnCompleteListener(t->{if(!activeRoom413(account,source)||roomClearing413)return;if(!t.isSuccessful()||!t.getResult().exists()||Boolean.TRUE.equals(t.getResult().getBoolean("deleted"))){toast("Пересылка остановлена: сообщение недоступно");return;}forwardText420(account,source,dest,docs,index,t.getResult());});}
    private void forwardText420(String account,String source,String dest,ArrayList<DocumentSnapshot> docs,int index,DocumentSnapshot d){Map<String,Object> data=new HashMap<>();data.put("sender",account);data.put("name",cloudOwner48?"Владелец":chatOwnName411);String body=isVoice412(d)?"Голосовое сообщение":"Пересланное сообщение: "+d.getString("text");data.put("text",body.substring(0,Math.min(4000,body.length())));data.put("at",FieldValue.serverTimestamp());DocumentReference msg=chatRef411(dest).collection("messages").document();Map<String,Object> summary=new HashMap<>(data);summary.put("messageId",msg.getId());if(isVoice412(d)){data.put("audio412",d.getBlob("audio412"));data.put("duration412",d.getLong("duration412"));Blob wave=d.getBlob("voiceWave420");if(wave!=null)data.put("voiceWave420",wave);}commitChat413(dest,account,msg,data,summary,null).addOnCompleteListener(t->{if(t.isSuccessful()){ChatPushService413.dispatch(this,account,dest,msg.getId());forwardNext420(account,source,dest,docs,index+1);}else if(activeRoom413(account,source))toast("Пересылка остановлена: отправлено "+index+" из "+docs.size());});}
    private void forwardFile420(String account,String source,String dest,ArrayList<DocumentSnapshot> docs,int index,Attachment413 a){if(!activeRoom413(account,source)||roomClearing413)return;DocumentReference msg=chatRef411(dest).collection("messages").document();Map<String,Object> data=new HashMap<>();data.put("sender",account);data.put("name",cloudOwner48?"Владелец":chatOwnName411);data.put("text",a.kind.equals("photo")?"Фотография":"Документ: "+a.name);data.put("at",FieldValue.serverTimestamp());Map<String,Object> summary=new HashMap<>(data);summary.put("messageId",msg.getId());data.put("fileKind413",a.kind);data.put("fileName413",a.name);data.put("fileMime413",a.mime);data.put("fileSize413",a.bytes.length);data.put("fileParts413",(a.bytes.length+PART413-1)/PART413);if(a.thumb!=null)data.put("fileThumb413",Blob.fromBytes(a.thumb));if(!a.caption.isEmpty())data.put("fileCaption413",a.caption);commitChat413(dest,account,msg,data,summary,a).addOnCompleteListener(t->{if(t.isSuccessful()){ChatPushService413.dispatch(this,account,dest,msg.getId());forwardNext420(account,source,dest,docs,index+1);}else if(activeRoom413(account,source))toast("Пересылка остановлена: отправлено "+index+" из "+docs.size());});}
    private ListenerRegistration statusWatch420;private String sentStatus420="",remoteStatus420="";private long sentAt420;private volatile long statusGeneration420;private QuerySnapshot statusSnapshot420;
    private final Runnable typingEnd420=()->publishStatus420("");private final Runnable statusTick420=new Runnable(){public void run(){if(statusWatch420==null||!presenceForeground412||!chatOpen411())return;renderStatus420();if(voiceStarted193)publishStatus420("recording");voiceHandler412.postDelayed(this,1000);}};
    private void typing420(boolean typing){voiceHandler412.removeCallbacks(typingEnd420);publishStatus420(typing?"typing":"");if(typing)voiceHandler412.postDelayed(typingEnd420,3000);}
    private void publishStatus420(String state){if(chatRoom411.isEmpty()||!chatValid411()||uid48.isEmpty())return;if(!state.isEmpty()&&(!presenceForeground412||roomClearing413))return;long now=android.os.SystemClock.elapsedRealtime();if(state.equals(sentStatus420)&&(state.isEmpty()||now-sentAt420<(state.equals("recording")?4000:2500)))return;String room=chatRoom411,account=uid48;sentStatus420=state;sentAt420=now;DocumentReference ref=chatRef411(room).collection("activity420").document(account);final long generation=++statusGeneration420;final String epoch=seenEpoch413;db48.runTransaction(tx->{tx.get(ref);if(generation!=statusGeneration420)return null;if(!state.isEmpty()&&(!presenceForeground412||!account.equals(uid48)))return null;if(state.isEmpty())tx.delete(ref);else{Map<String,Object> data=new HashMap<>();data.put("state",state);data.put("at",FieldValue.serverTimestamp());data.put("epoch",epoch);tx.set(ref,data);}return null;}).addOnFailureListener(e->{if(generation==statusGeneration420&&activeRoom413(account,room))sentStatus420="";});}
    private void watchStatus420(String room){String account=uid48;statusWatch420=chatRef411(room).collection("activity420").addSnapshotListener(MetadataChanges.INCLUDE,(snap,e)->{if(activeRoom413(account,room)){statusSnapshot420=e==null&&snap!=null&&!snap.getMetadata().isFromCache()?snap:null;renderStatus420();}});voiceHandler412.removeCallbacks(statusTick420);if(presenceForeground412)voiceHandler412.post(statusTick420);}
    private void renderStatus420(){if(!presenceForeground412||!chatOpen411()||chatRoom411.isEmpty())return;String state="";long now=System.currentTimeMillis();if(statusSnapshot420!=null)for(DocumentSnapshot d:statusSnapshot420.getDocuments()){if(uid48.equals(d.getId())||!Objects.equals(seenEpoch413,d.getString("epoch")))continue;Timestamp at=d.getTimestamp("at");if(at==null)continue;long age=now-chatMillis411(at);if(age< -5000||age>6000)continue;if("recording".equals(d.getString("state"))){state="Записывает голосовое…";break;}if("typing".equals(d.getString("state")))state="Печатает…";}remoteStatus420=state;View root=normalHeader415;if(root==null)return;TextView sub=root.findViewWithTag("chatPresenceSubtitle189");if(sub!=null){boolean online=presenceOnline412(chatRoom411);String value=state.isEmpty()?(online?"в сети":chatSubtitle411(chatRoom411)):state;if(!value.contentEquals(sub.getText()))sub.setText(value);sub.setTextColor(!state.isEmpty()||online?link456():MUTED);}}
    private void stopStatus420(){publishStatus420("");if(statusWatch420!=null)statusWatch420.remove();statusWatch420=null;statusSnapshot420=null;remoteStatus420="";sentStatus420="";voiceHandler412.removeCallbacks(statusTick420);voiceHandler412.removeCallbacks(typingEnd420);}
    private AlertDialog previewDialog420;private TextView voiceStop420;private MagicLiveWave421 liveWave420;private final ArrayList<Integer> captureSamples420=new ArrayList<>();private int capturePeak421,captureTicks421;private boolean previewRequested420;
    private final android.util.LruCache<String,int[]> waveCache420=new android.util.LruCache<>(80);
    private final java.util.concurrent.ExecutorService waveExecutor420=java.util.concurrent.Executors.newSingleThreadExecutor();private final Map<String,ArrayList<MagicWave420>> wavePending420=new HashMap<>();private volatile int waveGeneration420;
    private Blob waveBlob420(){if(captureSamples420.size()<3)return null;ArrayList<Integer> bins=new ArrayList<>();int n=captureSamples420.size();int count=Math.min(48,n);for(int i=0;i<count;i++){int peak=0;for(int j=i*n/count;j<(i+1)*n/count;j++)peak=Math.max(peak,captureSamples420.get(j));bins.add(peak);}int[] levels=MagicWave420.normalize(bins);byte[] bytes=new byte[levels.length];for(int i=0;i<levels.length;i++)bytes[i]=(byte)levels[i];return Blob.fromBytes(bytes);}
    private void loadWave420(DocumentSnapshot d,MagicWave420 view){Blob stored=d.getBlob("voiceWave420");if(stored!=null){byte[] bytes=stored.toBytes();if(bytes.length>0&&bytes.length<=48){int[] levels=new int[bytes.length];for(int i=0;i<bytes.length;i++)levels[i]=Math.min(100,bytes[i]&255);view.samples(levels);return;}}String key=d.getId(),account=uid48,room=chatRoom411;int[] cached=waveCache420.get(key);if(cached!=null){view.samples(cached);return;}Blob audio=d.getBlob("audio412");if(audio==null)return;ArrayList<MagicWave420> pending=wavePending420.get(key);if(pending!=null){if(pending.size()<5)pending.add(view);return;}pending=new ArrayList<>();pending.add(view);wavePending420.put(key,pending);final int generation=waveGeneration420;waveExecutor420.execute(()->{if(generation!=waveGeneration420)return;int[] result=MagicWave420.decode(getCacheDir(),audio.toBytes());runOnUiThread(()->{if(generation!=waveGeneration420)return;ArrayList<MagicWave420> views=wavePending420.remove(key);if(result!=null&&activeRoom413(account,room)){waveCache420.put(key,result);if(views!=null)for(MagicWave420 v:views)v.samples(result);}});});}
    private void previewVoice420(byte[] bytes,long duration,DocumentSnapshot quote,Blob waveform){String room=chatRoom411,account=uid48;try{File f=File.createTempFile("mp_preview_",".m4a",getCacheDir());java.nio.file.Files.write(f.toPath(),bytes);android.media.MediaPlayer player=new android.media.MediaPlayer();try{player.setDataSource(f.getAbsolutePath());player.prepare();}catch(Exception ex){player.release();f.delete();throw ex;}AlertDialog dialog=dialog4().setTitle("Голосовое · "+voiceTime412(duration)).setMessage("Прослушайте запись перед отправкой").setNeutralButton("▶ Прослушать",null).setNegativeButton("Удалить",null).setPositiveButton("Отправить",(x,i)->{if(activeRoom413(account,room)&&presenceForeground412&&!roomClearing413){sendVoice412(room,Blob.fromBytes(bytes),duration,quote,true,waveform);chatReply414(null);}}).create();previewDialog420=dialog;dialog.setOnDismissListener(x->{if(previewDialog420==dialog)previewDialog420=null;player.release();f.delete();});dialog.show();dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v->{try{if(player.isPlaying())player.pause();else player.start();}catch(Exception ignored){}});}catch(Exception e){toast("Не удалось открыть предпрослушивание");}}
    private final Map<String,VoiceRow412> mediaVoiceRows422=new HashMap<>();
    private SharedMedia422 sharedMedia422;
    private void shared420(String room){
        if(!chatOpen411()||roomClearing413||!room.equals(chatRoom411))return;
        if(sharedMedia422!=null&&sharedMedia422.dialog.isShowing())return;
        sharedMedia422=new SharedMedia422(uid48,room);sharedMedia422.show();
    }
    private final class SharedMedia422 {
        final String account,room; final Dialog dialog=new HapticDialog4231(MainActivity.this,android.R.style.Theme_Material_NoActionBar);
        final LinearLayout shell=vertical(),tabs=horizontal(),list=vertical(); final ScrollView scroll=new ScrollView(MainActivity.this);
        final TextView[] labels=new TextView[4]; final View[] lines=new View[4];
        int kind,generation; String lastDay=""; LinearLayout photoRow; int photoCount; boolean loading; int total;
        SharedMedia422(String a,String r){account=a;room=r;}
        boolean valid(int g){return dialog.isShowing()&&activeRoom413(account,room)&&!roomClearing413&&generation==g;}
        TextView label(String value,int size,boolean bold,int color){TextView t=new TextView(MainActivity.this);t.setText(value);t.setTextSize(size);t.setTextColor(color);t.setTypeface(Typeface.create(bold?"sans-serif-medium":"sans-serif",0));t.setIncludeFontPadding(false);return t;}
        TextView action(String glyph,String desc,Runnable run){TextView t=label(glyph,24,false,link456());t.setGravity(Gravity.CENTER);t.setContentDescription(desc);t.setOnClickListener(v->run.run());return t;}
        void show(){
            shell.setBackgroundColor(surface);LinearLayout header=horizontal();header.setPadding(dp(4),0,dp(12),0);
            header.addView(action("‹","Назад",()->dialog.dismiss()),new LinearLayout.LayoutParams(dp(48),dp(56)));
            header.addView(label("Общие материалы",20,true,DARK),new LinearLayout.LayoutParams(0,-2,1));shell.addView(header,new LinearLayout.LayoutParams(-1,dp(56)));
            String[] names={"Фото/видео","Файлы","Ссылки","Аудио"};
            for(int i=0;i<4;i++){final int n=i;LinearLayout tab=vertical();TextView t=label(names[i],13,true,MUTED);t.setGravity(Gravity.CENTER);t.setMaxLines(1);tab.addView(t,new LinearLayout.LayoutParams(-1,dp(44)));View line=new View(MainActivity.this);tab.addView(line,new LinearLayout.LayoutParams(-1,dp(3)));labels[i]=t;lines[i]=line;tab.setOnClickListener(v->{if(n!=kind)select(n);});tabs.addView(tab,new LinearLayout.LayoutParams(0,-2,1));}
            shell.addView(tabs);divider(shell);scroll.setFillViewport(true);scroll.addView(list,new ScrollView.LayoutParams(-1,-2));shell.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
            dialog.setContentView(shell);dialog.setOnDismissListener(x->{generation++;if(sharedMedia422==this){sharedMedia422=null;mediaVoiceRows422.clear();updateVoicePlayer412();}});dialog.show();Window w=dialog.getWindow();if(w!=null){w.setLayout(-1,-1);w.setStatusBarColor(surface);w.setNavigationBarColor(surface);w.getDecorView().setSystemUiVisibility(darkMode?0:View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);}select(0);
        }
        void divider(LinearLayout parent){View line=new View(MainActivity.this);line.setBackgroundColor(darkMode?0xff303641:0xffe7e9ee);parent.addView(line,new LinearLayout.LayoutParams(-1,dp(1)));}
        void select(int n){kind=n;generation++;loading=false;total=0;lastDay="";photoRow=null;photoCount=0;mediaVoiceRows422.clear();list.removeAllViews();scroll.scrollTo(0,0);for(int i=0;i<4;i++){labels[i].setTextColor(i==n?link456():MUTED);lines[i].setBackgroundColor(i==n?link456():Color.TRANSPARENT);}page(null,generation);}
        String date(DocumentSnapshot d,String pattern){Timestamp ts=d.getTimestamp("at");return ts==null?"Без даты":new java.text.SimpleDateFormat(pattern,new Locale("ru","RU")).format(ts.toDate());}
        String name(DocumentSnapshot d){String n=d.getString("name");return account.equals(d.getString("sender"))?"Вы":n==null||n.isEmpty()?"Собеседник":n;}
        String fileName(DocumentSnapshot d){String n=d.getString("fileName413");return n==null||n.isEmpty()?"Файл":n;}
        String size(DocumentSnapshot d){Long n=d.getLong("fileSize413");return size413(n==null?0:n);}
        void jump(DocumentSnapshot d){dialog.dismiss();jumpMessage188(d.getId());}
        void menu(DocumentSnapshot d,String link){ArrayList<String> a=new ArrayList<>();a.add("К сообщению");if(link!=null){a.add("Открыть ссылку");a.add("Копировать ссылку");}else if(isAttachment413(d)){a.add("Открыть");a.add("Сохранить на телефон");a.add("Переслать");}chatActionMenu415(a,i->{if(!valid(generation))return;if(i==0)jump(d);else if(link!=null){if(i==1)openLink(link);else copyValue499(link);}else if(i==1)openAttachment413(d);else if(i==2)loadAttachment413(d,f->saveAttachment413(f,d.getString("fileMime413")));else if(i==3){dialog.dismiss();forwardAttachment413(d);}});}
        void openLink(String link){try{Uri u=Uri.parse(link);String scheme=u.getScheme();if(!"https".equalsIgnoreCase(scheme)&&!"http".equalsIgnoreCase(scheme))return;startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception e){toast("Не удалось открыть ссылку");}}
        TextView more(DocumentSnapshot d,String link){return action("⋮","Действия",()->menu(d,link));}
        void section(DocumentSnapshot d){String day=date(d,"d MMMM yyyy");if(day.equals(lastDay))return;lastDay=day;photoRow=null;photoCount=0;TextView h=label(day,13,true,MUTED);h.setPadding(dp(12),dp(14),dp(12),dp(8));list.addView(h);}
        void photo(DocumentSnapshot d){section(d);if(photoRow==null||photoCount==3){photoRow=horizontal();photoRow.setGravity(Gravity.START);list.addView(photoRow,new LinearLayout.LayoutParams(-1,-2));photoCount=0;}int cell=Math.max(dp(64),(getResources().getDisplayMetrics().widthPixels-dp(12))/3);FrameLayout tile=new FrameLayout(MainActivity.this);tile.setBackground(shape(BG,5));tile.setClipToOutline(true);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(cell,cell);lp.setMargins(dp(2),dp(2),dp(2),dp(2));photoRow.addView(tile,lp);photoCount++;Blob thumb=d.getBlob("fileThumb413");Bitmap b=thumb==null?null:thumbnail4150(d,thumb);if(b!=null){ImageView im=new ImageView(MainActivity.this);im.setScaleType(ImageView.ScaleType.CENTER_CROP);im.setImageBitmap(b);tile.addView(im,new FrameLayout.LayoutParams(-1,-1));}else{TextView t=label("▧",30,true,link456());t.setGravity(Gravity.CENTER);tile.addView(t,new FrameLayout.LayoutParams(-1,-1));}tile.setContentDescription(fileName(d));tile.setOnClickListener(v->openAttachment413(d));tile.setOnLongClickListener(v->{menu(d,null);return true;});}
        void file(DocumentSnapshot d){LinearLayout row=horizontal();row.setPadding(dp(12),dp(8),dp(4),dp(8));String n=fileName(d);int dot=n.lastIndexOf('.');String ext=dot>=0?n.substring(dot+1).toUpperCase(Locale.ROOT):"FILE";if(ext.length()>5)ext="FILE";TextView badge=label(ext,11,true,link456());badge.setGravity(Gravity.CENTER);badge.setBackground(shape(BG,12));row.addView(badge,new LinearLayout.LayoutParams(dp(44),dp(44)));LinearLayout info=vertical();info.setPadding(dp(10),0,0,0);TextView title=label(n,15,true,DARK);title.setMaxLines(2);title.setEllipsize(android.text.TextUtils.TruncateAt.END);info.addView(title);info.addView(label(size(d)+" · "+date(d,"dd.MM.yyyy"),12,false,MUTED));row.addView(info,new LinearLayout.LayoutParams(0,-2,1));row.addView(more(d,null),new LinearLayout.LayoutParams(dp(48),dp(48)));row.setOnClickListener(v->openAttachment413(d));row.setOnLongClickListener(v->{menu(d,null);return true;});list.addView(row);divider(list);}
        void link(DocumentSnapshot d,String raw){String url=raw.startsWith("http://")||raw.startsWith("https://")?raw:"https://"+raw;Uri u=Uri.parse(url);String host=u.getHost();if(host==null||host.isEmpty())return;LinearLayout card=horizontal();card.setPadding(dp(12),dp(10),dp(4),dp(10));card.setBackground(shape(BG,12));TextView icon=label("↗",24,true,link456());icon.setGravity(Gravity.CENTER);card.addView(icon,new LinearLayout.LayoutParams(dp(40),dp(44)));LinearLayout info=vertical();TextView title=label(host,15,true,DARK);title.setMaxLines(1);title.setEllipsize(android.text.TextUtils.TruncateAt.END);info.addView(title);TextView path=label(url,12,false,link456());path.setMaxLines(2);path.setEllipsize(android.text.TextUtils.TruncateAt.END);info.addView(path);info.addView(label(date(d,"dd.MM.yyyy"),11,false,MUTED));card.addView(info,new LinearLayout.LayoutParams(0,-2,1));card.addView(more(d,url),new LinearLayout.LayoutParams(dp(44),dp(48)));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(dp(10),dp(6),dp(10),0);list.addView(card,lp);card.setOnClickListener(v->openLink(url));card.setOnLongClickListener(v->{menu(d,url);return true;});}
        void audio(DocumentSnapshot d){if(!isVoice412(d)){file(d);return;}LinearLayout row=horizontal();row.setPadding(dp(12),dp(8),dp(4),dp(8));LinearLayout info=vertical();info.addView(label(name(d)+" · "+date(d,"dd.MM HH:mm"),12,true,MUTED));View player=voiceRow412(d,true);info.addView(player,new LinearLayout.LayoutParams(-1,-2));row.addView(info,new LinearLayout.LayoutParams(0,-2,1));row.addView(more(d,null),new LinearLayout.LayoutParams(dp(44),dp(48)));list.addView(row);divider(list);}
        void page(DocumentSnapshot cursor,int g){if(!valid(g)||loading)return;loading=true;TextView status=label("Загрузка…",13,false,MUTED);status.setGravity(Gravity.CENTER);list.addView(status,new LinearLayout.LayoutParams(-1,dp(48)));Query q=chatRef411(room).collection("messages").orderBy("at",Query.Direction.DESCENDING).limit(40);if(cursor!=null)q=q.startAfter(cursor);q.get(Source.SERVER).addOnCompleteListener(t->{if(!valid(g))return;loading=false;list.removeView(status);if(!t.isSuccessful()){status.setText("Не удалось загрузить · Повторить");status.setOnClickListener(v->{list.removeView(status);page(cursor,g);});list.addView(status);return;}List<DocumentSnapshot> docs=t.getResult().getDocuments();for(DocumentSnapshot d:docs){if(Boolean.TRUE.equals(d.getBoolean("deleted")))continue;String mime=d.getString("fileMime413");boolean visual=isAttachment413(d)&&("photo".equals(d.getString("fileKind413"))||(mime!=null&&mime.startsWith("video/")));boolean sound=isVoice412(d)||(isAttachment413(d)&&mime!=null&&mime.startsWith("audio/"));if(kind==0&&visual){photo(d);total++;}else if(kind==1&&isAttachment413(d)&&!visual&&!sound){file(d);total++;}else if(kind==3&&sound){audio(d);total++;}else if(kind==2){String body=d.getString("text");if(body!=null){java.util.regex.Matcher m=android.util.Patterns.WEB_URL.matcher(body);while(m.find()){link(d,m.group());total++;}}}}if(docs.size()==40){TextView next=label("Загрузить более ранние",14,true,link456());next.setGravity(Gravity.CENTER);next.setOnClickListener(v->{list.removeView(next);page(docs.get(docs.size()-1),g);});list.addView(next,new LinearLayout.LayoutParams(-1,dp(48)));}else if(total==0){TextView empty=label("Здесь пока нет материалов",14,false,MUTED);empty.setGravity(Gravity.CENTER);list.addView(empty,new LinearLayout.LayoutParams(-1,dp(100)));}});}
    }

}
