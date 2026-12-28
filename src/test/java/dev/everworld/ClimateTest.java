package dev.everworld;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ClimateTest {
    @Test void wetCoatAndDrying() {
        var a=new Simulation.Account();
        a.coat=true;
        for(int i=0;i<8;i++) new Climate(-5,0,false,true).apply(a);
        assertEquals(1,a.wetness);
        double cold=a.warmth;
        for(int i=0;i<15;i++) new Climate(-5,10,true,false).apply(a);
        assertEquals(0,a.wetness);
        assertTrue(a.warmth>cold);
    }
    @Test void shade() {
        var a=new Simulation.Account();
        var b=new Simulation.Account();
        new Climate(38,0,true,false).apply(a);
        new Climate(38,0,false,false).apply(b);
        assertTrue(a.warmth<b.warmth);
    }
}
