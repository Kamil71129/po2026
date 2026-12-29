package gra.widok;

import gra.model.DrzewkoTechnologii;
import gra.model.Gracz;
import gra.model.Heks;
import gra.model.Jednostka;
import gra.model.Lucznik;
import gra.model.Osada;
import gra.model.Osadnik;
import gra.model.SilnikGry;
import gra.model.Technologia;
import gra.model.TypJednostki;
import gra.model.TypZasobu;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Locale;

public class MenuKonsolowe {
    private static final List<String> DOMYSLNE_BUDYNKI = List.of("Spichlerz", "Biblioteka", "Koszary", "Targowisko");

    private final KontrolerGry kontroler;
    private final Scanner wejscie;
    private final PrintStream wyjscie;

    public MenuKonsolowe(KontrolerGry kontroler, Scanner wejscie, PrintStream wyjscie) {
        if (kontroler == null || wejscie == null) {
            throw new IllegalArgumentException("Kontroler i scanner nie moga byc puste.");
        }
        this.kontroler = kontroler;
        this.wejscie = wejscie;
        this.wyjscie = wyjscie == null ? System.out : wyjscie;
    }

    public void uruchom() {
        kontroler.getWidokGry().wyswietlKomunikat("Witaj w Grze Strategicznej 4X! Sterujesz numerami z menu.");
        kontroler.getWidokGry().wyswietlStanGry();

        boolean dziala = true;
        while (dziala) {
            wyswietlMenuGlowne();
            wyjscie.print("Wybor> ");
            if (!wejscie.hasNextLine()) {
                break;
            }
            String linia = wejscie.nextLine().trim();
            if (linia.isEmpty()) {
                continue;
            }

            switch (linia) {
                case "1" -> obsluzRuchLubAtak();
                case "2" -> obsluzOsady();
                case "3" -> obsluzBadania();
                case "4" -> kontroler.zakonczTure();
                case "5" -> obsluzZapisLubWczytanie();
                case "6" -> obsluzLeczenie();
                case "0" -> {
                    kontroler.getWidokGry().wyswietlKomunikat("Dziekujemy za gre!");
                    dziala = false;
                }
                default -> dziala = kontroler.przetworzKomende(linia);
            }
        }
    }

    private void wyswietlMenuGlowne() {
        wyjscie.println();
        wyjscie.println("Co chcesz zrobic?");
        wyjscie.println("  [1] Ruch / Atak jednostka");
        wyjscie.println("  [2] Osady (rozbudowa / rekrutacja / budynki / nowa osada)");
        wyjscie.println("  [3] Badania (drzewko technologii)");
        wyjscie.println("  [4] Zakoncz ture");
        wyjscie.println("  [5] Zapisz / Wczytaj gre");
        wyjscie.printf("  [6] Ulecz jednostke (%d Zywn -> +%d HP)%n",
                SilnikGry.KOSZT_LECZENIA_ZYWNOSC, SilnikGry.PUNKTY_LECZENIA);
        wyjscie.println("  [0] Wyjscie");
    }

    private void obsluzRuchLubAtak() {
        SilnikGry silnik = kontroler.getSilnikGry();
        Gracz gracz = silnik.getAktywnyGracz();
        List<Jednostka> jednostki = new ArrayList<>();
        for (Jednostka jednostka : gracz.getJednostki()) {
            if (jednostka.czyZyje() && jednostka.getPozycja() != null) {
                jednostki.add(jednostka);
            }
        }

        if (jednostki.isEmpty()) {
            kontroler.getWidokGry().wyswietlBlad("Nie masz zadnych aktywnych jednostek.");
            return;
        }

        wyjscie.println();
        wyjscie.println("Wybierz jednostke:");
        for (int i = 0; i < jednostki.size(); i++) {
            Jednostka jednostka = jednostki.get(i);
            Heks polozenie = jednostka.getPozycja();
            wyjscie.printf("  [%d] %s (%s) na (%d,%d) | HP: %d | Ruch: %d/%d%n",
                    i + 1, jednostka.getIdentyfikator(), jednostka.getNazwa(),
                    polozenie.getWspolrzednaQ(), polozenie.getWspolrzednaR(),
                    jednostka.getPunktyZycia(), jednostka.getPozostalyRuch(), jednostka.getZasiegRuchu());
        }
        wyjscie.println("  [0] Powrot");

        int indeksJednostki = wczytajNumer(0, jednostki.size());
        if (indeksJednostki <= 0) {
            return;
        }

        Jednostka wybrana = jednostki.get(indeksJednostki - 1);
        List<CelRuchu> cele = znajdzDostepneCele(silnik, gracz, wybrana);
        if (cele.isEmpty()) {
            kontroler.getWidokGry().wyswietlKomunikat("Jednostka " + wybrana.getIdentyfikator()
                    + " nie ma juz dostepnych ruchow ani celow w tej turze.");
            return;
        }

        wyjscie.println();
        wyjscie.println("Wybierz cel dla " + wybrana.getIdentyfikator() + " (" + wybrana.getNazwa() + "):");
        for (int i = 0; i < cele.size(); i++) {
            CelRuchu cel = cele.get(i);
            String nazwaTerenu = cel.heks.isOdkryty() ? cel.heks.getTeren().name() : "???";
            wyjscie.printf("  [%d] (%d,%d) %-7s - %s%n",
                    i + 1,
                    cel.heks.getWspolrzednaQ(),
                    cel.heks.getWspolrzednaR(),
                    nazwaTerenu,
                    cel.opis);
        }
        wyjscie.println("  [0] Powrot");

        int indeksCelu = wczytajNumer(0, cele.size());
        if (indeksCelu <= 0) {
            return;
        }

        Heks docelowy = cele.get(indeksCelu - 1).heks;
        kontroler.wykonajRuchLubAtak(
                wybrana.getIdentyfikator(),
                docelowy.getWspolrzednaQ(),
                docelowy.getWspolrzednaR()
        );
    }

    private void obsluzOsady() {
        wyjscie.println();
        wyjscie.println("Zarzadzanie osadami:");
        wyjscie.println("  [1] Rozbuduj osade");
        wyjscie.println("  [2] Zrekrutuj jednostke");
        wyjscie.println("  [3] Zbuduj budynek (12 Prod, 8 Zlota)");
        wyjscie.println("  [4] Zaloz nowa osade (Osadnikiem)");
        wyjscie.println("  [0] Powrot");

        int wybor = wczytajNumer(0, 4);
        switch (wybor) {
            case 1 -> {
                Osada osada = wybierzOsade();
                if (osada != null) {
                    kontroler.rozbudujOsade(osada.getNazwa());
                }
            }
            case 2 -> obsluzRekrutacje();
            case 3 -> obsluzBudoweBudynku();
            case 4 -> obsluzZalozenieOsady();
            default -> {
            }
        }
    }

    private void obsluzRekrutacje() {
        Osada osada = wybierzOsade();
        if (osada == null) {
            return;
        }
        Gracz gracz = kontroler.getSilnikGry().getAktywnyGracz();
        TypJednostki[] typy = TypJednostki.values();

        wyjscie.println();
        wyjscie.println("Wybierz jednostke do rekrutacji w " + osada.getNazwa() + ":");
        for (int i = 0; i < typy.length; i++) {
            TypJednostki typ = typy[i];
            Map<TypZasobu, Integer> koszt = typ.getKosztRekrutacji();
            String wymaganie = "";
            if (typ.getWymaganaTechnologia() != null && !gracz.czyZbadanoTechnologie(typ.getWymaganaTechnologia())) {
                wymaganie = " [wymaga: " + typ.getWymaganaTechnologia() + "]";
            }
            int kosztProd = koszt.getOrDefault(TypZasobu.PRODUKCJA, 0);
            int kosztZlota = koszt.getOrDefault(TypZasobu.ZLOTO, 0);
            int kosztZywn = koszt.getOrDefault(TypZasobu.ZYWNOSC, 0);
            String opisKosztu = kosztZywn > 0
                    ? kosztProd + " Prod, " + kosztZywn + " Zywn"
                    : kosztProd + " Prod, " + kosztZlota + " Zlota";
            wyjscie.printf("  [%d] %-10s (Koszt: %s)%s%n", i + 1, typ.name(), opisKosztu, wymaganie);
        }
        wyjscie.println("  [0] Powrot");

        int wybor = wczytajNumer(0, typy.length);
        if (wybor > 0) {
            kontroler.rekrutujJednostke(osada.getNazwa(), typy[wybor - 1]);
        }
    }

    private void obsluzBudoweBudynku() {
        Osada osada = wybierzOsade();
        if (osada == null) {
            return;
        }

        wyjscie.println();
        wyjscie.println("Wybierz budynek dla " + osada.getNazwa() + " (12 Prod, 8 Zlota):");
        for (int i = 0; i < DOMYSLNE_BUDYNKI.size(); i++) {
            String nazwa = DOMYSLNE_BUDYNKI.get(i);
            String status = osada.getBudynki().contains(nazwa) ? " [juz istnieje]" : "";
            wyjscie.printf("  [%d] %-12s (%s)%s%n", i + 1, nazwa, opisEfektuBudynku(nazwa), status);
        }
        wyjscie.println("  [0] Powrot");

        int wybor = wczytajNumer(0, DOMYSLNE_BUDYNKI.size());
        if (wybor > 0) {
            kontroler.zbudujBudynek(osada.getNazwa(), DOMYSLNE_BUDYNKI.get(wybor - 1));
        }
    }

    private void obsluzZalozenieOsady() {
        Gracz gracz = kontroler.getSilnikGry().getAktywnyGracz();
        List<Osadnik> osadnicy = new ArrayList<>();
        for (Jednostka jednostka : gracz.getJednostki()) {
            if (jednostka instanceof Osadnik osadnik && jednostka.czyZyje() && jednostka.getPozycja() != null) {
                osadnicy.add(osadnik);
            }
        }
        if (osadnicy.isEmpty()) {
            kontroler.getWidokGry().wyswietlBlad("Nie posiadasz zadnego Osadnika.");
            return;
        }

        Osadnik wybrany;
        if (osadnicy.size() == 1) {
            wybrany = osadnicy.get(0);
        } else {
            wyjscie.println("Wybierz Osadnika:");
            for (int i = 0; i < osadnicy.size(); i++) {
                Heks pozycja = osadnicy.get(i).getPozycja();
                wyjscie.printf("  [%d] %s na (%d,%d)%n", i + 1, osadnicy.get(i).getIdentyfikator(),
                        pozycja.getWspolrzednaQ(), pozycja.getWspolrzednaR());
            }
            wyjscie.println("  [0] Powrot");
            int wybor = wczytajNumer(0, osadnicy.size());
            if (wybor <= 0) {
                return;
            }
            wybrany = osadnicy.get(wybor - 1);
        }

        wyjscie.print("Podaj nazwe nowej osady (1 slowo, Enter = 'Osada-" + (gracz.getOsady().size() + 1) + "'): ");
        if (!wejscie.hasNextLine()) {
            return;
        }
        String nazwa = wejscie.nextLine().trim();
        if (nazwa.isEmpty()) {
            nazwa = "Osada-" + (gracz.getOsady().size() + 1);
        } else if (nazwa.matches(".*\\s.*")) {
            kontroler.getWidokGry().wyswietlBlad("Nazwa osady nie moze zawierac spacji.");
            return;
        }
        kontroler.zalozOsade(wybrany.getIdentyfikator(), nazwa);
    }

    private void obsluzBadania() {
        SilnikGry silnik = kontroler.getSilnikGry();
        Gracz gracz = silnik.getAktywnyGracz();
        DrzewkoTechnologii drzewko = silnik.getDrzewkoTechnologii();

        kontroler.getWidokGry().wyswietlDrzewkoTechnologii();
        List<Technologia> dostepne = drzewko.pobierzDostepneDoBadania(gracz);
        if (dostepne.isEmpty()) {
            kontroler.getWidokGry().wyswietlKomunikat("Wszystkie technologie zostaly juz zbadane!");
            return;
        }

        wyjscie.println();
        wyjscie.println("Wybierz technologie do badania:");
        for (int i = 0; i < dostepne.size(); i++) {
            Technologia technologia = dostepne.get(i);
            wyjscie.printf("  [%d] %s (Koszt: %d) - %s%n",
                    i + 1, technologia.getNazwa(), technologia.getKosztNauki(), drzewko.pobierzOpisEfektu(technologia.getKod()));
        }
        wyjscie.println("  [0] Powrot");

        int wybor = wczytajNumer(0, dostepne.size());
        if (wybor > 0) {
            kontroler.rozpocznijBadanie(dostepne.get(wybor - 1).getKod());
        }
    }

    private void obsluzZapisLubWczytanie() {
        wyjscie.println();
        wyjscie.println("Zapis i wczytywanie:");
        wyjscie.println("  [1] Zapisz stan gry (JSON)");
        wyjscie.println("  [2] Wczytaj stan gry (JSON)");
        wyjscie.println("  [0] Powrot");

        int wybor = wczytajNumer(0, 2);
        if (wybor == 1) {
            kontroler.zapiszStanGry();
        } else if (wybor == 2) {
            kontroler.wczytajStanGry();
        }
    }

    private Osada wybierzOsade() {
        List<Osada> osady = kontroler.getSilnikGry().getAktywnyGracz().getOsady();
        if (osady.isEmpty()) {
            kontroler.getWidokGry().wyswietlBlad("Nie posiadasz zadnej osady.");
            return null;
        }
        if (osady.size() == 1) {
            return osady.get(0);
        }
        wyjscie.println("Wybierz osade:");
        for (int i = 0; i < osady.size(); i++) {
            Osada osada = osady.get(i);
            wyjscie.printf("  [%d] %s (Poz %d)%n", i + 1, osada.getNazwa(), osada.getPoziom());
        }
        wyjscie.println("  [0] Powrot");
        int wybor = wczytajNumer(0, osady.size());
        return wybor <= 0 ? null : osady.get(wybor - 1);
    }

    private List<CelRuchu> znajdzDostepneCele(SilnikGry silnik, Gracz gracz, Jednostka jednostka) {
        List<CelRuchu> cele = new ArrayList<>();
        Heks start = jednostka.getPozycja();

        for (Heks heks : silnik.getMapa().getHeksy().values()) {
            if (heks.equals(start)) {
                continue;
            }
            Jednostka naHeksie = heks.getJednostka();
            int odleglosc = start.obliczOdlegloscDo(heks);

            if (naHeksie == null) {
                int koszt = silnik.obliczKosztRuchu(jednostka, heks, false);
                if (koszt <= jednostka.getPozostalyRuch()) {
                    boolean wrogaOsada = heks.isOdkryty() && czyJestWrogaOsada(silnik, gracz, heks);
                    String opis;
                    if (wrogaOsada) {
                        opis = "PRZEJECIE WROGIEJ OSADY! (koszt: " + koszt + ")";
                    } else if (!heks.isOdkryty()) {
                        opis = "eksploracja (mgla wojny, koszt: " + koszt + ")";
                    } else {
                        opis = "ruch (koszt: " + koszt + ")";
                    }
                    cele.add(new CelRuchu(heks, opis, wrogaOsada ? 0 : 2, koszt));
                }
            } else if (!gracz.getJednostki().contains(naHeksie) && naHeksie.czyZyje()) {
                boolean wZasieguAtaku = (jednostka instanceof Lucznik lucznik)
                        ? (odleglosc >= 1 && odleglosc <= lucznik.getZasiegAtaku())
                        : (odleglosc == 1 && silnik.obliczKosztRuchu(jednostka, heks, true) <= jednostka.getPozostalyRuch());
                if (wZasieguAtaku && heks.isOdkryty()) {
                    String opis = "ATAK na " + naHeksie.getIdentyfikator()
                            + " (" + naHeksie.getNazwa() + ", HP: " + naHeksie.getPunktyZycia() + ")";
                    cele.add(new CelRuchu(heks, opis, 1, odleglosc));
                } else if (wZasieguAtaku) {
                    cele.add(new CelRuchu(heks, "eksploracja (mgla wojny)", 2, odleglosc));
                }
            }
        }

        cele.sort(Comparator.comparingInt((CelRuchu c) -> c.priorytet)
                .thenComparingInt(c -> c.odleglosc)
                .thenComparingInt(c -> c.heks.getWspolrzednaQ())
                .thenComparingInt(c -> c.heks.getWspolrzednaR()));
        return cele;
    }

    private boolean czyJestWrogaOsada(SilnikGry silnik, Gracz gracz, Heks heks) {
        for (Gracz inny : silnik.getGracze()) {
            if (inny == gracz) {
                continue;
            }
            for (Osada osada : inny.getOsady()) {
                if (osada.getPolozenie().equals(heks)) {
                    return true;
                }
            }
        }
        return false;
    }

    private int wczytajNumer(int min, int max) {
        wyjscie.print("Numer (" + min + "-" + max + ")> ");
        if (!wejscie.hasNextLine()) {
            return -1;
        }
        String tekst = wejscie.nextLine().trim();
        try {
            int wartosc = Integer.parseInt(tekst);
            if (wartosc < min || wartosc > max) {
                kontroler.getWidokGry().wyswietlBlad("Podaj liczbe z zakresu " + min + ".." + max + ".");
                return -1;
            }
            return wartosc;
        } catch (NumberFormatException e) {
            kontroler.getWidokGry().wyswietlBlad("To nie jest poprawny numer.");
            return -1;
        }
    }

    private record CelRuchu(Heks heks, String opis, int priorytet, int odleglosc) {
    }

    private void obsluzLeczenie() {
        Gracz gracz = kontroler.getSilnikGry().getAktywnyGracz();
        List<Jednostka> ranne = new ArrayList<>();
        for (Jednostka jednostka : gracz.getJednostki()) {
            if (jednostka.czyZyje() && jednostka.getPunktyZycia() < jednostka.getMaksymalnePunktyZycia()) {
                ranne.add(jednostka);
            }
        }
        if (ranne.isEmpty()) {
            kontroler.getWidokGry().wyswietlKomunikat("Wszystkie Twoje jednostki maja pelne zdrowie.");
            return;
        }

        wyjscie.println();
        wyjscie.println("Wybierz ranna jednostke do leczenia (10 Zywn -> +30 HP):");
        for (int i = 0; i < ranne.size(); i++) {
            Jednostka jednostka = ranne.get(i);
            wyjscie.printf("  [%d] %s (%s) | HP: %d/%d%n",
                    i + 1, jednostka.getIdentyfikator(), jednostka.getNazwa(),
                    jednostka.getPunktyZycia(), jednostka.getMaksymalnePunktyZycia());
        }
        wyjscie.println("  [0] Powrot");

        int wybor = wczytajNumer(0, ranne.size());
        if (wybor > 0) {
            kontroler.uleczJednostke(ranne.get(wybor - 1).getIdentyfikator());
        }
    }

    private String opisEfektuBudynku(String nazwaBudynku) {
        return switch (nazwaBudynku.trim().toLowerCase(Locale.ROOT)) {
            case "spichlerz" -> "+4 Zywnosci/ture";
            case "biblioteka" -> "+3 Nauki/ture";
            case "koszary" -> "+4 Produkcji/ture";
            case "targowisko" -> "+4 Zlota/ture";
            default -> "+2 Produkcji, +1 Nauki/ture";
        };
    }
}
