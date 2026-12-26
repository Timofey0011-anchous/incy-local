import java.util.*;import java.io.*;import java.lang.reflect.*;
public class DroidTest{
 static Object sub(String url,long start)throws Exception{
 Class<?> t=Class.forName("llc.itdev.incy.domain.model.Subscription");
 for(Constructor<?> c:t.getDeclaredConstructors()){
 Class<?>[] types=c.getParameterTypes();if(c.isSynthetic()||types[0]!=String.class)continue;
 Object[] a=new Object[types.length];int i=0;
 for(Class<?> k:types){if(k==String.class)a[i]="test";if(k==boolean.class)a[i]=false;if(k==long.class)a[i]=0L;if(k==int.class)a[i]=0;if(k==List.class)a[i]=Collections.emptyList();if(k==Set.class)a[i]=Collections.emptySet();i++;}
 a[5]=url;a[8]=start;a[9]=3600000L;
 return c.newInstance(a);}
 throw new AssertionError();}
 static void check(boolean b){if(!b)throw new AssertionError();}
 static int count(Object item,long now)throws Exception{
 Object result=Class.forName("sg.i0").getMethod("a",List.class,boolean.class,long.class,long.class,Map.class).invoke(null,Arrays.asList(item),true,1L,now,Collections.emptyMap());
 return ((List)result.getClass().getField("b").get(result)).size();}
 public static void main(String[] args)throws Exception{
 long day=Long.parseLong(args[0]);long start=System.currentTimeMillis();Object s=sub("https://example.org/fixture",start);
 check(s.getClass().getField("S").get(s).equals("name"));
 check(s.getClass().getField("j").get(s).equals(day));check(count(s,start+day-1)==0);check(count(s,start+day)==1);
 check(count(sub("vless://test",start),start+day*2)==0);
 if(day<10000){Thread.sleep(day+10);check(count(s,System.currentTimeMillis())==1);}
 Class<?> d=Class.forName("local.inspector.Daily");
 Method policy=d.getMethod("policy",String.class,Object.class);
 check(policy.invoke(null,"server_sort_order","ping").equals("name"));check(policy.invoke(null,"auto_update_enabled",false).equals(true));check(policy.invoke(null,"auto_update_interval",1).equals(1440));
 String p=(String)policy.invoke(null,"custom_profiles","[{\"providerGeoUpdateIntervalHours\":1,\"geoUpdateIntervalHours\":0,\"UseChunkFiles\":true,\"Geoipurl\":\"https://example.org/a\"}]");
 check(p.contains("\"geoUpdateIntervalHours\":24")&&p.contains("UseChunkFiles"));
 System.out.println("Android scheduler + migration OK "+day);
 }
}
