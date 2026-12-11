package ie.tus.backend.evaluation;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import ie.tus.backend.detection.Subscription;

class EvaluatorTest {

    @Test
    void worksOutPrecisionAndRecall() {
        // the engine found spotify and netflix (right) and tesco (wrong)
        List<Subscription> found = List.of(
                new Subscription("Spotify", new BigDecimal("6.99"), "monthly", 6, 1.0),
                new Subscription("Netflix", new BigDecimal("15.99"), "monthly", 6, 1.0),
                new Subscription("TESCO STORE", new BigDecimal("20.00"), "monthly", 3, 0.5)
        );

        // the real ones are spotify, netflix and the gym (gym was missed)
        List<String> real = List.of("Spotify", "Netflix", "GYM PLUS");

        EvaluationResult result = new Evaluator().evaluate(found, real);

        // 2 right out of 3 found, and 2 found out of 3 real
        assertEquals(2.0 / 3, result.precision(), 0.01);
        assertEquals(2.0 / 3, result.recall(), 0.01);
    }

    @Test
    void nothingFoundGivesZeroNotNaN() {
        // the engine found nothing at all
        List<Subscription> found = List.of();
        List<String> real = List.of("Spotify", "Netflix");

        EvaluationResult result = new Evaluator().evaluate(found, real);

        assertEquals(0.0, result.precision(), 0.01);
        assertEquals(0.0, result.f1(), 0.01);
    }
}