package ie.tus.backend.evaluation;

import java.util.List;

import ie.tus.backend.detection.NaiveDetector;
import ie.tus.backend.detection.Subscription;
import ie.tus.backend.generator.LabelledStatement;
import ie.tus.backend.generator.StatementGenerator;

// makes a fake statement, runs the naive engine on it and prints how accurate it was
// not a unit test, just something to run by hand
public class EvaluationCheck {

    public static void main(String[] args) {
        // 12 months of fake transactions with a known answer key
        LabelledStatement statement = new StatementGenerator().generate(12);

        // run the naive engine
        List<Subscription> found = new NaiveDetector().detect(statement.transactions());

        // show what it found
        System.out.println("Real subscriptions: " + statement.realSubscriptions());
        System.out.println();
        System.out.println("Naive engine found:");
        for (Subscription s : found) {
            System.out.println("  " + s.merchant() + " - " + s.amount() + " - " + s.frequency()
                    + " - paid " + s.payments() + " times");
        }

        // work out the scores
        EvaluationResult result = new Evaluator().evaluate(found, statement.realSubscriptions());

        System.out.println();
        System.out.println("Precision: " + result.precision());
        System.out.println("Recall:    " + result.recall());
        System.out.println("F1:        " + result.f1());
    }
}