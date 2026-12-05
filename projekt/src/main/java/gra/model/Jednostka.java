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
    void otrzymajObrazenia(int iloscObrazen);
    boolean czyZyje();
    void odnowRuch();

}
