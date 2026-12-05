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
        this.fileHandler = new FileHandler("members.txt", "strokes.txt", "swimMeetResults.txt");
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

    public void addMember(String firstName, String lastName, LocalDate birthday, boolean active){
        president.addMember(firstName, lastName, birthday, active);
    }

    public void addCompetitiveSwimmer(String firstName, String lastName, LocalDate birthday, boolean active, ArrayList<Stroke> strokes){
        president.addCompetitiveSwimmer(firstName, lastName, birthday, active, strokes);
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
        Member member = findMemberById(memberId);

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

        CompetitiveSwimmer swimmer = (CompetitiveSwimmer) member;
        return swimmer.addTrainingResult(result);
    }

    private Member findMemberById(int memberId) {

        for (Member member : getMembers()) {
            if (member.getMemberId() == memberId) {
                return member;
            }
        }

        return null;
    }

    public void save() throws FileNotFoundException {
        fileHandler.save(getMembers());
    }

    // Ved opstart lægger vi de indlæste medlemmer i klubbens liste, så de kan findes i menuen.
    public void load() throws FileNotFoundException {
    ArrayList<Member> loadedMembers = fileHandler.load();

    for(Member member : loadedMembers){
        getMembers().add(member);
    }
    }

    // Menuen bruger tallet til at afgøre, om det er sikkert at gemme.
    public int getSkippedLineCount(){
        return fileHandler.getSkippedLineCount();
    }


    public void addSwimMeetResult(int memberId, SwimMeetResult result) {
        Member member = findMemberById(memberId);

        if (member == null) {
            throw new IllegalArgumentException("Der findes ikke et medlem med det medlemsnummer.");
        }

        if (!(member instanceof CompetitiveSwimmer)) {
            throw new IllegalArgumentException( "Medlemmet er ikke en konkurrencesvømmer.");
        }

        CompetitiveSwimmer swimmer = (CompetitiveSwimmer) member;
        swimmer.addSwimMeetResult(result);
    }

    public int getTotalExpectedFees(){
        return treasurer.getTotalExpectedFees(getMembers());
    }

    public ArrayList<Member> getUnpaidMembers(){
        return treasurer.getUnpaidMembers(getMembers());
    }

    public ArrayList<Member> getJuniorSwimmers(){
        return trainer.getJuniorSwimmers(getMembers());
    }

    public ArrayList<Member> getSeniorSwimmers(){
        return trainer.getSeniorSwimmers(getMembers());
    }

    public ArrayList<TrainingResult> getTop5Results(Stroke stroke, ArrayList<Member> swimmers){
        ArrayList<TrainingResult> top5Results = new ArrayList<>();

        for(Member swimmer : swimmers){
            TrainingResult result = swimmer.getBestTrainingResult(stroke);
            if(result != null){
                top5Results.add(result);
            }
        }

        top5Results.sort(new FastestTimeComparator());
        int size = Math.min(5, top5Results.size());
        return new ArrayList<>(top5Results.subList(0, size));
    }

}
