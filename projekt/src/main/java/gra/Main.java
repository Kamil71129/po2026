package gra;

import gra.model.FabrykaJednostek;
import gra.model.Gracz;
import gra.model.Heks;
import gra.model.Jednostka;
import gra.model.MapaHeksagonalna;
import gra.model.Osada;
import gra.model.ProstaStrategiaAI;
import gra.model.SilnikGry;
import gra.model.TypJednostki;
import gra.model.TypTerenu;
import gra.model.TypZasobu;
import gra.model.WatekTuryAI;
import gra.persystencja.RepozytoriumStanuGry;
import gra.persystencja.StanGryZapisJson;
import gra.widok.KontrolerGry;
import gra.widok.MenuKonsolowe;
import gra.widok.WidokGry;
import gra.widok.WidokKonsolowy;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Scanner;
import java.util.Set;

public class Main {
    private static final Path DOMYSLNY_PLIK_ZAPISU = Path.of("zapis_gry.json");

    public static void main(String[] args) {
        SilnikGry silnik = utworzGreStartowa();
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
        MapaHeksagonalna mapa = utworzZroznicowanaMape(3);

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

    private static MapaHeksagonalna utworzZroznicowanaMape(int promien) {
        MapaHeksagonalna mapa = new MapaHeksagonalna();
        Random losowy = new Random(2026L);
        Set<String> polaStartowe = Set.of("-2,0", "-1,0", "-2,1", "2,0", "1,0", "0,0");

        for (int q = -promien; q <= promien; q++) {
            int minR = Math.max(-promien, -q - promien);
            int maxR = Math.min(promien, -q + promien);
            for (int r = minR; r <= maxR; r++) {
                TypTerenu teren;
                String klucz = Heks.utworzKlucz(q, r);
                if (polaStartowe.contains(klucz)) {
                    teren = TypTerenu.ROWNINA;
                } else {
                    int los = losowy.nextInt(100);
                    if (los < 45) {
                        teren = TypTerenu.ROWNINA;
                    } else if (los < 75) {
                        teren = TypTerenu.LAS;
                    } else if (los < 90) {
                        teren = TypTerenu.GORY;
                    } else {
                        teren = TypTerenu.WODA;
                    }
                }
                mapa.dodajHeks(new Heks(q, r, teren));
            }
        }
        return mapa;
    }
}
