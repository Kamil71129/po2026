package agh.po.symulatorgui;
import agh.po.symulator.Pozycja;
import agh.po.symulator.SkrzyniaBiegow;
import agh.po.symulator.Silnik;
import agh.po.symulator.Samochod;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import agh.po.symulator.Sprzeglo;

public class SamochodController {
    public TextField modelTextField;
    public TextField registrationTextField;
    public TextField weight1TextField;
    public TextField speedTextField;
    public TextField engineStateTextField;
    public Button startCarButton;
    public Button stopCarButton;
    public TextField NameOneField;
    public TextField PrizeOneTextField;
    public TextField WeightTwoField;
    public TextField gearTextField;
    public Button gearUpButton;
    public Button gearDownButton;
    public TextField NameTwoTextField;
    public TextField PrizeTwoTextField;
    public TextField WeightThreeTextField;
    public TextField rpmTextField;
    public Button accelerateButton;
    public Button decelerateButton;
    public TextField NameThreeTextField;
    public TextField PrizeThreeTextField;
    public TextField WeightFourTextField;
    public TextField clutchTextField;
    public Button pressClutchButton;
    public Button releaseClutchButton;
    public ComboBox carComboBox;
    public Button addCarButton;
    public Button removeCarButton;
    public Pane mapPane;
    public ImageView carImageView;
    private Sprzeglo sprzeglo;
    private Silnik silnik;
    private SkrzyniaBiegow skrzynia;
    private Pozycja pozycja;
    private Samochod samochod = new Samochod("KR77777", "Kia Stinger", 180, silnik, skrzynia, pozycja);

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
        skrzynia.zwiekszBieg();
    }

    @FXML
    private void onGearDownButton() {
        skrzynia.zmniejszBieg();
    }

    @FXML
    private void onAddPowerButton() {
        silnik.zwiekszObroty();
    }

    @FXML
    private void onLessPowerButton() {
        silnik.zmniejszObroty();
    }

    @FXML
    private void onClutchDownButton() {
        sprzeglo.wcisniete();
    }

    @FXML
    private void onClutchUPButton() {
        sprzeglo.zwolnij();
    }


}





