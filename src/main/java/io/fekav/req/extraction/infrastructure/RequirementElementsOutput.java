package io.fekav.req.extraction.infrastructure;

import java.util.List;

public record RequirementElementsOutput(
    String SUBJECT,
    String ACTION,
    String OBJECT,
    List<String> CONSTRAINT,
    List<String> CONDITION
) {
}
