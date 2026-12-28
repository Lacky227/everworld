package dev.everworld;

public class Lab {
    public static void main(String[] args) {
        long seed = args.length>0 ? Long.parseLong(args[0]) : 42;
        int days = args.length>1 ? Integer.parseInt(args[1]) : 1200;
        var s = new Simulation();
        for (int i=0; i<100; i++) s.discover(i*512,0,seed,null);
        long start=System.nanoTime();
        for(int i=1; i<=days; i++) {
            s.clock = s.clock.advance(24000);
            s.process(Long.MAX_VALUE);
            if(s.audit()!=0) throw new AssertionError("Ledger drift on day "+i);
            if(i%120==0 || i==days)
                System.out.printf("day=%d population=%d bread=%d trade=%d events=%d copper=%d migrants=%d%n",i,
                    s.towns.stream().mapToInt(t->t.people.size()).sum(),
                    s.towns.stream().mapToInt(t->t.bread).sum(),
                    s.towns.stream().mapToInt(t->t.relations).sum(),s.history.size(),s.issued,s.migrated);
        }
        System.out.println("Elapsed ms including reporting: "+(System.nanoTime()-start)/1e6);
    }
}
