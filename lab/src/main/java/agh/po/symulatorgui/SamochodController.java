package agh.po.symulatorgui;
import agh.po.symulator.Pozycja;
import agh.po.symulator.SkrzyniaBiegow;
import agh.po.symulator.Silnik;
import agh.po.symulator.Samochod;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import agh.po.symulator.Sprzeglo;

public class SamochodController {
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
        refresh();
    }


    @FXML
    private void onStopButton() {
        samochod.wylacz();
        refresh();
    }

    @FXML
    private void onGearUpButton() {
        try {
            samochod.getSkrzynia().zwiekszBieg();
        }catch(Exception e) {
            pokazBlad(e.getMessage());
        }
        refresh();
    }

    @FXML
    private void onGearDownButton() {
        try {
            samochod.getSkrzynia().zmniejszBieg();
        } catch (Exception e) {
            pokazBlad(e.getMessage());
        }
        refresh();
    }

    @FXML
    private void onAddPowerButton() {
        samochod.getSilnik().zwiekszObroty();
        refresh();
    }

    @FXML
    private void onLessPowerButton() {
        samochod.getSilnik().zmniejszObroty();
        refresh();
    }

    @FXML
    private void onClutchDownButton() {
        samochod.getSkrzynia().getSprzeglo().wcisnij();
        refresh();
    }

    @FXML
    private void onClutchUPButton() {
        samochod.getSkrzynia().getSprzeglo().zwolnij();
        refresh();
    }
    @FXML
    public void initialize() {
        samochody.add(stworzAuto("KR77777", "Kia Stinger", 180));
        samochody.add(stworzAuto("KR12345", "Fiat Punto", 150));
        samochody.add(stworzAuto("KR99999", "Audi A4", 220));

        carComboBox.setItems(samochody);
        carComboBox.getSelectionModel().selectFirst();
        samochod = (Samochod) carComboBox.getSelectionModel().getSelectedItem();

        carComboBox.setOnAction(event -> {
            samochod = (Samochod) carComboBox.getSelectionModel().getSelectedItem();
            refresh();
        });

        refresh();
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
}





