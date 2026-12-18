package gra.widok;

import gra.Main;
import gra.model.DrzewkoTechnologii;
import gra.model.ProstaStrategiaAI;
import gra.model.SilnikGry;
import gra.model.WatekTuryAI;
import gra.persystencja.StanGryZapisJson;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class KontrolerIWidokTest {

    @Rule
    public TemporaryFolder katalogTymczasowy = new TemporaryFolder();

    @Test
    public void widokKonsolowyRenderujeMapeZasobyOsadyIJednostki() {
        SilnikGry silnik = Main.utworzGreStartowa();
        ByteArrayOutputStream bufor = new ByteArrayOutputStream();
        WidokKonsolowy widok = new WidokKonsolowy(silnik, new PrintStream(bufor, true, StandardCharsets.UTF_8));

        widok.wyswietlStanGry();
        String wyjscie = bufor.toString(StandardCharsets.UTF_8);

        assertTrue(wyjscie.contains("TURA 1"));
        assertTrue(wyjscie.contains("Imperium Polnocy"));
        assertTrue(wyjscie.contains("MAPA HEKSAGONALNA"));
        assertTrue(wyjscie.contains("Twierdza"));
        assertTrue(wyjscie.contains("WOJ-1"));
        assertTrue(wyjscie.contains("ZWI-2"));
        assertTrue(wyjscie.contains("OSA-3"));
    }

    @Test
    public void kontrolerObslugujeKomendyBadaniaOsadRuchuZapisuIWczytania() {
        SilnikGry silnik = Main.utworzGreStartowa();
        ByteArrayOutputStream bufor = new ByteArrayOutputStream();
        WidokKonsolowy widok = new WidokKonsolowy(silnik, new PrintStream(bufor, true, StandardCharsets.UTF_8));
        Path plikZapisu = katalogTymczasowy.getRoot().toPath().resolve("test_zapis.json");
        StanGryZapisJson repo = new StanGryZapisJson(plikZapisu);
        KontrolerGry kontroler = new KontrolerGry(silnik, widok, repo, new WatekTuryAI(silnik, new ProstaStrategiaAI()));

        assertTrue(kontroler.przetworzKomende("badaj TECH_AGR"));
        assertNotNull(kontroler.getSilnikGry().getAktywnyGracz().getAktywneBadanie());
        assertEquals(DrzewkoTechnologii.KOD_ROLNICTWO,
                kontroler.getSilnikGry().getAktywnyGracz().getAktywneBadanie().getKod());

        assertTrue(kontroler.przetworzKomende("zaloz OSA-3 Przystan"));
        assertEquals(2, kontroler.getSilnikGry().getAktywnyGracz().getOsady().size());

        assertTrue(kontroler.przetworzKomende("ruch ZWI-2 0 0"));
        assertEquals(0, kontroler.getSilnikGry().getMapa().pobierzHeks(0, 0).getWspolrzednaQ());
        assertNotNull(kontroler.getSilnikGry().getMapa().pobierzHeks(0, 0).getJednostka());

        assertTrue(kontroler.przetworzKomende("zapisz"));
        assertTrue(Files.exists(plikZapisu));

        // Konczymy ture -> AI wykonuje swoj ruch -> nowa runda + autozapis
        assertTrue(kontroler.przetworzKomende("koniec"));
        assertEquals(2, kontroler.getSilnikGry().getNumerTury());
        assertFalse(kontroler.getSilnikGry().getAktywnyGracz().isSterowanyPrzezAI());
        assertTrue(widok.getLiczbaAktualizacji() > 0);

        // Wczytujemy zapis i sprawdzamy, ze kontroler i widok przelaczyly sie na wczytany silnik
        assertTrue(kontroler.przetworzKomende("wczytaj"));
        assertEquals(2, kontroler.getSilnikGry().getNumerTury());
        assertSame(kontroler.getSilnikGry(), widok.getSilnikGry());

        assertFalse(kontroler.przetworzKomende("wyjscie"));
    }

    @Test
    public void blednaKomendaLubNiedozwolonyRuchWyswietlaBladBezCrashu() {
        SilnikGry silnik = Main.utworzGreStartowa();
        ByteArrayOutputStream bufor = new ByteArrayOutputStream();
        WidokKonsolowy widok = new WidokKonsolowy(silnik, new PrintStream(bufor, true, StandardCharsets.UTF_8));
        Path plikZapisu = katalogTymczasowy.getRoot().toPath().resolve("brak.json");
        KontrolerGry kontroler = new KontrolerGry(
                silnik,
                widok,
                new StanGryZapisJson(plikZapisu),
                new WatekTuryAI(silnik, new ProstaStrategiaAI())
        );

        assertTrue(kontroler.przetworzKomende("nieistniejaca"));
        assertTrue(kontroler.przetworzKomende("ruch WOJ-1 abc def"));
        assertTrue(kontroler.przetworzKomende("ruch WOJ-1 99 99"));
        assertTrue(kontroler.przetworzKomende("wczytaj"));

        String wyjscie = bufor.toString(StandardCharsets.UTF_8);
        assertTrue(wyjscie.contains("[BLAD] Nieznana komenda"));
        assertTrue(wyjscie.contains("[BLAD] Wspolrzedne q i r musza byc liczbami calkowitymi."));
        assertTrue(wyjscie.contains("[BLAD] Docelowy heks nie istnieje na mapie."));
        assertTrue(wyjscie.contains("[BLAD] Plik zapisu nie istnieje"));
    }

    @Test
    public void menuKonsolowePozwalaGracTylkoCyframi() {
        SilnikGry silnik = Main.utworzGreStartowa();
        ByteArrayOutputStream bufor = new ByteArrayOutputStream();
        PrintStream wyjscie = new PrintStream(bufor, true, StandardCharsets.UTF_8);
        WidokKonsolowy widok = new WidokKonsolowy(silnik, wyjscie, false);
        Path plikZapisu = katalogTymczasowy.getRoot().toPath().resolve("menu_zapis.json");
        KontrolerGry kontroler = new KontrolerGry(
                silnik,
                widok,
                new StanGryZapisJson(plikZapisu),
                new WatekTuryAI(silnik, new ProstaStrategiaAI())
        );

        // 3->1 (wybierz Rolnictwo), 1->2->1 (ruch/atak ZWI-2 na pierwszy cel), 4 (koniec tury + AI), 0 (wyjscie)
        String wejscieGracza = "3\n1\n1\n2\n1\n4\n0\n";
        MenuKonsolowe menu = new MenuKonsolowe(kontroler, new java.util.Scanner(wejscieGracza), wyjscie);
        menu.uruchom();

        assertEquals(2, kontroler.getSilnikGry().getNumerTury());
        assertNotNull(kontroler.getSilnikGry().getAktywnyGracz().getAktywneBadanie());
        assertEquals(DrzewkoTechnologii.KOD_ROLNICTWO,
                kontroler.getSilnikGry().getAktywnyGracz().getAktywneBadanie().getKod());
        assertTrue(Files.exists(plikZapisu));
        String wyjscieTekst = bufor.toString(StandardCharsets.UTF_8);
        assertTrue(wyjscieTekst.contains("Dziennik zdarzen:"));
        assertTrue(wyjscieTekst.contains("zaatakowal") || wyjscieTekst.contains("przesunal sie"));
    }
}
