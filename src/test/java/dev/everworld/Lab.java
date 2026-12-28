package dev.everworld;

public class Lab {
    public static void main(String[] args) {
        long seed = args.length>0 ? Long.parseLong(args[0]) : 42;
        int days = args.length>1 ? Integer.parseInt(args[1]) : 1200;
        var s = new Simulation();
        for (int i=0; i<100; i++) {
            var t=s.discover(i*512,0,seed,null);
            t.y=64;
            if (i%10==0) {
                var investor=new java.util.UUID(seed,i);
                s.accounts.put(investor,new Simulation.Account());
                t.treasury-=20;
                t.bakery=new Bakery(investor);
            }
            for (int x=-2;x<=2;x++) for(int z=-2;z<=2;z++)
                if(x!=0 || z!=0) t.district.surveyed.add(new District.Plot(t.x+x*6,64,z*6));
        }
        long[] processing=new long[days];
        long start=System.nanoTime();
        for(int i=1; i<=days; i++) {
            s.clock = s.clock.advance(24000);
            long began=System.nanoTime();
            s.process(Long.MAX_VALUE);
            processing[i-1]=System.nanoTime()-began;
            for (var town:s.towns) if (!town.district.balanced())
                throw new AssertionError("Material drift on day "+i);
            if (s.foodStock()!=s.foodIn-s.foodUsed) throw new AssertionError("Food drift on day "+i+": "+(s.foodStock()-s.foodIn+s.foodUsed));
            if(s.audit()!=0) throw new AssertionError("Ledger drift on day "+i);
            if(i%120==0 || i==days)
                System.out.printf("day=%d population=%d bread=%d trade=%d events=%d copper=%d migrants=%d%n",i,
                    s.towns.stream().mapToInt(t->t.people.size()).sum(),
                    s.towns.stream().mapToInt(t->t.bread).sum(),
                    s.towns.stream().mapToInt(t->t.relations).sum(),s.history.size(),s.issued,s.migrated);
        }
        System.out.printf("projects=%d homes=%d jobs=%d unemployed=%d wages=%d foodless=%d emptyTreasury=%d empty=%d materialDrift=0%n",
            s.towns.stream().mapToInt(t->t.district.buildings.size()).sum(),
            s.towns.stream().mapToInt(t->t.district.count(District.Kind.HOME)).sum(),
            s.towns.stream().mapToInt(t->t.district.employment).sum(),
            s.towns.stream().mapToInt(t->t.district.unemployed).sum(),
            s.towns.stream().mapToLong(t->t.district.wages).sum(),
            s.towns.stream().filter(t->t.bread==0).count(),s.towns.stream().filter(t->t.treasury==0).count(),
            s.towns.stream().filter(t->t.people.isEmpty()).count());
        for (var tier:District.Tier.values()) System.out.printf("%s=%d ",tier,
            s.towns.stream().filter(t -> t.district.tier(t)==tier && !t.people.isEmpty()).count());
        System.out.printf("kingdoms=%d agreements=%d revenue=%d timber=%d clothing=%d tools=%d foodDrift=%d%n",
            s.towns.stream().filter(t->t.council.capital).count(),
            s.towns.stream().filter(t->t.council.treaty==Council.Treaty.TRADE).count()/2,
            s.towns.stream().mapToLong(t->t.council.revenue).sum(),
            s.towns.stream().mapToLong(t->t.district.cut).sum(),
            s.towns.stream().mapToLong(t->t.district.sewn).sum(),
            s.towns.stream().mapToLong(t->t.district.forged).sum(),s.foodStock()+s.foodUsed-s.foodIn);
        var firms=s.towns.stream().map(t->t.bakery).filter(java.util.Objects::nonNull).toList();
        System.out.printf("bakeries=%d cash=%d belowBatchCost=%d sales=%d dividends=%d%n",
            firms.size(),firms.stream().mapToLong(f->f.cash).sum(),firms.stream().filter(f->f.cash<4).count(),
            firms.stream().mapToLong(f->f.sales).sum(),firms.stream().mapToLong(f->f.dividends).sum());
        System.out.println("Elapsed ms including reporting: "+(System.nanoTime()-start)/1e6);
        if (days>0) {
            java.util.Arrays.sort(processing);
            System.out.printf(java.util.Locale.ROOT,"Regional ms p50=%.6f p95=%.6f p99=%.6f max=%.6f total=%.3f%n",
                processing[(days-1)/2]/1e6,processing[(int)Math.ceil(days*.95)-1]/1e6,
                processing[(int)Math.ceil(days*.99)-1]/1e6,processing[days-1]/1e6,
                java.util.Arrays.stream(processing).sum()/1e6);
        }
    }
}
