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

        // spotify, 6.99 on the 22nd of every month
        for (int i = 0; i < months; i++) {
            LocalDate date = start.plusMonths(i).withDayOfMonth(22);

            // make it look like a real boi description, e.g. "POS22JAN Spotify"
            String month = date.getMonth().toString().substring(0, 3); // JANUARY -> JAN
            String description = "POS22" + month + " Spotify";

            transactions.add(new Transaction(date, description, new BigDecimal("-6.99"), "EUR"));
        }
        realSubscriptions.add("Spotify");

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

        return new LabelledStatement(transactions, realSubscriptions);
    }
}