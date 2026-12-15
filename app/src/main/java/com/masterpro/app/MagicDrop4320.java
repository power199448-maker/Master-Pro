package com.masterpro.app;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.zip.*;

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
    private final long deadline;
    private final Set<Socket> sockets=ConcurrentHashMap.newKeySet();
    private final ThreadPoolExecutor workers=new ThreadPoolExecutor(4,4,0L,TimeUnit.MILLISECONDS,new ArrayBlockingQueue<>(4));
    private final Map<String,Transfer> transfers=new ConcurrentHashMap<>();
    private final Semaphore bulk=new Semaphore(2);
    static final class Transfer {
        final String id,name,direction; final long size,started=System.nanoTime(); final Socket socket; volatile long done; volatile long last=System.nanoTime(); volatile boolean cancelled;
        Transfer(String id,String name,String direction,long size,Socket socket){this.id=id;this.name=name;this.direction=direction;this.size=size;this.socket=socket;}
        void advance(long bytes){done+=bytes;last=System.nanoTime();}
        long speed(){return (long)(done/Math.max(0.001,(System.nanoTime()-started)/1e9));}
    }
    List<Transfer> progress(){return new ArrayList<>(transfers.values());}
    private Transfer begin(String name,String direction,long size,Socket socket){Transfer t=new Transfer(hex(16),cleanName(name),direction,size,socket);transfers.put(t.id,t);return t;}
    boolean cancel(String id){Transfer t=transfers.get(id);if(t==null)return false;t.cancelled=true;closeSocket(t.socket);return true;}
    private void check(Transfer t)throws IOException{if(!alive()||t.cancelled)throw new IOException("Передача прервана");}
    private String progressJson(){StringBuilder b=new StringBuilder("[");for(Transfer t:progress()){if(b.length()>1)b.append(',');b.append("{\"id\":").append(json(t.id)).append(",\"name\":").append(json(t.name)).append(",\"direction\":").append(json(t.direction)).append(",\"size\":").append(t.size).append(",\"done\":").append(t.done).append(",\"speed\":").append(t.speed()).append('}');}return b.append(']').toString();}
    private final ScheduledExecutorService watchdog=Executors.newSingleThreadScheduledExecutor();
    private final InetAddress address; private final int prefix;
    private final List<Item> items=new ArrayList<>(); private volatile boolean closed;
    private final String code, token; private InetAddress peer; private int failures; private long bytes; private int reserved; private long reservedBytes;
    MagicDrop4320(InetAddress address,int prefix,File dir,byte[] html,byte[] js) throws IOException {
        this(address,prefix,dir,html,js,TTL);
    }
    MagicDrop4320(InetAddress address,int prefix,File dir,byte[] html,byte[] js,long duration) throws IOException {
        if(duration<0||duration>2*60*60*1000L)throw new IOException("duration");
        deadline=duration==0?Long.MAX_VALUE:System.nanoTime()+TimeUnit.MILLISECONDS.toNanos(duration);
        if(!(address instanceof Inet4Address)||prefix<8||prefix>32||(!address.isSiteLocalAddress()&&!address.isLoopbackAddress()))throw new IOException("private IPv4 required");
        this.address=address;this.prefix=prefix;this.dir=dir;this.html=html;this.js=js;
        code=String.format(Locale.ROOT,"%08d",random.nextInt(100000000));token=hex(32);
        if(!dir.mkdir())throw new IOException("cache directory");
        server=new ServerSocket();
        try{server.bind(new InetSocketAddress(address,0),4);}catch(IOException e){server.close();dir.delete();throw e;}
        if(duration>0)watchdog.schedule(this::close,duration,TimeUnit.MILLISECONDS);
        watchdog.scheduleWithFixedDelay(()->{for(Transfer t:progress())if(t.socket!=null&&System.nanoTime()-t.last>TimeUnit.SECONDS.toNanos(45))cancel(t.id);},5,5,TimeUnit.SECONDS);
        Thread t=new Thread(this::loop,"MagicDrop-LAN");t.setDaemon(true);t.start();
    }
    String url(){return "http://"+address.getHostAddress()+":"+server.getLocalPort();}
    String code(){return code;}
    long remaining(){return deadline==Long.MAX_VALUE?-1:Math.max(0,TimeUnit.NANOSECONDS.toSeconds(deadline-System.nanoTime()));}
    String remainingLabel(){long r=remaining();return r<0?"До завершения":((r+59)/60)+" мин";}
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
        addFile(name,in,length,incoming,null);
    }
    private void addFile(String name,InputStream in,long length,boolean incoming,Socket socket)throws IOException{
        long capacity=reserveFile(length);File tmp=null;boolean kept=false;Transfer t=begin(name,incoming?"upload":"prepare",length,socket);
        try{tmp=File.createTempFile("transfer-",".tmp",dir);long n=0;byte[] b=new byte[65536];try(OutputStream out=new FileOutputStream(tmp)){
            while(length<0||n<length){check(t);int r=in.read(b,0,(int)Math.min(b.length,length<0?b.length:length-n));if(r<0){if(length>=0)throw new EOFException();break;}if(r==0)continue;n+=r;if(n>capacity)throw new IOException("Превышен размер файла, лимит сеанса или свободное место");out.write(b,0,r);t.advance(r);}}
            if(socket==null&&length>=0&&in.read()!=-1)throw new IOException("Размер файла изменился");check(t);synchronized(this){if(!connected())throw new IOException("Сеанс закрыт");items.add(new Item(hex(16),cleanName(name),null,incoming,n,tmp));bytes+=n;kept=true;}
        }finally{if(!kept&&tmp!=null)tmp.delete();release(capacity);transfers.remove(t.id);if(closed)dir.delete();}
    }
    private synchronized String listing(){StringBuilder b=new StringBuilder("[");for(Item i:items){if(b.length()>1)b.append(',');b.append("{\"id\":").append(json(i.id)).append(",\"name\":").append(json(i.name)).append(",\"incoming\":").append(i.incoming).append(",\"size\":").append(i.size).append(",\"text\":").append(i.text==null?"null":json(i.text)).append('}');}return b.append(']').toString();}
    private void loop(){while(alive()){try{Socket socket=server.accept();if(!alive()||!sameNetwork(address,socket.getInetAddress(),prefix)){closeSocket(socket);continue;}sockets.add(socket);try{workers.execute(()->handle(socket));}catch(RejectedExecutionException e){sockets.remove(socket);closeSocket(socket);}}catch(IOException e){break;}}close();}
    private void handle(Socket s){ScheduledFuture<?> limit=null;try(Socket socket=s){if(!alive())return;s.setSoTimeout(5000);limit=watchdog.schedule(()->closeSocket(s),90,TimeUnit.SECONDS);serve(s,limit);}catch(IOException|RuntimeException ignored){}finally{if(limit!=null)limit.cancel(false);sockets.remove(s);}}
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
        if(get&&path.equals("/progress")){reply(out,200,"application/json; charset=utf-8",progressJson(),null);return;}
        if(post&&path.matches("/cancel/[a-f0-9]{32}")){reply(out,cancel(path.substring(8))?200:404,"text/plain","OK",null);return;}
        if(get&&path.equals("/list")){reply(out,200,"application/json; charset=utf-8",listing(),null);return;}
        if(post&&path.equals("/text")){try{addText(new String(body(in,n,MAX_TEXT),StandardCharsets.UTF_8),true);reply(out,200,"text/plain","OK",null);}catch(IOException e){reply(out,400,"text/plain","Не принято: лимит или сеанс закрыт",null);}return;}
        boolean transfer=(post&&path.startsWith("/upload?name="))||(get&&(path.equals("/download-all")||path.matches("/download/[a-f0-9]{32}")));
        if(transfer&&!bulk.tryAcquire()){reply(out,429,"text/plain","Дождитесь завершения текущей передачи",null);return;}
        try{
        if(post&&path.startsWith("/upload?name=")){try{if(n<0||n>MAX_FILE)throw new IOException();limit.cancel(false);addFile(URLDecoder.decode(path.substring(13),"UTF-8"),in,n,true,s);reply(out,200,"text/plain","OK",null);}catch(IOException|IllegalArgumentException e){reply(out,400,"text/plain","Файл не принят: лимит или сеанс закрыт",null);}return;}
        if(get&&path.equals("/download-all")){
            List<Item> files=new ArrayList<>();long zipTotal=0;for(Item i:snapshot())if(!i.incoming&&i.file!=null){files.add(i);zipTotal+=i.size;}
            if(!files.isEmpty()){limit.cancel(false);Transfer t=begin("Magic-Drop.zip","download",zipTotal,s);try{headers(out,200,"application/zip",-1,"Content-Disposition: attachment; filename=\"Magic-Drop.zip\"\r\n");try(ZipOutputStream zip=new ZipOutputStream(out)){zip.setLevel(0);Set<String> names=new HashSet<>();byte[] b=new byte[65536];for(Item i:files){String name=i.name;int k=1;while(!names.add(name.toLowerCase(Locale.ROOT)))name=(k++)+"-"+i.name;zip.putNextEntry(new ZipEntry(name));try(InputStream f=new FileInputStream(i.file)){int r;while((r=f.read(b))!=-1){check(t);zip.write(b,0,r);t.advance(r);}}zip.closeEntry();}check(t);zip.finish();zip.flush();}}finally{transfers.remove(t.id);}return;}
        }
        if(get&&path.matches("/download/[a-f0-9]{32}")){Item i=find(path.substring(10));if(i!=null&&!i.incoming&&i.file!=null){
            limit.cancel(false);long offset=0,end=i.size-1;boolean partial=false;String range=h.get("range");if(range!=null){try{if(!range.matches("bytes=[0-9]+-[0-9]*"))throw new IllegalArgumentException();String[] parts=range.substring(6).split("-",-1);offset=Long.parseLong(parts[0]);if(!parts[1].isEmpty())end=Math.min(end,Long.parseLong(parts[1]));if(offset>end||offset>=i.size)throw new IllegalArgumentException();partial=true;}catch(IllegalArgumentException e){reply(out,416,"text/plain","Range not satisfiable","Content-Range: bytes */"+i.size+"\r\n");return;}}
            String encoded=URLEncoder.encode(i.name,"UTF-8").replace("+","%20");long count=end-offset+1;Transfer t=begin(i.name,"download",count,s);try{headers(out,partial?206:200,"application/octet-stream",count,"Content-Disposition: attachment; filename=\"download.bin\"; filename*=UTF-8''"+encoded+"\r\nAccept-Ranges: bytes\r\n"+(partial?"Content-Range: bytes "+offset+"-"+end+"/"+i.size+"\r\n":""));try(RandomAccessFile f=new RandomAccessFile(i.file,"r")){f.seek(offset);byte[] b=new byte[65536];while(t.done<count){check(t);int r=f.read(b,0,(int)Math.min(b.length,count-t.done));if(r<0)throw new EOFException();out.write(b,0,r);t.advance(r);}}out.flush();}finally{transfers.remove(t.id);}return;}}
        reply(out,404,"text/plain","Not found",null);
        }finally{if(transfer)bulk.release();}
    }
    private static void headers(OutputStream out,int status,String type,long length,String extra)throws IOException{String reason=status==200?"OK":status==206?"Partial Content":status==416?"Range Not Satisfiable":status==429?"Too Many Requests":status==403?"Forbidden":status==404?"Not Found":"Bad Request";String h="HTTP/1.1 "+status+" "+reason+"\r\nContent-Type: "+type+"\r\n"+(length>=0?"Content-Length: "+length+"\r\n":"")+"Connection: close\r\nCache-Control: no-store\r\nX-Content-Type-Options: nosniff\r\nX-Frame-Options: DENY\r\nReferrer-Policy: no-referrer\r\nContent-Security-Policy: default-src 'none'; script-src 'self'; style-src 'unsafe-inline'; connect-src 'self'; base-uri 'none'; form-action 'none'; frame-ancestors 'none'\r\n"+(extra==null?"":extra)+"\r\n";out.write(h.getBytes(StandardCharsets.US_ASCII));}
    private static void reply(OutputStream out,int status,String type,String value,String extra)throws IOException{reply(out,status,type,value.getBytes(StandardCharsets.UTF_8),extra);}
    private static void reply(OutputStream out,int status,String type,byte[] value,String extra)throws IOException{headers(out,status,type,value.length,extra);out.write(value);out.flush();}
    @Override public void close(){synchronized(this){if(closed)return;closed=true;peer=null;items.clear();}try{server.close();}catch(IOException ignored){}for(Transfer t:progress())t.cancelled=true;for(Socket socket:sockets)closeSocket(socket);workers.shutdownNow();watchdog.shutdownNow();File[] files=dir.listFiles();if(files!=null)for(File f:files)f.delete();dir.delete();}
}
