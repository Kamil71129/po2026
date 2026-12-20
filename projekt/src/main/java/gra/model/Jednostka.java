package gra.model;

public interface Jednostka {

    String getIdentyfikator();
    String getNazwa();
    int getPunktyZycia();
    int getAtak();
    int getObrona();
    int getZasiegRuchu();
    int getPozostalyRuch();
    Heks getPozycja();
    boolean czyWzasiegu(Heks docelowyHeks);
    void przesunDo(Heks docelowyHeks);
    default void przesunDo(Heks docelowyHeks, int kosztRuchu) {
        przesunDo(docelowyHeks);
    }
    void otrzymajObrazenia(int iloscObrazen);
    boolean czyZyje();
    void odnowRuch();
    int getMaksymalnePunktyZycia();
    void ulecz(int iloscPunktowZycia);
}
