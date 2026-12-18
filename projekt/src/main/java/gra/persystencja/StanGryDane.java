package gra.persystencja;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class StanGryDane {
    private int numerTury;
    private int indeksAktywnegoGracza;
    private List<HeksDane> heksy;
    private List<GraczDane> gracze;
    private List<JednostkaDane> jednostki;
    private List<OsadaDane> osady;

    public StanGryDane() {
        this.heksy = new ArrayList<>();
        this.gracze = new ArrayList<>();
        this.jednostki = new ArrayList<>();
        this.osady = new ArrayList<>();
    }

    public StanGryDane(
            int numerTury,
            int indeksAktywnegoGracza,
            List<HeksDane> heksy,
            List<GraczDane> gracze,
            List<JednostkaDane> jednostki,
            List<OsadaDane> osady
    ) {
        this.numerTury = numerTury;
        this.indeksAktywnegoGracza = indeksAktywnegoGracza;
        this.heksy = heksy == null ? new ArrayList<>() : new ArrayList<>(heksy);
        this.gracze = gracze == null ? new ArrayList<>() : new ArrayList<>(gracze);
        this.jednostki = jednostki == null ? new ArrayList<>() : new ArrayList<>(jednostki);
        this.osady = osady == null ? new ArrayList<>() : new ArrayList<>(osady);
    }

    public int getNumerTury() {
        return numerTury;
    }

    public int getIndeksAktywnegoGracza() {
        return indeksAktywnegoGracza;
    }

    public List<HeksDane> getHeksy() {
        return heksy == null ? Collections.emptyList() : Collections.unmodifiableList(heksy);
    }

    public List<GraczDane> getGracze() {
        return gracze == null ? Collections.emptyList() : Collections.unmodifiableList(gracze);
    }

    public List<JednostkaDane> getJednostki() {
        return jednostki == null ? Collections.emptyList() : Collections.unmodifiableList(jednostki);
    }

    public List<OsadaDane> getOsady() {
        return osady == null ? Collections.emptyList() : Collections.unmodifiableList(osady);
    }
}
