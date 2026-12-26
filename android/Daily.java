package local.inspector;
import android.content.*;
import android.app.job.*;
import java.util.concurrent.atomic.*;
import java.io.*;
import java.util.*;
import org.json.*;

public final class Daily extends JobService {
 public static final long DAY=86400000L, RETRY=3600000L;
 static final int ID=740824;
 static final AtomicBoolean busy=new AtomicBoolean();
 // Only keep the last normalized snapshot weakly, never pin a profile list.
 private static volatile java.lang.ref.WeakReference<String> normalized=new java.lang.ref.WeakReference<>(null);
 static volatile long next;
 static volatile boolean dirty;
 volatile Thread thread;
 public static Long interval(String url,Long old){
  if(url==null)return old;
  return linked(url)?INTERVAL:old;
 }
 public static Long hours(){return 24L;}
 public static Object policy(String key,Object val){
  switch(key){
   case "server_sort_order_user_override":case "auto_update_enabled":return Boolean.TRUE;
   case "auto_update_interval":return Integer.valueOf(1440);
   case "server_sort_order":return "name";
   case "custom_profiles":
    if(val instanceof String && val!=normalized.get())try{
     JSONArray profiles=new JSONArray((String)val);boolean edit=false;
     for(int i=0;i<profiles.length();i++){
      JSONObject o=profiles.optJSONObject(i);if(o==null)continue;
      if(o.optLong("geoUpdateIntervalHours",-1)!=24){o.put("geoUpdateIntervalHours",24);edit=true;}
     }
     String result=edit?profiles.toString():(String)val;
     normalized=new java.lang.ref.WeakReference<>(result);
     return result;
    }catch(Exception ignored){}
  }
  return val;
 }
 public static void changed(String key){
  if(key.equals("custom_profiles")&&Defaults.app!=null){
   if(busy.get()){dirty=true;return;}
   schedule(Defaults.app,15000,true);
  }
 }
 public static void boot(Context ctx){schedule(ctx,5000,false);}
 static synchronized void schedule(Context ctx,long delay,boolean sooner){
  try{
   JobScheduler js=(JobScheduler)ctx.getSystemService(Context.JOB_SCHEDULER_SERVICE);
   JobInfo existing=js.getPendingJob(ID);
   long now=System.currentTimeMillis();
   if(existing!=null && (!sooner || (delay<=15000 && existing.getExtras().getLong("due")<=now+delay)))return;
   android.os.PersistableBundle extras=new android.os.PersistableBundle();extras.putLong("due",now+delay);
   JobInfo job=new JobInfo.Builder(ID,new ComponentName(ctx,Daily.class)).setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
    .setMinimumLatency(Math.max(1000L,delay)).setPersisted(true).setExtras(extras)
    .setBackoffCriteria(900000L,JobInfo.BACKOFF_POLICY_EXPONENTIAL).build();
   js.schedule(job);
  }catch(RuntimeException ignored){}
 }
 private static final Map<String,Long> checked=new HashMap<>();
 private static final Set<String> scheduled=new HashSet<>();
 private static final Long INTERVAL=DAY;
 public static boolean linked(String url){
  if(url==null)return false;
  String u=url.trim();
  return u.regionMatches(true,0,"https://",0,8)||u.regionMatches(true,0,"http://",0,7);
 }
 private static String key(String ip,String site){return ip+"\n"+site;}
 public static synchronized void begin(Iterable<?> profiles){
  checked.clear();scheduled.clear();
  try{for(Object obj:profiles){Class<?> c=obj.getClass();Long time=(Long)c.getField("R").get(obj);if(time==null||time>System.currentTimeMillis())continue;
   String k=key((String)c.getField("r").get(obj),(String)c.getField("s").get(obj));Long prev=checked.get(k);if(prev==null||prev<time)checked.put(k,time);
  }}catch(ReflectiveOperationException ignored){}
 }


 public static synchronized boolean due(File dir,Long last,String ip,String site){
  long now=System.currentTimeMillis();
  if((ip==null||ip.trim().isEmpty())&&(site==null||site.trim().isEmpty()))return false;
  String k=key(ip,site);if(!scheduled.add(k))return false;Long latest=checked.get(k);if(latest!=null)last=latest;
  boolean missing=(ip!=null&&!ip.trim().isEmpty()&&new File(dir,"geoip.dat").length()==0)
   ||(site!=null&&!site.trim().isEmpty()&&new File(dir,"geosite.dat").length()==0);
  boolean due=missing||last==null||last>now||now-last>=DAY;
  next=Math.min(next,due?now+RETRY:last+DAY);
  return due;
 }
 public boolean onStartJob(final JobParameters params){
  if(!busy.compareAndSet(false,true)){jobFinished(params,true);return true;}
  dirty=false;
  thread=new Thread(()->{
   next=System.currentTimeMillis()+DAY;boolean failed=false;
   try{Class.forName("local.inspector.GeoRun").getMethod("run",Context.class).invoke(null,getApplicationContext());}
   catch(Exception ex){failed=true;}
   finally{synchronized(Daily.class){checked.clear();scheduled.clear();}}
   final boolean retry=failed;
   final Thread runner=Thread.currentThread();
   new android.os.Handler(getMainLooper()).post(()->{
    busy.set(false);
    if(thread!=runner)return;
    thread=null;
    if(retry)jobFinished(params,true);
    if(!retry){schedule(getApplicationContext(),dirty?60000L:Math.max(30000L,next-System.currentTimeMillis()),true);jobFinished(params,false);}
   });
  },"DailyGeo");thread.start();return true;
 }
 public boolean onStopJob(JobParameters params){Thread t=thread;thread=null;if(t!=null)t.interrupt();return true;}
}
