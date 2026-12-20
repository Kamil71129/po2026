package gra.widok;

import gra.model.Gracz;
import gra.model.Jednostka;
import gra.model.NiedozwolonyRuchException;
import gra.model.Osada;
import gra.model.ProstaStrategiaAI;
import gra.model.SilnikGry;
import gra.model.StrategiaAI;
import gra.model.TypJednostki;
import gra.model.WatekTuryAI;
import gra.persystencja.BladPersystencjiException;
import gra.persystencja.RepozytoriumStanuGry;

import java.util.Locale;

public class KontrolerGry {
    private SilnikGry silnikGry;
    private final WidokGry widokGry;
    private final RepozytoriumStanuGry repozytoriumStanuGry;
    private final StrategiaAI strategiaAI;
    private WatekTuryAI watekTuryAI;

    public KontrolerGry(
            SilnikGry silnikGry,
            WidokGry widokGry,
            RepozytoriumStanuGry repozytoriumStanuGry,
            WatekTuryAI watekTuryAI
    ) {
        if (silnikGry == null || widokGry == null || repozytoriumStanuGry == null) {
            throw new IllegalArgumentException("Silnik, widok i repozytorium nie moga byc puste.");
        }
        this.silnikGry = silnikGry;
        this.widokGry = widokGry;
        this.repozytoriumStanuGry = repozytoriumStanuGry;
        this.strategiaAI = watekTuryAI != null ? watekTuryAI.getStrategiaAI() : new ProstaStrategiaAI();
        this.watekTuryAI = watekTuryAI != null ? watekTuryAI : new WatekTuryAI(silnikGry, this.strategiaAI);
        this.silnikGry.zarejestrujObserwatora(this.widokGry);
    }

    public SilnikGry getSilnikGry() {
        return silnikGry;
    }

    public WidokGry getWidokGry() {
        return widokGry;
    }

    public void wykonajRuchLubAtak(String identyfikatorJednostki, int wspolrzednaQ, int wspolrzednaR) {
        try {
            silnikGry.wykonajRuchLubAtak(identyfikatorJednostki, wspolrzednaQ, wspolrzednaR);
            widokGry.wyswietlStanGry();
        } catch (NiedozwolonyRuchException e) {
            widokGry.wyswietlBlad(e.getMessage());
        }
    }

    public void zalozOsade(String identyfikatorOsadnika, String nazwaOsady) {
        try {
            Osada osada = silnikGry.zalozOsade(identyfikatorOsadnika, nazwaOsady);
            widokGry.wyswietlKomunikat("Zalozono nowa osade: " + osada.getNazwa());
            widokGry.wyswietlStanGry();
        } catch (NiedozwolonyRuchException | IllegalArgumentException e) {
            widokGry.wyswietlBlad(e.getMessage());
        }
    }

    public void rozbudujOsade(String nazwaOsady) {
        try {
            silnikGry.rozbudujOsade(nazwaOsady);
            widokGry.wyswietlKomunikat("Rozbudowano osade: " + nazwaOsady);
            widokGry.wyswietlStanGry();
        } catch (NiedozwolonyRuchException e) {
            widokGry.wyswietlBlad(e.getMessage());
        }
    }

    public void zbudujBudynek(String nazwaOsady, String nazwaBudynku) {
        try {
            silnikGry.zbudujBudynek(nazwaOsady, nazwaBudynku);
            widokGry.wyswietlKomunikat("Zbudowano '" + nazwaBudynku + "' w osadzie " + nazwaOsady);
            widokGry.wyswietlStanGry();
        } catch (NiedozwolonyRuchException e) {
            widokGry.wyswietlBlad(e.getMessage());
        }
    }

    public void rekrutujJednostke(String nazwaOsady, TypJednostki typJednostki) {
        try {
            Jednostka jednostka = silnikGry.rekrutujJednostke(nazwaOsady, typJednostki);
            widokGry.wyswietlKomunikat("Zrekrutowano jednostke: " + jednostka.getNazwa()
                    + " (" + jednostka.getIdentyfikator() + ")");
            widokGry.wyswietlStanGry();
        } catch (NiedozwolonyRuchException e) {
            widokGry.wyswietlBlad(e.getMessage());
        }
    }

    public void rozpocznijBadanie(String kodTechnologii) {
        try {
            silnikGry.rozpocznijBadanie(kodTechnologii);
            widokGry.wyswietlKomunikat("Rozpoczeto badanie technologii: " + kodTechnologii);
            widokGry.wyswietlStanGry();
        } catch (NiedozwolonyRuchException e) {
            widokGry.wyswietlBlad(e.getMessage());
        }
    }

    public void zakonczTure() {
        try {
            int turaPrzed = silnikGry.getNumerTury();
            boolean czyNowaRunda = silnikGry.zakonczTure();

            if (!silnikGry.czyGraZakonczona()) {
                Gracz nastepnyGracz = silnikGry.getAktywnyGracz();
                if (nastepnyGracz.isSterowanyPrzezAI()) {
                    widokGry.wyswietlKomunikat("Tura przeciwnika AI (" + nastepnyGracz.getNazwa() + ")...");
                    watekTuryAI.uruchomTureAsynchronicznie();
                    watekTuryAI.poczekajNaZakonczenie();
                    if (silnikGry.getNumerTury() > turaPrzed) {
                        czyNowaRunda = true;
                    }
                }
            }

            if (czyNowaRunda) {
                wykonajAutozapis();
            }

            if (silnikGry.czyGraZakonczona()) {
                widokGry.wyswietlKomunikat("Koniec gry! Zwyciezca: " + silnikGry.getZwyciezca().getNazwa());
            } else {
                widokGry.wyswietlKomunikat("Rozpoczeto ture " + silnikGry.getNumerTury()
                        + " (gracz: " + silnikGry.getAktywnyGracz().getNazwa() + ").");
            }
            widokGry.wyswietlStanGry();
        } catch (NiedozwolonyRuchException e) {
            widokGry.wyswietlBlad(e.getMessage());
        }
    }

    public void zapiszStanGry() {
        try {
            repozytoriumStanuGry.zapisz(silnikGry);
            widokGry.wyswietlKomunikat("Zapisano stan gry.");
        } catch (BladPersystencjiException e) {
            widokGry.wyswietlBlad(e.getMessage());
        }
    }

    public void wczytajStanGry() {
        try {
            SilnikGry wczytanySilnik = repozytoriumStanuGry.wczytaj();
            this.silnikGry.wyrejestrujObserwatora(widokGry);
            this.silnikGry = wczytanySilnik;
            this.widokGry.ustawSilnikGry(wczytanySilnik);
            this.silnikGry.zarejestrujObserwatora(widokGry);
            this.watekTuryAI = new WatekTuryAI(wczytanySilnik, this.strategiaAI);
            widokGry.wyswietlKomunikat("Wczytano zapisany stan gry (tura " + wczytanySilnik.getNumerTury() + ").");
            widokGry.wyswietlStanGry();
        } catch (BladPersystencjiException e) {
            widokGry.wyswietlBlad(e.getMessage());
        }
    }

    public boolean przetworzKomende(String linia) {
        if (linia == null || linia.isBlank()) {
            return true;
        }
        String[] czesci = linia.trim().split("\\s+");
        String komenda = czesci[0].toLowerCase(Locale.ROOT);

        switch (komenda) {
            case "mapa", "stan" -> widokGry.wyswietlStanGry();
            case "pomoc", "help" -> widokGry.wyswietlPomoc();
            case "tech", "technologie" -> widokGry.wyswietlDrzewkoTechnologii();
            case "koniec", "tura" -> zakonczTure();
            case "zapisz" -> zapiszStanGry();
            case "wczytaj" -> wczytajStanGry();
            case "wyjscie", "exit", "quit" -> {
                widokGry.wyswietlKomunikat("Dziekujemy za gre!");
                return false;
            }
            case "ruch", "atak" -> {
                if (czesci.length != 4) {
                    widokGry.wyswietlBlad("Uzycie: ruch <ID_jednostki> <q> <r>");
                    return true;
                }
                try {
                    int q = Integer.parseInt(czesci[2]);
                    int r = Integer.parseInt(czesci[3]);
                    wykonajRuchLubAtak(czesci[1].toUpperCase(Locale.ROOT), q, r);
                } catch (NumberFormatException e) {
                    widokGry.wyswietlBlad("Wspolrzedne q i r musza byc liczbami calkowitymi.");
                }
            }
            case "zaloz" -> {
                if (czesci.length != 3) {
                    widokGry.wyswietlBlad("Uzycie: zaloz <ID_osadnika> <nazwa_osady>");
                    return true;
                }
                zalozOsade(czesci[1].toUpperCase(Locale.ROOT), czesci[2]);
            }
            case "rozbuduj" -> {
                if (czesci.length < 2) {
                    widokGry.wyswietlBlad("Uzycie: rozbuduj <nazwa_osady>");
                    return true;
                }
                rozbudujOsade(zlaczArgumenty(czesci, 1));
            }
            case "buduj" -> {
                if (czesci.length < 3) {
                    widokGry.wyswietlBlad("Uzycie: buduj <nazwa_osady> <nazwa_budynku>");
                    return true;
                }
                zbudujBudynek(czesci[1], zlaczArgumenty(czesci, 2));
            }
            case "rekrutuj" -> {
                if (czesci.length != 3) {
                    widokGry.wyswietlBlad("Uzycie: rekrutuj <nazwa_osady> <ZWIADOWCA|WOJOWNIK|OSADNIK|LUCZNIK>");
                    return true;
                }
                try {
                    TypJednostki typ = TypJednostki.valueOf(czesci[2].toUpperCase(Locale.ROOT));
                    rekrutujJednostke(czesci[1], typ);
                } catch (IllegalArgumentException e) {
                    widokGry.wyswietlBlad("Nieznany typ jednostki: " + czesci[2]
                            + ". Dostepne: ZWIADOWCA, WOJOWNIK, OSADNIK, LUCZNIK.");
                }
            }
            case "badaj" -> {
                if (czesci.length != 2) {
                    widokGry.wyswietlBlad("Uzycie: badaj <KOD_TECHNOLOGII> (wpisz 'tech', aby zobaczyc liste)");
                    return true;
                }
                rozpocznijBadanie(czesci[1].toUpperCase(Locale.ROOT));
            }
            case "ulecz" -> {
                if (czesci.length != 2) {
                    widokGry.wyswietlBlad("Uzycie: ulecz <ID_jednostki>");
                    return true;
                }
                uleczJednostke(czesci[1].toUpperCase(Locale.ROOT));
            }
            default -> widokGry.wyswietlBlad("Nieznana komenda: '" + komenda + "'. Wpisz 'pomoc', aby zobaczyc liste.");
        }
        return true;
    }

    private void wykonajAutozapis() {
        try {
            repozytoriumStanuGry.zapisz(silnikGry);
            widokGry.wyswietlKomunikat("Wykonano autozapis po zakonczeniu rundy.");
        } catch (BladPersystencjiException e) {
            widokGry.wyswietlBlad("Autozapis nie powiodl sie: " + e.getMessage());
        }
    }

    private String zlaczArgumenty(String[] czesci, int odIndeksu) {
        StringBuilder sb = new StringBuilder();
        for (int i = odIndeksu; i < czesci.length; i++) {
            if (i > odIndeksu) {
                sb.append(' ');
            }
            sb.append(czesci[i]);
        }
        return sb.toString();
    }

    public void uleczJednostke(String identyfikatorJednostki) {
        try {
            silnikGry.uleczJednostke(identyfikatorJednostki);
            widokGry.wyswietlStanGry();
        } catch (NiedozwolonyRuchException e) {
            widokGry.wyswietlBlad(e.getMessage());
        }
    }
}
