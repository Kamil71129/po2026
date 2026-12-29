package gra.model;

public class Wojownik extends AbstrakcyjnaJednostka{
    private final int premiaAtaku;

    public Wojownik(String identyfikator, Heks pozycjaStartowa) {
        super(identyfikator, "Wojownik", 100, 40, 12, 3, pozycjaStartowa);
        this.premiaAtaku = 8;
    }

    public int getPremiaAtaku() {
        return premiaAtaku;
    }
}
