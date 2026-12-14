package ie.tus.backend.detection;

import java.time.LocalDate;

import ie.tus.backend.parser.Transaction;

// boi descriptions have the real charge date in them, e.g. "POS22MAY Spotify"
// the csv date is when the bank posted it, which can be a few days later
public class ChargeDate {

    public static LocalDate find(Transaction t) {
        return t.date(); // TODO - just the posting date for now
    }
}