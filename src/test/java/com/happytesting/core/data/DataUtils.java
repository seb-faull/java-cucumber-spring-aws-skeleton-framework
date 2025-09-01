package com.happytesting.core.data;

import static java.util.Optional.ofNullable;
import static org.apache.commons.lang3.StringUtils.isNotBlank;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.happytesting.core.HappyTestingTestException;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.convert.ConversionService;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.SpelParserConfiguration;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.ReflectivePropertyAccessor;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.expression.spel.support.StandardTypeConverter;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.annotations.NotNull;

/**
 * Utility class for manipulating and transforming data using Spring Expression Language (SpEL).
 * <p>
 * This class provides methods to dynamically populate object fields, modify list contents,
 * and retrieve values from both public and private fields using SpEL expressions.
 * </p>
 *
 * <h2>Example:</h2>
 * <p>
 * The following example demonstrates how to use {@code DataUtils}:
 * </p>
 * <pre>{@code
 * // Example object to manipulate
 * class Example {
 *     private UUID id;
 *     private String name;
 *     private List<String> tags;
 *     private String description;
 *     private LocalDate createdDate;
 * }
 *
 *     // Given an instance of the target object
 *     var example = new Example();
 *
 *     // Define field-value mappings for manipulation
 *     var fieldsAndValues = Map.of(
 *         "id", "T(java.util.UUID).randomUUID()", // Populating a random UUID field
 *         "name", "TestName",                     // Populating a string field
 *         "tags", "[]",                           // Setting an empty list
 *         "tags[0]", "Tag1",                      // Adding to a list
 *         "tags[1]", "REMOVED_FROM_LIST",         // Removing second item from the list
 *         "description", "\"  Confidential\""     // Populating a field with a prefix string value
 *         "createdDate", "today-1day"             // Populating and converting a LocalDate field with yesterday's date
 *     );
 *
 *     // Apply population logic
 *     dataUtils.populateObject(example, fieldsAndValues);
 *
 *     // Access private field value
 *     dataUtils.getValue(example, "createdDate");
 * }
 * }</pre>
 */
@Slf4j
@Component
public class DataUtils {

    private static final String EMPTY_LIST = "[]";
    private static final String QUOTED_STRING_PATTERN = "(^(\")(.*?)(\"))";
    private static final String REMOVED_FROM_LIST = "REMOVED_FROM_LIST";

    private final ExpressionParser parser;
    private final StandardEvaluationContext context;

    @Autowired
    public DataUtils(ConversionService genericConversionService) {
        this.parser = getExpressionParser();
        this.context = getStandardEvaluationContext(genericConversionService);
    }

    public <T> T populateObject(@NonNull T obj, @NonNull Map<String, String> fieldsAndValues) {
        fieldsAndValues.forEach((fieldPath, value) -> {
            if (isNotBlank(fieldPath)) {   // usageData.qaResults[0].name
                if (isRemoveFromList(value)) {
                    removeItemFromList(obj, fieldPath); // remove item from list
                } else if (isTypeExpression(value)) { //T(java.util.UUID).randomUUID()
                    Object actualValue = getValue(value);
                    setFieldValue(obj, fieldPath, actualValue);
                } else if (isEmptyList(value)) { // []
                    setFieldValue(obj, fieldPath, new ArrayList<>());
                } else {
                    if (isQuotedString(value)) { // "    with_empty_prefix"
                        value = StringUtils.unwrap(value, "\"");
                    } else if ("null".equalsIgnoreCase(value)) {
                        value = null;
                    }
                    setFieldValue(obj, fieldPath, value);
                }
            } else {
                log.trace("Field path is empty, skip set the value");
            }
        });
        return obj;
    }

    public String getValue(Object object, String path) {
        Expression exp = parser.parseExpression(path);
        return exp.getValue(context, object, String.class);
    }

    public Object getValue(String expression) {
        Expression exp = parser.parseExpression(expression);
        return exp.getValue(Object.class);
    }

    private boolean isRemoveFromList(String value) {
        return ofNullable(value).map(REMOVED_FROM_LIST::equals).orElse(false);
    }

    private boolean isTypeExpression(String value) {
        return ofNullable(value).map(v -> v.startsWith("T(")).orElse(false);
    }

    private boolean isEmptyList(String value) {
        return ofNullable(value).map(v -> v.equals(EMPTY_LIST)).orElse(false);
    }

    private boolean isQuotedString(String value) {
        return ofNullable(value).map(v -> v.matches(QUOTED_STRING_PATTERN)).orElse(false);
    }

    private <T> void removeItemFromList(T obj, String fieldPath) {
        if (fieldPath.matches(".*\\[\\d\\]$")) {
            Matcher matcher = Pattern.compile("(.*)\\[(\\d)]$").matcher(fieldPath);
            if (matcher.find()) {
                String listFiledPath = matcher.group(1);
                Integer index = Integer.parseInt(matcher.group(2));
                Expression exp = parser.parseExpression(listFiledPath);
                List<?> list = exp.getValue(context, obj, List.class);
                if (list != null) {
                    var newList = new ArrayList<>(list);
                    newList.remove(index);
                    exp.setValue(context, obj, newList);
                }
            }
        }
    }

    private <T> void setFieldValue(T obj, String fieldPath, Object value) {
        try {
            var exp = parser.parseExpression(fieldPath);
            exp.setValue(context, obj, value);
        } catch (Exception e) {
            throw new HappyTestingTestException("Failed to set value for fieldPath '%s': %s".formatted(fieldPath, e.getMessage()));
        }
    }

    private static StandardEvaluationContext getStandardEvaluationContext(ConversionService conversionService) {
        StandardEvaluationContext context = new StandardEvaluationContext();
        var standardTypeConverter = new StandardTypeConverter(conversionService);
        context.setTypeConverter(standardTypeConverter);
        context.getPropertyAccessors().add(new PrivateFieldsWritableReflectivePropertyAccessor());
        return context;
    }

    private static ExpressionParser getExpressionParser() {
        SpelParserConfiguration configuration = new SpelParserConfiguration(true, true);
        return new SpelExpressionParser(configuration);
    }

    private static class PrivateFieldsWritableReflectivePropertyAccessor extends ReflectivePropertyAccessor {

        @Override
        @Nullable
        protected Field findField(@NotNull String name, @NotNull Class<?> clazz, boolean mustBeStatic) {
            Field publicField = super.findField(name, clazz, mustBeStatic);
            if (publicField == null) {
                Field[] fields = clazz.getDeclaredFields();
                for (Field field : fields) {
                    if (field.getName().equals(name) && (!mustBeStatic || Modifier.isStatic(field.getModifiers()))) {
                        return field;
                    }
                }
            }
            return publicField;
        }
    }
}
