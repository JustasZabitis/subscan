package ie.tus.backend.detection;

import java.time.LocalDate;

import ie.tus.backend.parser.Transaction;

// boi descriptions have the real charge date in them, e.g. "POS22MAY Spotify"
// the csv date is when the bank posted it, which can be a few days later
public class ChargeDate {

    public static LocalDate find(Transaction t) {
        String description = t.description();
        String datePart;

        // pick out the "22MAY" bit after POS or POSC
        if (description.startsWith("POSC")) {
            datePart = description.substring(4, 9);   // "POSC27NOV EVER DISH" -> "27NOV"
        } else if (description.startsWith("POS")) {
            datePart = description.substring(3, 8);   // "POS22MAY Spotify" -> "22MAY"
        } else {
            return t.date(); // no date inside (e.g. aib), so use the posting date
        }

        try {
            int day = Integer.parseInt(datePart.substring(0, 2));   // "22"
            String monthText = datePart.substring(2, 5);             // "MAY"

            // find where the month is in this string, e.g. MAY is at position 12, 12 / 3 + 1 = 5
            int month = "JANFEBMARAPRMAYJUNJULAUGSEPOCTNOVDEC".indexOf(monthText) / 3 + 1;

            // the description has no year, so use the year it was posted
            int year = t.date().getYear();

            // e.g. charged 30DEC but posted in january, so it was last year
            if (month > t.date().getMonthValue()) {
                year = year - 1;
            }

            return LocalDate.of(year, month, day);

        } catch (Exception e) {
            // anything weird in the description, just use the posting date
            return t.date();
        }
    }
}