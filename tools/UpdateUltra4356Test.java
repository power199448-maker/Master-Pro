package com.masterpro.app;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
public class UpdateUltra4356Test {
    static int checks;
    static void check(boolean b){checks++;if(!b)throw new AssertionError("check "+checks);}
    static byte[] zip(String[] names,byte[][] values)throws Exception{
        ByteArrayOutputStream out=new ByteArrayOutputStream();try(ZipOutputStream z=new ZipOutputStream(out)){for(int i=0;i<names.length;i++){z.putNextEntry(new ZipEntry(names[i]));z.write(values[i]);z.closeEntry();}}return out.toByteArray();
    }
    public static void main(String[] args)throws Exception{
        File dir=Files.createTempDirectory("update-ultra-test").toFile();
        try{
            byte[] apk=zip(new String[]{"AndroidManifest.xml","classes.dex"},new byte[][]{{1,2,3},{4,5,6}});
            for(int i=0;i<2;i++){List<Integer> stages=new ArrayList<>();byte[] input=i==0?apk:zip(new String[]{"output/app.apk"},new byte[][]{apk});File f=UpdateArchive4161.prepare(new ByteArrayInputStream(input),dir,stages::add);check(Arrays.equals(Files.readAllBytes(f.toPath()),apk));check(stages.equals(i==0?Arrays.asList(0,1):Arrays.asList(0,1,2)));check(f.delete());check(dir.list().length==0);}
            for(byte[] invalid:new byte[][]{new byte[0],new byte[]{1,2},zip(new String[]{"README.md"},new byte[][]{{1}}),zip(new String[]{"a.apk","b.apk"},new byte[][]{apk,apk})}){List<Integer> stages=new ArrayList<>();try{UpdateArchive4161.prepare(new ByteArrayInputStream(invalid),dir,stages::add);throw new AssertionError("accepted invalid");}catch(IOException expected){check(!stages.contains(2));check(dir.list().length==0);}}
            System.out.println("Update Ultra archive stages: "+checks+" checks passed");
        }finally{for(File f:dir.listFiles())f.delete();dir.delete();}
    }
}
