package ie.tus.backend.merchant;

import org.apache.commons.text.similarity.JaroWinklerSimilarity;

// checks if two merchant names are close enough to be the same shop
// e.g. CIRCLE K M6 and CIRCLE K TU
public class FuzzyMatcher {

    // 0.9 seemed like a good cut off, can change later
    private static final double THRESHOLD = 0.9;

    private final JaroWinklerSimilarity similarity = new JaroWinklerSimilarity();

    public boolean isSameMerchant(String a, String b) {
        // nothing to compare
        if (a == null || b == null) {
            return false;
        }

        // ignore upper/lower case
        double score = similarity.apply(a.toUpperCase(), b.toUpperCase());

        return score >= THRESHOLD;
    }
}