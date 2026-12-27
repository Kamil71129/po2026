package gra;

import gra.model.*;
import gra.persystencja.RepozytoriumStanuGry;
import gra.persystencja.StanGryZapisJson;
import gra.widok.KontrolerGry;
import gra.widok.MenuKonsolowe;
import gra.widok.WidokGry;
import gra.widok.WidokKonsolowy;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

public class Main {
    private static final Path DOMYSLNY_PLIK_ZAPISU = Path.of("zapis_gry.json");
    private static final long DOMYSLNE_ZIARNO_MAPY = 2026L;
    private static final Set<String> POLA_STARTOWE = Set.of("-2,0", "-1,0", "-2,1", "2,0", "1,0", "0,0");

    public static void main(String[] args) {
        SilnikGry silnik = utworzGreStartowa(System.currentTimeMillis());
        WidokGry widok = new WidokKonsolowy(silnik);
        RepozytoriumStanuGry repozytorium = new StanGryZapisJson(DOMYSLNY_PLIK_ZAPISU);
        WatekTuryAI watekAI = new WatekTuryAI(silnik, new ProstaStrategiaAI());
        KontrolerGry kontroler = new KontrolerGry(silnik, widok, repozytorium, watekAI);

        try (Scanner scanner = new Scanner(System.in)) {
            MenuKonsolowe menu = new MenuKonsolowe(kontroler, scanner, System.out);
            menu.uruchom();
        }
    }

    public static SilnikGry utworzGreStartowa() {
        return utworzGreStartowa(DOMYSLNE_ZIARNO_MAPY);
    }

    public static SilnikGry utworzGreStartowa(long ziarnoMapy) {
        MapaHeksagonalna mapa = MapaHeksagonalna.utworzMapeLosowa(3, ziarnoMapy, POLA_STARTOWE);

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

        Heks bazaGracza = mapa.pobierzHeks(-2, 0);
        Heks bazaAI = mapa.pobierzHeks(2, 0);

        graczLudzki.dodajOsade(new Osada("Twierdza", bazaGracza));
        graczAI.dodajOsade(new Osada("Warownia", bazaAI));

        Jednostka wojownikGracza = FabrykaJednostek.utworzJednostke(TypJednostki.WOJOWNIK, "WOJ-1", bazaGracza);
        Jednostka zwiadowcaGracza = FabrykaJednostek.utworzJednostke(TypJednostki.ZWIADOWCA, "ZWI-2", mapa.pobierzHeks(-1, 0));
        Jednostka osadnikGracza = FabrykaJednostek.utworzJednostke(TypJednostki.OSADNIK, "OSA-3", mapa.pobierzHeks(-2, 1));
        graczLudzki.dodajJednostke(wojownikGracza);
        graczLudzki.dodajJednostke(zwiadowcaGracza);
        graczLudzki.dodajJednostke(osadnikGracza);

        Jednostka wojownikAI = FabrykaJednostek.utworzJednostke(TypJednostki.WOJOWNIK, "WOJ-4", bazaAI);
        Jednostka zwiadowcaAI = FabrykaJednostek.utworzJednostke(TypJednostki.ZWIADOWCA, "ZWI-5", mapa.pobierzHeks(1, 0));
        graczAI.dodajJednostke(wojownikAI);
        graczAI.dodajJednostke(zwiadowcaAI);

        mapa.odkryjOkolice(bazaGracza, 2);
        mapa.odkryjOkolice(zwiadowcaGracza.getPozycja(), 2);

        return new SilnikGry(mapa, List.of(graczLudzki, graczAI));
    }

}
