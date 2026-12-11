package ie.tus.backend.evaluation;

import java.util.List;

import ie.tus.backend.detection.Subscription;

// compares what an engine found with the answer key
public class Evaluator {

    public EvaluationResult evaluate(List<Subscription> found, List<String> real) {
        int truePositives = 0;   // found and really is a subscription
        int falsePositives = 0;  // found but isnt really one

        for (Subscription s : found) {
            if (real.contains(s.merchant())) {
                truePositives++;
            } else {
                falsePositives++;
            }
        }

        // real ones the engine didnt find
        int falseNegatives = real.size() - truePositives;

        double precision = (double) truePositives / (truePositives + falsePositives);
        double recall = (double) truePositives / (truePositives + falseNegatives);
        double f1 = 2 * precision * recall / (precision + recall);

        return new EvaluationResult(precision, recall, f1);
    }
}