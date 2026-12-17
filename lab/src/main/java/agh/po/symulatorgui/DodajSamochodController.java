package agh.po.symulatorgui;

import agh.po.symulator.*;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class DodajSamochodController {

    @FXML private TextField modelTextField;
    @FXML private TextField registrationTextField;
    @FXML private TextField maxSpeedTextField;
    @FXML private ComboBox<RodzajSilnika> engineComboBox;
    @FXML private ComboBox<Integer> gearsComboBox;
    @FXML private Button confirmButton;
    @FXML private Button cancelButton;

    private SamochodController mainController;

    @FXML
    public void initialize() {
        engineComboBox.getItems().addAll(RodzajSilnika.values());
        engineComboBox.getSelectionModel().selectFirst();

        gearsComboBox.getItems().addAll(5, 6);
        gearsComboBox.getSelectionModel().selectFirst();
    }

    public void setMainController(SamochodController mainController) {
        this.mainController = mainController;
    }

    @FXML
    private void onConfirmButton() {
        String model = modelTextField.getText().trim();
        if (model.isEmpty()) {
            pokazBlad("Podaj model samochodu.");
            return;
        }

        String nrRejest = registrationTextField.getText().trim();
        if (nrRejest.isEmpty()) {
            pokazBlad("Podaj numer rejestracyjny.");
            return;
        }
        if (mainController.czyIstniejeRejestracja(nrRejest)) {
            pokazBlad("Samochód o numerze rejestracyjnym \"" + nrRejest + "\" już istnieje.");
            return;
        }

        int predkoscMax;
        try {
            predkoscMax = Integer.parseInt(maxSpeedTextField.getText().trim());
            if (predkoscMax <= 0) {
                pokazBlad("Prędkość maksymalna musi być większa od 0.");
                return;
            }
        } catch (NumberFormatException e) {
            pokazBlad("Prędkość maksymalna musi być liczbą całkowitą.");
            return;
        }

        RodzajSilnika rodzajSilnika = engineComboBox.getValue();
        Integer liczbaBiegow = gearsComboBox.getValue();
        if (rodzajSilnika == null || liczbaBiegow == null) {
            pokazBlad("Wybierz silnik oraz liczbę biegów.");
            return;
        }

        Silnik silnik = rodzajSilnika.utworz();
        Sprzeglo sprzeglo = new Sprzeglo("Sprzeglo LUK", 8.5, 900);
        SkrzyniaBiegow skrzynia = new SkrzyniaBiegow(
                "Skrzynia " + liczbaBiegow + "b", 45, 4000, liczbaBiegow, sprzeglo);
        Pozycja pozycja = new Pozycja(0, 0);

        Samochod nowy = new Samochod(nrRejest, model, predkoscMax, silnik, skrzynia, pozycja);
        mainController.dodajSamochod(nowy);

        zamknijOkno();
    }

    @FXML
    private void onCancelButton() {
        zamknijOkno();
    }

    private void pokazBlad(String komunikat) {
        new Alert(Alert.AlertType.ERROR, komunikat).showAndWait();
    }

    private void zamknijOkno() {
        ((Stage) confirmButton.getScene().getWindow()).close();
    }
}