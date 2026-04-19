package com.kortega90.templatecrudjava25.config.swagger;

import io.swagger.v3.oas.models.Operation;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.List;

@Component
public class SearchPredicateParameterCustomizer implements OperationCustomizer {

    @Override
    public Operation customize(Operation operation, HandlerMethod handlerMethod) {
        Class<?> entityClass = extractGenericEntityClass(handlerMethod.getBeanType());

        if (entityClass != null && operation.getParameters() != null) {
            String description = generateDescription(entityClass);
            operation.getParameters().stream()
                    .filter(parameter -> "search".equals(parameter.getName()))
                    .findFirst()
                    .ifPresent(parameter -> parameter.setDescription(description));
        }

        return operation;
    }

    private Class<?> extractGenericEntityClass(Class<?> controllerClass) {
        Type genericSuperclass = controllerClass.getGenericSuperclass();
        if (genericSuperclass instanceof ParameterizedType parameterizedType) {
            Type[] typeArgs = parameterizedType.getActualTypeArguments();
            if (typeArgs.length > 0 && typeArgs[0] instanceof Class<?> entityClass) {
                return entityClass;
            }
        }
        return null;
    }

    private String generateDescription(Class<?> entityClass) {
        List<String> fields = Arrays.stream(entityClass.getDeclaredFields())
                .filter(field -> !Modifier.isStatic(field.getModifiers()))
                .map(Field::getName)
                .toList();

        return """
                Filtros disponiveis para %s.

                Sintaxe: START campo:valor AND outroCampo>10
                Operadores: :, !, ::, !:, ?, ?:, :?, >, >:, <, <:
                Campos: %s

                Exemplos:
                START id:1
                START deletado:false
                START dataCadastro:20250101_20250331
                """.formatted(entityClass.getSimpleName(), String.join(", ", fields));
    }
}
