package gra.gui;

import gra.model.DrzewkoTechnologii;
import gra.model.Gracz;
import gra.model.NiedozwolonyRuchException;
import gra.model.SilnikGry;
import gra.model.Technologia;
import gra.model.TypZasobu;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

public class DrzewkoTechnologiiController {

    private static final String SCIEZKA_FXML = "/gra/gui/drzewko-technologii.fxml";
    private static final String SCIEZKA_CSS = "/gra/gui/styl.css";

    @FXML private Label etykietaNauki;
    @FXML private Label etykietaAktywnegoBadania;
    @FXML private Label etykietaPostepu;
    @FXML private ProgressBar pasekPostepu;
    @FXML private VBox kontenerTechnologii;
    @FXML private Label etykietaStatusuOkna;
    @FXML private Button przyciskZamknij;

    private SilnikGry silnikGry;
    private Consumer<String> naKomunikat;
    private Consumer<String> naBlad;
    private Stage okno;

    public static void otworzOkno(
            Window wlasciciel,
            SilnikGry silnikGry,
            Consumer<String> naKomunikat,
            Consumer<String> naBlad
    ) {
        if (silnikGry == null) {
            raportuj(naBlad, "Brak aktywnej gry do wyswietlenia drzewka technologii.");
            return;
        }
        try {
            URL zasobFxml = DrzewkoTechnologiiController.class.getResource(SCIEZKA_FXML);
            if (zasobFxml == null) {
                raportuj(naBlad, "Nie znaleziono pliku widoku: " + SCIEZKA_FXML);
                return;
            }
            FXMLLoader loader = new FXMLLoader(zasobFxml);
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Drzewko technologii");
            if (wlasciciel != null) {
                stage.initOwner(wlasciciel);
            }
            stage.initModality(Modality.WINDOW_MODAL);

            Scene scene = new Scene(root, 720, 580);
            URL zasobCss = DrzewkoTechnologiiController.class.getResource(SCIEZKA_CSS);
            if (zasobCss != null) {
                scene.getStylesheets().add(zasobCss.toExternalForm());
            }
            stage.setScene(scene);

            DrzewkoTechnologiiController controller = loader.getController();
            controller.inicjalizuj(stage, silnikGry, naKomunikat, naBlad);

            stage.showAndWait();
        } catch (IOException e) {
            raportuj(naBlad, "Nie udalo sie otworzyc okna drzewka technologii: " + e.getMessage());
        }
    }

    private void inicjalizuj(
            Stage okno,
            SilnikGry silnikGry,
            Consumer<String> naKomunikat,
            Consumer<String> naBlad
    ) {
        this.okno = okno;
        this.silnikGry = silnikGry;
        this.naKomunikat = naKomunikat;
        this.naBlad = naBlad;
        odswiezWidok();
    }

    private void odswiezWidok() {
        Gracz graczLudzki = pobierzGraczaLudzkiego();
        DrzewkoTechnologii drzewko = silnikGry.getDrzewkoTechnologii();

        int zapasNauki = graczLudzki.getZasoby().getOrDefault(TypZasobu.NAUKA, 0);
        etykietaNauki.setText("Zapas nauki: " + zapasNauki);

        Technologia aktywne = graczLudzki.getAktywneBadanie();
        if (aktywne == null) {
            etykietaAktywnegoBadania.setText("Brak aktywnego badania");
            etykietaPostepu.setText("");
            pasekPostepu.setProgress(0.0);
        } else {
            etykietaAktywnegoBadania.setText("Aktywne badanie: " + aktywne.getNazwa() + " (" + aktywne.getKod() + ")");
            etykietaPostepu.setText(aktywne.getAktualnyPostep() + " / " + aktywne.getKosztNauki() + " nauki");
            double postep = aktywne.getKosztNauki() > 0
                    ? (double) aktywne.getAktualnyPostep() / aktywne.getKosztNauki()
                    : 0.0;
            pasekPostepu.setProgress(Math.max(0.0, Math.min(1.0, postep)));
        }

        kontenerTechnologii.getChildren().clear();
        List<Technologia> wszystkie = drzewko.pobierzWszystkieTechnologie();
        for (Technologia technologia : wszystkie) {
            kontenerTechnologii.getChildren().add(utworzKarteTechnologii(technologia, graczLudzki, drzewko));
        }
    }

    private VBox utworzKarteTechnologii(Technologia technologia, Gracz gracz, DrzewkoTechnologii drzewko) {
        StatusTechnologii status = okreslStatus(technologia, gracz);

        VBox karta = new VBox(6);
        karta.getStyleClass().addAll("karta-tech", klasaCssDlaStatusu(status));
        if (okno == null || okno.getScene() == null || okno.getScene().getStylesheets().isEmpty()) {
            karta.setStyle(domyslnyStylKarty(status));
        }

        HBox wierszNaglowka = new HBox(10);
        wierszNaglowka.setAlignment(Pos.CENTER_LEFT);

        Label etykietaNazwy = new Label(technologia.getNazwa() + " [" + technologia.getKod() + "]");
        etykietaNazwy.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #f8fafc;");

        Label etykietaKosztu = new Label("Koszt: " + technologia.getKosztNauki() + " nauki");
        etykietaKosztu.setStyle("-fx-font-size: 12px; -fx-text-fill: #fde68a;");

        Region odstep = new Region();
        HBox.setHgrow(odstep, Priority.ALWAYS);

        Label etykietaStatusu = new Label(etykietaDlaStatusu(status, gracz));
        etykietaStatusu.setStyle(stylEtykietyStatusu(status));

        wierszNaglowka.getChildren().addAll(etykietaNazwy, etykietaKosztu, odstep, etykietaStatusu);

        String opisEfektu = drzewko.pobierzOpisEfektu(technologia.getKod());
        Label etykietaEfektu = new Label("Efekt: " + (opisEfektu.isBlank() ? "brak" : opisEfektu));
        etykietaEfektu.setWrapText(true);
        etykietaEfektu.setStyle("-fx-font-size: 13px; -fx-text-fill: #e2e8f0;");

        Set<String> wymagania = technologia.getWymaganeKody();
        String tekstWymagan = wymagania.isEmpty()
                ? "Wymagane technologie: brak"
                : "Wymagane technologie: " + String.join(", ", wymagania);
        Label etykietaWymagan = new Label(tekstWymagan);
        etykietaWymagan.setStyle("-fx-font-size: 12px; -fx-text-fill: #94a3b8;");

        HBox wierszDolny = new HBox(10);
        wierszDolny.setAlignment(Pos.CENTER_LEFT);
        Region odstepDolny = new Region();
        HBox.setHgrow(odstepDolny, Priority.ALWAYS);
        wierszDolny.getChildren().addAll(etykietaWymagan, odstepDolny);

        if (status == StatusTechnologii.DOSTEPNA) {
            Button przyciskBadaj = new Button("Badaj");
            przyciskBadaj.setOnAction(event -> rozpocznijBadanie(technologia));
            wierszDolny.getChildren().add(przyciskBadaj);
        }

        karta.getChildren().addAll(wierszNaglowka, etykietaEfektu, wierszDolny);
        return karta;
    }

    private void rozpocznijBadanie(Technologia technologia) {
        Gracz graczLudzki = pobierzGraczaLudzkiego();
        if (silnikGry.getAktywnyGracz() != graczLudzki) {
            String komunikat = "Mozna zmieniac badania tylko podczas swojej tury.";
            etykietaStatusuOkna.setText(komunikat);
            raportuj(naBlad, komunikat);
            return;
        }
        try {
            silnikGry.rozpocznijBadanie(technologia.getKod());
            String komunikat = "Rozpoczeto badanie technologii: " + technologia.getNazwa() + ".";
            etykietaStatusuOkna.setText(komunikat);
            raportuj(naKomunikat, komunikat);
            odswiezWidok();
        } catch (NiedozwolonyRuchException e) {
            etykietaStatusuOkna.setText(e.getMessage());
            raportuj(naBlad, e.getMessage());
        }
    }

    @FXML
    private void obsluzZamknij() {
        if (okno != null) {
            okno.close();
        }
    }

    private Gracz pobierzGraczaLudzkiego() {
        for (Gracz gracz : silnikGry.getGracze()) {
            if (!gracz.isSterowanyPrzezAI()) {
                return gracz;
            }
        }
        return silnikGry.getGracze().get(0);
    }

    private StatusTechnologii okreslStatus(Technologia technologia, Gracz gracz) {
        if (gracz.czyZbadanoTechnologie(technologia.getKod())) {
            return StatusTechnologii.ZBADANA;
        }
        Technologia aktywne = gracz.getAktywneBadanie();
        if (aktywne != null && aktywne.getKod().equals(technologia.getKod())) {
            return StatusTechnologii.W_TRAKCIE;
        }
        if (technologia.czySpelniaWymagania(gracz.getZbadaneTechnologie())) {
            return StatusTechnologii.DOSTEPNA;
        }
        return StatusTechnologii.ZABLOKOWANA;
    }

    private String klasaCssDlaStatusu(StatusTechnologii status) {
        return switch (status) {
            case ZBADANA -> "karta-tech-zbadana";
            case W_TRAKCIE -> "karta-tech-aktywna";
            case DOSTEPNA -> "karta-tech-dostepna";
            case ZABLOKOWANA -> "karta-tech-zablokowana";
        };
    }

    private String domyslnyStylKarty(StatusTechnologii status) {
        String baza = "-fx-padding: 10 12 10 12; -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-width: 1.5; ";
        return switch (status) {
            case ZBADANA -> baza + "-fx-background-color: #dcfce7; -fx-border-color: #22c55e;";
            case W_TRAKCIE -> baza + "-fx-background-color: #dbeafe; -fx-border-color: #3b82f6;";
            case DOSTEPNA -> baza + "-fx-background-color: #ffffff; -fx-border-color: #94a3b8;";
            case ZABLOKOWANA -> baza + "-fx-background-color: #f1f5f9; -fx-border-color: #cbd5e1; -fx-opacity: 0.78;";
        };
    }

    private String etykietaDlaStatusu(StatusTechnologii status, Gracz gracz) {
        return switch (status) {
            case ZBADANA -> "Zbadana";
            case W_TRAKCIE -> {
                Technologia aktywne = gracz.getAktywneBadanie();
                yield aktywne != null
                        ? "W trakcie (" + aktywne.getAktualnyPostep() + "/" + aktywne.getKosztNauki() + ")"
                        : "W trakcie";
            }
            case DOSTEPNA -> "Dostepna";
            case ZABLOKOWANA -> "Zablokowana";
        };
    }

    private String stylEtykietyStatusu(StatusTechnologii status) {
        String baza = "-fx-font-size: 12px; -fx-font-weight: bold; -fx-padding: 2 8 2 8; -fx-background-radius: 10; ";
        return switch (status) {
            case ZBADANA -> baza + "-fx-background-color: #16a34a; -fx-text-fill: white;";
            case W_TRAKCIE -> baza + "-fx-background-color: #2563eb; -fx-text-fill: white;";
            case DOSTEPNA -> baza + "-fx-background-color: #f59e0b; -fx-text-fill: white;";
            case ZABLOKOWANA -> baza + "-fx-background-color: #94a3b8; -fx-text-fill: white;";
        };
    }

    private static void raportuj(Consumer<String> odbiorca, String wiadomosc) {
        if (odbiorca != null && wiadomosc != null) {
            odbiorca.accept(wiadomosc);
        }
    }

    private enum StatusTechnologii {
        ZBADANA,
        W_TRAKCIE,
        DOSTEPNA,
        ZABLOKOWANA
    }
}
