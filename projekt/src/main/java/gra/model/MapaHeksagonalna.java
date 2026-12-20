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

    public int obliczKosztSciezki(Heks start, Heks cel, boolean pozwolNaZajetyCel) {
        if (start == null || cel == null || start.equals(cel)) {
            return Integer.MAX_VALUE;
        }
        if (!cel.getTeren().isPrzejezdny()) {
            return Integer.MAX_VALUE;
        }
        if (!pozwolNaZajetyCel && cel.getJednostka() != null) {
            return Integer.MAX_VALUE;
        }

        record WezelSciezki(Heks heks, int koszt) {
        }

        Map<Heks, Integer> minimalneKoszty = new HashMap<>();
        PriorityQueue<WezelSciezki> kolejka = new PriorityQueue<>(Comparator.comparingInt(WezelSciezki::koszt));
        minimalneKoszty.put(start, 0);
        kolejka.add(new WezelSciezki(start, 0));

        while (!kolejka.isEmpty()) {
            WezelSciezki obecny = kolejka.poll();
            if (obecny.koszt() > minimalneKoszty.getOrDefault(obecny.heks(), Integer.MAX_VALUE)) {
                continue;
            }
            if (obecny.heks().equals(cel)) {
                return obecny.koszt();
            }

            for (Heks sasiad : pobierzSasiadow(obecny.heks())) {
                if (!sasiad.getTeren().isPrzejezdny()) {
                    continue;
                }
                boolean jestCelem = sasiad.equals(cel);
                if (sasiad.getJednostka() != null && !(pozwolNaZajetyCel && jestCelem)) {
                    continue;
                }
                int nowyKoszt = obecny.koszt() + sasiad.getTeren().getKosztRuchu();
                if (nowyKoszt < minimalneKoszty.getOrDefault(sasiad, Integer.MAX_VALUE)) {
                    minimalneKoszty.put(sasiad, nowyKoszt);
                    kolejka.add(new WezelSciezki(sasiad, nowyKoszt));
                }
            }
        }

        return Integer.MAX_VALUE;
    }
}
