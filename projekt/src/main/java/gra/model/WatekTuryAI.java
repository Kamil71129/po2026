package gra.model;

public class WatekTuryAI implements Runnable {
    private final SilnikGry silnikGry;
    private final StrategiaAI strategiaAI;

    public WatekTuryAI(SilnikGry silnikGry, StrategiaAI strategiaAI) {
        if (silnikGry == null || strategiaAI == null) {
            throw new IllegalArgumentException("Silnik gry i strategia AI nie moga byc puste.");
        }
        this.silnikGry = silnikGry;
        this.strategiaAI = strategiaAI;
    }

    public SilnikGry getSilnikGry() {
        return silnikGry;
    }

    public StrategiaAI getStrategiaAI() {
        return strategiaAI;
    }

    public void uruchomTureAsynchronicznie() {
        Thread watek = new Thread(this, "Watek-Tury-AI");
        watek.start();
    }

    @Override
    public void run() {
        silnikGry.wykonajZsynchronizowanaAkcjeAI(strategiaAI);
    }

}
