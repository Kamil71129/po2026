package gra.model;


import javax.management.DescriptorRead;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SilnikGry implements Obserwowany {
    private int numerTury;
    private int indeksAktywnegoGracza;
    private int licznikJednostek;
    private Gracz zwyciezca;
    private String powodZwyciestwa;
    private final MapaHeksagonalna mapa;
    private final List<Gracz> gracze;
    private final KalkulatorWalki kalkulatorWalki;
    private final DrzewkoTechnologii drzewkoTechnologii;
    private final Set<String> jednostkiKtoreAtakowaly = new HashSet<>();
    private final List<Obserwator> obserwatorzy = new ArrayList<>();
    private final List<String> ostatnieZdarzenia = new ArrayList<>();
    public static final int KOSZT_LECZENIA_ZYWNOSC = 15;
    public static final int PUNKTY_LECZENIA = 30;

    public SilnikGry(MapaHeksagonalna mapa, List<Gracz> gracze) {
        this(mapa, gracze, 1, 0);
    }

    public SilnikGry(MapaHeksagonalna mapa, List<Gracz> gracze, int numerTury, int indeksAktywnegoGracza) {
        this(mapa, gracze, numerTury, indeksAktywnegoGracza, new DrzewkoTechnologii());
    } //zostawiam pod testy, po wyniesieniu do jsona technologii

    public SilnikGry(
            MapaHeksagonalna mapa,
            List<Gracz> gracze,
            int numerTury,
            int indeksAktywnegoGracza,
            DrzewkoTechnologii drzewkoTechnologii
    ) {
        if (mapa == null) {
            throw new IllegalArgumentException("Mapa nie moze byc pusta.");
        }
        if (gracze == null || gracze.size() < 2) {
            throw new IllegalArgumentException("Gra wymaga co najmniej dwoch graczy.");
        }
        if (numerTury < 1) {
            throw new IllegalArgumentException("Numer tury musi byc dodatni.");
        }
        if (indeksAktywnegoGracza < 0 || indeksAktywnegoGracza >= gracze.size()) {
            throw new IllegalArgumentException("Niepoprawny indeks aktywnego gracza.");
        }
        this.mapa = mapa;
        this.gracze = new ArrayList<>(gracze);
        this.numerTury = numerTury;
        this.indeksAktywnegoGracza = indeksAktywnegoGracza;
        this.kalkulatorWalki = new KalkulatorWalki();
        this.drzewkoTechnologii = (drzewkoTechnologii != null ? drzewkoTechnologii : new DrzewkoTechnologii());
        this.licznikJednostek = policzIstniejaceJednostki() + 1;
    }

    @Override
    public synchronized void zarejestrujObserwatora(Obserwator obserwator) {
        if (obserwator != null && !obserwatorzy.contains(obserwator)) {
            obserwatorzy.add(obserwator);
        }
    }

    @Override
    public synchronized void wyrejestrujObserwatora(Obserwator obserwator) {
        obserwatorzy.remove(obserwator);
    }

    @Override
    public synchronized void powiadomObserwatorow() {
        for (Obserwator obserwator : new ArrayList<>(obserwatorzy)) {
            obserwator.aktualizuj();
        }
    }

    public synchronized void wykonajRuchLubAtak(String identyfikatorJednostki, int wspolrzednaQ, int wspolrzednaR) {
        sprawdzCzyGraTrwa();
        Gracz aktywnyGracz = getAktywnyGracz();
        Jednostka aktywnaJednostka = znajdzJednostkeGracza(aktywnyGracz, identyfikatorJednostki);

        Heks docelowyHeks = mapa.pobierzHeks(wspolrzednaQ, wspolrzednaR);
        if (docelowyHeks == null) {
            throw new NiedozwolonyRuchException("Docelowy heks nie istnieje na mapie.");
        }

        Jednostka jednostkaNaCelu = docelowyHeks.getJednostka();
        int promienWidzenia = okreslPromienWidzenia(aktywnaJednostka);

        if (jednostkaNaCelu == null) {
            List<Heks> sciezka = mapa.znajdzNajkrotszaSciezke(aktywnaJednostka.getPozycja(), docelowyHeks, false);
            if (sciezka.isEmpty()) {
                throw new NiedozwolonyRuchException("Cel znajduje sie poza zasiegiem lub droga jest zablokowana.");
            }
            int kosztRuchu = 0;
            for (Heks krok : sciezka) {
                kosztRuchu += krok.getTeren().getKosztRuchu();
            }
            if (kosztRuchu > aktywnaJednostka.getPozostalyRuch()) {
                throw new NiedozwolonyRuchException("Cel znajduje sie poza zasiegiem lub droga jest zablokowana.");
            }
            aktywnaJednostka.przesunDo(docelowyHeks, kosztRuchu);
            for (Heks krok : sciezka) {
                if (!aktywnyGracz.isSterowanyPrzezAI()) {
                    mapa.odkryjOkolice(krok, promienWidzenia);
                }
                przejmijWrogaOsadeNaHeksie(aktywnyGracz, krok);
            }
            if (!aktywnyGracz.isSterowanyPrzezAI() || docelowyHeks.isOdkryty()) {
                dodajZdarzenie(String.format("[%s] %s (%s) przesunal sie na (%d,%d)",
                        aktywnyGracz.getNazwa(), aktywnaJednostka.getIdentyfikator(), aktywnaJednostka.getNazwa(),
                        docelowyHeks.getWspolrzednaQ(), docelowyHeks.getWspolrzednaR()));
            }
        } else {
            if (czyNalezyDoGracza(aktywnyGracz, jednostkaNaCelu)) {
                throw new NiedozwolonyRuchException("Nie mozna zaatakowac wlasnej jednostki.");
            }
            if (jednostkiKtoreAtakowaly.contains(aktywnaJednostka.getIdentyfikator())) {
                throw new NiedozwolonyRuchException("Ta jednostka juz atakowala w tej turze.");
            }

            boolean atakDystansowy = aktywnaJednostka instanceof Lucznik;
            int kosztDojscia = Integer.MAX_VALUE;
            int odleglosc = aktywnaJednostka.getPozycja().obliczOdlegloscDo(docelowyHeks);
            if (atakDystansowy) {
                Lucznik lucznik = (Lucznik) aktywnaJednostka;
                if (odleglosc <= 0 || odleglosc > lucznik.getZasiegAtaku()) {
                    throw new NiedozwolonyRuchException("Cel jest poza zasiegiem strzalu lucznika.");
                }
            } else {
                if (odleglosc != 1) {
                    throw new NiedozwolonyRuchException("Atak wrecz wymaga bezposredniego sasiedztwa z wrogiem.");
                }
                if (!docelowyHeks.getTeren().isPrzejezdny()) {
                    throw new NiedozwolonyRuchException("Nie mozna zaatakowac wrecz jednostki na nieprzejezdnym terenie.");
                }
                if (aktywnaJednostka.getPozostalyRuch() < 1) {
                    throw new NiedozwolonyRuchException("Brak punktow ruchu na atak wrecz w tej turze.");
                }
                kosztDojscia = Math.min(aktywnaJednostka.getPozostalyRuch(), docelowyHeks.getTeren().getKosztRuchu());
            }

            Gracz obroncaGracz = znajdzWlascicielaJednostki(jednostkaNaCelu);
            int bonusAtaku =  drzewkoTechnologii.obliczBonusAtaku(aktywnyGracz);
            int bonusObrony = drzewkoTechnologii.obliczBonusObrony(obroncaGracz);

            int obrazenia = kalkulatorWalki.obliczObrazenia(
                    aktywnaJednostka,
                    jednostkaNaCelu,
                    docelowyHeks.getTeren(),
                    bonusAtaku,
                    bonusObrony
            );
            jednostkaNaCelu.otrzymajObrazenia(obrazenia);
            jednostkiKtoreAtakowaly.add(aktywnaJednostka.getIdentyfikator());

            if (!jednostkaNaCelu.czyZyje()) {
                dodajZdarzenie(String.format("[%s] %s pokonal %s (zadano %d obr.)!",
                        aktywnyGracz.getNazwa(), aktywnaJednostka.getIdentyfikator(),
                        jednostkaNaCelu.getIdentyfikator(), obrazenia));
                docelowyHeks.usunJednostke();
                if (obroncaGracz != null) {
                    obroncaGracz.usunJednostke(jednostkaNaCelu);
                }
                if (!atakDystansowy) {
                    aktywnaJednostka.przesunDo(docelowyHeks, kosztDojscia);
                    if (!aktywnyGracz.isSterowanyPrzezAI()) {
                        mapa.odkryjOkolice(docelowyHeks, promienWidzenia);
                    }
                    przejmijWrogaOsadeNaHeksie(aktywnyGracz, docelowyHeks);
                }
                sprawdzZwyciestwoMilitarne();
            } else {
                dodajZdarzenie(String.format("[%s] %s zaatakowal %s za %d obr. (zostalo %d HP)",
                        aktywnyGracz.getNazwa(), aktywnaJednostka.getIdentyfikator(),
                        jednostkaNaCelu.getIdentyfikator(), obrazenia, jednostkaNaCelu.getPunktyZycia()));
            }
        }

        powiadomObserwatorow();
    }

    public synchronized Osada zalozOsade(String identyfikatorOsadnika, String nazwaOsady) {
        sprawdzCzyGraTrwa();
        Gracz aktywnyGracz = getAktywnyGracz();
        Jednostka jednostka = znajdzJednostkeGracza(aktywnyGracz, identyfikatorOsadnika);
        if (!(jednostka instanceof Osadnik osadnik)) {
            throw new NiedozwolonyRuchException("Tylko jednostka typu Osadnik moze zalozyc osade.");
        }
        Heks pozycja = osadnik.getPozycja();
        if (pozycja == null) {
            throw new NiedozwolonyRuchException("Osadnik nie ma pozycji na mapie.");
        }
        if (znajdzOsadeNaHeksie(pozycja) != null) {
            throw new NiedozwolonyRuchException("Na tym heksie znajduje sie juz osada.");
        }

        Osada nowaOsada = osadnik.zalozOsade(nazwaOsady);
        aktywnyGracz.usunJednostke(osadnik);
        aktywnyGracz.dodajOsade(nowaOsada);
        if (!aktywnyGracz.isSterowanyPrzezAI()) {
            mapa.odkryjOkolice(pozycja, 2);
        }
        dodajZdarzenie(String.format("[%s] Zalozono osade %s na (%d,%d)",
                aktywnyGracz.getNazwa(), nowaOsada.getNazwa(), pozycja.getWspolrzednaQ(), pozycja.getWspolrzednaR()));
        powiadomObserwatorow();
        return nowaOsada;
    }

    public synchronized void rozbudujOsade(String nazwaOsady) {
        sprawdzCzyGraTrwa();
        Gracz aktywnyGracz = getAktywnyGracz();
        Osada osada = znajdzOsadeGracza(aktywnyGracz, nazwaOsady);
        Map<TypZasobu, Integer> koszt = osada.obliczKosztRozbudowy();

        aktywnyGracz.zuzyjZasoby(koszt);
        osada.rozbuduj();
        dodajZdarzenie(String.format("[%s] Rozbudowano osade %s do poziomu %d",
                aktywnyGracz.getNazwa(), osada.getNazwa(), osada.getPoziom()));
        powiadomObserwatorow();
    }

    public synchronized void zbudujBudynek(String nazwaOsady, String nazwaBudynku) {
        sprawdzCzyGraTrwa();
        if (nazwaBudynku == null || nazwaBudynku.isBlank()) {
            throw new NiedozwolonyRuchException("Nazwa budynku nie moze byc pusta.");
        }
        Gracz aktywnyGracz = getAktywnyGracz();
        Osada osada = znajdzOsadeGracza(aktywnyGracz, nazwaOsady);
        if (osada.getBudynki().contains(nazwaBudynku)) {
            throw new NiedozwolonyRuchException("Osada " + osada.getNazwa() + " posiada juz budynek: " + nazwaBudynku);
        }

        aktywnyGracz.zuzyjZasoby(osada.obliczKosztBudynku());
        osada.dodajBudynek(nazwaBudynku);
        dodajZdarzenie(String.format("[%s] Zbudowano '%s' w osadzie %s",
                aktywnyGracz.getNazwa(), nazwaBudynku, osada.getNazwa()));
        powiadomObserwatorow();
    }

    public synchronized Jednostka rekrutujJednostke(String nazwaOsady, TypJednostki typJednostki) {
        sprawdzCzyGraTrwa();
        if (typJednostki == null) {
            throw new NiedozwolonyRuchException("Typ jednostki nie moze byc pusty.");
        }
        Gracz aktywnyGracz = getAktywnyGracz();
        Osada osada = znajdzOsadeGracza(aktywnyGracz, nazwaOsady);

        String wymaganaTech = typJednostki.getWymaganaTechnologia();
        if (wymaganaTech != null && !aktywnyGracz.czyZbadanoTechnologie(wymaganaTech)) {
            throw new NiedozwolonyRuchException(
                    "Rekrutacja jednostki " + typJednostki + " wymaga zbadania technologii: " + wymaganaTech
            );
        }

        Heks miejsceRekrutacji = znajdzWolnyHeksPrzyOsadzie(osada);
        if (miejsceRekrutacji == null) {
            throw new NiedozwolonyRuchException("Brak wolnego pola w poblizu osady " + osada.getNazwa() + ".");
        }

        aktywnyGracz.zuzyjZasoby(typJednostki.getKosztRekrutacji());
        String identyfikator = generujIdentyfikatorJednostki(typJednostki);
        Jednostka nowaJednostka = FabrykaJednostek.utworzJednostke(typJednostki, identyfikator, miejsceRekrutacji);
        aktywnyGracz.dodajJednostke(nowaJednostka);
        if (!aktywnyGracz.isSterowanyPrzezAI()) {
            mapa.odkryjOkolice(miejsceRekrutacji, okreslPromienWidzenia(nowaJednostka));
        }
        dodajZdarzenie(String.format("[%s] Zrekrutowano %s (%s) w osadzie %s",
                aktywnyGracz.getNazwa(), nowaJednostka.getNazwa(), nowaJednostka.getIdentyfikator(), osada.getNazwa()));
        powiadomObserwatorow();
        return nowaJednostka;
    }

    public synchronized void rozpocznijBadanie(String kodTechnologii) {
        sprawdzCzyGraTrwa();
        Gracz aktywnyGracz = getAktywnyGracz();
        Technologia technologia = drzewkoTechnologii.utworzTechnologie(kodTechnologii);
        aktywnyGracz.ustawAktywneBadanie(technologia);
        dodajZdarzenie(String.format("[%s] Rozpoczeto badanie: %s",
                aktywnyGracz.getNazwa(), technologia.getNazwa()));
        powiadomObserwatorow();
    }

    public synchronized boolean zakonczTure() {
        sprawdzCzyGraTrwa();
        Gracz aktywnyGracz = getAktywnyGracz();

        for (Osada osada : aktywnyGracz.getOsady()) {
            Map<TypZasobu, Integer> przychod = obliczPrzychodOsadyZTechnologiami(aktywnyGracz, osada);
            aktywnyGracz.dodajZasoby(przychod);
        }

        Technologia badaniePrzed = aktywnyGracz.getAktywneBadanie();
        aktywnyGracz.wykonajPostepBadan();
        if (badaniePrzed != null && badaniePrzed.czyZbadana()) {
            dodajZdarzenie(String.format("[%s] Ukonczono badanie technologii: %s!",
                    aktywnyGracz.getNazwa(), badaniePrzed.getNazwa()));
        }
        aktywnyGracz.odnowPunktyRuchuJednostek();

        if (drzewkoTechnologii.czyZbadanoWszystkie(aktywnyGracz)) {
            zwyciezca = aktywnyGracz;
            powodZwyciestwa = "Zwyciestwo naukowe (zbadano cale drzewko technologii)";
        }

        int poprzedniaTura = numerTury;
        jednostkiKtoreAtakowaly.clear();
        if (!czyGraZakonczona()) {
            przejdzDoKolejnegoGracza();
        }
        powiadomObserwatorow();

        return numerTury > poprzedniaTura;
    }

    public synchronized void przejdzDoKolejnegoGracza() {
        indeksAktywnegoGracza = (indeksAktywnegoGracza + 1) % gracze.size();
        if (indeksAktywnegoGracza == 0) {
            numerTury++;
        }
    }

    public synchronized void wykonajZsynchronizowanaAkcjeAI(StrategiaAI strategiaAI) {
        if (strategiaAI == null) {
            throw new IllegalArgumentException("Strategia AI nie moze byc pusta.");
        }
        if (czyGraZakonczona()) {
            return;
        }
        Gracz aktywnyGracz = getAktywnyGracz();
        if (aktywnyGracz.isSterowanyPrzezAI()) {
            strategiaAI.wykonajDecyzje(this, aktywnyGracz);
        }
    }

    public synchronized int getNumerTury() {
        return numerTury;
    }

    public synchronized int getIndeksAktywnegoGracza() {
        return indeksAktywnegoGracza;
    }

    public synchronized Gracz getAktywnyGracz() {
        return gracze.get(indeksAktywnegoGracza);
    }

    public MapaHeksagonalna getMapa() {
        return mapa;
    }

    public List<Gracz> getGracze() {
        return Collections.unmodifiableList(gracze);
    }

    public DrzewkoTechnologii getDrzewkoTechnologii() {
        return drzewkoTechnologii;
    }

    public synchronized boolean czyGraZakonczona() {
        return zwyciezca != null;
    }

    public synchronized Gracz getZwyciezca() {
        return zwyciezca;
    }

    public synchronized String getPowodZwyciestwa() {
        return powodZwyciestwa;
    }

    public synchronized List<String> getOstatnieZdarzenia() {
        return Collections.unmodifiableList(new ArrayList<>(ostatnieZdarzenia));
    }

    public synchronized int obliczKosztRuchu(Jednostka jednostka, Heks docelowyHeks, boolean pozwolNaZajetyCel) {
        if (jednostka == null || jednostka.getPozycja() == null) {
            return Integer.MAX_VALUE;
        }
        return mapa.obliczKosztSciezki(jednostka.getPozycja(), docelowyHeks, pozwolNaZajetyCel);
    }

    public synchronized List<String> pobierzIOczyscZdarzenia() {
        List<String> kopia = new ArrayList<>(ostatnieZdarzenia);
        ostatnieZdarzenia.clear();
        return kopia;
    }

    private void dodajZdarzenie(String opis) {
        if (opis != null && !opis.isBlank()) {
            ostatnieZdarzenia.add(opis);
        }
    }

    private void sprawdzCzyGraTrwa() {
        if (czyGraZakonczona()) {
            throw new NiedozwolonyRuchException("Gra zostala juz zakonczona. Zwyciezca: " + zwyciezca.getNazwa());
        }
    }

    private Map<TypZasobu, Integer> obliczPrzychodOsadyZTechnologiami(Gracz gracz, Osada osada) {
        Map<TypZasobu, Integer> przychod = new EnumMap<>(osada.obliczPrzychod());
        for (Map.Entry<TypZasobu, Integer> wpis : drzewkoTechnologii.obliczBonusyPrzychodu(gracz).entrySet()) {
            przychod.merge(wpis.getKey(), wpis.getValue(), Integer::sum);
        }
        return przychod;
    }

    private void przejmijWrogaOsadeNaHeksie(Gracz nowyWlasciciel, Heks heks) {
        for (Gracz innyGracz : gracze) {
            if (innyGracz == nowyWlasciciel) {
                continue;
            }
            for (Osada osada : new ArrayList<>(innyGracz.getOsady())) {
                if (osada.getPolozenie().equals(heks)) {
                    innyGracz.usunOsade(osada);
                    nowyWlasciciel.dodajOsade(osada);
                    dodajZdarzenie(String.format("[%s] Przejeto wroga osade %s (od %s)!",
                            nowyWlasciciel.getNazwa(), osada.getNazwa(), innyGracz.getNazwa()));
                    sprawdzZwyciestwoMilitarne();
                    return;
                }
            }
        }
    }

    private void sprawdzZwyciestwoMilitarne() {
        if (czyGraZakonczona()) {
            return;
        }
        List<Gracz> aktywniGracze = new ArrayList<>();
        for (Gracz gracz : gracze) {
            if (gracz.maAktywneSily()) {
                aktywniGracze.add(gracz);
            }
        }
        if (aktywniGracze.size() == 1) {
            zwyciezca = aktywniGracze.get(0);
            powodZwyciestwa = "Zwyciestwo militarne (eliminacja sil przeciwnika)";
        }
    }

    private Jednostka znajdzJednostkeGracza(Gracz gracz, String identyfikator) {
        if (identyfikator == null || identyfikator.isBlank()) {
            throw new NiedozwolonyRuchException("Identyfikator jednostki nie moze byc pusty.");
        }
        for (Jednostka jednostka : gracz.getJednostki()) {
            if (jednostka.getIdentyfikator().equals(identyfikator)) {
                if (!jednostka.czyZyje()) {
                    throw new NiedozwolonyRuchException("Ta jednostka zostala juz pokonana.");
                }
                return jednostka;
            }
        }
        throw new NiedozwolonyRuchException("Aktywny gracz nie posiada jednostki o identyfikatorze: " + identyfikator);
    }

    private Osada znajdzOsadeGracza(Gracz gracz, String nazwaOsady) {
        if (nazwaOsady == null || nazwaOsady.isBlank()) {
            throw new NiedozwolonyRuchException("Nazwa osady nie moze byc pusta.");
        }
        for (Osada osada : gracz.getOsady()) {
            if (osada.getNazwa().equalsIgnoreCase(nazwaOsady)) {
                return osada;
            }
        }
        throw new NiedozwolonyRuchException("Aktywny gracz nie posiada osady o nazwie: " + nazwaOsady);
    }

    private Osada znajdzOsadeNaHeksie(Heks heks) {
        for (Gracz gracz : gracze) {
            for (Osada osada : gracz.getOsady()) {
                if (osada.getPolozenie().equals(heks)) {
                    return osada;
                }
            }
        }
        return null;
    }

    private Heks znajdzWolnyHeksPrzyOsadzie(Osada osada) {
        Heks centrum = osada.getPolozenie();
        if (centrum.getTeren().isPrzejezdny() && centrum.getJednostka() == null) {
            return centrum;
        }
        for (Heks sasiad : mapa.pobierzSasiadow(centrum)) {
            if (sasiad.getTeren().isPrzejezdny() && sasiad.getJednostka() == null) {
                return sasiad;
            }
        }
        return null;
    }

    private Gracz znajdzWlascicielaJednostki(Jednostka jednostka) {
        for (Gracz gracz : gracze) {
            if (gracz.getJednostki().contains(jednostka)) {
                return gracz;
            }
        }
        return null;
    }

    private boolean czyNalezyDoGracza(Gracz gracz, Jednostka jednostka) {
        return gracz.getJednostki().contains(jednostka);
    }

    private int okreslPromienWidzenia(Jednostka jednostka) {
        if (jednostka instanceof Zwiadowca zwiadowca) {
            return zwiadowca.getZasiegWidzenia();
        }
        return 1;
    }

    private int policzIstniejaceJednostki() {
        int suma = 0;
        for (Gracz gracz : gracze) {
            suma += gracz.getJednostki().size();
        }
        return suma;
    }

    private String generujIdentyfikatorJednostki(TypJednostki typJednostki) {
        String prefiks = switch (typJednostki) {
            case ZWIADOWCA -> "ZWI";
            case WOJOWNIK -> "WOJ";
            case OSADNIK -> "OSA";
            case LUCZNIK -> "LUC";
        };
        String id;
        do {
            id = prefiks + "-" + licznikJednostek++;
        } while (czyIstniejeIdentyfikator(id));
        return id;
    }

    private boolean czyIstniejeIdentyfikator(String id) {
        for (Gracz gracz : gracze) {
            for (Jednostka jednostka : gracz.getJednostki()) {
                if (jednostka.getIdentyfikator().equals(id)) {
                    return true;
                }
            }
        }
        return false;
    }

    public synchronized void uleczJednostke(String identyfikatorJednostki) {
        sprawdzCzyGraTrwa();
        Gracz aktywnyGracz = getAktywnyGracz();
        Jednostka jednostka = znajdzJednostkeGracza(aktywnyGracz, identyfikatorJednostki);
        if (jednostka.getPunktyZycia() >= jednostka.getMaksymalnePunktyZycia()) {
            throw new NiedozwolonyRuchException("Jednostka " + jednostka.getIdentyfikator() + " ma juz pelne zdrowie.");
        }
        aktywnyGracz.zuzyjZasoby(Map.of(TypZasobu.ZYWNOSC, KOSZT_LECZENIA_ZYWNOSC));
        int zdrowiePrzed = jednostka.getPunktyZycia();
        jednostka.ulecz(PUNKTY_LECZENIA);
        int uleczono = jednostka.getPunktyZycia() - zdrowiePrzed;
        dodajZdarzenie(String.format("[%s] Uleczono %s (+%d HP, teraz %d/%d HP)",
                aktywnyGracz.getNazwa(), jednostka.getIdentyfikator(), uleczono,
                jednostka.getPunktyZycia(), jednostka.getMaksymalnePunktyZycia()));
        powiadomObserwatorow();
    }
}
