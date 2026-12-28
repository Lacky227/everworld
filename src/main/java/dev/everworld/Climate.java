package dev.everworld;

record Climate(double air, double heat, boolean sheltered, boolean wet) {
    static double front(long ticks,int x,int z) {
        return 3*Math.sin(ticks/16000.0+x/480.0+z/960.0);
    }

    void apply(Simulation.Account a) {
        double dry=heat*.01+(sheltered?.06:.025);
        a.wetness=Math.clamp(a.wetness+(wet?.2:-dry),0,1);
        double insulation=a.coat?8-6*a.wetness:0;
        double room=sheltered?air*.55+9:air;
        double target=room+insulation+heat-6*a.wetness;
        a.warmth+=(target-a.warmth)*.08;
    }
}
