import java.util.jar.*;
import java.util.*;
import java.io.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
public class Patch implements Opcodes {
 static String p="llc/itdev/incy/",e=p+"b/b/a", v=p+"b/c/c/v",h="local/Extra",f="Lkotlin/jvm/functions/Function0;";
 static int rows,labels,defaults,vm,tunGuards;
 static MethodInsnNode call(String name,String d){return new MethodInsnNode(INVOKESTATIC,h,name,d);}
 static AbstractInsnNode prior(AbstractInsnNode i){do{i=i.getPrevious();}while(i.getOpcode()<0);return i;} static byte[] patch(byte[] data){
 ClassNode c=new ClassNode();new ClassReader(data).accept(c,0);String n=c.name;boolean menus=PrivateMenus.apply(c);boolean changed=Managed.apply(c)||menus;
 for(var m:c.methods){var l=m.instructions;boolean settings=false;String control="";boolean firstGroup=true;
 if(n.equals(p+"platform/WindowsTunWorker")&&m.name.equals("connectService")&&m.desc.equals("(J)Lcom/sun/jna/Pointer;")){
 // Match the firewall check. A null service selects the original UAC worker.
 if((m.access&(ACC_PRIVATE|ACC_STATIC))!=ACC_PRIVATE||
    c.methods.stream().noneMatch(x->x.name.equals("installedLauncher")&&x.desc.equals("()Z")&&(x.access&(ACC_PRIVATE|ACC_STATIC))==ACC_PRIVATE))
   throw new IllegalStateException("Unexpected WindowsTunWorker API");
 var guard=new InsnList();
 var installed=new LabelNode();
 guard.add(new VarInsnNode(ALOAD,0));
 guard.add(new MethodInsnNode(INVOKESPECIAL,n,"installedLauncher","()Z"));
 guard.add(new JumpInsnNode(IFNE,installed));
 guard.add(new InsnNode(ACONST_NULL));
 guard.add(new InsnNode(ARETURN));
 guard.add(installed);
 guard.add(new FrameNode(F_SAME,0,null,0,null));
 l.insert(guard);changed=true;tunGuards++;
 }
 for(var i:l.toArray()){
 int op=i.getOpcode();var a=new MethodNode();
 String model=p+"domain/model/",pol="local/Daily";
if(n.equals(p+"data/local/PreferencesManager")&&m.name.equals("<init>")&&m.desc.equals("(Ljava/io/File;)V")&&i instanceof FieldInsnNode field&&field.name.equals("b")&&op==PUTFIELD){a.visitInsn(DUP);a.visitMethodInsn(INVOKESTATIC,pol,"migrate","(Ljava/io/File;)V",false);}if(n.equals(p+"service/L")&&m.desc.equals("(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;")&&i instanceof MethodInsnNode z&&z.owner.equals("java/lang/Iterable")&&z.name.equals("iterator")&&prior(i) instanceof VarInsnNode prev&&prev.var==6&&firstGroup){firstGroup=false;
 a.visitInsn(DUP);a.visitMethodInsn(INVOKESTATIC,pol,"begin","(Ljava/lang/Iterable;)V",false);}
if((n.equals(p+"service/Q$h$1$1")||n.equals(p+"data/c/f$o"))&&i instanceof MethodInsnNode z&&z.owner.equals(model+"Subscription")&&z.name.equals("j")&&z.desc.equals("()Z")){
 z.setOpcode(INVOKESTATIC);z.owner=pol;z.name="linked";z.desc="(L"+model+"Subscription;)Z";changed=true;}


if(i instanceof FieldInsnNode z && op==PUTFIELD && z.owner.equals(n)){
 if(n.endsWith("/PreferencesManager$Preferences")&&Set.of("autoUpdateEnabled","autoUpdateInterval","serverSortOrder").contains(z.name)){
 a.visitInsn(POP);a.visitLdcInsn(switch(z.name){case "serverSortOrder"->"name";case "autoUpdateEnabled"->1;default->1440;});}
 if(n.equals(model+"RoutingProfile")&&z.name.equals("geoUpdateIntervalHours")){
 a.visitInsn(POP);a.visitLdcInsn(24L);a.visitMethodInsn(INVOKESTATIC,"java/lang/Long","valueOf","(J)Ljava/lang/Long;",false);}
 if(n.equals(model+"Subscription")&&z.name.equals("updateIntervalOverride")){
 a.visitInsn(DUP2);a.visitInsn(POP);a.visitFieldInsn(GETFIELD,n,"url","Ljava/lang/String;");a.visitMethodInsn(INVOKESTATIC,pol,"interval","(Ljava/lang/Long;Ljava/lang/String;)Ljava/lang/Long;",false);}
}
if(n.equals(p+"data/c/e")&&op==ARETURN&&m.name.equals("a")&&m.signature!=null&&m.signature.contains("flow/Flow<Ljava/util/List<Lllc/itdev/incy/domain/model/VLESSConfig;")){a.visitMethodInsn(INVOKESTATIC,pol,"order","(Lkotlinx/coroutines/flow/Flow;)Lkotlinx/coroutines/flow/Flow;",false);}if(n.equals(p+"service/L$d")&&i instanceof LdcInsnNode z&&z.cst.equals(1800000L)){l.set(i,new MethodInsnNode(INVOKESTATIC,pol,"sleep","()J"));changed=true;continue;}
if(n.equals(p+"service/L")&&i instanceof MethodInsnNode z&&z.owner.equals(model+"RoutingProfile")&&z.desc.endsWith(";JI)Z")){
 a.visitVarInsn(ALOAD,0);a.visitFieldInsn(GETFIELD,n,"a","L"+p+"data/c/d;");z.owner=pol;z.name="check";z.desc=z.desc.replace("JI)Z","JILjava/lang/Object;)Z");}
if(i instanceof FieldInsnNode z && op==PUTSTATIC && n.equals(p+"data/local/PreferencesManager")&&z.name.equals("bj")){
 a.visitInsn(POP);a.visitLdcInsn(1440);a.visitMethodInsn(INVOKESTATIC,"java/lang/Integer","valueOf","(I)Ljava/lang/Integer;",false);
 a.visitMethodInsn(INVOKESTATIC,"java/util/Collections","singletonList","(Ljava/lang/Object;)Ljava/util/List;",false);}
if(i instanceof MethodInsnNode z&&z.owner.equals(p+"b/a/i")&&Set.of("ei","fA","fQ","dW").contains(z.name))control=z.name;
if(n.equals(p+"b/c/c/s")&&control.equals("fQ")&&i instanceof MethodInsnNode z&&z.name.equals("listOf")&&z.desc.startsWith("([Ljava/lang/Object;")){
 l.insert(i,new MethodInsnNode(INVOKESTATIC,pol,"geo","(Ljava/util/List;)Ljava/util/List;"));changed=true;control="";}
if(n.equals(v)&&control.equals("ei")&&i instanceof MethodInsnNode z&&z.owner.equals(v)&&z.desc.startsWith("(Ljava/lang/String;Ljava/lang/String;ZZ")){
 ((IntInsnNode)prior(i)).operand=48;changed=true;control="";}
if(n.equals(v)&&control.equals("dW")&&i instanceof InvokeDynamicInsnNode z&&z.desc.endsWith(")Lkotlin/jvm/functions/Function0;")){
 l.insert(i,new MethodInsnNode(INVOKESTATIC,pol,"fixed","()Lkotlin/jvm/functions/Function0;"));l.insert(i,new InsnNode(POP));changed=true;control="";}
if(n.equals(p+"b/c/c/u")&&control.equals("fA")&&i instanceof MethodInsnNode z&&z.owner.endsWith("/SwitchKt")&&z.name.equals("Switch")){
 ((IntInsnNode)prior(i)).operand=76;changed=true;control="custom";}
if(n.equals(p+"b/c/c/u")&&control.equals("custom")&&i instanceof MethodInsnNode z&&z.owner.equals(n)&&z.name.equals("J")&&z.desc.endsWith(")Z")){
 l.insert(i,new InsnNode(ICONST_0));l.insert(i,new InsnNode(POP));changed=true;control="";}


if(i instanceof LdcInsnNode x){
 if(n.equals(v)&&x.cst.toString().contains("SettingsScreen.kt:249"))settings=true;
 if(n.equals(p+"platform/av")&&x.cst.equals("incy")){x.cst="incy-local";changed=true;}
 }
 if(i instanceof MethodInsnNode x){
 if(!n.equals(x.owner)&&x.owner.endsWith("/PreferencesManager$Preferences")&&x.name.equals("<init>")&&x.desc.endsWith("DefaultConstructorMarker;)V")&&i.getPrevious().getPrevious() instanceof LdcInsnNode mask&&mask.cst.equals(65535)&&mask.getPrevious().getOpcode()==ICONST_M1&&mask.getPrevious().getPrevious().getOpcode()==ICONST_M1&&mask.getPrevious().getPrevious().getPrevious().getOpcode()==ICONST_M1){Type[] args=Type.getArgumentTypes(x.desc);for(int k=args.length-1;k>=0;k--)a.visitInsn(args[k].getSize()==2?POP2:POP);x.desc="()V";}if(n.startsWith(p+"b/c/")&&x.owner.equals(p+"domain/model/Subscription")&&x.name.equals("S")&&x.desc.equals("()Ljava/lang/String;")){
 l.insertBefore(i,new InsnNode(POP));l.set(i,new LdcInsnNode("VPN"));labels++;changed=true;continue;}
 if(n.equals(p+"MainKt")&&x.owner.equals(p+"service/N")&&x.name.equals("d")&&x.desc.equals("()V")){l.set(i,new InsnNode(POP));changed=true;continue;}if(x.owner.equals(e)&&x.name.equals("ordinal")&&i.getNext().getOpcode()==IALOAD){l.insert(i,call("index","(I)I"));changed=true;}
 if(settings&&x.owner.equals(v)&&x.desc.startsWith("(Ljava/lang/String;Ljava/lang/String;"+f+"Landroidx/compose/ui/graphics/vector/ImageVector;")){
 settings=false;rows++;a.visitLdcInsn("Серверы VLESS");a.visitLdcInsn("PIN");a.visitVarInsn(ALOAD,2);a.visitMethodInsn(INVOKESTATIC,h,"action","(Ljava/lang/Object;)"+f,false);
 String icon="androidx/compose/material/icons/Icons",col="androidx/compose/ui/graphics/Color";
 a.visitFieldInsn(GETSTATIC,icon,"INSTANCE","L"+icon+";");a.visitMethodInsn(INVOKEVIRTUAL,icon,"getDefault","()L"+icon+"$Filled;",false);
 a.visitMethodInsn(INVOKESTATIC,"androidx/compose/material/icons/filled/LockKt","getLock","(L"+icon+"$Filled;)Landroidx/compose/ui/graphics/vector/ImageVector;",false);
 a.visitVarInsn(ALOAD,2);a.visitMethodInsn(INVOKEVIRTUAL,p+"b/b/p","a","()J",false);a.visitMethodInsn(INVOKESTATIC,col,"box-impl","(J)L"+col+";",false);a.visitVarInsn(ALOAD,6);a.visitInsn(ICONST_0);a.visitInsn(ICONST_0);a.visitMethodInsn(INVOKESTATIC,v,x.name,x.desc,false);}
 }
 if(n.equals(e)&&op==ANEWARRAY){l.set(i.getPrevious(),new IntInsnNode(BIPUSH,6));changed=true;}
 if(n.equals(e)&&op==PUTSTATIC&&((FieldInsnNode)i).name.equals("f")){
 for(int j=4;j<=5;j++){a.visitInsn(DUP);a.visitLdcInsn(j);a.visitTypeInsn(NEW,e);a.visitInsn(DUP);a.visitLdcInsn(j==4?"RUBY":"SAKURA");a.visitLdcInsn(j);a.visitMethodInsn(INVOKESPECIAL,e,"<init>","(Ljava/lang/String;I)V",false);a.visitInsn(AASTORE);}}
 if(n.equals(e)&&m.name.equals("a")&&op==ARETURN){a.visitVarInsn(ALOAD,0);a.instructions.add(call("label","(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/String;"));}
 if(n.equals(p+"b/b/p")&&op==PUTFIELD&&((FieldInsnNode)i).desc.equals("J")){a.visitVarInsn(ALOAD,1);a.visitLdcInsn(((FieldInsnNode)i).name.charAt(0)-99);a.instructions.add(call("color","(JLjava/lang/Object;I)J"));}
 if(n.equals(p+"b/d/j")&&m.name.equals("<init>")&&op==RETURN){vm++;a.visitVarInsn(ALOAD,0);a.instructions.add(call("vm","(Ljava/lang/Object;)V"));}
 if(n.endsWith("/PreferencesManager$Preferences")&&m.name.equals("<init>")&&m.desc.equals("()V")&&op==RETURN){
 Properties pr=new Properties();try(var in=new FileInputStream("defaults.properties")){pr.load(in);}catch(Exception ex){throw new RuntimeException(ex);}
 for(var field:c.fields){String val=pr.getProperty(field.name);if(val==null)continue;defaults++;a.visitVarInsn(ALOAD,0);a.visitLdcInsn(switch(field.desc){case "I"->Integer.parseInt(val);case "Z"->Boolean.parseBoolean(val)?1:0;default->val;});a.visitFieldInsn(PUTFIELD,n,field.name,field.desc);}}
 if(a.instructions.size()>0){l.insertBefore(i,a.instructions);changed=true;}
 }}
 if(!changed)return data;ClassWriter cw=new ClassWriter((menus||n.equals(e))?ClassWriter.COMPUTE_FRAMES:ClassWriter.COMPUTE_MAXS);c.accept(cw);return cw.toByteArray();}
 public static void main(String[] args)throws Exception{
 try(JarFile jar=new JarFile(args[0]);JarOutputStream out=new JarOutputStream(new FileOutputStream(args[1]))){
 for(var en:Collections.list(jar.entries())){var name=en.getName();byte[] b;try(var stream=jar.getInputStream(en)){b=stream.readAllBytes();}out.putNextEntry(new JarEntry(name));out.write(name.startsWith(p)&&name.endsWith(".class")?patch(b):b);out.closeEntry();}}
 if(tunGuards!=1)throw new IllegalStateException("Expected one Windows TUN service guard, got "+tunGuards);
 System.out.println("rows="+rows+" labels="+labels+" defaults="+defaults+" vm="+vm);if(rows!=1||labels==0||vm==0)throw new Error();}
}
