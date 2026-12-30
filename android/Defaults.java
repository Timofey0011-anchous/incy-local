package local.inspector;
import android.content.*;
import android.app.*;
import android.provider.Settings;
import android.util.AtomicFile;
import java.io.*;
import java.security.*;
import java.util.*;
import org.json.*;

public final class Defaults {
    public interface Prefs {
        Object get(String key);
        void put(String key,Object value);
    }
    public static Context app;
    static final String VERSION="local_defaults_version";
    static final int V=2;
    static final String[] ON={"qs_tile_details","kill_switch","show_speed_in_notification","send_hwid","show_memory_monitor"};
    static final String[] OFF={"auto_connect","auto_connect_on_boot","notify_on_update","update_on_launch","ping_on_launch","ping_on_update","disconnect_on_sleep"};
    static final String[] NET_ON={"routing_profiles_enabled","geo_trim_enabled","global_proxy","enable_sniffing","route_only","socks5_auth_enabled","http_auth_enabled","no_limit_mode"};
    static final String[] NET_OFF={"allow_lan_connections","allow_lan_via_proxy","allow_lan_hotspot","keep_awake","use_fragmentation","use_mux","hide_vpn_icon","socks5_block_udp"};
    static void set(Prefs p,boolean reset,String key,Object value){
        if(reset||p.get(key)==null)p.put(key,value);
    }
    static void flags(Prefs p,boolean reset,String[] keys,boolean value){
        for(String k:keys)set(p,reset,k,value);
    }
    public static void apply(Prefs p,int mode) throws Exception {
        if(mode==0){
            // Supersede the old one-time migration which replaced an explicit IPv4 choice with Auto.
            SharedPreferences migrations=app.getSharedPreferences("incy_migrations",0);
            if(!migrations.getBoolean("preferred_ip_type_auto_migrated",false))
                migrations.edit().putBoolean("preferred_ip_type_auto_migrated",true).apply();
        }
        if(mode==1 || mode==4){
            Object raw=p.get("custom_profiles");
            if(raw instanceof String)p.put("custom_profiles",raw);
        }else if(mode==0 || mode==2 || mode==3){
            p.put("auto_update_enabled",true);
            p.put("auto_update_interval",1440);
            p.put("server_sort_order_user_override",true);
            p.put("server_sort_order","name");
        }
        if(mode<2 && p.get(VERSION) instanceof Integer && (Integer)p.get(VERSION)>=V)return;
        if(mode==1 || mode==4){
            routing(p,mode==4);
        } else {
            boolean reset=mode>=2;
            if(mode==0||mode==2){
                flags(p,reset,NET_ON,true); flags(p,reset,NET_OFF,false);
                set(p,reset,"tunnel_mode","TUN_PROXY");
                set(p,reset,"preferred_ip_type","ipv4");
                set(p,reset,"vpn_dns","198.18.0.2");
                set(p,reset,"socks_port",10808);
                if(reset){p.put("tun_mtu",null);p.put("xray_memory_limit",null);}
            }
            if(mode==0||mode==3){
                flags(p,reset,ON,true); flags(p,reset,OFF,false);
                set(p,reset,"custom_user_agent","INCY/4.0.9/android");
                set(p,reset,"log_level","none");
                set(p,reset,"log_retention",1);
            }
        }
        p.put(VERSION,V);
    }
    static byte[] read(String file)throws IOException{
        try(InputStream in=app.getAssets().open("defaults/"+file);ByteArrayOutputStream out=new ByteArrayOutputStream()){
            byte[] buf=new byte[16384];int n;
            while((n=in.read(buf))!=-1)out.write(buf,0,n);
            return out.toByteArray();
        }
    }
    static void install(File dir,String name,String sha) throws Exception{
        File dest=new File(dir,name);
        if(dest.isFile()&&dest.length()>0)return;
        MessageDigest digest=MessageDigest.getInstance("SHA-256");
        AtomicFile f=new AtomicFile(dest);
        FileOutputStream out=f.startWrite();
        try{
            try(InputStream in=app.getAssets().open("defaults/"+name)){
                byte[] buf=new byte[32768];int n;
                while((n=in.read(buf))!=-1){digest.update(buf,0,n);out.write(buf,0,n);}
            }
            StringBuilder hash=new StringBuilder();
            for(byte b:digest.digest())hash.append(String.format(Locale.ROOT,"%02x",b&255));
            if(!sha.equals(hash.toString()))throw new IOException("Invalid geo asset");
            f.finishWrite(out);
        }catch(IOException|RuntimeException ex){f.failWrite(out);throw ex;}
    }
    static void routing(Prefs p,boolean reset) throws Exception{
        String raw=(String)p.get("custom_profiles");
        JSONArray list;
        try{list=new JSONArray(raw==null||raw.trim().isEmpty()?"[]":raw);}
        catch(JSONException invalid){return;}
        JSONObject profile=new JSONObject(new String(read("routing.json"),"UTF-8"));
        String id=profile.getString("id");
        boolean found=false;
        for(int i=0;i<list.length();i++){
            JSONObject o=list.optJSONObject(i);
            if(o==null)continue;
            if(id.equals(o.optString("id"))){found=true;break;}
            if(!o.optString("id").isEmpty() && "RoscomVPN".equals(o.optString("Name")) &&
                profile.getString("Geoipurl").equals(o.optString("Geoipurl")) &&
                profile.getString("Geositeurl").equals(o.optString("Geositeurl"))){
                boolean same=true;
                for(String key:new String[]{"DirectSites","ProxySites","BlockSites","DirectIp","DomainStrategy","RouteOrder"})
                    if(!profile.optString(key).equals(o.optString(key)))same=false;
                if(same){found=true;id=o.getString("id");break;}
            }
        }
        if(!found){
            File dir=new File(app.getFilesDir(),"geo_profiles/bcf6c8");
            if(!dir.isDirectory()&&!dir.mkdirs()&&!dir.isDirectory())throw new IOException("Geo directory");
            install(dir,"geoip.dat",profile.getString("GeoipHash"));
            install(dir,"geosite.dat",profile.getString("GeositeHash"));
            long now=System.currentTimeMillis();
            profile.put("createdAt",now).put("updatedAt",now).put("geoLastChecked",now);
            list.put(profile);
            p.put("custom_profiles",list.toString());
        }
        set(p,reset,"selected_profile_id",id);
    }
    public static void systemVpn(){
        Activity a=Panel.hostActivity();
        if(a==null)return;
        new AlertDialog.Builder(a).setTitle("Kill Switch Android")
          .setMessage("Для блокировки трафика при остановке VPN откройте настройки Android, нажмите шестерёнку рядом с INCY · Local и включите «Постоянная VPN» и «Блокировать соединения без VPN». Если приложения ещё нет в списке, сначала подключитесь один раз. В этом режиме Android может запускать VPN автоматически.")
          .setNegativeButton(android.R.string.cancel,null)
          .setPositiveButton("Открыть VPN",(d,w)->{
              try{a.startActivity(new Intent(Settings.ACTION_VPN_SETTINGS));}
              catch(ActivityNotFoundException e){a.startActivity(new Intent(Settings.ACTION_SETTINGS));}
          }).show();
    }
}
