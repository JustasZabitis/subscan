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
}