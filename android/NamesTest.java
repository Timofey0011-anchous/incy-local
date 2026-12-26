import java.util.*;
import java.lang.reflect.*;
public class NamesTest {
 public static void main(String[] args)throws Exception{
 Class<?> cl=Class.forName("llc.itdev.incy.domain.model.Subscription");
 for(Constructor<?> c:cl.getConstructors()){
 Class<?>[] types=c.getParameterTypes();
 if(c.isSynthetic()||types[0]!=String.class)continue;
 Object[] values=new Object[types.length];
 for(int i=0;i<types.length;i++){
 Class<?> t=types[i];
 if(t==String.class)values[i]="PrivateProvider";
 if(t==List.class)values[i]=Collections.emptyList();
 if(t==Set.class)values[i]=Collections.emptySet();
 if(t.isPrimitive())values[i]=Array.get(Array.newInstance(t,1),0);
 }
 for(String custom:new String[]{"Alias","",null}){
 values[2]=custom;
 Object provider=c.newInstance(values);
 if(!"VPN".equals(cl.getMethod("l").invoke(provider)))throw new AssertionError();
 if(!"PrivateProvider".equals(cl.getField("b").get(provider)))throw new AssertionError();
 }
 System.out.println("OK: 3 display names, metadata preserved");return;
 }
 throw new Exception("Constructor not found");
 }
}
