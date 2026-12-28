package dev.everworld;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ResidentTest {
    @Test void workAndInheritance() {
        var s=new Simulation();
        var t=s.discover(0,0,1,null);
        var p=t.people.getFirst();
        var heir=t.people.get(1);
        t.grain=2;
        assertFalse(Simulation.mill(t,p,0));
        t.grain=6;
        assertTrue(Simulation.mill(t,p,0));
        assertFalse(Simulation.mill(t,p,0));
        assertEquals(3,t.grain);
        Simulation.lose(t,p);
        Simulation.lose(t,p);
        assertEquals(1,heir.savings);
        assertEquals(0,s.audit());
    }

    @Test void settlementCrossesGrid() {
        var s=new Simulation();
        var camp=s.discover(0,0,1,null);
        assertSame(camp,s.local(-2,-2));
        assertNull(s.local(-33,0));
        var far=s.discover(-500,0,1,null);
        assertSame(camp,s.local(-1,1));
        assertSame(far,s.local(-100,1));
    }

    @Test void property() {
        var s=new Simulation();
        var t=s.discover(0,0,1,UUID.randomUUID());
        t.y=65;
        var site=new Worksite(t.owner,1,65,1);
        assertTrue(site.valid(t));
        assertFalse(site.manage(UUID.randomUUID(),"cancel"));
        assertFalse(site.manage(t.owner,"resume"));
        site.phase=Worksite.Phase.SUPPLIED;
        assertTrue(site.manage(t.owner,"pause"));
        assertFalse(site.running());
        assertTrue(site.manage(t.owner,"resume"));
        assertTrue(site.manage(t.owner,"cancel"));
        assertFalse(site.manage(t.owner,"resume"));
    }

    @Test void cargoDeath() {
        var s=new Simulation();
        var t=s.discover(0,0,1,null);
        var p=t.people.getFirst();
        int before=t.bread;
        t.cargo=new Simulation.Shipment(0,8,10);
        t.courier=p.id;
        t.bread-=8;
        Simulation.lose(t,p);
        Simulation.lose(t,p);
        assertNull(t.cargo);
        assertEquals(before,t.bread);
    }
}
