package dev.everworld;

import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DistrictTest {
    private Simulation.Town camp(Simulation s) {
        var t=s.discover(0,0,6,UUID.randomUUID());
        t.y=64;
        t.fertility=0;
        for (int i=1;i<=3;i++) t.district.surveyed.add(new District.Plot(6*i,64,0));
        return t;
    }
    private void days(Simulation s,int n) {
        for (int i=0;i<n;i++) {
            s.clock=s.clock.advance(Calendar.DAY);
            s.process(Long.MAX_VALUE);
            assertEquals(0,s.audit());
            assertEquals(s.foodIn-s.foodUsed,s.foodStock());
            for (var t:s.towns) assertTrue(t.district.balanced());
        }
    }
    @Test void jobAndHousingWithoutCommands() {
        var s=new Simulation();
        var t=camp(s);
        t.district.active=true;
        days(s,1);
        var home=t.district.buildings.getFirst();
        assertEquals(District.Kind.HOME,home.kind);
        assertEquals(18,home.reserved);
        assertEquals(0,home.placed);
        assertEquals(4,t.district.capacity(t));
        assertFalse(t.district.plan(t,s.clock.season(),false));
        t.district.active=false;
        days(s,119);
        assertTrue(home.functional());
        assertNotNull(t.people.getFirst().home);
        assertEquals(8,t.district.capacity(t));
        assertEquals(4,t.people.size());
        assertEquals(0,home.reserved);
        assertEquals(0,home.placed);
        assertTrue(t.district.wages>0);
    }
    @Test void shortfalls() {
        var s=new Simulation();
        var t=camp(s);
        var d=t.district;
        t.treasury=5;
        assertFalse(d.plan(t,s.clock.season(),false));
        t.treasury=300;
        d.timber=11;
        assertFalse(d.plan(t,s.clock.season(),false));
        assertFalse(d.balanced());
        d.timber=16;
        d.delegated=false;
        assertFalse(d.plan(t,s.clock.season(),false));
        d.delegated=true;
        assertTrue(d.plan(t,s.clock.season(),false));
        var b=d.pending();
        b.phase=Worksite.Phase.BLOCKED;
        days(s,3);
        assertEquals(0,b.paid);
        assertEquals(1,d.starts);
    }
    @Test void fundedIndustryAndTreaty() {
        var s=new Simulation();
        var t=camp(s);
        var partner=s.discover(512,0,42,null);
        t.council.trade(s,0,1,0);
        days(s,3);
        assertEquals(Council.Treaty.TRADE,t.council.treaty);
        assertEquals(0,partner.council.partner);
        for (var p:List.copyOf(partner.people)) Simulation.lose(partner,p);
        days(s,1);
        assertEquals(Council.Treaty.INDEPENDENT,t.council.treaty);
    }
    @Test void winterShortageDrawsFreightAndTradeAgreement() {
        var s=new Simulation();
        s.clock=s.clock.advance(90L*Calendar.DAY);
        var source=s.discover(0,0,7,null);
        var destination=s.discover(512,0,7,null);
        source.bread=source.people.size()*30;
        destination.bread=0;
        destination.grain=0;
        destination.y=64;
        destination.district.surveyed.add(new District.Plot(518,64,0));
        s.foodIn=s.foodStock();
        days(s,1);
        assertEquals(Calendar.Season.WINTER,s.clock.season());
        assertNotNull(source.courier);
        assertNotNull(source.pack);
        assertEquals(95,source.cargo.arrival());
        assertEquals(District.Kind.FARM,destination.district.pending().kind);
        assertEquals(Order.Status.OPEN,destination.order.status);
        days(s,4);
        assertEquals(Council.Treaty.PROPOSED,source.council.treaty);
        assertEquals(1,source.relations);
        days(s,2);
        assertEquals(Council.Treaty.TRADE,destination.council.treaty);
        assertEquals(0,destination.district.output);
        assertEquals(6,destination.district.pending().paid);
    }
    @Test void productionWaitsForBuyers() {
        var s=new Simulation();
        var t=camp(s);
        var owner=new Simulation.Account();
        s.accounts.put(t.owner,owner);
        t.bakery=new Bakery(t.owner);
        t.treasury-=20;
        t.bread=60;
        s.foodIn=s.foodStock();
        days(s,5);
        assertEquals(20,t.bakery.cash);
        assertEquals(0,t.bakery.bread);
        assertNull(t.bakery.worker);
        assertEquals(0,t.bakery.sales);
    }
    @Test void successionAndSecession() {
        var s=new Simulation();
        var t=s.discover(0,0,42,null);
        var other=s.discover(512,0,42,null);
        while (t.people.size()+other.people.size()<24) {
            var recruit=new Simulation.Citizen(new Random(t.people.size()),s.rules);
            t.people.add(recruit);
            Simulation.households(t);
        }
        t.council.trade(s,0,1,0);
        days(s,3);
        for(int i=0;i<6;i++) t.council.trade(s,0,1,4);
        days(s,1);
        assertEquals(Council.Treaty.KINGDOM,t.council.treaty);
        assertNotEquals(t.council.capital,other.council.capital);
        var leader=t.leader;
        Simulation.lose(t,t.people.getFirst());
        days(s,1);
        assertNotEquals(leader,t.leader);
        assertEquals(t.leader,t.council.seats.getFirst());
        while (other.people.size()>2) Simulation.lose(other,other.people.getLast());
        days(s,1);
        assertEquals(Council.Treaty.INDEPENDENT,t.council.treaty);
        assertEquals(-1,other.council.partner);
    }
    @Test void investorPermissionAndDividend() {
        var s=new Simulation();
        var t=camp(s);
        var id=UUID.randomUUID();
        var owner=new Simulation.Account();
        var other=new Simulation.Account();
        s.accounts.put(t.owner,owner);
        s.accounts.put(id,other);
        t.bakery=new Bakery(t.owner);
        t.treasury-=30;
        other.wallet=10;
        assertFalse(t.bakery.manage(id,other,"manage"));
        assertFalse(t.bakery.manage(id,other,"invest"));
        assertTrue(t.bakery.manage(t.owner,owner,"shares"));
        assertTrue(t.bakery.manage(id,other,"invest"));
        days(s,3);
        assertEquals(1,other.wallet);
        assertEquals(2,owner.wallet);
        assertTrue(t.bakery.manage(t.owner,owner,"manage"));
        days(s,2);
        assertEquals(3,t.bakery.sales);
    }
}
