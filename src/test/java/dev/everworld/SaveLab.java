package dev.everworld;

import com.google.gson.Gson;
import java.util.*;

/** Isolate page encoding from NBT and disk I/O. Alternate order to reduce warm-up bias. */
public class SaveLab {
    private static final Gson JSON=new Gson();
    private static List<String> original(WorldData.Save state) {
        String json=JSON.toJson(state);
        List<String> result=new ArrayList<>();
        for(int i=0;i<json.length();i+=SavePages.SIZE)
            result.add(json.substring(i,Math.min(i+SavePages.SIZE,json.length())));
        return result;
    }

    private static List<String> streamed(WorldData.Save state) {
        var out=new SavePages();
        JSON.toJson(state,out);
        return out.finish();
    }

    public static void main(String[] args) {
        var sim=new Simulation();
        for(int i=0;i<Simulation.LIMIT;i++) sim.discover(i*512,0,7331,null);
        var state=new WorldData.Save(4,sim);
        long[][] samples=new long[2][20];
        for(int round=-6;round<20;round++) {
            List<String> first=null;
            for(int j=0;j<2;j++) {
                int type=(round+j)&1;
                long start=System.nanoTime();
                var pages=type==0?original(state):streamed(state);
                long elapsed=System.nanoTime()-start;
                if (round>=0) samples[type][round]=elapsed;
                if (first!=null && !first.equals(pages)) throw new AssertionError("Page mismatch");
                first=pages;
            }
        }
        for(int i=0;i<2;i++) {
            var a=samples[i];
            Arrays.sort(a);
            System.out.printf(Locale.ROOT,"%s ms p50=%.3f p95=%.3f max=%.3f%n",
                i==0?"original":"streamed",a[9]/1e6,a[18]/1e6,a[19]/1e6);
        }
    }
}
