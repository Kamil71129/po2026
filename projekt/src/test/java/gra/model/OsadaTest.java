package gra.model;

import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;

public class OsadaTest {

    @Test
    public void tworzenieOsadyIZaliczaniePrzychodu() {
        Heks heks = new Heks(0,0, TypTerenu.ROWNINA);
        Osada osada = new Osada("Stolica", heks);

        assertEquals("Stolica", osada.getNazwa());
        assertEquals(1, osada.getPoziom());
        assertEquals(heks, osada.getPolozenie());

        Map<TypZasobu, Integer> przychod = osada.obliczPrzychod();
        assertNotNull(przychod);
        assertEquals(Integer.valueOf(6), przychod.get(TypZasobu.ZYWNOSC));
        assertEquals(Integer.valueOf(5), przychod.get(TypZasobu.PRODUKCJA));
        assertEquals(Integer.valueOf(3), przychod.get(TypZasobu.NAUKA));
        assertEquals(Integer.valueOf(3), przychod.get(TypZasobu.ZLOTO));
    }

    @Test
    public void rozbudowaOsady() {
        Heks heks = new Heks(1,0, TypTerenu.ROWNINA);
        Osada osada = new Osada("Miasto", heks);

        osada.rozbuduj();
        osada.dodajBudynek("Biblioteka");
        osada.dodajBudynek("Biblioteka");
        osada.dodajBudynek("");
        osada.dodajBudynek(null);

        assertEquals(2, osada.getPoziom());
        assertEquals(1, osada.getBudynki().size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void pustaNazwa() {
        new Osada(" ", new Heks(0, 0, TypTerenu.ROWNINA));
    }

    @Test
    public void tematyczneBonusyBudynkow() {
        Osada osada = new Osada("Stolica", new Heks(0, 0, TypTerenu.ROWNINA));
        osada.dodajBudynek("Spichlerz");
        osada.dodajBudynek("Biblioteka");
        osada.dodajBudynek("Koszary");
        osada.dodajBudynek("Targowisko");

        Map<TypZasobu, Integer> przychod = osada.obliczPrzychod();
        assertEquals(Integer.valueOf(10), przychod.get(TypZasobu.ZYWNOSC));   // 6 + 4
        assertEquals(Integer.valueOf(9), przychod.get(TypZasobu.PRODUKCJA));  // 5 + 4
        assertEquals(Integer.valueOf(6), przychod.get(TypZasobu.NAUKA));      // 3 + 3
        assertEquals(Integer.valueOf(7), przychod.get(TypZasobu.ZLOTO));      // 3 + 4
    }
}
