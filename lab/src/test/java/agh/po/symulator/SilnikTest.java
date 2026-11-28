package agh.po.symulator;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class SilnikTest {
    @Test
    public void testSilnik() {
        Silnik silnik = new Silnik("V8", 150, 5000, 1000);

        silnik.uruchom();
        assertEquals(800, silnik.getObroty());
        silnik.zwiekszObroty(); // 900
        silnik.zwiekszObroty(); // 1000
        silnik.zwiekszObroty(); // nadal 1000
        assertEquals(1000, silnik.getObroty());

        silnik.zatrzymaj();
        assertEquals(0, silnik.getObroty());
    }
}