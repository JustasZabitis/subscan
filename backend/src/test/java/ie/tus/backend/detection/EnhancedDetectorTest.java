package ie.tus.backend.detection;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import ie.tus.backend.parser.Transaction;

class EnhancedDetectorTest {

    EnhancedDetector detector = new EnhancedDetector();

    @Test
    void findsSpotifyEvenWhenPostedLate() {
        // charged on the 22nd but posted on the 23rd, 25th and 23rd
        // the naive engine misses this because one gap is 32 days
        List<Transaction> transactions = List.of(
                new Transaction(LocalDate.of(2026, 4, 23), "POS22APR Spotify P41B", new BigDecimal("-6.99"), "EUR"),
                new Transaction(LocalDate.of(2026, 5, 25), "POS22MAY Spotify P42B", new BigDecimal("-6.99"), "EUR"),
                new Transaction(LocalDate.of(2026, 6, 23), "POS22JUN Spotify P43C", new BigDecimal("-6.99"), "EUR")
        );

        List<Subscription> result = detector.detect(transactions);

        assertEquals(1, result.size());
        assertEquals("Spotify", result.get(0).merchant());
    }

    @Test
    void allowsOneLateGap() {
        // aib has no date inside the description, one gap is 35 days instead of about 30
        List<Transaction> transactions = List.of(
                new Transaction(LocalDate.of(2026, 1, 2), "VDP-SNAPFITNES* SN", new BigDecimal("-39.99"), "EUR"),
                new Transaction(LocalDate.of(2026, 2, 2), "VDP-SNAPFITNES* SN", new BigDecimal("-39.99"), "EUR"),
                new Transaction(LocalDate.of(2026, 3, 9), "VDP-SNAPFITNES* SN", new BigDecimal("-39.99"), "EUR"),
                new Transaction(LocalDate.of(2026, 4, 8), "VDP-SNAPFITNES* SN", new BigDecimal("-39.99"), "EUR")
        );

        List<Subscription> result = detector.detect(transactions);

        assertEquals(1, result.size());
    }

    @Test
    void stillIgnoresTheBarber() {
        // every gap is wrong, so allowing one bad gap shouldnt be enough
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
    void twoPaymentsAWeekApartIsNotEnough() {
        // a shop paid twice, 6 days apart, just a coincidence (like Darouiche H)
        List<Transaction> transactions = List.of(
                new Transaction(LocalDate.of(2026, 6, 29), "POSC26JUN CORNER SHOP", new BigDecimal("-3.70"), "EUR"),
                new Transaction(LocalDate.of(2026, 7, 3), "POSC02JUL CORNER SHOP", new BigDecimal("-3.70"), "EUR")
        );

        List<Subscription> result = detector.detect(transactions);

        assertEquals(0, result.size());
    }

    @Test
    void threeWeeklyPaymentsIsStillWeekly() {
        // paid every 7 days, 3 times, so it should still count
        List<Transaction> transactions = List.of(
                new Transaction(LocalDate.of(2026, 3, 2), "VDP-WEEKLY NEWS", new BigDecimal("-3.00"), "EUR"),
                new Transaction(LocalDate.of(2026, 3, 9), "VDP-WEEKLY NEWS", new BigDecimal("-3.00"), "EUR"),
                new Transaction(LocalDate.of(2026, 3, 16), "VDP-WEEKLY NEWS", new BigDecimal("-3.00"), "EUR")
        );

        List<Subscription> result = detector.detect(transactions);

        assertEquals("weekly", result.get(0).frequency());
    }

    @Test
    void groupsNamesThatAreNearlyTheSame() {
        // same direct debit but the name gets cut off differently some months
        List<Transaction> transactions = List.of(
                new Transaction(LocalDate.of(2026, 1, 5), "D/D BORD GAIS ENERGY", new BigDecimal("-60.00"), "EUR"),
                new Transaction(LocalDate.of(2026, 2, 5), "D/D BORD GAIS ENERG", new BigDecimal("-60.00"), "EUR"),
                new Transaction(LocalDate.of(2026, 3, 5), "D/D BORD GAIS ENERGY", new BigDecimal("-60.00"), "EUR")
        );

        List<Subscription> result = detector.detect(transactions);

        // should be one monthly subscription, not two broken groups
        assertEquals(1, result.size());
        assertEquals("monthly", result.get(0).frequency());
    }

    @Test
    void sameDayChargesCountAsOne() {
        // like microsoft on my boi statement, charged twice on the same day
        List<Transaction> transactions = List.of(
                new Transaction(LocalDate.of(2025, 12, 4), "POS03DEC Microsoft*PC", new BigDecimal("-11.99"), "EUR"),
                new Transaction(LocalDate.of(2026, 1, 5), "POS03JAN Microsoft*PC", new BigDecimal("-11.99"), "EUR"),
                new Transaction(LocalDate.of(2026, 2, 4), "POS03FEB MICROSOFT*PC", new BigDecimal("-11.99"), "EUR"),
                new Transaction(LocalDate.of(2026, 5, 20), "POS19MAY Microsoft*St", new BigDecimal("-12.99"), "EUR"),
                new Transaction(LocalDate.of(2026, 5, 20), "POS19MAY MICROSOFT*ST", new BigDecimal("-12.99"), "EUR"),
                new Transaction(LocalDate.of(2026, 6, 22), "POS19JUN MICROSOFT PA", new BigDecimal("-12.99"), "EUR")
        );

        List<Subscription> result = detector.detect(transactions);

        assertEquals(1, result.size());
        assertEquals("Microsoft", result.get(0).merchant());
    }

    @Test
    void twoPaymentsOnTheSameDayIsNotASubscription() {
        // two coffees on one day, not a subscription
        List<Transaction> transactions = List.of(
                new Transaction(LocalDate.of(2026, 3, 2), "POSC02MAR CAFE", new BigDecimal("-4.00"), "EUR"),
                new Transaction(LocalDate.of(2026, 3, 2), "POSC02MAR CAFE", new BigDecimal("-4.00"), "EUR")
        );

        assertEquals(0, detector.detect(transactions).size());
    }

    @Test
    void stillFoundAfterABigPriceRise() {
        // 30 euro then 40 euro, thats more than 10% but its the same subscription
        List<Transaction> transactions = List.of(
                new Transaction(LocalDate.of(2026, 1, 5), "D/D BROADBAND CO", new BigDecimal("-30.00"), "EUR"),
                new Transaction(LocalDate.of(2026, 2, 5), "D/D BROADBAND CO", new BigDecimal("-30.00"), "EUR"),
                new Transaction(LocalDate.of(2026, 3, 5), "D/D BROADBAND CO", new BigDecimal("-30.00"), "EUR"),
                new Transaction(LocalDate.of(2026, 4, 5), "D/D BROADBAND CO", new BigDecimal("-40.00"), "EUR"),
                new Transaction(LocalDate.of(2026, 5, 5), "D/D BROADBAND CO", new BigDecimal("-40.00"), "EUR")
        );

        List<Subscription> result = detector.detect(transactions);

        assertEquals(1, result.size());
        // should show the new price, not the old one
        assertEquals(new BigDecimal("40.00"), result.get(0).amount());
    }

    @Test
    void priceThatKeepsChangingIsNotASubscription() {
        // different amount every month, like topping up a card
        List<Transaction> transactions = List.of(
                new Transaction(LocalDate.of(2026, 1, 5), "D/D TOP UP", new BigDecimal("-12.00"), "EUR"),
                new Transaction(LocalDate.of(2026, 2, 5), "D/D TOP UP", new BigDecimal("-30.00"), "EUR"),
                new Transaction(LocalDate.of(2026, 3, 5), "D/D TOP UP", new BigDecimal("-19.00"), "EUR"),
                new Transaction(LocalDate.of(2026, 4, 5), "D/D TOP UP", new BigDecimal("-45.00"), "EUR")
        );

        assertEquals(0, detector.detect(transactions).size());
    }
}


