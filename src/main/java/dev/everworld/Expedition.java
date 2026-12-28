package dev.everworld;

import java.util.*;

// People remain in the origin roster until arrival, but are excluded from local work.
record Expedition(List<UUID> party,int destination,long departure,long arrival,int bread,long cash) {
    static boolean launch(Simulation s,Simulation.Town from,int destination,long day) {
        var to=s.towns.get(destination);
        if (from==to || from.expedition!=null || from.people.size()<6 || from.treasury<60 ||
            from.bread<32 || to.people.size()>4 || to.people.size()>=to.district.capacity(to)) return false;
        int capacity=Math.min(2,to.district.capacity(to)-to.people.size());
        List<UUID> volunteers=from.people.reversed().stream()
            .filter(p -> p.adult() && !p.id.equals(from.leader) && !p.id.equals(from.courier))
            .limit(capacity).map(p -> p.id).toList();
        if (volunteers.size()!=capacity) return false;
        long days=2+(long)Math.hypot(to.x-from.x,to.z-from.z)/512;
        from.treasury-=60;
        from.bread-=32;
        from.expedition=new Expedition(volunteers,destination,day,day+days,32,60);
        return true;
    }

    void settle(Simulation s,Simulation.Town from,long day) {
        if (from.expedition!=this || day<arrival) return;
        var to=s.towns.get(destination);
        var migrants=from.people.stream().filter(p -> party.contains(p.id)).toList();
        if (migrants.isEmpty() || to.people.size()+migrants.size()>Math.min(64,to.district.capacity(to))) {
            from.bread+=bread;
            from.treasury+=cash;
        } else {
            boolean empty=to.people.isEmpty();
            from.people.removeAll(migrants);
            for (var p:migrants) { p.home=null; p.job=null; }
            to.people.addAll(migrants);
            if (empty) to.leader=migrants.getFirst().id;
            if (from.people.stream().noneMatch(p -> p.id.equals(from.leader)))
                from.leader=from.people.isEmpty()?null:from.people.getFirst().id;
            to.bread+=bread;
            to.treasury+=cash;
            s.migrated+=migrants.size();
            s.record(destination,empty?"resettled":"arrival");
        }
        from.expedition=null;
    }
}
