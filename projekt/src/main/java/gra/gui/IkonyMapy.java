package gra.gui;

import gra.model.Jednostka;
import gra.model.Lucznik;
import gra.model.Osadnik;
import gra.model.TypTerenu;
import gra.model.Wojownik;
import gra.model.Zwiadowca;
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;

public final class IkonyMapy {

    private IkonyMapy() {
    }

    public static Group utworzIkoneTerenu(
            TypTerenu teren,
            double srodekX,
            double srodekY,
            double skala,
            boolean przygaszona
    ) {
        Group grupa = switch (teren) {
            case LAS -> utworzLas();
            case GORY -> utworzGory();
            case WODA -> utworzWode();
            case ROWNINA -> utworzRownine();
        };
        grupa.setLayoutX(srodekX);
        grupa.setLayoutY(srodekY);
        grupa.setScaleX(skala);
        grupa.setScaleY(skala);
        grupa.setOpacity(przygaszona ? 0.32 : 0.88);
        grupa.setMouseTransparent(true);
        return grupa;
    }

    public static Group utworzIkoneZamku(
            double srodekX,
            double srodekY,
            double skala,
            Color kolorRamki,
            Color kolorTla
    ) {
        Group grupa = new Group();

        Circle tlo = new Circle(0, 0, 13.5, kolorTla);
        tlo.setStroke(kolorRamki);
        tlo.setStrokeWidth(2.2);

        SVGPath wieza = new SVGPath();
        wieza.setContent(
                "M -7 -7 L -4 -7 L -4 -4 L -1.5 -4 L -1.5 -7 L 1.5 -7 "
                        + "L 1.5 -4 L 4 -4 L 4 -7 L 7 -7 L 7 7 L 2.5 7 L 2.5 2.2 "
                        + "Q 0 -0.2 -2.5 2.2 L -2.5 7 L -7 7 Z"
        );
        wieza.setFill(kolorRamki);

        grupa.getChildren().addAll(tlo, wieza);
        grupa.setLayoutX(srodekX);
        grupa.setLayoutY(srodekY);
        grupa.setScaleX(skala);
        grupa.setScaleY(skala);
        grupa.setMouseTransparent(true);
        return grupa;
    }

    public static Group utworzIkoneJednostki(
            Jednostka jednostka,
            double srodekX,
            double srodekY,
            double skala,
            Color kolorTlaZetonu
    ) {
        Group grupa;
        if (jednostka instanceof Wojownik) {
            grupa = utworzMiecz();
        } else if (jednostka instanceof Lucznik) {
            grupa = utworzLukZeStrzala();
        } else if (jednostka instanceof Zwiadowca) {
            grupa = utworzKompas(kolorTlaZetonu);
        } else if (jednostka instanceof Osadnik) {
            grupa = utworzFlage();
        } else {
            grupa = new Group();
        }

        grupa.setLayoutX(srodekX);
        grupa.setLayoutY(srodekY);
        grupa.setScaleX(skala);
        grupa.setScaleY(skala);
        grupa.setMouseTransparent(true);
        return grupa;
    }

    private static Group utworzLas() {
        Group las = new Group();
        las.getChildren().addAll(
                utworzChoinke(-11, 2, 0.85, Color.web("#14532d")),
                utworzChoinke(10, 4, 0.90, Color.web("#166534")),
                utworzChoinke(0, -4, 0.95, Color.web("#15803d"))
        );
        return las;
    }

    private static Group utworzChoinke(double x, double y, double mnoznik, Color kolorKorony) {
        Group drzewo = new Group();
        Rectangle pien = new Rectangle(-1.6, 5.5, 3.2, 4.5);
        pien.setFill(Color.web("#78350f"));

        Polygon dolnaKorona = new Polygon(0.0, -5.0, -8.0, 6.0, 8.0, 6.0);
        dolnaKorona.setFill(kolorKorony);

        Polygon gornaKorona = new Polygon(0.0, -11.0, -6.5, -1.0, 6.5, -1.0);
        gornaKorona.setFill(kolorKorony.brighter());

        drzewo.getChildren().addAll(pien, dolnaKorona, gornaKorona);
        drzewo.setLayoutX(x);
        drzewo.setLayoutY(y);
        drzewo.setScaleX(mnoznik);
        drzewo.setScaleY(mnoznik);
        return drzewo;
    }

    private static Group utworzGory() {
        Group gory = new Group();

        Polygon prawySzczyt = new Polygon(9.0, -12.0, -5.0, 12.0, 22.0, 12.0);
        prawySzczyt.setFill(Color.web("#475569"));
        Polygon sniegPrawy = new Polygon(9.0, -12.0, 4.0, -3.5, 8.5, -5.5, 13.5, -3.5);
        sniegPrawy.setFill(Color.web("#e2e8f0"));

        Polygon lewySzczyt = new Polygon(-6.0, -16.0, -21.0, 13.0, 11.0, 13.0);
        lewySzczyt.setFill(Color.web("#64748b"));
        lewySzczyt.setStroke(Color.web("#334155"));
        lewySzczyt.setStrokeWidth(0.8);
        Polygon sniegLewy = new Polygon(-6.0, -16.0, -11.5, -5.0, -7.5, -7.5, -3.5, -5.0, 0.5, -6.5, 1.0, -5.0);
        sniegLewy.setFill(Color.WHITE);

        gory.getChildren().addAll(prawySzczyt, sniegPrawy, lewySzczyt, sniegLewy);
        return gory;
    }

    private static Group utworzWode() {
        Group woda = new Group();

        SVGPath fala1 = utworzFale("M -16 -5 Q -10 -10 -4 -5 T 8 -5 T 17 -5", Color.web("#e0f2fe"), 2.0);
        SVGPath fala2 = utworzFale("M -17 3 Q -11 -2 -5 3 T 7 3 T 16 3", Color.web("#bae6fd"), 2.0);
        SVGPath fala3 = utworzFale("M -11 10 Q -5 6 1 10 T 12 10", Color.web("#e0f2fe"), 1.6);

        woda.getChildren().addAll(fala1, fala2, fala3);
        return woda;
    }

    private static SVGPath utworzFale(String sciezka, Color kolor, double grubosc) {
        SVGPath fala = new SVGPath();
        fala.setContent(sciezka);
        fala.setFill(Color.TRANSPARENT);
        fala.setStroke(kolor);
        fala.setStrokeWidth(grubosc);
        fala.setStrokeLineCap(StrokeLineCap.ROUND);
        return fala;
    }

    private static Group utworzRownine() {
        Group rownina = new Group();
        SVGPath trawa = new SVGPath();
        trawa.setContent("M -14 10 L -16 5 M -14 10 L -11 6 M 12 8 L 10 4 M 12 8 L 15 4");
        trawa.setFill(Color.TRANSPARENT);
        trawa.setStroke(Color.web("#15803d"));
        trawa.setStrokeWidth(1.5);
        trawa.setStrokeLineCap(StrokeLineCap.ROUND);
        trawa.setOpacity(0.42);
        rownina.getChildren().add(trawa);
        return rownina;
    }

    private static Group utworzMiecz() {
        SVGPath miecz = new SVGPath();
        miecz.setContent(
                "M 0 -8.5 L 2.2 -5.0 L 1.7 2.2 L 5.6 2.2 L 5.6 4.2 L 1.3 4.2 "
                        + "L 1.3 7.8 L -1.3 7.8 L -1.3 4.2 L -5.6 4.2 L -5.6 2.2 L -1.7 2.2 L -2.2 -5.0 Z"
        );
        miecz.setFill(Color.WHITE);
        return new Group(miecz);
    }

    private static Group utworzLukZeStrzala() {
        SVGPath luk = new SVGPath();
        luk.setContent("M -3.5 -7.5 Q 5.2 0 -3.5 7.5");
        luk.setFill(Color.TRANSPARENT);
        luk.setStroke(Color.WHITE);
        luk.setStrokeWidth(2.1);
        luk.setStrokeLineCap(StrokeLineCap.ROUND);

        SVGPath cieciwa = new SVGPath();
        cieciwa.setContent("M -3.5 -7.5 L -3.5 7.5");
        cieciwa.setFill(Color.TRANSPARENT);
        cieciwa.setStroke(Color.web("#dbeafe"));
        cieciwa.setStrokeWidth(1.0);

        SVGPath drzewce = new SVGPath();
        drzewce.setContent("M -6.8 0 L 6.5 0");
        drzewce.setFill(Color.TRANSPARENT);
        drzewce.setStroke(Color.WHITE);
        drzewce.setStrokeWidth(1.7);
        drzewce.setStrokeLineCap(StrokeLineCap.ROUND);

        Polygon grot = new Polygon(4.0, -3.0, 8.5, 0.0, 4.0, 3.0);
        grot.setFill(Color.WHITE);

        return new Group(cieciwa, luk, drzewce, grot);
    }

    private static Group utworzKompas(Color kolorSrodka) {
        SVGPath gwiazda = new SVGPath();
        gwiazda.setContent(
                "M 0 -8.5 L 2.2 -2.2 L 8.5 0 L 2.2 2.2 L 0 8.5 L -2.2 2.2 L -8.5 0 L -2.2 -2.2 Z"
        );
        gwiazda.setFill(Color.WHITE);

        Circle srodek = new Circle(0, 0, 1.7, kolorSrodka);
        return new Group(gwiazda, srodek);
    }

    private static Group utworzFlage() {
        SVGPath flaga = new SVGPath();
        flaga.setContent("M -4.8 -8 L -2.8 -8 L -2.8 8 L -4.8 8 Z M -2.8 -7.5 L 7.2 -4.0 L -2.8 -0.5 Z");
        flaga.setFill(Color.WHITE);
        return new Group(flaga);
    }
}
