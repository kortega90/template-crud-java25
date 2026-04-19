package com.kortega90.templatecrudjava25.predicate.criteria;

import com.kortega90.templatecrudjava25.config.searchgeneric.EntityFieldInfo;
import com.kortega90.templatecrudjava25.config.searchgeneric.EntityMetadataRegistry;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.PathBuilder;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SearchPredicate<T> {

    private static final Pattern CRITERIA_PATTERN = Pattern.compile(
            "(\\sAND\\s|\\sOR\\s|START\\s|,)(\\w+?)(!|::|!:|:|<|>|<:|>:|\\?:|:\\?|\\?|\\?!|!\\?)((?:[\\w.\\-/@$]+)|(?:[^\\s]+))"
    );

    private static final Map<Class<?>, Expression> EXPRESSIONS = Map.ofEntries(
            Map.entry(Integer.class, new NumberExpression()),
            Map.entry(int.class, new NumberExpression()),
            Map.entry(Long.class, new NumberExpression()),
            Map.entry(long.class, new NumberExpression()),
            Map.entry(Double.class, new NumberExpression()),
            Map.entry(double.class, new NumberExpression()),
            Map.entry(Float.class, new NumberExpression()),
            Map.entry(float.class, new NumberExpression()),
            Map.entry(String.class, new StringExpression()),
            Map.entry(Date.class, new DateExpression()),
            Map.entry(Boolean.class, new BooleanTypeExpression()),
            Map.entry(boolean.class, new BooleanTypeExpression())
    );

    private final Class<T> entityClass;
    private final String search;
    private final EntityMetadataRegistry metadataRegistry;

    public SearchPredicate(Class<T> entityClass, String search, EntityMetadataRegistry metadataRegistry) {
        this.entityClass = entityClass;
        this.search = search;
        this.metadataRegistry = metadataRegistry;
    }

    public Map<String, Object> getExpression() {
        PathBuilder<T> rootPath = new PathBuilder<>(entityClass, uncapitalize(entityClass.getSimpleName()));
        BooleanExpression expression = null;
        PathBuilder<?> lastPath = rootPath;

        Matcher matcher = CRITERIA_PATTERN.matcher(search);
        while (matcher.find()) {
            String logicalOperator = matcher.group(1).trim();
            String key = matcher.group(2);
            String operator = matcher.group(3);
            String value = sanitizeValue(matcher.group(4));

            PredicateTarget target = resolveTarget(rootPath, key);
            lastPath = target.pathBuilder();
            BooleanExpression nextExpression = buildExpression(target, operator, value);
            expression = combine(expression, nextExpression, logicalOperator);
        }

        Map<String, Object> content = new HashMap<>();
        content.put("BooleanExpression", expression);
        content.put("PathBuilderRoot", rootPath);
        content.put("PathBuilder", lastPath);
        return content;
    }

    private BooleanExpression buildExpression(PredicateTarget target, String operator, String value) {
        Class<?> type = target.type();
        Expression expression = type.isEnum() ? new EnumExpression() : EXPRESSIONS.get(type);
        if (expression == null && Number.class.isAssignableFrom(type)) {
            expression = new NumberExpression();
        }
        if (expression == null) {
            throw new IllegalArgumentException("Tipo nao suportado para filtro: " + type.getSimpleName());
        }
        return expression.getExpression(target.pathBuilder(), type, target.fieldName(), operator, value);
    }

    private PredicateTarget resolveTarget(PathBuilder<T> rootPath, String key) {
        String[] parts = key.split("_");
        PathBuilder<?> currentPath = rootPath;
        Class<?> currentType = entityClass;

        for (int index = 0; index < parts.length - 1; index++) {
            String part = parts[index];
            Class<?> nextType = getTypeField(currentType, part);
            currentPath = currentPath.get(part, nextType);
            currentType = nextType;
        }

        String fieldName = parts[parts.length - 1];
        Class<?> fieldType = getTypeField(currentType, fieldName);
        return new PredicateTarget(currentPath, fieldName, fieldType);
    }

    private Class<?> getTypeField(Class<?> type, String fieldName) {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            EntityFieldInfo fieldInfo = metadataRegistry.getFieldsForEntity(current).get(fieldName);
            if (fieldInfo != null) {
                return fieldInfo.genericType() != null ? fieldInfo.genericType() : fieldInfo.rawType();
            }

            for (Field field : current.getDeclaredFields()) {
                if (field.getName().equalsIgnoreCase(fieldName)) {
                    return field.getType();
                }
            }
            current = current.getSuperclass();
        }

        throw new IllegalArgumentException("Campo '" + fieldName + "' nao encontrado em " + type.getSimpleName());
    }

    private BooleanExpression combine(BooleanExpression current, BooleanExpression next, String logicalOperator) {
        if (next == null) {
            return current;
        }
        if (current == null || "START".equals(logicalOperator)) {
            return next;
        }
        if ("OR".equals(logicalOperator)) {
            return current.or(next);
        }
        return current.and(next);
    }

    private String sanitizeValue(String value) {
        return value.replace('$', ' ').trim();
    }

    private String uncapitalize(String value) {
        return Character.toLowerCase(value.charAt(0)) + value.substring(1);
    }

    private record PredicateTarget(PathBuilder<?> pathBuilder, String fieldName, Class<?> type) {
    }
}
