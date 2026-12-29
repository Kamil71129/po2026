package gra.gui;

import gra.model.DrzewkoTechnologii;
import gra.model.Gracz;
import gra.model.Jednostka;
import gra.model.NiedozwolonyRuchException;
import gra.model.Osada;
import gra.model.SilnikGry;
import gra.model.TypJednostki;
import gra.model.TypZasobu;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class PanelOsadyWidok {

    private record OpcjaBudynku(String nazwa, String opisEfektu) {
    }

    private static final List<OpcjaBudynku> BUDYNKI = List.of(
            new OpcjaBudynku("Spichlerz", "+4 Zywnosci/ture"),
            new OpcjaBudynku("Biblioteka", "+3 Nauki/ture"),
            new OpcjaBudynku("Koszary", "+4 Produkcji/ture"),
            new OpcjaBudynku("Targowisko", "+4 Zlota/ture")
    );

    public void wypelnijAkcjeOsady(
            VBox kontener,
            SilnikGry silnikGry,
            Osada osada,
            Consumer<String> naKomunikat,
            Consumer<String> naBlad
    ) {
        if (kontener == null || silnikGry == null || osada == null) {
            return;
        }

        if (!kontener.getChildren().isEmpty()) {
            kontener.getChildren().add(new Separator());
        }

        Gracz graczLudzki = pobierzGraczaLudzkiego(silnikGry);

        // 1. Naglowek osady i rozbudowa
        Label naglowekOsady = new Label("Osada: " + osada.getNazwa() + " (Poziom " + osada.getPoziom() + ")");
        naglowekOsady.getStyleClass().add("naglowek-sekcji");
        naglowekOsady.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        kontener.getChildren().add(naglowekOsady);

        String kosztRozbudowy = formatujKoszt(osada.obliczKosztRozbudowy());
        Button przyciskRozbuduj = utworzPrzycisk("Rozbuduj osade (" + kosztRozbudowy + ")");
        przyciskRozbuduj.setOnAction(event -> {
            try {
                silnikGry.rozbudujOsade(osada.getNazwa());
                raportuj(naKomunikat, "Rozbudowano osade " + osada.getNazwa() + " do poziomu " + osada.getPoziom() + ".");
            } catch (NiedozwolonyRuchException e) {
                raportuj(naBlad, e.getMessage());
            }
        });
        kontener.getChildren().add(przyciskRozbuduj);

        // 2. Sekcja Rekrutacja
        Label naglowekRekrutacji = new Label("Rekrutacja:");
        naglowekRekrutacji.getStyleClass().add("podnaglowek-sekcji");
        naglowekRekrutacji.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #334155; -fx-padding: 4 0 0 0;");
        kontener.getChildren().add(naglowekRekrutacji);

        for (TypJednostki typ : TypJednostki.values()) {
            String koszt = formatujKoszt(typ.getKosztRekrutacji());
            String wymaganaTech = typ.getWymaganaTechnologia();
            boolean brakTechnologii = wymaganaTech != null && !graczLudzki.czyZbadanoTechnologie(wymaganaTech);

            String tekstPrzycisku = formatujNazweJednostki(typ) + " (" + koszt + ")";
            if (brakTechnologii) {
                String kodWymagany = DrzewkoTechnologii.KOD_LUCZNICTWO.equals(wymaganaTech)
                        ? "wymaga: Lucznictwo"
                        : "wymaga: " + wymaganaTech;
                tekstPrzycisku += " [" + kodWymagany + "]";
            }

            Button przyciskRekrutuj = utworzPrzycisk(tekstPrzycisku);
            przyciskRekrutuj.setOnAction(event -> {
                try {
                    Jednostka jednostka = silnikGry.rekrutujJednostke(osada.getNazwa(), typ);
                    raportuj(naKomunikat, "Zrekrutowano " + jednostka.getNazwa()
                            + " (" + jednostka.getIdentyfikator() + ") w osadzie " + osada.getNazwa() + ".");
                } catch (NiedozwolonyRuchException e) {
                    raportuj(naBlad, e.getMessage());
                }
            });
            kontener.getChildren().add(przyciskRekrutuj);
        }

        // 3. Sekcja Budynki
        String kosztBudynku = formatujKoszt(osada.obliczKosztBudynku());
        Label naglowekBudynkow = new Label("Budynki (" + kosztBudynku + "):");
        naglowekBudynkow.getStyleClass().add("podnaglowek-sekcji");
        naglowekBudynkow.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #334155; -fx-padding: 4 0 0 0;");
        kontener.getChildren().add(naglowekBudynkow);

        for (OpcjaBudynku opcja : BUDYNKI) {
            boolean juzZbudowano = czyPosiadaBudynek(osada, opcja.nazwa());
            String etykieta = juzZbudowano
                    ? opcja.nazwa() + " (" + opcja.opisEfektu() + ") — (zbudowano)"
                    : opcja.nazwa() + " (" + opcja.opisEfektu() + ")";

            Button przyciskBudynek = utworzPrzycisk(etykieta);
            if (juzZbudowano) {
                przyciskBudynek.setDisable(true);
            } else {
                przyciskBudynek.setOnAction(event -> {
                    try {
                        silnikGry.zbudujBudynek(osada.getNazwa(), opcja.nazwa());
                        raportuj(naKomunikat, "Zbudowano " + opcja.nazwa() + " w osadzie " + osada.getNazwa() + ".");
                    } catch (NiedozwolonyRuchException e) {
                        raportuj(naBlad, e.getMessage());
                    }
                });
            }
            kontener.getChildren().add(przyciskBudynek);
        }
    }

    private Button utworzPrzycisk(String tekst) {
        Button przycisk = new Button(tekst);
        przycisk.setMaxWidth(Double.MAX_VALUE);
        przycisk.setWrapText(true);
        return przycisk;
    }

    private boolean czyPosiadaBudynek(Osada osada, String nazwaBudynku) {
        for (String istniejacy : osada.getBudynki()) {
            if (istniejacy.equalsIgnoreCase(nazwaBudynku)) {
                return true;
            }
        }
        return false;
    }

    private Gracz pobierzGraczaLudzkiego(SilnikGry silnikGry) {
        for (Gracz gracz : silnikGry.getGracze()) {
            if (!gracz.isSterowanyPrzezAI()) {
                return gracz;
            }
        }
        return silnikGry.getGracze().get(0);
    }

    private String formatujNazweJednostki(TypJednostki typ) {
        return switch (typ) {
            case ZWIADOWCA -> "Zwiadowca";
            case WOJOWNIK -> "Wojownik";
            case OSADNIK -> "Osadnik";
            case LUCZNIK -> "Lucznik";
        };
    }

    private String formatujKoszt(Map<TypZasobu, Integer> koszt) {
        if (koszt == null || koszt.isEmpty()) {
            return "darmowe";
        }
        List<String> elementy = new ArrayList<>();
        dodajJesliDodatni(elementy, koszt, TypZasobu.ZYWNOSC, "Zyw");
        dodajJesliDodatni(elementy, koszt, TypZasobu.PRODUKCJA, "Prod");
        dodajJesliDodatni(elementy, koszt, TypZasobu.ZLOTO, "Zlo");
        dodajJesliDodatni(elementy, koszt, TypZasobu.NAUKA, "Nau");
        return elementy.isEmpty() ? "darmowe" : String.join(", ", elementy);
    }

    private void dodajJesliDodatni(List<String> elementy, Map<TypZasobu, Integer> koszt, TypZasobu typ, String skrot) {
        int wartosc = koszt.getOrDefault(typ, 0);
        if (wartosc > 0) {
            elementy.add(wartosc + " " + skrot);
        }
    }

    private void raportuj(Consumer<String> odbiorca, String wiadomosc) {
        if (odbiorca != null && wiadomosc != null) {
            odbiorca.accept(wiadomosc);
        }
    }
}
