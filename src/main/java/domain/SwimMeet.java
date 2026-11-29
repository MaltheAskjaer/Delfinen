package domain;

import java.time.LocalDate;

public class SwimMeet {

    private String name;
    private LocalDate date;

    public SwimMeet(String name, LocalDate date) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Stævnets navn mangler.");
        }
        if (date == null) {
            throw new IllegalArgumentException("Datoen mangler.");
        }

        if (date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Datoen må ikke være i fremtiden.");
        }

        this.name = name;
        this.date = date;
    }

    public String getName() {
        return name;
    }

    public LocalDate getDate() {
        return date;
    }
}

