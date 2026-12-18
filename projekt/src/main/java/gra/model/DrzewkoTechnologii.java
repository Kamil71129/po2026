package gra.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class DrzewkoTechnologii {
    public static final String KOD_ROLNICTWO = "TECH_AGR";
    public static final String KOD_GORNICTWO = "TECH_GORN";
    public static final String KOD_LUCZNICTWO = "TECH_LUCZ";
    public static final String KOD_FORTYFIKACJE = "TECH_FORT";
    public static final String KOD_KOWALSTWO = "TECH_KOW";
    public static final String KOD_AKADEMIA = "TECH_AKAD";

    private record DefinicjaTechnologii(
            String kod,
            String nazwa,
            int kosztNauki,
            Set<String> wymaganeKody,
            String opisEfektu
    ) {
    }

    private final Map<String, DefinicjaTechnologii> definicje = new LinkedHashMap<>();

    public DrzewkoTechnologii() {
        zarejestruj(KOD_ROLNICTWO, "Rolnictwo", 15, Set.of(), "+2 Zywnosci z kazdej osady");
        zarejestruj(KOD_GORNICTWO, "Gornictwo", 18, Set.of(), "+2 Produkcji z kazdej osady");
        zarejestruj(KOD_LUCZNICTWO, "Lucznictwo", 20, Set.of(KOD_ROLNICTWO), "Odblokowuje rekrutacje Lucznika");
        zarejestruj(KOD_FORTYFIKACJE, "Fortyfikacje", 25, Set.of(KOD_GORNICTWO), "+2 do obrony wszystkich jednostek");
        zarejestruj(KOD_KOWALSTWO, "Kowalstwo", 28, Set.of(KOD_GORNICTWO), "+3 do ataku wszystkich jednostek");
        zarejestruj(KOD_AKADEMIA, "Akademia", 35, Set.of(KOD_ROLNICTWO, KOD_FORTYFIKACJE), "+3 Nauki z kazdej osady");
    }

    private void zarejestruj(String kod, String nazwa, int kosztNauki, Set<String> wymaganeKody, String opisEfektu) {
        definicje.put(kod, new DefinicjaTechnologii(kod, nazwa, kosztNauki, Set.copyOf(wymaganeKody), opisEfektu));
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

    public int getLiczbaTechnologii() {
        return definicje.size();
    }
}
