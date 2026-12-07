package domain;

import java.util.ArrayList;

public class Trainer {

    private int pinCode = 1234;
    private SwimTeam juniorSwimmers;
    private SwimTeam seniorSwimmers;

    public Trainer(){
        juniorSwimmers = new SwimTeam();
        seniorSwimmers = new SwimTeam();
    }

    public int getPin() {
        return pinCode;
    }

    public void addSwimmer(CompetitiveSwimmer swimmer){
        if(swimmer.isJunior()){
            juniorSwimmers.addSwimmer(swimmer);
        } else{
            seniorSwimmers.addSwimmer(swimmer);
        }
    }

    public ArrayList<TrainingResult> getTop5Results(Stroke stroke, TeamType teamType){
        if(teamType == TeamType.JUNIOR){
            return juniorSwimmers.getTop5Results(stroke);
        }

        return seniorSwimmers.getTop5Results(stroke);
    }

    public ArrayList<CompetitiveSwimmer> getCompetitiveSwimmers(){
        ArrayList<CompetitiveSwimmer> swimmers = new ArrayList<>();

        swimmers.addAll(juniorSwimmers.getSwimmers());
        swimmers.addAll(seniorSwimmers.getSwimmers());

        return swimmers;
    }

    public ArrayList<CompetitiveSwimmer> getCompetitiveSwimmers(TeamType teamType){
        if(teamType == TeamType.JUNIOR){
            return juniorSwimmers.getSwimmers();
        }

        return seniorSwimmers.getSwimmers();
    }

    public void addSwimMeetResult(CompetitiveSwimmer swimmer, SwimMeetResult result) {
        swimmer.addSwimMeetResult(result);
    }

    public boolean addTrainingResult(CompetitiveSwimmer swimmer, TrainingResult result) {

        return swimmer.addTrainingResult(result);
    }

}
