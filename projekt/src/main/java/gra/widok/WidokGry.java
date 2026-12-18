package gra.widok;

import gra.model.Obserwator;
import gra.model.SilnikGry;

public interface WidokGry extends Obserwator {
    void wyswietlStanGry();

    void wyswietlKomunikat(String komunikat);

    void wyswietlBlad(String komunikatBledu);

    void wyswietlDrzewkoTechnologii();

    void wyswietlPomoc();

    void ustawSilnikGry(SilnikGry silnikGry);
}
