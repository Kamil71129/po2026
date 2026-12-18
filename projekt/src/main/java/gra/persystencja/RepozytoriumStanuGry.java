package gra.persystencja;

import gra.model.SilnikGry;

public interface RepozytoriumStanuGry {
    void zapisz(SilnikGry silnikGry);

    SilnikGry wczytaj();
}
