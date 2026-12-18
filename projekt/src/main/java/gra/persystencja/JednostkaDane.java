package gra.persystencja;

public class JednostkaDane {
    private String identyfikator;
    private String typJednostki;
    private String nazwaWlasciciela;
    private int punktyZycia;
    private int pozostalyRuch;
    private int pozycjaQ;
    private int pozycjaR;

    public JednostkaDane() {
    }

    public JednostkaDane(
            String identyfikator,
            String typJednostki,
            String nazwaWlasciciela,
            int punktyZycia,
            int pozostalyRuch,
            int pozycjaQ,
            int pozycjaR
    ) {
        this.identyfikator = identyfikator;
        this.typJednostki = typJednostki;
        this.nazwaWlasciciela = nazwaWlasciciela;
        this.punktyZycia = punktyZycia;
        this.pozostalyRuch = pozostalyRuch;
        this.pozycjaQ = pozycjaQ;
        this.pozycjaR = pozycjaR;
    }

    public String getIdentyfikator() {
        return identyfikator;
    }

    public String getTypJednostki() {
        return typJednostki;
    }

    public String getNazwaWlasciciela() {
        return nazwaWlasciciela;
    }

    public int getPunktyZycia() {
        return punktyZycia;
    }

    public int getPozostalyRuch() {
        return pozostalyRuch;
    }

    public int getPozycjaQ() {
        return pozycjaQ;
    }

    public int getPozycjaR() {
        return pozycjaR;
    }
}
