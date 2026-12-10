package gra.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

public class TechnologiaTest {

    @Test
    public void badanieTechnologiiBezPrzekraczaniaKosztow() {
        Technologia tech = new Technologia("PISMO", "Pismo", 20 ,null);

        assertEquals(0, tech.getWymaganeKody().size());
        assertFalse(tech.czyZbadana());

        tech.dodajPunktNauki(7);
        assertEquals(7, tech.getPostepNauki());
        assertFalse(tech.czyZbadana());

        tech.dodajPunktNauki(50);
        assertEquals(20, tech.getPostepNauki());
        assertTrue(tech.czyZbadana());
    }

    @Test(expected = IllegalArgumentException.class)
    public void wyjatekDlaZlegoKodu() {
        new Technologia("KOLO", "Kolo", -1, Set.of());
    }
}
