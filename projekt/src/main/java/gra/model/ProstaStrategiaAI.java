package gra.model;

import java.util.List;

public class ProstaStrategiaAI implements StrategiaAI{
    @Override
    public void wykonajDecyzje(SilnikGry silnikGry, Gracz graczKomputerowy) {
        if (silnikGry == null || graczKomputerowy == null) {
            throw new IllegalArgumentException("Silnik gry i gracz AI nie moga byc puste.");
        }

        MapaHeksagonalna mapa = silnikGry.getMapa();

        for (Jednostka jednostka : graczKomputerowy.getJednostki()) {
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

        silnikGry.zakonczTure();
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
