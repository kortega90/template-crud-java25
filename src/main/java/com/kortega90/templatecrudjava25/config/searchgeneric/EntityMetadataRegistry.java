package com.kortega90.templatecrudjava25.config.searchgeneric;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.metamodel.EntityType;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Component
public class EntityMetadataRegistry {

    private final Map<Class<?>, Map<String, EntityFieldInfo>> searchableFields = new HashMap<>();

    @PersistenceContext
    private EntityManager entityManager;

    @PostConstruct
    public void init() {
        for (EntityType<?> entityType : entityManager.getMetamodel().getEntities()) {
            Class<?> javaType = entityType.getJavaType();
            searchableFields.put(javaType, getAllFieldsWithTypes(javaType));
        }
    }

    private Map<String, EntityFieldInfo> getAllFieldsWithTypes(Class<?> type) {
        Map<String, EntityFieldInfo> fields = new HashMap<>();

        while (type != null && type != Object.class) {
            Set<String> ignoredProperties = getIgnoredProperties(type);

            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }

                String fieldName = field.getName();
                if (ignoredProperties.contains(fieldName) || field.isAnnotationPresent(JsonIgnore.class)) {
                    continue;
                }

                Set<String> fieldIgnoredProperties = new HashSet<>();
                JsonIgnoreProperties fieldAnnotation = field.getAnnotation(JsonIgnoreProperties.class);
                if (fieldAnnotation != null) {
                    fieldIgnoredProperties.addAll(Arrays.asList(fieldAnnotation.value()));
                }

                Class<?> genericType = extractGenericType(field);
                if (genericType != null) {
                    fieldIgnoredProperties.addAll(getIgnoredProperties(genericType));
                }

                String inverseFieldName = null;
                if (field.isAnnotationPresent(OneToMany.class)) {
                    inverseFieldName = field.getAnnotation(OneToMany.class).mappedBy();
                } else if (field.isAnnotationPresent(ManyToMany.class)) {
                    inverseFieldName = field.getAnnotation(ManyToMany.class).mappedBy();
                }

                fields.putIfAbsent(fieldName, new EntityFieldInfo(
                        field.getType(),
                        genericType,
                        fieldIgnoredProperties,
                        inverseFieldName
                ));
            }
            type = type.getSuperclass();
        }

        return fields;
    }

    private Set<String> getIgnoredProperties(Class<?> clazz) {
        JsonIgnoreProperties annotation = clazz.getAnnotation(JsonIgnoreProperties.class);
        if (annotation == null) {
            return Collections.emptySet();
        }
        return new HashSet<>(Arrays.asList(annotation.value()));
    }

    private Class<?> extractGenericType(Field field) {
        try {
            Type genericType = field.getGenericType();
            if (genericType instanceof ParameterizedType parameterizedType) {
                Type actualType = parameterizedType.getActualTypeArguments()[0];
                if (actualType instanceof ParameterizedType nestedParameterizedType) {
                    return (Class<?>) nestedParameterizedType.getRawType();
                }
                return (Class<?>) actualType;
            }
        } catch (RuntimeException ignored) {
        }
        return null;
    }

    public Map<String, EntityFieldInfo> getFieldsForEntity(Class<?> entity) {
        return searchableFields.getOrDefault(entity, Collections.emptyMap());
    }

    public Map<Class<?>, Map<String, EntityFieldInfo>> getSearchableEntities() {
        return Collections.unmodifiableMap(searchableFields);
    }

    public Class<?> findEntityBySimpleName(String name) {
        return searchableFields.keySet().stream()
                .filter(entity -> entity.getSimpleName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public Optional<EntityFieldInfo> getFieldInfo(Class<?> entityClass, String fieldName) {
        return Optional.ofNullable(searchableFields.get(entityClass))
                .map(fields -> fields.get(fieldName));
    }
}
