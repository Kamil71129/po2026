package gra.model;

public class Osadnik extends AbstrakcyjnaJednostka{

    public Osadnik(String identyfikator, Heks pozycjaStartowa) {
        super(identyfikator, "Osadnik", 60, 2, 5, 2, pozycjaStartowa);
    }

    public Osada zalozOsade(String nazwaOsady) {
        Heks aktualnaPozycja = getPozycja();
        if (aktualnaPozycja == null) {
            throw new NiedozwolonyRuchException("Osadnik nie ma pozycji na mapie.");
        }
        if (!aktualnaPozycja.getTeren().isPrzejezdny()) {
            throw new NiedozwolonyRuchException("Nie mozna zalozyc osady na tym terenie.");
        }
        Osada nowaOsada = new Osada(nazwaOsady, aktualnaPozycja);
        aktualnaPozycja.usunJednostke();
        wyczyscPozycje();
        return nowaOsada;
    }
}
