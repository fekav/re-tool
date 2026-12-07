package io.fekav.req.extraction.infrastructure;

import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import io.fekav.platform.structuredoutput.StructuredOutputContract;
import io.fekav.req.extraction.domain.Action;
import io.fekav.req.extraction.domain.Condition;
import io.fekav.req.extraction.domain.Constraint;
import io.fekav.req.extraction.domain.Subject;
import io.fekav.req.extraction.domain.TargetObject;
import io.fekav.req.shared.model.ElementId;

public record SyntaxExtractionOutput(
    RequirementElementsOutput requirementElements
) {

    static StructuredOutputContract<SyntaxExtractionOutput> contract() {
        return StructuredOutputContract.<SyntaxExtractionOutput>named("SyntaxExtractionOutput")
            .requiredText("requirementElements.SUBJECT", SyntaxExtractionOutput::subject)
            .requiredText("requirementElements.ACTION", SyntaxExtractionOutput::action)
            .requiredText("requirementElements.OBJECT", SyntaxExtractionOutput::object)
            .optionalTexts("requirementElements.CONSTRAINT", SyntaxExtractionOutput::constraints)
            .optionalTexts("requirementElements.CONDITION", SyntaxExtractionOutput::conditions)
            .build();
    }

    Action toAction() {
        return new Action(
            ElementId.create(),
            action(),
            new Subject(ElementId.create(), subject()),
            new TargetObject(ElementId.create(), object()),
            qualifierSet(conditions(), Condition::new),
            qualifierSet(constraints(), Constraint::new)
        );
    }

    private String subject() {
        return requirementElement(RequirementElementsOutput::SUBJECT);
    }

    private String action() {
        return requirementElement(RequirementElementsOutput::ACTION);
    }

    private String object() {
        return requirementElement(RequirementElementsOutput::OBJECT);
    }

    private List<String> constraints() {
        return requirementElement(RequirementElementsOutput::CONSTRAINT);
    }

    private List<String> conditions() {
        return requirementElement(RequirementElementsOutput::CONDITION);
    }

    private <V> V requirementElement(
        Function<RequirementElementsOutput, V> readRequirementElement
    ) {
        return requirementElements == null
            ? null
            : readRequirementElement.apply(requirementElements);
    }

    private static <Q> Set<Q> qualifierSet(List<String> phrases, Function<String, Q> qualifier) {
        if (phrases == null) {
            return Set.of();
        }

        return phrases.stream()
            .map(qualifier)
            .collect(Collectors.toUnmodifiableSet());
    }
}
