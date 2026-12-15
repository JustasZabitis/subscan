package ie.tus.backend.detection;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.List;

import ie.tus.backend.parser.BankDetector;
import ie.tus.backend.parser.StatementParser;
import ie.tus.backend.parser.Transaction;

// runs my real statement through both detectors to see what they find
// not a unit test, just something to run by hand
public class DetectionCheck {

    public static void main(String[] args) throws Exception {
        // my real statement, this stays on my pc and never goes in the repo
        String path = "C:/Users/justa/Downloads/boi_jz.csv";

        // read the header to find out which bank it is
        BufferedReader reader = new BufferedReader(new FileReader(path));
        String header = reader.readLine();
        reader.close();

        StatementParser parser = new BankDetector().detect(header);
        List<Transaction> transactions = parser.parse(new FileReader(path));

        // run both engines on the same statement
        printResults("Naive", new NaiveDetector().detect(transactions));
        printResults("Enhanced", new EnhancedDetector().detect(transactions));
    }

    // prints what one engine found
    private static void printResults(String engine, List<Subscription> found) {
        System.out.println();
        System.out.println(engine + " engine found:");
        for (Subscription s : found) {
            System.out.println("  " + s.merchant() + " - " + s.amount() + " - " + s.frequency()
                    + " - paid " + s.payments() + " times - confidence " + s.confidence());
        }
    }
}