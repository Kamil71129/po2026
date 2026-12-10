package gra.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.Map;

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
    public void ZwracanieSzesciuSasiadowDlaHeksaCentrum() {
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
}
