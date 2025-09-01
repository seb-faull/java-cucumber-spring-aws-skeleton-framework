package com.happytesting.aws.client.sqs.service;

import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.awspring.cloud.sqs.listener.QueueNotFoundStrategy;
import io.awspring.cloud.sqs.operations.SendResult;
import io.awspring.cloud.sqs.operations.SqsTemplate;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.ListUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;

@Slf4j
public abstract class AbstractSqsService {

    @Value("${happytesting.sqs.batch-size}")
    private int batchSize;

    protected SqsTemplate sqsTemplate;
    protected SqsQueueProps props;
    private SqsAsyncClient sqsAsyncClient;

    private final ObjectMapper objectMapper;

    protected AbstractSqsService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    private void postConstruct() {
        this.sqsTemplate = SqsTemplate.builder()
                .sqsAsyncClient(sqsAsyncClient)
                .configure(options -> options.queueNotFoundStrategy(QueueNotFoundStrategy.FAIL))
                .configureDefaultConverter(converter -> converter.setObjectMapper(objectMapper))
                .build();
    }

    @Autowired
    public final void setProps(SqsQueueProps props) {
        this.props = props;
    }

    @Autowired
    public final void setSqsAsyncClient(SqsAsyncClient sqsAsyncClient) {
        this.sqsAsyncClient = sqsAsyncClient;
    }

    protected <T> SendResult<T> send(String queueName, T messagePayload) {
        log.info("Sending message to queue {}", queueName);
        return sqsTemplate.send(queueName, messagePayload);
    }

    protected <T> SendResult.Batch<T> sendMany(String queueName, List<T> messages) {
        var batch = messages.stream().map(p -> MessageBuilder.withPayload(p).build()).toList();
        log.info("Sending {} messages to queue {}", messages.size(), queueName);
        return sqsTemplate.sendMany(queueName, batch);
    }

    protected <T> List<SendResult.Failed<T>> sendManyInBatches(String queueName, List<T> messages) {
        var all = messages.stream().map(p -> MessageBuilder.withPayload(p).build()).toList();
        List<List<Message<T>>> partitioned = ListUtils.partition(all, batchSize);

        AtomicInteger batchPartitionCount = new AtomicInteger(0);
        var allFailedMessages = new ConcurrentLinkedQueue<SendResult.Failed<T>>();

        try (var executor = Executors.newFixedThreadPool(Integer.min(10, Runtime.getRuntime().availableProcessors()))) {
            partitioned.forEach(batch -> executor.submit(() -> {
                log.debug("Publishing batch {} ", batchPartitionCount.incrementAndGet());
                var batchResult = sqsTemplate.sendMany(queueName, batch);
                allFailedMessages.addAll(batchResult.failed());
            }));

            executor.shutdown();
        }

        return List.copyOf(allFailedMessages);
    }
}
