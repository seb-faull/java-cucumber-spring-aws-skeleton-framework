package com.happytesting.core.utils.csv;

import com.opencsv.bean.ColumnPositionMappingStrategy;
import com.opencsv.bean.CsvBindByName;
import org.apache.commons.lang3.reflect.FieldUtils;

public class CustomMappingStrategy<T> extends ColumnPositionMappingStrategy<T> {

    public CustomMappingStrategy(Class<? extends T> type) {
        super();
        this.setType(type);
    }

    @Override
    public String[] generateHeader(T bean) {
        var fields = FieldUtils.getFieldsWithAnnotation(bean.getClass(), CsvBindByName.class);
        var header = new String[fields.length];
        for (int i = 0; i < fields.length; i++) {
            header[i] = fields[i].getAnnotation(CsvBindByName.class).column();
        }
        headerIndex.initializeHeaderIndex(header);
        return header;
    }
}
