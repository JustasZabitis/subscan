package ie.tus.backend.generator;

import java.util.List;

import ie.tus.backend.parser.Transaction;

// a fake bank statement plus the answer key
// realSubscriptions is the list of merchants that really are subscriptions
// so we can check if the engine got them right
public record LabelledStatement(
        List<Transaction> transactions,
        List<String> realSubscriptions
) {
}