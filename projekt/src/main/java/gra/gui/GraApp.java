package gra.gui;

import gra.Main;
import gra.model.DrzewkoTechnologii;
import gra.model.SilnikGry;
import gra.persystencja.BladPersystencjiException;
import gra.persystencja.KonfiguracjaTechnologiiJson;
import gra.persystencja.RepozytoriumStanuGry;
import gra.persystencja.StanGryZapisJson;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.ChoiceDialog;
import java.net.URL;
import java.util.List;

import java.nio.file.Path;

public class GraApp extends Application{
    private static final Path DOMYSLNY_PLIK_ZAPISU = Path.of("zapis_gry.json");
    private static final Path ZEWNETRZNY_PLIK_TECHNOLOGII = Path.of("technologie.json");

    @Override
    public void start(Stage stage) throws Exception{
        DrzewkoTechnologii drzewkoTechnologii = wczytajKonfiguracjeTechnologii();
        int promienMapy = zapytajORozmiarMapy();
        SilnikGry silnikGry = Main.utworzGreStartowa(System.currentTimeMillis(), drzewkoTechnologii, promienMapy);
        RepozytoriumStanuGry repozytorium = new StanGryZapisJson(DOMYSLNY_PLIK_ZAPISU, drzewkoTechnologii);

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/gra/gui/glowny-widok.fxml"));
        Parent root = loader.load();

        GraController controller = loader.getController();
        controller.inicjalizuj(silnikGry, repozytorium, drzewkoTechnologii);

        Scene scene = new Scene(root, 1120, 720);
        URL zasobCss = getClass().getResource("/gra/gui/styl.css");
        if (zasobCss != null) {
            scene.getStylesheets().add(zasobCss.toExternalForm());
        }
        stage.setTitle("Gra strategiczna 4X");
        stage.setScene(scene);
        stage.show();
    }

    private DrzewkoTechnologii wczytajKonfiguracjeTechnologii() {
        try {
            return new KonfiguracjaTechnologiiJson().wczytajZPlikuLubDomyslne(ZEWNETRZNY_PLIK_TECHNOLOGII);
        } catch (BladPersystencjiException blad) {
            return new DrzewkoTechnologii();
        }
    }

    public static int zapytajORozmiarMapy() {
        String mala = "Mala (37 pol)";
        String srednia = "Srednia (61 pol)";
        String duza = "Duza (91 pol)";

        ChoiceDialog<String> dialog = new ChoiceDialog<>(duza, List.of(mala, srednia, duza));
        dialog.setTitle("Rozmiar mapy");
        dialog.setHeaderText("Wybierz rozmiar mapy dla nowej gry");
        dialog.setContentText("Rozmiar:");

        String wybor = dialog.showAndWait().orElse(duza);
        if (mala.equals(wybor)) {
            return 3;
        }
        if (srednia.equals(wybor)) {
            return 4;
        }
        return 5;
    }

    public static void main(String[] args) {
        launch(args);
    }

}
