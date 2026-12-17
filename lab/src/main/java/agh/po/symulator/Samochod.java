package agh.po.symulator;

public class Samochod {
    private boolean stanWlaczenia;
    private String nrRejest;
    private String model;
    private int predkoscMax;

    private Silnik silnik;
    private SkrzyniaBiegow skrzynia;
    private Pozycja aktualnaPozycja;

    public Samochod(String nrRejest, String model, int predkoscMax,
                    Silnik silnik, SkrzyniaBiegow skrzynia, Pozycja pozycja) {
        this.nrRejest = nrRejest;
        this.model = model;
        this.predkoscMax = predkoscMax;
        this.silnik = silnik;
        this.skrzynia = skrzynia;
        this.aktualnaPozycja = pozycja;
        this.stanWlaczenia = false;
    }

    public void wlacz() {
        silnik.uruchom();
        stanWlaczenia = true;
    }

    public void wylacz() {
        silnik.zatrzymaj();
        skrzynia.zeruj();
        stanWlaczenia = false;
    }

    public Silnik getSilnik() {
        return silnik;
    }

    public SkrzyniaBiegow getSkrzynia() {
        return skrzynia;
    }

    public Pozycja getAktPozycja() {
        return aktualnaPozycja;
    }

    public double getWaga() {
        return silnik.getWaga() + skrzynia.getWaga() + skrzynia.getSprzeglo().getWaga();
    }

    public double getPredkosc() {
        if (!stanWlaczenia || skrzynia.getAktualnyBieg() == 0) {
            return 0;
        }
        double v = silnik.getObroty() * skrzynia.getAktualnyBieg() * 0.01;
        return Math.min(v, predkoscMax);
    }


    public static void main(String[] args) {
        Sprzeglo sprzeglo = new Sprzeglo("Sprzeglo LUK", 8.5, 900);
        SkrzyniaBiegow skrzynia = new SkrzyniaBiegow("Skrzynia 5b", 45, 4000, 5, sprzeglo);
        Silnik silnik = new Silnik("Silnik 2.0", 110, 15000, 6500);
        Pozycja pozycja = new Pozycja(0, 0);

        Samochod auto = new Samochod("KR77777", "Kia Stinger", 180, silnik, skrzynia, pozycja);

        System.out.println(auto);
        auto.wlacz();
        System.out.println(auto);

        sprzeglo.wcisnij();
        skrzynia.zwiekszBieg();
        skrzynia.zwiekszBieg();
        sprzeglo.zwolnij();
        silnik.zwiekszObroty();
        silnik.zwiekszObroty();
        silnik.zwiekszObroty();
        System.out.println(auto);

        skrzynia.zmniejszBieg();
        pozycja.aktualizujPozycje(10, 5);
        System.out.println(auto);

        auto.wylacz();
        System.out.println(auto);
    }

    public String getModel() {
        return model;
    }

    public String getNrRejest() {
        return nrRejest;
    }


    public boolean getStanWlaczenia() {
        return stanWlaczenia;
    }
    @Override
    public String toString() {
        return model + " [" + nrRejest + "]";
    }
}



