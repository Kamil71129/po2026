package gra.model;

public class Zwiadowca extends AbstrakcyjnaJednostka{
    private final int zasiegWidzenia;

    public Zwiadowca(String identyfikator, Heks pozycjaStartowa) {
        super(identyfikator, "Zwiadowca", 80, 12, 8, 3, pozycjaStartowa);
        this.zasiegWidzenia = 2;
    }

    public int getZasiegWidzenia() {
        return zasiegWidzenia;
    }
}
