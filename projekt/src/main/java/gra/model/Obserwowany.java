package gra.model;

public interface Obserwowany {
    void zarejestrujObserwatora(Obserwator obserwator);
    void wyrejestrujObserwatora(Obserwator obserwator);
    void powiadomObserwatorow();
}
