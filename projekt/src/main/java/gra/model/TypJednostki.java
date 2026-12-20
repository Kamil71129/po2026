package gra.model;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public enum TypJednostki {
    ZWIADOWCA(10, 5, 0, null),
    WOJOWNIK(15, 10, 0, null),
    OSADNIK(15, 0, 20,null),
    LUCZNIK(18, 12, 0, DrzewkoTechnologii.KOD_LUCZNICTWO);

    private final int kosztProdukcji;
    private final int kosztZlota;
    private final int kosztZywnosci;
    private final String wymaganaTechnologia;

    TypJednostki(int kosztProdukcji, int kosztZlota, int kosztZywnosci, String wymaganaTechnologia) {
        this.kosztProdukcji = kosztProdukcji;
        this.kosztZlota = kosztZlota;
        this.kosztZywnosci = kosztZywnosci;
        this.wymaganaTechnologia = wymaganaTechnologia;

    }

    public Map<TypZasobu, Integer> getKosztRekrutacji() {
        Map<TypZasobu, Integer> koszt = new EnumMap<>(TypZasobu.class);
        if (kosztProdukcji > 0) {
            koszt.put(TypZasobu.PRODUKCJA, kosztProdukcji);
        }
        if (kosztZlota > 0) {
            koszt.put(TypZasobu.ZLOTO, kosztZlota);
        }
        if (kosztZywnosci > 0) {
            koszt.put(TypZasobu.ZYWNOSC, kosztZywnosci);
        }
        return Collections.unmodifiableMap(koszt);
    }

    public String getWymaganaTechnologia() {
        return wymaganaTechnologia;
    }
}
