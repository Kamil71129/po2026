package gra.persystencja;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class GraczDane {
    private String nazwa;
    private boolean sterowanyPrzezAI;
    private Map<String, Integer> zasoby;
    private Set<String> kodyZbadanychTechnologii;
    private String kodAktywnegoBadania;
    private int postepAktywnegoBadania;

    public GraczDane() {
        this.zasoby = new HashMap<>();
        this.kodyZbadanychTechnologii = new HashSet<>();
    }

    public GraczDane(
            String nazwa,
            boolean sterowanyPrzezAI,
            Map<String, Integer> zasoby,
            Set<String> kodyZbadanychTechnologii,
            String kodAktywnegoBadania,
            int postepAktywnegoBadania
    ) {
        this.nazwa = nazwa;
        this.sterowanyPrzezAI = sterowanyPrzezAI;
        this.zasoby = zasoby == null ? new HashMap<>() : new HashMap<>(zasoby);
        this.kodyZbadanychTechnologii = kodyZbadanychTechnologii == null
                ? new HashSet<>()
                : new HashSet<>(kodyZbadanychTechnologii);
        this.kodAktywnegoBadania = kodAktywnegoBadania;
        this.postepAktywnegoBadania = postepAktywnegoBadania;
    }

    public String getNazwa() {
        return nazwa;
    }

    public boolean isSterowanyPrzezAI() {
        return sterowanyPrzezAI;
    }

    public Map<String, Integer> getZasoby() {
        return zasoby == null ? Collections.emptyMap() : Collections.unmodifiableMap(zasoby);
    }

    public Set<String> getKodyZbadanychTechnologii() {
        return kodyZbadanychTechnologii == null
                ? Collections.emptySet()
                : Collections.unmodifiableSet(kodyZbadanychTechnologii);
    }

    public String getKodAktywnegoBadania() {
        return kodAktywnegoBadania;
    }

    public int getPostepAktywnegoBadania() {
        return postepAktywnegoBadania;
    }
}
