package gra.persystencja;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class OsadaDane {
    private String nazwa;
    private String nazwaWlasciciela;
    private int poziom;
    private int polozenieQ;
    private int polozenieR;
    private List<String> budynki;

    public OsadaDane() {
        this.budynki = new ArrayList<>();
    }

    public OsadaDane(
            String nazwa,
            String nazwaWlasciciela,
            int poziom,
            int polozenieQ,
            int polozenieR,
            List<String> budynki
    ) {
        this.nazwa = nazwa;
        this.nazwaWlasciciela = nazwaWlasciciela;
        this.poziom = poziom;
        this.polozenieQ = polozenieQ;
        this.polozenieR = polozenieR;
        this.budynki = budynki == null ? new ArrayList<>() : new ArrayList<>(budynki);
    }

    public String getNazwa() {
        return nazwa;
    }

    public String getNazwaWlasciciela() {
        return nazwaWlasciciela;
    }

    public int getPoziom() {
        return poziom;
    }

    public int getPolozenieQ() {
        return polozenieQ;
    }

    public int getPolozenieR() {
        return polozenieR;
    }

    public List<String> getBudynki() {
        return budynki == null ? Collections.emptyList() : Collections.unmodifiableList(budynki);
    }
}
