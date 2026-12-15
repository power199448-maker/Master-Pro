package com.masterpro.app;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.*;
import java.util.concurrent.*;

/** Explicit, short-lived LAN file exchange. No access to orders, accounts or app files. */
final class MagicDrop4320 implements Closeable {
    static final long MAX_FILE=1024L*1024*1024, MAX_TOTAL=2L*1024*1024*1024, DISK_MARGIN=128L*1024*1024, TTL=20*60*1000L;
    static final int MAX_ITEMS=32, MAX_TEXT=16384;
    static final class Item {
        final String id,name,text; final boolean incoming; final long size; final File file;
        Item(String id,String name,String text,boolean incoming,long size,File file){this.id=id;this.name=name;this.text=text;this.incoming=incoming;this.size=size;this.file=file;}
    }
    private final SecureRandom random=new SecureRandom();
    private final File dir; private final byte[] html,js; private final ServerSocket server;
    private final long deadline=System.nanoTime()+TimeUnit.MILLISECONDS.toNanos(TTL);
    private final ScheduledExecutorService watchdog=Executors.newSingleThreadScheduledExecutor();
    private final InetAddress address; private final int prefix;
    private final List<Item> items=new ArrayList<>(); private volatile boolean closed; private volatile Socket active;
    private final String code, token; private InetAddress peer; private int failures; private long bytes; private int reserved; private long reservedBytes;
    MagicDrop4320(InetAddress address,int prefix,File dir,byte[] html,byte[] js) throws IOException {
        if(!(address instanceof Inet4Address)||prefix<8||prefix>32||(!address.isSiteLocalAddress()&&!address.isLoopbackAddress()))throw new IOException("private IPv4 required");
        this.address=address;this.prefix=prefix;this.dir=dir;this.html=html;this.js=js;
        code=String.format(Locale.ROOT,"%08d",random.nextInt(100000000));token=hex(32);
        if(!dir.mkdir())throw new IOException("cache directory");
        server=new ServerSocket();
        try{server.bind(new InetSocketAddress(address,0),4);}catch(IOException e){server.close();dir.delete();throw e;}
        watchdog.schedule(this::close,TTL,TimeUnit.MILLISECONDS);
        Thread t=new Thread(this::loop,"MagicDrop-LAN");t.setDaemon(true);t.start();
    }
    String url(){return "http://"+address.getHostAddress()+":"+server.getLocalPort();}
    String code(){return code;}
    long remaining(){return Math.max(0,TimeUnit.NANOSECONDS.toSeconds(deadline-System.nanoTime()));}
    boolean alive(){return !closed&&System.nanoTime()<deadline;}
    synchronized boolean lockedOut(){return failures>=5;}
    synchronized boolean connected(){return alive()&&peer!=null;}
    synchronized List<Item> snapshot(){return new ArrayList<>(items);}
    synchronized Item find(String id){for(Item i:items)if(i.id.equals(id))return i;return null;}
    private String hex(int n){byte[] b=new byte[n];random.nextBytes(b);StringBuilder s=new StringBuilder();for(byte v:b)s.append(String.format(Locale.ROOT,"%02x",v&255));return s.toString();}
    private static boolean equal(String a,String b){return MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8),b.getBytes(StandardCharsets.UTF_8));}
    static boolean sameNetwork(InetAddress a,InetAddress b,int prefix){byte[] x=a.getAddress(),y=b.getAddress();if(x.length!=4||y.length!=4||prefix<0||prefix>32)return false;for(int i=0;i<prefix;i++)if(((x[i/8]^y[i/8])&(128>>(i%8)))!=0)return false;return true;}
    static String cleanName(String name){String s=name==null?"":name.replaceAll("[\\p{Cntrl}\\p{Cf}\\\\/:*?\"<>|]","_").trim();while(s.startsWith("."))s=s.substring(1);if(s.length()>120)s=s.substring(0,120);return s.isEmpty()?"file.bin":s;}
    static String json(String s){StringBuilder b=new StringBuilder("\"");for(int i=0;i<s.length();i++){char c=s.charAt(i);if(c=='"'||c=='\\')b.append('\\').append(c);else if(c<32)b.append(String.format(Locale.ROOT,"\\u%04x",(int)c));else b.append(c);}return b.append('"').toString();}
    private synchronized boolean authenticate(InetAddress ip,String cookie){if(!connected()||!peer.equals(ip)||cookie==null)return false;for(String p:cookie.split(";"))if(equal(p.trim(),"md="+token))return true;return false;}
    private synchronized int pair(InetAddress ip,String value){if(!alive()||peer!=null||failures>=5)return 403;if(!equal(code,value)){failures++;return 403;}peer=ip;return 200;}
    private synchronized void reserve(long n) throws IOException {if(!connected()||n<0||n>MAX_FILE||items.size()+reserved>=MAX_ITEMS||bytes+reservedBytes+n>MAX_TOTAL)throw new IOException("Лимит сеанса или подключение закрыто");reserved++;reservedBytes+=n;}
    private synchronized long reserveFile(long length)throws IOException{
        if(length<-1||length>MAX_FILE)throw new IOException("Файл больше 1 ГиБ");
        long free=Math.max(0,dir.getUsableSpace()-DISK_MARGIN-reservedBytes);
        long remaining=Math.max(0,MAX_TOTAL-bytes-reservedBytes);
        long available=Math.min(MAX_FILE,Math.min(free,remaining));
        long capacity=length<0?available:length;
        if(capacity>available)throw new IOException("Недостаточно места или превышен лимит сеанса");
        reserve(capacity);return capacity;
    }
    private synchronized void release(long n){reserved--;reservedBytes-=n;}
    void addText(String value,boolean incoming)throws IOException{byte[] raw=value.getBytes(StandardCharsets.UTF_8);if(raw.length==0||raw.length>MAX_TEXT)throw new IOException("Текст: до 16 КБ");reserve(raw.length);try{synchronized(this){if(!connected())throw new IOException("Сеанс закрыт");items.add(new Item(hex(16),"Текст",value,incoming,raw.length,null));bytes+=raw.length;}}finally{release(raw.length);}}
    /** Known length for browser uploads, -1 for Android document providers of unknown size. */
    void addFile(String name,InputStream in,long length,boolean incoming)throws IOException{
        long capacity=reserveFile(length);File tmp=null;boolean kept=false;
        try{tmp=File.createTempFile("transfer-",".tmp",dir);long n=0;byte[] b=new byte[65536];try(OutputStream out=new FileOutputStream(tmp)){
            while(length<0||n<length){if(!alive())throw new IOException("Сеанс закрыт");int r=in.read(b,0,(int)Math.min(b.length,length<0?b.length:length-n));if(r<0){if(length>=0)throw new EOFException();break;}if(r==0)continue;n+=r;if(n>capacity)throw new IOException("Превышен размер файла, лимит сеанса или свободное место");out.write(b,0,r);}}
            synchronized(this){if(!connected())throw new IOException("Сеанс закрыт");items.add(new Item(hex(16),cleanName(name),null,incoming,n,tmp));bytes+=n;kept=true;}
        }finally{if(!kept&&tmp!=null)tmp.delete();release(capacity);if(closed)dir.delete();}
    }
    private synchronized String listing(){StringBuilder b=new StringBuilder("[");for(Item i:items){if(b.length()>1)b.append(',');b.append("{\"id\":").append(json(i.id)).append(",\"name\":").append(json(i.name)).append(",\"incoming\":").append(i.incoming).append(",\"size\":").append(i.size).append(",\"text\":").append(i.text==null?"null":json(i.text)).append('}');}return b.append(']').toString();}
    private void loop(){while(alive()){try(Socket s=server.accept()){active=s;if(!alive())break;if(!sameNetwork(address,s.getInetAddress(),prefix))continue;s.setSoTimeout(5000);ScheduledFuture<?> limit=watchdog.schedule(()->closeSocket(s),90,TimeUnit.SECONDS);try{serve(s,limit);}catch(IOException|RuntimeException ignored){}finally{limit.cancel(false);active=null;}}catch(IOException|RejectedExecutionException e){break;}}close();}
    private static void closeSocket(Socket s){if(s!=null)try{s.close();}catch(IOException ignored){}}
    private static String line(InputStream in,int max)throws IOException{ByteArrayOutputStream b=new ByteArrayOutputStream();while(b.size()<max){int c=in.read();if(c<0)throw new EOFException();if(c=='\r'){if(in.read()!='\n')throw new IOException("line");return new String(b.toByteArray(),StandardCharsets.US_ASCII);}if(c<32||c>126)throw new IOException("header");b.write(c);}throw new IOException("header limit");}
    private static byte[] body(InputStream in,long n,int max)throws IOException{if(n<0||n>max)throw new IOException("body limit");byte[] b=new byte[(int)n];new DataInputStream(in).readFully(b);return b;}
    private void serve(Socket s,ScheduledFuture<?> limit)throws IOException{
        InputStream in=new BufferedInputStream(s.getInputStream());OutputStream out=new BufferedOutputStream(s.getOutputStream());String[] req=line(in,2048).split(" ");if(req.length!=3||!req[2].equals("HTTP/1.1"))return;
        Map<String,String> h=new HashMap<>();int total=0;for(int k=0;k<48;k++){String l=line(in,4096);total+=l.length();if(total>16384)return;if(l.isEmpty())break;if(k==47)return;int j=l.indexOf(':');if(j<=0)return;String key=l.substring(0,j).toLowerCase(Locale.ROOT);if(h.put(key,l.substring(j+1).trim())!=null)return;}
        String host=url().substring(7),origin=h.get("origin");if(!host.equals(h.get("host"))||(origin!=null&&!url().equals(origin))||"cross-site".equals(h.get("sec-fetch-site"))||h.containsKey("transfer-encoding")){reply(out,403,"text/plain","Forbidden",null);return;}
        boolean get=req[0].equals("GET"),post=req[0].equals("POST");String path=req[1];long n=-1;try{if(h.containsKey("content-length"))n=Long.parseLong(h.get("content-length"));}catch(NumberFormatException e){return;}
        if(!alive())return;
        if(get&&path.equals("/")){reply(out,200,"text/html; charset=utf-8",html,null);return;}
        if(get&&path.equals("/app.js")){reply(out,200,"application/javascript; charset=utf-8",js,null);return;}
        if(post&&!"1".equals(h.get("x-magic-drop"))){reply(out,403,"text/plain","Forbidden",null);return;}
        if(post&&path.equals("/pair")){int status=pair(s.getInetAddress(),new String(body(in,n,32),StandardCharsets.UTF_8));reply(out,status,"text/plain",status==200?"OK":"Код неверен или сеанс уже занят",status==200?"Set-Cookie: md="+token+"; HttpOnly; SameSite=Strict; Path=/\r\n":null);return;}
        if(!authenticate(s.getInetAddress(),h.get("cookie"))){reply(out,403,"text/plain","Нет подключения",null);return;}
        if(get&&path.equals("/list")){reply(out,200,"application/json; charset=utf-8",listing(),null);return;}
        if(post&&path.equals("/text")){try{addText(new String(body(in,n,MAX_TEXT),StandardCharsets.UTF_8),true);reply(out,200,"text/plain","OK",null);}catch(IOException e){reply(out,400,"text/plain","Не принято: лимит или сеанс закрыт",null);}return;}
        if(post&&path.startsWith("/upload?name=")){try{if(n<0||n>MAX_FILE)throw new IOException();limit.cancel(false);addFile(URLDecoder.decode(path.substring(13),"UTF-8"),in,n,true);reply(out,200,"text/plain","OK",null);}catch(IOException|IllegalArgumentException e){reply(out,400,"text/plain","Файл не принят: лимит или сеанс закрыт",null);}return;}
        if(get&&path.matches("/download/[a-f0-9]{32}")){Item i=find(path.substring(10));if(i!=null&&!i.incoming&&i.file!=null){limit.cancel(false);String encoded=URLEncoder.encode(i.name,"UTF-8").replace("+","%20");headers(out,200,"application/octet-stream",i.size,"Content-Disposition: attachment; filename=\"download.bin\"; filename*=UTF-8''"+encoded+"\r\n");try(InputStream f=new FileInputStream(i.file)){byte[] b=new byte[65536];int r;while(alive()&&(r=f.read(b))!=-1)out.write(b,0,r);}out.flush();return;}}
        reply(out,404,"text/plain","Not found",null);
    }
    private static void headers(OutputStream out,int status,String type,long length,String extra)throws IOException{String reason=status==200?"OK":status==403?"Forbidden":status==404?"Not Found":"Bad Request";String h="HTTP/1.1 "+status+" "+reason+"\r\nContent-Type: "+type+"\r\nContent-Length: "+length+"\r\nConnection: close\r\nCache-Control: no-store\r\nX-Content-Type-Options: nosniff\r\nX-Frame-Options: DENY\r\nReferrer-Policy: no-referrer\r\nContent-Security-Policy: default-src 'none'; script-src 'self'; style-src 'unsafe-inline'; connect-src 'self'; base-uri 'none'; form-action 'none'; frame-ancestors 'none'\r\n"+(extra==null?"":extra)+"\r\n";out.write(h.getBytes(StandardCharsets.US_ASCII));}
    private static void reply(OutputStream out,int status,String type,String value,String extra)throws IOException{reply(out,status,type,value.getBytes(StandardCharsets.UTF_8),extra);}
    private static void reply(OutputStream out,int status,String type,byte[] value,String extra)throws IOException{headers(out,status,type,value.length,extra);out.write(value);out.flush();}
    @Override public void close(){synchronized(this){if(closed)return;closed=true;peer=null;items.clear();}try{server.close();}catch(IOException ignored){}closeSocket(active);watchdog.shutdownNow();File[] files=dir.listFiles();if(files!=null)for(File f:files)f.delete();dir.delete();}
}
