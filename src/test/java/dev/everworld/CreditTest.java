package dev.everworld;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CreditTest {
    @Test void defaultAndRecovery() {
        var s=new Simulation();
        UUID id=UUID.randomUUID();
        var a=new Simulation.Account();
        s.accounts.put(id,a);
        var t=s.discover(0,0,3,null);
        assertFalse(Credit.borrow(s,t,id));
        a.reputation=1;
        assertTrue(Credit.borrow(s,t,id));
        assertFalse(Credit.borrow(s,s.discover(512,0,3,null),id));
        var loan=t.credit;
        assertEquals(0,s.audit());
        assertFalse(loan.service(s,UUID.randomUUID(),false));
        loan.mature(s,31);
        loan.mature(s,32);
        assertEquals(-1,a.reputation);
        assertTrue(loan.service(s,id,true));
        assertFalse(loan.service(s,id,true));
        assertTrue(loan.service(s,id,false));
        assertEquals(4,loan.balance);
        for(int i=0;i<2;i++) s.transact(a,t,Simulation.Action.SELL);
        assertTrue(loan.service(s,id,false));
        assertNull(t.credit);
        assertNull(a.lender);
        assertFalse(loan.service(s,id,false));
        assertEquals(0,s.audit());
    }
}
