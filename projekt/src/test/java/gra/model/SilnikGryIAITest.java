package gra.model;

import org.junit.Test;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;

public class SilnikGryIAITest {

    @Test
    public void ruchJednostkiOdkrywaOkoliceIPowiadamiaObserwatora() {
        MapaHeksagonalna mapa = new MapaHeksagonalna();
        Heks h0 = new Heks(0, 0, TypTerenu.ROWNINA);
        Heks h1 = new Heks(1, 0, TypTerenu.ROWNINA);
        Heks h2 = new Heks(2, 0, TypTerenu.LAS);
        Heks h3 = new Heks(3, 0, TypTerenu.GORY);
        mapa.dodajHeks(h0);
        mapa.dodajHeks(h1);
        mapa.dodajHeks(h2);
        mapa.dodajHeks(h3);

        Gracz gracz1 = new Gracz("Imperium", false);
        Gracz gracz2 = new Gracz("Klan", true);

        // Zwiadowca ma zasieg widzenia = 2, wiec po wejsciu na (1,0) powinien odkryc az do (3,0)
        Jednostka zwiadowca = FabrykaJednostek.utworzJednostke(TypJednostki.ZWIADOWCA, "ZW-1", h0);
        gracz1.dodajJednostke(zwiadowca);

        SilnikGry silnik = new SilnikGry(mapa, List.of(gracz1, gracz2));
        AtomicInteger liczbaPowiadomien = new AtomicInteger(0);
        silnik.zarejestrujObserwatora(liczbaPowiadomien::incrementAndGet);

        silnik.wykonajRuchLubAtak("ZW-1", 1, 0);

        assertEquals(h1, zwiadowca.getPozycja());
        assertNull(h0.getJednostka());
        assertTrue(h1.isOdkryty());
        assertTrue(h2.isOdkryty());
        assertTrue(h3.isOdkryty());
        assertEquals(1, liczbaPowiadomien.get());
    }

    @Test
    public void walkaWreczPoPokonaniuWrogaPrzesuwaAtakujacegoNaJegoPole() {
        MapaHeksagonalna mapa = new MapaHeksagonalna();
        Heks start = new Heks(0, 0, TypTerenu.ROWNINA);
        Heks cel = new Heks(1, 0, TypTerenu.ROWNINA);
        mapa.dodajHeks(start);
        mapa.dodajHeks(cel);

        Gracz gracz1 = new Gracz("Gracz 1", false);
        Gracz gracz2 = new Gracz("Gracz 2", false);

        Jednostka wojownik = FabrykaJednostek.utworzJednostke(TypJednostki.WOJOWNIK, "W-1", start);
        Jednostka zwiadowca = FabrykaJednostek.utworzJednostke(TypJednostki.ZWIADOWCA, "Z-1", cel);
        zwiadowca.otrzymajObrazenia(70); // Zostaje 10 HP, Wojownik zada 14
        gracz1.dodajJednostke(wojownik);
        gracz2.dodajJednostke(zwiadowca);

        SilnikGry silnik = new SilnikGry(mapa, List.of(gracz1, gracz2));
        silnik.wykonajRuchLubAtak("W-1", 1, 0);

        assertFalse(zwiadowca.czyZyje());
        assertNull(start.getJednostka());
        assertEquals(cel, wojownik.getPozycja());
        assertEquals(wojownik, cel.getJednostka());
    }

    @Test
    public void zakonczenieTuryNaliczaZasobyOdnawiaRuchIZmieniaRunde() {
        MapaHeksagonalna mapa = new MapaHeksagonalna();
        Heks h0 = new Heks(0, 0, TypTerenu.ROWNINA);
        Heks h1 = new Heks(1, 0, TypTerenu.ROWNINA);
        mapa.dodajHeks(h0);
        mapa.dodajHeks(h1);

        Gracz gracz1 = new Gracz("Gracz 1", false);
        Gracz gracz2 = new Gracz("Gracz 2", false);
        gracz1.dodajOsade(new Osada("Stolica", h0));

        Jednostka wojownik = FabrykaJednostek.utworzJednostke(TypJednostki.WOJOWNIK, "W-1", h0);
        gracz1.dodajJednostke(wojownik);

        SilnikGry silnik = new SilnikGry(mapa, List.of(gracz1, gracz2));
        silnik.wykonajRuchLubAtak("W-1", 1, 0);
        assertEquals(2, wojownik.getPozostalyRuch());

        // Koniec tury gracza 1 -> tura przechodzi na gracza 2, nadal runda 1
        boolean czyNowaRunda = silnik.zakonczTure();
        assertFalse(czyNowaRunda);
        assertEquals(1, silnik.getNumerTury());
        assertEquals(gracz2, silnik.getAktywnyGracz());
        assertEquals(3, wojownik.getPozostalyRuch()); // Ruch zostal odnowiony
        assertEquals(Integer.valueOf(4), gracz1.getZasoby().get(TypZasobu.ZYWNOSC));
        assertEquals(Integer.valueOf(5), gracz1.getZasoby().get(TypZasobu.PRODUKCJA));

        // Koniec tury gracza 2 -> wracamy do gracza 1, zaczyna sie runda 2
        boolean czyNowaRunda2 = silnik.zakonczTure();
        assertTrue(czyNowaRunda2);
        assertEquals(2, silnik.getNumerTury());
        assertEquals(gracz1, silnik.getAktywnyGracz());
    }

    @Test
    public void watekTuryAIAtakujeWrogaIZwracaTureGraczowi() throws InterruptedException {
        MapaHeksagonalna mapa = new MapaHeksagonalna();
        Heks h0 = new Heks(0, 0, TypTerenu.ROWNINA);
        Heks h1 = new Heks(1, 0, TypTerenu.ROWNINA);
        mapa.dodajHeks(h0);
        mapa.dodajHeks(h1);

        Gracz graczLudzki = new Gracz("Gracz", false);
        Gracz graczAI = new Gracz("Komputer", true);

        Jednostka zwiadowcaGracza = FabrykaJednostek.utworzJednostke(TypJednostki.ZWIADOWCA, "Z-1", h0);
        Jednostka wojownikAI = FabrykaJednostek.utworzJednostke(TypJednostki.WOJOWNIK, "AI-1", h1);
        graczLudzki.dodajJednostke(zwiadowcaGracza);
        graczAI.dodajJednostke(wojownikAI);

        SilnikGry silnik = new SilnikGry(mapa, List.of(graczLudzki, graczAI));
        silnik.zakonczTure(); // Przekazujemy ture do AI
        assertEquals(graczAI, silnik.getAktywnyGracz());

        CountDownLatch turaZakonczona = new CountDownLatch(1);
        silnik.zarejestrujObserwatora(() -> {
            if (silnik.getAktywnyGracz() == graczLudzki) {
                turaZakonczona.countDown();
            }
        });

        WatekTuryAI watekAI = new WatekTuryAI(silnik, new ProstaStrategiaAI());
        watekAI.uruchomTureAsynchronicznie();

        assertTrue("AI powinno zakonczyc ture w ciagu 2 sekund.", turaZakonczona.await(2, TimeUnit.SECONDS));
        assertEquals(graczLudzki, silnik.getAktywnyGracz());
        assertEquals(2, silnik.getNumerTury());
        assertEquals(40, zwiadowcaGracza.getPunktyZycia()); // 80 HP - 40 obrazen od Wojownika AI
    }

    @Test(expected = NiedozwolonyRuchException.class)
    public void atakWreczZOdleglosciDwaBlokada() {
        MapaHeksagonalna mapa = new MapaHeksagonalna();
        Heks start = new Heks(0, 0, TypTerenu.ROWNINA);
        Heks srodek = new Heks(1, 0, TypTerenu.ROWNINA);
        Heks cel = new Heks(2, 0, TypTerenu.ROWNINA);

        mapa.dodajHeks(start);
        mapa.dodajHeks(srodek);
        mapa.dodajHeks(cel);

        Gracz gracz1 = new Gracz("Gracz 1", false);
        Gracz gracz2 = new Gracz("Gracz 2", false);

        gracz1.dodajJednostke(FabrykaJednostek.utworzJednostke(TypJednostki.WOJOWNIK, "W-1", start));
        gracz2.dodajJednostke(FabrykaJednostek.utworzJednostke(TypJednostki.ZWIADOWCA, "Z-1", cel));

        SilnikGry silnik = new  SilnikGry(mapa, List.of(gracz1, gracz2));
        silnik.wykonajRuchLubAtak("W-1", 2, 0);
    }

    @Test
    public void atakWreczWMniejNizKosztTerenuDozwolonyIZerujeRuchPoWejsciu() {
        MapaHeksagonalna mapa = new MapaHeksagonalna();
        Heks h0 = new Heks(0, 0, TypTerenu.ROWNINA);
        Heks h1 = new Heks(1, 0, TypTerenu.ROWNINA);
        Heks h2 = new Heks(2, 0, TypTerenu.ROWNINA);
        Heks las = new Heks(3, 0, TypTerenu.LAS); // koszt 2
        mapa.dodajHeks(h0);
        mapa.dodajHeks(h1);
        mapa.dodajHeks(h2);
        mapa.dodajHeks(las);

        Gracz gracz1 = new Gracz("Gracz 1", false);
        Gracz gracz2 = new Gracz("Gracz 2", false);

        Jednostka wojownik = FabrykaJednostek.utworzJednostke(TypJednostki.WOJOWNIK, "W-1", h0);
        Jednostka wrog = FabrykaJednostek.utworzJednostke(TypJednostki.ZWIADOWCA, "Z-1", las);
        wrog.otrzymajObrazenia(70); // 10 HP, zginie od jednego ataku
        gracz1.dodajJednostke(wojownik);
        gracz2.dodajJednostke(wrog);

        SilnikGry silnik = new SilnikGry(mapa, List.of(gracz1, gracz2));
        silnik.wykonajRuchLubAtak("W-1", 2, 0); // zuzywa 2 z 3 ruchu -> zostaje 1/3
        assertEquals(1, wojownik.getPozostalyRuch());

        // Mimo ze las kosztuje 2, majac 1/3 ruchu mozna zaatakowac sasiada i wejsc na jego pole
        silnik.wykonajRuchLubAtak("W-1", 3, 0);
        assertFalse(wrog.czyZyje());
        assertEquals(las, wojownik.getPozycja());
        assertEquals(0, wojownik.getPozostalyRuch());
    }
}
