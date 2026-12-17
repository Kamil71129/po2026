package gra.model;

import java.util.*;

public class MapaHeksagonalna {
    private static final int[][] KIERUNKI_SASIADOW = {
            {1, 0}, {1, -1}, {0, -1},
            {-1, 0}, {-1, 1}, {0, 1},
    };

    private final Map<String, Heks> heksy = new HashMap<>();

    public static MapaHeksagonalna utworzMapeOkragla(int promien, TypTerenu domyslnyTeren) {
        MapaHeksagonalna mapa = new MapaHeksagonalna();
        for (int wspolrzednaQ = -promien; wspolrzednaQ <= promien; wspolrzednaQ++) {
            int minimalneR = Math.max(-promien, -wspolrzednaQ - promien);
            int maksymalneR = Math.min(promien, -wspolrzednaQ + promien);
            for(int wspolrzednaR = minimalneR; wspolrzednaR <= maksymalneR; wspolrzednaR++) {
                mapa.dodajHeks(new Heks(wspolrzednaQ, wspolrzednaR, domyslnyTeren));
            }
        }
        return mapa;
    }

    public void dodajHeks(Heks heks) {
        String klucz = Heks.utworzKlucz(heks.getWspolrzednaQ(), heks.getWspolrzednaR());
        heksy.put(klucz, heks);
    }

    public Map<String, Heks> getHeksy() {
        return Collections.unmodifiableMap(heksy);
    }

    public Heks pobierzHeks(int wspolrzednaQ, int wspolrzednaR) {
        return heksy.get(Heks.utworzKlucz(wspolrzednaQ, wspolrzednaR));
    }

    public List<Heks> pobierzSasiadow(Heks heks) {
        List<Heks> sasiedzi = new ArrayList<>();
        if (heks == null){
            return sasiedzi;
        }
        for (int[] kierunek : KIERUNKI_SASIADOW) {
            int sasiednieQ = heks.getWspolrzednaQ() + kierunek[0];
            int sasiednieR = heks.getWspolrzednaR() + kierunek[1];
            Heks sasiad = pobierzHeks(sasiednieQ, sasiednieR);
            if (sasiad != null) {
                sasiedzi.add(sasiad);
            }
        }
        return sasiedzi;
    }

    public void odkryjOkolice(Heks centrumHeks, int promienWidzenia) {
        if (centrumHeks == null || promienWidzenia < 0) {
            return;
        }
        for (Heks heks : heksy.values()) {
            if (centrumHeks.obliczOdlegloscDo(heks) <= promienWidzenia) {
                heks.odkryj();
            }
        }
    }
}
