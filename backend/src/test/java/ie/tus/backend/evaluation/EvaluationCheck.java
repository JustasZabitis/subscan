package ie.tus.backend.evaluation;

import java.util.List;

import ie.tus.backend.detection.EnhancedDetector;
import ie.tus.backend.detection.NaiveDetector;
import ie.tus.backend.detection.Subscription;
import ie.tus.backend.generator.LabelledStatement;
import ie.tus.backend.generator.StatementGenerator;

// makes a fake statement, runs both engines on it and prints how accurate they were
// not a unit test, just something to run by hand
public class EvaluationCheck {

    public static void main(String[] args) {
        // 12 months of fake transactions with a known answer key
        LabelledStatement statement = new StatementGenerator().generate(12);
        System.out.println("Real subscriptions: " + statement.realSubscriptions());

        // run both engines on the same statement
        List<Subscription> naive = new NaiveDetector().detect(statement.transactions());
        List<Subscription> enhanced = new EnhancedDetector().detect(statement.transactions());

        printResults("Naive", naive, statement.realSubscriptions());
        printResults("Enhanced", enhanced, statement.realSubscriptions());
    }

    // prints what one engine found and its scores
    private static void printResults(String engine, List<Subscription> found, List<String> real) {
        System.out.println();
        System.out.println(engine + " engine found:");
        for (Subscription s : found) {
            System.out.println("  " + s.merchant() + " - " + s.amount() + " - " + s.frequency()
                    + " - paid " + s.payments() + " times");
        }

        EvaluationResult result = new Evaluator().evaluate(found, real);
        System.out.println("  Precision: " + result.precision());
        System.out.println("  Recall:    " + result.recall());
        System.out.println("  F1:        " + result.f1());
    }
}