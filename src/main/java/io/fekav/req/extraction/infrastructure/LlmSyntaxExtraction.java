package io.fekav.req.extraction.infrastructure;

import java.util.Objects;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.fekav.platform.llm.LlmClientPort;
import io.fekav.platform.llm.Prompt;
import io.fekav.platform.llm.PromptFactory;
import io.fekav.platform.observability.Observability;
import io.fekav.platform.structuredoutput.InvalidStructuredOutputException;
import io.fekav.platform.structuredoutput.StructuredOutputValidator;
import io.fekav.req.extraction.application.SyntaxExtraction;
import io.fekav.req.extraction.domain.Action;
import io.fekav.req.shared.model.RawText;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

@ApplicationScoped
public class LlmSyntaxExtraction implements SyntaxExtraction {

  private static final Logger log = Logger.getLogger(LlmSyntaxExtraction.class);

  private final LlmClientPort llmClientPort;
  private final ObjectMapper objectMapper;
  private final StructuredOutputValidator structuredOutputValidator;
  private final ExtractionContract extractionContract;

  @ConfigProperty(name = "observability.log.llm-response", defaultValue = "true")
  boolean logLlmResponse;

  @Inject
  public LlmSyntaxExtraction(
      LlmClientPort llmClientPort,
      ObjectMapper objectMapper,
      StructuredOutputValidator structuredOutputValidator) {
    this.llmClientPort = Objects.requireNonNull(llmClientPort, "llmClientPort must not be null");
    this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper must not be null");
    this.structuredOutputValidator = Objects.requireNonNull(
        structuredOutputValidator,
        "structuredOutputValidator must not be null");
    this.extractionContract = new ExtractionContract(objectMapper);
  }

  @Override
  public Action extractSyntax(RawText rawRequirementText) {
    Objects.requireNonNull(rawRequirementText, "rawRequirementText must not be null");

    String llmResponse = llmClientPort.generate(
        buildPrompt(rawRequirementText),
        extractionContract.schema());
    JsonNode modelOutput = modelOutputFrom(llmResponse);

    if (logLlmResponse) {
      log.info(
          Observability.block(
              "llm.response.model_output",
              Observability.kv("service", "syntax-extraction"),
              Observability.section("model_output", modelOutput)));
    }

    SyntaxExtractionOutput syntaxExtractionOutput = readSyntaxExtractionOutput(modelOutput);

    structuredOutputValidator.validate(
        SyntaxExtractionOutput.contract(),
        syntaxExtractionOutput);

    return syntaxExtractionOutput.toAction();
  }

  private JsonNode modelOutputFrom(String llmResponse) {
    JsonNode responseWrapper = readJson(llmResponse, "llm response is not valid JSON");
    JsonNode response = responseWrapper.path("response");

    if (!response.isTextual() || response.asText().isBlank()) {
      throw new InvalidStructuredOutputException("llm response does not contain model output");
    }

    return readJson(response.asText(), "model output is not valid JSON");
  }

  private SyntaxExtractionOutput readSyntaxExtractionOutput(JsonNode modelOutput) {
    try {
      return objectMapper.treeToValue(modelOutput, SyntaxExtractionOutput.class);
    } catch (JsonProcessingException e) {
      throw new InvalidStructuredOutputException(
          "model output does not match SyntaxExtractionOutput",
          e);
    }
  }

  private JsonNode readJson(String json, String failureMessage) {
    if (json == null || json.isBlank()) {
      throw new InvalidStructuredOutputException(failureMessage);
    }

    try {
      return objectMapper.readTree(json);
    } catch (JsonProcessingException e) {
      throw new InvalidStructuredOutputException(failureMessage, e);
    }
  }

  private Prompt buildPrompt(RawText rawRequirementText) {
    PromptFactory.Builder prompt = PromptFactory
        .fromTemplate(extractionContract.prompt())
        .systemPrompt("""
            You are an information extraction engine.
            Return valid JSON only.
            Never explain your reasoning.
            Never invent missing information.
            Follow the extraction specification exactly.
            """)
        .variable("requirement", rawRequirementText.text());

    extractionContract.examples().forEach(example -> prompt.addFewShotExample(
        "Requirement:\n" + example.path("requirement").asText(),
        example.path("output").toPrettyString()
    ));

    return prompt.build();
  }
}
