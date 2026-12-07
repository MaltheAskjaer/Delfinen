package domain;

import java.time.format.DateTimeFormatter;

public class TimeFormat {

    public static String format(int hundredths) {
            int minutes = hundredths / 6000;
            int seconds = (hundredths / 100) % 60;
            int rest = hundredths % 100;
            return String.format("%d:%02d.%02d", minutes, seconds, rest);
    }

    public static int parse(String time){
        String[] parts = time.split(":");

        int minutes = Integer.parseInt(parts[0]);

        String[] secondsParts = parts[1].split("\\.");

        int seconds = Integer.parseInt(secondsParts[0]);
        int hundredths = Integer.parseInt(secondsParts[1]);

        return minutes * 6000 + seconds * 100 + hundredths;
    }

    public static DateTimeFormatter formatter(){
        return DateTimeFormatter.ofPattern("dd-MM-yyyy");
    }

}
