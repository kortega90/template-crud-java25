package com.kortega90.templatecrudjava25.config.searchgeneric;

import java.util.Collections;
import java.util.Set;

public record EntityFieldInfo(
        Class<?> rawType,
        Class<?> genericType,
        Set<String> ignoredProperties,
        String inverseFieldName
) {
    public EntityFieldInfo(Class<?> rawType, Class<?> genericType, String inverseFieldName) {
        this(rawType, genericType, Collections.emptySet(), inverseFieldName);
    }
}
