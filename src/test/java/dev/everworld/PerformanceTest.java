package dev.everworld;

import com.google.gson.Gson;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PerformanceTest {
    @Test void pressureExpiresAndQueuesDrain() {
        var budget=new TickBudget();
        assertEquals(3_000_000,budget.regional());
        budget.begin(46_000_000,0);
        assertEquals(1_000_000,budget.regional());
        for (int i=0;i<20;i++) budget.begin(10_000_000,500_000);
        assertEquals(4_000_000,budget.total());
        budget.begin(0,6_000_000);
        assertEquals(2_000_000,budget.total());
        for (int count:new int[]{0,1,21,128,1024}) {
            int pending=count;
            for (int slot=0;slot<20;slot++) {
                int n=TickBudget.minimum(pending,slot);
                assertTrue(n>=0 && n<=pending);
                pending-=n;
            }
            assertEquals(0,pending);
        }
    }

    private Simulation scenario() {
        var s=new Simulation();
        for(int i=0;i<16;i++) {
            var id=new UUID(7331,i);
            var t=s.discover(i*512,0,7331,null);
            t.owner=id;
            t.y=64;
            for (int j=1;j<=4;j++) t.district.surveyed.add(new District.Plot(t.x+6*j,64,0));
            if (i%3==0) {
                t.treasury-=20;
                t.bakery=new Bakery(id);
                s.accounts.put(id,new Simulation.Account());
            }
        }
        return s;
    }

    @Test void slicedDaysMatchFullSweeps() {
        var full=scenario();
        var sliced=scenario();
        for(int day=1;day<=480;day++) {
            full.clock=full.clock.advance(Calendar.DAY);
            sliced.clock=sliced.clock.advance(Calendar.DAY);
            full.process(Long.MAX_VALUE);
            for(int i=0;i<sliced.towns.size();i++) assertEquals(1,sliced.process(0));
            assertEquals(0,sliced.process(0));
            // The empty visit advances the round-robin cursor too. Finish that empty sweep.
            for(int i=1;i<sliced.towns.size();i++) assertEquals(0,sliced.process(0));
            assertEquals(0,sliced.audit());
            assertEquals(sliced.foodStock(),sliced.foodIn-sliced.foodUsed);
            assertTrue(sliced.towns.stream().allMatch(t->t.district.balanced()));
        }
        var gson=new Gson();
        assertEquals(gson.toJson(full),gson.toJson(sliced));
    }

    @Test void footprintMatchesPlacementOrder() {
        var b=new Worksite(null,0,0,0);
        int cells=0;
        for(int x=-2;x<=2;x++) for(int z=-2;z<=2;z++) for(int y=0;y<4;y++) {
            int stage=Construction.stage(x,y,z);
            if (stage==Worksite.COUNT) continue;
            var pos=Construction.target(b,stage);
            assertEquals(x,pos.getX());
            assertEquals(y,pos.getY());
            assertEquals(z,pos.getZ());
            cells++;
        }
        assertEquals(Worksite.COUNT,cells);
    }

    @Test void pagesPreserveUtf16Boundaries() {
        var writer=new SavePages();
        String text="а".repeat(SavePages.SIZE-1)+"🌍"+"x".repeat(SavePages.SIZE);
        writer.write(text,0,text.length()-2);
        writer.write(text.toCharArray(),text.length()-2,1);
        writer.write('x');
        var pages=writer.finish();
        assertEquals(3,pages.size());
        assertEquals(text,String.join("",pages));
        assertTrue(pages.stream().allMatch(p->p.length()<=SavePages.SIZE));
    }
}
