package com.kortega90.templatecrudjava25.predicate.criteria;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.BooleanPath;
import com.querydsl.core.types.dsl.PathBuilder;

public class BooleanTypeExpression implements Expression {

    @Override
    public BooleanExpression getExpression(PathBuilder<?> pathBuilder, Class<?> tipo, String key,
                                           String operation, String val) {
        BooleanPath path = pathBuilder.getBoolean(key);
        Boolean value = Boolean.valueOf(val);

        return switch (operation) {
            case ":" -> path.eq(value);
            case "!" -> path.ne(value);
            case "::" -> path.isNull();
            case "!:" -> path.isNotNull();
            default -> null;
        };
    }
}
