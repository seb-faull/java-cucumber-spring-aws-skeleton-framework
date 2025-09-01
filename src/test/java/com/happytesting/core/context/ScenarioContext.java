package com.happytesting.core.context;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import com.happytesting.core.context.contract.DataStoreKeys;
import com.happytesting.core.context.contract.KeyDataStore;
import io.cucumber.spring.ScenarioScope;
import lombok.NonNull;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

@Component
@ScenarioScope
@SuppressWarnings("unchecked")
public class ScenarioContext implements KeyDataStore, ClassDataStore {

    private final Map<DataStoreKeys, Object> data = new HashMap<>() {{
        put(MAP_OF_LISTS_BY_CLASS, new HashMap<Class<?>, List<?>>());
    }};

    @Override
    public <T> void save(DataStoreKeys key, T value) {
        data.put(key, value);
    }

    @Override
    public Object get(DataStoreKeys key) {
        return data.get(key);
    }

    @Override
    public <T> T getAs(DataStoreKeys key, Class<T> clazz) {
        return clazz.cast(data.get(key));
    }

    @Override
    public <T> T getOrElse(DataStoreKeys key, Class<T> clazz, @NotNull Supplier<T> defaultValue) {
        Object storedValue = this.get(key);
        return storedValue == null ? defaultValue.get() : clazz.cast(storedValue);
    }

    public String getAsString(DataStoreKeys key) {
        return getAs(key, String.class);
    }

    @Override
    public <T> List<T> getAsListOf(DataStoreKeys key, Class<T> clazz) {
        Object value = get(key);
        if (value == null) {
            return null;
        } else if (List.class.isAssignableFrom(value.getClass())) {
            return ((List<?>) value).stream()
                    .map(clazz::cast)
                    .collect(Collectors.toList());
        }
        return new ArrayList<>() {{
            add(clazz.cast(value));
        }};
    }

    public <T> void saveAsListOf(DataStoreKeys key, Class<T> clazz, @NotNull List<T> list) {
        if (data.containsKey(key)) {
            List<T> existingList = getAsListOf(key, clazz);
            if (existingList != null) {
                existingList.addAll(list);
                save(key, existingList);
                return;
            }
        }
        save(key, new ArrayList<>(list));
    }

    @Override
    public void remove(DataStoreKeys key) {
        data.remove(key);
    }

    @Override
    public void clear() {
        data.clear();
    }

    @Override
    public <T> void save(Class<T> clazz, T object) {
        final Map<Class<?>, List<?>> classStorage = getAs(MAP_OF_LISTS_BY_CLASS, Map.class);
        List<?> listWrapper = classStorage.get(clazz);
        if (!object.getClass().isAssignableFrom(clazz)) {
            throw new TestException("Could not add object to Scenario Context. Types are not equals");
        }
        if (listWrapper == null) {
            classStorage.put(clazz, new ArrayList<T>() {{
                add(object);
            }});
        } else {
            ((List<T>) listWrapper).add(object);

        }
    }

    @Override
    public <T> void saveAll(Class<T> clazz, List<T> objects) {
        objects.forEach(object -> save(clazz, object));
    }

    @Override
    public <T> T getLast(Class<T> clazz) {
        return findLast(clazz)
                .orElseThrow(() -> new TestException(
                        "Could not extract objects from Scenario Context. No data found of type " + clazz.getSimpleName()));
    }

    @Override
    public <T> Optional<T> findLast(Class<T> clazz) {
        return getAll(clazz)
                .stream()
                .reduce((_1, _2) -> _2);
    }

    @Override
    public <T> List<T> getAll(Class<T> clazz) {
        final Map<Class<?>, List<?>> classStorage = getAs(MAP_OF_LISTS_BY_CLASS, Map.class);
        List<?> listWrapper = classStorage.get(clazz);
        return listWrapper != null
                ? listWrapper.stream().map(clazz::cast).toList()
                : new ArrayList<>();
    }

    @Override
    public <T> void remove(Class<T> clazz) {
        final Map<Class<?>, List<?>> classStorage = getAs(MAP_OF_LISTS_BY_CLASS, Map.class);
        classStorage.remove(clazz);
    }

    public <T> void save(@NonNull T object) {
        save((Class<T>) object.getClass(), object);
    }

    public String seed() {
        return getAsString(StoreKey.SCENARIO_RANDOM_SEED);
    }

}