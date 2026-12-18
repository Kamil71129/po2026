package gra.model;

import java.util.*;

public class Gracz {
    private final String nazwa;
    private final boolean sterowanyPrzezAI;
    private final Map<TypZasobu, Integer> zasoby = new EnumMap<>(TypZasobu.class);
    private final List<Osada> osady = new ArrayList<>();
    private final List<Jednostka> jednostki = new ArrayList<>();
    private final Set<Technologia> zbadaneTechnologie = new HashSet<>();
    private Technologia aktywneBadania;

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

    public Technologia getAktywneBadania() {
        return aktywneBadania;
    }

    public void ustawAktywneBadanie(Technologia technologia) {
        this.aktywneBadania = technologia;
    }

    public void dodajOsade(Osada osada) {
        if (osada != null && !osady.contains(osada)) {
            osady.add(osada);
        }
    }

    public void dodajJednostke(Jednostka jednostka) {
        if (jednostka != null && !jednostki.contains(jednostka)) {
            jednostki.add(jednostka);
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
        if (aktywneBadania == null) {
            return;
        }
        int dostepnaNauka = zasoby.getOrDefault(TypZasobu.NAUKA, 0);
        if (dostepnaNauka <= 0) {
            return;
        }

        int brakujacyPostep = aktywneBadania.getKosztNauki() - aktywneBadania.getPostepNauki();
        int zuzytaNauka = Math.min(dostepnaNauka, brakujacyPostep);

        aktywneBadania.dodajPunktNauki(zuzytaNauka);
        zasoby.put(TypZasobu.NAUKA, dostepnaNauka - zuzytaNauka);

        if(aktywneBadania.czyZbadana()) {
            odblokujTechnologie(aktywneBadania);
            aktywneBadania = null;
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

}
