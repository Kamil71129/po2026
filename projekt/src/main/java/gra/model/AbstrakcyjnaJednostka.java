package gra.model;

public abstract class AbstrakcyjnaJednostka implements Jednostka {
    private final String identyfikator;
    private final String nazwa;
    private int punktyZycia;
    private final int atak;
    private final int obrona;
    private final int zasiegRuchu;
    private int pozostalyRuch;
    private Heks pozycja;
    private final int maksymalnePunktyZycia;

    protected AbstrakcyjnaJednostka(
            String identyfikator,
            String nazwa,
            int punktyZycia,
            int atak,
            int obrona,
            int zasiegRuchu,
            Heks pozycjaStartowa
    ) {
        this.identyfikator = identyfikator;
        this.nazwa = nazwa;
        this.punktyZycia = punktyZycia;
        this.atak = atak;
        this.obrona = obrona;
        this.zasiegRuchu = zasiegRuchu;
        this.pozostalyRuch = zasiegRuchu;
        this.pozycja = pozycjaStartowa;
        this.maksymalnePunktyZycia = punktyZycia;

        if (pozycjaStartowa != null) {
            if (pozycjaStartowa.getJednostka() != null) {
                throw new NiedozwolonyRuchException("Pozycja startowa jest juz zajeta przez inna jednostke.");
            }
            pozycjaStartowa.setJednostka(this);
        }
    }

    @Override
    public String getIdentyfikator() {
        return identyfikator;
    }

    @Override
    public String getNazwa() {
        return nazwa;
    }

    @Override
    public int getPunktyZycia() {
        return punktyZycia;
    }

    @Override
    public int getAtak() {
        return atak;
    }

    @Override
    public int getObrona() {
        return obrona;
    }

    @Override
    public int getZasiegRuchu() {
        return zasiegRuchu;
    }

    @Override
    public int getPozostalyRuch() {
        return pozostalyRuch;
    }

    @Override
    public Heks getPozycja() {
        return pozycja;
    }

    @Override
    public boolean czyWzasiegu(Heks docelowyHeks) {
        if (docelowyHeks == null || pozycja == null || !docelowyHeks.getTeren().isPrzejezdny()) {
            return false;
        }
        int odleglosc = pozycja.obliczOdlegloscDo(docelowyHeks);
        if (odleglosc <= 0 ) {
            return false;
        }
        long wymaganyRuch = (long) odleglosc * docelowyHeks.getTeren().getKosztRuchu();
        return wymaganyRuch <= pozostalyRuch;
    }

    @Override
    public void przesunDo(Heks docelowyHeks) {
        if (docelowyHeks == null) {
            throw new NiedozwolonyRuchException("Docelowy heks nie istnieje.");
        }
        if (!docelowyHeks.getTeren().isPrzejezdny()) {
            throw new NiedozwolonyRuchException("Nie mozna wejsc na ten typ terenu.");
        }
        if (docelowyHeks.getJednostka() != null) {
            throw new NiedozwolonyRuchException("Docelowy heks jest juz zajety.");
        }
        if (!czyWzasiegu(docelowyHeks)) {
            throw new NiedozwolonyRuchException("Docelowy heks znajduje sie poza zasiegiem");
        }

        int kosztRuchu = pozycja.obliczOdlegloscDo(docelowyHeks) * docelowyHeks.getTeren().getKosztRuchu();
        przesunDo(docelowyHeks, kosztRuchu);
    }

    @Override
    public void przesunDo(Heks docelowyHeks, int kosztRuchu) {
        if (docelowyHeks == null) {
            throw new NiedozwolonyRuchException("Docelowy heks nie istnieje.");
        }
        if (pozycja == null) {
            throw new NiedozwolonyRuchException("Jednostka nie ma pozycji na mapie.");
        }
        if (!docelowyHeks.getTeren().isPrzejezdny()) {
            throw new NiedozwolonyRuchException("Nie mozna wejsc na ten typ terenu.");
        }
        if (docelowyHeks.getJednostka() != null) {
            throw new NiedozwolonyRuchException("Docelowy heks jest juz zajety.");
        }
        if (kosztRuchu <= 0 || kosztRuchu > pozostalyRuch) {
            throw new NiedozwolonyRuchException("Docelowy heks znajduje sie poza zasiegiem.");
        }

        pozycja.usunJednostke();
        pozycja = docelowyHeks;
        pozycja.setJednostka(this);
        pozostalyRuch -= kosztRuchu;
    }

    @Override
    public void otrzymajObrazenia(int iloscObrazen) {
        if (iloscObrazen > 0) {
            punktyZycia = Math.max(0, punktyZycia - iloscObrazen);
        }
    }

    @Override
    public boolean czyZyje() {
        return punktyZycia > 0;
    }

    @Override
    public void odnowRuch() {
        pozostalyRuch = zasiegRuchu;
    }

    public void odtworzStan(int punktyZycia, int pozostalyRuch) {
        if (punktyZycia < 0) {
            throw new IllegalArgumentException("Punkty zycia nie moga byc ujemne.");
        }
        if (pozostalyRuch < 0 || pozostalyRuch > zasiegRuchu) {
            throw new IllegalArgumentException("Pozostaly ruch musi miescic sie w zakresie 0.." + zasiegRuchu);
        }
        this.punktyZycia = punktyZycia;
        this.pozostalyRuch = pozostalyRuch;
    }

    protected void wyczyscPozycje() {
        this.pozycja = null;
    }

    @Override
    public int getMaksymalnePunktyZycia() {
        return maksymalnePunktyZycia;
    }

    @Override
    public void ulecz(int iloscPunktowZycia) {
        if (iloscPunktowZycia > 0 && czyZyje()) {
            punktyZycia = Math.min(maksymalnePunktyZycia, punktyZycia + iloscPunktowZycia);
        }
    }
}
