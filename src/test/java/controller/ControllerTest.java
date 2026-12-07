package controller;

import domain.*;
import filehandling.FileHandler;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ControllerTest {

    private static final String TEST_MEMBER_FILE = "controller-test-members.txt";
    private static final String TEST_STROKE_FILE = "controller-test-strokes.txt";
    private static final String TEST_MEET_FILE = "controller-test-meet.txt";

    private Controller controller;

    @BeforeEach
    void setUpMembers() {
        controller = new Controller(
                new FileHandler(TEST_MEMBER_FILE, TEST_STROKE_FILE, TEST_MEET_FILE)
        );

        controller.addCompetitiveSwimmer("Anna", "Test", LocalDate.of(2000, 1, 1),
                true, new ArrayList<>(List.of(Stroke.FRONTCRAWL)));
        controller.addTrainingResult(controller.getMembers().get(controller.getMembers().size() - 1).getMemberId(),
                new TrainingResult(6500, LocalDate.of(2026, 1, 1), Stroke.FRONTCRAWL));

        controller.addCompetitiveSwimmer("Bent", "Test", LocalDate.of(2000, 1, 1),
                true, new ArrayList<>(List.of(Stroke.FRONTCRAWL)));
        controller.addTrainingResult(controller.getMembers().get(controller.getMembers().size() - 1).getMemberId(),
                new TrainingResult(6100, LocalDate.of(2026, 1, 1), Stroke.FRONTCRAWL));

        controller.addCompetitiveSwimmer("Clara", "Test", LocalDate.of(2000, 1, 1),
                true, new ArrayList<>(List.of(Stroke.FRONTCRAWL)));
        controller.addTrainingResult(controller.getMembers().get(controller.getMembers().size() - 1).getMemberId(),
                new TrainingResult(5900, LocalDate.of(2026, 1, 1), Stroke.FRONTCRAWL));

        controller.addCompetitiveSwimmer("David", "Test", LocalDate.of(2000, 1, 1),
                true, new ArrayList<>(List.of(Stroke.FRONTCRAWL)));
        controller.addTrainingResult(controller.getMembers().get(controller.getMembers().size() - 1).getMemberId(),
                new TrainingResult(5700, LocalDate.of(2026, 1, 1), Stroke.FRONTCRAWL));

        controller.addCompetitiveSwimmer("Emma", "Test", LocalDate.of(2000, 1, 1),
                true, new ArrayList<>(List.of(Stroke.FRONTCRAWL)));
        controller.addTrainingResult(controller.getMembers().get(controller.getMembers().size() - 1).getMemberId(),
                new TrainingResult(5500, LocalDate.of(2026, 1, 1), Stroke.FRONTCRAWL));

        controller.addCompetitiveSwimmer("Freja", "Test", LocalDate.of(2000, 1, 1),
                true, new ArrayList<>(List.of(Stroke.FRONTCRAWL)));
        controller.addTrainingResult(controller.getMembers().get(controller.getMembers().size() - 1).getMemberId(),
                new TrainingResult(5300, LocalDate.of(2026, 1, 1), Stroke.FRONTCRAWL));
    }

    @AfterEach
    void deleteTestFiles() {
        new File(TEST_MEMBER_FILE).delete();
        new File(TEST_STROKE_FILE).delete();
        new File(TEST_MEET_FILE).delete();
    }

    @Test
    void getTop5ResultsReturnsFiveFastestResultsInOrder() {
        ArrayList<TrainingResult> top5 =
                controller.getTop5Results(Stroke.FRONTCRAWL, TeamType.SENIOR);

        assertEquals(5, top5.size());
        assertEquals(5300, top5.get(0).getTimeInHundredths());
        assertEquals(5500, top5.get(1).getTimeInHundredths());
        assertEquals(5700, top5.get(2).getTimeInHundredths());
        assertEquals(5900, top5.get(3).getTimeInHundredths());
        assertEquals(6100, top5.get(4).getTimeInHundredths());
    }
}
