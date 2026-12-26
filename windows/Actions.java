import java.util.Set;
import java.util.jar.JarFile;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.*;

final class Actions {
 public static void main(String[] args) throws Exception {
  try(var jar=new JarFile(args[0])){
   for(String name:Set.of("l","u")){
    var node=new ClassNode();
    try(var in=jar.getInputStream(jar.getJarEntry("llc/itdev/incy/b/c/c/"+name+".class"))){
     new ClassReader(in).accept(node,0);
    }
    for(var method:node.methods)for(var ins:method.instructions){
     if(ins instanceof MethodInsnNode call && (
       (call.owner.equals("llc/itdev/incy/b/a/i")&&Set.of("iF","iC","iG","aj").contains(call.name))||
       (call.owner.equals("llc/itdev/incy/b/c/a/n")&&call.name.equals("a"))||
       (call.owner.equals("llc/itdev/incy/b/c/a/b")&&call.desc.startsWith("(Lllc/itdev/incy/domain/model/VLESSConfig;"))))
      throw new AssertionError("Unexpected export entry in "+name);
    }
   }
  }
  System.out.println("Menu restrictions OK");
 }
}
