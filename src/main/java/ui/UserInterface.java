package ui;

import controller.Controller;
import domain.*;

import java.io.FileNotFoundException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class UserInterface {
    Scanner scanner = new Scanner(System.in);
    Controller controller = new Controller();

    public void start() {
        try {
            controller.load();
        } catch (FileNotFoundException e){
            System.out.println("Ingen gemte medlemmer fundet. Klubben starter tom.");
        }
        while (true)
        {
            System.out.println("Velkommen til Delfinen!\n");
            System.out.println("Vælg bruger: ");
            System.out.println("""
                    1. Formand
                    2. Kasserer
                    3. Træner
                    4. Afslut program
                    """);
            int choice = readInt("Vælg: ");

            switch (choice) {
                case 1 -> presidentStart();
                case 2 -> treasurerStart();
                case 3 -> trainerStart();
                case 4 -> {
                    // Hvis indlæsningen sprang data over, ville en ny gemning overskrive de oprindelige filer.
                    if(controller.getSkippedLineCount() > 0){
                        System.out.println("Programmet lukker uden at gemme, fordi nogle medlemslinjer ikke kunne indlæses.");
                        return;
                    }
                    try {
                        controller.save();
                        return;
                    } catch (FileNotFoundException e){
                        System.out.println("Kunne ikke gemme medlemmerne: " + e.getMessage());
                    }
                }
                default -> System.out.println("Ugyldigt valg! Vælg igen");
            }
        }

    }

    private void presidentStart() {
        if (correctPin(controller.getPresidentPin())) {
            System.out.println("Du er nu logget ind som formand!\n");
            while (true) {
                System.out.println();
                System.out.println("""
                        1. Opret medlem
                        2. Se medlemsliste
                        3. Gå til menu
                        """);
                int choice = readInt("Vælg: ");

                switch (choice) {
                    case 1 -> addMember();
                    case 2 -> showAllMembers();
                    case 3 -> {
                        return;
                    }
                    default -> System.out.println("Ugyldigt valg! Vælg igen");
                }
            }
        }
    }

    private void treasurerStart() {
        if (correctPin(controller.getTreasurerPin())) {
            System.out.println("Logget ind!");
            System.out.println("Du er nu logget ind som kasserer!");
            while (true) {
                System.out.println("""
                        
                        1. Find årskontingent
                        2. Vis alle kontingenter
                        3. Registrer betaling
                        4. Start nyt betalingsår
                        5. Se forventet kontingentindtægt
                        6. Se medlemmer i restance
                        7. Gå til menu
                        """);
                int choice = readInt("Vælg: ");

                switch (choice) {
                    case 1 -> showMembershipFee();
                    case 2 -> showAllMembershipFees();
                    case 3 -> recordPayment();
                    case 4 -> startNewPaymentYear();
                    case 5 -> showAllExpectedFees();
                    case 6 -> showMembersInArrears();
                    case 7 -> {
                        return;
                    }
                    default -> System.out.println("Ugyldigt valg! Vælg igen");
                }
            }
        }
    }

    public void showMembershipFee() {
            Member member = searchMember();
            if(member != null) {
                System.out.println("\nÅrskontingent: ");

                System.out.println(member.getFormattedMemberId() + " | " + member.getFirstName() + " " + member.getLastName() + " - " + controller.getMembershipFeeAmount(member) + " kr.");
                System.out.println(member.hasPaid() ? " Betalt d. " + member.getPaidDate().format(TimeFormat.formatter()) : "Ikke betalt");
            } else{
                System.out.println("\nmedlem blev ikke fundet");
            }

    }

    public void showAllMembershipFees(){
        if(controller.getMembers() == null || controller.getMembers().isEmpty()){
            System.out.println("\nMedlemslisten er tom");
            return;
        }
        System.out.println("\nÅrskontingenter: ");
        for(Member member : controller.getMembers()){
            int amount = controller.getMembershipFeeAmount(member);
            System.out.println();
            System.out.println(member.getFormattedMemberId() + " | " + member.getFirstName() + " " + member.getLastName() + " - " + amount + " kr.");
            System.out.println(member.hasPaid() ? "Betalt d. " + member.getPaidDate().format(TimeFormat.formatter()) : "Ikke betalt");
        }
        System.out.println();
    }

    public void recordPayment(){
        Member member = searchMember();

        if(member != null){
            if(member.hasPaid()){
                System.out.println("Betaling er allerede registreret for dette medlem.");
            }else{
                controller.recordPayment(member);
                boolean saved = controller.saveMembers();

                System.out.println("Betaling registreret d. " + LocalDate.now().format(TimeFormat.formatter()));
                if(saved){
                    System.out.println("Ændringen er gemt!");
                } else{
                    System.out.println("Ændringen kunne ikke gemmes.");
                }
            }
        } else{
            System.out.println("Medlem blev ikke fundet");
        }

    }

    public void startNewPaymentYear(){
        System.out.println("Hvis du starter et nyt betalingsår, bliver alle medlemmers kontingenter nulstillet og beregnet på ny.");
        System.out.println("Er du sikker på at du vil fortsætte? Denne handling kan ikke fortrydes.");
        System.out.println("""
                
                1. Ja
                2. Nej
                """);
        while(true){
            int choice = readInt("Vælg: ");

            if(choice != 1 && choice != 2){
                System.out.println("Ugyldigt valg! Vælg igen");
                continue;
            }
            if(choice == 1){
                try{
                    controller.startNewPaymentYear();
                    boolean saved = controller.saveMembers();

                    System.out.println("Nyt betalingsår startet. Alle kontingenter er blevet nulstillet og genberegnet");
                    if(saved){
                        System.out.println("Ændringen er gemt!");
                    } else{
                        System.out.println("Ændringen kunne ikke gemmes.");
                    }

                } catch(IllegalArgumentException e){
                    System.out.println(e.getMessage());
                }
               break;
            }
            System.out.println("\nHandlingen blev annulleret. Betalingsåret er uændret.");
            break;
        }


    }

    public void showAllExpectedFees(){
        System.out.print("Den forventede indtægt for " + LocalDate.now().getYear() + " er: " + controller.getTotalExpectedFees() + " kr. \n");
    }

    public void showMembersInArrears(){
        ArrayList<Member> unpaidMembers = controller.getUnpaidMembers();

        if(unpaidMembers.isEmpty()){
            System.out.println("Ingen medlemmer er i restance");
        }

        System.out.println("\nMedlemmer i restance: ");
        for(Member member : unpaidMembers){
            System.out.println(member.getFormattedMemberId() + " | " + member.getFirstName() + " "
                    + member.getLastName() + " - " + member.getMembershipFeeAmount() + " kr.");
        }
    }

    private void trainerStart() {
        if (correctPin(controller.getTrainerPin())) {
            System.out.println("Du er nu logget ind som træner!\n");

            while (true) {
                System.out.println("""
                    1. Registrér træningstid
                    2. Registrér stævneresultat
                    3. Se træningsresultater
                    4. Se stævneresultater
                    5. Se junior- og seniorhold
                    6. Se top 5 svømmere
                    7. Gå til menu
                    """);

                int choice = readInt("Vælg: ");

                switch (choice) {
                    case 1 -> registerTrainingResult();
                    case 2 -> registerSwimMeetResult();
                    case 3 -> showTrainingResults();
                    case 4 -> showSwimMeetResults();
                    case 5 -> seeCompetitiveSwimmers();
                    case 6 -> showTop5Results();
                    case 7 -> {
                        return;
                    }
                    default -> System.out.println("Ugyldigt valg! Vælg igen.");
                }
            }
        }
    }

    private void registerTrainingResult() {
        int memberId = readInt("Medlemsnummer: ");
        String time = readTime("Indtast tid [m:ss.hh]: ");
        LocalDate date = readDate("Dato [dd-MM-yyyy]: ");
        Stroke stroke = readStroke();

        try {
            TrainingResult result = new TrainingResult(time, date, stroke);

            boolean becameBest = controller.addTrainingResult(memberId, result);

            if (becameBest) {
                System.out.println("Den bedste tid er registreret.");
                boolean saved = controller.saveMembers();
                if(saved){
                    System.out.println("Den bedste tid er registreret og gemt!");
                } else{
                    System.out.println("Den bedste tid er registreret, men kunne ikke gemmes.");
                }
            } else {
                System.out.println( "Tiden var ikke hurtigere end den nuværende bedste tid.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Registreringen blev afvist. " + e.getMessage());
        }
    }

    private void registerSwimMeetResult() {
        int memberId = readInt("Medlemsnummer: ");
        String meetName = readMeetName();
        LocalDate meetDate = readDate("Stævnets dato [dd-MM-yyyy]: ");
        Stroke stroke = readStroke();
        int placement = readInt("Placering: ");
        String time = readTime("Indtast tid [m:ss.hh]: ");

        try {
            SwimMeet swimMeet = new SwimMeet(meetName, meetDate);

            SwimMeetResult result = new SwimMeetResult(swimMeet,stroke,placement,time);

            controller.addSwimMeetResult(memberId, result);
            boolean saved = controller.saveMembers();
            if(saved){
                System.out.println("Stævneresultatet er registreret og gemt!");
            } else{
                System.out.println("Stævneresultatet er registreret, men kunne ikke gemmes.");
            }

        } catch (IllegalArgumentException e) {
            System.out.println("Registreringen blev afvist. " + e.getMessage());
        }
    }
    private void showTrainingResults() {
        Member member = searchMember();

        if(member instanceof CompetitiveSwimmer swimmer) {
            for (Stroke stroke : (swimmer.getStrokes())){
                TrainingResult result = (swimmer.getBestTrainingResult(stroke));

                if (result != null) {
                    System.out.println("Svømmer: " + swimmer.getFirstName() + " " + swimmer.getLastName());
                    System.out.println("Medlemsnummer: " + swimmer.getFormattedMemberId());
                    System.out.println("Disciplin: " + stroke);
                    System.out.println("Tid: " + TimeFormat.format(result.getTimeInHundredths()));
                    System.out.println("Dato: " + result.getDate().format(TimeFormat.formatter()));
                    System.out.println();
                } else{
                    System.out.println( "Der er ikke registreret nogen træningsresultater endnu.");
                }
            }
        } else{
            System.out.println("Medlemmet er ikke konkurrencesvømmer");
        }

        System.out.println();
    }

    private void printResult(CompetitiveSwimmer swimmer) {

        for (SwimMeetResult result : swimmer.getSwimMeetResults()) {
            SwimMeet swimMeet = result.getSwimMeet();

            System.out.println("Svømmer: " + swimmer.getFirstName() + " " + swimmer.getLastName());
            System.out.println("Medlemsnummer: " + swimmer.getFormattedMemberId());
            System.out.println("Stævne: " + swimMeet.getName());
            System.out.println("Dato: " + swimMeet.getDate().format(TimeFormat.formatter()));
            System.out.println("Disciplin: " + result.getStroke());
            System.out.println("Placering: " + result.getPlacement());
            System.out.println("Tid: " + TimeFormat.format(result.getTimeInHundredths()));
            System.out.println();
        }
    }

    private void showSwimMeetResults() {
        ArrayList<CompetitiveSwimmer> juniors = controller.getCompetitiveSwimmers(TeamType.JUNIOR);
        ArrayList<CompetitiveSwimmer> seniors = controller.getCompetitiveSwimmers(TeamType.SENIOR);

        boolean juniorsHaveResults = false;
        for (CompetitiveSwimmer junior : juniors) {
            if (!junior.getSwimMeetResults().isEmpty()) {
                juniorsHaveResults = true;
                break;
            }
        }

        if (juniorsHaveResults) {
            System.out.println("\nJunior svømmere: ");
            for(CompetitiveSwimmer junior : juniors){
                if (!junior.getSwimMeetResults().isEmpty()) {
                    printResult(junior);
                }
            }
        } else{
            System.out.println("Der er ikke registreret nogen stævneresultater for juniorsvømmerne.");
        }

        boolean seniorsHaveResults = false;
        for (CompetitiveSwimmer senior : seniors) {
            if (!senior.getSwimMeetResults().isEmpty()) {
                seniorsHaveResults = true;
                break;
            }
        }

        if (seniorsHaveResults) {
            System.out.println("\nSenior svømmere: ");
            for(CompetitiveSwimmer senior : seniors){
                if (!senior.getSwimMeetResults().isEmpty()) {
                    printResult(senior);
                }
            }
        } else{
            System.out.println("Der er ikke registreret nogen stævneresultater for seniorsvømmerne.");
        }



        System.out.println();
    }

    private String readMeetName() {
        while (true) {
            System.out.print("Stævnets navn: ");
            String name = scanner.nextLine().trim();

            if (!name.isBlank()) {
                return name;
            }

            System.out.println("Stævnets navn må ikke være tomt.");
        }
    }

    private Stroke readStroke() {
        Stroke[] strokes = Stroke.values();

        while (true) {
            System.out.println("\nVælg disciplin:");

            for (int i = 0; i < strokes.length; i++) {
                System.out.println((i + 1) + ". " + strokes[i]);
            }

            int choice = readInt("\nVælg: ");

            if (choice >= 1 && choice <= strokes.length) {
                return strokes[choice - 1];
            }

            System.out.println("Ugyldigt valg! Vælg en disciplin fra listen.");
        }
    }

    private void seeCompetitiveSwimmers(){
        ArrayList<CompetitiveSwimmer> juniors = controller.getCompetitiveSwimmers(TeamType.JUNIOR);
        ArrayList<CompetitiveSwimmer> seniors = controller.getCompetitiveSwimmers(TeamType.SENIOR);

        System.out.println("\nJunior svømmere: ");
        for(CompetitiveSwimmer junior : juniors){
            System.out.println(junior.getFormattedMemberId() + " | " + junior.getFirstName()
                    + " " + junior.getLastName() + " - Discipliner: " + junior.getStrokes());
        }

        System.out.println("\nSenior svømmere: ");
        for(CompetitiveSwimmer senior : seniors){
            System.out.println(senior.getFormattedMemberId() + " | " + senior.getFirstName()
                    + " " + senior.getLastName() + " - Discipliner: " + senior.getStrokes());
        }
        System.out.println();
    }

    private boolean correctPin(int otherPin) {
        do {
            int pin = readInt("Pinkode (Skriv 0 for at fortryde): ");
            if (pin == 0) {
                break;
            }
            if (pin == otherPin) {
                return true;
            }

            System.out.println("Forkert kode! Prøv igen\n");
        } while (true);

        return false;
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isBlank()) {
                return 0;
            }
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("\"" + input + "\" er ikke et helt tal. Prøv igen.");
            }
        }
    }

    private void showAllMembers() {
        if (controller.getMembers().isEmpty()) {
            System.out.println("\nDer er ingen medlemmer i klubben endnu.");
        } else {
            for (Member member : controller.getMembers()) {
                System.out.println(member);
            }
        }
    }

    private String readTime(String prompt){
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();

            if (!input.matches("\\d+:[0-5]\\d[\\.,]\\d{2}")) {
                System.out.println("Forkert format. Brug fx 2:15.54.");
                continue;
            }

            input = input.replace(',', '.');

            if (TimeFormat.parse(input) == 0) {
                System.out.println("Tiden skal være større end 0:00.00.");
                continue;
            }

            return input;
        }
    }

    private LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return LocalDate.now();
            }
            try {
                return LocalDate.parse(input, TimeFormat.formatter());
            } catch (DateTimeParseException e) {
                System.out.println("\"" + input + "\" er ikke en dato på formen dd-mm-åååå. Prøv igen.");
            }
        }
    }

    private String readName(String prompt) {
        while (true) {
            System.out.print(prompt);
            String name = scanner.nextLine().trim();

            if (name.matches("[\\p{L}][\\p{L} '\\-]*")) {
                return name;
            }

            System.out.println("Navnet må kun indeholde bogstaver.");
        }
    }

    private void addMember() {
        boolean competitive = false;
        boolean active = false;

        System.out.println();
        String firstName = readName("Fornavn: ");
        firstName = firstName.substring(0, 1).toUpperCase() + firstName.substring(1);

        String lastName = readName("Efternavn: ");
        lastName = lastName.substring(0, 1).toUpperCase() + lastName.substring(1);

        LocalDate birthday = readDate("fødselsdag [dd-mm-åååå]: ");

        while (true) {
            System.out.println("""
                    
                    1. Aktivt medlemskab
                    2. Passivt medlemskab
                    """);
            int choice = readInt("Vælg: ");
            if (choice != 1 && choice != 2) {
                System.out.println("Ugyldigt valg! Vælg igen");
            } else if (choice == 1) {
                active = true;
                break;
            } else {
                break;
            }
        }

        if (active) {
            while (true) {
                System.out.println("""
                        
                        1. Konkurrencesvømmer
                        2. Motionist
                        """);
                int choice = readInt("Vælg: ");
                if (choice != 1 && choice != 2) {
                    System.out.println("Ugyldigt valg! Vælg igen");
                } else if (choice == 1) {
                    competitive = true;
                    break;
                } else {
                    break;
                }
            }

        }

        if (competitive) {
            try {
                controller.addCompetitiveSwimmer(firstName, lastName, birthday, active, readStrokes());
                boolean saved = controller.saveMembers();
                if(saved){
                    System.out.println("Medlem oprettet og gemt!");
                } else{
                    System.out.println("Medlemmet blev oprettet, men kunne ikke gemmes.");
                }

            } catch (IllegalArgumentException e) {
                System.out.println("Medlemmet blev ikke oprettet. " + e.getMessage());
            }
            return;
        }

        try {
            controller.addMember(firstName, lastName, birthday, active);
            boolean saved = controller.saveMembers();
            if(saved){
                System.out.println("Medlem oprettet og gemt!");
            } else{
                System.out.println("Medlemmet blev oprettet, men kunne ikke gemmes.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Medlemmet blev ikke oprettet. " + e.getMessage());
        }
    }

    public ArrayList<Stroke> readStrokes() {
        System.out.println("Tilføj mindst en af følgende discipliner:\n");
        ArrayList<Stroke> allStrokes = new ArrayList<>(List.of(Stroke.BUTTERFLY, Stroke.FRONTCRAWL, Stroke.BACKSTROKE, Stroke.BREASTSTROKE));
        ArrayList<Stroke> selectedStrokes = new ArrayList<>();

        while (true) {
            try {
                int count = 1;
                for (Stroke stroke : allStrokes) {
                    System.out.println(count + ". " + stroke.toString());
                    count++;
                }
                int choice = readInt("Vælg: ");
                selectedStrokes.add(allStrokes.get(choice - 1));
                allStrokes.remove(choice - 1);
                break;
            } catch (IndexOutOfBoundsException e) {
                System.out.println("Ugyldigt valg! Vælg igen");
            }
        }

        while (!allStrokes.isEmpty()) {
            int count = 1;
            for (Stroke stroke : allStrokes) {
                System.out.println(count + ". " + stroke.toString());
                count++;
            }
            int choice = readInt("Vælg (0 = fortsæt): ");
            if (choice == 0) {
                break;
            }
            selectedStrokes.add(allStrokes.get(choice - 1));
            allStrokes.remove(choice - 1);
        }

        return selectedStrokes;
    }

    public Member searchMember() {
        Member member = null;
        while (true) {
            int memberId = readInt("Søg efter medlemsnummer (0 = fortryd): ");
            if (memberId == 0) {
                break;
            }
            try {
                member = controller.searchMember(memberId);
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("\n" + e.getMessage() + "\n");
            }
        }
        return member;
    }

    public void showTop5Results(){
        Stroke stroke = readStroke();
        int choice;
        ArrayList<TrainingResult> results = null;
        while(true){
            System.out.println("""
                
                hold:
                1. Senior
                2. Junior
                """);
            choice = readInt("Vælg: ");
            if(choice == 1 || choice == 2){
                break;
            }
            System.out.println("Vælg enten senior- eller juniorholdet\n");
        }

        results = controller.getTop5Results(stroke, choice == 1 ? TeamType.SENIOR : TeamType.JUNIOR);

        int count = 1;

        for(TrainingResult result : results){
            System.out.print(count + ".  ");
            System.out.print(result.getSwimmer().getFirstName() + "  ");
            System.out.print(TimeFormat.format(result.getTimeInHundredths()) + "  ");
            System.out.println(result.getDate().format(TimeFormat.formatter()));
            count++;
        }

        System.out.println();
    }
}
