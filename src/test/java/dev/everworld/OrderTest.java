package dev.everworld;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OrderTest {
    @Test void escrow() {
        var s=new Simulation();
        var t=s.discover(0,0,2,null);
        UUID buyer=UUID.randomUUID(), supplier=UUID.randomUUID();
        var a=new Simulation.Account();
        s.accounts.put(buyer,a);
        s.accounts.put(supplier,new Simulation.Account());
        assertFalse(Order.post(s,t,buyer));
        for(int i=0;i<10;i++) s.transact(a,t,Simulation.Action.SELL);
        assertTrue(Order.post(s,t,buyer));
        assertEquals(0,s.audit());
        assertFalse(t.order.deliver(s,t,buyer));
        assertTrue(t.order.deliver(s,t,supplier));
        assertFalse(t.order.deliver(s,t,supplier));
        assertFalse(t.order.collect(supplier));
        assertFalse(Order.post(s,t,null));
        assertTrue(t.order.collect(buyer));
        assertFalse(t.order.collect(buyer));
        assertTrue(Order.post(s,t,supplier));
        t.order.expire(s,t,7);
        t.order.expire(s,t,8);
        assertEquals(20,s.accounts.get(supplier).wallet);
        assertEquals(0,s.audit());
    }

    @Test void invalidContent() {
        assertThrows(IllegalArgumentException.class,()->new Rules(java.util.List.of(1,2,3,-1),java.util.List.of("Ola")));
        assertThrows(IllegalArgumentException.class,()->new Rules(java.util.List.of(1,2,3,4),java.util.List.of("")));
    }
}
