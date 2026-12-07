package io.fekav.req.extraction.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.LinkedHashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.fekav.platform.structuredoutput.StructuredOutputValidator;

/**
 * Keeps the machine-readable spellings of the extraction contract in
 * agreement: the JSON schema sent to the provider, the prompt's output block,
 * the prompt's few-shot examples, and the DTO that binds the model output.
 */
class SyntaxExtractionContractTest {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final StructuredOutputValidator validator = new StructuredOutputValidator();
    private final ExtractionContract contract = new ExtractionContract(objectMapper);

    @Test
    void everyPromptExampleBindsAndValidates() throws JsonProcessingException {
        for (JsonNode example : contract.examples()) {
            SyntaxExtractionOutput output =
                objectMapper.treeToValue(example.path("output"), SyntaxExtractionOutput.class);

            validator.validate(SyntaxExtractionOutput.contract(), output);
        }
    }

    @Test
    void everyPromptExampleMatchesTheSchemaKeysAndTypes() {
        for (JsonNode example : contract.examples()) {
            assertOutputMatchesSchema(
                example.path("output"),
                "example: " + example.path("requirement").asText()
            );
        }
    }

    @Test
    void promptOutputBlockMatchesTheSchemaKeysAndTypes() throws JsonProcessingException {
        assertOutputMatchesSchema(promptOutputBlock(), "prompt output block");
    }

    @Test
    void promptTemplateCarriesTheRequirementPlaceholder() {
        assertThat(contract.prompt()).contains("{{requirement}}");
    }

    private void assertOutputMatchesSchema(JsonNode output, String label) {
        JsonNode elements = output.path("requirementElements");
        JsonNode properties = contract.schema()
            .path("properties")
            .path("requirementElements")
            .path("properties");

        assertThat(fieldNames(elements))
            .as("%s keys must match the schema keys", label)
            .isEqualTo(fieldNames(properties));

        for (String field : fieldNames(elements)) {
            assertValueMatchesSchemaType(
                field,
                properties.path(field).path("type").asText(),
                elements.path(field),
                label
            );
        }
    }

    private void assertValueMatchesSchemaType(
        String field,
        String schemaType,
        JsonNode value,
        String label
    ) {
        switch (schemaType) {
            case "string" -> assertThat(value.isTextual())
                .as("%s: %s must be a string, was %s", label, field, value)
                .isTrue();
            case "array" -> {
                assertThat(value.isArray())
                    .as("%s: %s must be an array, was %s", label, field, value)
                    .isTrue();
                value.forEach(item -> assertThat(item.isTextual())
                    .as("%s: %s entries must be strings, was %s", label, field, item)
                    .isTrue());
            }
            default -> throw new AssertionError(
                "%s: schema type %s of %s is not covered by this test".formatted(label, schemaType, field));
        }
    }

    private JsonNode promptOutputBlock() throws JsonProcessingException {
        String prompt = contract.prompt();
        int returnStart = prompt.indexOf("Always return:");
        int emitStart = prompt.indexOf("Always emit every key.");

        assertThat(returnStart).isGreaterThanOrEqualTo(0);
        assertThat(emitStart).isGreaterThan(returnStart);

        String section = prompt.substring(returnStart, emitStart);
        int open = section.indexOf('{');
        int close = section.lastIndexOf('}');

        assertThat(open).isGreaterThanOrEqualTo(0);
        assertThat(close).isGreaterThan(open);

        return objectMapper.readTree(section.substring(open, close + 1));
    }

    private Set<String> fieldNames(JsonNode node) {
        Set<String> names = new LinkedHashSet<>();
        node.fieldNames().forEachRemaining(names::add);
        return names;
    }
}
