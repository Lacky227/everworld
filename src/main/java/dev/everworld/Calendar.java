package dev.everworld;

record Calendar(long ticks, int length) {
    static final int DAY = 24000;
    enum Season { SPRING, SUMMER, AUTUMN, WINTER }

    Calendar {
        if (ticks < 0 || length < 1 || length > 365) throw new IllegalArgumentException("Invalid calendar");
    }

    long day() { return ticks / DAY; }
    int date() { return (int)(day() % length) + 1; }
    Season season() { return Season.values()[(int)(day() / length % 4)]; }

    Calendar advance(long elapsed) {
        if (elapsed < 0) throw new IllegalArgumentException("Negative elapsed time");
        return new Calendar(Math.addExact(ticks, elapsed), length);
    }

    double temperature(double biome, int altitude, long time, boolean rain) {
        double year = ticks / (4.0 * length * DAY);
        return 15 * biome + 5 + 10 * Math.sin(2 * Math.PI * (year - .125))
            + 4 * Math.cos(2 * Math.PI * (time - 6000) / DAY)
            - Math.max(0, altitude - 64) * .08 - (rain ? 4 : 0);
    }
}
