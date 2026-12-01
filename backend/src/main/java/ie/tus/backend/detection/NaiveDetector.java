package ie.tus.backend.detection;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ie.tus.backend.merchant.MerchantCleaner;
import ie.tus.backend.parser.Transaction;

// simple rule based subscription finder
// later there will be an enhanced one to compare it against
public class NaiveDetector {

    public List<Subscription> detect(List<Transaction> transactions) {
        MerchantCleaner cleaner = new MerchantCleaner();
        List<Subscription> subscriptions = new ArrayList<>();

        // put each shop's payments into its own list
        Map<String, List<Transaction>> groups = new HashMap<>();
        for (Transaction t : transactions) {
            // only money going out (minus amounts)
            if (t.amount().compareTo(BigDecimal.ZERO) < 0) {
                String name = cleaner.clean(t.description());
                if (!groups.containsKey(name)) {
                    groups.put(name, new ArrayList<>());
                }
                groups.get(name).add(t);
            }
        }

        // check each shop
        for (String name : groups.keySet()) {
            List<Transaction> payments = groups.get(name);

            // paid at least twice and about a month apart each time
            if (payments.size() >= 2 && isMonthly(payments)) {
                BigDecimal amount = payments.get(0).amount().negate(); // make it positive
                subscriptions.add(new Subscription(name, amount, "monthly", payments.size()));
            }
        }
        return subscriptions;
    }

    // checks every payment is about a month after the one before, and about the same price
    private boolean isMonthly(List<Transaction> payments) {
        for (int i = 1; i < payments.size(); i++) {
            Transaction before = payments.get(i - 1);
            Transaction after = payments.get(i);

            // about a month apart
            long days = Math.abs(ChronoUnit.DAYS.between(before.date(), after.date()));
            if (days < 28 || days > 31) {
                return false;
            }

            // about the same price (no more than 10% different)
            double price1 = before.amount().doubleValue();
            double price2 = after.amount().doubleValue();
            if (Math.abs(price1 - price2) > Math.abs(price1) * 0.1) {
                return false;
            }
        }
        return true;
    }
}