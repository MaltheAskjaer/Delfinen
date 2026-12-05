package domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TimeFormatTest {
    @Test
    void parseConvertsMinutesSecondsAndHundredths() {
        assertEquals(6234, TimeFormat.parse("1:02.34"));
    }

    @Test
    void formatConvertsHundredthsToReadableTime() {
        assertEquals("1:02.34", TimeFormat.format(6234));
    }

    @Test
    void formatAddsLeadingZeroesToSecondsAndHundredths() {
        assertEquals("0:09.05", TimeFormat.format(905));
    }

}