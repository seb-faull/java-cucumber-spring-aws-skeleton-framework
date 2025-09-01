package com.happytesting.core.context.contract;

import java.util.List;
import java.util.Optional;

public interface ClassDataStore {

    <T> void save(Class<T> clazz, T object);

    <T> void saveAll(Class<T> clazz, List<T> objects);

    <T> T getLast(Class<T> clazz);

    <T> Optional<T> findLast(Class<T> clazz);

    <T> List<T> getAll(Class<T> clazz);

    <T> void remove(Class<T> clazz);

    enum ClassDataKey implements DataStoreKeys {
        MAP_OF_LISTS_BY_CLASS
    }
}
