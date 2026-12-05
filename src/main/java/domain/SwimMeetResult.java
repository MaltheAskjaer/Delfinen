package domain;

public class SwimMeetResult {

    private SwimMeet swimMeet;
    private Stroke stroke;
    private int placement;
    private int timeInHundredths;

    public SwimMeetResult(SwimMeet swimMeet, Stroke stroke, int placement, String time)
    {
        if (swimMeet == null) {
            throw new IllegalArgumentException("Stævnet mangler.");
        }

        if (stroke == null) {
            throw new IllegalArgumentException("Disciplinen mangler.");
        }

        if (placement <= 0) {
            throw new IllegalArgumentException("Placeringen skal være større end 0.");
        }

        if (TimeFormat.parse(time) <= 0) {
            throw new IllegalArgumentException("Tiden skal være større end 0 sekunder.");
        }

        this.swimMeet = swimMeet;
        this.stroke = stroke;
        this.placement = placement;
        this.timeInHundredths = TimeFormat.parse(time);
    }

    // Til FileHandler
    public SwimMeetResult(SwimMeet swimMeet, Stroke stroke, int placement, int time)
    {
        if (swimMeet == null) {
            throw new IllegalArgumentException("Stævnet mangler.");
        }

        if (stroke == null) {
            throw new IllegalArgumentException("Disciplinen mangler.");
        }

        if (placement <= 0) {
            throw new IllegalArgumentException("Placeringen skal være større end 0.");
        }

        if (time <= 0) {
            throw new IllegalArgumentException("Tiden skal være større end 0 sekunder.");
        }

        this.swimMeet = swimMeet;
        this.stroke = stroke;
        this.placement = placement;
        this.timeInHundredths = time;
    }

    public SwimMeet getSwimMeet() {
        return swimMeet;
    }

    public Stroke getStroke() {
        return stroke;
    }

    public int getPlacement() {
        return placement;
    }

    public int getTimeInHundredths() {
        return timeInHundredths;
    }
}
