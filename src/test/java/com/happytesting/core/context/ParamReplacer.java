package com.happytesting.core.context;

import static java.util.stream.Collectors.toList;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.happytesting.core.HappyTestingTestException;
import io.cucumber.datatable.DataTable;
import io.cucumber.docstring.DocString;
import jakarta.annotation.Nullable;
import org.apache.commons.lang3.ClassUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * The type ParamReplacer contains the logic of replacing data from string with values from ScenarioContext instance by StorageKeys (if are present)
 */
@Component
public class ParamReplacer {

    @Autowired
    private ScenarioContext scenarioContext;

    private final static String bracketPattern = "\\[%s\\]";

    private final static String withoutBracketPattern = "\\[([^\\[\\]]*)]";

    /**
     * Replace all items in a string identifying matchers by "[","]" brackets.
     *
     * @param text the text that have to be processed
     *
     * @return the string result with values from ScenarioContext instance
     * <p>
     * Example: @param text "[STORAGE_KEY]" -> return "storedValueAsString" (saved value in ScenarioContext)
     */
    private String replaceAll(final String text) {
        if (StringUtils.isBlank(text)) {
            return text;
        }
        var result = text;

        Matcher matcher = Pattern.compile(withoutBracketPattern).matcher(result);
        List<String> found = new ArrayList<>();
        while (matcher.find()) {
            found.add(matcher.group(1));
        }

        for (int i = 0; i < found.size(); i++) {
            var keyName = found.get(i);
            var initialPattern = String.format(bracketPattern, keyName);
            DataStoreKeys mapKey = resolveMapKey(keyName);
            var data = Optional.ofNullable(mapKey)
                    .map(scenarioContext::get)
                    .orElse(initialPattern);

            if (String.class.isAssignableFrom(data.getClass()) || ClassUtils.isPrimitiveOrWrapper(data.getClass())) {
                result = result.replaceAll(initialPattern, String.valueOf(data));
            } else if (data instanceof List<?> listData) {
                // If the data is a List, we expect the key to be an index
                if (i + 1 < found.size() && StringUtils.isNumeric(found.get(i + 1))) {
                    int index = Integer.parseInt(found.get(i + 1));
                    if (index >= 0 && index < listData.size()) {
                        String pattern = String.format(bracketPattern.repeat(2), keyName, index);
                        result = result.replaceFirst(pattern, String.valueOf(listData.get(index)));
                        i++;
                    } else {
                        throw new HappyTestingTestException("Index out of bounds for List: " + index);
                    }
                } else {
                    throw new HappyTestingTestException("Expected numeric index after List key - " + keyName);
                }
            } else if (Map.class.isAssignableFrom(data.getClass())) {
                var key = found.get(i + 1);
                var value = (((Map<?, ?>) data).get(key));

                if (value != null) {
                    String pattern = String.format(bracketPattern.repeat(2), keyName, key);
                    result = result.replaceFirst(pattern, (String) value);
                    i++;
                }
            } else {
                throw new HappyTestingTestException("Not a String type found for key - " + mapKey);
            }
        }
        return result;
    }

    public String replaceData(final String data) {
        return StringUtils.isNotBlank(data) ? replaceAll(data) : StringUtils.EMPTY;
    }

    public DataTable overrideData(final DataTable dataTable) {
        List<List<String>> results = new ArrayList<>();
        for (List<String> row : dataTable.cells()) {
            List<String> newRow = row.stream().map(this::replaceData).collect(toList());
            results.add(newRow);
        }
        return DataTable.create(results, dataTable.getTableConverter());
    }

    public DocString overrideDocString(final DocString docString) {
        return DocString.create(replaceData(docString.getContent()), docString.getContentType());
    }

    @Nullable
    private DataStoreKeys resolveMapKey(String keyName) {
        if (EnumUtils.isValidEnum(StoreKey.class, keyName)) {
            return StoreKey.valueOf(keyName);
        } else if (EnumUtils.isValidEnum(RestStoreKey.class, keyName)) {
            return RestStoreKey.valueOf(keyName);
        }
        return null;
    }

}
