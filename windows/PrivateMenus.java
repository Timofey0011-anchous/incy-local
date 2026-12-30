import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

final class PrivateMenus implements Opcodes {
 static boolean apply(ClassNode c){
  boolean home=c.name.equals("llc/itdev/incy/b/c/c/l");
  if(!home&&!c.name.equals(Managed.screen))return false;
  int deleted=0,dialogs=0,descriptions=0,announcements=0;
  for(var m:c.methods){
   var ops=new ArrayList<AbstractInsnNode>();
   String trace="";
   for(var i:m.instructions){
    if(i.getOpcode()>=0)ops.add(i);
    if(i instanceof LdcInsnNode x&&x.cst instanceof String t&&t.endsWith(")"))trace+=t;
   }
   // Both cards already skip null text. Keep provider metadata intact outside Compose.
   for(var i:ops)if(i instanceof MethodInsnNode x&&providerText(x)){
    if(x.name.equals("t"))announcements++;else descriptions++;
    m.instructions.insertBefore(x,new InsnNode(POP));
    m.instructions.set(x,new InsnNode(ACONST_NULL));
   }
   // Instruction ranges are for the unmodified desktop 3.9.13 release.
   if(home&&trace.contains("HomeScreen.kt:864)")){cut(m,ops,83,216,ALOAD,ALOAD);deleted++;}
   if(home&&trace.contains("HomeScreen.kt:2662)")){cut(m,ops,134,392,ILOAD,INVOKESTATIC);deleted++;}
   if(!home&&trace.contains("ServersScreen.kt:1917)")){cut(m,ops,206,516,ILOAD,ALOAD);deleted++;}
   if(!home&&trace.contains("ServersScreen.kt:844)")){cut(m,ops,497,540,GETSTATIC,ALOAD);deleted++;}
   for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode x&&x.getOpcode()==INVOKESTATIC&&x.name.equals("a")&&
     ((x.owner.equals("llc/itdev/incy/b/c/a/b")&&x.desc.startsWith("(Lllc/itdev/incy/domain/model/VLESSConfig;"))||
      (home&&x.owner.equals("llc/itdev/incy/b/c/a/n")))){
     if(!x.desc.endsWith(")V"))throw new AssertionError();
     for(var t:Type.getArgumentTypes(x.desc))m.instructions.insertBefore(x,new InsnNode(t.getSize()==2?POP2:POP));
     m.instructions.remove(x);dialogs++;
   }
  }
  if(descriptions!=1||announcements!=1)throw new AssertionError("Subscription text in "+c.name);
  if(deleted!=2||dialogs!=(home?2:1))throw new AssertionError(c.name+" "+deleted+" "+dialogs);
  if(home)Managed.prune(c,c.name);
  return true;
 }
 static boolean providerText(MethodInsnNode x){
  return x.getOpcode()==INVOKEVIRTUAL&&x.desc.equals("()Ljava/lang/String;")&&
   ((x.owner.equals("llc/itdev/incy/domain/model/SubscriptionConfig$PremiumSettings")&&x.name.equals("a"))||
    (x.owner.equals("llc/itdev/incy/domain/model/Subscription")&&x.name.equals("t")));
 }
 static void cut(MethodNode m,List<AbstractInsnNode> ops,int a,int b,int from,int to){
  if(ops.get(a).getOpcode()!=from||ops.get(b).getOpcode()!=to)throw new AssertionError(m.name+" "+a);
  for(int j=a;j<b;j++)m.instructions.remove(ops.get(j));
  m.localVariables=null;
 }
}
