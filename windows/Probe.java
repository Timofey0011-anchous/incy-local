package local;
import java.io.*;import java.util.Objects;import java.nio.file.*;
public class Probe {
 static void checkPortableTun(Path root)throws Exception{
 var type=Class.forName("llc.itdev.incy.platform.WindowsTunWorker");
 var worker=type.getField("INSTANCE").get(null);
 var trusted=type.getDeclaredMethod("trustedWorker");
 trusted.setAccessible(true);
 File image=(File)trusted.invoke(worker);
 assert Files.isSameFile(image.toPath(),root.resolve("app/resources/bin/incy-worker.exe"));
 var connect=type.getDeclaredMethod("connectService",long.class);
 connect.setAccessible(true);
 assert connect.invoke(worker,System.nanoTime()+1_000_000_000L)==null : "Portable TUN contacted the system service";
 System.out.println("Portable TUN verified");
 }
 public static void main(String[] args)throws Exception{
 Path root=Path.of(System.getProperty("jpackage.app-path")).getParent();
 try(PrintStream log=new PrintStream(root.resolve("probe.txt").toFile())){
 System.setOut(log);System.setErr(log);
 try{
 System.out.println(System.getProperty("java.version"));Class<?> paths=Class.forName("llc.itdev.incy.platform.c");
 File dir=(File)paths.getMethod("getConfigDir").invoke(paths.getField("INSTANCE").get(null));
 System.out.println(dir);assert Files.isSameFile(dir.toPath(),root.resolve("config"));
 checkPortableTun(root);
 DailyTest.main(args);
 var pm=new llc.itdev.incy.data.local.PreferencesManager();
 var current=pm.b();var js=new org.json.JSONObject(Files.readString(root.resolve("config/preferences.json")));for(String key:js.keySet())if(!Objects.equals(js.get(key),Test.field(current,key)))throw new AssertionError(key);
 var repoType=Class.forName("llc.itdev.incy.data.c.d");var repo=repoType.getConstructor(pm.getClass(),File.class,File.class,File.class,int.class).newInstance(pm,null,null,null,14);
 var profile=kotlinx.serialization.json.Json.Default.decodeFromString(llc.itdev.incy.domain.model.RoutingProfile.Companion.serializer(),Files.readString(root.resolve("config/routing/"+Test.field(current,"selectedProfileId")+".json")));
 System.out.println("geo "+repoType.getMethod("c",profile.getClass()).invoke(repo,profile));var flow=(kotlinx.coroutines.flow.Flow<?>)repoType.getMethod("c").invoke(repo);Object active=kotlinx.coroutines.BuildersKt.runBlocking(kotlin.coroutines.EmptyCoroutineContext.INSTANCE,(scope,cont)->kotlinx.coroutines.flow.FlowKt.first(flow,cont));System.out.println("selected "+Test.field(active,"id"));assert Test.field(active,"id").equals(Test.field(current,"selectedProfileId"));System.out.println("verified");GeoTest.run(repo);NetworkTest.run(pm,repo);
 }catch(Throwable ex){ex.printStackTrace(log);log.flush();System.exit(1);}
 }System.exit(0);}
}
