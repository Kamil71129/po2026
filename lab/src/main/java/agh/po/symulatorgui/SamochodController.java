package agh.po.symulatorgui;
import agh.po.symulator.*;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.io.IOException;

public class SamochodController implements SamochodListener {
    @FXML private TextField modelTextField;
    @FXML private TextField registrationTextField;
    @FXML private TextField weight1TextField;
    @FXML private TextField speedTextField;
    @FXML private TextField engineStateTextField;
    @FXML private Button startCarButton;
    @FXML private Button stopCarButton;
    @FXML private TextField NameOneField;
    @FXML private TextField PrizeOneTextField;
    @FXML private TextField WeightTwoField;
    @FXML private TextField gearTextField;
    @FXML private Button gearUpButton;
    @FXML private Button gearDownButton;
    @FXML private TextField NameTwoTextField;
    @FXML private TextField PrizeTwoTextField;
    @FXML private TextField WeightThreeTextField;
    @FXML private TextField rpmTextField;
    @FXML private Button accelerateButton;
    @FXML private Button decelerateButton;
    @FXML private TextField NameThreeTextField;
    @FXML private TextField PrizeThreeTextField;
    @FXML private TextField WeightFourTextField;
    @FXML private TextField clutchTextField;
    @FXML private Button pressClutchButton;
    @FXML private Button releaseClutchButton;
    @FXML private ComboBox<Samochod> carComboBox;
    @FXML private Button addCarButton;
    @FXML private Button removeCarButton;
    @FXML private Pane mapPane;
    private void pokazBlad(String wiadomosc) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Błąd");
        alert.setHeaderText(null);
        alert.setContentText(wiadomosc);
        alert.showAndWait();
    }
    private ObservableList<Samochod> samochody = FXCollections.observableArrayList();
    private Samochod samochod;
    @FXML private ImageView carImageView;
    private Samochod stworzAuto(String nrRej, String model, int vMax) {
        Sprzeglo sprzeglo = new Sprzeglo("Sprzeglo LUK", 8.5, 900);
        SkrzyniaBiegow skrzynia = new SkrzyniaBiegow("Skrzynia 5b", 45, 4000, 5, sprzeglo);
        Silnik silnik = new Silnik("Silnik 2.0", 110, 15000, 6500);
        Pozycja pozycja = new Pozycja(0, 0);
        return new Samochod(nrRej, model, vMax, silnik, skrzynia, pozycja);
    }

    @FXML
    private void onStartButton() {
        samochod.wlacz();
    }


    @FXML
    private void onStopButton() {
        samochod.wylacz();
    }

    @FXML
    private void onGearUpButton() {
        try {
            samochod.zwiekszBieg();
        }catch(Exception e) {
            pokazBlad(e.getMessage());
        }
    }

    @FXML
    private void onGearDownButton() {
        try {
            samochod.zmniejszBieg();
        } catch (Exception e) {
            pokazBlad(e.getMessage());
        }
    }

    @FXML
    private void onAddPowerButton() {
        samochod.zwiekszObroty();
    }

    @FXML
    private void onLessPowerButton() {
        samochod.zmniejszObroty();
    }

    @FXML
    private void onClutchDownButton() {
        samochod.wcisnij();
    }

    @FXML
    private void onClutchUPButton() {
        samochod.zwolnij();
    }
    @FXML
    public void initialize() {
        samochody.add(stworzAuto("KR77777", "Kia Stinger", 180));
        samochody.add(stworzAuto("KR12345", "Fiat Punto", 150));
        samochody.add(stworzAuto("KR99999", "Audi A4", 220));

        carComboBox.setItems(samochody);
        carComboBox.setOnAction(event ->

                ustawAktywny(carComboBox.getSelectionModel().getSelectedItem()));
        carComboBox.getSelectionModel().selectFirst();
        ustawAktywny(carComboBox.getSelectionModel().getSelectedItem());
        mapPane.setOnMouseClicked(event -> {
            Pozycja cel = new Pozycja(event.getX(), event.getY());
            samochod.jedzDo(cel);
        });
    }
    @FXML
    private void onRemoveCarButton() {
        if (samochod == null) return;
        samochody.remove(samochod);
        if (!samochody.isEmpty()) {
            carComboBox.getSelectionModel().selectFirst();
            samochod = carComboBox.getSelectionModel().getSelectedItem();
        } else {
            samochod = null;
            wyczyscPola();
        }
        refresh();
    }
    private void refresh() {
        if (samochod == null) return;


        modelTextField.setText(samochod.getModel());
        registrationTextField.setText(samochod.getNrRejest());
        weight1TextField.setText("" + samochod.getWaga());
        speedTextField.setText("" + samochod.getPredkosc());
        if (samochod.getStanWlaczenia()) {
            engineStateTextField.setText("Włączony");
        } else {
            engineStateTextField.setText("Wyłączony");
        }


        NameOneField.setText(samochod.getSkrzynia().getNazwa());
        PrizeOneTextField.setText("" + samochod.getSkrzynia().getCena());
        WeightTwoField.setText("" + samochod.getSkrzynia().getWaga());
        gearTextField.setText("" + samochod.getSkrzynia().getAktualnyBieg());


        NameTwoTextField.setText(samochod.getSilnik().getNazwa());
        PrizeTwoTextField.setText("" + samochod.getSilnik().getCena());
        WeightThreeTextField.setText("" + samochod.getSilnik().getWaga());
        rpmTextField.setText("" + samochod.getSilnik().getObroty());


        NameThreeTextField.setText(samochod.getSkrzynia().getSprzeglo().getNazwa());
        PrizeThreeTextField.setText("" + samochod.getSkrzynia().getSprzeglo().getCena());
        WeightFourTextField.setText("" + samochod.getSkrzynia().getSprzeglo().getWaga());
        if (samochod.getSkrzynia().getSprzeglo().wcisniete()) {
            clutchTextField.setText("Wciśnięte");
        } else {
            clutchTextField.setText("Zwolnione");
        }

        carImageView.setTranslateX(samochod.getAktPozycja().getX());
        carImageView.setTranslateY(samochod.getAktPozycja().getY());
    }
    private void wyczyscPola() {
        modelTextField.clear();
        registrationTextField.clear();
        weight1TextField.clear();
        speedTextField.clear();
        engineStateTextField.clear();
        NameOneField.clear();
        PrizeOneTextField.clear();
        WeightTwoField.clear();
        gearTextField.clear();
        NameTwoTextField.clear();
        PrizeTwoTextField.clear();
        WeightThreeTextField.clear();
        rpmTextField.clear();
        NameThreeTextField.clear();
        PrizeThreeTextField.clear();
        WeightFourTextField.clear();
        clutchTextField.clear();
    }
    @Override
    public void update() {
        Platform.runLater(() -> refresh());
    }
    private void ustawAktywny(Samochod nowy) {
        if (samochod != null) {
            samochod.removeListener(this);
        }
        samochod = nowy;
        if (samochod != null) {
            samochod.addListener(this);
        }
        refresh();
    }
    @FXML
    private void onAddCarButton() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("dodaj-samochod-view.fxml"));
        Stage stage = new Stage();
        stage.setScene(new Scene(loader.load()));
        stage.setTitle("Dodaj nowy samochód");

        DodajSamochodController ctrl = loader.getController();
        ctrl.setMainController(this);
        stage.show();
    }

    public void dodajSamochod(Samochod nowy) {
        samochody.add(nowy);
        carComboBox.getSelectionModel().select(nowy);
        ustawAktywny(nowy);
    }

    public boolean czyIstniejeRejestracja(String nrRej) {
        for (Object o : samochody) {
            Samochod s = (Samochod) o;
            if (s.getNrRejest().equalsIgnoreCase(nrRej.trim())) {
                return true;
            }
        }
        return false;
    }
}





