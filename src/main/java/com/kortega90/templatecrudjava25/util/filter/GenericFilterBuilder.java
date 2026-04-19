package com.kortega90.templatecrudjava25.util.filter;

import com.kortega90.templatecrudjava25.dto.filter.FieldType;
import com.kortega90.templatecrudjava25.predicate.criteria.NumberExpression;
import com.kortega90.templatecrudjava25.predicate.criteria.StringExpression;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.PathBuilder;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class GenericFilterBuilder {

    private static final Set<String> ALLOWED_STRING_OPERATORS = Set.of("?:", ":?", "?!", "!?", "!:", "::", ":", "?", "!");
    private static final Set<String> ALLOWED_NUMBER_OPERATORS = Set.of(":", ">:", "<:", ">", "<", "::", "!:", "!", "?!", "!?");

    private GenericFilterBuilder() {
    }

    @SuppressWarnings("unchecked")
    public static <T> BooleanExpression buildExpression(Map<String, Object> filtersMap,
                                                        PathBuilder<T> root,
                                                        Map<String, FieldType> fieldTypes) {
        if (filtersMap == null || filtersMap.isEmpty()) {
            return null;
        }

        BooleanExpression where = null;
        NumberExpression numberExpression = new NumberExpression();
        StringExpression stringExpression = new StringExpression();

        for (Map.Entry<String, Object> entry : filtersMap.entrySet()) {
            String field = entry.getKey();
            Object value = entry.getValue();
            FieldType type = fieldTypes.get(field);

            if (type == null) {
                continue;
            }

            BooleanExpression expression = switch (type) {
                case NUMBER -> buildNumberExpression(root, numberExpression, field, value);
                case STRING -> buildStringExpression(root, stringExpression, field, value);
                case BOOLEAN -> buildBooleanExpression(root, field, value);
            };

            where = and(where, expression);
        }

        return where;
    }

    @SuppressWarnings("unchecked")
    private static <T> BooleanExpression buildNumberExpression(PathBuilder<T> root,
                                                               NumberExpression expression,
                                                               String field,
                                                               Object value) {
        if (value instanceof Map<?, ?> valueMap) {
            String operator = valueMap.get("operator") != null ? valueMap.get("operator").toString() : null;
            Object rawValue = valueMap.get("value");
            if (operator != null && rawValue != null && ALLOWED_NUMBER_OPERATORS.contains(operator)) {
                return expression.getExpression(root, Double.class, field, operator, rawValue.toString());
            }
            return null;
        }

        return value == null ? null : expression.getExpression(root, Double.class, field, ":", value.toString());
    }

    @SuppressWarnings("unchecked")
    private static <T> BooleanExpression buildStringExpression(PathBuilder<T> root,
                                                               StringExpression expression,
                                                               String field,
                                                               Object value) {
        if (value instanceof Collection<?> values) {
            List<String> normalizedValues = values.stream()
                    .map(Object::toString)
                    .map(String::trim)
                    .filter(item -> !item.isEmpty())
                    .map(String::toLowerCase)
                    .toList();
            return normalizedValues.isEmpty() ? null : root.getString(field).lower().in(normalizedValues);
        }

        if (value instanceof Map<?, ?> valueMap) {
            String operator = valueMap.get("operator") != null ? valueMap.get("operator").toString() : "?";
            Object rawValue = valueMap.get("value");
            if (rawValue == null || !ALLOWED_STRING_OPERATORS.contains(operator)) {
                return null;
            }
            return expression.getExpression(root, String.class, field, operator, rawValue.toString());
        }

        return value == null ? null : expression.getExpression(root, String.class, field, "?", value.toString());
    }

    private static <T> BooleanExpression buildBooleanExpression(PathBuilder<T> root, String field, Object value) {
        if (value instanceof Map<?, ?> valueMap) {
            Object rawValue = valueMap.get("value");
            return rawValue == null ? null : root.getBoolean(field).eq(Boolean.parseBoolean(rawValue.toString()));
        }
        return value == null ? null : root.getBoolean(field).eq(Boolean.parseBoolean(value.toString()));
    }

    private static BooleanExpression and(BooleanExpression first, BooleanExpression second) {
        if (second == null) {
            return first;
        }
        return first == null ? second : first.and(second);
    }
}
