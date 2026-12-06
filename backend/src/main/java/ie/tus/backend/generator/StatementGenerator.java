package ie.tus.backend.generator;

import ie.tus.backend.parser.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// makes fake bank statements for testing the detection engines
public class StatementGenerator {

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

        return new LabelledStatement(transactions, realSubscriptions);
    }
}