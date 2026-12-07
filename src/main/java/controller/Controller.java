package controller;

import domain.*;
import filehandling.FileHandler;

import java.io.FileNotFoundException;
import java.time.LocalDate;
import java.util.ArrayList;

public class Controller {
    ClubPresident president;
    ClubTreasurer treasurer;
    Trainer trainer;
    FileHandler fileHandler;

    public Controller() {
        this.president = new ClubPresident();
        this.treasurer = new ClubTreasurer();
        this.trainer = new Trainer();
        this.fileHandler = new FileHandler("eksempeldata/members.txt", "eksempeldata/strokes.txt", "eksempeldata/swimMeetResults.txt");
    }

    // Til FileHandler så de rigtige filer ikke bliver overskrevet af tests
    public Controller(FileHandler fileHandler) {
        this.president = new ClubPresident();
        this.treasurer = new ClubTreasurer();
        this.trainer = new Trainer();
        this.fileHandler = fileHandler;
    }


    public int getPresidentPin(){
        return president.getPin();
    }

    public int getTreasurerPin(){
        return treasurer.getPin();
    }

    public int getTrainerPin(){
        return trainer.getPin();
    }

    public boolean addMember(String firstName, String lastName, LocalDate birthday, boolean active) {
        president.addMember(firstName, lastName, birthday, active);

        if (getSkippedLineCount() > 0) {
            return false;
        }

        try {
            save();
            return true;
        } catch (FileNotFoundException e) {
            return false;
        }
    }

    public boolean addCompetitiveSwimmer(String firstName, String lastName, LocalDate birthday, boolean active, ArrayList<Stroke> strokes){
        trainer.addSwimmer(president.addCompetitiveSwimmer(firstName, lastName, birthday, active, strokes));

        if (getSkippedLineCount() > 0) {
            return false;
        }

        try {
            save();
            return true;
        } catch (FileNotFoundException e) {
            return false;
        }
    }

    public ArrayList<Member> getMembers(){
        return president.getMembers();
    }

    public int getMembershipFeeAmount(Member member){
        return treasurer.getFeeAmount(member);
    }

    public void recordPayment(Member member){
        treasurer.recordPayment(member, true);
    }

    public Member searchMember(int memberId){
        if(getMembers() == null || getMembers().isEmpty()){
            throw new IllegalArgumentException("Medlemslisten er tom");
        }

        for(Member member : getMembers()){
            if(member.getMemberId() == memberId){
                return member;
            }
        }

        return null;
    }

    public void startNewPaymentYear(){
        treasurer.startNewPaymentYear(getMembers());
    }

    public boolean addTrainingResult(int memberId, TrainingResult result) {
        Member member = searchMember(memberId);

        if (member == null) {
            throw new IllegalArgumentException(
                    "Der findes ikke et medlem med det medlemsnummer."
            );
        }

        if (!(member instanceof CompetitiveSwimmer)) {
            throw new IllegalArgumentException(
                    "Medlemmet er ikke en konkurrencesvømmer."
            );
        }

        return trainer.addTrainingResult((CompetitiveSwimmer) member, result);
    }

    public void save() throws FileNotFoundException {
        fileHandler.save(getMembers());
    }

    // Ved opstart lægger vi de indlæste medlemmer i klubbens liste, så de kan findes i menuen.
    public void load() throws FileNotFoundException {
    ArrayList<Member> loadedMembers = fileHandler.load();

    for(Member member : loadedMembers){
        president.addLoadedMember(member);

        if (member instanceof CompetitiveSwimmer swimmer) {
            trainer.addSwimmer(swimmer);
        }
    }

    }

    // Menuen bruger tallet til at afgøre, om det er sikkert at gemme.
    public int getSkippedLineCount(){
        return fileHandler.getSkippedLineCount();
    }


    public void addSwimMeetResult(int memberId, SwimMeetResult result) {
        Member member = searchMember(memberId);

        if (member == null) {
            throw new IllegalArgumentException("Der findes ikke et medlem med det medlemsnummer.");
        }

        if (!(member instanceof CompetitiveSwimmer)) {
            throw new IllegalArgumentException( "Medlemmet er ikke en konkurrencesvømmer.");
        }

        trainer.addSwimMeetResult((CompetitiveSwimmer) member, result);
    }

    public int getTotalExpectedFees(){
        return treasurer.getTotalExpectedFees(getMembers());
    }

    public ArrayList<Member> getUnpaidMembers(){
        return treasurer.getUnpaidMembers(getMembers());
    }

    public ArrayList<CompetitiveSwimmer> getCompetitiveSwimmers(TeamType teamType){
        return trainer.getCompetitiveSwimmers(teamType);
    }

    public ArrayList<TrainingResult> getTop5Results(Stroke stroke, TeamType teamType){
        return trainer.getTop5Results(stroke, teamType);
    }

}
