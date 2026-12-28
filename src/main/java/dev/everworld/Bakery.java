package dev.everworld;

import java.util.UUID;

final class Bakery {
    UUID owner, worker;
    long cash;
    int grain, bread;

    Bakery(UUID owner) {
        this.owner=owner;
        cash=20;
    }

    void work(Simulation.Town town, Simulation.Account investor) {
        var baker = town.people.stream().filter(p -> p.days>=16*480 && p.days<65*480)
            .findFirst().orElse(null);
        worker = baker==null ? null : baker.id;
        if (worker==null) return;
        if (grain<3 && town.grain>=3 && cash>=4 && bread<16) {
            town.grain-=3;
            grain+=3;
            cash-=3;
            town.treasury+=3;
        }
        if (grain>=3 && cash>=1 && bread<16) {
            grain-=3;
            bread++;
            cash--;
            baker.savings++;
        }
        if (bread>0 && town.bread<town.people.size()*15 && town.treasury>=5) {
            town.treasury-=5;
            cash+=5;
            bread--;
            town.bread++;
        }
        if (cash>20) {
            investor.wallet+=cash-20;
            cash=20;
        }
    }
}
