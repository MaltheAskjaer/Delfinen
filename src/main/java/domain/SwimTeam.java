package domain;

import java.util.ArrayList;

public class SwimTeam {

    private ArrayList<CompetitiveSwimmer> swimmers;

    public SwimTeam(){
        swimmers = new ArrayList<>();
    }

    public void addSwimmer(CompetitiveSwimmer swimmer){
        if(swimmer == null){
            throw new IllegalArgumentException("Medlemmet kunne ikke tilføjes");
        }

        swimmers.add(swimmer);
    }

    public ArrayList<TrainingResult> getTop5Results(Stroke stroke){
        ArrayList<TrainingResult> top5Results = new ArrayList<>();

        for(CompetitiveSwimmer swimmer : swimmers){
            TrainingResult result = swimmer.getBestTrainingResult(stroke);
            if(result != null){
                top5Results.add(result);
            }
        }

        top5Results.sort(new FastestTimeComparator());
        int size = Math.min(5, top5Results.size());
        return new ArrayList<>(top5Results.subList(0, size));
    }

    public ArrayList<CompetitiveSwimmer> getSwimmers(){
        return new ArrayList<>(swimmers);
    }

}
