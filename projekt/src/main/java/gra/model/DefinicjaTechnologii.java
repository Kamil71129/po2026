package gra.model;

import java.util.EnumMap;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

public record DefinicjaTechnologii(
        String kod,
        String nazwa,
        int kosztNauki,
        Set<String> wymaganeKody,
        String opisEfektu,
        int bonusAtaku,
        int bonusObrony,
        Map<TypZasobu, Integer> bonusyPrzychodu
) {
    public DefinicjaTechnologii {
        if (kod == null || kod.isEmpty()) {
            throw new IllegalArgumentException("Kod technologii nie moze byc pusty.");
        }
        if (nazwa == null || nazwa.isBlank()) {
            throw new IllegalArgumentException("Nazwa technologii nie moze byc pusta.");
        }
        if (kosztNauki <= 0) {
            throw new IllegalArgumentException("Koszt nauki musi byc dodatni");
        }
        if (bonusAtaku < 0 || bonusObrony < 0) {
            throw new IllegalArgumentException("Bonusy bojowe nie moga byc ujemne");
        }
        wymaganeKody = (wymaganeKody == null) ? Set.of() : Set.copyOf(wymaganeKody);
        opisEfektu = (opisEfektu == null) ? "" : opisEfektu;
        if (bonusyPrzychodu == null || bonusyPrzychodu.isEmpty()) {
            bonusyPrzychodu = Map.of();
        }
        else {
            Map<TypZasobu, Integer> kopia = new EnumMap<>(TypZasobu.class);
            kopia.putAll(bonusyPrzychodu);
            bonusyPrzychodu = Collections.unmodifiableMap(kopia);
        }
    }
}
