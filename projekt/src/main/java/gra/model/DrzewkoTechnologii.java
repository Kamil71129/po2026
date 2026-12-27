package gra.model;

import java.util.*;

public class DrzewkoTechnologii {
    public static final String KOD_ROLNICTWO = "TECH_AGR";
    public static final String KOD_GORNICTWO = "TECH_GORN";
    public static final String KOD_LUCZNICTWO = "TECH_LUCZ";
    public static final String KOD_FORTYFIKACJE = "TECH_FORT";
    public static final String KOD_KOWALSTWO = "TECH_KOW";
    public static final String KOD_AKADEMIA = "TECH_AKAD";

    private final Map<String, DefinicjaTechnologii> definicje = new LinkedHashMap<>();

    public DrzewkoTechnologii() {
        this(utworzDomyslneDefinicje());
    }

    public DrzewkoTechnologii(List<DefinicjaTechnologii> listaDefinicji) {
        if (listaDefinicji == null || listaDefinicji.isEmpty()) {
            throw new IllegalArgumentException("Lista definicji technologii nie moze byc pusta");
        }
        for (DefinicjaTechnologii definicja : listaDefinicji) {
            if (definicja == null) {
                throw new IllegalArgumentException("Definicja technologii nie moze byc pusta");
            }
            if (definicje.containsKey(definicja.kod())) {
                throw new IllegalArgumentException("Zduplikowany kod technologii: " + definicja.kod());
            }
            definicje.put(definicja.kod(), definicja);
        }
        for (DefinicjaTechnologii definicja : definicje.values()) {
            for (String wymaganyKod : definicja.wymaganeKody()) {
                if (wymaganyKod.equals(definicja.kod())) {
                    throw new IllegalArgumentException("Technologia nie moze wymagac samej siebie: " + definicja.kod());
                }
                if (!definicje.containsKey(wymaganyKod)) {
                    throw new IllegalArgumentException("Technologia " + definicja.kod() + " wymaga nieznanego kodu: " + wymaganyKod);
                }
            }
        }
    }

    private static List<DefinicjaTechnologii> utworzDomyslneDefinicje() {
        return List.of(
                new DefinicjaTechnologii(KOD_ROLNICTWO, "Rolnictwo", 15, Set.of(),
                        "+2 Zywnosci z kazdej osady", 0, 0, Map.of(TypZasobu.ZYWNOSC, 2)),
                new DefinicjaTechnologii(KOD_GORNICTWO, "Gornictwo", 18, Set.of(),
                        "+2 Produkcji z kazdej osady", 0, 0, Map.of(TypZasobu.PRODUKCJA, 2)),
                new DefinicjaTechnologii(KOD_LUCZNICTWO, "Lucznictwo", 20, Set.of(KOD_ROLNICTWO),
                        "Odblokowuje rekrutacje Lucznika", 0, 0, Map.of()),
                new DefinicjaTechnologii(KOD_FORTYFIKACJE, "Fortyfikacje", 25, Set.of(KOD_GORNICTWO),
                        "+2 do obrony wszystkich jednostek", 0, 2, Map.of()),
                new DefinicjaTechnologii(KOD_KOWALSTWO, "Kowalstwo", 28, Set.of(KOD_GORNICTWO),
                        "+3 do ataku wszystkich jednostek", 3, 0, Map.of()),
                new DefinicjaTechnologii(KOD_AKADEMIA, "Akademia", 35, Set.of(KOD_ROLNICTWO, KOD_FORTYFIKACJE),
                        "+3 Nauki z kazdej osady", 0, 0, Map.of(TypZasobu.NAUKA, 3))
        );
    }

    public Technologia utworzTechnologie(String kod) {
        DefinicjaTechnologii definicja = definicje.get(kod);
        if (definicja == null) {
            throw new NiedozwolonyRuchException("Nieznany kod technologii: " + kod);
        }
        return new Technologia(
                definicja.kod(),
                definicja.nazwa(),
                definicja.kosztNauki(),
                definicja.wymaganeKody()
        );
    }

    public List<Technologia> pobierzWszystkieTechnologie() {
        List<Technologia> wynik = new ArrayList<>();
        for (String kod : definicje.keySet()) {
            wynik.add(utworzTechnologie(kod));
        }
        return Collections.unmodifiableList(wynik);
    }

    public List<Technologia> pobierzDostepneDoBadania(Gracz gracz) {
        if (gracz == null) {
            return List.of();
        }
        List<Technologia> dostepne = new ArrayList<>();
        for (String kod : definicje.keySet()) {
            if (gracz.czyZbadanoTechnologie(kod)) {
                continue;
            }
            Technologia kandydat = utworzTechnologie(kod);
            if (kandydat.czySpelniaWymagania(gracz.getZbadaneTechnologie())) {
                dostepne.add(kandydat);
            }
        }
        return Collections.unmodifiableList(dostepne);
    }

    public boolean czyZbadanoWszystkie(Gracz gracz) {
        if (gracz == null) {
            return false;
        }
        for (String kod : definicje.keySet()) {
            if (!gracz.czyZbadanoTechnologie(kod)) {
                return false;
            }
        }
        return true;
    }

    public String pobierzOpisEfektu(String kod) {
        DefinicjaTechnologii definicja = definicje.get(kod);
        return definicja == null ? "" : definicja.opisEfektu();
    }

    public int obliczBonusAtaku(Gracz gracz) {
        if (gracz == null) {
            return 0;
        }
        int suma = 0;
        for (DefinicjaTechnologii definicja : definicje.values()) {
            if (gracz.czyZbadanoTechnologie(definicja.kod())) {
                suma += definicja.bonusAtaku();
            }
        }
        return suma;
    }

    public int obliczBonusObrony(Gracz gracz) {
        if (gracz == null) {
            return 0;
        }
        int suma = 0;
        for (DefinicjaTechnologii definicja : definicje.values()) {
            if (gracz.czyZbadanoTechnologie(definicja.kod())) {
                suma += definicja.bonusObrony();
            }
        }
        return suma;
    }

    public Map<TypZasobu, Integer> obliczBonusyPrzychodu(Gracz gracz) {
        Map<TypZasobu, Integer> suma = new EnumMap<>(TypZasobu.class);
        if (gracz == null) {
            return suma;
        }
        for (DefinicjaTechnologii definicja : definicje.values()) {
            if (gracz.czyZbadanoTechnologie(definicja.kod())) {
                for (Map.Entry<TypZasobu, Integer> wpis : definicja.bonusyPrzychodu().entrySet()) {
                    suma.merge(wpis.getKey(), wpis.getValue(), Integer::sum);
                }
            }
        }
        return suma;
    }

    public int getLiczbaTechnologii() {
        return definicje.size();
    }
}
