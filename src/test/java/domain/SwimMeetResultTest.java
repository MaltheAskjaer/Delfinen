package domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class SwimMeetResultTest {

    @Test
    void constructorConvertsTimeStringToHundredths() {
        SwimMeet meet = new SwimMeet("Delfin Cup", LocalDate.of(2026, 1, 10));

        SwimMeetResult result = new SwimMeetResult(
                meet,
                Stroke.FRONTCRAWL,
                2,
                "1:02.34"
        );

        assertEquals(6234, result.getTimeInHundredths());
        assertEquals(2, result.getPlacement());
        assertEquals(Stroke.FRONTCRAWL, result.getStroke());
    }

}