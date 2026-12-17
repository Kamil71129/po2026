package gra.model;

public class KalkulatorWalki {
    public int obliczObrazenia(Jednostka atakujacy, Jednostka obronca, TypTerenu teren) {
        if (atakujacy == null || obronca == null || teren == null) {
            throw new IllegalArgumentException("Argumenty walki nie moga byc puste.");
        }

        int silaAtaku = atakujacy.getAtak();
        if (atakujacy instanceof Wojownik wojownik) {
            silaAtaku += wojownik.getPremiaAtaku();
        }

        int silaObrony = obronca.getObrona() + teren.getBonusObrony();
        return Math.max(1, silaAtaku - silaObrony);
    }
}
