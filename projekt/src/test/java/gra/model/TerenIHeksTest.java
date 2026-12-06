package gra.model;
import org.junit.Test;
import static org.junit.Assert.*;

public class TerenIHeksTest {

    @Test
    public void poprawneOkreslenieWlasciwosciTerenu() {
        assertEquals(1, TypTerenu.ROWNINA.getKosztRuchu());
        assertEquals(0, TypTerenu.ROWNINA.getBonusObrony());
        assertTrue(TypTerenu.ROWNINA.isPrzejezdny());

        assertEquals(2, TypTerenu.LAS.getKosztRuchu());
        assertEquals(2, TypTerenu.LAS.getBonusObrony());
        assertTrue(TypTerenu.LAS.isPrzejezdny());

        assertEquals(3, TypTerenu.GORY.getKosztRuchu());
        assertEquals(4, TypTerenu.GORY.getBonusObrony());
        assertTrue(TypTerenu.GORY.isPrzejezdny());

        assertEquals(Integer.MAX_VALUE, TypTerenu.WODA.getKosztRuchu());
        assertEquals(0, TypTerenu.WODA.getBonusObrony());
        assertFalse(TypTerenu.WODA.isPrzejezdny());
    }

    @Test
    public void obliczaniaOdleglosciHeksagonalnejITworzenieKlucza() {
        Heks start = new Heks(0,0, TypTerenu.ROWNINA);
        Heks cel = new Heks(2, -1, TypTerenu.LAS);
        assertEquals("2,-1", Heks.utworzKlucz(2, -1));
        assertEquals(2, start.obliczOdlegloscDo(cel));
        assertEquals(2, cel.obliczOdlegloscDo(start));
        assertFalse(start.isOdkryty());

        start.odkryj();
        assertTrue(start.isOdkryty());
    }

    @Test
    public void ustawianieIUsuwanieJednostekNaHeksie() {
        Heks heks = new Heks(1, 1, TypTerenu.ROWNINA);
        Jednostka zwiadowca = FabrykaJednostek.utworzJednostke(TypJednostki.ZWIADOWCA, "ZW-1", heks);

        assertEquals(zwiadowca, heks.getJednostka());
        heks.usunJednostke();
        assertNull(heks.getJednostka());
        heks.setJednostka(zwiadowca);
        assertEquals(zwiadowca, heks.getJednostka());
    }
}
