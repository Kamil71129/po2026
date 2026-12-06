package gra.model;

public class Wojownik extends AbstrakcyjnaJednostka{
    private final int premiaAtaku;

    public Wojownik(String identyfikator, Heks pozycjaStartowa) {
        super(identyfikator, "Wojownik", 100, 18, 12, 2, pozycjaStartowa);
        this.premiaAtaku = 4;
    }

    public int getPremiaAtaku() {
        return premiaAtaku;
    }
}
