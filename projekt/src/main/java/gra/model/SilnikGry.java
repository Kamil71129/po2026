package gra.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;


    public class SilnikGry implements Obserwowany {
        private int numerTury;
        private int indeksAktywnegoGracza;
        private final MapaHeksagonalna mapa;
        private final List<Gracz> gracze;
        private final KalkulatorWalki kalkulatorWalki;
        private final Set<String> jednostkiKtoreAtakowaly = new HashSet<>();
        private final List<Obserwator> obserwatorzy = new ArrayList<>();

        public SilnikGry(MapaHeksagonalna mapa, List<Gracz> gracze) {
            this(mapa, gracze, 1, 0);
        }

        public SilnikGry(MapaHeksagonalna mapa, List<Gracz> gracze, int numerTury, int indeksAktywnegoGracza) {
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
            Gracz aktywnyGracz = getAktywnyGracz();
            Jednostka aktywnaJednostka = znajdzJednostkeGracza(aktywnyGracz, identyfikatorJednostki);

            Heks docelowyHeks = mapa.pobierzHeks(wspolrzednaQ, wspolrzednaR);
            if (docelowyHeks == null) {
                throw new NiedozwolonyRuchException("Docelowy heks nie istnieje na mapie.");
            }

            Jednostka jednostkaNaCelu = docelowyHeks.getJednostka();
            int promienWidzenia = okreslPromienWidzenia(aktywnaJednostka);

            if (jednostkaNaCelu == null) {
                if (!aktywnaJednostka.czyWzasiegu(docelowyHeks)) {
                    throw new NiedozwolonyRuchException("Cel znajduje sie poza zasiegiem lub teren jest nieprzejezdny.");
                }
                aktywnaJednostka.przesunDo(docelowyHeks);
                mapa.odkryjOkolice(docelowyHeks, promienWidzenia);
            } else {
                if (czyNalezyDoGracza(aktywnyGracz, jednostkaNaCelu)) {
                    throw new NiedozwolonyRuchException("Nie mozna zaatakowac wlasnej jednostki.");
                }
                if (jednostkiKtoreAtakowaly.contains(aktywnaJednostka.getIdentyfikator())) {
                    throw new NiedozwolonyRuchException("Ta jednostka juz atakowala w tej turze.");
                }

                boolean atakDystansowy = aktywnaJednostka instanceof Lucznik;
                if (atakDystansowy) {
                    Lucznik lucznik = (Lucznik) aktywnaJednostka;
                    int odleglosc = aktywnaJednostka.getPozycja().obliczOdlegloscDo(docelowyHeks);
                    if (odleglosc <= 0 || odleglosc > lucznik.getZasiegAtaku()) {
                        throw new NiedozwolonyRuchException("Cel jest poza zasiegiem strzalu lucznika.");
                    }
                } else if (!aktywnaJednostka.czyWzasiegu(docelowyHeks)) {
                    throw new NiedozwolonyRuchException("Cel znajduje sie poza zasiegiem lub teren jest nieprzejezdny.");
                }

                int obrazenia = kalkulatorWalki.obliczObrazenia(aktywnaJednostka, jednostkaNaCelu, docelowyHeks.getTeren());
                jednostkaNaCelu.otrzymajObrazenia(obrazenia);
                jednostkiKtoreAtakowaly.add(aktywnaJednostka.getIdentyfikator());

                if (!jednostkaNaCelu.czyZyje()) {
                    docelowyHeks.usunJednostke();
                    if (!atakDystansowy) {
                        aktywnaJednostka.przesunDo(docelowyHeks);
                        mapa.odkryjOkolice(docelowyHeks, promienWidzenia);
                    }
                }
            }

            powiadomObserwatorow();
        }

        public synchronized boolean zakonczTure() {
            Gracz aktywnyGracz = getAktywnyGracz();

            for (Osada osada : aktywnyGracz.getOsady()) {
                Map<TypZasobu, Integer> przychod = osada.obliczPrzychod();
                aktywnyGracz.dodajZasoby(przychod);
            }

            aktywnyGracz.wykonajPostepBadan();
            aktywnyGracz.odnowPunktyRuchuJednostek();

            int poprzedniaTura = numerTury;
            jednostkiKtoreAtakowaly.clear();
            przejdzDoKolejnegoGracza();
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

        private boolean czyNalezyDoGracza(Gracz gracz, Jednostka jednostka) {
            return gracz.getJednostki().contains(jednostka);
        }

        private int okreslPromienWidzenia(Jednostka jednostka) {
            if (jednostka instanceof Zwiadowca zwiadowca) {
                return zwiadowca.getZasiegWidzenia();
            }
            return 1;
        }
}
