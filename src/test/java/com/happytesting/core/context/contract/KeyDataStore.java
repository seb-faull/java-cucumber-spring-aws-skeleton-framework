package com.happytesting.core.context.contract;

import java.util.List;
import java.util.function.Supplier;

import lombok.NonNull;

public interface KeyDataStore {
    /**
     * @param key - Key of the data entry
     * @param value - value of the Data entry
     */
    <T> void save(DataStoreKeys key, T value);

    /**
     * @param key - Key of the data entry whose value is needed
     * @return The value corresponding to the key. null if there is no value stored
     */
    Object get(DataStoreKeys key);

    /**
     * @param key - Key of the data entry whose value is needed
     * @param clazz - Class Type of the value is needed
     * @return The value corresponding to the key. null if there is no value stored
     */
    <T> T getAs(DataStoreKeys key, Class<T> clazz);


    /**
     * @param key - Key of the data entry whose value is needed
     * @param clazz - Class Type of the value is needed
     * @param defaultValue - Supplier that provides a default value if the key does not exist
     * @return The value corresponding to the key if present, otherwise the default value provided by the supplier
     */
    public <T> T getOrElse(DataStoreKeys key, Class<T> clazz, @NonNull Supplier<T> defaultValue);
    /**
     * @param key - Key of the data entry whose value is needed
     * @param clazz - List assignable type of the value is needed
     * @return The list value corresponding to the key. null if there is no value stored
     */
    <T> List<T> getAsListOf(DataStoreKeys key, Class<T> clazz);

    /**
     * @param key - Key of the data entry to remove
     */
    void remove(DataStoreKeys key);

    void clear();
}
