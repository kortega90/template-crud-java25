package com.kortega90.templatecrudjava25.predicate.criteria;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.NumberPath;
import com.querydsl.core.types.dsl.PathBuilder;

import java.math.BigDecimal;
import java.math.BigInteger;

@SuppressWarnings({"rawtypes", "unchecked"})
public class NumberExpression implements Expression {

    @Override
    public BooleanExpression getExpression(PathBuilder<?> pathBuilder, Class<?> tipo, String key,
                                           String operation, String val) {
        NumberPath path = pathBuilder.getNumber(key, (Class) tipo);
        Number value = parseNumber(tipo, val);

        return switch (operation) {
            case ":" -> "null".equalsIgnoreCase(val) ? path.isNull() : path.eq(value);
            case ">:" -> path.goe(value);
            case "<:" -> path.loe(value);
            case ">" -> path.gt(value);
            case "<" -> path.lt(value);
            case "::" -> path.isNull();
            case "!:" -> path.isNotNull();
            case "!" -> path.ne(value);
            case "?!","!?" -> path.ne(value).or(path.isNull());
            default -> null;
        };
    }

    private Number parseNumber(Class<?> type, String value) {
        if (Integer.class.equals(type) || int.class.equals(type)) {
            return Integer.valueOf(value);
        }
        if (Long.class.equals(type) || long.class.equals(type)) {
            return Long.valueOf(value);
        }
        if (Float.class.equals(type) || float.class.equals(type)) {
            return Float.valueOf(value);
        }
        if (BigInteger.class.equals(type)) {
            return new BigInteger(value);
        }
        if (BigDecimal.class.equals(type)) {
            return new BigDecimal(value);
        }
        return Double.valueOf(value.replace(',', '.'));
    }
}
