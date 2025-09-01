package com.happytesting.aws.client.lambda.service;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import com.happytesting.core.HappyTestingTestException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.ListUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class UsageDataSender {

    @Value("${happytesting.lambda.batch-size}")
    private int lambdaBatchSize;

    private final UsageDataManagementLambdaController usageDataLambdaController;

    public void sendUsageData(List<UsageData> usageDataList) {
        List<List<UsageData>> batchedPartitions = ListUtils.partition(usageDataList, lambdaBatchSize);
        AtomicInteger batchPartitionCount = new AtomicInteger(0);

        try (var executor = Executors.newFixedThreadPool(Integer.min(10, Runtime.getRuntime().availableProcessors()))) {
            // Submit tasks for each partition
            batchedPartitions.forEach(partition -> executor.submit(() -> {
                log.info("Lambda batch usage data partition - {}", batchPartitionCount.incrementAndGet());
                try {
                    usageDataLambdaController.invokeUsageDataController(partition);
                } catch (Exception e) {
                    throw new HappyTestingTestException(e);
                }
            }));
            executor.shutdown();
        }
    }
}
