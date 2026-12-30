package local;
import java.nio.file.*;
import java.util.*;
import org.json.*;
import kotlinx.serialization.json.Json;
import llc.itdev.incy.domain.model.RoutingProfile;

import llc.itdev.incy.data.local.PreferencesManager.Preferences;
public class Test {
 static Object field(Object o,String k)throws Exception{var f=o.getClass().getDeclaredField(k);f.setAccessible(true);return f.get(o);}
 public static void main(String[] args)throws Exception{
 for(String c:List.of("b.c.c.v","b.d.j","data.local.PreferencesManager","MainKt","platform.ax"))Class.forName("llc.itdev.incy."+c,false,Test.class.getClassLoader()).getDeclaredMethods();
 var type=Class.forName("llc.itdev.incy.b.b.a");var fac=Class.forName("llc.itdev.incy.b.b.p").getField("a").get(null);for(Object t:type.getEnumConstants()){Object palette=fac.getClass().getMethod("a",type).invoke(fac,t);System.out.println(t+" "+type.getMethod("a").invoke(t)+" "+Long.toHexString((long)field(palette,"c")));assert type.getMethod("valueOf",String.class).invoke(null,t.toString())==t;}
 String pref=Files.readString(Path.of("pkg/incy/config/preferences.json"));
 var serializer=Preferences.Companion.serializer();
 var obj=Json.Default.decodeFromString(serializer,pref);
 var defaults=new Preferences();
 for(String k:new JSONObject(pref).keySet())assert Objects.equals(field(obj,k),field(defaults,k)):k;
 var custom=Json.Default.decodeFromString(serializer,new JSONObject(pref).put("killSwitch",false).put("appTheme","RUBY").toString());
 var again=Json.Default.decodeFromString(serializer,Json.Default.encodeToString(serializer,custom));assert field(again,"killSwitch").equals(false)&&field(again,"appTheme").equals("RUBY");
 String path="pkg/incy/config/routing/"+field(obj,"selectedProfileId")+".json";
 var profile=Json.Default.decodeFromString(RoutingProfile.Companion.serializer(),Files.readString(Path.of(path)));
 assert Boolean.TRUE.equals(field(profile,"globalProxy")) && Boolean.TRUE.equals(field(profile,"bypassPrivateIPs"));
 assert field(profile,"routeOrder").toString().equals("BLOCK_PROXY_DIRECT") && field(profile,"remoteDNSType").toString().equals("DOH");
 String pin=Objects.requireNonNull(System.getenv("INCY_TEST_PIN")); assert Extra.valid(pin.toCharArray())&&!Extra.valid((pin+"0").toCharArray());
 String uri="vless://11111111-2222-4333-8444-555555555555@example.org:443?security=reality&type=grpc&sni=example.org&sid=aa&unknown=42#Test";
 var list=Extra.parse(Base64.getEncoder().encodeToString(uri.getBytes()));assert list.size()==1;
 var entry=list.get(0);assert entry.raw().equals(uri);assert entry.data().optString("shortId").equals("aa");
 assert Extra.link(entry.data()).contains("sid=aa");assert Extra.rename(uri,"X").endsWith("#X");assert Extra.qr(uri).getWidth()==420;
 assert Extra.parse("[{\"remarks\":\"a\"},{\"remarks\":\"b\"}]").size()==2;
 assert entry.data().getJSONObject("query").getString("unknown").equals("42");
 javax.swing.SwingUtilities.invokeAndWait(()->{try{
  Extra x=new Extra(fac.getClass().getMethod("a",type).invoke(fac,type.getEnumConstants()[4]));
  try{
   Extra.servers=kotlinx.coroutines.flow.StateFlowKt.MutableStateFlow(List.of(new llc.itdev.incy.data.b.b().a(uri,null)));
   x.showPanel();assert x.items.size()==1;assert x.rows.getRowCount()>60;assert x.src.getText().contains("sid=aa");
   var other=new Extra.Entry("Серый список",new JSONObject().put("address","Example.org"),"second",true);
   x.all=List.of(entry,other);x.filter();x.list.setSelectedIndex(1);
   x.search.setText("EXAMPLE");assert x.items.size()==2&&x.list.getSelectedValue()==other;
   x.gray.doClick();assert x.items.size()==1&&x.src.getText().equals("second");
   x.search.setText("absent");assert x.items.isEmpty()&&x.src.getText().isEmpty();
   x.gray.doClick();x.all=Extra.parse(new JSONObject().put("long","a".repeat(100000)).toString());
   x.search.setText("");assert x.json.getText().length()>100000;
  }finally{x.win.dispose();}
 }catch(Exception e){throw new RuntimeException(e);}});
 System.out.println("Panel checks OK");
 }}
