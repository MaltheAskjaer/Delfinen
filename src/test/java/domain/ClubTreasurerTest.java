package domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class ClubTreasurerTest {

    ClubTreasurer treasurer;

    @BeforeEach
    void setUp(){
        treasurer = new ClubTreasurer();
    }

    @Test
    void recordPaymentAddPaidDateAndUpdatesPaid() {
        Member member = new Member("Anna", "Jensen",
                LocalDate.of(2000, 1, 1), true);

        treasurer.recordPayment(member, true);

        assertTrue(member.hasPaid());
        assertEquals(LocalDate.now(), member.getPaidDate());

    }

    @Test
    void getFeeAmountReturnsMembershipFee(){
        Member member = new Member("Anna", "Jensen",
                LocalDate.of(2000, 1, 1), true);

        int feeAmount = treasurer.getFeeAmount(member);

        assertEquals(feeAmount, member.getMembershipFeeAmount());
    }

    @Test
    void newPaymentYearResetsPaymentForAllMembers() {
        Member member = new Member("Anna", "Jensen",
                LocalDate.of(2000, 1, 1), true);
        member.setPaid(true);

        ArrayList<Member> members = new ArrayList<>();
        members.add(member);

        treasurer.startNewPaymentYear(members);

        assertFalse(member.hasPaid());
        assertNull(member.getPaidDate());
        assertEquals(1600, member.getMembershipFeeAmount());
    }

    @Test
    void totalExpectedFeesIncludesPaidAndUnpaidMembers() {
        Member passiveMember = new Member("Anna", "Jensen", LocalDate.of(2000, 1, 1), false);
        passiveMember.setPaid(false);

        Member activeMember = new Member("Emil", "Hansen", LocalDate.now().minusYears(25), true);
        activeMember.setPaid(true);

        ArrayList<Member> members = new ArrayList<>();
        members.add(passiveMember);
        members.add(activeMember);

        int total = treasurer.getTotalExpectedFees(members);

        assertEquals(2100, total);
    }

    @Test
    void unpaidMembersListContainsOnlyMembersWhoHaveNotPaid() {
        Member anna = new Member("Anna", "Jensen", LocalDate.of(2000, 1, 1), false);
        Member emil = new Member("Emil", "Hansen", LocalDate.of(2000, 1, 1), true);
        emil.setPaid(true);

        ArrayList<Member> members = new ArrayList<>();
        members.add(anna);
        members.add(emil);

        ArrayList<Member> unpaidMembers = treasurer.getUnpaidMembers(members);

        assertEquals(1, unpaidMembers.size());
        assertTrue(unpaidMembers.contains(anna));
    }

    @Test
    void unpaidMembersListIsEmptyWhenAllMembersHavePaid() {
        Member emil = new Member("Emil", "Hansen", LocalDate.of(2000, 1, 1), true);
        emil.setPaid(true);

        ArrayList<Member> members = new ArrayList<>();
        members.add(emil);

        ArrayList<Member> unpaidMembers = treasurer.getUnpaidMembers(members);

        assertTrue(unpaidMembers.isEmpty());
    }
}