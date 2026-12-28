package dev.everworld;

import java.util.*;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

/** Wall-clock timings inside Fabric tick boundaries. Print only after the server stops. */
final class TickProbe {
    static volatile String phase="loading";
    private static final List<Sample> samples=new ArrayList<>();
    private static long start,last,worldStart,worlds,ew,regional,active,reports,remaining;
    record Sample(String phase,long[] times,long backlog) {}

    static void install() {
        Everworld.observer=(total,r,a,p,b)->{
            ew=total; regional=r; active=a; reports=p; remaining=b;
        };
        ServerTickEvents.START_SERVER_TICK.register(s->{
            start=System.nanoTime();
            worlds=ew=regional=active=reports=remaining=0;
        });
        ServerTickEvents.START_LEVEL_TICK.register(l->worldStart=System.nanoTime());
        ServerTickEvents.END_LEVEL_TICK.register(l->worlds+=System.nanoTime()-worldStart);
        ServerTickEvents.END_SERVER_TICK.register(s->{
            long elapsed=System.nanoTime()-start;
            if (samples.size()<10000)
                samples.add(new Sample(phase,new long[]{elapsed,ew,worlds,regional,active,reports,
                    last==0?0:start-last},remaining));
            last=start;
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(s->{
            var groups=new LinkedHashMap<String,List<Sample>>();
            for (var row:samples) {
                groups.computeIfAbsent(row.phase,k->new ArrayList<>()).add(row);
                if (Set.of("active","workshop","return").contains(row.phase))
                    groups.computeIfAbsent("play",k->new ArrayList<>()).add(row);
            }
            groups.forEach(TickProbe::print);
            samples.clear();
            phase="loading";
            last=0;
        });
    }
    static void print(String label,List<Sample> rows) {
        String[] names={"tick","ew","levels","regional","active","reports","interval"};
        for(int i=0;i<names.length;i++) {
            int field=i;
            long[] nanos=rows.stream().mapToLong(s->s.times[field]).sorted().toArray();
            int n=nanos.length;
            System.out.printf(Locale.ROOT,"EWPERF %s %s n=%d p50=%.6f p95=%.6f p99=%.6f max=%.6f mean=%.6f ms%n",
                label,names[i],n,nanos[(n-1)/2]/1e6,nanos[(int)Math.ceil(.95*n)-1]/1e6,
                nanos[(int)Math.ceil(.99*n)-1]/1e6,nanos[n-1]/1e6,Arrays.stream(nanos).average().orElseThrow()/1e6);
        }
        System.out.printf("EWQUEUE %s peak=%d end=%d%n",label,rows.stream().mapToLong(Sample::backlog).max().orElseThrow(),rows.getLast().backlog);
    }
}
