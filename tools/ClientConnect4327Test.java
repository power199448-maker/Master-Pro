package com.masterpro.app;
public final class ClientConnect4327Test {
 static int n;static void ok(boolean v){n++;if(!v)throw new AssertionError("Check "+n);}
 static void good(String input,int service,String result){MagicClientConnect4327.Link l=MagicClientConnect4327.parse(input);ok(l!=null&&l.service==service&&l.url.equals(result));}
 static void bad(String input){ok(MagicClientConnect4327.parse(input)==null);}
 public static void main(String[] args){
  good("https://www.avito.ru/user/abc123/profile?src=sharing",0,"https://www.avito.ru/user/abc123/profile");
  good("https://m.avito.ru/user/abc/profile/",0,"https://www.avito.ru/user/abc/profile");
  good("avito.ru/user/abc/profile",0,"https://www.avito.ru/user/abc/profile");
  // Employer profile share format, using a synthetic ID.
  String brand="https://www.avito.ru/brands/i1234567890";
  good(brand+"?src=sharing",0,brand);
  good("https://m.avito.ru/brands/i1234567890/",0,brand);
  good("avito.ru/brands/i1234567890",0,brand);
  ok(MagicClientConnect4327.extract("Профиль пользователя\n"+brand+"?src=sharing").url.equals(brand));
  ok(MagicClientConnect4327.extract(brand+" "+brand+"?src=sharing").url.equals(brand));
  ok(MagicClientConnect4327.extract(brand+" https://www.avito.ru/user/abc/profile")==null);
  ok(MagicClientConnect4327.extract(brand+" https://www.avito.ru/brands/i2")==null);
  for(String invalid:new String[]{"https://www.avito.ru/brands/", "https://www.avito.ru/brands/i", "https://www.avito.ru/brands/123", "https://www.avito.ru/brands/ijunk", "https://www.avito.ru/brands/i123/extra", "https://www.avito.ru/brands/i%31", "https://www.avito.ru/brands/i"+"1".repeat(33), "http://www.avito.ru/brands/i123", "https://www.avito.ru.evil.test/brands/i123", "https://evil.test@www.avito.ru/brands/i123", "https://www.avito.ru:443/brands/i123", "https://www.avito.ru/brands/i123#fragment"})bad(invalid);
  bad("@example_user");
  bad("t.me/example_user");
  bad("https://telegram.me/example_user/");
  bad("https://t.me/+79990000000");
  bad("https://max.ru/u/Abc_123-xyz");
  bad("max.ru/u/ABC");
  for(String invalid:new String[]{null,""," ","http://t.me/user","javascript:alert(1)","intent://t.me/user","https://t.me.evil.test/user","https://t.me@evil.test/user","https://evil.test@t.me/user","https://t.me:443/user","https://t.me/user#foo","https://t.me/../user","https://t.me/%75ser","https://t.me/joinchat/abc","https://t.me/+invite","https://t.me/share?url=x","https://avito.ru/profile/messenger","https://avito.ru/user/abc","https://avito.ru/user/abc/profile/extra","https://max.ru/join/abc","https://max.ru/12345","https://max.ru/u/","https://max.ru/u/%2fabc","https://max.ru.evil.test/u/abc","https://t.me/"+"x".repeat(9000)})bad(invalid);
  ok(MagicClientConnect4327.extract("Профиль клиента: https://www.avito.ru/user/abc/profile?src=sharing\nАвито").service==0);
  ok(MagicClientConnect4327.extract("Ссылка: https://max.ru/u/Abc.")==null);
  ok(MagicClientConnect4327.extract("https://t.me/a https://t.me/b")==null);
  ok(MagicClientConnect4327.extract("https://t.me/a https://t.me/a")==null);
  ok(MagicClientConnect4327.extract("Обычный текст")==null);
  String k=MagicClientConnect4327.key("owner","phone:123",0);ok(k.length()==64);ok(k.equals(MagicClientConnect4327.key("owner","phone:123",0)));ok(!k.equals(MagicClientConnect4327.key("other","phone:123",0)));ok(!k.equals(MagicClientConnect4327.key("owner","phone:124",0)));ok(!k.equals(MagicClientConnect4327.key("owner","phone:123",1)));ok(!MagicClientConnect4327.key("ab","c",0).equals(MagicClientConnect4327.key("a","bc",0)));
  try{MagicClientConnect4327.key("","client",0);throw new AssertionError();}catch(IllegalArgumentException e){ok(true);}
  try{MagicClientConnect4327.key("a","b",3);throw new AssertionError();}catch(IllegalArgumentException e){ok(true);}
  // Share format from Avito: tracking query, arbitrary caption and Unicode separators.
  String profile="https://www.avito.ru/user/0123456789abcdef0123456789abcdef/profile";
  for(String sep:new String[]{" ","\n","\t","\u00a0","\u202f","\u2003","\u0085","\u2028","\u2029"}){
   MagicClientConnect4327.Link l=MagicClientConnect4327.extract("Профиль:"+sep+profile+"?src=sharing"+sep+"Авито");
   ok(l!=null&&l.service==0&&l.url.equals(profile));
  }
  ok(MagicClientConnect4327.extract("https://t.me/a\u0085https://t.me/b")==null);
  ok(MagicClientConnect4327.extract("https://t.me/a\u202fhttps://t.me/b")==null);
  ok(MagicClientConnect4327.extract("https://t.me/a\u00a0https://t.me/a")==null);
  ok(MagicClientConnect4327.extract("Авито\n"+profile+"?src=sharing\n").url.equals(profile));
  ok(MagicClientConnect4327.SERVICES.length==1&&MagicClientConnect4327.SERVICES[0].equals("Авито"));
  ok(MagicClientConnect4327.extract(profile+" https://t.me/example").url.equals(profile));
  ok(MagicClientConnect4327.extract(profile+" https://max.ru/u/abc").url.equals(profile));
  ok(MagicClientConnect4327.extract(profile+" https://avito.ru/user/other/profile")==null);
  ok(MagicClientConnect4327.extract(profile+" "+profile+"?src=sharing").url.equals(profile));
  bad("https://avito.ru.evil.test/user/abc/profile");bad("https://evil.test@avito.ru/user/abc/profile");bad("http://avito.ru/user/abc/profile");bad("https://avito.ru:443/user/abc/profile");bad("https://avito.ru/user/abc/profile#x");
  ok(k.equals("d364d65667e13ed4133a43e1e89b369ecda130c83f5bdc79a3a0a637208111b9"));
  ok(MagicClientConnect4327.key("owner","phone:123",2).length()==64);
  System.out.println("Magic Client Connect: "+n+" checks passed");
 }
}
