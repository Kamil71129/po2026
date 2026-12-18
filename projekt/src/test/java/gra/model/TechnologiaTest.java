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

        tech.dodajPostep(7);
        assertEquals(7, tech.getAktualnyPostep());
        assertFalse(tech.czyZbadana());

        tech.dodajPostep(50);
        assertEquals(20, tech.getAktualnyPostep());
        assertTrue(tech.czyZbadana());
    }

    @Test
    public void sprawdzanieWymaganWstepnychTechnologii() {
        Technologia rolnictwo = new Technologia("TECH_AGR", "Rolnictwo", 15, Set.of());
        Technologia lucznictwo = new Technologia("TECH_LUCZ", "Lucznictwo", 20, Set.of("TECH_AGR"));

        assertTrue(rolnictwo.czySpelniaWymagania(Set.of()));
        assertFalse(lucznictwo.czySpelniaWymagania(Set.of()));
        assertTrue(lucznictwo.czySpelniaWymagania(Set.of(rolnictwo)));
    }

    @Test(expected = IllegalArgumentException.class)
    public void wyjatekDlaZlegoKodu() {
        new Technologia("KOLO", "Kolo", -1, Set.of());
    }
}
