package com.masterpro.app;
public final class WebOrderDates4371Test {
 public static void main(String[] args){
  String id="0123456789abcdef0123456789abcdef",p="Ожидает подтверждения",w="В работе",f="Выполнен";
  if(MagicWebOrderDates4371.start(id,"",p,0,100)!=0)throw new AssertionError("creation is not start");
  if(MagicWebOrderDates4371.start(id,p,w,0,200)!=200)throw new AssertionError("first transition");
  if(MagicWebOrderDates4371.start(id,w,w,0,300)!=0)throw new AssertionError("do not fabricate old timestamp");
  if(MagicWebOrderDates4371.start(id,w,f,200,400)!=200)throw new AssertionError("preserve start on closure");
  if(MagicWebOrderDates4371.start(id,p,w,200,500)!=200)throw new AssertionError("preserve start on reopening");
  if(MagicWebOrderDates4371.start("",p,w,0,600)!=0)throw new AssertionError("ordinary order unaffected");
  if(MagicClosure4243.transition(w,f,0,400)!=400)throw new AssertionError("actual closure");
  System.out.println("7 web order date assertions passed");
 }
}
