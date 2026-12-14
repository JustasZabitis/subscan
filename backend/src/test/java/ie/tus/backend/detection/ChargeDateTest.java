package ie.tus.backend.detection;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import ie.tus.backend.parser.Transaction;

class ChargeDateTest {

    @Test
    void readsDateFromBoiDescription() {
        // charged on the 22nd but the bank posted it on the 25th
        Transaction t = new Transaction(LocalDate.of(2026, 5, 25), "POS22MAY Spotify", new BigDecimal("-6.99"), "EUR");

        assertEquals(LocalDate.of(2026, 5, 22), ChargeDate.find(t));
    }

    @Test
    void usesPostingDateWhenThereIsNoDateInside() {
        // aib descriptions dont have a date in them
        Transaction t = new Transaction(LocalDate.of(2026, 11, 6), "VDP-SNAPFITNES* SN", new BigDecimal("-39.99"), "EUR");

        assertEquals(LocalDate.of(2026, 11, 6), ChargeDate.find(t));
    }
}