package ie.tus.backend.merchant;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// tests for matching merchant names that are nearly the same
class FuzzyMatcherTest {

    FuzzyMatcher matcher = new FuzzyMatcher();

    @Test
    void sameShopDifferentEndingMatches() {
        // same petrol station, different location codes
        assertTrue(matcher.isSameMerchant("CIRCLE K M6", "CIRCLE K TU"));
    }

    @Test
    void differentCaseStillMatches() {
        assertTrue(matcher.isSameMerchant("Spotify", "SPOTIFY"));
    }

    @Test
    void differentShopsDontMatch() {
        assertFalse(matcher.isSameMerchant("NETFLIX", "TESCO"));
    }

    @Test
    void nullDoesntMatch() {
        assertFalse(matcher.isSameMerchant(null, "TESCO"));
    }
}