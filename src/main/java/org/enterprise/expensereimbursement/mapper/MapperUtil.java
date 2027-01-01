package org.enterprise.expensereimbursement.mapper;

import jakarta.validation.constraints.NotNull;

import java.util.Collections;
import java.util.List;
import java.util.function.Function;

/**
 * A package private class used as utility for mapper classes
 * */
final class MapperUtil {

    /* object creation of utility mapper class is not allowed */
    private MapperUtil(){}

    /**
     * This is a helper method that maps an {@code List<Entity>} to "Response DTO" {@code List<T>}
     *
     * @param <S> entity to be converted
     * @param <T> return type
     * @return {@code   List<T>} A list of type "T" is returned after mapping
     * */
    public static <S, T> List<T> mapList(@NotNull List<S> source, Function<S, T> mapper){
        if (source.isEmpty())
            return Collections.emptyList();
        return source.stream().map(mapper).toList();
    }
}
