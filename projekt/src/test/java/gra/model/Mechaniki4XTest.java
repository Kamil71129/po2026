package gra.model;

import org.junit.Test;

import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class Mechaniki4XTest {

    @Test
    public void zalozenieOsadyUsuwaOsadnikaIOdkrywaOkolice() {
        MapaHeksagonalna mapa = MapaHeksagonalna.utworzMapeOkragla(2, TypTerenu.ROWNINA);
        Gracz gracz1 = new Gracz("Imperium", false);
        Gracz gracz2 = new Gracz("Klan", true);

        Heks start = mapa.pobierzHeks(0, 0);
        Jednostka osadnik = FabrykaJednostek.utworzJednostke(TypJednostki.OSADNIK, "OSA-1", start);
        gracz1.dodajJednostke(osadnik);

        SilnikGry silnik = new SilnikGry(mapa, List.of(gracz1, gracz2));
        Osada osada = silnik.zalozOsade("OSA-1", "Nowa Stolica");

        assertEquals("Nowa Stolica", osada.getNazwa());
        assertEquals(1, gracz1.getOsady().size());
        assertTrue(gracz1.getJednostki().isEmpty());
        assertNull(start.getJednostka());
        assertNull(osadnik.getPozycja());
        assertTrue(mapa.pobierzHeks(2, 0).isOdkryty());
    }

    @Test
    public void rozbudowaOsadyIBudowaBudynkuZuzywaZasobyIZwiekszaPrzychod() {
        MapaHeksagonalna mapa = MapaHeksagonalna.utworzMapeOkragla(1, TypTerenu.ROWNINA);
        Gracz gracz1 = new Gracz("Imperium", false);
        Gracz gracz2 = new Gracz("Klan", true);
        Osada stolica = new Osada("Stolica", mapa.pobierzHeks(0, 0));
        gracz1.dodajOsade(stolica);
        gracz1.dodajZasoby(Map.of(TypZasobu.ZYWNOSC, 15, TypZasobu.PRODUKCJA, 30, TypZasobu.ZLOTO, 20));

        SilnikGry silnik = new SilnikGry(mapa, List.of(gracz1, gracz2));
        silnik.rozbudujOsade("Stolica");
        assertEquals(2, stolica.getPoziom());
        assertEquals(Integer.valueOf(3), gracz1.getZasoby().get(TypZasobu.ZYWNOSC));
        assertEquals(Integer.valueOf(15), gracz1.getZasoby().get(TypZasobu.PRODUKCJA));
        assertEquals(Integer.valueOf(20), gracz1.getZasoby().get(TypZasobu.ZLOTO));

        silnik.zbudujBudynek("Stolica", "Biblioteka");
        assertTrue(stolica.getBudynki().contains("Biblioteka"));
        assertEquals(Integer.valueOf(3), gracz1.getZasoby().get(TypZasobu.PRODUKCJA));
        assertEquals(Integer.valueOf(12), gracz1.getZasoby().get(TypZasobu.ZLOTO));
    }

    @Test
    public void rekrutacjaLucznikaWymagaTechnologiiIZasobow() {
        MapaHeksagonalna mapa = MapaHeksagonalna.utworzMapeOkragla(1, TypTerenu.ROWNINA);
        Gracz gracz1 = new Gracz("Imperium", false);
        Gracz gracz2 = new Gracz("Klan", true);
        gracz1.dodajOsade(new Osada("Twierdza", mapa.pobierzHeks(0, 0)));
        gracz1.dodajZasoby(Map.of(TypZasobu.PRODUKCJA, 40, TypZasobu.ZLOTO, 30, TypZasobu.NAUKA, 50));

        SilnikGry silnik = new SilnikGry(mapa, List.of(gracz1, gracz2));

        // Proba rekrutacji Lucznika bez technologii powinna sie nie powiesc
        try {
            silnik.rekrutujJednostke("Twierdza", TypJednostki.LUCZNIK);
            fail("Oczekiwano NiedozwolonyRuchException bez technologii Lucznictwo.");
        } catch (NiedozwolonyRuchException oczekiwany) {
            assertTrue(gracz1.getJednostki().isEmpty());
        }

        // Proba badania Lucznictwa bez Rolnictwa tez musi byc zablokowana
        try {
            silnik.rozpocznijBadanie(DrzewkoTechnologii.KOD_LUCZNICTWO);
            fail("Oczekiwano NiedozwolonyRuchException bez wymaganego Rolnictwa.");
        } catch (NiedozwolonyRuchException oczekiwany) {
            assertNull(gracz1.getAktywneBadanie());
        }

        // Badamy Rolnictwo -> potem Lucznictwo -> rekrutujemy Lucznika
        silnik.rozpocznijBadanie(DrzewkoTechnologii.KOD_ROLNICTWO);
        silnik.zakonczTure();
        silnik.zakonczTure();
        assertTrue(gracz1.czyZbadanoTechnologie(DrzewkoTechnologii.KOD_ROLNICTWO));

        silnik.rozpocznijBadanie(DrzewkoTechnologii.KOD_LUCZNICTWO);
        silnik.zakonczTure();
        silnik.zakonczTure();
        assertTrue(gracz1.czyZbadanoTechnologie(DrzewkoTechnologii.KOD_LUCZNICTWO));

        Jednostka lucznik = silnik.rekrutujJednostke("Twierdza", TypJednostki.LUCZNIK);
        assertTrue(lucznik instanceof Lucznik);
        assertEquals(1, gracz1.getJednostki().size());
        assertEquals(mapa.pobierzHeks(0, 0), lucznik.getPozycja());
    }

    @Test
    public void technologieWplywajaNaWalkeIPokonanieOstatniejJednostkiDajeZwyciestwoMilitarne() {
        MapaHeksagonalna mapa = MapaHeksagonalna.utworzMapeOkragla(1, TypTerenu.ROWNINA);
        Gracz gracz1 = new Gracz("Imperium", false);
        Gracz gracz2 = new Gracz("Klan", false);

        SilnikGry silnik = new SilnikGry(mapa, List.of(gracz1, gracz2));
        DrzewkoTechnologii drzewko = silnik.getDrzewkoTechnologii();
        gracz1.odblokujTechnologie(drzewko.utworzTechnologie(DrzewkoTechnologii.KOD_KOWALSTWO));
        gracz2.odblokujTechnologie(drzewko.utworzTechnologie(DrzewkoTechnologii.KOD_FORTYFIKACJE));

        Jednostka wojownik = FabrykaJednostek.utworzJednostke(TypJednostki.WOJOWNIK, "W-1", mapa.pobierzHeks(0, 0));
        Jednostka zwiadowca = FabrykaJednostek.utworzJednostke(TypJednostki.ZWIADOWCA, "Z-1", mapa.pobierzHeks(1, 0));
        gracz1.dodajJednostke(wojownik);
        gracz2.dodajJednostke(zwiadowca);

        // Wojownik: 18 + 4 (premia) + 3 (Kowalstwo) = 25; Zwiadowca: 8 + 2 (Fortyfikacje) = 10 -> 15 obrazen
        silnik.wykonajRuchLubAtak("W-1", 1, 0);
        assertEquals(65, zwiadowca.getPunktyZycia());
        assertFalse(silnik.czyGraZakonczona());

        // Dobijamy wroga w kolejnej rundzie
        silnik.zakonczTure();
        silnik.zakonczTure();
        zwiadowca.otrzymajObrazenia(55); // Zostaje 10 HP
        silnik.wykonajRuchLubAtak("W-1", 1, 0);

        assertFalse(zwiadowca.czyZyje());
        assertTrue(gracz2.getJednostki().isEmpty());
        assertTrue(silnik.czyGraZakonczona());
        assertEquals(gracz1, silnik.getZwyciezca());
    }

    @Test
    public void przejecieOstatniejOsadyDajeZwyciestwoIZbadanieDrzewkaDajeZwyciestwoNaukowe() {
        MapaHeksagonalna mapa = MapaHeksagonalna.utworzMapeOkragla(1, TypTerenu.ROWNINA);
        Gracz gracz1 = new Gracz("Imperium", false);
        Gracz gracz2 = new Gracz("Klan", false);

        gracz1.dodajJednostke(FabrykaJednostek.utworzJednostke(TypJednostki.WOJOWNIK, "W-1", mapa.pobierzHeks(0, 0)));
        gracz2.dodajOsade(new Osada("Stolica Klanu", mapa.pobierzHeks(1, 0)));

        SilnikGry silnik = new SilnikGry(mapa, List.of(gracz1, gracz2));
        silnik.wykonajRuchLubAtak("W-1", 1, 0);

        assertEquals(1, gracz1.getOsady().size());
        assertTrue(gracz2.getOsady().isEmpty());
        assertTrue(silnik.czyGraZakonczona());
        assertEquals(gracz1, silnik.getZwyciezca());

        // Osobny scenariusz: zwyciestwo naukowe
        MapaHeksagonalna mapa2 = MapaHeksagonalna.utworzMapeOkragla(1, TypTerenu.ROWNINA);
        Gracz naukowiec = new Gracz("Mędrcy", false);
        Gracz rywal = new Gracz("Rywal", false);
        SilnikGry silnik2 = new SilnikGry(mapa2, List.of(naukowiec, rywal));

        for (Technologia tech : silnik2.getDrzewkoTechnologii().pobierzWszystkieTechnologie()) {
            tech.dodajPostep(tech.getKosztNauki());
            naukowiec.odblokujTechnologie(tech);
        }
        silnik2.zakonczTure();

        assertTrue(silnik2.czyGraZakonczona());
        assertEquals(naukowiec, silnik2.getZwyciezca());
        assertTrue(silnik2.getPowodZwyciestwa().contains("naukowe"));
    }

    @Test
    public void aiZakladaOsadeWybieraBadanieIRekrutujeJednostke() {
        MapaHeksagonalna mapa = MapaHeksagonalna.utworzMapeOkragla(2, TypTerenu.ROWNINA);
        Gracz gracz = new Gracz("Gracz", false);
        Gracz ai = new Gracz("Komputer", true);

        gracz.dodajOsade(new Osada("GraczStolica", mapa.pobierzHeks(-2, 0)));
        ai.dodajJednostke(FabrykaJednostek.utworzJednostke(TypJednostki.OSADNIK, "AI-OSA", mapa.pobierzHeks(1, 0)));
        ai.dodajZasoby(Map.of(TypZasobu.PRODUKCJA, 20, TypZasobu.ZLOTO, 15));

        SilnikGry silnik = new SilnikGry(mapa, List.of(gracz, ai));
        silnik.zakonczTure(); // Przekazanie tury do AI

        silnik.wykonajZsynchronizowanaAkcjeAI(new ProstaStrategiaAI());

        assertEquals(1, ai.getOsady().size());
        assertNotNull(ai.getAktywneBadanie());
        assertEquals(1, ai.getJednostki().size()); // Osadnik zniknal, zrekrutowano Wojownika
        assertTrue(ai.getJednostki().get(0) instanceof Wojownik);
        assertEquals(gracz, silnik.getAktywnyGracz());
        // Ruch i zakladanie osad przez AI nie moga odkrywac mgly wojny dla gracza
        assertFalse(mapa.pobierzHeks(1, 0).isOdkryty());
    }

    @Test
    public void leczenieJednostkiZuzywaZywnoscINiePrzekraczaMaksymalnegoHP() {
        MapaHeksagonalna mapa = MapaHeksagonalna.utworzMapeOkragla(1, TypTerenu.ROWNINA);
        Gracz gracz1 = new Gracz("Imperium", false);
        Gracz gracz2 = new Gracz("Klan", true);
        Jednostka wojownik = FabrykaJednostek.utworzJednostke(TypJednostki.WOJOWNIK, "W-1", mapa.pobierzHeks(0, 0));
        wojownik.otrzymajObrazenia(20); // 80/100 HP
        gracz1.dodajJednostke(wojownik);
        gracz1.dodajZasoby(Map.of(TypZasobu.ZYWNOSC, 15));

        SilnikGry silnik = new SilnikGry(mapa, List.of(gracz1, gracz2));
        silnik.uleczJednostke("W-1");

        assertEquals(100, wojownik.getPunktyZycia()); // max 100, mimo +30
        assertEquals(Integer.valueOf(5), gracz1.getZasoby().get(TypZasobu.ZYWNOSC));
    }
    @Test
    public void aiLeczyRannaJednostkeIBudujeBudynek() {
        MapaHeksagonalna mapa = MapaHeksagonalna.utworzMapeOkragla(2, TypTerenu.ROWNINA);
        Gracz gracz = new Gracz("Gracz", false);
        Gracz ai = new Gracz("Komputer", true);

        gracz.dodajOsade(new Osada("GraczStolica", mapa.pobierzHeks(-2, 0)));
        Osada osadaAI = new Osada("AIStolica", mapa.pobierzHeks(1, 0));
        ai.dodajOsade(osadaAI);

        Jednostka rannyWojownik = FabrykaJednostek.utworzJednostke(TypJednostki.WOJOWNIK, "AI-WOJ", mapa.pobierzHeks(0, 0));
        rannyWojownik.otrzymajObrazenia(40);
        ai.dodajJednostke(rannyWojownik);

        // 10 Zywnosci na leczenie + 12 Produkcji i 8 Zlota na budynek (za malo na rekrutacje 15/10 i rozbudowe 12/15)
        ai.dodajZasoby(Map.of(TypZasobu.ZYWNOSC, 10, TypZasobu.PRODUKCJA, 12, TypZasobu.ZLOTO, 8));

        SilnikGry silnik = new SilnikGry(mapa, List.of(gracz, ai));
        silnik.zakonczTure();
        silnik.wykonajZsynchronizowanaAkcjeAI(new ProstaStrategiaAI());

        assertEquals(90, rannyWojownik.getPunktyZycia());
        assertEquals(1, osadaAI.getBudynki().size());
        assertTrue(List.of("Biblioteka", "Koszary", "Spichlerz", "Targowisko").contains(osadaAI.getBudynki().get(0)));
        assertEquals(gracz, silnik.getAktywnyGracz());
    }
}
