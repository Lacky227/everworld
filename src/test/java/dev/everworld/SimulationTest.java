package dev.everworld;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SimulationTest {
    @Test void trade() {
        var s = new Simulation();
        var t = s.discover(-1, 0, 42, null);
        var a = new Simulation.Account();
        s.accounts.put(UUID.randomUUID(),a);
        assertFalse(s.transact(a,t,Simulation.Action.BUY));
        for(int i=0;i<6;i++) assertTrue(s.transact(a,t,Simulation.Action.SELL));
        assertTrue(s.transact(a,t,Simulation.Action.DEPOSIT));
        assertFalse(s.transact(a,t,Simulation.Action.DEPOSIT));
        assertTrue(s.transact(a,t,Simulation.Action.WITHDRAW));
        assertTrue(s.transact(a,t,Simulation.Action.BUY));
        assertEquals(0,s.audit());
        t.treasury = 0;
        assertFalse(s.transact(a,t,Simulation.Action.SELL));
    }

    @Test void cargo() {
        var s = new Simulation();
        var t = s.discover(0,0,7,null);
        var d = s.discover(512,0,7,null);
        t.bread = 500;
        d.bread = 0;
        s.clock = s.clock.advance(24000);
        s.process(Long.MAX_VALUE);
        assertNotNull(t.cargo);
        long before = d.treasury;
        for(int i=0; i<2; i++) {
            s.clock = s.clock.advance(24000);
            s.process(Long.MAX_VALUE);
        }
        assertEquals(before-16,d.treasury);
        assertEquals(0,s.audit());
        assertEquals(0,s.process(Long.MAX_VALUE));
    }
}
