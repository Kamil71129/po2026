package gra.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.Set;

public class MapaHeksagonalnaTest {

    @Test
    public void utworzenieOkraglejMapyIPobranieHeksow() {
        MapaHeksagonalna mapa = MapaHeksagonalna.utworzMapeOkragla(1, TypTerenu.ROWNINA);

        assertEquals(7, mapa.getHeksy().size());
        assertNotNull(mapa.pobierzHeks(0,0));
        assertNotNull(mapa.pobierzHeks(1,0));
        assertNull(mapa.pobierzHeks(5,5));
    }

    @Test
    public void zwracanieSzesciuSasiadowDlaHeksaCentrum() {
        MapaHeksagonalna mapa = MapaHeksagonalna.utworzMapeOkragla(2,  TypTerenu.ROWNINA);
        Heks centrum  = mapa.pobierzHeks(0,0);

        List<Heks> sasiedzi = mapa.pobierzSasiadow(centrum);

        assertEquals(6,  sasiedzi.size());
    }

    @Test
    public void mniejSasiadowDlaHeksowPrzyKrawedzi() {
        MapaHeksagonalna mapa = MapaHeksagonalna.utworzMapeOkragla(1,  TypTerenu.ROWNINA);
        Heks krawedzi  = mapa.pobierzHeks(1,-1);

        List<Heks> sasiedzi = mapa.pobierzSasiadow(krawedzi);
        assertEquals(3,  sasiedzi.size());
    }

    @Test
    public void odkrywanieHeksowWPromieniuWidzenia() {
        MapaHeksagonalna mapa = MapaHeksagonalna.utworzMapeOkragla(2,  TypTerenu.ROWNINA);
        Heks centrum = mapa.pobierzHeks(0,0);

        mapa.odkryjOkolice(centrum, 1);

        assertTrue(mapa.pobierzHeks(0,0).isOdkryty());
        assertTrue(mapa.pobierzHeks(1,0).isOdkryty());
        assertFalse(mapa.pobierzHeks(2,0).isOdkryty());
    }

    @Test
    public void dijkstraSumujeKosztyLasowIOmijaWodeOrazZajetePola() {
        MapaHeksagonalna mapa = new MapaHeksagonalna();
        Heks start = new Heks(0, 0, TypTerenu.ROWNINA);
        Heks las = new Heks(1, 0, TypTerenu.LAS);        // koszt 2
        Heks cel = new Heks(2, 0, TypTerenu.ROWNINA);    // koszt 1 -> razem przez las = 3
        Heks woda = new Heks(1, -1, TypTerenu.WODA);     // nieprzejezdna
        Heks rownina1 = new Heks(0, 1, TypTerenu.ROWNINA);
        Heks rownina2 = new Heks(1, 1, TypTerenu.ROWNINA);
        mapa.dodajHeks(start);
        mapa.dodajHeks(las);
        mapa.dodajHeks(cel);
        mapa.dodajHeks(woda);
        mapa.dodajHeks(rownina1);
        mapa.dodajHeks(rownina2);

        // Obie trasy (0,0)->(1,0 las)->(2,0) oraz (0,0)->(0,1)->(1,1)->(2,0) maja koszt 3
        assertEquals(3, mapa.obliczKosztSciezki(start, cel, false));

        // Jesli (1,0) zamienimy na wode i zablokujemy (0,1) jednostka, cel staje sie nieosiagalny
        MapaHeksagonalna zablokowana = new MapaHeksagonalna();
        Heks poleStartowe = new Heks(0, 0, TypTerenu.ROWNINA);
        Heks przeszkoda = new Heks(1, 0, TypTerenu.WODA);
        Heks zaPrzeszkoda = new Heks(2, 0, TypTerenu.ROWNINA);
        zablokowana.dodajHeks(poleStartowe);
        zablokowana.dodajHeks(przeszkoda);
        zablokowana.dodajHeks(zaPrzeszkoda);
        assertEquals(Integer.MAX_VALUE, zablokowana.obliczKosztSciezki(poleStartowe, zaPrzeszkoda, false));

        // Zajety cel: niedostepny dla zwyklego ruchu, dostepny dla ataku (pozwolNaZajetyCel = true)
        FabrykaJednostek.utworzJednostke(TypJednostki.WOJOWNIK, "W-1", las);
        assertEquals(Integer.MAX_VALUE, mapa.obliczKosztSciezki(start, las, false));
        assertEquals(2, mapa.obliczKosztSciezki(start, las, true));
    }

    @Test
    public void utworzenieLosowejMapyJestDeterministyczneDlaZiarnaIChroniPolaStartowe() {
        Set<String> chronione = Set.of("-2,0", "2,0", "0,0");
        MapaHeksagonalna mapaA1 = MapaHeksagonalna.utworzMapeLosowa(3, 111L, chronione);
        MapaHeksagonalna mapaA2 = MapaHeksagonalna.utworzMapeLosowa(3, 111L, chronione);
        MapaHeksagonalna mapaB = MapaHeksagonalna.utworzMapeLosowa(3, 222L, chronione);

        assertEquals(37, mapaA1.getHeksy().size());
        boolean znalezionoRoznice = false;
        for (Heks heksA1 : mapaA1.getHeksy().values()) {
            int wspolrzednaQ = heksA1.getWspolrzednaQ();
            int wspolrzednaR = heksA1.getWspolrzednaR();
            assertEquals(heksA1.getTeren(), mapaA2.pobierzHeks(wspolrzednaQ, wspolrzednaR).getTeren());
            if (heksA1.getTeren() != mapaB.pobierzHeks(wspolrzednaQ, wspolrzednaR).getTeren()) {
                znalezionoRoznice = true;
            }
        }

        assertTrue(znalezionoRoznice);
        assertEquals(TypTerenu.ROWNINA, mapaB.pobierzHeks(-2, 0).getTeren());
        assertEquals(TypTerenu.ROWNINA, mapaB.pobierzHeks(2, 0).getTeren());
        assertEquals(TypTerenu.ROWNINA, mapaB.pobierzHeks(0, 0).getTeren());
    }
}
