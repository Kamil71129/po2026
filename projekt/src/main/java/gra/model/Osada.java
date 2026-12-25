package gra.model;

import java.util.*;

public class Osada {
    private final String nazwa;
    private int poziom;
    private final Heks polozenie;
    private final List<String> budynki = new ArrayList<>();

    public Osada(String nazwa, Heks polozenie) {

        if (nazwa == null || nazwa.isBlank()) {
            throw new IllegalArgumentException("Nazwa osady nie moze być pusta.");
        }

        if (polozenie == null) {
            throw new IllegalArgumentException("Polozenie osady nie moze byc puste");
        }
        this.nazwa = nazwa;
        this.poziom = 1;
        this.polozenie = polozenie;
    }

    public String getNazwa() {
        return nazwa;
    }

    public int getPoziom() {
        return poziom;
    }

    public  Heks getPolozenie() {
        return polozenie;
    }

    public List<String> getBudynki() {
        return Collections.unmodifiableList(budynki);
    }

    public void dodajBudynek(String nazwaBudynku) {
        if(nazwaBudynku != null && !nazwaBudynku.isBlank() && !budynki.contains(nazwaBudynku)) {
            budynki.add(nazwaBudynku);
        }
    }

    public void rozbuduj() {
        this.poziom++;
    }

    public Map<TypZasobu, Integer> obliczKosztRozbudowy() {
        Map<TypZasobu, Integer> koszt = new EnumMap<>(TypZasobu.class);
        koszt.put(TypZasobu.ZYWNOSC, poziom * 12);
        koszt.put(TypZasobu.PRODUKCJA, poziom * 15);
        return koszt;
    }

    public Map<TypZasobu, Integer> obliczKosztBudynku() {
        Map<TypZasobu, Integer> koszt = new EnumMap<>(TypZasobu.class);
        koszt.put(TypZasobu.PRODUKCJA, 12);
        koszt.put(TypZasobu.ZLOTO, 8);
        return koszt;
    }

    public Map<TypZasobu, Integer> obliczPrzychod() {
        Map<TypZasobu, Integer> przychod = new EnumMap<>(TypZasobu.class);
        przychod.put(TypZasobu.ZYWNOSC, 4 + poziom * 2);
        przychod.put(TypZasobu.PRODUKCJA, 3 + poziom * 2);
        przychod.put(TypZasobu.NAUKA, 2 + poziom);
        przychod.put(TypZasobu.ZLOTO, 2 + poziom);

        for(String budynek : budynki) {
            switch (budynek.trim().toLowerCase(Locale.ROOT)){
                case "spichlerz" -> przychod.merge(TypZasobu.ZYWNOSC, 4, Integer::sum);
                case "biblioteka" -> przychod.merge(TypZasobu.NAUKA, 3, Integer::sum);
                case "koszary" -> przychod.merge(TypZasobu.PRODUKCJA, 4, Integer::sum);
                case "targowisko" -> przychod.merge(TypZasobu.ZLOTO, 4, Integer::sum);
                default -> {
                    przychod.merge(TypZasobu.PRODUKCJA, 2, Integer::sum);
                    przychod.merge(TypZasobu.NAUKA, 1, Integer::sum);
                }
            }
        }
    return przychod;
    }
}
