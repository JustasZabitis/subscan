package ie.tus.backend.detection;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import ie.tus.backend.merchant.FuzzyMatcher;

import ie.tus.backend.merchant.MerchantCleaner;
import ie.tus.backend.parser.Transaction;

// improved subscription finder
// uses the real charge date and allows one gap to be a bit off
public class EnhancedDetector {

    public List<Subscription> detect(List<Transaction> transactions) {
        MerchantCleaner cleaner = new MerchantCleaner();
        FuzzyMatcher matcher = new FuzzyMatcher();
        List<Subscription> subscriptions = new ArrayList<>();

        // put each shop's payments into its own list (same as the naive engine)
        Map<String, List<Transaction>> groups = new HashMap<>();
        for (Transaction t : transactions) {
            // only money going out (minus amounts)
            if (t.amount().compareTo(BigDecimal.ZERO) < 0) {
                String name = cleaner.clean(t.description());

                // if a group already has a name thats nearly the same, use that group
                for (String existing : groups.keySet()) {
                    if (matcher.isSameMerchant(existing, name)) {
                        name = existing;
                        break;
                    }
                }

                if (!groups.containsKey(name)) {
                    groups.put(name, new ArrayList<>());
                }
                groups.get(name).add(t);
            }
        }

        // check each shop
        for (String name : groups.keySet()) {
            List<Transaction> payments = removeDoubleCharges(groups.get(name));

            // work out which cycle it fits, if any
            String frequency = null;

            // weekly needs at least 3 payments, 2 payments a week apart could just be a coincidence
            if (payments.size() >= 3 && fitsCycle(payments, 6, 8)) {
                frequency = "weekly";
            } else if (fitsCycle(payments, 28, 31)) {
                frequency = "monthly";
            } else if (fitsCycle(payments, 88, 93)) {
                frequency = "quarterly";
            } else if (fitsCycle(payments, 360, 370)) {
                frequency = "yearly";
            }

            // paid at least twice and fits one of the cycles
            if (payments.size() >= 2 && frequency != null) {
                // use the newest payment, so it shows the current price
                Transaction newest = payments.get(0);
                for (Transaction t : payments) {
                    if (t.date().isAfter(newest.date())) {
                        newest = t;
                    }
                }
                BigDecimal amount = newest.amount().negate(); // make it positive

                // same confidence as the naive engine for now, a smarter one comes later
                double confidence = Math.min(1.0, payments.size() / 6.0);

                subscriptions.add(new Subscription(name, amount, frequency, payments.size(), confidence));
            }
        }
        return subscriptions;
    }

    // if the same amount is charged twice on one day, only keep the first one
    private List<Transaction> removeDoubleCharges(List<Transaction> payments) {
        List<Transaction> kept = new ArrayList<>();

        for (Transaction t : payments) {
            boolean alreadyHaveIt = false;

            for (Transaction k : kept) {
                boolean sameDay = ChargeDate.find(k).equals(ChargeDate.find(t));
                boolean sameAmount = k.amount().compareTo(t.amount()) == 0;
                if (sameDay && sameAmount) {
                    alreadyHaveIt = true;
                }
            }

            if (!alreadyHaveIt) {
                kept.add(t);
            }
        }
        return kept;
    }

    // checks the gaps between payments fit the cycle and the price stays about the same
    // difference from the naive engine:
    //   1. uses the real charge date from the description, not the posting date
    //   2. allows ONE gap to be off, as long as there are at least 3 payments
    //   3. allows ONE price change, as long as there are at least 4 payments.
    private boolean fitsCycle(List<Transaction> payments, int minDays, int maxDays) {
        int badGaps = 0;
        int priceChanges = 0;

        for (int i = 1; i < payments.size(); i++) {
            Transaction before = payments.get(i - 1);
            Transaction after = payments.get(i);

            // use the real charge date (e.g. POS22MAY -> 22 may)
            LocalDate beforeDate = ChargeDate.find(before);
            LocalDate afterDate = ChargeDate.find(after);

            // count gaps that dont fit the cycle
            long days = Math.abs(ChronoUnit.DAYS.between(beforeDate, afterDate));
            if (days < minDays || days > maxDays) {
                badGaps++;
            }

            // count it if the price changes by more than 10%
            double price1 = before.amount().doubleValue();
            double price2 = after.amount().doubleValue();
            if (Math.abs(price1 - price2) > Math.abs(price1) * 0.1) {
                priceChanges++;
            }
        }

        // the price going up once is fine, but not if it keeps changing
        if (priceChanges > 1) {
            return false;
        }

        // need at least 4 payments to call it a price change
        if (priceChanges == 1 && payments.size() < 4) {
            return false;
        }

        // with 3 or more payments, one bad gap is ok
        if (payments.size() >= 3) {
            return badGaps <= 1;
        }

        // with only 2 payments there is just one gap, so it has to be right
        return badGaps == 0;
    }
}