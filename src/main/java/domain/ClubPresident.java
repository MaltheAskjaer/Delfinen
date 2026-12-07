package domain;

import java.time.LocalDate;
import java.util.ArrayList;

public class ClubPresident {
    private static int pinCode = 1234;
    private ArrayList<Member> members;


    public ClubPresident(){
        members = new ArrayList<>();
    }

    public int getPin() {
        return pinCode;
    }

    public void addLoadedMember(Member member) {
        members.add(member);
    }

    public void addMember(String firstName, String lastName, LocalDate birthday, boolean active){
        Member member = new Member(firstName, lastName, birthday, active);
        members.add(member);
    }

    public CompetitiveSwimmer addCompetitiveSwimmer(String firstName, String lastName, LocalDate birthday, boolean active, ArrayList<Stroke> strokes){
        CompetitiveSwimmer swimmer = new CompetitiveSwimmer(firstName, lastName, birthday, active, strokes);
        members.add(swimmer);
        return swimmer;
    }

    public ArrayList<Member> getMembers()
    {
        return new ArrayList<>(members);
    }
}
