package com.happytesting.core.data.factory;

import java.util.Map;

import com.happytesting.core.data.DataUtils;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;

@RequiredArgsConstructor
public abstract class AbstractDataFactory<T> {

    protected final DataUtils dataUtils;
    protected final SeedProvider seedProvider;
    protected T data;

    protected abstract T createDefault();

    protected abstract void applyBusinessRules();

    public T create() {
        return this.create(Map.of());
    }

    @SneakyThrows
    public T create(Map<String, String> customData) {
        this.data = this.createDefault();
        if (!customData.isEmpty()) {
            this.data = dataUtils.populateObject(this.data, customData);
        }
        this.applyBusinessRules();
        return data;
    }
}
