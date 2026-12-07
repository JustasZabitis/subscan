package ie.tus.backend.generator;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

        // there should be lots more than just the 6 spotify payments
        assertTrue(statement.transactions().size() > 6);

        // but only spotify is a real subscription
        assertEquals(1, statement.realSubscriptions().size());
    }

    @Test
    void hasSeveralSubscriptions() {
        LabelledStatement statement = generator.generate(6);

        // spotify, netflix and a gym should all be in the answer key
        assertEquals(3, statement.realSubscriptions().size());
        assertTrue(statement.realSubscriptions().contains("Netflix"));
        assertTrue(statement.realSubscriptions().contains("GYM PLUS"));
    }
}