package domain;

import java.util.Comparator;

public class FastestTimeComparator implements Comparator<TrainingResult> {
    @Override
    public int compare(TrainingResult result1, TrainingResult result2) {
        return Integer.compare(result1.getTimeInHundredths(), result2.getTimeInHundredths());
    }
}
