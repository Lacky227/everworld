package dev.everworld;

import java.util.*;

final class Simulation {
    static final int LIMIT = 1024;
    transient Rules rules = Rules.defaults();
    final Map<UUID,Contact> contacts = new HashMap<>();
    record Contact(UUID id, String name, long home) {}
    Calendar clock = new Calendar(0, 30);
    boolean paused;
    int cursor;
    long issued, circulating, migrated;
    final List<Town> towns = new ArrayList<>();
    final Map<Long,Integer> regions = new HashMap<>();
    final Map<UUID,Account> accounts = new HashMap<>();
    final List<Event> history = new ArrayList<>();

    record Event(long day, int town, String kind) {}
    record Shipment(int destination, int bread, long arrival) {}
    static class Account {
        long wallet, bank;
        Long lender;
        int sales, reputation;
        boolean coat;
        double warmth = 20, wetness;
    }
    static class Citizen {
        UUID id, household, parent;
        int skill, supplies;
        long worked = -1;
        float health = 20;
        boolean adult() { return days>=16*480 && days<65*480; }
        String name;
        int days;
        long savings;
        Citizen(Random random, Rules rules) {
            id = new UUID(random.nextLong(), random.nextLong());
            name = rules.names().get(random.nextInt(rules.names().size()))
                + " " + List.of("Vale","Hill","Brook","Stone").get(random.nextInt(4));
            days = (18 + random.nextInt(37)) * 480;
        }
    }
    static class Town {
        int y = Integer.MIN_VALUE;
        UUID courier, pack;
        float packHealth;
        Expedition expedition;
        boolean away(Citizen p) {
            return p.id.equals(courier) || (expedition!=null && expedition.party().contains(p.id));
        }
        long departure;
        Worksite site;
        int fertility, x, z, grain, bread, houses, relations;
        long treasury, processed;
        UUID owner, leader;
        Bakery bakery;
        Order order;
        Credit credit;
        List<Citizen> people = new ArrayList<>();
        Shipment cargo;
        int price(Calendar calendar) {
            return 3 + Math.max(0, 8 - bread / Math.max(1, people.size()))
                + (calendar.season() == Calendar.Season.WINTER ? 2 : 0);
        }
    }
    static long region(int x, int z) {
        return ((long)(x >> 9) << 32) | ((z >> 9) & 0xffffffffL);
    }
    Town at(int x, int z) {
        Integer i = regions.get(region(x,z));
        return i == null ? null : towns.get(i);
    }
    Town local(int x,int z) {
        Town best=at(x,z);
        long distance=32*32+1;
        for (int dx=-512;dx<=512;dx+=512) for (int dz=-512;dz<=512;dz+=512) {
            Town other=at(x+dx,z+dz);
            if (other==null) continue;
            long a=other.x-x,b=other.z-z;
            long d=a*a+b*b;
            if (d<distance) { best=other; distance=d; }
        }
        return best;
    }

    Town discover(int x, int z, long seed, UUID founder) {
        long key = region(x,z);
        if (regions.containsKey(key)) return at(x,z);
        if (towns.size() >= LIMIT) return null;
        var random = new Random(new SplittableRandom(seed ^ key).nextLong());
        Town town = new Town();
        town.x = x;
        town.fertility = random.nextInt(4)==0 ? -1 : 0;
        town.z = z;
        town.owner = founder;
        town.processed = clock.day();
        int population = founder == null ? 6 + random.nextInt(15) : 3;
        for (int i=0; i<population; i++) town.people.add(new Citizen(random,rules));
        households(town);
        town.leader = town.people.getFirst().id;
        town.houses = (population + 3) / 4;
        town.grain = population * 12;
        town.bread = population * 10;
        town.treasury = population * 100L;
        issued += town.treasury;
        regions.put(key, towns.size());
        towns.add(town);
        if (founder != null) record(towns.size()-1, "founded");
        return town;
    }

    static void households(Town t) {
        for (int i=0;i<t.people.size();i++) {
            Citizen p=t.people.get(i);
            if (p.household==null) p.household=t.people.get(i-i%2).id;
        }
    }

    static void lose(Town t,Citizen p) {
        if (!t.people.remove(p)) return;
        Citizen heir=t.people.stream().filter(c -> Objects.equals(c.household,p.household)).findFirst().orElse(null);
        if (heir!=null) heir.savings+=p.savings;
        else t.treasury+=p.savings;
        t.grain+=p.supplies;
        if (p.id.equals(t.leader)) t.leader=t.people.isEmpty()?null:t.people.getFirst().id;
        if (p.id.equals(t.courier)) {
            if (t.cargo!=null) t.bread+=t.cargo.bread;
            t.courier=null;
            t.cargo=null;
        }
    }

    static boolean mill(Town t,Citizen worker,long day) {
        if (!t.people.contains(worker) || !worker.adult() || t.away(worker) ||
            worker.worked>=day || t.grain<3 || t.treasury<1 || t.bread>=40*t.people.size()) return false;
        t.grain-=3;
        t.bread++;
        t.treasury--;
        worker.savings++;
        worker.worked=day;
        worker.skill=Math.min(100,worker.skill+1);
        return true;
    }

    void record(int index, String event) {
        if (history.size() >= 64) history.removeFirst();
        history.add(new Event(clock.day(), index, event));
    }

    // One visit per region per sweep. No physical tick replay.
    int process(long budgetNanos) {
        long start = System.nanoTime();
        int done = 0;
        for (int i=0; i<towns.size(); i++) {
            int index = cursor;
            cursor = (cursor+1) % towns.size();
            Town town = towns.get(index);
            if (town.processed < clock.day()) {
                day(index, town);
                done++;
            }
            if (System.nanoTime()-start >= budgetNanos) break;
        }
        return done;
    }

    private void day(int index, Town t) {
        long day = ++t.processed;
        var season = new Calendar(day * Calendar.DAY, clock.length()).season();
        var random = new Random(new SplittableRandom(day * 7919 + region(t.x,t.z)).nextLong());
        if (t.cargo != null && day >= t.cargo.arrival) {
            Town dest = towns.get(t.cargo.destination);
            int cost = t.cargo.bread * 2;
            if (dest.treasury >= cost && dest.bread < 10000) {
                dest.treasury -= cost;
                t.treasury += cost;
                dest.bread += t.cargo.bread;
                t.relations = Math.min(100,t.relations+1);
            } else t.bread += t.cargo.bread;
            t.cargo = null;
            t.courier = null;
        }
        if (t.expedition!=null) t.expedition.settle(this,t,day);
        if (t.credit!=null) t.credit.mature(this,day);
        if (t.order!=null) t.order.expire(this,t,day);
        int n = t.people.size();
        if (n>0 && t.grain<n*3 && day%7==0) Order.post(this,t,null);
        if (n > 0 && t.bakery != null) t.bakery.work(t, accounts.get(t.bakery.owner));
        if (n == 0) return;
        int harvest = rules.harvest().get(season.ordinal());
        t.grain = Math.min(5000, t.grain + Math.max(0,harvest + t.fertility) * n);
        int baked = Math.min(Math.max(0, 40*n-t.bread), Math.min(t.grain/3, n*2));
        t.grain -= 3*baked;
        t.bread += baked;
        for (Citizen person : t.people) {
            person.days++;
            if (t.away(person)) continue;
            if (t.treasury > 0 && person.days >= 16*480 && baked > 0) {
                t.treasury--;
                person.savings++;
            }
            if (t.bread > 0) {
                t.bread--;
                if (person.savings > 0) {
                    person.savings--;
                    t.treasury++;
                }
            }
        }
        if (t.bread > n*20 && t.houses*4 <= n && t.grain >= 48 && n < 64) {
            t.grain -= 48;
            t.houses++;
        }
        if (day % 120 == 0 && t.bread > n*5 && n < t.houses*4 && n < 64) {
            Citizen child = new Citizen(random,rules);
            child.id = new UUID(0x4557000000000000L + index,day);
            child.days = 0;
            Citizen parent=t.people.stream().filter(Citizen::adult).findFirst().orElse(null);
            if (parent!=null) {
                child.parent=parent.id;
                child.household=parent.household;
            } else child.household=child.id;
            t.people.add(child);
        }
        Citizen oldest = Collections.max(t.people, Comparator.comparingInt(p -> p.days));
        if (oldest.days >= 80*480 || (t.bread == 0 && day % 14 == 0)) {
            lose(t,oldest);
        }
        if (t.people.isEmpty()) {
            t.leader = null;
            record(index,"abandoned");
            return;
        }
        if ((oldest.id.equals(t.leader) && !t.people.contains(oldest)) || day % 480 == 0) {
            t.leader = t.people.get(random.nextInt(t.people.size())).id;
            record(index,"election");
        }
        if (day % (4L*clock.length()) == 0 && t.bread >= n*3) {
            t.bread -= n;
            record(index,"festival");
        }
        if (t.site!=null && t.site.finished() && !t.site.damaged) {
            t.site.operating=mill(t,t.people.getFirst(),day);
        }
        if (towns.size()>1 && day%30==0 && t.bread>n*15 && t.expedition==null)
            Expedition.launch(this,t,(index+1)%towns.size(),day);
        if (towns.size() > 1 && t.cargo == null && t.bread > n*12) {
            int next = (index+1)%towns.size();
            Town dest = towns.get(next);
            if (dest.bread < dest.people.size()*10 && dest.treasury >= 16) {
                long distance = (long)Math.hypot(t.x-dest.x,t.z-dest.z);
                var driver=t.people.stream().filter(p -> p.adult() && !t.away(p)).findFirst().orElse(null);
                if (driver==null) return;
                if (t.pack==null) {
                    if (t.bread<12) return;
                    t.bread-=4;
                    t.pack=new UUID(0x45575041434b0000L+index,day);
                    t.packHealth=15;
                }
                t.courier=driver.id;
                t.departure=day;
                t.bread -= 8;
                t.cargo = new Shipment(next,8,day+1+distance/512+(harvest==0?2:0));
            }
        }
    }

    enum Action { BUY, SELL, DEPOSIT, WITHDRAW }
    boolean transact(Account a, Town t, Action action) {
        if (t == null || t.people.isEmpty()) return false;
        int price = t.price(clock);
        switch (action) {
            case BUY -> {
                if (a.wallet < price || t.bread <= 0) return false;
                a.wallet -= price;
                t.treasury += price;
                t.bread--;
            }
            case SELL -> {
                if (t.treasury < 2 || t.grain >= 5000) return false;
                t.grain++;
                t.treasury -= 2;
                a.wallet += 2;
                a.sales = Math.min(1000000,a.sales+1);
            }
            case DEPOSIT -> {
                if (a.wallet < 10) return false;
                a.wallet -= 10;
                a.bank += 10;
            }
            case WITHDRAW -> {
                if (a.bank < 10) return false;
                a.bank -= 10;
                a.wallet += 10;
            }
        }
        return true;
    }

    long audit() {
        long sum = circulating;
        for (Town t : towns) if (t.bakery != null) sum = Math.addExact(sum,t.bakery.cash);
        for (Town t : towns) {
            sum = Math.addExact(sum,t.treasury);
            if (t.site!=null) sum=Math.addExact(sum,t.site.reserved);
            if (t.expedition!=null) sum=Math.addExact(sum,t.expedition.cash());
            if (t.order!=null) sum=Math.addExact(sum,t.order.escrow());
            for (Citizen p : t.people) sum = Math.addExact(sum,p.savings);
        }
        for (Account a : accounts.values()) sum = Math.addExact(sum,Math.addExact(a.wallet,a.bank));
        return Math.subtractExact(sum,issued);
    }
}
