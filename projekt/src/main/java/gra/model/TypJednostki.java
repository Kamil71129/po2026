package gra.model;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public enum TypJednostki {
    ZWIADOWCA(10, 5, null),
    WOJOWNIK(15, 10, null),
    OSADNIK(20, 15, null),
    LUCZNIK(18, 12, DrzewkoTechnologii.KOD_LUCZNICTWO);

    private final int kosztProdukcji;
    private final int kosztZlota;
    private final String wymaganaTechnologia;

    TypJednostki(int kosztProdukcji, int kosztZlota, String wymaganaTechnologia) {
        this.kosztProdukcji = kosztProdukcji;
        this.kosztZlota = kosztZlota;
        this.wymaganaTechnologia = wymaganaTechnologia;
    }

    public Map<TypZasobu, Integer> getKosztRekrutacji() {
        Map<TypZasobu, Integer> koszt = new EnumMap<>(TypZasobu.class);
        koszt.put(TypZasobu.PRODUKCJA, kosztProdukcji);
        koszt.put(TypZasobu.ZLOTO, kosztZlota);
        return Collections.unmodifiableMap(koszt);
    }

    public String getWymaganaTechnologia() {
        return wymaganaTechnologia;
    }
}
