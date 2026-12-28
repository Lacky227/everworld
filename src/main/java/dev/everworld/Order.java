package dev.everworld;

import java.util.UUID;

/** One fully funded wheat requisition per market. A null buyer denotes the town. */
final class Order {
    enum Status { OPEN, FULFILLED, EXPIRED, COLLECTED }
    static final int QUANTITY=8, REWARD=20;
    UUID buyer, supplier;
    long deadline;
    Status status=Status.OPEN;

    Order(UUID buyer,long day) {
        this.buyer=buyer;
        deadline=day+7;
    }

    long escrow() { return status==Status.OPEN ? REWARD : 0; }

    void expire(Simulation s,Simulation.Town town,long day) {
        if (status!=Status.OPEN || day<deadline) return;
        if (buyer==null) town.treasury+=REWARD;
        else s.accounts.get(buyer).wallet+=REWARD;
        status=Status.EXPIRED;
    }

    boolean deliver(Simulation s, Simulation.Town town, UUID player) {
        if (status!=Status.OPEN || s.clock.day()>=deadline || player.equals(buyer) ||
            (buyer==null && town.grain>5000-QUANTITY)) return false;
        var a=s.accounts.get(player);
        a.wallet+=REWARD;
        a.reputation=Math.min(100,a.reputation+1);
        supplier=player;
        if (buyer==null) { town.grain+=QUANTITY; s.foodIn+=QUANTITY; }
        status=Status.FULFILLED;
        return true;
    }

    boolean collect(UUID player) {
        if (!player.equals(buyer) || status!=Status.FULFILLED) return false;
        status=Status.COLLECTED;
        return true;
    }

    static boolean post(Simulation s, Simulation.Town town, UUID buyer) {
        if (town==null || town.people.isEmpty() || (town.order!=null &&
            (town.order.status==Status.OPEN || (town.order.buyer!=null &&
             town.order.status==Status.FULFILLED)))) return false;
        if (buyer==null) {
            if (town.treasury<REWARD) return false;
            town.treasury-=REWARD;
        } else {
            var account=s.accounts.get(buyer);
            if (account.wallet<REWARD) return false;
            account.wallet-=REWARD;
        }
        town.order=new Order(buyer,s.clock.day());
        return true;
    }
}
