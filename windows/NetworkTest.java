package local;
import java.io.*;import java.net.*;import java.util.*;import java.nio.file.*;import java.lang.reflect.*;import java.util.concurrent.atomic.*;
import kotlin.coroutines.*;import kotlinx.coroutines.*;import kotlinx.coroutines.flow.*;
public class NetworkTest {
 static Class<?> cls(String s)throws Exception{return Class.forName("llc.itdev.incy."+s);}
 static Object make(String s,Object... args)throws Exception{for(var c:cls(s).getConstructors())if(c.getParameterCount()==args.length)return c.newInstance(args);throw new Exception(s);}
 static Object first(Object o,String name)throws Exception{Flow<?> flow=(Flow<?>)o.getClass().getMethod(name).invoke(o);return BuildersKt.runBlocking(EmptyCoroutineContext.INSTANCE,(a,b)->FlowKt.first(flow,b));}
 static Object fetch(Object o,String m,String s)throws Exception{
 Method fn=o.getClass().getMethod(m,String.class,boolean.class,Continuation.class);
 return BuildersKt.runBlocking(EmptyCoroutineContext.INSTANCE,(a,b)->{try{return fn.invoke(o,s,false,b);}catch(Exception e){throw new RuntimeException(e);}});}
 static volatile int mode;
 static AtomicInteger requests=new AtomicInteger();
 public static void run(Object pm,Object routes)throws Exception{
 var root=Path.of(System.getProperty("jpackage.app-path")).getParent();
 var platform=cls("platform.c");
 File file=(File)platform.getMethod("getDatabaseFile").invoke(platform.getField("INSTANCE").get(null));
 if(!file.toPath().normalize().startsWith(root.resolve("config"))||file.exists())throw new Exception("Test requires isolated empty database");
 Files.createDirectories(file.getParentFile().toPath());
 var builder=cls("data.local.a");var db=builder.getMethod("a").invoke(builder.getField("a").get(null));
 var servers=make("data.c.e",make("data.local.c",db),pm);
 var repo=make("data.c.f",make("data.local.e",db),make("data.b.g"),servers,routes,pm,make("data.b.c"),make("service.o"),make("service.O",routes));
 try(ServerSocket sock=new ServerSocket(0,4,InetAddress.getByName("127.0.0.1"))){
 Thread worker=new Thread(()->{while(!sock.isClosed())try(Socket client=sock.accept()){client.setSoTimeout(5000);var r=new BufferedReader(new InputStreamReader(client.getInputStream()));while(!r.readLine().isEmpty()){}requests.incrementAndGet();
 String raw="vless://11111111-2222-4333-8444-555555555555@192.0.2.1:443?security=tls&type=tcp&sni=example.org#";
 String text=mode==0?raw+"Zulu\n"+raw.replace(".1:",".2:")+"Alpha\n":mode==1?raw+"Changed\n":mode==2?"":"bad-data";
 String out="HTTP/1.1 "+(mode==2?"503 Service Unavailable":"200 OK")+"\r\nConnection: close\r\nContent-Type: text/plain\r\nprofile-update-interval: 1\r\nContent-Length: "+text.length()+"\r\n\r\n"+text;
 client.getOutputStream().write(out.getBytes());}catch(Exception ignore){}});
 worker.setDaemon(true);worker.start();
 String url="http://127.0.0.1:"+sock.getLocalPort()+"/fixture";
 Object result=fetch(repo,"a",url);
 System.out.println("add "+result.getClass()+" requests "+requests);
 var entries=(List)first(repo,"b");System.out.println("subscriptions "+entries.size());assert entries.size()==1;
 var sub=(llc.itdev.incy.domain.model.Subscription)entries.get(0);assert sub.h().equals(url)&&sub.X()==Daily.DAY;
 if(Daily.DAY<10000){mode=1;Object auto=make("service.U",repo,pm);auto.getClass().getMethod("a").invoke(auto);auto.getClass().getMethod("a").invoke(auto);long deadline=System.currentTimeMillis()+8000;while(requests.get()<2 && System.currentTimeMillis()<deadline)Thread.sleep(100);Thread.sleep(300);System.out.println("Auto requests incl import "+requests+" rows "+((List)first(servers,"a")).size());assert requests.get()==2&&((List)first(servers,"a")).size()==1;return;}for(int i=0;i<4;i++){mode=i;if(i>0)System.out.println("refresh "+fetch(repo,"b",sub.a()).getClass());
 var list=(List)first(servers,"a");System.out.println("rows "+list.size()+" requests "+requests);
 assert Test.field(list.get(0),"name").equals(i==0?"Alpha":"Changed");System.out.println("name order/retention OK");
 assert list.size()==(i==0?2:1);assert ((llc.itdev.incy.domain.model.Subscription)((List)first(repo,"b")).get(0)).h().equals(url);}
 }}
}
