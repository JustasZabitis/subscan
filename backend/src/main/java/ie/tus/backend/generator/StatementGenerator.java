package ie.tus.backend.generator;

import java.util.List;

// makes fake bank statements for testing the detection engines
public class StatementGenerator {

    public LabelledStatement generate(int months) {
        return new LabelledStatement(List.of(), List.of()); // TODO
    }
}