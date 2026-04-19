package com.kortega90.templatecrudjava25.predicate.criteria;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.PathBuilder;
import com.querydsl.core.types.dsl.StringPath;

public class StringExpression implements Expression {

    @Override
    public BooleanExpression getExpression(PathBuilder<?> pathBuilder, Class<?> tipo, String key,
                                           String operation, String val) {
        StringPath path = pathBuilder.getString(key);

        return switch (operation) {
            case "?:" -> path.likeIgnoreCase(val.concat("%"));
            case ":?" -> path.likeIgnoreCase("%".concat(val));
            case "!?","?!" -> path.likeIgnoreCase("%".concat(val).concat("%")).not().or(path.isNull());
            case "!" -> path.notEqualsIgnoreCase(val).or(path.isNull());
            case "::" -> path.isNull();
            case "!:" -> path.isNotNull();
            case ":" -> path.equalsIgnoreCase(val);
            case "?" -> path.likeIgnoreCase("%".concat(val).concat("%"));
            default -> null;
        };
    }
}
