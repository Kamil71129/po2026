package gra.model;

import java.util.*;

public class Technologia {
    private final String kod;
    private final String nazwa;
    private final int kosztNauki;
    private int postepNauki;
    private final Set<String> wymaganeKody;

    public Technologia(String kod, String nazwa, int kosztNauki, Set<String> wymaganeKody) {
        if (kod == null || kod.isBlank()) {
            throw new IllegalArgumentException("Kod technologi nie moze byc pusty");
        }
        if (nazwa == null || nazwa.isBlank()) {
            throw new IllegalArgumentException("Nazwa technologii nie moze byc pusta");
        }
        if (kosztNauki <= 0) {
            throw new IllegalArgumentException("Koszt nauki musi byc dodatni.");
        }
        this.kod = kod;
        this.nazwa = nazwa;
        this.kosztNauki = kosztNauki;
        this.postepNauki = 0;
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

    public int getPostepNauki() {
        return postepNauki;
    }

    public Set<String> getWymaganeKody() {
        return Collections.unmodifiableSet(wymaganeKody);
    }

    public boolean czyZbadana() {
        return postepNauki >= kosztNauki;
    }

    public void dodajPunktNauki(int punkty) {
        if (punkty > 0 && !czyZbadana()) {
            postepNauki = Math.min(kosztNauki, postepNauki + punkty);
        }
    }
}

