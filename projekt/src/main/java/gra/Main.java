package gra;

import gra.model.*;
import gra.persystencja.RepozytoriumStanuGry;
import gra.persystencja.StanGryZapisJson;
import gra.persystencja.BladPersystencjiException;
import gra.widok.KontrolerGry;
import gra.widok.MenuKonsolowe;
import gra.widok.WidokGry;
import gra.widok.WidokKonsolowy;
import gra.persystencja.KonfiguracjaTechnologiiJson;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.nio.file.Files;
import java.util.HashSet;

public class Main {
    private static final Path DOMYSLNY_PLIK_ZAPISU = Path.of("zapis_gry.json");
    private static final Path ZEWNETRZNY_PLIK_TECHNOLOGII = Path.of("technologie.json");
    private static final long DOMYSLNE_ZIARNO_MAPY = 2026L;


    public static void main(String[] args) {
        DrzewkoTechnologii drzewkoTechnologii = wczytajKonfiguracjeTechnologii();
        RepozytoriumStanuGry repozytorium = new StanGryZapisJson(DOMYSLNY_PLIK_ZAPISU, drzewkoTechnologii);

        try (Scanner scanner = new Scanner(System.in)) {
            SilnikGry silnik = wybierzLubWczytajGre(repozytorium, scanner, drzewkoTechnologii);
            WidokGry widok = new WidokKonsolowy(silnik);
            WatekTuryAI watekAI = new WatekTuryAI(silnik, new ProstaStrategiaAI());
            KontrolerGry kontroler = new KontrolerGry(silnik, widok, repozytorium, watekAI);

            MenuKonsolowe menu = new MenuKonsolowe(kontroler, scanner, System.out);
            menu.uruchom();

        }
    }

    private static DrzewkoTechnologii wczytajKonfiguracjeTechnologii() {
        try {
            return new KonfiguracjaTechnologiiJson().wczytajZPlikuLubDomyslne(ZEWNETRZNY_PLIK_TECHNOLOGII);
        } catch (BladPersystencjiException blad) {
            System.out.println("[BLAD] Nie udalo sie wczytac konfiguracji technologii: " + blad.getMessage());
            System.out.println("Uzywam domyslnego drzewka technologii...");
            return new DrzewkoTechnologii();
        }
    }

    private static SilnikGry wybierzLubWczytajGre(
            RepozytoriumStanuGry repozytorium,
            Scanner scanner,
            DrzewkoTechnologii drzewkoTechnologii
            ) {
        if (!Files.exists(DOMYSLNY_PLIK_ZAPISU)) {
            return utworzGreStartowa(System.currentTimeMillis(), drzewkoTechnologii);
        }

        System.out.println("Znaleziono zapisana gre (" + DOMYSLNY_PLIK_ZAPISU + "):");
        System.out.println("    [1] Nowa gra");
        System.out.println("    [2] Kontynuuj zapisana gre");

        while (true) {
            System.out.print("Wybor> ");
            if(!scanner.hasNextLine()) {
                return utworzGreStartowa(System.currentTimeMillis(), drzewkoTechnologii);
            }
            String wybor = scanner.nextLine().trim();
            if ("1".equals(wybor)) {
                return utworzGreStartowa(System.currentTimeMillis(), drzewkoTechnologii);
            }
            if ("2".equals(wybor)) {
                try {
                    SilnikGry wczytany = repozytorium.wczytaj();
                    System.out.println("Wczytano zapis gry.");
                    return wczytany;
                }
                catch (BladPersystencjiException blad) {
                    System.out.println("[Blad] Nie udalo sie wczytac zapisu: " + blad.getMessage());
                    System.out.println("Uruchamiam nowa gre...");
                    return utworzGreStartowa(System.currentTimeMillis(), drzewkoTechnologii);
                }
            }
            System.out.println("Wybierz 1 lub 2.");
        }
    }

    public static SilnikGry utworzGreStartowa() {
        return utworzGreStartowa(DOMYSLNE_ZIARNO_MAPY);
    }

    public static SilnikGry utworzGreStartowa(long ziarnoMapy) {
        return utworzGreStartowa(ziarnoMapy, new DrzewkoTechnologii());
    }

    public static SilnikGry utworzGreStartowa(long ziarnoMapy, DrzewkoTechnologii drzewkoTechnologii) {
        return utworzGreStartowa(ziarnoMapy, drzewkoTechnologii, 3);
    }

    public static SilnikGry utworzGreStartowa(long ziarnoMapy, DrzewkoTechnologii drzewkoTechnologii, int promienMapy) {
        int promien = Math.max(3, promienMapy);
        int dystansBazy = promien - 1;

        Set<String> polaStartowe = new HashSet<>();
        for (int q = -dystansBazy; q <= dystansBazy; q++) {
            polaStartowe.add(Heks.utworzKlucz(q, 0));
        }
        polaStartowe.add(Heks.utworzKlucz(-dystansBazy, 1));

        MapaHeksagonalna mapa = MapaHeksagonalna.utworzMapeLosowa(promien, ziarnoMapy, polaStartowe);

        Gracz graczLudzki = new Gracz("Imperium Polnocy", false);
        Gracz graczAI = new Gracz("Klan Wschodu", true);

        graczLudzki.dodajZasoby(Map.of(
                TypZasobu.PRODUKCJA, 15,
                TypZasobu.ZLOTO, 10,
                TypZasobu.ZYWNOSC, 12
        ));
        graczAI.dodajZasoby(Map.of(
                TypZasobu.PRODUKCJA, 10,
                TypZasobu.ZLOTO, 10,
                TypZasobu.ZYWNOSC, 12
        ));

        Heks bazaGracza = mapa.pobierzHeks(-dystansBazy, 0);
        Heks bazaAI = mapa.pobierzHeks(dystansBazy, 0);

        graczLudzki.dodajOsade(new Osada("Twierdza", bazaGracza));
        graczAI.dodajOsade(new Osada("Warownia", bazaAI));

        Jednostka wojownikGracza = FabrykaJednostek.utworzJednostke(TypJednostki.WOJOWNIK, "WOJ-1", bazaGracza);
        Jednostka zwiadowcaGracza = FabrykaJednostek.utworzJednostke(TypJednostki.ZWIADOWCA, "ZWI-2", mapa.pobierzHeks(-dystansBazy + 1, 0));
        Jednostka osadnikGracza = FabrykaJednostek.utworzJednostke(TypJednostki.OSADNIK, "OSA-3", mapa.pobierzHeks(-dystansBazy, 1));
        graczLudzki.dodajJednostke(wojownikGracza);
        graczLudzki.dodajJednostke(zwiadowcaGracza);
        graczLudzki.dodajJednostke(osadnikGracza);

        Jednostka wojownikAI = FabrykaJednostek.utworzJednostke(TypJednostki.WOJOWNIK, "WOJ-4", bazaAI);
        Jednostka zwiadowcaAI = FabrykaJednostek.utworzJednostke(TypJednostki.ZWIADOWCA, "ZWI-5", mapa.pobierzHeks(dystansBazy - 1, 0));
        graczAI.dodajJednostke(wojownikAI);
        graczAI.dodajJednostke(zwiadowcaAI);

        mapa.odkryjOkolice(bazaGracza, 2);
        mapa.odkryjOkolice(zwiadowcaGracza.getPozycja(), 2);

        return new SilnikGry(mapa, List.of(graczLudzki, graczAI), 1, 0, drzewkoTechnologii);
    }
}
