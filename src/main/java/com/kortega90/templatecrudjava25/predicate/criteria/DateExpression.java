package com.kortega90.templatecrudjava25.predicate.criteria;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.DatePath;
import com.querydsl.core.types.dsl.PathBuilder;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

public class DateExpression implements Expression {

    private static final SimpleDateFormat FORMATTER = new SimpleDateFormat("yyyyMMdd HHmmss");

    static {
        FORMATTER.setTimeZone(TimeZone.getTimeZone("UTC"));
    }

    @Override
    public BooleanExpression getExpression(PathBuilder<?> pathBuilder, Class<?> tipo, String key,
                                           String operation, String val) {
        DatePath<Date> path = pathBuilder.getDate(key, Date.class);

        try {
            return switch (operation) {
                case "!" -> path.ne(parseDate(val, true));
                case "::" -> path.isNull();
                case "!:" -> path.isNotNull();
                case ":" -> equalOrBetween(path, val);
                case "<","<:" -> path.loe(parseDate(val, false));
                case ">",">:" -> path.goe(parseDate(val, true));
                default -> throw new IllegalArgumentException("Operacao nao suportada para datas: " + operation);
            };
        } catch (ParseException e) {
            throw new IllegalArgumentException("Erro ao converter data: " + val, e);
        }
    }

    private BooleanExpression equalOrBetween(DatePath<Date> path, String val) throws ParseException {
        if (!val.contains("_")) {
            return path.eq(parseDate(val, true));
        }

        String[] dates = val.split("_");
        if (dates.length != 2) {
            throw new IllegalArgumentException("Intervalo invalido: use valorInicial_valorFinal");
        }

        return path.between(parseDate(dates[0].trim(), true), parseDate(dates[1].trim(), false));
    }

    private Date parseDate(String value, boolean startOfDay) throws ParseException {
        String normalized = value.contains(" ") ? value : value + (startOfDay ? " 000000" : " 235959");
        if (!normalized.matches("\\d{8} \\d{6}")) {
            throw new ParseException("Formato deve ser yyyyMMdd[ HHmmss]", 0);
        }
        return FORMATTER.parse(normalized);
    }
}
