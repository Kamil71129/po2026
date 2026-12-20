package gra.model;

import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class GraczTest {

    @Test
    public void inicjalizacjaZasobowINaliczeniePrzychodu() {
        Gracz gracz = new Gracz("Gracz 1", false);
        Osada osada = new Osada("Stolica", new Heks(0,0, TypTerenu.ROWNINA));

        gracz.dodajOsade(osada);
        gracz.dodajOsade(osada);
        gracz.dodajZasoby(osada.obliczPrzychod());

        assertEquals(1, gracz.getOsady().size());
        assertEquals(Integer.valueOf(6), gracz.getZasoby().get(TypZasobu.ZYWNOSC));
        assertEquals(Integer.valueOf(3), gracz.getZasoby().get(TypZasobu.NAUKA));
    }

    @Test
    public void ukonczenieBadanIOdnowienieRuchuJednostek() {
        Gracz gracz = new Gracz("Gracz 1", false);
        gracz.dodajZasoby(Map.of(TypZasobu.NAUKA, 20));

        Technologia rolnictwo = new Technologia("ROLNICTWO", "Rolnictwo", 15, Set.of());
        gracz.ustawAktywneBadanie(rolnictwo);
        gracz.wykonajPostepBadan();

        assertTrue(rolnictwo.czyZbadana());
        assertTrue(gracz.getZbadaneTechnologie().contains(rolnictwo));
        assertNull(gracz.getAktywneBadanie());
        // Zuzyto dokladnie 15 nauki, 5 nadwyzki zostaje na kolejne badanie
        assertEquals(Integer.valueOf(5), gracz.getZasoby().get(TypZasobu.NAUKA));

        Heks start = new Heks(0,0, TypTerenu.ROWNINA);
        Heks cel = new Heks(0, 1, TypTerenu.ROWNINA);
        Jednostka wojownik = FabrykaJednostek.utworzJednostke(TypJednostki.WOJOWNIK, "W-1", start);
        gracz.dodajJednostke(wojownik);
        wojownik.przesunDo(cel);
        assertEquals(1, wojownik.getPozostalyRuch());

        gracz.odnowPunktyRuchuJednostek();
        assertEquals(2, wojownik.getPozostalyRuch());
    }

    @Test
    public void zmianaAKtywnegoBadaniaZachowujeWczesniejszyPostep() {
        Gracz gracz = new Gracz("Gracz 1", false);
        DrzewkoTechnologii drzewkoTechnologii = new DrzewkoTechnologii();

        gracz.ustawAktywneBadanie(drzewkoTechnologii.utworzTechnologie(DrzewkoTechnologii.KOD_ROLNICTWO));
        gracz.dodajZasoby(Map.of(TypZasobu.NAUKA, 6));
        gracz.wykonajPostepBadan();
        assertEquals(6, gracz.getAktywneBadanie().getAktualnyPostep());

        gracz.ustawAktywneBadanie(drzewkoTechnologii.utworzTechnologie(DrzewkoTechnologii.KOD_GORNICTWO));
        gracz.ustawAktywneBadanie(drzewkoTechnologii.utworzTechnologie(DrzewkoTechnologii.KOD_ROLNICTWO));

        assertEquals(6, gracz.getAktywneBadanie().getAktualnyPostep());

    }
}
