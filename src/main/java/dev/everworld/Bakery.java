package dev.everworld;

import java.util.UUID;

final class Bakery {
    UUID owner, worker, partner;
    boolean suspended, openShares;
    int capital=20;
    long dividends, sales;

    boolean manage(UUID id, Simulation.Account a,String action) {
        if (action.equals("invest")) {
            if (owner.equals(id) || a.wallet<10 || partner!=null || !openShares) return false;
            a.wallet-=10;
            cash+=10;
            partner=id;
            openShares=false;
            capital+=10;
            return true;
        }
        if (!owner.equals(id)) return false;
        if (action.equals("shares") && partner==null) openShares=!openShares;
        else if (action.equals("manage")) suspended=!suspended;
        else if (action.equals("fund") && a.wallet>=10 && capital<60) {
            a.wallet-=10;
            cash+=10;
            capital+=10;
        } else return false;
        return true;
    }
    long cash;
    int grain, bread;

    Bakery(UUID owner) {
        this.owner=owner;
        cash=20;
    }

    void work(Simulation.Town town, Simulation.Account investor,java.util.Map<UUID,Simulation.Account> accounts) {
        worker=null;
        if (suspended || town.bread>=town.people.size()*15 || town.treasury<5) return;
        for (int batch=0;batch<capital/20 && town.bread<town.people.size()*15 && town.treasury>=5;batch++)
            produce(town,investor,accounts);
    }

    private void produce(Simulation.Town town, Simulation.Account investor,java.util.Map<UUID,Simulation.Account> accounts) {
        var baker = town.people.stream().filter(p -> p.adult() && !town.away(p))
            .findFirst().orElse(null);
        if (baker==null) return;
        if (grain<3 && town.grain>=3 && cash>=4 && bread<capital-4) {
            town.grain-=3;
            grain+=3;
            cash-=3;
            town.treasury+=3;
        }
        if (grain>=3 && cash>=1 && bread<capital-4) {
            grain-=3;
            bread++;
            cash--;
            worker=baker.id;
            baker.savings++;
        }
        if (bread>0 && town.bread<town.people.size()*15 && town.treasury>=5) {
            town.treasury-=5;
            cash+=5;
            sales++;
            bread--;
            town.bread++;
        }
        if (cash>capital) {
            long profit=cash-capital;
            long share=partner!=null && sales%3==0?1:0;
            if (share!=0) accounts.get(partner).wallet+=share;
            investor.wallet+=profit-share;
            dividends+=profit;
            cash=capital;
        }
    }
}
