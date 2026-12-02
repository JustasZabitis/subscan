package ie.tus.backend.detection;

import java.math.BigDecimal;

// a subscription the engine found, e.g. Spotify, 6.99, monthly, paid 6 times
public record Subscription(
        String merchant,
        BigDecimal amount,
        String frequency,   // weekly, monthly, quarterly or yearly
        int payments,        // how many times it was paid in the statement
        double confidence   // 0 to 1, how sure we are its a subscription
) {
}