package ie.tus.backend.merchant;

// decides if two merchant names are close enough to be the same shop
// e.g. "CIRCLE K M6" and "CIRCLE K TU"
public class FuzzyMatcher {

    public boolean sameMerchant(String a, String b) {
        return a.equals(b); // TODO - only exact matches for now
    }
}