package gra.gui;

import gra.model.DrzewkoTechnologii;
import gra.model.Gracz;
import gra.model.Heks;
import gra.model.Jednostka;
import gra.model.Lucznik;
import gra.model.Obserwator;
import gra.model.Osada;
import gra.model.Osadnik;
import gra.model.SilnikGry;
import gra.model.TypTerenu;
import gra.model.TypZasobu;
import gra.model.Wojownik;
import gra.model.Zwiadowca;
import gra.persystencja.RepozytoriumStanuGry;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.Node;
import java.util.ArrayList;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.geometry.VPos;
import gra.model.NiedozwolonyRuchException;
import javafx.scene.control.TextInputDialog;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import gra.Main;
import gra.model.ProstaStrategiaAI;
import gra.model.WatekTuryAI;
import gra.persystencja.BladPersystencjiException;
import javafx.scene.control.Alert;
import javafx.stage.Window;

import java.util.List;
import java.util.Map;

public class GraController implements Obserwator {

    @FXML private Label etykietaTury;
    @FXML private Label etykietaZasobow;
    @FXML private Label etykietaSzczegoly;
    @FXML private Label etykietaKomunikatu;
    @FXML private ScrollPane scrollMapy;
    @FXML private Pane planszaMapy;
    @FXML private VBox panelAkcji;
    @FXML private ListView<String> listaZdarzen;
    @FXML private Button przyciskZakonczTure;
    @FXML private Button przyciskTechnologie;
    @FXML private Button przyciskZapisz;
    @FXML private Button przyciskWczytaj;
    @FXML private Button przyciskNowaGra;

    private SilnikGry silnikGry;
    private RepozytoriumStanuGry repozytorium;
    private DrzewkoTechnologii drzewkoTechnologii;
    private final PanelOsadyWidok panelOsadyWidok = new PanelOsadyWidok();
    private Heks wybranyHeks;
    private Jednostka wybranaJednostka;
    private Set<Heks> polaRuchu = new HashSet<>();
    private Set<Heks> polaAtaku = new HashSet<>();
    private boolean turaAIWTrakcie;
    private boolean wyswietlonoKoniecGry;

    public void inicjalizuj(
            SilnikGry silnikGry,
            RepozytoriumStanuGry repozytorium,
            DrzewkoTechnologii drzewkoTechnologii
    ) {
        this.silnikGry = silnikGry;
        this.repozytorium = repozytorium;
        this.drzewkoTechnologii = drzewkoTechnologii;
        this.silnikGry.zarejestrujObserwatora(this);
        scrollMapy.viewportBoundsProperty().addListener((obs, stare, nowe) -> rysujMape());
        listaZdarzen.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    setWrapText(true);
                    setPrefWidth(275);
                    if (czyZdarzenieWroga(item)) {
                        setStyle("-fx-text-fill: #f87171; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #e2e8f0;");
                    }
                }
            }
        });
        odswiezWidok();
    }

    @Override
    public void aktualizuj() {
        Platform.runLater(this::odswiezWidok);
    }

    private void odswiezWidok() {
        if (silnikGry == null) {
            return;
        }
        Gracz graczLudzki = pobierzGraczaLudzkiego();
        Gracz aktywny = silnikGry.getAktywnyGracz();
        etykietaTury.setText("Tura " + silnikGry.getNumerTury() + " | Aktywny: " + aktywny.getNazwa());

        Map<TypZasobu, Integer> zasoby = graczLudzki.getZasoby();
        etykietaZasobow.setText(String.format(
                "Zywnosc: %d  |  Produkcja: %d  |  Nauka: %d  |  Zloto: %d",
                zasoby.getOrDefault(TypZasobu.ZYWNOSC, 0),
                zasoby.getOrDefault(TypZasobu.PRODUKCJA, 0),
                zasoby.getOrDefault(TypZasobu.NAUKA, 0),
                zasoby.getOrDefault(TypZasobu.ZLOTO, 0)
        ));

        List<String> noweZdarzenia = silnikGry.pobierzIOczyscZdarzenia();
        if (!noweZdarzenia.isEmpty()) {
            listaZdarzen.getItems().addAll(noweZdarzenia);
            listaZdarzen.scrollTo(listaZdarzen.getItems().size() - 1);
        }

        przeliczZasiegWybranejJednostki();
        rysujMape();
        odswiezSzczegoly();
        odswiezAkcje();
        sprawdzKoniecGry();
    }

    private void rysujMape() {
        if (silnikGry == null) {
            return;
        }
        planszaMapy.getChildren().clear();
        Gracz graczLudzki = pobierzGraczaLudzkiego();

        int promienMapy = obliczPromienMapy();
        double dostepnaSzerokosc = scrollMapy.getViewportBounds().getWidth();
        double dostepnaWysokosc = scrollMapy.getViewportBounds().getHeight();
        if (dostepnaSzerokosc <= 1) {
            dostepnaSzerokosc = 780.0;
        }
        if (dostepnaWysokosc <= 1) {
            dostepnaWysokosc = 590.0;
        }

        double maxPromienZSzerokosci = (dostepnaSzerokosc - 24.0) / ((2 * promienMapy + 1.2) * Math.sqrt(3));
        double maxPromienZWysokosci = (dostepnaWysokosc - 24.0) / (3 * promienMapy + 2.4);
        double promienHeksa = Math.max(24.0, Math.min(58.0, Math.min(maxPromienZSzerokosci, maxPromienZWysokosci)));

        double skala = promienHeksa / 44.0;
        double margines = promienHeksa * 1.3;
        double polSzerokosci = Math.max(dostepnaSzerokosc / 2.0, promienMapy * promienHeksa * Math.sqrt(3) + margines);
        double polWysokosci = Math.max(dostepnaWysokosc / 2.0, promienMapy * promienHeksa * 1.5 + margines);
        planszaMapy.setMinSize(polSzerokosci * 2, polWysokosci * 2);
        planszaMapy.setPrefSize(polSzerokosci * 2, polWysokosci * 2);

        List<Node> nakladkiOsad = new ArrayList<>();

        for (Heks heks : silnikGry.getMapa().getHeksy().values()) {
            double srodekX = polSzerokosci + promienHeksa * Math.sqrt(3) * (heks.getWspolrzednaQ() + heks.getWspolrzednaR() / 2.0);
            double srodekY = polWysokosci + promienHeksa * 1.5 * heks.getWspolrzednaR();

            Polygon szesciokat = utworzSzesciokat(srodekX, srodekY, promienHeksa - 1.5);
            szesciokat.setFill(kolorTerenu(heks));

            Osada osadaNaHeksie = heks.isOdkryty() ? znajdzOsadeNaHeksie(heks) : null;
            boolean wybrany = heks.equals(wybranyHeks);
            boolean wZasieguAtaku = polaAtaku.contains(heks);
            boolean wZasieguRuchu = polaRuchu.contains(heks);
            if (wybrany) {
                szesciokat.setStroke(Color.web("#facc15"));
                szesciokat.setStrokeWidth(3.8);
            } else if (wZasieguAtaku) {
                szesciokat.setStroke(Color.web("#ef4444"));
                szesciokat.setStrokeWidth(3.5);
            } else if (wZasieguRuchu) {
                szesciokat.setStroke(Color.web("#ffffff"));
                szesciokat.setStrokeWidth(2.8);
            } else if (osadaNaHeksie != null) {
                boolean wlasnaOsada = graczLudzki.getOsady().contains(osadaNaHeksie);
                szesciokat.setStroke(wlasnaOsada ? Color.web("#f59e0b") : Color.web("#ef4444"));
                szesciokat.setStrokeWidth(3.2);
            } else {
                szesciokat.setStroke(Color.web("#1e293b"));
                szesciokat.setStrokeWidth(1.5);
            }

            szesciokat.setOnMouseClicked(event -> obsluzKlikniecieHeksa(heks));
            planszaMapy.getChildren().add(szesciokat);

            if (!heks.isOdkryty()) {
                Text mgla = utworzTekst("?", srodekX, srodekY, Color.web("#94a3b8"), Math.max(12, (int) Math.round(16 * skala)), true);
                planszaMapy.getChildren().add(mgla);
                continue;
            }

            Jednostka jednostka = heks.getJednostka();
            boolean maZywaJednostke = jednostka != null && jednostka.czyZyje();
            planszaMapy.getChildren().add(
                    IkonyMapy.utworzIkoneTerenu(heks.getTeren(), srodekX, srodekY, skala, maZywaJednostke || osadaNaHeksie != null)
            );

            int rozmiarCzcionki = Math.max(8, (int) Math.round(10 * skala));
            Text wspolrzedne = utworzTekst(
                    heks.getWspolrzednaQ() + "," + heks.getWspolrzednaR(),
                    srodekX, srodekY - 24 * skala, Color.web("#0f172a"), rozmiarCzcionki, false
            );
            planszaMapy.getChildren().add(wspolrzedne);

            if (osadaNaHeksie != null) {
                boolean wlasnaOsada = graczLudzki.getOsady().contains(osadaNaHeksie);
                Color kolorRamkiOsady = wlasnaOsada ? Color.web("#fbbf24") : Color.web("#f87171");
                Color kolorTlaOsady = wlasnaOsada ? Color.web("#0f172a") : Color.web("#450a0a");
                Color kolorTekstuOsady = wlasnaOsada ? Color.web("#fef08a") : Color.web("#fecaca");

                // Jesli na polu osady nie stoi jednostka, pokaz wektorowa wieze zamkowa na srodku heksu
                if (!maZywaJednostke) {
                    planszaMapy.getChildren().add(
                            IkonyMapy.utworzIkoneZamku(srodekX, srodekY - 2 * skala, skala, kolorRamkiOsady, kolorTlaOsady)
                    );
                }

                // Wyrazna plakietka (badge) z nazwa i poziomem osady rysowana na wierzchu wszystkich heksow
                int rozmiarNazwy = Math.max(9, (int) Math.round(11 * skala));
                Text etykietaOsady = utworzTekst(
                        "★ " + osadaNaHeksie.getNazwa() + " [" + osadaNaHeksie.getPoziom() + "]",
                        srodekX, srodekY + 23 * skala, kolorTekstuOsady, rozmiarNazwy, true
                );
                double szerTla = etykietaOsady.getLayoutBounds().getWidth() + 12;
                double wysTla = etykietaOsady.getLayoutBounds().getHeight() + 5;
                Rectangle tloPlakietki = new Rectangle(
                        srodekX - szerTla / 2.0,
                        srodekY + 23 * skala - wysTla / 2.0,
                        szerTla,
                        wysTla
                );
                tloPlakietki.setArcWidth(8);
                tloPlakietki.setArcHeight(8);
                tloPlakietki.setFill(kolorTlaOsady);
                tloPlakietki.setStroke(kolorRamkiOsady);
                tloPlakietki.setStrokeWidth(1.6);
                tloPlakietki.setMouseTransparent(true);

                nakladkiOsad.add(tloPlakietki);
                nakladkiOsad.add(etykietaOsady);
            }

            if (maZywaJednostke) {
                boolean wlasnaJednostka = graczLudzki.getJednostki().contains(jednostka);
                Color kolorJednostki = wlasnaJednostka ? Color.web("#2563eb") : Color.web("#dc2626");

                double srodekZetonuY = srodekY - 3 * skala;
                double promienZetonu = Math.max(9.0, 13.5 * skala);
                Circle zeton = new Circle(srodekX, srodekZetonuY, promienZetonu, kolorJednostki);
                zeton.setStroke(Color.WHITE);
                zeton.setStrokeWidth(2);
                zeton.setMouseTransparent(true);

                Node ikonaJednostki = IkonyMapy.utworzIkoneJednostki(
                        jednostka, srodekX, srodekZetonuY, skala, kolorJednostki
                );

                double szerokoscPaska = 28.0 * skala;
                double pasekY = srodekZetonuY + promienZetonu + 2;
                double procentHp = (double) jednostka.getPunktyZycia() / jednostka.getMaksymalnePunktyZycia();
                Rectangle tloHp = new Rectangle(srodekX - szerokoscPaska / 2, pasekY, szerokoscPaska, 3.5);
                tloHp.setFill(Color.web("#334155"));
                tloHp.setMouseTransparent(true);

                Rectangle pasekHp = new Rectangle(srodekX - szerokoscPaska / 2, pasekY, szerokoscPaska * procentHp, 3.5);
                pasekHp.setFill(procentHp > 0.5 ? Color.web("#22c55e") : Color.web("#f97316"));
                pasekHp.setMouseTransparent(true);

                planszaMapy.getChildren().addAll(zeton, ikonaJednostki, tloHp, pasekHp);

                // Zielona kropka gotowosci ruchu dla wlasnych jednostek z dostepnymi punktami ruchu
                if (wlasnaJednostka && jednostka.getPozostalyRuch() > 0 && czyTuraGraczaLudzkiego() && !silnikGry.czyGraZakonczona()) {
                    Circle kropkaRuchu = new Circle(
                            srodekX + promienZetonu * 0.72,
                            srodekZetonuY - promienZetonu * 0.72,
                            Math.max(2.6, 3.4 * skala),
                            Color.web("#4ade80")
                    );
                    kropkaRuchu.setStroke(Color.web("#0f172a"));
                    kropkaRuchu.setStrokeWidth(1.2);
                    kropkaRuchu.setMouseTransparent(true);
                    planszaMapy.getChildren().add(kropkaRuchu);
                }
            }
        }
        planszaMapy.getChildren().addAll(nakladkiOsad);
    }

    private void odswiezSzczegoly() {
        if (wybranyHeks == null) {
            etykietaSzczegoly.setText("Kliknij dowolny heks na mapie.");
            return;
        }
        if (!wybranyHeks.isOdkryty()) {
            etykietaSzczegoly.setText(String.format(
                    "Pole (%d, %d)\nNieodkryty teren (Mgla wojny).",
                    wybranyHeks.getWspolrzednaQ(), wybranyHeks.getWspolrzednaR()
            ));
            return;
        }

        StringBuilder opis = new StringBuilder();
        TypTerenu teren = wybranyHeks.getTeren();
        opis.append(String.format("Pole (%d, %d) — %s\n", wybranyHeks.getWspolrzednaQ(), wybranyHeks.getWspolrzednaR(), teren));
        opis.append(String.format("Koszt ruchu: %s | Bonus obrony: +%d\n",
                teren.isPrzejezdny() ? teren.getKosztRuchu() : "nieprzejezdny",
                teren.getBonusObrony()));

        Osada osada = znajdzOsadeNaHeksie(wybranyHeks);
        if (osada != null) {
            opis.append(String.format("\nOsada: %s (poziom %d)\nBudynki: %s\n",
                    osada.getNazwa(), osada.getPoziom(),
                    osada.getBudynki().isEmpty() ? "brak" : String.join(", ", osada.getBudynki())));
        }

        Jednostka jednostka = wybranyHeks.getJednostka();
        if (jednostka != null && jednostka.czyZyje()) {
            opis.append(String.format("\nJednostka: %s (%s)\nHP: %d/%d | Atak: %d | Obrona: %d\nRuch: %d/%d",
                    jednostka.getIdentyfikator(), jednostka.getNazwa(),
                    jednostka.getPunktyZycia(), jednostka.getMaksymalnePunktyZycia(),
                    jednostka.getAtak(), jednostka.getObrona(),
                    jednostka.getPozostalyRuch(), jednostka.getZasiegRuchu()));
        }

        etykietaSzczegoly.setText(opis.toString());
    }

    private void obsluzKlikniecieHeksa(Heks kliknietyHeks) {
        if (turaAIWTrakcie || silnikGry.czyGraZakonczona()) {
            wybranyHeks = kliknietyHeks;
            rysujMape();
            odswiezSzczegoly();
            return;
        }

        if (czyTuraGraczaLudzkiego()
                && wybranaJednostka != null
                && (polaRuchu.contains(kliknietyHeks) || polaAtaku.contains(kliknietyHeks))) {
            try {
                String idJednostki = wybranaJednostka.getIdentyfikator();
                silnikGry.wykonajRuchLubAtak(
                        idJednostki,
                        kliknietyHeks.getWspolrzednaQ(),
                        kliknietyHeks.getWspolrzednaR()
                );
                if (wybranaJednostka.czyZyje() && wybranaJednostka.getPozycja() != null) {
                    wybranyHeks = wybranaJednostka.getPozycja();
                }
                else {
                    wybranyHeks = kliknietyHeks;
                }
                pokazKomunikat("Wykonano akcje jednostka " + idJednostki + ".");
                odswiezWidok();
            } catch (NiedozwolonyRuchException blad) {
                pokazBlad(blad.getMessage());
            }
            return;
        }

        wybranyHeks = kliknietyHeks;
        przeliczZasiegWybranejJednostki();
        rysujMape();
        odswiezSzczegoly();
        odswiezAkcje();
    }

    private void przeliczZasiegWybranejJednostki() {
        polaRuchu.clear();
        polaAtaku.clear();
        wybranaJednostka = null;

        if (wybranyHeks == null || !czyTuraGraczaLudzkiego() || silnikGry.czyGraZakonczona() || turaAIWTrakcie) {
            return;
        }

        Gracz graczLudzki = pobierzGraczaLudzkiego();
        Jednostka jednostka = wybranyHeks.getJednostka();
        if (jednostka == null || !jednostka.czyZyje() || !graczLudzki.getJednostki().contains(jednostka)) {
            return;
        }

        wybranaJednostka = jednostka;
        for (Heks kandydat : silnikGry.getMapa().getHeksy().values()) {
            if(kandydat.equals(wybranyHeks) || !kandydat.isOdkryty()) {
                continue;
            }
            Jednostka naHeksie = kandydat.getJednostka();
            if (naHeksie == null) {
                if (kandydat.getTeren().isPrzejezdny()) {
                    int koszt = silnikGry.obliczKosztRuchu(jednostka, kandydat, false);
                    if (koszt <= jednostka.getPozostalyRuch()) {
                        polaRuchu.add(kandydat);
                    }
                }
            } else if (naHeksie.czyZyje() && !graczLudzki.getJednostki().contains(naHeksie)) {
                int odleglosc = wybranyHeks.obliczOdlegloscDo(kandydat);
                boolean wZasieguAtaku;
                if (jednostka instanceof Lucznik lucznik) {
                    wZasieguAtaku = odleglosc >= 1 && odleglosc <= lucznik.getZasiegAtaku();
                } else {
                    wZasieguAtaku = odleglosc == 1
                            && kandydat.getTeren().isPrzejezdny()
                            && jednostka.getPozostalyRuch() >= 1;
                }
                if (wZasieguAtaku) {
                    polaAtaku.add(kandydat);
                }
            }
        }
    }

    private void odswiezAkcje() {
        panelAkcji.getChildren().clear();
        if (wybranyHeks == null || !czyTuraGraczaLudzkiego() || silnikGry.czyGraZakonczona() || turaAIWTrakcie) {
            return;
        }

        Gracz graczLudzki = pobierzGraczaLudzkiego();
        Jednostka jednostka = wybranyHeks.getJednostka();
        if (jednostka != null && jednostka.czyZyje() && graczLudzki.getJednostki().contains(jednostka)) {
            if (jednostka.getPunktyZycia() < jednostka.getMaksymalnePunktyZycia()) {
                Button przyciskUlecz = new Button(String.format(
                        "Ulecz (+%d HP | %d Zywn)",
                        SilnikGry.PUNKTY_LECZENIA, SilnikGry.KOSZT_LECZENIA_ZYWNOSC
                ));
                przyciskUlecz.setMaxWidth(Double.MAX_VALUE);
                przyciskUlecz.setOnAction(e -> {
                   try {
                       silnikGry.uleczJednostke(jednostka.getIdentyfikator());
                       pokazKomunikat("Uleczono jednostke " + jednostka.getIdentyfikator() + ".");
                   } catch (NiedozwolonyRuchException blad) {
                       pokazBlad(blad.getMessage());
                   }
                });
                panelAkcji.getChildren().add(przyciskUlecz);
            }

            if (jednostka instanceof Osadnik) {
                Button przyciskZalozOsade = new Button("Zaloz osade");
                przyciskZalozOsade.setMaxWidth(Double.MAX_VALUE);
                przyciskZalozOsade.setOnAction(event -> obsluzZalozenieOsady(jednostka));
                panelAkcji.getChildren().add(przyciskZalozOsade);
            }
        }

        Osada osada = znajdzOsadeNaHeksie(wybranyHeks);
        if (osada != null && graczLudzki.getOsady().contains(osada)) {
            panelOsadyWidok.wypelnijAkcjeOsady(
                    panelAkcji,
                    silnikGry,
                    osada,
                    this::pokazKomunikat,
                    this::pokazBlad
            );
        }
    }

    private void obsluzZalozenieOsady(Jednostka osadnik) {
        TextInputDialog dialog = new TextInputDialog("NowaOsada");
        dialog.setTitle("Zakladanie osady");
        dialog.setHeaderText("Podaj jednowyrazowa nazwe nowej osady:");
        dialog.setContentText("Nazwa:");

        Optional<String> wynik = dialog.showAndWait();
        if (wynik.isEmpty()) {
            return;
        }
        String nazwa =  wynik.get().trim();
        if (nazwa.isEmpty() || nazwa.contains(" ")) {
            pokazBlad("Nazwa osady musi byc 1 wyrazem bez spacji.");
            return;
        }
        try {
            silnikGry.zalozOsade(osadnik.getIdentyfikator(), nazwa);
            pokazKomunikat("Zalozono nowa osade " + nazwa);
        } catch (NiedozwolonyRuchException | IllegalArgumentException blad) {
            pokazBlad(blad.getMessage());
        }
    }

    private boolean czyTuraGraczaLudzkiego() {
        return silnikGry != null && !silnikGry.getAktywnyGracz().isSterowanyPrzezAI();
    }

    private void pokazKomunikat(String tresc) {
        etykietaKomunikatu.setStyle("-fx-text-fill: #e2e8f0; -fx-font-size: 13px;");
        etykietaKomunikatu.setText(tresc);
    }

    private void pokazBlad(String tresc) {
        etykietaKomunikatu.setStyle("-fx-text-fill: #f87171; -fx-font-size: 13px; -fx-font-weight: bold;");
        etykietaKomunikatu.setText("[BLAD] " + tresc);
    }

    private int obliczPromienMapy() {
        int maksymalnyPromien = 3;
        for (Heks heks : silnikGry.getMapa().getHeksy().values()) {
            int q = heks.getWspolrzednaQ();
            int r = heks.getWspolrzednaR();
            int dystans = Math.max(Math.abs(q), Math.max(Math.abs(r), Math.abs(q + r)));
            if (dystans > maksymalnyPromien) {
                maksymalnyPromien = dystans;
            }
        }
        return maksymalnyPromien;
    }

    private Polygon utworzSzesciokat(double srodekX, double srodekY, double promien) {
        Polygon polygon = new Polygon();
        for (int i = 0; i < 6; i++) {
            double kat = Math.toRadians(60 * i - 30);
            polygon.getPoints().addAll(
                    srodekX + promien * Math.cos(kat),
                    srodekY + promien * Math.sin(kat)
            );
        }
        return polygon;
    }

    private Text utworzTekst(String tresc, double srodekX, double srodekY, Color kolor, int rozmiar, boolean pogrubiony) {
        Text tekst = new Text(tresc);
        tekst.setFill(kolor);
        tekst.setFont(Font.font("System", pogrubiony ? FontWeight.BOLD : FontWeight.NORMAL, rozmiar));
        tekst.setTextOrigin(VPos.CENTER);
        tekst.setX(srodekX - tekst.getLayoutBounds().getWidth() / 2.0);
        tekst.setY(srodekY);
        tekst.setMouseTransparent(true);
        return tekst;
    }

    private Color kolorTerenu(Heks heks) {
        if (!heks.isOdkryty()) {
            return Color.web("#334155");
        }
        return switch (heks.getTeren()) {
            case ROWNINA -> Color.web("#86efac");
            case LAS -> Color.web("#22c56e");
            case GORY -> Color.web("#9ca3af");
            case WODA -> Color.web("#38bdf8");
        };
    }

    private String symbolJednostki(Jednostka jednostka) {
        if (jednostka instanceof Wojownik) return "W";
        if (jednostka instanceof Zwiadowca) return "Z";
        if (jednostka instanceof Osadnik) return "O";
        if (jednostka instanceof Lucznik) return "L";
        return "?";
    }

    private boolean czyZdarzenieWroga(String wpis) {
        if (silnikGry == null || wpis == null) {
            return false;
        }
        for (Gracz gracz : silnikGry.getGracze()) {
            if (gracz.isSterowanyPrzezAI() && wpis.startsWith("[" + gracz.getNazwa() + "]")) {
                return true;
            }
        }
        return false;
    }

    private Gracz pobierzGraczaLudzkiego() {
        for (Gracz gracz : silnikGry.getGracze()) {
            if (!gracz.isSterowanyPrzezAI()) {
                return gracz;
            }
        }
        return silnikGry.getGracze().get(0);
    }

    private Osada znajdzOsadeNaHeksie(Heks heks) {
        for(Gracz gracz : silnikGry.getGracze()) {
            for (Osada osada : gracz.getOsady()) {
                if (osada.getPolozenie().equals(heks)) {
                    return osada;
                }
            }
        }
        return null;
    }

    @FXML
    private void obsluzDrzewkoTechnologii() {
        if (turaAIWTrakcie || silnikGry == null) {
            return;
        }
        Window wlasciciel = przyciskTechnologie != null && przyciskTechnologie.getScene() != null
                ? przyciskTechnologie.getScene().getWindow()
                : null;
        DrzewkoTechnologiiController.otworzOkno(
                wlasciciel,
                silnikGry,
                this::pokazKomunikat,
                this::pokazBlad
        );
    }

    @FXML
    private void obsluzZapisz() {
        if (turaAIWTrakcie) {
            return;
        }
        try {
            repozytorium.zapisz(silnikGry);
            pokazKomunikat("Zapisano stan gry.");
        } catch (BladPersystencjiException blad) {
            pokazBlad(blad.getMessage());
        }
    }

    @FXML
    private void obsluzWczytaj() {
        if (turaAIWTrakcie) {
            return;
        }
        try {
            SilnikGry wczytany = repozytorium.wczytaj();
            podmienSilnikGry(wczytany, "Wczytano zapis gry.");
        } catch (BladPersystencjiException blad) {
            pokazBlad(blad.getMessage());
        }
    }

    @FXML
    private void obsluzNowaGra() {
        if (turaAIWTrakcie) {
            return;
        }
        int promienMapy = GraApp.zapytajORozmiarMapy();
        SilnikGry nowySilnik = Main.utworzGreStartowa(System.currentTimeMillis(), drzewkoTechnologii, promienMapy);
        podmienSilnikGry(nowySilnik, "Rozpoczeto nowa gre.");
    }

    @FXML
    private void obsluzZakonczTure() {
        if (turaAIWTrakcie || silnikGry.czyGraZakonczona()) {
            return;
        }
        try {
            silnikGry.zakonczTure();
        } catch (NiedozwolonyRuchException blad) {
            pokazBlad(blad.getMessage());
            return;
        }

        if (silnikGry.czyGraZakonczona()) {
            odswiezWidok();
            return;
        }

        Gracz aktywny = silnikGry.getAktywnyGracz();
        if(aktywny.isSterowanyPrzezAI()) {
            turaAIWTrakcie = true;
            ustawBlokadeNaTureAI(true);
            pokazKomunikat("Tura przeciwnika AI (" + aktywny.getNazwa() + ")...");
            odswiezWidok();

            WatekTuryAI watekAI = new WatekTuryAI(silnikGry, new ProstaStrategiaAI());
            watekAI.uruchomTureAsynchronicznie();

            Thread oczekiwanieNaAI = new Thread(() -> {
                watekAI.poczekajNaZakonczenie();
                Platform.runLater(() -> {
                    turaAIWTrakcie = false;
                    ustawBlokadeNaTureAI(false);
                    pokazKomunikat("Twoja tura (Tura " + silnikGry.getNumerTury() + ").");
                    odswiezWidok();
                });
            }, "gui-oczekiwanie-na-ai");
            oczekiwanieNaAI.setDaemon(true);
            oczekiwanieNaAI.start();
        }
    }

    private void podmienSilnikGry(SilnikGry nowySilnik, String komunikat) {
        if (this.silnikGry != null) {
            this.silnikGry.wyrejestrujObserwatora(this);
        }
        this.silnikGry = nowySilnik;
        this.silnikGry.zarejestrujObserwatora(this);
        this.wybranyHeks = null;
        this.wybranaJednostka = null;
        this.polaAtaku.clear();
        this.polaRuchu.clear();
        this.turaAIWTrakcie = false;
        this.wyswietlonoKoniecGry = false;
        listaZdarzen.getItems().clear();
        ustawBlokadeNaTureAI(false);
        odswiezWidok();
        pokazKomunikat(komunikat);
    }

    private void ustawBlokadeNaTureAI(boolean zablokowane) {
        przyciskZakonczTure.setDisable(zablokowane);
        przyciskTechnologie.setDisable(zablokowane);
        przyciskZapisz.setDisable(zablokowane);
        przyciskWczytaj.setDisable(zablokowane);
        przyciskNowaGra.setDisable(zablokowane);
    }

    private void sprawdzKoniecGry() {
        if (!silnikGry.czyGraZakonczona()) {
            return;
        }
        przyciskZakonczTure.setDisable(true);
        przyciskTechnologie.setDisable(true);
        if (wyswietlonoKoniecGry) {
            return;
        }
        wyswietlonoKoniecGry = true;

        String zwyciezca = silnikGry.getZwyciezca() != null ? silnikGry.getZwyciezca().getNazwa() : "Brak";
        String powod = silnikGry.getPowodZwyciestwa() != null ? silnikGry.getPowodZwyciestwa() : "";
        pokazKomunikat("KONIEC GRY! Zwyciezca: " + zwyciezca + " - " + powod);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Koniec gry");
        alert.setHeaderText("Zwyciezca: " + zwyciezca);
        alert.setContentText(powod);
        alert.show();
    }
}
