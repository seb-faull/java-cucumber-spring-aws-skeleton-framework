package com.happytesting.rest.helpers;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import lombok.SneakyThrows;
import org.jetbrains.annotations.NotNull;

public class SortingHelper {

    public static <T> Comparator<T> buildComparatorFromPattern(String pattern) {
        List<String> parts = splitPatternToList(pattern);
        if (parts == null) throw new IllegalArgumentException("Invalid pattern: " + pattern);

        Comparator<T> comparator = null;

        for (String part : parts) {
            String[] fieldOrder = part.trim().split(",");

            if (fieldOrder.length != 2) {throw new IllegalArgumentException("Invalid field order: " + Arrays.toString(fieldOrder));}

            Comparator<T> fieldComparator = getComparator(fieldOrder);

            comparator = comparator == null ? fieldComparator : comparator.thenComparing(fieldComparator);
        }

        return comparator;
    }

    private static <T> @NotNull Comparator<T> getComparator(String[] fieldOrder) {
        String fieldName = fieldOrder[0].trim();
        boolean desc = fieldOrder[1].trim().equalsIgnoreCase("desc");

        Comparator<T> fieldComparator = Comparator.<T, Comparable<Object>>comparing(obj -> {
            try {
                Object value = getNestedFieldValue(obj, fieldName);
                @SuppressWarnings("unchecked")
                Comparable<Object> comparable = (Comparable<Object>) value;
                return comparable;
            } catch (Exception e) {
                throw new RuntimeException("Error accessing field: " + fieldName, e);
            }
        }, Comparator.nullsFirst(Comparator.naturalOrder()));

        return desc ? fieldComparator.reversed() : fieldComparator;
    }


    public static List<String> splitPatternToList(String pattern) {
        return Optional.ofNullable(pattern)
                .map(s -> s.split("->"))
                .map(arr -> Arrays.stream(arr)
                        .map(String::trim)
                        .collect(Collectors.toList()))
                .orElse(null);
    }

    public static String toCamelCase(String input) {
        if (input == null || input.isBlank()) return "";

        String[] words = input.trim().toLowerCase().split("\\s+");

        return IntStream.range(0, words.length)
                .mapToObj(i -> i == 0
                        ? words[i]
                        : Character.toUpperCase(words[i].charAt(0)) + words[i].substring(1))
                .collect(Collectors.joining());
    }

    @SneakyThrows(Exception.class)
    private static Object getNestedFieldValue(Object obj, String fieldPath) {
        String[] fieldNames = fieldPath.split("\\.");
        Object currentObject = obj;

        for (String name : fieldNames) {
            if (currentObject == null) return null;

            String camelCaseName = toCamelCase(name);
            Field field = currentObject.getClass().getDeclaredField(camelCaseName);
            field.setAccessible(true);
            currentObject = field.get(currentObject);
        }

        return currentObject;
    }
}
