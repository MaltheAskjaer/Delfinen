package filehandling;

import domain.*;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintStream;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;

// Gemmer klubbens data i tre tekstfiler og læser dem igen ved næste start.
// Medlemsnummeret forbinder hvert medlem med de rigtige discipliner og stævneresultater.
public class FileHandler {
    private static final String MEMBER_HEADER = "id;firstName;lastName;birthday;memberType;paid;paidDate";
    private static final String STROKE_HEADER = "memberId;stroke;timeInSeconds;date";
    private static final String MEET_RESULT_HEADER = "memberId;swimMeetName;date;stroke;placement;timeInSeconds";
    private int skippedLineCount;
    private final String memberFile;
    private final String strokeFile;
    private final String meetFile;

    // Testene bruger andre filnavne, så de ikke overskriver klubbens data.
    public FileHandler(String memberFile, String strokeFile, String meetFile) {
        this.memberFile = memberFile;
        this.strokeFile = strokeFile;
        this.meetFile = meetFile;
    }

    public int getSkippedLineCount() {
        return skippedLineCount;
    }


    // Overskriver de tre filer med klubbens medlemmer, discipliner og stævneresultater.
    public void save(ArrayList<Member> memberList) throws FileNotFoundException {
        PrintStream members = new PrintStream(new File(memberFile));
        members.println(MEMBER_HEADER);

        PrintStream strokes = new PrintStream(new File(strokeFile));
        strokes.println(STROKE_HEADER);

        PrintStream swimMeet = new PrintStream(new File(meetFile));
        swimMeet.println(MEET_RESULT_HEADER);

        for (Member member : memberList) {
            String paidDate = "";
            if(member.getPaidDate() != null){
                paidDate = member.getPaidDate().toString();
            }
            members.println(member.getMemberId() + ";" + member.getFirstName() + ";"
                    + member.getLastName() + ";" + member.getBirthday() + ";"
                    + member.getMemberType() + ";" + member.hasPaid() + ";" + paidDate);

            // Hver disciplin får en række. Har svømmeren endnu ingen træningstid, er tid og dato tomme.
            for (Stroke stroke : member.getStrokes()) {
                TrainingResult result = member.getBestTrainingResult(stroke);
                String line = member.getMemberId() + ";" + stroke.name();

                if(result != null){
                    strokes.println(line + ";" + result.getTimeInSeconds() + ";" + result.getDate());
                } else {
                    strokes.println(line + ";;");
                }
            }

            // Hvert stævneresultat får sin egen række, også når flere resultater er i samme disciplin.
            for(SwimMeetResult result : member.getSwimMeetResults()){
                SwimMeet meet = result.getSwimMeet();
                String line = member.getMemberId() + ";" + meet.getName() + ";"
                        + meet.getDate() + ";" + result.getStroke().name() + ";"
                        + result.getPlacement() + ";" + result.getTimeInSeconds();

                swimMeet.println(line);
            }
        }


        members.close();
        strokes.close();
        swimMeet.close();
    }

    // Genskaber medlemmerne fra filen. For konkurrencesvømmere hentes også discipliner og resultater.
    public ArrayList<Member> load() throws FileNotFoundException {
        skippedLineCount = 0;
        ArrayList<Member> memberList = new ArrayList<>();
        Scanner fileScanner = new Scanner(new File(memberFile));

        // Første linje er overskriften - som springes over.
        if (fileScanner.hasNextLine()) {
            fileScanner.nextLine();
        }
        while (fileScanner.hasNextLine()) {
            String line = fileScanner.nextLine();
            // -1 gør, at en tom betalingsdato stadig tæller som det sidste felt.
            String[] parts = line.split(";", -1);
            if (parts.length != 7) {
                skippedLineCount++;
                continue;
            }
            try {
                int id = Integer.parseInt(parts[0]);
                String firstName = parts[1];
                String lastName = parts[2];
                LocalDate birthday = LocalDate.parse(parts[3]);
                String memberType = parts[4];

                boolean active = false;
                if (memberType.equals("RECREATIONAL") || memberType.equals("COMPETITIVE")) {
                    active = true;
                }

                // Konstruktøren kræver mindst én disciplin, så vi læser dem først.
                if (memberType.equals("COMPETITIVE")) {
                    ArrayList<TrainingResult> results = new ArrayList<>();
                    ArrayList<Stroke> strokes = loadStrokes(id, results);
                    if (strokes.isEmpty()) {
                        skippedLineCount++;
                        continue;
                    }

                    CompetitiveSwimmer swimmer = new CompetitiveSwimmer(id, firstName, lastName, birthday, active, strokes);

                    for(TrainingResult result : results){
                        swimmer.addTrainingResult(result);
                    }

                    loadMeetResults(swimmer);
                    memberList.add(swimmer);

                } else if (memberType.equals("PASSIVE") || memberType.equals("RECREATIONAL")) {
                    memberList.add(new Member(id, firstName, lastName, birthday, active));
                } else {
                    skippedLineCount++;
                    continue;
                }

                if(parts[5].equals("true")){
                    Member member = memberList.get(memberList.size() - 1);
                    member.restorePayment(LocalDate.parse(parts[6]));
                    }
            } catch (IllegalArgumentException e) {
                skippedLineCount++;
            } catch (DateTimeParseException e) {
                skippedLineCount++;
            }
        }
        fileScanner.close();
        return memberList;
    }

    // Returnerer svømmerens discipliner og tilføjer eventuelle træningstider til listen results.
    private ArrayList<Stroke> loadStrokes(int memberId, ArrayList<TrainingResult> results) throws FileNotFoundException {
        ArrayList<Stroke> strokes = new ArrayList<>();
        File file = new File(strokeFile);

        if (!file.exists()) {
            return strokes;
        }

        Scanner fileScanner = new Scanner(file);

        try {
            if (fileScanner.hasNextLine()) {
                fileScanner.nextLine();
            }

            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                String[] parts = line.split(";", -1);
                int id = Integer.parseInt(parts[0]);

                if (id == memberId) {
                    if (parts.length != 4) {
                        throw new IllegalArgumentException("Disciplinlinjen skal have fire felter.");
                    }

                    Stroke stroke = Stroke.valueOf(parts[1]);
                    strokes.add(stroke);

                    if(!parts[2].isEmpty() || !parts[3].isEmpty()){
                        int timeInSeconds = Integer.parseInt(parts[2]);
                        LocalDate date = LocalDate.parse(parts[3]);
                        results.add(new TrainingResult(timeInSeconds, date, stroke));
                    }
                }
            }
        } catch (IllegalArgumentException e) {
            // En tom liste får load() til at springe svømmeren over.
            strokes = new ArrayList<>();
        }

        fileScanner.close();
        return strokes;
    }

    // Finder stævneresultater med svømmerens medlemsnummer og føjer dem til svømmeren.
    private void loadMeetResults(CompetitiveSwimmer swimmer) throws FileNotFoundException{
        File file = new File(meetFile);
        if(!file.exists()){
            return;
        }

        try (Scanner scanner = new Scanner(file)){
            if(scanner.hasNextLine()){
                scanner.nextLine();
            }

            while(scanner.hasNextLine()){
                String line = scanner.nextLine();
                String[] parts = line.split(";", -1);

                if(!parts[0].equals(String.valueOf(swimmer.getMemberId()))){
                    continue;
                }

                if(parts.length != 6){
                    skippedLineCount++;
                    continue;
                }

                try {
                    String name = parts[1];
                    LocalDate date = LocalDate.parse(parts[2]);
                    Stroke stroke = Stroke.valueOf(parts[3]);
                    int placement = Integer.parseInt(parts[4]);
                    long seconds = Long.parseLong(parts[5]);

                    SwimMeet meet = new SwimMeet(name, date);
                    SwimMeetResult result = new SwimMeetResult(meet, stroke, placement, seconds);
                    swimmer.addSwimMeetResult(result);
                } catch (IllegalArgumentException e){
                    skippedLineCount++;
                } catch (DateTimeParseException e){
                    skippedLineCount++;
                }
            }
        }


    }
}
