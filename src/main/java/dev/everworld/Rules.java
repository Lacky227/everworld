package dev.everworld;

import java.util.List;

record Rules(List<Integer> harvest, List<String> names) {
    Rules {
        harvest = List.copyOf(harvest);
        names = List.copyOf(names);
        if (harvest.size()!=4 || harvest.stream().anyMatch(n -> n<0 || n>12))
            throw new IllegalArgumentException("harvest requires four values from 0 to 12");
        if (names.isEmpty() || names.size()>256 ||
            names.stream().anyMatch(n -> n.isBlank() || n.length()>32 || n.chars().anyMatch(Character::isISOControl)))
            throw new IllegalArgumentException("names requires 1–256 nonblank names of up to 32 characters");
    }

    static Rules defaults() {
        return new Rules(List.of(3,5,6,0),List.of("Ola","Mira","Tara","Lev","Roman","Yar"));
    }
}
