package com.masterpro.app;
public class SimpleRepair432Test {
 public static void main(String[] args){int n=0;String[] states={"Новый","Согласован","В работе","Ожидает запчасти","Готов к выдаче","Выполнен","Отменён","Отказ от ремонта",null,"","unknown"};for(int i=0;i<states.length;i++){boolean start=i==0||i==1||i==3,close=i==2||i==4;if(MagicSimpleRepair432.canStart(states[i])!=start||MagicSimpleRepair432.canClose(states[i])!=close)throw new AssertionError(i);n+=2;if(MagicSimpleRepair432.canStart(states[i])&&MagicClosure4243.isClosed(states[i]))throw new AssertionError(i);n++;}System.out.println("Simple Repair checks: "+n);}
}
