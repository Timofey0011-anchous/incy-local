package local;
import java.io.*;import java.nio.file.*;import java.net.*;import java.util.*;import java.util.concurrent.atomic.*;
import kotlin.coroutines.*;import kotlinx.coroutines.*;
import llc.itdev.incy.domain.model.RoutingProfile;
public class GeoTest {
 static volatile boolean fail;
 public static void run(Object repo)throws Exception{
 Path root=Path.of(System.getProperty("jpackage.app-path")).getParent();
 Path original=root.resolve("config/data/geo_profiles/bcf6c8");
 var requests=new AtomicInteger();
 try(var sock=new ServerSocket(0,4,InetAddress.getByName("127.0.0.1"))){
 Thread w=new Thread(()->{while(!sock.isClosed())try(Socket client=sock.accept()){client.setSoTimeout(5000);var r=new BufferedReader(new InputStreamReader(client.getInputStream()));String req=r.readLine();while(!r.readLine().isEmpty()){}requests.incrementAndGet();
 boolean err=fail||req.contains("sha256");String name=req.contains("/geoip")?"geoip.dat":"geosite.dat";
 byte[] b=err?new byte[0]:Files.readAllBytes(original.resolve(name));
 client.getOutputStream().write(("HTTP/1.1 "+(err?"503 Service Unavailable":"200 OK")+"\r\nConnection: close\r\nContent-Type: application/octet-stream\r\nContent-Length: "+b.length+"\r\n\r\n").getBytes());client.getOutputStream().write(b);}catch(Exception e){}});
 w.setDaemon(true);w.start();
 String url="http://127.0.0.1:"+sock.getLocalPort()+"/";
 var obj=new org.json.JSONObject().put("Name","Local QA").put("id","qa").put("Geoipurl",url+"geoip.dat").put("Geositeurl",url+"geosite.dat").put("geoUpdateIntervalHours",0);
 var p=kotlinx.serialization.json.Json.Default.decodeFromString(RoutingProfile.Companion.serializer(),obj.toString());
 var dir=((File)repo.getClass().getMethod("b",p.getClass()).invoke(repo,p)).toPath();assert dir.startsWith(root);
 BuildersKt.runBlocking(EmptyCoroutineContext.INSTANCE,(a,b)->{try{return repo.getClass().getMethod("a",p.getClass(),Continuation.class).invoke(repo,p,b);}catch(Exception e){throw new RuntimeException(e);}});
 for(int i=0;i<2;i++){
 fail=i==1;
 Object result=BuildersKt.runBlocking(EmptyCoroutineContext.INSTANCE,(a,b)->{try{return repo.getClass().getMethod("a",p.getClass(),boolean.class,boolean.class,Continuation.class).invoke(repo,p,true,false,b);}catch(Exception e){throw new RuntimeException(e);}});
 System.out.println("Geo "+i+" "+requests.get()+" "+result.getClass());
 for(String name:List.of("geoip.dat","geosite.dat"))assert Files.mismatch(original.resolve(name),dir.resolve(name))==-1;
 System.out.println("geo integrity OK");}
 }}
}
