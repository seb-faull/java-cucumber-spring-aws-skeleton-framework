package com.happytesting.aws.client.glue;

import static org.awaitility.Awaitility.await;

import java.time.Instant;
import java.util.concurrent.TimeUnit;

import com.happytesting.core.HappyTestingTestException;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.glue.GlueClient;
import software.amazon.awssdk.services.glue.model.Crawler;
import software.amazon.awssdk.services.glue.model.CrawlerNotRunningException;
import software.amazon.awssdk.services.glue.model.CrawlerRunningException;
import software.amazon.awssdk.services.glue.model.CrawlerState;
import software.amazon.awssdk.services.glue.model.CrawlerStoppingException;

@Slf4j
@Component
@RequiredArgsConstructor
public class CrawlerController {

    private final GlueClient glueClient;

    @NonNull
    public Crawler getCrawler(String crawlerName) {
        return glueClient.getCrawler(builder -> builder.name(crawlerName)).crawler();
    }

    public void startCrawler(String crawlerName) {
        try {
            glueClient.startCrawler(builder -> builder.name(crawlerName));
            log.info("Crawler {} started", crawlerName);
        } catch (CrawlerRunningException e) {
            throw new HappyTestingTestException(e);
        }
    }

    public void stopCrawler(String crawlerName) {
        try {
            glueClient.stopCrawler(builder -> builder.name(crawlerName));
            log.info("Crawler {} stopped", crawlerName);
        } catch (CrawlerNotRunningException | CrawlerStoppingException ignore) {
            log.warn("Crawler {} is not running or stopping", crawlerName);
        }
    }

    public void startCrawlerOnDemand(String crawlerName) {
        Crawler crawler = this.getCrawler(crawlerName);
        if (crawler.state() != CrawlerState.READY) {
            if (crawler.lastCrawl().startTime().isAfter(Instant.now().minusSeconds(5))) {
                log.info("Crawler {} is already running", crawlerName);
                return;
            }
            await()
                    .atMost(3, TimeUnit.MINUTES)
                    .pollInterval(5, TimeUnit.SECONDS)
                    .until(() -> {
                        CrawlerState state = this.getCrawler(crawlerName).state();
                        return CrawlerState.READY == state;
                    });
        }
        this.startCrawler(crawlerName);
    }
}
