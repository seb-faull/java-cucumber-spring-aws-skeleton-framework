package com.happytesting.generator.model;

import java.util.Arrays;
import java.util.List;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Getter
@ToString(onlyExplicitlyIncluded = true)
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class ScenarioData {

    @ToString.Include
    private final String scenarioId;

    private final List<DataSetParams> dataSetParams;

    public static ScenarioData of(String scenarioId, @NonNull DataSetParams... dataSetParams) {
        ScenarioData scenarioData = new ScenarioData(scenarioId, Arrays.asList(dataSetParams));
        log.info("Creating scenario data for total [ {} ] aggregations", scenarioData.aggregatesCount());
        return scenarioData;
    }

    public long aggregatesCount() {
        return dataSetParams.stream()
                .mapToLong(DataSetParams::aggregatesCount)
                .sum();
    }

    public long matchedRecordingAggregatesCount() {
        return dataSetParams.stream()
                .filter(DataSetParams::isMatched)
                .mapToLong(DataSetParams::aggregatesCount)
                .sum();
    }
}
