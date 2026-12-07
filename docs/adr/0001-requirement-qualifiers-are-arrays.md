# Requirement qualifiers are arrays, and one guard test owns the extraction contract

`CONDITION` and `CONSTRAINT` are lists of phrases from the JSON schema the
provider receives, through `RequirementElementsOutput`, into `Action`, because a
requirement can carry several of each and a single string forced the model to
merge unrelated phrases. The prompt prose and its few-shot examples live beside
the schema (`requirement-syntax.prompt.md`, `requirement-syntax.examples.json`),
and `SyntaxExtractionContractTest` binds every example into
`SyntaxExtractionOutput`, validates it, and checks the schema keys and JSON types
of the examples and of the prompt's own output block, so the schema, the prompt
and the DTO cannot drift apart.

## Considered Options

- **Keep one string per qualifier and rewrite the prompt to merge phrases.**
  Rejected: the prompt already asks for one entry per phrase, and merging loses
  qualifiers that resolution maps to separate graph nodes.
- **Generate the prompt's output block and examples from the schema at build
  time.** Rejected as more machinery than the drift warranted; the guard test
  catches the same disagreements in a few lines of test code.
