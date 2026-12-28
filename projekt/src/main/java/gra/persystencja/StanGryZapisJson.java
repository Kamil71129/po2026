package gra.persystencja;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import gra.model.AbstrakcyjnaJednostka;
import gra.model.DrzewkoTechnologii;
import gra.model.FabrykaJednostek;
import gra.model.Gracz;
import gra.model.Heks;
import gra.model.Jednostka;
import gra.model.Lucznik;
import gra.model.MapaHeksagonalna;
import gra.model.Osada;
import gra.model.Osadnik;
import gra.model.SilnikGry;
import gra.model.Technologia;
import gra.model.TypJednostki;
import gra.model.TypTerenu;
import gra.model.TypZasobu;
import gra.model.Wojownik;
import gra.model.Zwiadowca;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class StanGryZapisJson implements RepozytoriumStanuGry {
    private final Path sciezkaPliku;
    private final Gson gson;
    private final DrzewkoTechnologii drzewkoTechnologii;

    public StanGryZapisJson(Path sciezkaPliku) {
        this(sciezkaPliku, new DrzewkoTechnologii());
    }

    public StanGryZapisJson(Path sciezkaPliku, DrzewkoTechnologii drzewkoTechnologii) {
        if (sciezkaPliku == null) {
            throw new IllegalArgumentException("Sciezka pliku zapisu nie moze byc pusta.");
        }
        this.sciezkaPliku = sciezkaPliku;
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        this.drzewkoTechnologii = (drzewkoTechnologii != null) ? drzewkoTechnologii : new DrzewkoTechnologii();
    }

    public Path getSciezkaPliku() {
        return sciezkaPliku;
    }

    @Override
    public void zapisz(SilnikGry silnikGry) {
        if (silnikGry == null) {
            throw new IllegalArgumentException("Silnik gry do zapisu nie moze byc pusty.");
        }

        StanGryDane dane;
        synchronized (silnikGry) {
            dane = konwertujDoDto(silnikGry);
        }

        try {
            Path katalogNadrzedny = sciezkaPliku.getParent();
            if (katalogNadrzedny != null) {
                Files.createDirectories(katalogNadrzedny);
            }
            String json = gson.toJson(dane);
            Files.writeString(sciezkaPliku, json, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new BladPersystencjiException("Nie udalo sie zapisac stanu gry do pliku: " + sciezkaPliku, e);
        }
    }

    @Override
    public SilnikGry wczytaj() {
        if (!Files.exists(sciezkaPliku)) {
            throw new BladPersystencjiException("Plik zapisu nie istnieje: " + sciezkaPliku);
        }

        try {
            String json = Files.readString(sciezkaPliku, StandardCharsets.UTF_8);
            StanGryDane dane = gson.fromJson(json, StanGryDane.class);
            if (dane == null) {
                throw new BladPersystencjiException("Plik zapisu jest pusty: " + sciezkaPliku);
            }
            return odtworzZDto(dane);
        } catch (IOException e) {
            throw new BladPersystencjiException("Nie udalo sie odczytac pliku zapisu: " + sciezkaPliku, e);
        } catch (JsonSyntaxException | IllegalArgumentException e) {
            throw new BladPersystencjiException("Niepoprawny format danych w pliku zapisu: " + sciezkaPliku, e);
        }
    }

    private StanGryDane konwertujDoDto(SilnikGry silnikGry) {
        List<HeksDane> heksyDane = new ArrayList<>();
        for (Heks heks : silnikGry.getMapa().getHeksy().values()) {
            heksyDane.add(new HeksDane(
                    heks.getWspolrzednaQ(),
                    heks.getWspolrzednaR(),
                    heks.getTeren().name(),
                    heks.isOdkryty()
            ));
        }

        List<GraczDane> graczeDane = new ArrayList<>();
        List<JednostkaDane> jednostkiDane = new ArrayList<>();
        List<OsadaDane> osadyDane = new ArrayList<>();

        for (Gracz gracz : silnikGry.getGracze()) {
            Map<String, Integer> zasoby = new LinkedHashMap<>();
            for (Map.Entry<TypZasobu, Integer> wpis : gracz.getZasoby().entrySet()) {
                zasoby.put(wpis.getKey().name(), wpis.getValue());
            }

            Set<String> kodyTechnologii = new HashSet<>();
            for (Technologia technologia : gracz.getZbadaneTechnologie()) {
                kodyTechnologii.add(technologia.getKod());
            }

            Technologia aktywneBadanie = gracz.getAktywneBadanie();
            String kodAktywnegoBadania = aktywneBadanie == null ? null : aktywneBadanie.getKod();
            int postepAktywnegoBadania = aktywneBadanie == null ? 0 : aktywneBadanie.getAktualnyPostep();

            graczeDane.add(new GraczDane(
                    gracz.getNazwa(),
                    gracz.isSterowanyPrzezAI(),
                    zasoby,
                    kodyTechnologii,
                    kodAktywnegoBadania,
                    postepAktywnegoBadania
            ));

            for (Jednostka jednostka : gracz.getJednostki()) {
                if (!jednostka.czyZyje() || jednostka.getPozycja() == null) {
                    continue;
                }
                Heks pozycja = jednostka.getPozycja();
                jednostkiDane.add(new JednostkaDane(
                        jednostka.getIdentyfikator(),
                        okreslTypJednostki(jednostka).name(),
                        gracz.getNazwa(),
                        jednostka.getPunktyZycia(),
                        jednostka.getPozostalyRuch(),
                        pozycja.getWspolrzednaQ(),
                        pozycja.getWspolrzednaR()
                ));
            }

            for (Osada osada : gracz.getOsady()) {
                Heks polozenie = osada.getPolozenie();
                osadyDane.add(new OsadaDane(
                        osada.getNazwa(),
                        gracz.getNazwa(),
                        osada.getPoziom(),
                        polozenie.getWspolrzednaQ(),
                        polozenie.getWspolrzednaR(),
                        osada.getBudynki()
                ));
            }
        }

        return new StanGryDane(
                silnikGry.getNumerTury(),
                silnikGry.getIndeksAktywnegoGracza(),
                heksyDane,
                graczeDane,
                jednostkiDane,
                osadyDane
        );
    }

    private SilnikGry odtworzZDto(StanGryDane dane) {
        MapaHeksagonalna mapa = new MapaHeksagonalna();
        for (HeksDane heksDane : dane.getHeksy()) {
            TypTerenu teren = TypTerenu.valueOf(heksDane.getTypTerenu());
            Heks heks = new Heks(heksDane.getWspolrzednaQ(), heksDane.getWspolrzednaR(), teren);
            if (heksDane.isOdkryty()) {
                heks.odkryj();
            }
            mapa.dodajHeks(heks);
        }

        DrzewkoTechnologii drzewko = this.drzewkoTechnologii;
        List<Gracz> gracze = new ArrayList<>();
        Map<String, Gracz> graczePoNazwie = new HashMap<>();

        for (GraczDane graczDane : dane.getGracze()) {
            Gracz gracz = new Gracz(graczDane.getNazwa(), graczDane.isSterowanyPrzezAI());

            Map<TypZasobu, Integer> zasoby = new EnumMap<>(TypZasobu.class);
            for (Map.Entry<String, Integer> wpis : graczDane.getZasoby().entrySet()) {
                zasoby.put(TypZasobu.valueOf(wpis.getKey()), wpis.getValue());
            }
            gracz.dodajZasoby(zasoby);

            for (String kod : graczDane.getKodyZbadanychTechnologii()) {
                Technologia technologia = drzewko.utworzTechnologie(kod);
                technologia.dodajPostep(technologia.getKosztNauki());
                gracz.odblokujTechnologie(technologia);
            }

            if (graczDane.getKodAktywnegoBadania() != null && !graczDane.getKodAktywnegoBadania().isBlank()) {
                Technologia aktywne = drzewko.utworzTechnologie(graczDane.getKodAktywnegoBadania());
                aktywne.dodajPostep(graczDane.getPostepAktywnegoBadania());
                gracz.ustawAktywneBadanie(aktywne);
            }

            gracze.add(gracz);
            graczePoNazwie.put(gracz.getNazwa(), gracz);
        }

        for (OsadaDane osadaDane : dane.getOsady()) {
            Gracz wlasciciel = graczePoNazwie.get(osadaDane.getNazwaWlasciciela());
            Heks polozenie = mapa.pobierzHeks(osadaDane.getPolozenieQ(), osadaDane.getPolozenieR());
            if (wlasciciel == null || polozenie == null) {
                throw new BladPersystencjiException("Niepoprawne powiazanie osady w pliku zapisu: " + osadaDane.getNazwa());
            }
            Osada osada = new Osada(osadaDane.getNazwa(), polozenie);
            for (int poziom = 1; poziom < osadaDane.getPoziom(); poziom++) {
                osada.rozbuduj();
            }
            for (String budynek : osadaDane.getBudynki()) {
                osada.dodajBudynek(budynek);
            }
            wlasciciel.dodajOsade(osada);
        }

        for (JednostkaDane jednostkaDane : dane.getJednostki()) {
            Gracz wlasciciel = graczePoNazwie.get(jednostkaDane.getNazwaWlasciciela());
            Heks pozycja = mapa.pobierzHeks(jednostkaDane.getPozycjaQ(), jednostkaDane.getPozycjaR());
            if (wlasciciel == null || pozycja == null) {
                throw new BladPersystencjiException(
                        "Niepoprawne powiazanie jednostki w pliku zapisu: " + jednostkaDane.getIdentyfikator()
                );
            }
            TypJednostki typ = TypJednostki.valueOf(jednostkaDane.getTypJednostki());
            Jednostka jednostka = FabrykaJednostek.utworzJednostke(typ, jednostkaDane.getIdentyfikator(), pozycja);
            if (jednostka instanceof AbstrakcyjnaJednostka abstrakcyjna) {
                abstrakcyjna.odtworzStan(jednostkaDane.getPunktyZycia(), jednostkaDane.getPozostalyRuch());
            }
            wlasciciel.dodajJednostke(jednostka);
        }

        return new SilnikGry(mapa, gracze, dane.getNumerTury(), dane.getIndeksAktywnegoGracza(), this.drzewkoTechnologii);
    }

    private TypJednostki okreslTypJednostki(Jednostka jednostka) {
        if (jednostka instanceof Zwiadowca) {
            return TypJednostki.ZWIADOWCA;
        }
        if (jednostka instanceof Wojownik) {
            return TypJednostki.WOJOWNIK;
        }
        if (jednostka instanceof Osadnik) {
            return TypJednostki.OSADNIK;
        }
        if (jednostka instanceof Lucznik) {
            return TypJednostki.LUCZNIK;
        }
        throw new BladPersystencjiException("Nieobslugiwany typ jednostki przy zapisie: " + jednostka.getClass().getName());
    }
}
