package gra.model;

import java.util.ArrayList;
import java.util.List;

public class ProstaStrategiaAI implements StrategiaAI {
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

            Heks celRuchu = wybierzSasiedniHeksDoRuchu(mapa, jednostka);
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
            } catch (NiedozwolonyRuchException ignored) {
                // Nie udalo sie rozbudowac osady
            }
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
                if (jednostka instanceof Lucznik || jednostka.czyWzasiegu(heks)) {
                    return heks;
                }
            }
        }
        return null;
    }

    private Heks wybierzSasiedniHeksDoRuchu(MapaHeksagonalna mapa, Jednostka jednostka) {
        List<Heks> sasiedzi = mapa.pobierzSasiadow(jednostka.getPozycja());
        Heks awaryjnyCel = null;

        for (Heks sasiad : sasiedzi) {
            if (sasiad.getJednostka() == null && jednostka.czyWzasiegu(sasiad)) {
                if (!sasiad.isOdkryty()) {
                    return sasiad; // Priorytet dla eksploracji
                }
                if (awaryjnyCel == null) {
                    awaryjnyCel = sasiad;
                }
            }
        }
        return awaryjnyCel;
    }
}
