package domain;

import java.time.LocalDate;

public class TrainingResult {
    private int timeInHundredths;
    private LocalDate date;
    private Stroke stroke;
    private CompetitiveSwimmer swimmer;

    public TrainingResult(String time, LocalDate date, Stroke stroke) {

        if (TimeFormat.parse(time) <= 0)
        {
            throw new IllegalArgumentException("Tiden skal være større end 0.");
        }
        if (date == null) {
            throw new IllegalArgumentException("Datoen mangler.");
        }
        if (date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Datoen må ikke være i fremtiden.");
        }
        if (stroke == null) {
            throw new IllegalArgumentException("Disciplinen mangler.");
        }

        this.timeInHundredths = TimeFormat.parse(time);
        this.date = date;
        this.stroke = stroke;
    }

    // Til FileHandler
    public TrainingResult(int time, LocalDate date, Stroke stroke) {

        if (time <= 0)
        {
            throw new IllegalArgumentException("Tiden skal være større end 0.");
        }
        if (date == null) {
            throw new IllegalArgumentException("Datoen mangler.");
        }
        if (date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Datoen må ikke være i fremtiden.");
        }
        if (stroke == null) {
            throw new IllegalArgumentException("Disciplinen mangler.");
        }

        this.timeInHundredths = time;
        this.date = date;
        this.stroke = stroke;
    }

    public int getTimeInHundredths() {
        return timeInHundredths;
    }

    public LocalDate getDate() {
        return date;
    }

    public Stroke getStroke() {
        return stroke;
    }

    void setSwimmer(CompetitiveSwimmer swimmer) {
        this.swimmer = swimmer;
    }

    public CompetitiveSwimmer getSwimmer() {
        return swimmer;
    }
}
