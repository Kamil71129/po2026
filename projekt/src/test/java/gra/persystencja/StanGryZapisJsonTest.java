package gra.persystencja;

import gra.model.DrzewkoTechnologii;
import gra.model.FabrykaJednostek;
import gra.model.Gracz;
import gra.model.Heks;
import gra.model.Jednostka;
import gra.model.Lucznik;
import gra.model.MapaHeksagonalna;
import gra.model.Osada;
import gra.model.SilnikGry;
import gra.model.Technologia;
import gra.model.TypJednostki;
import gra.model.TypTerenu;
import gra.model.TypZasobu;
import gra.model.Wojownik;
import gra.model.Zwiadowca;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class StanGryZapisJsonTest {

    @Rule
    public TemporaryFolder katalogTymczasowy = new TemporaryFolder();

    @Test
    public void zapisIOdczytOdtwarzaPelnyStanGryIRelacjeObiektow() throws IOException {
        MapaHeksagonalna mapa = new MapaHeksagonalna();
        Heks h00 = new Heks(0, 0, TypTerenu.ROWNINA);
        Heks h10 = new Heks(1, 0, TypTerenu.LAS);
        Heks h20 = new Heks(2, 0, TypTerenu.GORY);
        Heks h01 = new Heks(0, 1, TypTerenu.WODA);
        h00.odkryj();
        h10.odkryj();
        mapa.dodajHeks(h00);
        mapa.dodajHeks(h10);
        mapa.dodajHeks(h20);
        mapa.dodajHeks(h01);

        Gracz gracz1 = new Gracz("Imperium Polnocy", false);
        Gracz gracz2 = new Gracz("Klan Wschodu", true);

        gracz1.dodajZasoby(Map.of(
                TypZasobu.ZYWNOSC, 25,
                TypZasobu.PRODUKCJA, 40,
                TypZasobu.NAUKA, 6,
                TypZasobu.ZLOTO, 30
        ));

        DrzewkoTechnologii drzewko = new DrzewkoTechnologii();
        Technologia rolnictwo = drzewko.utworzTechnologie(DrzewkoTechnologii.KOD_ROLNICTWO);
        rolnictwo.dodajPostep(rolnictwo.getKosztNauki());
        gracz1.odblokujTechnologie(rolnictwo);

        Technologia lucznictwo = drzewko.utworzTechnologie(DrzewkoTechnologii.KOD_LUCZNICTWO);
        lucznictwo.dodajPostep(9);
        gracz1.ustawAktywneBadanie(lucznictwo);

        Osada twierdza = new Osada("Twierdza", h00);
        twierdza.rozbuduj();
        twierdza.rozbuduj(); // poziom 3
        twierdza.dodajBudynek("Spichlerz");
        twierdza.dodajBudynek("Biblioteka");
        gracz1.dodajOsade(twierdza);

        Jednostka zwiadowca = FabrykaJednostek.utworzJednostke(TypJednostki.ZWIADOWCA, "ZWI-1", h00);
        zwiadowca.otrzymajObrazenia(15); // 65 HP
        Jednostka lucznik = FabrykaJednostek.utworzJednostke(TypJednostki.LUCZNIK, "LUC-2", h10);
        Jednostka wojownikAI = FabrykaJednostek.utworzJednostke(TypJednostki.WOJOWNIK, "WOJ-3", h20);
        wojownikAI.otrzymajObrazenia(30); // 70 HP

        gracz1.dodajJednostke(zwiadowca);
        gracz1.dodajJednostke(lucznik);
        gracz2.dodajJednostke(wojownikAI);

        SilnikGry silnik = new SilnikGry(mapa, List.of(gracz1, gracz2), 4, 1);

        Path plikZapisu = katalogTymczasowy.getRoot().toPath().resolve("zapisy/stan_gry.json");
        StanGryZapisJson repozytorium = new StanGryZapisJson(plikZapisu);
        repozytorium.zapisz(silnik);

        assertTrue(Files.exists(plikZapisu));
        String trescJson = Files.readString(plikZapisu, StandardCharsets.UTF_8);
        assertTrue(trescJson.contains("Imperium Polnocy"));
        assertTrue(trescJson.contains("TECH_LUCZ"));

        SilnikGry wczytany = repozytorium.wczytaj();

        assertEquals(4, wczytany.getNumerTury());
        assertEquals(1, wczytany.getIndeksAktywnegoGracza());
        assertEquals("Klan Wschodu", wczytany.getAktywnyGracz().getNazwa());
        assertEquals(4, wczytany.getMapa().getHeksy().size());

        // Weryfikacja mapy i mgly wojny
        Heks wczytanyH00 = wczytany.getMapa().pobierzHeks(0, 0);
        Heks wczytanyH20 = wczytany.getMapa().pobierzHeks(2, 0);
        assertTrue(wczytanyH00.isOdkryty());
        assertFalse(wczytanyH20.isOdkryty());
        assertEquals(TypTerenu.GORY, wczytanyH20.getTeren());

        // Weryfikacja gracza 1, zasobow i badan
        Gracz wczytanyGracz1 = wczytany.getGracze().get(0);
        assertEquals(Integer.valueOf(40), wczytanyGracz1.getZasoby().get(TypZasobu.PRODUKCJA));
        assertTrue(wczytanyGracz1.czyZbadanoTechnologie(DrzewkoTechnologii.KOD_ROLNICTWO));
        assertNotNull(wczytanyGracz1.getAktywneBadanie());
        assertEquals(DrzewkoTechnologii.KOD_LUCZNICTWO, wczytanyGracz1.getAktywneBadanie().getKod());
        assertEquals(9, wczytanyGracz1.getAktywneBadanie().getAktualnyPostep());

        // Weryfikacja osady i budynkow
        assertEquals(1, wczytanyGracz1.getOsady().size());
        Osada wczytanaOsada = wczytanyGracz1.getOsady().get(0);
        assertEquals("Twierdza", wczytanaOsada.getNazwa());
        assertEquals(3, wczytanaOsada.getPoziom());
        assertEquals(List.of("Spichlerz", "Biblioteka"), wczytanaOsada.getBudynki());
        assertSame(wczytanyH00, wczytanaOsada.getPolozenie());

        // Weryfikacja polimorficznych jednostek i dwukierunkowych referencji Heks <-> Jednostka
        assertEquals(2, wczytanyGracz1.getJednostki().size());
        Jednostka wczytanyZwiadowca = wczytanyH00.getJednostka();
        assertTrue(wczytanyZwiadowca instanceof Zwiadowca);
        assertEquals("ZWI-1", wczytanyZwiadowca.getIdentyfikator());
        assertEquals(65, wczytanyZwiadowca.getPunktyZycia());
        assertSame(wczytanyH00, wczytanyZwiadowca.getPozycja());

        Jednostka wczytanyLucznik = wczytany.getMapa().pobierzHeks(1, 0).getJednostka();
        assertTrue(wczytanyLucznik instanceof Lucznik);

        Gracz wczytanyGracz2 = wczytany.getGracze().get(1);
        assertTrue(wczytanyGracz2.isSterowanyPrzezAI());
        Jednostka wczytanyWojownik = wczytanyH20.getJednostka();
        assertTrue(wczytanyWojownik instanceof Wojownik);
        assertEquals(70, wczytanyWojownik.getPunktyZycia());
    }

    @Test(expected = BladPersystencjiException.class)
    public void wczytanieNieistniejacegoPlikuRzucaWyjatek() {
        Path brakPliku = katalogTymczasowy.getRoot().toPath().resolve("nie_ma_takiego_pliku.json");
        new StanGryZapisJson(brakPliku).wczytaj();
    }

    @Test(expected = BladPersystencjiException.class)
    public void wczytanieUszkodzonegoJsonaRzucaWyjatek() throws IOException {
        Path uszkodzony = katalogTymczasowy.newFile("uszkodzony.json").toPath();
        Files.writeString(uszkodzony, "{ to nie jest poprawny json", StandardCharsets.UTF_8);
        new StanGryZapisJson(uszkodzony).wczytaj();
    }
}
