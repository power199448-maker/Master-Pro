package com.masterpro.app;
import java.util.HashSet;
public final class VirtualMaster4312Test {
 public static void main(String[] args){int n=0;HashSet<String> ids=new HashSet<>();
 for(int i=0;i<1000;i++){String id=MagicVirtualMaster4312.newId();if(!MagicVirtualMaster4312.reserved(id)||!ids.add(id)||!MagicVirtualMaster4312.isVirtual(id,true)||MagicVirtualMaster4312.isVirtual(id,false))throw new AssertionError(id);n+=4;}
 for(int i=0;i<16;i++){boolean m=(i&1)!=0,a=(i&2)!=0,v=(i&4)!=0,l=(i&8)!=0;boolean expected=m&&a&&(v||l);if(MagicVirtualMaster4312.assignable(m,a,v,l)!=expected)throw new AssertionError(i);n++;}
 for(String s:new String[]{null,""," ","vm_","vm_123","vm_"+"A".repeat(32)}){if(MagicVirtualMaster4312.reserved(s)||MagicVirtualMaster4312.isVirtual(s,true))throw new AssertionError(s);n+=2;}
 if(MagicVirtualMaster4312.validName(null)||MagicVirtualMaster4312.validName("  ")||MagicVirtualMaster4312.validName("a".repeat(121))||!MagicVirtualMaster4312.validName(" Александр ")||!MagicVirtualMaster4312.validName("a".repeat(120)))throw new AssertionError("name");n+=5;
 System.out.println("VirtualMaster4312Test: "+n+" checks passed");
 }
}
