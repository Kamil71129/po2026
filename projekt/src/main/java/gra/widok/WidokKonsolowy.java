package gra.widok;

import gra.model.DrzewkoTechnologii;
import gra.model.Gracz;
import gra.model.Heks;
import gra.model.Jednostka;
import gra.model.Lucznik;
import gra.model.MapaHeksagonalna;
import gra.model.Osada;
import gra.model.Osadnik;
import gra.model.SilnikGry;
import gra.model.Technologia;
import gra.model.TypTerenu;
import gra.model.TypZasobu;
import gra.model.Wojownik;
import gra.model.Zwiadowca;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class WidokKonsolowy implements WidokGry {
    private static final String RESET = "\u001B[0m";
    private static final String SZARY = "\u001B[90m";
    private static final String ZOLTY = "\u001B[33m";
    private static final String ZIELONY = "\u001B[32m";
    private static final String BIALY = "\u001B[37m";
    private static final String NIEBIESKI = "\u001B[94m";
    private static final String CYJAN_POGRUBIONY = "\u001B[1;96m";
    private static final String CZERWONY_POGRUBIONY = "\u001B[1;91m";
    private static final String ZOLTY_POGRUBIONY = "\u001B[1;93m";
    private static final String ZIELONY_POGRUBIONY = "\u001B[1;92m";
    private static final String CYJAN = "\u001B[96m";
    private static final String CZERWONY = "\u001B[91m";

    private SilnikGry silnikGry;
    private final PrintStream wyjscie;
    private final boolean uzyjKolorow;
    private int liczbaAktualizacji;

    public WidokKonsolowy(SilnikGry silnikGry) {
        this(silnikGry, System.out, true);
    }

    public WidokKonsolowy(SilnikGry silnikGry, PrintStream wyjscie) {
        this(silnikGry, wyjscie, false);
    }

    public WidokKonsolowy(SilnikGry silnikGry, PrintStream wyjscie, boolean uzyjKolorow) {
        if (silnikGry == null) {
            throw new IllegalArgumentException("Silnik gry nie moze byc pusty.");
        }
        this.silnikGry = silnikGry;
        this.wyjscie = wyjscie == null ? System.out : wyjscie;
        this.uzyjKolorow = uzyjKolorow;
    }

    public SilnikGry getSilnikGry() {
        return silnikGry;
    }

    public int getLiczbaAktualizacji() {
        return liczbaAktualizacji;
    }

    @Override
    public void ustawSilnikGry(SilnikGry silnikGry) {
        if (silnikGry == null) {
            throw new IllegalArgumentException("Silnik gry nie moze byc pusty.");
        }
        this.silnikGry = silnikGry;
    }

    @Override
    public void aktualizuj() {
        liczbaAktualizacji++;
    }

    @Override
    public void wyswietlStanGry() {
        synchronized (silnikGry) {
            Gracz aktywny = silnikGry.getAktywnyGracz();
            wyjscie.println();
            wyjscie.println(koloruj("=========================================================================", ZOLTY_POGRUBIONY));
            wyjscie.println(koloruj(String.format(" TURA %d | Gracz: %s%s",
                    silnikGry.getNumerTury(),
                    aktywny.getNazwa(),
                    aktywny.isSterowanyPrzezAI() ? " [AI]" : ""), ZOLTY_POGRUBIONY));
            wyjscie.println(koloruj("=========================================================================", ZOLTY_POGRUBIONY));

            if (silnikGry.czyGraZakonczona()) {
                wyjscie.println(koloruj("*** KONIEC GRY! Zwyciezca: " + silnikGry.getZwyciezca().getNazwa()
                        + " (" + silnikGry.getPowodZwyciestwa() + ") ***", ZIELONY_POGRUBIONY));
                wyjscie.println(koloruj("=========================================================================", ZOLTY_POGRUBIONY));
            }

            wyswietlMape(aktywny);
            wyswietlOstatnieZdarzenia();
            wyswietlZasobyIBadania(aktywny);
            wyswietlOsady(aktywny);
            wyswietlJednostki(aktywny);
            wyswietlOdkrytychWrogow(aktywny);
            wyjscie.println(koloruj("-------------------------------------------------------------------------", SZARY));
        }
    }

    @Override
    public void wyswietlKomunikat(String komunikat) {
        wyjscie.println(koloruj("[INFO] " + komunikat, CYJAN));
    }

    @Override
    public void wyswietlBlad(String komunikatBledu) {
        wyjscie.println(koloruj("[BLAD] " + komunikatBledu, CZERWONY));
    }

    @Override
    public void wyswietlDrzewkoTechnologii() {
        synchronized (silnikGry) {
            Gracz aktywny = silnikGry.getAktywnyGracz();
            DrzewkoTechnologii drzewko = silnikGry.getDrzewkoTechnologii();
            wyjscie.println();
            wyjscie.println(koloruj("--- DRZEWKO TECHNOLOGII ---", ZOLTY_POGRUBIONY));
            for (Technologia tech : drzewko.pobierzWszystkieTechnologie()) {
                String status;
                String kolorStatusu;
                if (aktywny.czyZbadanoTechnologie(tech.getKod())) {
                    status = "[ZBADANA]";
                    kolorStatusu = ZIELONY_POGRUBIONY;
                } else if (aktywny.getAktywneBadanie() != null
                        && aktywny.getAktywneBadanie().getKod().equals(tech.getKod())) {
                    status = String.format("[W TRAKCIE %d/%d]",
                            aktywny.getAktywneBadanie().getAktualnyPostep(),
                            tech.getKosztNauki());
                    kolorStatusu = CYJAN_POGRUBIONY;
                } else if (tech.czySpelniaWymagania(aktywny.getZbadaneTechnologie())) {
                    status = "[DOSTEPNA]";
                    kolorStatusu = ZOLTY;
                } else {
                    status = "[ZABLOKOWANA, wymaga: " + String.join(", ", tech.getWymaganeKody()) + "]";
                    kolorStatusu = SZARY;
                }

                wyjscie.printf("  %-10s | %-13s | Koszt: %2d | %s | %s%n",
                        tech.getKod(),
                        tech.getNazwa(),
                        tech.getKosztNauki(),
                        koloruj(String.format("%-28s", status), kolorStatusu),
                        drzewko.pobierzOpisEfektu(tech.getKod()));
            }
        }
    }

    @Override
    public void wyswietlPomoc() {
        wyjscie.println();
        wyjscie.println(koloruj("--- DOSTEPNE KOMENDY TEKSTOWE ---", ZOLTY_POGRUBIONY));
        wyjscie.println("  mapa / stan                         - wyswietla aktualny stan gry i mape");
        wyjscie.println("  ruch <ID> <q> <r>                   - przemieszcza jednostke lub atakuje wroga na (q, r)");
        wyjscie.println("  zaloz <ID_osadnika> <nazwa_osady>   - zaklada nowa osade na polu osadnika");
        wyjscie.println("  rozbuduj <nazwa_osady>              - zwieksza poziom osady");
        wyjscie.println("  buduj <nazwa_osady> <budynek>       - buduje budynek w osadzie (12 Prod, 8 Zlota)");
        wyjscie.println("  rekrutuj <nazwa_osady> <TYP>        - rekrutuje: ZWIADOWCA, WOJOWNIK, OSADNIK, LUCZNIK");
        wyjscie.println("  tech                                - wyswietla drzewko technologii");
        wyjscie.println("  badaj <KOD_TECH>                    - ustawia aktywne badanie (np. badaj TECH_AGR)");
        wyjscie.println("  koniec                              - konczy ture (uruchamia AI i nalicza przychod)");
        wyjscie.println("  zapisz / wczytaj                    - zapisuje lub wczytuje stan gry (JSON)");
        wyjscie.println("  wyjscie                             - konczy program");
        wyjscie.println("  ulecz <ID>                          - leczy ranna jednostke (10 Zywn -> +30 HP)");
    }

    private void wyswietlMape(Gracz perspektywaGracza) {
        MapaHeksagonalna mapa = silnikGry.getMapa();
        if (mapa.getHeksy().isEmpty()) {
            wyjscie.println("(Mapa jest pusta)");
            return;
        }

        Map<Integer, List<Heks>> wiersze = new TreeMap<>();
        int minKolumna = Integer.MAX_VALUE;

        for (Heks heks : mapa.getHeksy().values()) {
            wiersze.computeIfAbsent(heks.getWspolrzednaR(), k -> new ArrayList<>()).add(heks);
            int kolumna = 2 * heks.getWspolrzednaQ() + heks.getWspolrzednaR();
            if (kolumna < minKolumna) {
                minKolumna = kolumna;
            }
        }

        wyjscie.println("MAPA HEKSAGONALNA:");
        wyjscie.println("  Teren: " + koloruj("R=Rownina", ZOLTY) + "  " + koloruj("L=Las", ZIELONY)
                + "  " + koloruj("G=Gory", BIALY) + "  " + koloruj("~=Woda", NIEBIESKI)
                + "  " + koloruj("?=Mgla", SZARY));
        wyjscie.println("  Obiekty: " + koloruj("*=Twoja osada, W/Z/L/O=Twoje jednostki", CYJAN_POGRUBIONY)
                + "  |  " + koloruj("#=Wroga osada, w/z/l/o=Wrog", CZERWONY_POGRUBIONY));

        for (Map.Entry<Integer, List<Heks>> wpis : wiersze.entrySet()) {
            List<Heks> heksyWWierszu = wpis.getValue();
            heksyWWierszu.sort(Comparator.comparingInt(Heks::getWspolrzednaQ));

            StringBuilder linia = new StringBuilder();
            int biezacaKolumna = minKolumna;
            for (Heks heks : heksyWWierszu) {
                int kolumna = 2 * heks.getWspolrzednaQ() + heks.getWspolrzednaR();
                int odstep = Math.max(0, kolumna - biezacaKolumna);
                linia.append(" ".repeat(odstep * 6));
                linia.append(formatujHeks(heks, perspektywaGracza));
                biezacaKolumna = kolumna + 2;
            }
            wyjscie.println(linia);
        }
    }

    private String formatujHeks(Heks heks, Gracz perspektywaGracza) {
        String wspolrzedne = String.format("%2d,%-2d", heks.getWspolrzednaQ(), heks.getWspolrzednaR());
        if (!heks.isOdkryty()) {
            return koloruj("[" + wspolrzedne + "  ? ] ", SZARY);
        }

        char znakTerenu = znakTerenu(heks.getTeren());
        char znakOsady = znakOsadyNaHeksie(heks, perspektywaGracza);
        char znakJednostki = znakJednostkiNaHeksie(heks, perspektywaGracza);

        String sTeren = koloruj(String.valueOf(znakTerenu), kolorTerenu(heks.getTeren()));
        String sOsada = znakOsady == '*'
                ? koloruj("*", CYJAN_POGRUBIONY)
                : (znakOsady == '#' ? koloruj("#", CZERWONY_POGRUBIONY) : " ");
        String sJednostka;
        if (znakJednostki == ' ') {
            sJednostka = " ";
        } else if (Character.isUpperCase(znakJednostki)) {
            sJednostka = koloruj(String.valueOf(znakJednostki), CYJAN_POGRUBIONY);
        } else {
            sJednostka = koloruj(String.valueOf(znakJednostki), CZERWONY_POGRUBIONY);
        }

        return koloruj("[", SZARY) + wspolrzedne + " " + sTeren + sOsada + sJednostka + koloruj("] ", SZARY);
    }

    private char znakTerenu(TypTerenu teren) {
        return switch (teren) {
            case ROWNINA -> 'R';
            case LAS -> 'L';
            case GORY -> 'G';
            case WODA -> '~';
        };
    }

    private String kolorTerenu(TypTerenu teren) {
        return switch (teren) {
            case ROWNINA -> ZOLTY;
            case LAS -> ZIELONY;
            case GORY -> BIALY;
            case WODA -> NIEBIESKI;
        };
    }

    private char znakOsadyNaHeksie(Heks heks, Gracz perspektywaGracza) {
        for (Gracz gracz : silnikGry.getGracze()) {
            for (Osada osada : gracz.getOsady()) {
                if (osada.getPolozenie().equals(heks)) {
                    return gracz == perspektywaGracza ? '*' : '#';
                }
            }
        }
        return ' ';
    }

    private char znakJednostkiNaHeksie(Heks heks, Gracz perspektywaGracza) {
        Jednostka jednostka = heks.getJednostka();
        if (jednostka == null || !jednostka.czyZyje()) {
            return ' ';
        }
        char symbol;
        if (jednostka instanceof Wojownik) {
            symbol = 'W';
        } else if (jednostka instanceof Zwiadowca) {
            symbol = 'Z';
        } else if (jednostka instanceof Lucznik) {
            symbol = 'L';
        } else if (jednostka instanceof Osadnik) {
            symbol = 'O';
        } else {
            symbol = 'J';
        }
        boolean moja = perspektywaGracza.getJednostki().contains(jednostka);
        return moja ? symbol : Character.toLowerCase(symbol);
    }

    private void wyswietlOstatnieZdarzenia() {
        List<String> zdarzenia = silnikGry.pobierzIOczyscZdarzenia();
        if (zdarzenia.isEmpty()) {
            return;
        }
        wyjscie.println();
        wyjscie.println(koloruj("Dziennik zdarzen:", ZOLTY_POGRUBIONY));
        for (String zdarzenie : zdarzenia) {
            boolean walkaLubPrzejecie = zdarzenie.contains("zaatakowal")
                    || zdarzenie.contains("pokonal")
                    || zdarzenie.contains("Przejeto");
            String kolor = walkaLubPrzejecie ? CZERWONY_POGRUBIONY : CYJAN;
            wyjscie.println("  * " + koloruj(zdarzenie, kolor));
        }
    }

    private void wyswietlZasobyIBadania(Gracz gracz) {
        Map<TypZasobu, Integer> zasoby = gracz.getZasoby();
        wyjscie.printf("%nZasoby: Zywnosc=%d | Produkcja=%d | Nauka=%d | Zloto=%d%n",
                zasoby.getOrDefault(TypZasobu.ZYWNOSC, 0),
                zasoby.getOrDefault(TypZasobu.PRODUKCJA, 0),
                zasoby.getOrDefault(TypZasobu.NAUKA, 0),
                zasoby.getOrDefault(TypZasobu.ZLOTO, 0));

        Technologia aktywne = gracz.getAktywneBadanie();
        String badanieTekst = aktywne == null
                ? koloruj("brak (wybierz [3] Badania)", SZARY)
                : koloruj(String.format("%s (%d/%d)", aktywne.getNazwa(), aktywne.getAktualnyPostep(), aktywne.getKosztNauki()), CYJAN_POGRUBIONY);

        String zbadane = gracz.getZbadaneTechnologie().isEmpty()
                ? "brak"
                : gracz.getZbadaneTechnologie().stream()
                .map(Technologia::getNazwa)
                .sorted()
                .collect(Collectors.joining(", "));

        wyjscie.println("Badanie: " + badanieTekst + " | Zbadane: " + zbadane);
    }

    private void wyswietlOsady(Gracz gracz) {
        wyjscie.println(koloruj("Twoje osady:", CYJAN_POGRUBIONY));
        if (gracz.getOsady().isEmpty()) {
            wyjscie.println("  (brak)");
            return;
        }
        for (Osada osada : gracz.getOsady()) {
            Heks polozenie = osada.getPolozenie();
            Map<TypZasobu, Integer> koszt = osada.obliczKosztRozbudowy();
            String budynki = osada.getBudynki().isEmpty() ? "brak" : String.join(", ", osada.getBudynki());
            wyjscie.printf("  - %s (%d,%d) | Poz: %d | Budynki: [%s] | Rozbudowa: %d Zywn, %d Prod%n",
                    osada.getNazwa(),
                    polozenie.getWspolrzednaQ(),
                    polozenie.getWspolrzednaR(),
                    osada.getPoziom(),
                    budynki,
                    koszt.getOrDefault(TypZasobu.ZYWNOSC, 0),
                    koszt.getOrDefault(TypZasobu.PRODUKCJA, 0));
        }
    }

    private void wyswietlJednostki(Gracz gracz) {
        wyjscie.println(koloruj("Twoje jednostki:", CYJAN_POGRUBIONY));
        if (gracz.getJednostki().isEmpty()) {
            wyjscie.println("  (brak)");
            return;
        }
        for (Jednostka jednostka : gracz.getJednostki()) {
            Heks polozenie = jednostka.getPozycja();
            String pozycja = polozenie == null ? "brak" : "(" + polozenie.getWspolrzednaQ() + "," + polozenie.getWspolrzednaR() + ")";
            wyjscie.printf("  - %-6s %-9s %-7s | HP: %3d/%-3d | Atak: %2d | Obr: %2d | Ruch: %d/%d%n",
                    jednostka.getIdentyfikator(),
                    jednostka.getNazwa(),
                    pozycja,
                    jednostka.getPunktyZycia(),
                    jednostka.getMaksymalnePunktyZycia(),
                    jednostka.getAtak(),
                    jednostka.getObrona(),
                    jednostka.getPozostalyRuch(),
                    jednostka.getZasiegRuchu());
        }
    }

    private void wyswietlOdkrytychWrogow(Gracz gracz) {
        List<String> linie = new ArrayList<>();
        for (Gracz inny : silnikGry.getGracze()) {
            if (inny == gracz) {
                continue;
            }
            for (Osada osada : inny.getOsady()) {
                Heks polozenie = osada.getPolozenie();
                if (polozenie.isOdkryty()) {
                    linie.add(String.format("  - Osada wroga: %s na (%d,%d) [Poz %d]",
                            osada.getNazwa(), polozenie.getWspolrzednaQ(), polozenie.getWspolrzednaR(), osada.getPoziom()));
                }
            }
            for (Jednostka jednostka : inny.getJednostki()) {
                Heks polozenie = jednostka.getPozycja();
                if (jednostka.czyZyje() && polozenie != null && polozenie.isOdkryty()) {
                    linie.add(String.format("  - %s (%s) na (%d,%d) | HP: %d",
                            jednostka.getIdentyfikator(), jednostka.getNazwa(),
                            polozenie.getWspolrzednaQ(), polozenie.getWspolrzednaR(), jednostka.getPunktyZycia()));
                }
            }
        }
        if (!linie.isEmpty()) {
            wyjscie.println(koloruj("Widoczny wrog:", CZERWONY_POGRUBIONY));
            for (String liniaWroga : linie) {
                wyjscie.println(liniaWroga);
            }
        }
    }

    private String koloruj(String tekst, String kodKoloru) {
        if (!uzyjKolorow) {
            return tekst;
        }
        return kodKoloru + tekst + RESET;
    }
}
