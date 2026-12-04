package domain;

import java.util.ArrayList;

public class Trainer {

    private int pinCode = 1234;

    public int getPin() {
        return pinCode;
    }

    public ArrayList<Member> getJuniorSwimmers(ArrayList<Member> members){
        ArrayList<Member> juniorSwimmers = new ArrayList<>();

        for(Member member : members){
            if(member.getMemberType().equals("COMPETITIVE")){
                if(member.isJunior()){
                    juniorSwimmers.add(member);
                }
            }
        }

        return juniorSwimmers;
    }

    public ArrayList<Member> getSeniorSwimmers(ArrayList<Member> members){
        ArrayList<Member> seniorSwimmers = new ArrayList<>();

        for(Member member : members){
            if(member.getMemberType().equals("COMPETITIVE")){
                if(!member.isJunior()){
                    seniorSwimmers.add(member);
                }
            }
        }

        return seniorSwimmers;
    }
}
