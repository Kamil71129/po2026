package gra.model;

public class KalkulatorWalki {
    public int obliczObrazenia(Jednostka atakujacy, Jednostka obronca, TypTerenu teren) {
        return obliczObrazenia(atakujacy, obronca, teren, 0, 0);
    }

    public int obliczObrazenia(
            Jednostka atakujacy,
            Jednostka obronca,
            TypTerenu teren,
            int bonusAtakuTechnologii,
            int bonusObronyTechnologii
    ) {
        if (atakujacy == null || obronca == null || teren == null) {
            throw new IllegalArgumentException("Argumenty walki nie moga byc puste.");
        }

        int silaAtaku = atakujacy.getAtak() + Math.max(0, bonusAtakuTechnologii);
        if (atakujacy instanceof Wojownik wojownik) {
            silaAtaku += wojownik.getPremiaAtaku();
        }

        int silaObrony = obronca.getObrona() + teren.getBonusObrony() + Math.max(0, bonusObronyTechnologii);
        return Math.max(1, silaAtaku - silaObrony);
    }
}
