package gra.model;

import java.util.*;

public class Technologia {
    private final String kod;
    private final String nazwa;
    private final int kosztNauki;
    private int aktualnyPostep;
    private final Set<String> wymaganeKody;

    public Technologia(String kod, String nazwa, int kosztNauki, Set<String> wymaganeKody) {
        if (kod == null || kod.isBlank()) {
            throw new IllegalArgumentException("Kod technologii nie moze byc pusty.");
        }
        if (nazwa == null || nazwa.isBlank()) {
            throw new IllegalArgumentException("Nazwa technologii nie moze byc pusta.");
        }
        if (kosztNauki <= 0) {
            throw new IllegalArgumentException("Koszt nauki musi byc dodatni.");
        }
        this.kod = kod;
        this.nazwa = nazwa;
        this.kosztNauki = kosztNauki;
        this.aktualnyPostep = 0;
        this.wymaganeKody = wymaganeKody == null
                ? new HashSet<>()
                : new HashSet<>(wymaganeKody);
    }

    public String getKod() {
        return kod;
    }

    public String getNazwa() {
        return nazwa;
    }

    public int getKosztNauki() {
        return kosztNauki;
    }

    public int getAktualnyPostep() {
        return aktualnyPostep;
    }

    public Set<String> getWymaganeKody() {
        return Collections.unmodifiableSet(wymaganeKody);
    }

    public boolean czyZbadana() {
        return aktualnyPostep >= kosztNauki;
    }

    public void dodajPostep(int punktyNauki) {
        if (punktyNauki > 0 && !czyZbadana()) {
            aktualnyPostep = Math.min(kosztNauki, aktualnyPostep + punktyNauki);
        }
    }

    public boolean czySpelniaWymagania(Set<Technologia> zbadaneTechnologie) {
        if (wymaganeKody.isEmpty()) {
            return true;
        }
        if (zbadaneTechnologie == null) {
            return false;
        }
        Set<String> zbadaneKody = new HashSet<>();
        for (Technologia technologia : zbadaneTechnologie) {
            if (technologia != null) {
                zbadaneKody.add(technologia.getKod());
            }
        }
        return zbadaneKody.containsAll(wymaganeKody);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Technologia other)) {
            return false;
        }
        return kod.equals(other.kod);
    }

    @Override
    public int hashCode() {
        return Objects.hash(kod);
    }
}

