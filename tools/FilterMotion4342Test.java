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
        // Every animation frame is bounded, monotonic and reversible, for different display densities.
        for(int height=0;height<=360;height++){
            int previous=0;
            for(int frame=0;frame<=60;frame++){
                float progress=frame/60f;
                int value=MagicFilterMotion4342.visibleHeight(height,progress);
                eq(value>=previous&&value<=height?1:0,1);
                eq(Math.abs(MagicFilterMotion4342.visibleHeight(height,1f-progress)-(height-value))<=1?1:0,1);
                previous=value;
            }
            eq(MagicFilterMotion4342.visibleHeight(height,-1f),0);
            eq(MagicFilterMotion4342.visibleHeight(height,2f),height);
        }
        eq((int)MagicFilterMotion4342.duration(0,1),240);
        eq((int)MagicFilterMotion4342.duration(1,0),240);
        eq((int)MagicFilterMotion4342.duration(.5f,0),120);
        eq((int)MagicFilterMotion4342.duration(.1f,0),80);
        System.out.println("Filter Motion checks: "+checks);
    }
}
