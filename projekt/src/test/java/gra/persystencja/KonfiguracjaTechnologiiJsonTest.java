package gra.persystencja;

import gra.model.DrzewkoTechnologii;
import gra.model.FabrykaJednostek;
import gra.model.Gracz;
import gra.model.Jednostka;
import gra.model.MapaHeksagonalna;
import gra.model.Osada;
import gra.model.SilnikGry;
import gra.model.Technologia;
import gra.model.TypJednostki;
import gra.model.TypTerenu;
import gra.model.TypZasobu;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.Assert.*;

public class KonfiguracjaTechnologiiJsonTest {

    @Rule
    public final TemporaryFolder katalogTymczasowy = new TemporaryFolder();

    @Test
    public void wczytanieDomyslnejKonfiguracjiJsonLadujeWszystkieTechnologieIBonusy() {
        KonfiguracjaTechnologiiJson konfiguracja = new KonfiguracjaTechnologiiJson();
        DrzewkoTechnologii drzewko = konfiguracja.wczytajDomyslne();

        assertEquals(6, drzewko.getLiczbaTechnologii());

        Gracz gracz  = new Gracz("Tester", false);
        Technologia rolnictwo  = drzewko.utworzTechnologie(DrzewkoTechnologii.KOD_ROLNICTWO);
        rolnictwo.dodajPostep(rolnictwo.getKosztNauki());
        gracz.odblokujTechnologie(rolnictwo);

        Technologia kowalstwo = drzewko.utworzTechnologie(DrzewkoTechnologii.KOD_KOWALSTWO);
        kowalstwo.dodajPostep(kowalstwo.getKosztNauki());
        gracz.odblokujTechnologie(kowalstwo);

        assertEquals(3, drzewko.obliczBonusAtaku(gracz));
        assertEquals(Integer.valueOf(2), drzewko.obliczBonusyPrzychodu(gracz).get(TypZasobu.ZYWNOSC));
    }

    @Test
    public void wlasnyPlikJsonZNowaTechnologiaDziala() throws Exception {
        String wlasnyJson = """
                [
                  {
                    "kod": "TECH_HANDEL",
                    "nazwa": "Handel Morski",
                    "kosztNauki": 10,
                    "wymaganeKody": [],
                    "opisEfektu": "+4 Zlota z osady i +5 do ataku",
                    "bonusAtaku": 5,
                    "bonusObrony": 0,
                    "bonusyPrzychodu": {
                      "ZLOTO": 4
                    }
                  }
                ]
                """;
        Path plikKonfiguracji = katalogTymczasowy.getRoot().toPath().resolve("wlasne_technologie.json");
        Files.writeString(plikKonfiguracji, wlasnyJson, StandardCharsets.UTF_8);

        DrzewkoTechnologii drzewko = new KonfiguracjaTechnologiiJson().wczytajZPliku(plikKonfiguracji);
        assertEquals(1, drzewko.getLiczbaTechnologii());

        MapaHeksagonalna mapa = MapaHeksagonalna.utworzMapeOkragla(1, TypTerenu.ROWNINA);
        Gracz gracz = new Gracz("Gracz", false);
        Gracz rywal = new Gracz("Rywal", true);

        gracz.dodajOsade(new Osada("Port", mapa.pobierzHeks(0, 0)));
        Jednostka wojownik = FabrykaJednostek.utworzJednostke(TypJednostki.WOJOWNIK, "W-1", mapa.pobierzHeks(0, 0));
        Jednostka wrog = FabrykaJednostek.utworzJednostke(TypJednostki.ZWIADOWCA, "Z-1", mapa.pobierzHeks(1, 0));
        gracz.dodajJednostke(wojownik);
        rywal.dodajJednostke(wrog);

        Technologia handel = drzewko.utworzTechnologie("TECH_HANDEL");
        handel.dodajPostep(handel.getKosztNauki());
        gracz.odblokujTechnologie(handel);

        SilnikGry silnik = new SilnikGry(mapa, List.of(gracz, rywal), 1, 0, drzewko);

        // Wojownik (18 + 4 premia + 5 z TECH_HANDEL = 27) vs Zwiadowca (obrona 8) -> 19 obrazen (80 - 19 = 61 HP)
        silnik.wykonajRuchLubAtak("W-1", 1,0);
        assertEquals(61, wrog.getPunktyZycia());

        // Zapis i odczyt z tym samym niestandardowym drzewkiem
        Path plikZapisu = katalogTymczasowy.getRoot().toPath().resolve("zapis_wlasny_tech.json");
        StanGryZapisJson repozytorium = new StanGryZapisJson(plikZapisu, drzewko);
        repozytorium.zapisz(silnik);
        SilnikGry wczytany = repozytorium.wczytaj();

        assertTrue(wczytany.getGracze().get(0).czyZbadanoTechnologie("TECH_HANDEL"));
        assertEquals(1, wczytany.getDrzewkoTechnologii().getLiczbaTechnologii());
    }

    @Test(expected = BladPersystencjiException.class)
    public void niepoprawnyPlikJsonRzucaBlad() throws Exception {
        Path blednyPlik = katalogTymczasowy.getRoot().toPath().resolve("bledne_technologie.json");
        Files.writeString(blednyPlik, "[ { \"kod\": \"T1\", \"nazwa\": \"Test\", \"kosztNauki\": 10, \"wymaganeKody\": [\"NIE_ISTNIEJE\"] } ]", StandardCharsets.UTF_8);

        new KonfiguracjaTechnologiiJson().wczytajZPliku(blednyPlik);
    }
}
