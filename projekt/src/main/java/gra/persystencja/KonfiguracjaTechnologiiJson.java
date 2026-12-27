package gra.persystencja;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import gra.model.DefinicjaTechnologii;
import gra.model.DrzewkoTechnologii;
import gra.model.TypZasobu;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class KonfiguracjaTechnologiiJson {
    public static final String DOMYSLNY_ZASOB = "/technologie.json";

    private static final Type TYP_LISTY_TECHNOLOGII =
            new TypeToken<List<TechnologiaKonfiguracjaDane>>() { }.getType();

    private final Gson gson = new Gson();

    private static class TechnologiaKonfiguracjaDane {
        private String kod;
        private String nazwa;
        private int kosztNauki;
        private List<String> wymaganeKody;
        private String opisEfektu;
        private int bonusAtaku;
        private int bonusObrony;
        private Map<String, Integer> bonusyPrzychodu;
    }

    public DrzewkoTechnologii wczytajDomyslne() {
        try (InputStream strumien = getClass().getResourceAsStream(DOMYSLNY_ZASOB)) {
            if (strumien == null) {
                throw new BladPersystencjiException("Nie znaleziono domyslnego pliku konfiguracji: " + DOMYSLNY_ZASOB);
            }
            String json = new String(strumien.readAllBytes(), StandardCharsets.UTF_8);
            return parsujDrzewko(json, DOMYSLNY_ZASOB);
        } catch (IOException blad) {
            throw new BladPersystencjiException("Blad odczytu konfiguracji technologii: " + DOMYSLNY_ZASOB, blad);
        }
    }

    public DrzewkoTechnologii wczytajZPliku(Path sciezkaPliku) {
        if (sciezkaPliku == null || !Files.exists(sciezkaPliku)) {
            throw new BladPersystencjiException("Plik konfiguracji technologii nie istnieje: " + sciezkaPliku);
        }
        try {
            String json = Files.readString(sciezkaPliku, StandardCharsets.UTF_8);
            return parsujDrzewko(json, sciezkaPliku.toString());
        }
        catch (IOException blad) {
            throw new BladPersystencjiException("Nie udalo sie odczytac pliku konfiguracji: " + sciezkaPliku, blad);
        }
    }

    public DrzewkoTechnologii wczytajZPlikuLubDomyslne(Path zewnetrznyPlik) {
        if (zewnetrznyPlik != null && Files.exists(zewnetrznyPlik)) {
            return wczytajZPliku(zewnetrznyPlik);
        }
        return wczytajDomyslne();
    }

    private DrzewkoTechnologii parsujDrzewko(String json, String zrodlo) {
        try {
            List<TechnologiaKonfiguracjaDane> wpisy = gson.fromJson(json, TYP_LISTY_TECHNOLOGII);
            if (wpisy == null || wpisy.isEmpty()) {
                throw new BladPersystencjiException("Plik konfiguracji technologii jest pusty: " + zrodlo);
            }

            List<DefinicjaTechnologii> definicje = new ArrayList<>();
            for (TechnologiaKonfiguracjaDane wpis : wpisy) {
                if (wpis == null) {
                    throw new BladPersystencjiException("Pusty wpis w technologii w pliku: " + zrodlo);
                }
                Set<String> wymagane = (wpis.wymaganeKody == null) ? Set.of() : Set.copyOf(wpis.wymaganeKody);
                Map<TypZasobu, Integer> bonusyPrzychodu = konwertujBonusyPrzychodu(wpis.bonusyPrzychodu);
                definicje.add(new DefinicjaTechnologii(
                        wpis.kod,
                        wpis.nazwa,
                        wpis.kosztNauki,
                        wymagane,
                        wpis.opisEfektu,
                        wpis.bonusAtaku,
                        wpis.bonusObrony,
                        bonusyPrzychodu
                ));
            }
            return new DrzewkoTechnologii(definicje);
        } catch (JsonParseException | IllegalArgumentException blad) {
            throw new BladPersystencjiException("Niepoprawny format konfiguracji technologii (" + zrodlo + "): " + blad.getMessage(), blad );
        }
    }

    private Map<TypZasobu, Integer> konwertujBonusyPrzychodu(Map<String, Integer> suroweBonusy) {
        if (suroweBonusy == null || suroweBonusy.isEmpty()) {
            return Map.of();
        }
        Map<TypZasobu, Integer> wynik = new EnumMap<>(TypZasobu.class);
        for (Map.Entry<String, Integer> wpis : suroweBonusy.entrySet()) {
            TypZasobu zasob = TypZasobu.valueOf(wpis.getKey());
            Integer wartosc = wpis.getValue();
            if (wartosc == null || wartosc < 0) {
                throw new IllegalArgumentException("Niepoprawna wartosc bonusu dla zasobu: " + zasob);
            }
            wynik.put(zasob, wartosc);
        }
        return wynik;
    }
}
