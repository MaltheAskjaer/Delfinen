package controller;

import domain.CompetitiveSwimmer;
import domain.Member;
import domain.Stroke;
import domain.TrainingResult;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ControllerTest {

    @Test
    void getTop5ResultsReturnsFiveFastestResultsInOrder() {
        Controller controller = new Controller();

        ArrayList<Member> swimmers = new ArrayList<>(List.of(
                swimmerWithTime("Anna", 6500),
                swimmerWithTime("Bent", 6100),
                swimmerWithTime("Clara", 5900),
                swimmerWithTime("David", 5700),
                swimmerWithTime("Emma", 5500),
                swimmerWithTime("Freja", 5300)
        ));

        ArrayList<TrainingResult> top5 =
                controller.getTop5Results(Stroke.FRONTCRAWL, swimmers);

        assertEquals(5, top5.size());
        assertEquals(5300, top5.get(0).getTimeInHundredths());
        assertEquals(5500, top5.get(1).getTimeInHundredths());
        assertEquals(5700, top5.get(2).getTimeInHundredths());
        assertEquals(5900, top5.get(3).getTimeInHundredths());
        assertEquals(6100, top5.get(4).getTimeInHundredths());
    }

    private CompetitiveSwimmer swimmerWithTime(String firstName, int time) {
        CompetitiveSwimmer swimmer = new CompetitiveSwimmer(
                firstName,
                "Test",
                LocalDate.of(2000, 1, 1),
                true,
                new ArrayList<>(List.of(Stroke.FRONTCRAWL))
        );

        swimmer.addTrainingResult(new TrainingResult(
                time,
                LocalDate.of(2026, 1, 1),
                Stroke.FRONTCRAWL
        ));

        return swimmer;

    }
}