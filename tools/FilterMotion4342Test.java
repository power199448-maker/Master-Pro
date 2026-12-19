package com.masterpro.app;
public final class FilterMotion4342Test {
    static int checks;static void eq(int got,int expected){checks++;if(got!=expected)throw new AssertionError(got+" != "+expected);}
    public static void main(String[] args){
        for(int limit=1;limit<=96;limit++){
            MagicFilterMotion4342 m=new MagicFilterMotion4342(limit);
            eq(m.sample(0,0,true,false),0);
            for(int i=1;i<limit;i++)eq(m.sample(0,-i,false,false),0);
            eq(m.sample(0,-limit,false,false),1);
            eq(m.sample(0,-limit,false,true),0);
            for(int i=1;i<limit;i++)eq(m.sample(0,-limit+i,false,true),0);
            eq(m.sample(0,0,true,true),-1);
            m.reset();eq(m.sample(5,-12,false,false),0);eq(m.sample(6,-1,false,false),1);
            m.reset();eq(m.sample(6,-1,false,true),0);eq(m.sample(5,-12,false,true),-1);
            m.reset();eq(m.sample(0,0,true,true),0);eq(m.sample(0,0,true,true),0);
            m.reset();eq(m.sample(3,-1,false,false),0);eq(m.sample(3,0,false,false),0);eq(m.sample(3,-1,false,false),limit==1?1:0);
            m.reset();eq(m.sample(10,-1,false,true),0);eq(m.sample(11,-1,false,true),0);eq(m.sample(10,-1,false,true),-1);
            m.reset();eq(m.sample(-1,0,false,false),0);eq(m.sample(0,0,true,false),0);
            m.reset();eq(m.sample(0,0,true,false),0);eq(m.sample(0,-limit,true,false),0);
        }
        System.out.println("Filter Motion checks: "+checks);
    }
}
