package gra.persystencja;

public class HeksDane {
    private int wspolrzednaQ;
    private int wspolrzednaR;
    private String typTerenu;
    private boolean odkryty;

    public HeksDane() {
    }

    public HeksDane(int wspolrzednaQ, int wspolrzednaR, String typTerenu, boolean odkryty) {
        this.wspolrzednaQ = wspolrzednaQ;
        this.wspolrzednaR = wspolrzednaR;
        this.typTerenu = typTerenu;
        this.odkryty = odkryty;
    }

    public int getWspolrzednaQ() {
        return wspolrzednaQ;
    }

    public int getWspolrzednaR() {
        return wspolrzednaR;
    }

    public String getTypTerenu() {
        return typTerenu;
    }

    public boolean isOdkryty() {
        return odkryty;
    }
}
