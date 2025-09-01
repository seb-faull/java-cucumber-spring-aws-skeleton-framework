package com.happytesting.rest.helpers;

import java.util.Arrays;
import java.util.function.BiPredicate;

import lombok.Getter;

public enum MatchingStrategy {
    EQUALS(String::equalsIgnoreCase),
    CONTAINS(String::contains),
    STARTS_WITH(String::startsWith);

    @Getter
    private final BiPredicate<String, String> predicate;

    MatchingStrategy(BiPredicate<String, String> predicate) {
        this.predicate = predicate;
    }

    public static MatchingStrategy from(String name) {
        return Arrays.stream(values())
                .filter(strategy -> strategy.name().equalsIgnoreCase(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown matching strategy: " + name));
    }
}
