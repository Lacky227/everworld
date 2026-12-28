package dev.everworld;

import java.util.UUID;

/** One municipal microloan per treasury, one outstanding loan per player. */
final class Credit {
    UUID borrower;
    long due;
    int balance=22;
    boolean extended, defaulted;

    static boolean borrow(Simulation s,Simulation.Town t,UUID id) {
        var a=s.accounts.get(id);
        if (t==null || t.people.isEmpty() || t.credit!=null || a==null || a.lender!=null ||
            a.reputation<1 || t.treasury<20+5L*t.people.size()) return false;
        var loan=new Credit();
        loan.borrower=id;
        loan.due=s.clock.day()+30;
        t.credit=loan;
        a.lender=Simulation.region(t.x,t.z);
        t.treasury-=20;
        a.wallet+=20;
        return true;
    }

    static Credit find(Simulation s, Simulation.Account a) {
        return a.lender==null?null:s.towns.get(s.regions.get(a.lender)).credit;
    }

    boolean service(Simulation s, UUID id, boolean extend) {
        var a=s.accounts.get(id);
        if (!borrower.equals(id) || find(s,a)!=this) return false;
        if (extend) {
            if (extended) return false;
            due=Math.max(due,s.clock.day())+15;
            balance+=2;
            extended=true;
            return true;
        }
        if (a.wallet==0) return false;
        var t=s.towns.get(s.regions.get(a.lender));
        int amount=(int)Math.min(a.wallet,balance);
        a.wallet-=amount;
        t.treasury+=amount;
        balance-=amount;
        if (balance==0) {
            t.credit=null;
            a.lender=null;
            if (!defaulted) a.reputation=Math.min(100,a.reputation+1);
        }
        return true;
    }

    void mature(Simulation s,long day) {
        if (day<=due || defaulted) return;
        var a=s.accounts.get(borrower);
        a.reputation=Math.max(-100,a.reputation-2);
        defaulted=true;
    }
}
