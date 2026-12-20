package com.masterpro.app;

import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.*;

public final class Core4350Test {
    static int checks;
    static void check(boolean ok){checks++;if(!ok)throw new AssertionError("Core check "+checks);}
    static Date reference(String raw){
        if(raw==null)return null;
        String value=raw.trim();
        String[] formats={"dd.MM.yyyy HH:mm","dd.MM.yy HH:mm","dd.MM.yyyy","dd.MM.yy"};
        String[] regex={"\\d{2}\\.\\d{2}\\.\\d{4} \\d{2}:\\d{2}","\\d{2}\\.\\d{2}\\.\\d{2} \\d{2}:\\d{2}","\\d{2}\\.\\d{2}\\.\\d{4}","\\d{2}\\.\\d{2}\\.\\d{2}"};
        for(int i=0;i<formats.length;i++)if(value.matches(regex[i])){
            SimpleDateFormat f=new SimpleDateFormat(formats[i],Locale.ROOT);f.setLenient(false);
            Calendar base=Calendar.getInstance();base.clear();base.set(2000,0,1);f.set2DigitYearStart(base.getTime());
            ParsePosition p=new ParsePosition(0);Date d=f.parse(value,p);if(d!=null&&p.getIndex()==value.length())return d;
        }return null;
    }
    static void dateParity(){
        TimeZone old=TimeZone.getDefault();MagicDates dates=new MagicDates();
        try{
            for(String zone:new String[]{"UTC","Europe/Moscow","Europe/London","America/New_York","Asia/Kathmandu","UTC"}){
                TimeZone.setDefault(TimeZone.getTimeZone(zone));
                List<String> values=new ArrayList<>(Arrays.asList(null,""," 01.01.00 ","31.12.99","29.02.2024","29.02.2023","31.04.2026","00.12.2026","31.12.2026 24:00","29.03.2026 01:30","25.10.2026 01:30","08.03.2026 02:30","01.11.2026 01:30","01.01.2026 00:00","01.01.26 12:05","01.01.2026x"));
                Random rng=new Random(4350);for(int i=0;i<450;i++){int day=rng.nextInt(35),month=rng.nextInt(14),year=1995+rng.nextInt(115),h=rng.nextInt(26),m=rng.nextInt(63);values.add(String.format(Locale.ROOT,"%02d.%02d.%04d %02d:%02d",day,month,year,h,m));}
                for(String v:values){Date expected=reference(v);check(Objects.equals(expected,dates.parse(v)));check(Objects.equals(expected,dates.parse(v)));}
                dates.clear4350();for(String v:values.subList(0,16))check(Objects.equals(reference(v),dates.parse(v)));
            }
            // Same zone ID with different rules: stale cache must not survive.
            TimeZone.setDefault(new SimpleTimeZone(0,"Custom4350"));Date before=dates.parse("01.01.2026");
            TimeZone.setDefault(new SimpleTimeZone(3600000,"Custom4350"));Date after=dates.parse("01.01.2026");check(before.getTime()-after.getTime()==3600000L);
        }finally{TimeZone.setDefault(old);}
    }
    public static void main(String[] args){
        dateParity();
        check(MagicCore4350.sameOrderedState(Arrays.asList("a","b"),Arrays.asList("a","b"),Objects::equals));
        check(!MagicCore4350.sameOrderedState(Arrays.asList("a","b"),Arrays.asList("b","a"),Objects::equals));
        check(!MagicCore4350.sameOrderedState(Arrays.asList("a"),Arrays.asList("a","b"),Objects::equals));
        check(!MagicCore4350.sameOrderedState(Arrays.asList("a:false"),Arrays.asList("a:true"),Objects::equals));
        check(MagicCore4350.sameOrderedState(Collections.emptyList(),Collections.emptyList(),Objects::equals));
        for(String day:new String[]{null,"2026-12-20","2026-12-21"})for(String other:new String[]{null,"2026-12-20","2026-12-21"})for(String a:new String[]{null,"a","b"})for(String b:new String[]{null,"a","b"})for(long delta:new long[]{-1,0,1,119999,120000,120001})for(boolean deleted:new boolean[]{false,true})for(boolean deleted2:new boolean[]{false,true}){
            boolean expected=day!=null&&other!=null&&Objects.equals(a,b)&&delta>=0&&delta<=120000&&day.equals(other)&&!deleted&&!deleted2;
            check(new MagicCore4350.ChatGroup(day,500000,a,deleted).joins(new MagicCore4350.ChatGroup(other,500000+delta,b,deleted2))==expected);
        }
        MagicCore4350.WeakTargets<Object> targets=new MagicCore4350.WeakTargets<>(2);Object a=new Object(),b=new Object(),c=new Object();targets.add(a);targets.add(b);targets.add(b);targets.add(c);List<Object> seen=new ArrayList<>();targets.forEach(seen::add);check(seen.equals(Arrays.asList(b,c)));
        MagicCore4350.InFlight gate=new MagicCore4350.InFlight();Object t=gate.begin("owner",100,30);check(t!=null);check(gate.begin("owner",101,30)==null);Object next=gate.begin("owner",130,30);check(next!=null&&next!=t);gate.finish(t);check(gate.begin("owner",131,30)==null);Object switched=gate.begin("master",131,30);check(switched!=null);gate.finish(next);check(gate.begin("master",132,30)==null);gate.finish(switched);check(gate.begin("master",133,30)!=null);
        System.out.println("Magic Core 4350: "+checks+" checks passed (date parity, time zones, chat grouping, metadata order, weak targets, in-flight registration)");
    }
}
