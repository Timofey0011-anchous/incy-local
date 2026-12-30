package local;
import java.nio.file.*;
import java.util.List;
import org.json.*;
import llc.itdev.incy.domain.model.*;
import llc.itdev.incy.data.local.PreferencesManager.Preferences;
import kotlinx.serialization.json.Json;
public class DailyTest {
 public static void main(String[] args)throws Exception{
 for(String c:new String[]{"b.c.c.s","b.c.c.l","b.c.c.u","service.U$h$1$1","service.O","service.O$d","data.c.f$o"})Class.forName("llc.itdev.incy."+c,false,DailyTest.class.getClassLoader()).getDeclaredMethods();
 var json=Json.Default;
 var ps=Preferences.Companion.serializer();
 for(int hours:new int[]{0,1,6,24,72,168}){
 var raw=new JSONObject().put("serverSortOrder","ping").put("autoUpdateEnabled",false).put("autoUpdateInterval",hours*60).put("selectedServerId","preserve-id");
 var p=json.decodeFromString(ps,raw.toString());
 for(int i=0;i<2;i++){
 assert p.M()&&p.N()==1440&&"name".equals(p.U())&&"preserve-id".equals(Test.field(p,"selectedServerId"));p=json.decodeFromString(ps,json.encodeToString(ps,p));}
 var rs=RoutingProfile.Companion.serializer();
 var profile=json.decodeFromString(rs,new JSONObject().put("id","sample").put("Name","Test").put("Geoipurl","https://example.org/a.dat").put("geoUpdateIntervalHours",hours).put("providerGeoUpdateIntervalHours",hours).put("UseChunkFiles",true).toString());
 assert profile.H()==24L&&profile.p().equals("https://example.org/a.dat");
 var ss=Subscription.Companion.serializer();
 long now=System.currentTimeMillis();
 var entry=new JSONObject().put("id","abc").put("name","Test").put("url","https://example.org/sub").put("updateInterval",hours*3600000L).put("updateIntervalOverride",hours*60000L).put("lastUpdated",now);
 var sub=json.decodeFromString(ss,entry.toString());
 assert sub.T()&&sub.X()==Daily.DAY&&sub.a(120000L)==now+Daily.DAY&&Daily.linked(sub);
 assert json.decodeFromString(ss,json.encodeToString(ss,sub)).h().equals("https://example.org/sub");
 assert !Daily.linked(json.decodeFromString(ss,entry.put("url","vless://test").toString()));
 }
 var dir=Files.createTempDirectory("daily-test");
 try{
 var prefs=dir.resolve("preferences.json");
 Files.writeString(prefs,"{\"selectedServerId\":\"fixture\",\"unknown\":true,\"autoUpdateEnabled\":false}");
 Daily.migrate(prefs.toFile());
 var migrated=Files.readString(prefs);
 var saved=new JSONObject(migrated);
 assert saved.getBoolean("unknown")&&saved.getString("selectedServerId").equals("fixture");
 assert saved.getBoolean("autoUpdateEnabled")&&saved.getInt("autoUpdateInterval")==1440;
 Daily.migrate(prefs.toFile());assert Files.readString(prefs).equals(migrated);
 Files.writeString(prefs,"{broken");Daily.migrate(prefs.toFile());assert Files.readString(prefs).equals("{broken");
 long now=System.currentTimeMillis();assert Daily.due(dir.toFile(),"a","b",now,now);
 for(String s:new String[]{"geoip","geosite"})Files.writeString(dir.resolve(s+".dat"),"last-good");
 assert !Daily.due(dir.toFile(),"a","b",now,now+Daily.DAY-1);
 assert Daily.due(dir.toFile(),"a","b",now,now+Daily.DAY);
 if(Daily.DAY<10000){Thread.sleep(Daily.DAY+20);assert Daily.due(dir.toFile(),"a","b",now,System.currentTimeMillis());}
 }finally{
 for(String file:List.of("geoip.dat","geosite.dat","preferences.json"))Files.deleteIfExists(dir.resolve(file));
 Files.delete(dir);
 }
 System.out.println("Daily test OK "+Daily.DAY);
 }
}
