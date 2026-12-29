package gra.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class ProstaStrategiaAI implements StrategiaAI {
    private static final int PROG_BRAKUJACEGO_ZDROWIA = 20;
    private static final List<String> DOSTEPNE_BUDYNKI = List.of("Biblioteka", "Koszary", "Spichlerz", "Targowisko");
    private final Random random = new Random();

    @Override
    public void wykonajDecyzje(SilnikGry silnikGry, Gracz graczKomputerowy) {
        if (silnikGry == null || graczKomputerowy == null) {
            throw new IllegalArgumentException("Silnik gry i gracz AI nie moga byc puste.");
        }
        if (silnikGry.czyGraZakonczona()) {
            return;
        }

        wybierzBadanieJesliBrak(silnikGry, graczKomputerowy);
        sprobujZalozycOsade(silnikGry, graczKomputerowy);
        sprobujUleczycJednostki(silnikGry, graczKomputerowy);
        sprobujZrekrutowacLubRozbudowac(silnikGry, graczKomputerowy);

        MapaHeksagonalna mapa = silnikGry.getMapa();

        for (Jednostka jednostka : new ArrayList<>(graczKomputerowy.getJednostki())) {
            if (silnikGry.czyGraZakonczona()) {
                return;
            }
            if (!jednostka.czyZyje() || jednostka.getPozycja() == null) {
                continue;
            }

            Heks celAtaku = znajdzWrogaWZasiegu(mapa, graczKomputerowy, jednostka);
            if (celAtaku != null) {
                try {
                    silnikGry.wykonajRuchLubAtak(
                            jednostka.getIdentyfikator(),
                            celAtaku.getWspolrzednaQ(),
                            celAtaku.getWspolrzednaR()
                    );
                    continue;
                } catch (NiedozwolonyRuchException ignored) {
                    // Jesli atak sie nie powiodl, jednostka sprobuje sie ruszyc
                }
            }

            Heks celRuchu = wybierzSasiedniHeksDoRuchu(silnikGry, mapa, graczKomputerowy, jednostka);
            if (celRuchu != null) {
                try {
                    silnikGry.wykonajRuchLubAtak(
                            jednostka.getIdentyfikator(),
                            celRuchu.getWspolrzednaQ(),
                            celRuchu.getWspolrzednaR()
                    );
                } catch (NiedozwolonyRuchException ignored) {
                    // Jednostka zablokowana lub bez punktow ruchu
                }
            }
        }

        if (!silnikGry.czyGraZakonczona()) {
            silnikGry.zakonczTure();
        }
    }

    private void wybierzBadanieJesliBrak(SilnikGry silnikGry, Gracz graczAI) {
        if (graczAI.getAktywneBadanie() != null) {
            return;
        }
        List<Technologia> dostepne = silnikGry.getDrzewkoTechnologii().pobierzDostepneDoBadania(graczAI);
        if (!dostepne.isEmpty()) {
            try {
                silnikGry.rozpocznijBadanie(dostepne.get(0).getKod());
            } catch (NiedozwolonyRuchException ignored) {
                // Brak mozliwosci rozpoczecia badania
            }
        }
    }

    private void sprobujZalozycOsade(SilnikGry silnikGry, Gracz graczAI) {
        for (Jednostka jednostka : new ArrayList<>(graczAI.getJednostki())) {
            if (jednostka instanceof Osadnik && jednostka.getPozycja() != null) {
                String nazwa = "Osada-AI-" + (graczAI.getOsady().size() + 1);
                try {
                    silnikGry.zalozOsade(jednostka.getIdentyfikator(), nazwa);
                } catch (NiedozwolonyRuchException ignored) {
                    // Pole zajete przez inna osade lub teren nieodpowiedni
                }
            }
        }
    }

    private void sprobujZrekrutowacLubRozbudowac(SilnikGry silnikGry, Gracz graczAI) {
        if (graczAI.getOsady().isEmpty()) {
            return;
        }
        Osada glownaOsada = graczAI.getOsady().get(0);

        if (graczAI.getJednostki().size() < 4) {
            TypJednostki typDoRekrutacji = graczAI.czyZbadanoTechnologie(DrzewkoTechnologii.KOD_LUCZNICTWO)
                    ? TypJednostki.LUCZNIK
                    : TypJednostki.WOJOWNIK;
            if (graczAI.czyPosiadaZasoby(typDoRekrutacji.getKosztRekrutacji())) {
                try {
                    silnikGry.rekrutujJednostke(glownaOsada.getNazwa(), typDoRekrutacji);
                    return;
                } catch (NiedozwolonyRuchException ignored) {
                    // Brak wolnego pola przy osadzie
                }
            }
        }

        if (graczAI.czyPosiadaZasoby(glownaOsada.obliczKosztRozbudowy())) {
            try {
                silnikGry.rozbudujOsade(glownaOsada.getNazwa());
                return;
            } catch (NiedozwolonyRuchException ignored) {
                // Nie udalo sie rozbudowac osady
            }
        }

        if(!graczAI.getJednostki().isEmpty()){
            sprobujZbudowacBudynek(silnikGry, graczAI, glownaOsada);
        }
    }

    private void sprobujUleczycJednostki(SilnikGry silnikGry, Gracz graczAI) {
        Map<TypZasobu, Integer> kosztLeczenia = Map.of(TypZasobu.ZYWNOSC, SilnikGry.KOSZT_LECZENIA_ZYWNOSC);
        for (Jednostka jednostka : new ArrayList<>(graczAI.getJednostki())) {
            if(!jednostka.czyZyje()) {
                continue;
            }
            boolean wymagaLeczenia = jednostka.getPunktyZycia() <= jednostka.getMaksymalnePunktyZycia() - PROG_BRAKUJACEGO_ZDROWIA;
            if (wymagaLeczenia && graczAI.czyPosiadaZasoby(kosztLeczenia)) {
                try {
                    silnikGry.uleczJednostke(jednostka.getIdentyfikator());
                }
                catch (NiedozwolonyRuchException ignored) {
                    //brak zasobow albo juz wyleczona
                }
            }
        }
    }

    private void sprobujZbudowacBudynek(SilnikGry silnikGry, Gracz graczAI, Osada osada) {
        if (!graczAI.czyPosiadaZasoby(osada.obliczKosztBudynku())) {
            return;
        }
        List<String> brakujaceBudynki = new ArrayList<>();
        for (String nazwaBudynku : DOSTEPNE_BUDYNKI) {
            if (!osada.getBudynki().contains(nazwaBudynku)) {
                brakujaceBudynki.add(nazwaBudynku);
            }
        }
        if (brakujaceBudynki.isEmpty()) {
            return;
        }
        String wybranyBudynek = brakujaceBudynki.get(random.nextInt(brakujaceBudynki.size()));
        try {
            silnikGry.zbudujBudynek(osada.getNazwa(), wybranyBudynek);
        }
        catch  (NiedozwolonyRuchException ignored) {
            // Nie udalo sie zbudowac
        }
    }

    private Heks znajdzWrogaWZasiegu(MapaHeksagonalna mapa, Gracz graczAI, Jednostka jednostka) {
        int zasieg = (jednostka instanceof Lucznik lucznik) ? lucznik.getZasiegAtaku() : 1;
        Heks start = jednostka.getPozycja();

        for (Heks heks : mapa.getHeksy().values()) {
            Jednostka naHeksie = heks.getJednostka();
            if (naHeksie == null || !naHeksie.czyZyje()) {
                continue;
            }
            if (graczAI.getJednostki().contains(naHeksie)) {
                continue;
            }
            int odleglosc = start.obliczOdlegloscDo(heks);
            if (odleglosc >= 1 && odleglosc <= zasieg) {
                if (jednostka instanceof Lucznik
                        || (heks.getTeren().isPrzejezdny() && jednostka.getPozostalyRuch() >= 1)) {
                    return heks;
                }
            }
        }
        return null;
    }

    private Heks wybierzSasiedniHeksDoRuchu(
            SilnikGry silnikGry,
            MapaHeksagonalna mapa,
            Gracz graczAI,
            Jednostka jednostka
    ) {
        List<Heks> sasiedzi = mapa.pobierzSasiadow(jednostka.getPozycja());
        List<Heks> dostepni = new ArrayList<>();
        for (Heks sasiad : sasiedzi) {
            if (sasiad.getJednostka() == null && jednostka.czyWzasiegu(sasiad)) {
                dostepni.add(sasiad);
            }
        }
        if (dostepni.isEmpty()) {
            return null;
        }

        Heks celPrzeciwnika = znajdzNajblizszyCelPrzeciwnika(silnikGry, graczAI, jednostka.getPozycja());
        if (celPrzeciwnika != null) {
            Heks najlepszy = null;
            int minOdleglosc = Integer.MAX_VALUE;
            for (Heks kandydat : dostepni) {
                int odleglosc = kandydat.obliczOdlegloscDo(celPrzeciwnika);
                if (odleglosc < minOdleglosc) {
                    minOdleglosc = odleglosc;
                    najlepszy = kandydat;
                }
            }
            return najlepszy;
        }

        for (Heks kandydat : dostepni) {
            if (!kandydat.isOdkryty()) {
                return kandydat;
            }
        }
        return dostepni.get(random.nextInt(dostepni.size()));
    }

    private Heks znajdzNajblizszyCelPrzeciwnika(SilnikGry silnikGry, Gracz graczAI, Heks start) {
        Heks najblizszy = null;
        int minOdleglosc = Integer.MAX_VALUE;

        for (Gracz gracz : silnikGry.getGracze()) {
            if (gracz == graczAI) {
                continue;
            }
            for (Jednostka wrog : gracz.getJednostki()) {
                if (wrog.czyZyje() && wrog.getPozycja() != null) {
                    int d = start.obliczOdlegloscDo(wrog.getPozycja());
                    if (d < minOdleglosc) {
                        minOdleglosc = d;
                        najblizszy = wrog.getPozycja();
                    }
                }
            }
            for (Osada osada : gracz.getOsady()) {
                int d = start.obliczOdlegloscDo(osada.getPolozenie());
                if (d < minOdleglosc) {
                    minOdleglosc = d;
                    najblizszy = osada.getPolozenie();
                }
            }
        }
        return najblizszy;
    }
}
