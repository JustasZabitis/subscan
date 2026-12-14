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

    @Test
    void readsDateFromContactlessPayment() {
        Transaction t = new Transaction(LocalDate.of(2025, 11, 28), "POSC27NOV EVER DISH", new BigDecimal("-6.30"), "EUR");

        assertEquals(LocalDate.of(2025, 11, 27), ChargeDate.find(t));
    }

    @Test
    void handlesDecemberChargePostedInJanuary() {
        // charged 30 december 2025 but posted 2 january 2026
        Transaction t = new Transaction(LocalDate.of(2026, 1, 2), "POS30DEC Netflix", new BigDecimal("-15.99"), "EUR");

        assertEquals(LocalDate.of(2025, 12, 30), ChargeDate.find(t));
    }
}