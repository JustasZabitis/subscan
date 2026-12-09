package ie.tus.backend.generator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class StatementGeneratorTest {

    StatementGenerator generator = new StatementGenerator();

    @Test
    void addsSpotifyEveryMonth() {
        LabelledStatement statement = generator.generate(6);

        // count how many spotify payments are in the fake statement
        int spotify = 0;
        for (var t : statement.transactions()) {
            if (t.description().contains("Spotify")) {
                spotify++;
            }
        }

        assertEquals(6, spotify);
        assertTrue(statement.realSubscriptions().contains("Spotify"));
    }

    @Test
    void addsShoppingThatIsNotASubscription() {
        LabelledStatement statement = generator.generate(6);

        // 3 subscriptions x 6 months = 18, so anything more than that is shopping
        assertTrue(statement.transactions().size() > 18);

        // shops should never be in the answer key
        assertFalse(statement.realSubscriptions().contains("TESCO STORE"));
        assertFalse(statement.realSubscriptions().contains("CENTRA"));
    }

    @Test
    void hasSeveralSubscriptions() {
        LabelledStatement statement = generator.generate(6);

        // spotify, netflix and a gym should all be in the answer key
        assertEquals(3, statement.realSubscriptions().size());
        assertTrue(statement.realSubscriptions().contains("Netflix"));
        assertTrue(statement.realSubscriptions().contains("GYM PLUS"));
    }

    @Test
    void addsBarberThatIsNotASubscription() {
        LabelledStatement statement = generator.generate(6);

        // count the barber visits
        int barber = 0;
        for (var t : statement.transactions()) {
            if (t.description().contains("SUMUP  *WOL")) {
                barber++;
            }
        }

        // the barber is in the statement but not in the answer key
        assertTrue(barber > 0);
        assertFalse(statement.realSubscriptions().contains("WOL"));
    }

    @Test
    void subscriptionsAreSometimesPostedLate() {
        LabelledStatement statement = generator.generate(6);

        // spotify always says POS22 but sometimes the bank posts it a few days later
        boolean late = false;
        for (var t : statement.transactions()) {
            if (t.description().contains("Spotify") && t.date().getDayOfMonth() != 22) {
                late = true;
            }
        }

        assertTrue(late);
    }
}