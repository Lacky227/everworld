package dev.everworld;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CalendarTest {
    @Test void seasons() {
        var start = new Calendar(0, 30);
        assertEquals(30, start.advance(719999).date());
        assertEquals(Calendar.Season.SUMMER, start.advance(720000).season());
        assertEquals(Calendar.Season.SPRING, start.advance(2880000).season());
        assertThrows(IllegalArgumentException.class, () -> start.advance(-1));
        assertThrows(ArithmeticException.class, () -> start.advance(Long.MAX_VALUE).advance(1));
    }

    @Test void climate() {
        var summer = new Calendar(45 * 24000, 30);
        var winter = summer.advance(60 * 24000);
        assertTrue(summer.temperature(.8, 64, 6000, false) > winter.temperature(.8, 64, 6000, false));
        assertTrue(winter.temperature(.8, 64, 6000, false) > winter.temperature(.8, 180, 18000, true));
    }
}
