package app.hxreborn.extension.localsend.settings;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class ColorModeTest {

    @Test
    public void storedNameSelectsItsMode() {
        assertEquals(ColorMode.OLED, ColorMode.fromName("oled"));
    }

    @Test
    public void missingNameMeansSystemColors() {
        assertEquals(ColorMode.SYSTEM, ColorMode.fromName(null));
    }

    @Test
    public void unknownNameMeansSystemColors() {
        assertEquals(ColorMode.SYSTEM, ColorMode.fromName("sepia"));
    }

}
