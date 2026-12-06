package gra.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class OsadnikTest {

    @Test
    public void zalozenieOsadyNaPrzejezdnymHeksieICzyZwalniaPole() {
        Heks start = new Heks(0,0, TypTerenu.ROWNINA);
        Osadnik osadnik = (Osadnik) FabrykaJednostek.utworzJednostke(TypJednostki.OSADNIK, "O-1", start);

        Osada osada = osadnik.zalozOsade("Nowy Brzeg");

        assertNotNull(osada);
        assertEquals("Nowy Brzeg", osada.getNazwa());
        assertEquals(start, osada.getPolozenie());
        assertNull(start.getJednostka());
    }

    @Test(expected = NiedozwolonyRuchException.class)
    public void probaZalozeniaOsadyNaWodzie() {
        Heks woda = new  Heks(0,0, TypTerenu.WODA);
        Osadnik osadnik = new Osadnik("O-2", woda);

        osadnik.zalozOsade("Lemuria");
    }
}
