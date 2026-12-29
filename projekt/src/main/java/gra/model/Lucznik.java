package gra.model;

public class Lucznik extends AbstrakcyjnaJednostka{
    private final int zasiegAtaku;

    public Lucznik(String identyfikator, Heks pozycjaStartowa) {
        super(identyfikator, "Lucznik", 75, 36, 7, 3, pozycjaStartowa);
        this.zasiegAtaku = 2;
    }

    public int getZasiegAtaku() {
        return zasiegAtaku;
    }
}

