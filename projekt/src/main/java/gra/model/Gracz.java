package gra.model;

import java.util.*;

public class Gracz {
    private final String nazwa;
    private final boolean sterowanyPrzezAI;
    private final Map<TypZasobu, Integer> zasoby = new EnumMap<>(TypZasobu.class);
    private final List<Osada> osady = new ArrayList<>();
    private final List<Jednostka> jednostki = new ArrayList<>();
    private final Set<Technologia> zbadaneTechnologie = new HashSet<>();
    private Technologia aktywneBadanie;
    private final Map<String, Integer> zapisanePostepyBadan = new HashMap<>();

    public Gracz(String nazwa, boolean sterowanyPrzezAI) {
        if (nazwa == null || nazwa.isBlank()) {
            throw new IllegalArgumentException("Nazwa gracza nie moze byc pusta");
        }
        this.nazwa = nazwa;
        this.sterowanyPrzezAI = sterowanyPrzezAI;
        for (TypZasobu typ: TypZasobu.values()) {
            zasoby.put(typ, 0);
        }
    }

    public String getNazwa() {
        return nazwa;
    }

    public boolean isSterowanyPrzezAI() {
        return sterowanyPrzezAI;
    }

    public Map<TypZasobu, Integer> getZasoby() {
        return Collections.unmodifiableMap(zasoby);
    }

    public List<Osada> getOsady() {
        return Collections.unmodifiableList(osady);
    }

    public List<Jednostka> getJednostki() {
        return Collections.unmodifiableList(jednostki);
    }

    public Set<Technologia> getZbadaneTechnologie() {
        return Collections.unmodifiableSet(zbadaneTechnologie);
    }

    public Technologia getAktywneBadanie() {
        return aktywneBadanie;
    }

    public boolean czyZbadanoTechnologie(String kod) {
        if (kod == null || kod.isBlank()) {
            return false;
        }
        for (Technologia technologia : zbadaneTechnologie) {
            if (technologia.getKod().equals(kod)) {
                return true;
            }
        }
        return false;
    }

    public void ustawAktywneBadanie(Technologia technologia) {
        if (technologia == null) {
            if (this.aktywneBadanie != null && !this.aktywneBadanie.czyZbadana()) {
                zapisanePostepyBadan.put(this.aktywneBadanie.getKod(), this.aktywneBadanie.getAktualnyPostep());
            }
            this.aktywneBadanie = null;
            return;
        }
        if (czyZbadanoTechnologie(technologia.getKod())) {
            throw new NiedozwolonyRuchException("Technologia " + technologia.getNazwa() + " zostala juz zbadana.");
        }
        if (!technologia.czySpelniaWymagania(zbadaneTechnologie)) {
            throw new NiedozwolonyRuchException("Nie spelniono wymagan wstepnych dla technologii: " + technologia.getNazwa());
        }
        if (this.aktywneBadanie != null && !this.aktywneBadanie.czyZbadana()) {
            zapisanePostepyBadan.put(this.aktywneBadanie.getKod(), this.aktywneBadanie.getAktualnyPostep());
        }
        int zapisanyPostep = zapisanePostepyBadan.getOrDefault(technologia.getKod(), 0);
        if (technologia.getAktualnyPostep() == 0 && zapisanyPostep > 0) {
            technologia.dodajPostep(zapisanyPostep);
        }
        this.aktywneBadanie = technologia;
    }

    public void dodajOsade(Osada osada) {
        if (osada != null && !osady.contains(osada)) {
            osady.add(osada);
        }
    }

    public void usunOsade(Osada osada) {
        osady.remove(osada);
    }

    public void dodajJednostke(Jednostka jednostka) {
        if (jednostka != null && !jednostki.contains(jednostka)) {
            jednostki.add(jednostka);
        }
    }

    public void usunJednostke(Jednostka jednostka) {
        jednostki.remove(jednostka);
    }

    public boolean czyPosiadaZasoby(Map<TypZasobu, Integer> koszt) {
        if (koszt == null) {
            return true;
        }
        for (Map.Entry<TypZasobu, Integer> wpis : koszt.entrySet()) {
            int wymagane = wpis.getValue();
            if (wymagane > 0 && zasoby.getOrDefault(wpis.getKey(), 0) < wymagane) {
                return false;
            }
        }
        return true;
    }

    public void zuzyjZasoby(Map<TypZasobu, Integer> koszt) {
        if (!czyPosiadaZasoby(koszt)) {
            throw new NiedozwolonyRuchException("Brak wystarczajacych zasobow do wykonania tej akcji.");
        }
        if (koszt == null) {
            return;
        }
        for (Map.Entry<TypZasobu, Integer> wpis : koszt.entrySet()) {
            int wymagane = wpis.getValue();
            if (wymagane > 0) {
                int aktualnaWartosc = zasoby.getOrDefault(wpis.getKey(), 0);
                zasoby.put(wpis.getKey(), aktualnaWartosc - wymagane);
            }
        }
    }

    public void dodajZasoby(Map<TypZasobu, Integer> przychod) {
        if (przychod == null) {
            return;
        }
        for (Map.Entry<TypZasobu, Integer> wpis: przychod.entrySet()) {
            int aktualnaWartosc = zasoby.getOrDefault(wpis.getKey(), 0);
            zasoby.put(wpis.getKey(), aktualnaWartosc + wpis.getValue());
        }
    }

    public void wykonajPostepBadan() {
        if (aktywneBadanie == null) {
            return;
        }
        int dostepnaNauka = zasoby.getOrDefault(TypZasobu.NAUKA, 0);
        int brakujacaNauka = Math.max(0, aktywneBadanie.getKosztNauki() - aktywneBadanie.getAktualnyPostep());
        int doZuzycia = Math.min(dostepnaNauka, brakujacaNauka);

        if (doZuzycia > 0) {
            aktywneBadanie.dodajPostep(doZuzycia);
            zasoby.put(TypZasobu.NAUKA, dostepnaNauka - doZuzycia);
        }
        if (aktywneBadanie.czyZbadana()) {
            zapisanePostepyBadan.remove(aktywneBadanie.getKod());
            odblokujTechnologie(aktywneBadanie);
            aktywneBadanie = null;
        }
    }

    public void odblokujTechnologie(Technologia technologia) {
        if (technologia != null) {
            zbadaneTechnologie.add(technologia);
        }
    }

    public void odnowPunktyRuchuJednostek() {
        for (Jednostka jednostka : jednostki) {
            jednostka.odnowRuch();
        }
    }

    public boolean maAktywneSily() {
        if (!osady.isEmpty()) {
            return true;
        }
        for (Jednostka jednostka : jednostki) {
            if (jednostka.czyZyje()) {
                return true;
            }
        }
        return false;
    }

}
