package dev.everworld;

/** Soft limits between atomic operations. Back off for a second after a slow tick. */
final class TickBudget {
    private int pressure;

    void begin(long previousServerNanos,long previousModNanos) {
        if (previousServerNanos>=45_000_000 || previousModNanos>5_000_000) pressure=20;
        else if (pressure>0) pressure--;
    }

    long regional() { return pressure==0?3_000_000:1_000_000; }
    long total() { return pressure==0?4_000_000:2_000_000; }

    // Drain the current batch before the next one, even when the deadline is tight.
    static int minimum(int pending,int tickInSecond) {
        return Math.ceilDiv(pending,20-tickInSecond);
    }
}
