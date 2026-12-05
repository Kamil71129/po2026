package gra.model;

public enum TypTerenu {
    ROWNINA(1, 0),
    LAS(2, 2),
    GORY(3, 4),
    WODA(Integer.MAX_VALUE, 0);

    private final int kosztRuchu;
    private final int bonusObrony;

    TypTerenu(int kosztRuchu, int bonusObrony) {
        this.kosztRuchu = kosztRuchu;
        this.bonusObrony = bonusObrony;
    }

    public int getKosztRuchu() {
        return kosztRuchu;
    }

    public int getBonusObrony() {
        return bonusObrony;
    }

    public boolean isPrzejezdny() {
        return this != WODA;
    }

}
