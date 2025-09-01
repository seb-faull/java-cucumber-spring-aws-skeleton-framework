package com.happytesting.core.utils.parquet;

import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Predicate;

import com.happytesting.core.HappyTestingTestException;
import com.jerolba.carpet.CarpetReader;
import lombok.NonNull;
import lombok.experimental.UtilityClass;

@UtilityClass
public class ParquetUtils {

    public static final String PARQUET_FILE_EXTENSION = ".parquet";

    public static <T> List<T> readAll(Path path, Class<T> type) {
        return readByPredicate(path, type, t -> true);
    }

    public static <T> List<T> readByPredicate(@NonNull Path path, Class<T> type, Predicate<T> matchingPredicate) {
        File pathFile = path.toFile();
        if (!pathFile.exists() || !path.toString().endsWith(PARQUET_FILE_EXTENSION))
            throw new HappyTestingTestException("Invalid path.");

        CarpetReader<T> reader = new CarpetReader<>(pathFile, type);
        return reader.stream().filter(matchingPredicate).toList();
    }
}
