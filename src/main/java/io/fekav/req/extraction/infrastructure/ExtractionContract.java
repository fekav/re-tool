package io.fekav.req.extraction.infrastructure;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.fekav.platform.structuredoutput.InvalidStructuredOutputException;

/**
 * The extraction contract: the JSON schema sent to the provider, the prompt
 * template, and the few-shot examples. All three live beside each other under
 * {@code contracts/ai/v1} so that a change to one is visible next to the
 * others, and {@link SyntaxExtractionContractTest} checks them together.
 */
final class ExtractionContract {

    private static final String BASE = "/contracts/ai/v1/requirement-syntax";
    private static final String SCHEMA = BASE + ".schema.json";
    private static final String PROMPT = BASE + ".prompt.md";
    private static final String EXAMPLES = BASE + ".examples.json";

    private final JsonNode schema;
    private final String prompt;
    private final JsonNode examples;

    ExtractionContract(ObjectMapper objectMapper) {
        this.schema = readJson(objectMapper, SCHEMA);
        this.prompt = readText(PROMPT);
        this.examples = readJson(objectMapper, EXAMPLES);
        requireWellFormedExamples();
    }

    JsonNode schema() {
        return schema.deepCopy();
    }

    String prompt() {
        return prompt;
    }

    JsonNode examples() {
        return examples;
    }

    private void requireWellFormedExamples() {
        if (!examples.isArray() || examples.isEmpty()) {
            throw new InvalidStructuredOutputException(
                "requirement syntax examples must be a non-empty array: " + EXAMPLES);
        }

        for (JsonNode example : examples) {
            if (!example.path("requirement").isTextual() || example.path("requirement").asText().isBlank()) {
                throw new InvalidStructuredOutputException(
                    "requirement syntax example is missing its requirement text: " + EXAMPLES);
            }

            if (!example.path("output").isObject()) {
                throw new InvalidStructuredOutputException(
                    "requirement syntax example is missing its model output: " + EXAMPLES);
            }
        }
    }

    private static JsonNode readJson(ObjectMapper objectMapper, String path) {
        try {
            return objectMapper.readTree(readText(path));
        } catch (JsonProcessingException e) {
            throw new InvalidStructuredOutputException("requirement syntax contract is not valid JSON: " + path, e);
        }
    }

    private static String readText(String path) {
        try (InputStream input = ExtractionContract.class.getResourceAsStream(path)) {
            if (input == null) {
                throw new InvalidStructuredOutputException("requirement syntax contract is missing: " + path);
            }

            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new InvalidStructuredOutputException("requirement syntax contract cannot be read: " + path, e);
        }
    }
}
