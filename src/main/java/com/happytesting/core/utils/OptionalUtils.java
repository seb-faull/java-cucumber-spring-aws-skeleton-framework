package com.happytesting.core.utils;

import java.util.Optional;
import java.util.function.Function;

import lombok.experimental.UtilityClass;

@UtilityClass
public class OptionalUtils {

    public static <T, R> R mapOrNull(T value, Function<? super T, ? extends R> mapper) {
        return Optional.ofNullable(value).map(mapper).orElse(null);
    }
}
