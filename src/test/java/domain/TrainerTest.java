package domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class TrainerTest {

    
    @Test
    void onlyCompetitiveSwimmersArePlacedOnTheCorrectTeam() {
        Trainer trainer = new Trainer();
        LocalDate today = LocalDate.now();

        ArrayList<Stroke> strokes = new ArrayList<>();
        strokes.add(Stroke.FRONTCRAWL);

        Member anna = new CompetitiveSwimmer("Anna", "Jensen",
                today.minusYears(18).plusDays(1), true, strokes);
        Member emil = new CompetitiveSwimmer("Emil", "Hansen",
                today.minusYears(18), true, strokes);
        Member noah = new Member("Noah", "Larsen", today.minusYears(17), true);

        trainer.addSwimmer((CompetitiveSwimmer) anna);
        trainer.addSwimmer((CompetitiveSwimmer) emil);

        ArrayList<CompetitiveSwimmer> juniors = trainer.getCompetitiveSwimmers(TeamType.JUNIOR);
        ArrayList<CompetitiveSwimmer> seniors = trainer.getCompetitiveSwimmers(TeamType.SENIOR);

        assertEquals(1, juniors.size());
        assertTrue(juniors.contains(anna));

        assertEquals(1, seniors.size());
        assertTrue(seniors.contains(emil));
    }

}
