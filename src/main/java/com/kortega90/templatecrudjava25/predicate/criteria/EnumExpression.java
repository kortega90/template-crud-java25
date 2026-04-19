package com.kortega90.templatecrudjava25.predicate.criteria;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.EnumPath;
import com.querydsl.core.types.dsl.PathBuilder;

@SuppressWarnings({"rawtypes", "unchecked"})
public class EnumExpression implements Expression {

    @Override
    public BooleanExpression getExpression(PathBuilder<?> pathBuilder, Class<?> tipo, String key,
                                           String operation, String val) {
        EnumPath path = pathBuilder.getEnum(key, (Class<Enum>) tipo);

        return switch (operation) {
            case "!" -> path.ne(Enum.valueOf((Class<Enum>) tipo, val.toUpperCase())).or(path.isNull());
            case "::" -> path.isNull();
            case "!:" -> path.isNotNull();
            case ":" -> path.eq(Enum.valueOf((Class<Enum>) tipo, val.toUpperCase()));
            default -> null;
        };
    }
}
