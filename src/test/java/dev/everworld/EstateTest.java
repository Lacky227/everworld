package dev.everworld;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EstateTest {
    @Test void saleLeaseAndTax() {
        var s=new Simulation();
        var t=s.discover(-1,0,8,null);
        var a=UUID.randomUUID();
        var b=UUID.randomUUID();
        for (var id:new UUID[]{a,b}) {
            var account=new Simulation.Account();
            s.accounts.put(id,account);
            for(int i=0;i<24;i++) assertTrue(s.transact(account,t,Simulation.Action.SELL));
        }
        t.district.surveyed.add(new District.Plot(-2,64,2));
        assertTrue(Estate.transact(s,a,-1,0,"claim"));
        assertTrue(t.district.surveyed.isEmpty());
        assertFalse(Estate.clear(s,0,1,null));
        assertFalse(Estate.transact(s,b,-1,0,"list"));
        assertTrue(Estate.transact(s,a,-1,0,"lease"));
        assertTrue(Estate.transact(s,b,-1,0,"rent"));
        assertFalse(Estate.transact(s,a,-1,0,"list"));
        assertTrue(Estate.clear(s,-4,4,b));
        s.clock=s.clock.advance(30*24000L);
        assertTrue(Estate.transact(s,a,-1,0,"list"));
        assertTrue(Estate.transact(s,b,-1,0,"claim"));
        assertTrue(Estate.clear(s,-4,4,b));
        assertFalse(Estate.clear(s,-4,4,a));
        assertEquals(0,s.audit());
    }
}
