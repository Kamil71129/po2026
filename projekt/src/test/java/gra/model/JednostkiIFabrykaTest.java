package gra.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class JednostkiIFabrykaTest {

    @Test
    public void tworzenieJednostekPrzezFabryke() {
        Heks heks1 = new Heks(0,0, TypTerenu.ROWNINA);
        Heks heks2 = new Heks(1,0, TypTerenu.ROWNINA);
        Heks heks3 = new Heks(-1,0, TypTerenu.ROWNINA);

        Jednostka zwiadowca = FabrykaJednostek.utworzJednostke(TypJednostki.ZWIADOWCA, "Z-1", heks1);
        Jednostka wojownik = FabrykaJednostek.utworzJednostke(TypJednostki.WOJOWNIK, "W-1", heks2);
        Jednostka osadnik = FabrykaJednostek.utworzJednostke(TypJednostki.OSADNIK, "OS-1", heks3);

        assertTrue(zwiadowca instanceof Zwiadowca);
        assertEquals("Z-1", zwiadowca.getIdentyfikator());
        assertEquals("Zwiadowca", zwiadowca.getNazwa());
        assertEquals(80, zwiadowca.getPunktyZycia());
        assertEquals(3, zwiadowca.getZasiegRuchu());
        assertEquals(2, ((Zwiadowca) zwiadowca).getZasiegWidzenia());

        assertTrue(wojownik instanceof Wojownik);
        assertEquals("W-1", wojownik.getIdentyfikator());
        assertEquals("Wojownik", wojownik.getNazwa());
        assertEquals(100, wojownik.getPunktyZycia());
        assertEquals(2, wojownik.getZasiegRuchu());
        assertEquals(4, ((Wojownik) wojownik).getPremiaAtaku());

        assertTrue((osadnik instanceof Osadnik));
        assertEquals("OS-1", osadnik.getIdentyfikator());
        assertEquals("Osadnik", osadnik.getNazwa());
        assertEquals(60, osadnik.getPunktyZycia());
        assertEquals(2, osadnik.getZasiegRuchu());
    }

//    @Test(expected = UnsupportedOperationException.class)
//    public void wyjatekDlaOsadnikaNaObecnymEtapie() {
//        Heks heks = new Heks(0,0, TypTerenu.ROWNINA);
//        FabrykaJednostek.utworzJednostke(TypJednostki.OSADNIK, "0-1", heks);
//    }

    @Test(expected = IllegalArgumentException.class)
    public void wyjatekDlaTypuJednostkiNull() {
        Heks heks = new  Heks(0,0, TypTerenu.ROWNINA);
        FabrykaJednostek.utworzJednostke(null, "X-1", heks);
    }

    @Test
    public void przesuwanieJednostekIKosztyTerenu() {
        MapaHeksagonalna mapa = MapaHeksagonalna.utworzMapeOkragla(2, TypTerenu.ROWNINA);
        Heks start = mapa.pobierzHeks(0, 0);
        Heks las = new Heks(1, 0, TypTerenu.LAS);
        Jednostka zwiadowca = FabrykaJednostek.utworzJednostke(TypJednostki.ZWIADOWCA, "Z-2", start);

        assertTrue(zwiadowca.czyWzasiegu(las));
        zwiadowca.przesunDo(las);

        assertNull(start.getJednostka());
        assertEquals(zwiadowca, las.getJednostka());
        assertEquals(las, zwiadowca.getPozycja());
        assertEquals(1, zwiadowca.getPozostalyRuch());
    }

    @Test(expected = NiedozwolonyRuchException.class)
    public void blokadaWejsciaNaWode() {
        Heks start = new Heks(0,0, TypTerenu.ROWNINA);
        Heks woda  =  new Heks(1,0, TypTerenu.WODA);
        Jednostka wojownik = FabrykaJednostek.utworzJednostke(TypJednostki.WOJOWNIK, "W-2", start);

        wojownik.przesunDo(woda);
    }

    @Test(expected = NiedozwolonyRuchException.class)
    public void blokadaRuchuNaZajetyHeks() {
        Heks start1 = new Heks(0,0, TypTerenu.ROWNINA);
        Heks start2 = new Heks(1,0, TypTerenu.ROWNINA);

        Jednostka j1 = FabrykaJednostek.utworzJednostke(TypJednostki.WOJOWNIK, "W-3", start1);
        Jednostka j2 = FabrykaJednostek.utworzJednostke(TypJednostki.ZWIADOWCA, "Z-3", start2);

        j1.przesunDo(start2);

    }

    @Test(expected = NiedozwolonyRuchException.class)
    public void blokadaUtworzeniaJednostkiNaZajetymHeksie() {
        Heks start = new Heks(0,0, TypTerenu.ROWNINA);

        FabrykaJednostek.utworzJednostke(TypJednostki.WOJOWNIK, "W-4", start);
        FabrykaJednostek.utworzJednostke(TypJednostki.ZWIADOWCA, "Z-4", start);
    }

    @Test(expected = NiedozwolonyRuchException.class)
    public void blokadaRuchuPozaZasiegiem() {
        Heks start = new Heks(0,0, TypTerenu.ROWNINA);
        Heks gory = new Heks(1,0, TypTerenu.GORY);
        Jednostka wojownik = FabrykaJednostek.utworzJednostke(TypJednostki.WOJOWNIK, "W-4", start);

        wojownik.przesunDo(gory);

    }

    @Test
    public void zwiadowcyWchodziNaGory() {
        Heks start = new Heks(0, 0, TypTerenu.ROWNINA);
        Heks gory = new Heks(1, 0, TypTerenu.GORY);
        Jednostka zwiadowca = FabrykaJednostek.utworzJednostke(TypJednostki.ZWIADOWCA, "Z-4", start);

        zwiadowca.przesunDo(gory);

        assertEquals(gory, zwiadowca.getPozycja());
        assertEquals(0, zwiadowca.getPozostalyRuch());
    }

    @Test
    public void przyjmowanieObrazenIOdnawianieRuchow() {
        Heks start = new Heks(0, 0, TypTerenu.ROWNINA);
        Heks cel = new Heks(1, 0, TypTerenu.ROWNINA);
        Jednostka wojownik = FabrykaJednostek.utworzJednostke(TypJednostki.WOJOWNIK, "W-5", start);

        wojownik.przesunDo(cel);
        assertEquals(1, wojownik.getPozostalyRuch());

        wojownik.odnowRuch();
        assertEquals(2, wojownik.getPozostalyRuch());

        wojownik.otrzymajObrazenia(40);
        assertEquals(60, wojownik.getPunktyZycia());
        assertTrue(wojownik.czyZyje());

        wojownik.otrzymajObrazenia(60);
        assertEquals(0, wojownik.getPunktyZycia());
        assertFalse(wojownik.czyZyje());
    }
}
