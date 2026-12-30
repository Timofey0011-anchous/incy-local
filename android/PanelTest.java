package local.inspector;
import java.nio.charset.StandardCharsets;
import android.util.Base64;
public class PanelTest {
    static int n;
    static void check(boolean b){if(!b)throw new AssertionError("case "+(n+1));n++;}
    public static void main(String[] args)throws Exception{
        String raw="vless://00000000-0000-4000-8000-000000000001@[::1]:443?security=reality&extra=a%2Bb&spx=%2F#Test";
        String changed=Panel.rename(raw,"Серый список + #");
        check(raw.split("#")[0].equals(changed.split("#")[0]));
        check(Panel.parse(changed).name.equals("Серый список + #"));
        check(Panel.parse(raw).data.getJSONObject("Параметры").getString("extra").equals("a+b"));
        check(Panel.parse(raw).data.getInt("Порт")==443);
        check(Panel.parse(raw).data.getString("Адрес").equals("[::1]"));
        check(Panel.parse("vless://test@example.org:443").name.equals("example.org"));
        check(Panel.split(raw+"\r\n"+changed).size()==2);
        check(Panel.split(Base64.encodeToString((raw+"\n"+changed).getBytes(StandardCharsets.UTF_8),Base64.NO_WRAP)).size()==2);
        String data="{ \"remarks\":\"Test\", \"outbounds\":[{\"protocol\":\"freedom\"}],\"unknown\":\"}]\" }";
        check(Panel.split("["+data+","+data+"]").get(1).raw.equals(data));
        check(Panel.split("["+data+"]").get(0).data.getString("unknown").equals("}]"));
        check(Panel.split("["+data+"]").get(0).searchName.equals("test"));
        for(String invalid:new String[]{"[{}]","[["+data+"]]","["+data+",null]"}){
            boolean rejected=false;
            try{Panel.split(invalid);}catch(Exception expected){rejected=true;}
            check(rejected);
        }
        check(Panel.parse(Panel.rename(data,"Имя")).data.getString("unknown").equals("}]"));
        boolean bad=false;
        try{Panel.parse("vless://x@example.org:99999");}catch(Exception e){bad=true;}
        check(bad);
        System.out.println("OK: "+n+" tests");
    }
}
