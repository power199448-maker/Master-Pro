package com.masterpro.app;
import java.util.UUID;
final class MagicVirtualMaster4312 {
    private MagicVirtualMaster4312() {}
    static String newId(){return "vm_"+UUID.randomUUID().toString().replace("-","");}
    static boolean reserved(String id){return id!=null&&id.matches("vm_[0-9a-f]{32}");}
    static boolean isVirtual(String id,boolean flag){return reserved(id)&&flag;}
    static boolean assignable(boolean master,boolean active,boolean virtual,boolean licensed){return master&&active&&(virtual||licensed);}
    static boolean validName(String name){return name!=null&&!name.trim().isEmpty()&&name.trim().length()<=120;}
}
