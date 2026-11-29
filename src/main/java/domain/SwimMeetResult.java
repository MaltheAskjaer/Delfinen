package domain;

public class SwimMeetResult {

    private SwimMeet swimMeet;
    private Stroke stroke;
    private int placement;
    private long timeInSeconds;

    public SwimMeetResult(SwimMeet swimMeet, Stroke stroke, int placement, long timeInSeconds)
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

        if (timeInSeconds <= 0) {
            throw new IllegalArgumentException("Tiden skal være større end 0 sekunder.");
        }

        this.swimMeet = swimMeet;
        this.stroke = stroke;
        this.placement = placement;
        this.timeInSeconds = timeInSeconds;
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

    public long getTimeInSeconds() {
        return timeInSeconds;
    }
}
