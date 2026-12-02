package ie.tus.backend.detection;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import ie.tus.backend.parser.Transaction;

class NaiveDetectorTest {

    NaiveDetector detector = new NaiveDetector();

    @Test
    void findsMonthlySpotify() {
        // spotify paid 3 times, about a month apart, same amount
        List<Transaction> transactions = List.of(
                new Transaction(LocalDate.of(2026, 4, 22), "POS22APR Spotify P41B", new BigDecimal("-6.99"), "EUR"),
                new Transaction(LocalDate.of(2026, 5, 22), "POS22MAY Spotify P42B", new BigDecimal("-6.99"), "EUR"),
                new Transaction(LocalDate.of(2026, 6, 22), "POS22JUN Spotify P43C", new BigDecimal("-6.99"), "EUR")
        );

        List<Subscription> result = detector.detect(transactions);

        assertEquals(1, result.size());
        assertEquals("Spotify", result.get(0).merchant());
        assertEquals("monthly", result.get(0).frequency());
    }

    @Test
    void ignoresBarberWithIrregularDates() {
        // same amount every time but the gaps are 56, 37 and 44 days
        List<Transaction> transactions = List.of(
                new Transaction(LocalDate.of(2026, 3, 12), "POSC12MAR SUMUP  *WOL", new BigDecimal("-20.00"), "EUR"),
                new Transaction(LocalDate.of(2026, 5, 7), "POSC07MAY SUMUP  *WOL", new BigDecimal("-20.00"), "EUR"),
                new Transaction(LocalDate.of(2026, 6, 13), "POSC13JUN SumUp  *Wol", new BigDecimal("-20.00"), "EUR"),
                new Transaction(LocalDate.of(2026, 7, 27), "POSC27JUL SUMUP  *WOL", new BigDecimal("-20.00"), "EUR")
        );

        List<Subscription> result = detector.detect(transactions);

        assertEquals(0, result.size());
    }

    @Test
    void ignoresShopWithDifferentAmounts() {
        // a month apart but different amounts each time, just shopping
        List<Transaction> transactions = List.of(
                new Transaction(LocalDate.of(2026, 1, 10), "POSC10JAN TESCO STORE", new BigDecimal("-12.50"), "EUR"),
                new Transaction(LocalDate.of(2026, 2, 9), "POSC09FEB TESCO STORE", new BigDecimal("-45.00"), "EUR"),
                new Transaction(LocalDate.of(2026, 3, 11), "POSC11MAR TESCO STORE", new BigDecimal("-8.20"), "EUR")
        );

        List<Subscription> result = detector.detect(transactions);

        assertEquals(0, result.size());
    }

    @Test
    void findsWeeklySubscription() {
        // something paid every 7 days, like a weekly magazine or app
        List<Transaction> transactions = List.of(
                new Transaction(LocalDate.of(2026, 3, 2), "VDP-WEEKLY NEWS", new BigDecimal("-3.00"), "EUR"),
                new Transaction(LocalDate.of(2026, 3, 9), "VDP-WEEKLY NEWS", new BigDecimal("-3.00"), "EUR"),
                new Transaction(LocalDate.of(2026, 3, 16), "VDP-WEEKLY NEWS", new BigDecimal("-3.00"), "EUR")
        );

        List<Subscription> result = detector.detect(transactions);

        assertEquals(1, result.size());
        assertEquals("weekly", result.get(0).frequency());
    }

    @Test
    void findsYearlySubscription() {
        // paid once a year, like amazon prime
        List<Transaction> transactions = List.of(
                new Transaction(LocalDate.of(2025, 1, 5), "POS05JAN Amazon.ie", new BigDecimal("-89.00"), "EUR"),
                new Transaction(LocalDate.of(2026, 1, 5), "POS05JAN Amazon.ie", new BigDecimal("-89.00"), "EUR")
        );

        List<Subscription> result = detector.detect(transactions);

        assertEquals("yearly", result.get(0).frequency());
    }

    @Test
    void ignoresSinglePayment() {
        // only paid once, so theres no pattern yet
        List<Transaction> transactions = List.of(
                new Transaction(LocalDate.of(2026, 4, 22), "POS22APR Spotify P41B", new BigDecimal("-6.99"), "EUR")
        );

        List<Subscription> result = detector.detect(transactions);

        assertEquals(0, result.size());
    }

    @Test
    void moreDetectedPaymentsGiveHigherConfidence() {
        // spotify paid 3 times so confidence should be 3 / 6 = 0.5
        List<Transaction> transactions = List.of(
                new Transaction(LocalDate.of(2026, 4, 22), "POS22APR Spotify P41B", new BigDecimal("-6.99"), "EUR"),
                new Transaction(LocalDate.of(2026, 5, 22), "POS22MAY Spotify P42B", new BigDecimal("-6.99"), "EUR"),
                new Transaction(LocalDate.of(2026, 6, 22), "POS22JUN Spotify P43C", new BigDecimal("-6.99"), "EUR")
        );

        List<Subscription> result = detector.detect(transactions);

        assertEquals(0.5, result.get(0).confidence(), 0.01);
    }
}