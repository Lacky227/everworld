package dev.everworld;

import java.util.UUID;

final class Worksite {
    enum Phase { PLANNED, VALIDATED, FUNDED, SUPPLIED, BUILDING, BLOCKED, PAUSED, COMPLETE, CANCELLED }
    static final int COUNT=18;
    UUID owner,worker;
    District.Kind kind;
    int paid;
    boolean functional() { return paid==COUNT && !damaged && phase!=Phase.BLOCKED; }
    long address() { return ((long)x<<32) | (z&0xffffffffL); }
    int x,y,z,placed,reserved;
    Phase phase=Phase.PLANNED;
    boolean operating, damaged;

    Worksite(UUID owner,int x,int y,int z) {
        this.owner=owner;
        this.x=x;
        this.y=y;
        this.z=z;
    }
    boolean valid(Simulation.Town t) {
        if (kind!=null) return owner==null && phase!=null && paid>=placed && paid<=COUNT &&
            placed>=0 && reserved==COUNT-paid && Math.abs((long)x-t.x)<=24 && Math.abs((long)z-t.z)<=24 &&
            Math.abs((long)y-t.y)<=5 && finished()==(placed==COUNT);
        return owner!=null && owner.equals(t.owner) && phase!=null && placed>=0 && placed<=COUNT && reserved>=0 && reserved<=COUNT && (!running() || (placed<COUNT && reserved==COUNT-placed)) &&
            Simulation.region(x,z)==Simulation.region(t.x,t.z) &&
            Math.abs((long)x-t.x)<=16 && Math.abs((long)z-t.z)<=16 &&
            Math.abs((long)y-t.y)<=5 && (!finished() || placed==COUNT);
    }
    boolean finished() { return phase==Phase.COMPLETE; }
    boolean running() { return phase==Phase.SUPPLIED || phase==Phase.BUILDING || phase==Phase.BLOCKED; }
    boolean manage(UUID actor,String action) {
        if (!owner.equals(actor) || finished() || phase==Phase.CANCELLED) return false;
        if (action.equals("cancel")) phase=Phase.CANCELLED;
        else if (action.equals("pause") && running()) phase=Phase.PAUSED;
        else if (action.equals("resume") && phase==Phase.PAUSED) phase=Phase.SUPPLIED;
        else return false;
        return true;
    }
}
