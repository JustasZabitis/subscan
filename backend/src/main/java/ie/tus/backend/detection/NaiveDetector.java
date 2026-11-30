package ie.tus.backend.detection;

import java.util.List;

import ie.tus.backend.parser.Transaction;

// simple rule based subscription finder
// later there will be an enhanced one to compare it against
public class NaiveDetector {

    public List<Subscription> detect(List<Transaction> transactions) {
        return List.of(); // TODO
    }
}