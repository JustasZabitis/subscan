package ie.tus.backend.evaluation;

// how well an engine did against the answer key
public record EvaluationResult(
        double precision,   // of what it found, how much was right
        double recall,      // of the real subscriptions, how many it found
        double f1           // one number that balances both
) {
}