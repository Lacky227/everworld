package dev.everworld;

import java.util.*;
import static dev.everworld.Simulation.*;

final class Council {
    enum Treaty { INDEPENDENT, PROPOSED, TRADE, KINGDOM }
    Treaty treaty=Treaty.INDEPENDENT;
    int partner=-1, trust, tax=1;
    long proposed, revenue;
    boolean capital;
    List<UUID> seats=new ArrayList<>();

    void convene(Town t) {
        seats.clear();
        if (t.people.isEmpty()) return;
        if (t.leader!=null) seats.add(t.leader);
        for (var p:t.people) {
            if (seats.size()>=3) break;
            if (p.adult() && !t.away(p) && !seats.contains(p.id)) seats.add(p.id);
        }
        tax=t.bread<t.people.size()*3?0:t.treasury<t.people.size()*40L?2:1;
    }

    private void dissolve() {
        partner=-1;
        treaty=Treaty.INDEPENDENT;
        capital=false;
        trust=0;
    }

    void trade(Simulation s,int from,int to,long day) {
        if (from==to || (partner!=-1 && partner!=to)) return;
        if (partner==-1) {
            if (s.towns.get(to).council.partner!=-1) return;
            proposed=day;
            partner=to;
            treaty=Treaty.PROPOSED;
        }
        trust=Math.min(100,trust+1);
    }

    void govern(Simulation s,int index,long day) {
        Town t=s.towns.get(index);
        if (seats.isEmpty() || day%30==0 || !Objects.equals(t.leader,seats.getFirst())) convene(t);
        if (partner<0) return;
        Town other=s.towns.get(partner);
        Council peer=other.council;
        if (t.people.isEmpty() || other.people.isEmpty() || (peer.partner!=-1 && peer.partner!=index)) {
            if (peer.partner==index) peer.dissolve();
            dissolve();
            return;
        }
        if (treaty==Treaty.PROPOSED && day>=proposed+2) {
            if (seats.size()<2 || other.treasury<10) { dissolve(); return; }
            peer.partner=index;
            peer.trust=trust;
            treaty=peer.treaty=Treaty.TRADE;
            s.record(index,"treaty");
        }
        if (treaty==Treaty.TRADE && trust+peer.trust>=6 && seats.size()==3 && peer.seats.size()==3
            && t.people.size()+other.people.size()>=24 && t.treasury>=120 && other.treasury>=120) {
            treaty=peer.treaty=Treaty.KINGDOM;
            capital=t.people.size()>other.people.size() || (t.people.size()==other.people.size() && index<partner);
            peer.capital=!capital;
            s.record(capital?index:partner,"kingdom");
        }
        if (treaty==Treaty.KINGDOM && day%30==0 && !capital && t.treasury>t.people.size()*40L) {
            t.treasury-=2;
            other.treasury+=2;
            peer.revenue+=2;
        }
        if (treaty==Treaty.KINGDOM && (t.treasury==0 || t.people.size()<3)) {
            peer.dissolve();
            dissolve();
            s.record(index,"secession");
        }
    }
}
