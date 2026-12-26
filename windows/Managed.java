import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

final class Managed implements Opcodes {
 static final String screen="llc/itdev/incy/b/c/c/u";
 static final String edit="(Lllc/itdev/incy/domain/model/Subscription;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function1;Landroidx/compose/runtime/Composer;I)V";
 static boolean apply(ClassNode c){
  if(!c.name.equals(screen))return false;
  int menus=0,calls=0;
  if(!c.methods.removeIf(m->m.name.equals("a")&&m.desc.equals(edit)))throw new AssertionError("edit");
  for(var m:c.methods){
   var l=m.instructions;
   AbstractInsnNode start=null,end=null;
   for(var i:l.toArray()){
    // The parent also captures the obsolete actions in a non-null Function0 slot.
    if(i instanceof InvokeDynamicInsnNode d && d.desc.endsWith(")Lkotlin/jvm/functions/Function0;")){
     for(Object arg:d.bsmArgs)if(arg instanceof Handle h&&h.getOwner().equals(screen)&&h.getName().equals("a")&&
       (h.getDesc().equals("(Lllc/itdev/incy/domain/model/Subscription;Lllc/itdev/incy/b/a/i;)Lkotlin/Unit;")||
        h.getDesc().equals("(Lllc/itdev/incy/domain/model/Subscription;Landroidx/compose/runtime/MutableState;Landroidx/compose/runtime/MutableState;)Lkotlin/Unit;"))){
        for(Type t:Type.getArgumentTypes(d.desc))l.insertBefore(d,new InsnNode(POP));
        l.set(d,new MethodInsnNode(INVOKESTATIC,"local/Daily","fixed","()Lkotlin/jvm/functions/Function0;"));
     }
    }
    if(i instanceof LdcInsnNode k){
     if(k.cst.equals(-1601194616))start=i;
     if(k.cst.equals(34254577))end=i;
    }
    if(i instanceof MethodInsnNode x && x.name.equals("a") &&
       ((x.owner.equals(screen)&&x.desc.equals(edit)) || x.owner.equals("llc/itdev/incy/b/c/a/n"))){
      if(x.getOpcode()!=INVOKESTATIC||Type.getArgumentTypes(x.desc).length!=5)throw new AssertionError();
      for(int j=0;j<5;j++)l.insertBefore(i,new InsnNode(POP));
      l.remove(i);calls++;
    }
   }
   if(start!=null&&end!=null){
    menus++;
    while(start!=end){var next=start.getNext();l.remove(start);start=next;}
    m.localVariables=null;
   }
  }
  if(menus!=1||calls!=3)throw new AssertionError(menus+" / "+calls);
  prune(c,screen);return true;
 } static boolean prune(ClassNode c,String screen){
  // Compose lambdas are linked through invokedynamic bootstrap arguments.
  var live=new HashSet<String>();
  for(var m:c.methods)if((m.access&ACC_PRIVATE)==0||m.name.startsWith("<"))live.add(m.name+m.desc);
  int size;
  do{
   size=live.size();
   for(var m:c.methods)if(live.contains(m.name+m.desc))for(var i:m.instructions){
    if(i instanceof MethodInsnNode x&&x.owner.equals(screen))live.add(x.name+x.desc);
    if(i instanceof InvokeDynamicInsnNode d)for(Object a:d.bsmArgs)
     if(a instanceof Handle h&&h.getOwner().equals(screen))live.add(h.getName()+h.getDesc());
   }
  }while(size!=live.size());
  int old=c.methods.size();
  c.methods.removeIf(m->!live.contains(m.name+m.desc));
  System.out.println("Removed callbacks: "+(old-c.methods.size()));
  for(var m:c.methods)for(var i:m.instructions){
   if(i instanceof MethodInsnNode x&&x.owner.equals("llc/itdev/incy/b/c/a/o")&&x.desc.contains("Subscription;"))throw new AssertionError("export");
   if(i instanceof LdcInsnNode x&&x.cst.toString().contains("SubscriptionSettingsDialog"))throw new AssertionError("dialog");
  }
  return true;
 }
}
