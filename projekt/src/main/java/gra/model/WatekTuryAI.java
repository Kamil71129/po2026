package gra.model;

public class WatekTuryAI implements Runnable {
    private final SilnikGry silnikGry;
    private final StrategiaAI strategiaAI;
    private volatile Thread aktywnyWatek;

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
        this.aktywnyWatek = watek;
        watek.start();
    }

    public void poczekajNaZakonczenie() {
        Thread watek = this.aktywnyWatek;
        if (watek != null && watek.isAlive() && watek != Thread.currentThread()) {
            try {
                watek.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    @Override
    public void run() {
        silnikGry.wykonajZsynchronizowanaAkcjeAI(strategiaAI);
    }

}
