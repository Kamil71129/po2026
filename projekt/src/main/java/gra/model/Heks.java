package gra.model;

public class Heks {
    private final int wspolrzednaQ;
    private final int wspolrzednaR;
    private final TypTerenu teren;
    private boolean odkryty;
    private Jednostka jednostka;

    public Heks(int wspolrzednaQ, int wspolrzednaR, TypTerenu teren) {
        this.wspolrzednaQ = wspolrzednaQ;
        this.wspolrzednaR = wspolrzednaR;
        this.teren = teren;
        this.odkryty = false;
    }

    public static String utworzKlucz(int wspolrzednaQ, int wspolrzednaR) {
        return wspolrzednaQ + "," + wspolrzednaR;
    }

    public int obliczOdlegloscDo(Heks innyHeks) {
        int roznicaQ = this.wspolrzednaQ - innyHeks.wspolrzednaQ;
        int roznicaR = this.wspolrzednaR - innyHeks.wspolrzednaR;
        return (Math.abs(roznicaQ) + Math.abs(roznicaR) + Math.abs(roznicaQ + roznicaR)) / 2;
    }

    public int getWspolrzednaQ() {
        return wspolrzednaQ;
    }

    public int getWspolrzednaR() {
        return wspolrzednaR;
    }

    public TypTerenu getTeren() {
        return teren;
    }

    public boolean isOdkryty() {
        return odkryty;
    }

    public void odkryj() {
        this.odkryty = true;
    }

    public Jednostka getJednostka() {
        return jednostka;
    }

    public void setJednostka(Jednostka jednostka) {
        this.jednostka = jednostka;
    }

    public void usunJednostke(){
        this.jednostka = null;
    }
}
