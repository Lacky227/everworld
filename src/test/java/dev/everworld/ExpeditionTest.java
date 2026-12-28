package dev.everworld;

import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ExpeditionTest {
    @Test void resettle() {
        var s=new Simulation();
        var source=s.discover(0,0,1,null);
        var target=s.discover(512,0,1,null);
        for (var person : List.copyOf(target.people)) Simulation.lose(target,person);
        int population=source.people.size();
        int bread=source.bread+target.bread;
        assertTrue(Expedition.launch(s,source,1,0));
        assertEquals(0,s.audit());
        var trip=source.expedition;
        assertFalse(Expedition.launch(s,source,1,0));
        trip.settle(s,source,1);
        assertTrue(target.people.isEmpty());
        trip.settle(s,source,3);
        trip.settle(s,source,4);
        assertEquals(population,source.people.size()+target.people.size());
        assertEquals(bread,source.bread+target.bread);
        assertEquals(trip.party(),target.people.stream().map(p->p.id).toList().reversed());
        assertTrue(trip.party().contains(target.leader));
        assertEquals(0,s.audit());
    }
}
