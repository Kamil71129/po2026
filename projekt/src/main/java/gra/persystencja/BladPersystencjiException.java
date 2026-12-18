package gra.persystencja;

public class BladPersystencjiException extends RuntimeException {
    public BladPersystencjiException(String wiadomosc) {
        super(wiadomosc);
    }

    public BladPersystencjiException(String wiadomosc, Throwable przyczyna) {
        super(wiadomosc, przyczyna);
    }
}
