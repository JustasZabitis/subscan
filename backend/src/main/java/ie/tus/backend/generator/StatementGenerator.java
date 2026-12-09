package ie.tus.backend.generator;

import ie.tus.backend.parser.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// makes fake bank statements for testing the detection engines
public class StatementGenerator {

    // fixed seed so the fake statement comes out the same every time we run it
    private final Random random = new Random(42);

    // normal shops, these are NOT subscriptions
    private final String[] shops = {"TESCO STORE", "CENTRA", "MCDONALDS", "CIRCLE K", "LIDL", "SPAR"};


    public LabelledStatement generate(int months) {
        List<Transaction> transactions = new ArrayList<>();
        List<String> realSubscriptions = new ArrayList<>();

        // the fake statement starts in january 2026
        LocalDate start = LocalDate.of(2026, 1, 1);

        // real subscriptions, each one goes in the answer key too
        addMonthly(transactions, months, "Spotify", "6.99", 22);
        realSubscriptions.add("Spotify");

        addMonthly(transactions, months, "Netflix", "15.99", 3);
        realSubscriptions.add("Netflix");

        addMonthly(transactions, months, "GYM PLUS", "40.00", 1);
        realSubscriptions.add("GYM PLUS");

        // add about 10 random shop payments every month
        for (int i = 0; i < months; i++) {
            for (int j = 0; j < 10; j++) {
                LocalDate date = start.plusMonths(i).withDayOfMonth(1 + random.nextInt(28)); // random day 1 to 28
                String shop = shops[random.nextInt(shops.length)];                          // random shop
                String month = date.getMonth().toString().substring(0, 3);
                String day = String.format("%02d", date.getDayOfMonth());                   // e.g. 05

                // random amount between 2.00 and 60.00
                int cents = 200 + random.nextInt(5800);
                BigDecimal amount = BigDecimal.valueOf(cents, 2).negate();

                transactions.add(new Transaction(date, "POSC" + day + month + " " + shop, amount, "EUR"));
            }
        }

        // barber, always 20.00 but on random days 5 to 8 weeks apart
        // looks like a subscription but isnt, NOT added to the answer key
        LocalDate visit = start.plusDays(10);
        LocalDate end = start.plusMonths(months);
        while (visit.isBefore(end)) {
            String month = visit.getMonth().toString().substring(0, 3);
            String day = String.format("%02d", visit.getDayOfMonth());

            transactions.add(new Transaction(visit, "POSC" + day + month + " SUMUP  *WOL",
                    new BigDecimal("-20.00"), "EUR"));

            visit = visit.plusDays(35 + random.nextInt(25)); // next visit 35 to 59 days later
        }

        return new LabelledStatement(transactions, realSubscriptions);
    }

    // adds a subscription paid on the same day every month
    private void addMonthly(List<Transaction> transactions, int months, String name, String amount, int day) {
        LocalDate start = LocalDate.of(2026, 1, 1);

        for (int i = 0; i < months; i++) {

            // the bank sometimes posts it 0 to 3 days after the real charge date
            LocalDate date = start.plusMonths(i).withDayOfMonth(day).plusDays(random.nextInt(4));

            // make it look like a real boi description, e.g. "POS22JAN Spotify"
            String month = date.getMonth().toString().substring(0, 3); // JANUARY -> JAN
            String dayText = String.format("%02d", day);                // 3 -> 03

            transactions.add(new Transaction(date, "POS" + dayText + month + " " + name,
                    new BigDecimal(amount).negate(), "EUR"));
        }
    }
}