package io.fekav.platform.structuredoutput;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

public record StructuredOutputContract<T>(
    String name,
    List<Field<T>> fields
) {

    public StructuredOutputContract {
        name = requireNonBlank(name, "name");
        fields = List.copyOf(Objects.requireNonNull(fields, "fields must not be null"));
    }

    public static <T> Builder<T> named(String name) {
        return new Builder<>(name);
    }

    public static final class Builder<T> {

        private final String name;
        private final List<Field<T>> fields = new ArrayList<>();

        private Builder(String name) {
            this.name = requireNonBlank(name, "name");
        }

        public Builder<T> requiredText(String path, Function<T, String> read) {
            fields.add(new Field<>(path, asValues(read), true));
            return this;
        }

        public Builder<T> optionalText(String path, Function<T, String> read) {
            fields.add(new Field<>(path, asValues(read), false));
            return this;
        }

        public Builder<T> optionalTexts(String path, Function<T, List<String>> read) {
            fields.add(new Field<>(path, read, false));
            return this;
        }

        public StructuredOutputContract<T> build() {
            return new StructuredOutputContract<>(name, fields);
        }

        private Function<T, List<String>> asValues(Function<T, String> read) {
            return output -> {
                String value = read.apply(output);
                return value == null ? List.of() : List.of(value);
            };
        }
    }

    public record Field<T>(
        String path,
        Function<T, List<String>> read,
        boolean required
    ) {

        public Field {
            path = requireNonBlank(path, "path");
            read = Objects.requireNonNull(read, "read must not be null");
        }

        boolean isMissingFrom(T output) {
            return required && valuesFrom(output).stream().allMatch(StructuredOutputContract::isBlank);
        }

        boolean hasBlankValues(T output) {
            return valuesFrom(output).stream().anyMatch(StructuredOutputContract::isBlank);
        }

        private List<String> valuesFrom(T output) {
            List<String> values = read.apply(output);
            return values == null ? List.of() : values;
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static String requireNonBlank(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");

        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }

        return value;
    }
}
