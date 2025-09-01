package com.happytesting.core.utils.csv;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import com.happytesting.core.HappyTestingTestException;
import com.opencsv.bean.CsvToBeanBuilder;
import com.opencsv.bean.MappingStrategy;
import com.opencsv.bean.StatefulBeanToCsvBuilder;
import lombok.NonNull;
import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@UtilityClass
public class CSVUtils {

    @SneakyThrows(IOException.class)
    public static <T> void create(List<T> bean, Class<? extends T> type, Path path) {
        if (Files.exists(path)) throw new HappyTestingTestException("CSV file already exists.");
        Files.createDirectories(path.toAbsolutePath().getParent());
        writeToCSVFile(bean, type, path);
    }

    public static <T> void append(List<T> bean, Class<? extends T> type, Path path) {
        if (Files.notExists(path)) throw new HappyTestingTestException("CSV file is missing.");
        writeToCSVFile(bean, type, path);
    }

    @SneakyThrows(IOException.class)
    public static <T> void createOrAppend(List<T> bean, Class<? extends T> type, Path path) {
        Files.createDirectories(path.toAbsolutePath().getParent());
        writeToCSVFile(bean, type, path);
    }

    @SneakyThrows(IOException.class)
    public static <T> List<T> read(Path path, Class<? extends T> type) {
        try (var reader = Files.newBufferedReader(path)) {
            var csvToBean = new CsvToBeanBuilder<T>(reader)
                    .withType(type)
                    .withIgnoreLeadingWhiteSpace(true)
                    .withSkipLines(1)
                    .build();
            return csvToBean.parse();
        }
    }

    @SneakyThrows(IOException.class)
    public static <T> List<T> readWithHeader(Path path, Class<? extends T> type) {
        try (var reader = Files.newBufferedReader(path)) {
            var csvToBean = new CsvToBeanBuilder<T>(reader)
                    .withType(type)
                    .withIgnoreLeadingWhiteSpace(true)
                    .build();
            return csvToBean.parse();
        }
    }

    private static <T> void writeToCSVFile(@NonNull List<T> bean, @NonNull Class<? extends T> type, @NonNull Path path) {
        if (bean.isEmpty()) {
            throw new HappyTestingTestException("List of beans is empty.");
        }

        MappingStrategy<T> mapping = new CustomMappingStrategy<>(type);
        var append = Files.exists(path);

        try (var writer = new FileWriter(path.toAbsolutePath().toString(), append)) {
            StatefulBeanToCsvBuilder<T> builder = new StatefulBeanToCsvBuilder<>(writer);
            if (!append) {
                builder.withMappingStrategy(mapping);
            }
            builder.build().write(bean);
        } catch (Exception e) {
            log.error("", e);
        }
    }
}
