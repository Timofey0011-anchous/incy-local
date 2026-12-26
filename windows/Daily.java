package local;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.atomic.*;
import llc.itdev.incy.domain.model.RoutingProfile;
public final class Daily {
 public static synchronized void migrate(File file){
  if(!file.getName().equals("preferences.json"))return;
  normalize(file.toPath(),false);
  File[] profiles=new File(file.getParentFile(),"routing").listFiles((dir,n)->n.endsWith(".json"));
  if(profiles!=null)for(File profile:profiles)normalize(profile.toPath(),true);
 }
 static void normalize(Path path,boolean profile){
  if(!Files.isRegularFile(path,LinkOption.NOFOLLOW_LINKS))return;
  Path tmp=null;
  try{
   var json=new org.json.JSONObject(Files.readString(path));
   if(profile){
    if(!json.has("id")||json.optLong("geoUpdateIntervalHours",-1)==24)return;
    json.put("geoUpdateIntervalHours",24);
   }else{
    if(json.optBoolean("autoUpdateEnabled")&&json.optInt("autoUpdateInterval")==1440&&"name".equals(json.optString("serverSortOrder")))return;
    json.put("autoUpdateEnabled",true).put("autoUpdateInterval",1440).put("serverSortOrder","name");
   }
   tmp=Files.createTempFile(path.toAbsolutePath().getParent(),".daily-",".tmp");
   Files.writeString(tmp,json.toString(2));Files.move(tmp,path,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
  }catch(IOException|RuntimeException ignored){}finally{if(tmp!=null)try{Files.deleteIfExists(tmp);}catch(IOException ignored){}}
 }

 public static final long DAY=86_400_000L;
 private static final AtomicLong wake=new AtomicLong(Long.MAX_VALUE);
 private static final Long INTERVAL=DAY;
 public static Long interval(Long orig,String url){
  if(url==null)return orig;
  String s=url.strip();
  return s.regionMatches(true,0,"https://",0,8)||s.regionMatches(true,0,"http://",0,7)?INTERVAL:orig;
 }
 public static boolean due(File folder,String ip,String site,Long last,long now){
 boolean hasIP=ip!=null&&!ip.isBlank(),hasSite=site!=null&&!site.isBlank();
 if(!hasIP&&!hasSite)return false;
 boolean missing=hasIP&&new File(folder,"geoip.dat").length()==0||hasSite&&new File(folder,"geosite.dat").length()==0;
 boolean run=missing||last==null||last>now||now-last>=DAY;
 wake.accumulateAndGet(run?now+900000L:last+DAY,Math::min);return run;}
 private static final Map<String,Long> checked=new HashMap<>();
 private static final Set<String> scheduled=new HashSet<>();
 static String key(RoutingProfile p){return p.p()+"\n"+p.q();}
 public static synchronized void begin(Iterable<RoutingProfile> all){
  checked.clear();scheduled.clear();
  for(RoutingProfile p:all)if(p.J()!=null&&p.J()<=System.currentTimeMillis())checked.merge(key(p),p.J(),Math::max);
 }
 public static boolean linked(llc.itdev.incy.domain.model.Subscription s){return interval(null,s.h())!=null;}


 public static synchronized boolean check(RoutingProfile profile,long ignored,int flags,Object repo){
 String id=key(profile);
 if(!scheduled.add(id))return false;try{File dir=(File)repo.getClass().getMethod("b",RoutingProfile.class).invoke(repo,profile);return due(dir,profile.p(),profile.q(),checked.getOrDefault(id,profile.J()),System.currentTimeMillis());}
 catch(ReflectiveOperationException ex){throw new IllegalStateException(ex);}}
 public static kotlinx.coroutines.flow.Flow<List<llc.itdev.incy.domain.model.VLESSConfig>> order(kotlinx.coroutines.flow.Flow<List<llc.itdev.incy.domain.model.VLESSConfig>> source){
  java.text.Collator names=java.text.Collator.getInstance(Locale.forLanguageTag("ru-RU"));
  names.setStrength(java.text.Collator.SECONDARY);
  var byName=Comparator.comparing(llc.itdev.incy.domain.model.VLESSConfig::b,names);
  return kotlinx.coroutines.flow.FlowKt.map(source,(data,continuation)->{
   var sorted=new ArrayList<>(data);
   sorted.sort(byName);
   return sorted;
  });
 }

 public static long sleep(){return Math.max(1000L,Math.min(900000L,wake.getAndSet(Long.MAX_VALUE)-System.currentTimeMillis()));}
 public static java.util.List<Long> geo(java.util.List<?> list){return List.of(24L);}
 public static kotlin.jvm.functions.Function0<kotlin.Unit> fixed(){return ()->kotlin.Unit.INSTANCE;}
}
