package domain;

import java.time.LocalDate;
import java.util.ArrayList;

public class CompetitiveSwimmer extends Member {

    private ArrayList<Stroke> strokes;

    public CompetitiveSwimmer(String firstName, String lastName, LocalDate birthday, boolean active, ArrayList<Stroke> strokes) {
        super(firstName, lastName, birthday, active);
        if(strokes == null || strokes.isEmpty()){
            throw new IllegalArgumentException("Aktive konkurrencesvømmere skal minimum have en disciplin registreret.");
        }
        this.strokes = strokes;
    }

    // Genskaber en svømmer med medlemsnummeret og disciplinerne fra filerne.
    public CompetitiveSwimmer(int id, String firstName, String lastName, LocalDate birthday, boolean active, ArrayList<Stroke> strokes){
        super(id, firstName, lastName, birthday, active);
        if(strokes == null || strokes.isEmpty()){
            throw new IllegalArgumentException("Aktive konkurrencesvømmere skal minimum have en disciplin regisreret");
        }
        this.strokes = strokes;
    }

    // FileHandler får svømmerens discipliner via denne version af getStrokes().
    @Override
    public ArrayList<Stroke> getStrokes() {
        return strokes;
    }

    public void addStroke(Stroke stroke){
        strokes.add(stroke);
    }

    // Typen fortæller FileHandler, at medlemmet skal genskabes som konkurrencesvømmer.
    @Override
    public String getMemberType(){
        return "COMPETITIVE";
    }

    @Override
    public String toString(){
        String result = super.toString();
        int age = this.getAgeOn(LocalDate.now());
        if (age < 18)
        {
            result += "\nHold: Junior";
        } else
        {
            result += "\nHold: Senior";
        }
        if(this.strokes.size() > 1){
            result += "\nDiscipliner: ";
        } else{
            result += "\nDisciplin: ";
        }

        for(Stroke stroke : this.strokes){
            if(this.strokes.get(this.strokes.size() - 1).equals(stroke)){
                result += stroke.toString();
                break;
            }
            result += stroke.toString() + ", ";
        }

        return result;
    }

    private ArrayList<TrainingResult> bestTrainingResults = new ArrayList<>();

    public boolean addTrainingResult(TrainingResult result) {

        if (result == null) {
            throw new IllegalArgumentException("Træningsresultatet mangler.");
        }

        if (!strokes.contains(result.getStroke())) {
            throw new IllegalArgumentException(
                    "Svømmeren er ikke aktiv i disciplinen " + result.getStroke()
            );
        }
        for (int i = 0; i < bestTrainingResults.size(); i++) {
            TrainingResult currentResult = bestTrainingResults.get(i);

            if (currentResult.getStroke() == result.getStroke()) {
                if (result.getTimeInSeconds()
                        < currentResult.getTimeInSeconds()) {
                    bestTrainingResults.set(i, result);
                    return true;
                }

                return false;
            }
        }

        bestTrainingResults.add(result);
        return true;
    }

    @Override
    public TrainingResult getBestTrainingResult(Stroke stroke) {
        for (TrainingResult result : bestTrainingResults) {
            if (result.getStroke() == stroke) {
                return result;
            }
        }

        return null;
    }
    private ArrayList<SwimMeetResult> swimMeetResults = new ArrayList<>();

    public void addSwimMeetResult(SwimMeetResult result) {
        if (result == null) {
            throw new IllegalArgumentException("Stævneresultatet mangler.");
        }

        if (!strokes.contains(result.getStroke())) {
            throw new IllegalArgumentException( "Svømmeren er ikke aktiv i disciplinen " + result.getStroke());
        }
        swimMeetResults.add(result);
    }

    @Override
    public ArrayList<SwimMeetResult> getSwimMeetResults() {
        return swimMeetResults;
    }

}
