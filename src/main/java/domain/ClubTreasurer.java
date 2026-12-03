package domain;

import java.util.ArrayList;

public class ClubTreasurer {

    private int pinCode = 1234;

    public int getPin() {
        return pinCode;
    }

    public void recordPayment(Member member, boolean paid){
        member.setPaid(paid);
    }

    public int getFeeAmount(Member member){
        return member.getMembershipFeeAmount();
    }

    public int getTotalExpectedFees(ArrayList<Member> members){
        int total = 0;

        for(Member member : members){
            total += getFeeAmount(member);
        }

        return total;
    }

    public void startNewPaymentYear(ArrayList<Member> members){
        if(members == null || members.isEmpty()){
            throw new IllegalArgumentException("Ingen medlemmer i medlemslisten");
        }
        for(Member member : members){
            member.setPaid(false);
            member.setNewAmount();
        }
    }

    public ArrayList<Member> getUnpaidMembers(ArrayList<Member> members){
        ArrayList<Member> unpaidMembers = new ArrayList<>();

        for(Member member : members){
            if(!member.hasPaid()){
                unpaidMembers.add(member);
            }
        }

        return unpaidMembers;
    }



}
