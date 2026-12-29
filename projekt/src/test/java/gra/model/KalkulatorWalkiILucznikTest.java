package gra.model;

import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public class KalkulatorWalkiILucznikTest {

    @Test
    public void kalkulatorUwzgledniaPremieWojownikaBonusTerenuIMinimumObrazen() {
        KalkulatorWalki kalkulator = new KalkulatorWalki();

        Jednostka wojownik = FabrykaJednostek.utworzJednostke(TypJednostki.WOJOWNIK, "W-1", null);
        Jednostka zwiadowca = FabrykaJednostek.utworzJednostke(TypJednostki.ZWIADOWCA, "Z-1", null);
        Jednostka osadnik = FabrykaJednostek.utworzJednostke(TypJednostki.OSADNIK, "O-1", null);

        // Wojownik (atak 40 + premia 8 = 48) vs Zwiadowca (obrona 8 + teren 0) = 40
        assertEquals(40, kalkulator.obliczObrazenia(wojownik, zwiadowca, TypTerenu.ROWNINA));

        // W gorach dochodzi +4 obrony terenu: 48 - (8 + 4) = 36
        assertEquals(36, kalkulator.obliczObrazenia(wojownik, zwiadowca, TypTerenu.GORY));

        // Slaby atak nie moze dac 0 ani ujemnych obrazen (minimum to 1)
        assertEquals(1, kalkulator.obliczObrazenia(osadnik, wojownik, TypTerenu.LAS));
    }

    @Test
    public void lucznikStrzelaNadWodaIAtakujeTylkoRazNaTure() {
        MapaHeksagonalna mapa = new MapaHeksagonalna();
        Heks start = new Heks(0, 0, TypTerenu.ROWNINA);
        Heks woda = new Heks(1, 0, TypTerenu.WODA);
        Heks cel = new Heks(2, 0, TypTerenu.ROWNINA);
        mapa.dodajHeks(start);
        mapa.dodajHeks(woda);
        mapa.dodajHeks(cel);

        Gracz gracz1 = new Gracz("Gracz 1", false);
        Gracz gracz2 = new Gracz("Gracz 2", false);

        Jednostka lucznik = FabrykaJednostek.utworzJednostke(TypJednostki.LUCZNIK, "L-1", start);
        Jednostka zwiadowca = FabrykaJednostek.utworzJednostke(TypJednostki.ZWIADOWCA, "Z-1", cel);
        gracz1.dodajJednostke(lucznik);
        gracz2.dodajJednostke(zwiadowca);

        SilnikGry silnik = new SilnikGry(mapa, List.of(gracz1, gracz2));

        // Pierwszy strzal nad woda (odleglosc 2): atak 36 - obrona 8 = 28 obrazen (80 -> 52 HP)
        silnik.wykonajRuchLubAtak("L-1", 2, 0);
        assertEquals(52, zwiadowca.getPunktyZycia());
        assertEquals(start, lucznik.getPozycja());

        // Drugi strzal w tej samej turze musi zostac zablokowany
        try {
            silnik.wykonajRuchLubAtak("L-1", 2, 0);
            fail("Oczekiwano NiedozwolonyRuchException przy drugim ataku w tej samej turze.");
        } catch (NiedozwolonyRuchException oczekiwany) {
            assertEquals(52, zwiadowca.getPunktyZycia());
        }
    }

    @Test
    public void lucznikPoPokonaniuWrogaZostajeNaSwoimHeksie() {
        MapaHeksagonalna mapa = new MapaHeksagonalna();
        Heks start = new Heks(0, 0, TypTerenu.ROWNINA);
        Heks srodek = new Heks(1, 0, TypTerenu.ROWNINA);
        Heks cel = new Heks(2, 0, TypTerenu.ROWNINA);
        mapa.dodajHeks(start);
        mapa.dodajHeks(srodek);
        mapa.dodajHeks(cel);

        Gracz gracz1 = new Gracz("Gracz 1", false);
        Gracz gracz2 = new Gracz("Gracz 2", false);

        Jednostka lucznik = FabrykaJednostek.utworzJednostke(TypJednostki.LUCZNIK, "L-1", start);
        Jednostka zwiadowca = FabrykaJednostek.utworzJednostke(TypJednostki.ZWIADOWCA, "Z-1", cel);
        zwiadowca.otrzymajObrazenia(75); // Zostawiamy mu 5 HP, zeby jeden strzal go pokonal
        gracz1.dodajJednostke(lucznik);
        gracz2.dodajJednostke(zwiadowca);

        SilnikGry silnik = new SilnikGry(mapa, List.of(gracz1, gracz2));
        silnik.wykonajRuchLubAtak("L-1", 2, 0);

        assertFalse(zwiadowca.czyZyje());
        assertNull(cel.getJednostka());
        assertEquals(start, lucznik.getPozycja());
        assertEquals(lucznik, start.getJednostka());
    }
}