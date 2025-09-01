package com.happytesting.aws.client.dynamodb.repository;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import com.happytesting.core.HappyTestingTestException;
import io.awspring.cloud.dynamodb.DynamoDbTableNameResolver;
import io.awspring.cloud.dynamodb.DynamoDbTableSchemaResolver;
import io.awspring.cloud.dynamodb.DynamoDbTemplate;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.repository.NoRepositoryBean;
import org.springframework.util.Assert;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Expression;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.model.BatchGetItemEnhancedRequest;
import software.amazon.awssdk.enhanced.dynamodb.model.BatchGetResultPageIterable;
import software.amazon.awssdk.enhanced.dynamodb.model.BatchWriteItemEnhancedRequest;
import software.amazon.awssdk.enhanced.dynamodb.model.BatchWriteResult;
import software.amazon.awssdk.enhanced.dynamodb.model.Page;
import software.amazon.awssdk.enhanced.dynamodb.model.PageIterable;
import software.amazon.awssdk.enhanced.dynamodb.model.ReadBatch;
import software.amazon.awssdk.enhanced.dynamodb.model.ScanEnhancedRequest;
import software.amazon.awssdk.enhanced.dynamodb.model.WriteBatch;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

@Slf4j
@NoRepositoryBean
@RequiredArgsConstructor
public abstract class AbstractDDBRepository {

    @Value("${happytesting.dynamodb.batch-size.read}")
    protected int readBatchSize;

    protected DynamoDbTemplate dynamoDbTemplate;
    protected DynamoDbEnhancedClient enhancedClient;

    private DynamoDbTableNameResolver tableNameResolver;
    private DynamoDbTableSchemaResolver dynamoDbTableSchemaResolver;

    @Autowired
    public final void setDynamoDbTemplate(DynamoDbTemplate dynamoDbTemplate) {
        this.dynamoDbTemplate = dynamoDbTemplate;
    }

    @Autowired
    public final void setEnhancedClient(DynamoDbEnhancedClient enhancedClient) {
        this.enhancedClient = enhancedClient;
    }

    @Autowired
    public final void setTableNameResolver(DynamoDbTableNameResolver tableNameResolver) {
        this.tableNameResolver = tableNameResolver;
    }

    @Autowired
    public final void setDynamoDbTableSchemaResolver(DynamoDbTableSchemaResolver dynamoDbTableSchemaResolver) {
        this.dynamoDbTableSchemaResolver = dynamoDbTableSchemaResolver;
    }

    protected <T> List<T> getAllInBatch(List<Key> keys, Class<T> entityType) {
        if (keys.isEmpty()) {
            return List.of();
        }

        DynamoDbTable<T> mappedTableResource = this.prepareTable(entityType);
        ReadBatch.Builder<T> readBatchBuilder = ReadBatch.builder(entityType).mappedTableResource(mappedTableResource);
        keys.forEach(readBatchBuilder::addGetItem);

        var request = BatchGetItemEnhancedRequest.builder()
                .addReadBatch(readBatchBuilder.build())
                .build();

        BatchGetResultPageIterable batchGetResultPages = enhancedClient.batchGetItem(request);

        return batchGetResultPages.resultsForTable(mappedTableResource).stream().toList();
    }

    protected <T> Integer processBatchWrite(@NonNull List<T> entities, @NonNull Class<T> entityType) {

        if (entities.isEmpty()) {
            return 0;
        }

        DynamoDbTable<T> mappedTableResource = this.prepareTable(entityType);
        int retries = 3; // Maximum number of retries
        int retryCount = 0;

        List<T> unprocessedEntities = entities;

        while (retryCount < retries) {
            try {
                // Build the batch for processing the current unprocessed entities
                var batchWriter = WriteBatch.builder(entityType).mappedTableResource(mappedTableResource);
                unprocessedEntities.forEach(batchWriter::addPutItem);

                BatchWriteItemEnhancedRequest batchWriteRequest = BatchWriteItemEnhancedRequest.builder()
                        .addWriteBatch(batchWriter.build())
                        .build();

                BatchWriteResult result = enhancedClient.batchWriteItem(batchWriteRequest);

                // Check for unprocessed items
                unprocessedEntities = result.unprocessedPutItemsForTable(mappedTableResource);

                if (unprocessedEntities.isEmpty()) {
                    // All items processed
                    return 0;
                }

                // Log and increment retry count
                log.warn("Retrying unprocessed items, attempt: {}. Remaining items: {}", retryCount + 1, unprocessedEntities.size());
                retryCount++;

                // Add a delay (exponential backoff)
                try {
                    Thread.sleep((long) Math.pow(2, retryCount) * 100); // 200ms, 400ms, 800ms...
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }

            } catch (Exception e) {
                throw new HappyTestingTestException(e);
            }
        }

        // Return the number of items still not processed after retries
        log.warn("Failed to process some items after {} retries. Remaining unprocessed items: {}", retries, unprocessedEntities.size());
        return unprocessedEntities.size();
    }

    public <T> List<T> findAllByTypeBeginsWith(String partitionTypeKeyStart, Class<T> entityType) {
        tableNameResolver.resolve(entityType);

        Expression typeKeyStartsWith = Expression.builder()
                .putExpressionName("#TypeKey", "Type")
                .expressionValues(Map.of(":partitionTypeKeyStart", AttributeValue.fromS(partitionTypeKeyStart)))
                .expression("begins_with(#TypeKey, :partitionTypeKeyStart)")
                .build();

        ScanEnhancedRequest scanRequest = ScanEnhancedRequest.builder()
                .consistentRead(true)
                .attributesToProject("Id", "Type")
                .filterExpression(typeKeyStartsWith)
                .build();

        PageIterable<T> results = dynamoDbTemplate.scan(scanRequest, entityType);

        List<T> list = results.stream()
                .parallel()
                .filter(p -> p.count() > 0)
                .map(Page::items)
                .filter(Predicate.not(List::isEmpty))
                .flatMap(List::stream)
                .toList();

        log.info("Found {} items", list.size());
        return list;
    }

    private <T> DynamoDbTable<T> prepareTable(Class<T> clazz) {
        Assert.notNull(clazz, "clazz is required");
        String tableName = tableNameResolver.resolve(clazz);
        return enhancedClient.table(tableName, dynamoDbTableSchemaResolver.resolve(clazz));
    }
}
