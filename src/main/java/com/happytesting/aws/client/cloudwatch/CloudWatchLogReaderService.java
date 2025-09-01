package com.happytesting.aws.client.cloudwatch;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import com.happytesting.core.HappyTestingTestException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.cloudwatchlogs.CloudWatchLogsClient;
import software.amazon.awssdk.services.cloudwatchlogs.model.CloudWatchLogsException;
import software.amazon.awssdk.services.cloudwatchlogs.model.DescribeLogGroupsRequest;
import software.amazon.awssdk.services.cloudwatchlogs.model.DescribeLogGroupsResponse;
import software.amazon.awssdk.services.cloudwatchlogs.model.DescribeLogStreamsRequest;
import software.amazon.awssdk.services.cloudwatchlogs.model.DescribeLogStreamsResponse;
import software.amazon.awssdk.services.cloudwatchlogs.model.GetLogEventsRequest;
import software.amazon.awssdk.services.cloudwatchlogs.model.GetLogEventsResponse;
import software.amazon.awssdk.services.cloudwatchlogs.model.LogStream;
import software.amazon.awssdk.services.cloudwatchlogs.model.OutputLogEvent;

@Service
@Slf4j
public class CloudWatchLogReaderService {

    private final CloudWatchLogsClient cloudWatchLogsClient;
    private final CloudWatchLogsProps cloudWatchLogsProps;

    public CloudWatchLogReaderService(CloudWatchLogsClient cloudWatchLogsClient, CloudWatchLogsProps cloudWatchLogsProps) {
        this.cloudWatchLogsClient = cloudWatchLogsClient;
        this.cloudWatchLogsProps = cloudWatchLogsProps;
    }

    public List<String> getLatestLogStreamName(String logGroupName) {
        try {
            DescribeLogStreamsRequest request = DescribeLogStreamsRequest.builder()
                    .logGroupName(logGroupName)
                    .orderBy("LastEventTime")
                    .descending(true)
                    .limit(2)
                    .build();

            DescribeLogStreamsResponse response = cloudWatchLogsClient.describeLogStreams(request);

            return response.logStreams().stream()
                    .map(LogStream::logStreamName)
                    .toList();

        } catch (CloudWatchLogsException e) {
            log.error("Failed to fetch log streams for log group '{}': {}", logGroupName, e.getMessage(), e);
            return List.of();
        }
    }

    public List<String> getLogEvents(String logGroupName) {
        doesLogGroupExist(logGroupName);
        List<String> latestLogStreams = getLatestLogStreamName(logGroupName);

        if (latestLogStreams.isEmpty()) {
            log.error("No log streams found for log group '{}'", logGroupName);
            return Collections.emptyList();
        }

        return latestLogStreams.stream()
                .map(logStream -> fetchLogEvents(logGroupName, logStream))
                .flatMap(Collection::stream)
                .toList();
    }

    private List<String> fetchLogEvents(String logGroupName, String logStream) {
        try {
            GetLogEventsRequest request = GetLogEventsRequest.builder()
                    .logGroupName(logGroupName)
                    .logStreamName(logStream)
                    .limit(100)
                    .build();

            GetLogEventsResponse response = cloudWatchLogsClient.getLogEvents(request);
            log.info("Successfully retrieved log stream '{}' for log group '{}'.", logStream, logGroupName);

            return response.events().stream()
                    .map(OutputLogEvent::message)
                    .collect(Collectors.toList());

        } catch (CloudWatchLogsException e) {
            log.error("Failed to retrieve log events from stream '{}' in log group '{}': {}", logStream, logGroupName, e.getMessage(), e);
            return List.of();
        }
    }

    public boolean doesLogGroupExist(String logGroupName) {

        try {
            DescribeLogGroupsRequest request = DescribeLogGroupsRequest.builder()
                    .logGroupNamePrefix(logGroupName)
                    .build();

            DescribeLogGroupsResponse response = cloudWatchLogsClient.describeLogGroups(request);
            log.info("Log group {} exists.", logGroupName);

            boolean exists = response.logGroups().stream()
                    .anyMatch(logGroup -> logGroup.logGroupName().equals(logGroupName));

            if (!exists) {
                log.warn("Log group '{}' does not exist in AWS CloudWatch.", logGroupName);
            }
            return exists;

        } catch (CloudWatchLogsException e) {
            log.error("Failed to check existence of log group '{}': {}", logGroupName, e.getMessage(), e);
            throw new HappyTestingTestException("Failed to check existence of log group");
        }
    }
}
