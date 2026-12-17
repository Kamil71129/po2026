package gra.model;

public class FabrykaJednostek {
    private FabrykaJednostek() {
    }

    public static Jednostka utworzJednostke(
            TypJednostki typJednostki,
            String identyfikator,
            Heks pozycjaStartowa
    ) {
        if (typJednostki == null) {
            throw new IllegalArgumentException("Typ jednostki nie moze byc pusty.");
        }
        switch (typJednostki) {
           case WOJOWNIK:
               return new Wojownik(identyfikator, pozycjaStartowa);
           case ZWIADOWCA:
               return new Zwiadowca(identyfikator, pozycjaStartowa);
           case OSADNIK:
               return new Osadnik(identyfikator, pozycjaStartowa);
            case LUCZNIK:
                return new Lucznik(identyfikator, pozycjaStartowa);
           default:
               throw new IllegalArgumentException("Nieznany typ jednostki.");
        }
    }
}
