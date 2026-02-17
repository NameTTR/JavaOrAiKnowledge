package com.javaorai.scheduler.service;

import com.javaorai.common.api.ApiResponse;
import com.javaorai.scheduler.client.AiClient;
import com.javaorai.scheduler.client.ContentClient;
import com.javaorai.scheduler.client.ReviewClient;
import com.javaorai.scheduler.config.RandomGenerationProperties;
import com.javaorai.scheduler.model.AiGenerateRequest;
import com.javaorai.scheduler.model.AiGenerateResponse;
import com.javaorai.scheduler.model.ContentPublishRequest;
import com.javaorai.scheduler.model.ContentPublishResponse;
import com.javaorai.scheduler.model.JobRecord;
import com.javaorai.scheduler.model.NoveltyCheckRequest;
import com.javaorai.scheduler.model.NoveltyCheckResponse;
import com.javaorai.scheduler.model.ReviewCheckRequest;
import com.javaorai.scheduler.model.ReviewCheckResponse;
import com.javaorai.scheduler.model.TopicSelection;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.task.TaskExecutor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class JobOrchestratorService {

    private static final String LOCK_KEY = "job:daily:lock";
    private static final String DEFAULT_TOPIC = "javaweb+ai";
    private final Map<String, JobRecord> records = new ConcurrentHashMap<>();

    private final AiClient aiClient;
    private final ReviewClient reviewClient;
    private final ContentClient contentClient;
    private final StringRedisTemplate redisTemplate;
    private final TopicStrategyService topicStrategyService;
    private final RandomGenerationProperties randomProperties;
    private final MeterRegistry meterRegistry;
    private final TaskExecutor taskExecutor;

    public JobOrchestratorService(AiClient aiClient,
                                  ReviewClient reviewClient,
                                  ContentClient contentClient,
                                  StringRedisTemplate redisTemplate,
                                  TopicStrategyService topicStrategyService,
                                  RandomGenerationProperties randomProperties,
                                  MeterRegistry meterRegistry,
                                  TaskExecutor taskExecutor) {
        this.aiClient = aiClient;
        this.reviewClient = reviewClient;
        this.contentClient = contentClient;
        this.redisTemplate = redisTemplate;
        this.topicStrategyService = topicStrategyService;
        this.randomProperties = randomProperties;
        this.meterRegistry = meterRegistry;
        this.taskExecutor = taskExecutor;
    }

    @Scheduled(cron = "${schedule.daily-cron:0 0 8,14,21 * * *}", zone = "Asia/Shanghai")
    public void runDaily() {
        trigger(DEFAULT_TOPIC);
    }

    public JobRecord trigger(String requestedTopic) {
        Boolean locked = redisTemplate.opsForValue().setIfAbsent(LOCK_KEY, "1", Duration.ofMinutes(30));
        if (Boolean.FALSE.equals(locked)) {
            return JobRecord.builder()
                    .jobId("LOCKED")
                    .topicType(requestedTopic)
                    .generationStatus("SKIPPED")
                    .reviewStatus("SKIPPED")
                    .publishStatus("SKIPPED")
                    .attemptCount(0)
                    .duplicateHitCount(0)
                    .createdAt(LocalDateTime.now())
                    .build();
        }

        String topic = requestedTopic == null || requestedTopic.isBlank() ? DEFAULT_TOPIC : requestedTopic.trim();
        String jobId = UUID.randomUUID().toString();
        JobRecord record = JobRecord.builder()
                .jobId(jobId)
                .topicType(topic)
                .generationStatus("RUNNING")
                .reviewStatus("PENDING")
                .publishStatus("PENDING")
                .attemptCount(0)
                .duplicateHitCount(0)
                .retryCount(0)
                .createdAt(LocalDateTime.now())
                .build();
        records.put(jobId, record);

        taskExecutor.execute(() -> runPipeline(record, topic));
        return record;
    }

    private void runPipeline(JobRecord record, String requestedTopic) {
        int maxAttempts = Math.max(1, randomProperties.getMaxRegenerateAttempts());
        HashSet<String> attemptedTopicKeys = new HashSet<>();
        try {
            List<String> recentTitles = fetchRecentTitles();
            for (int attempt = 1; attempt <= maxAttempts; attempt++) {
                record.setAttemptCount(attempt);
                TopicSelection topicSelection = selectTopic(requestedTopic, attempt, attemptedTopicKeys);
                meterRegistry.counter("ai_topic_selected_total",
                        "dimension", topicSelection.getDimension(),
                        "topicKey", topicSelection.getTopicKey()).increment();
                record.setSelectedDimension(topicSelection.getDimension());
                record.setSelectedTopicKey(topicSelection.getTopicKey());
                attemptedTopicKeys.add(topicSelection.getTopicKey());
                topicStrategyService.recordTopicHistory(topicSelection.getTopicKey());

                AiGenerateResponse generated = generateContent(topicSelection, recentTitles);
                record.setGenerationStatus("SUCCESS");

                ReviewCheckResponse review = reviewGeneratedContent(generated, topicSelection.getTopicDisplay());
                record.setReviewStatus(review.isPass() ? "PASS" : "REJECT");
                record.setReviewScore(review.getReviewScore());
                record.setWordCountExcludingCode(review.getWordCountExcludingCode());
                if (!review.isPass()) {
                    meterRegistry.counter("ai_generation_retry_total").increment();
                    record.setPublishStatus("SKIPPED");
                    record.setFinalFailureReason("REVIEW_REJECT");
                    continue;
                }

                NoveltyCheckResponse novelty = checkNovelty(generated, topicSelection.getTopicKey());
                if (novelty.isDuplicate()) {
                    meterRegistry.counter("ai_novelty_duplicate_total",
                            "reason", novelty.getReason() == null ? "UNKNOWN" : novelty.getReason()).increment();
                    meterRegistry.counter("ai_generation_retry_total").increment();
                    record.setDuplicateHitCount(record.getDuplicateHitCount() + 1);
                    record.setPublishStatus("SKIPPED");
                    record.setFinalFailureReason(novelty.getReason());
                    log.info("Duplicate content intercepted. jobId={}, attempt={}, reason={}, matchedId={}",
                            record.getJobId(), attempt, novelty.getReason(), novelty.getMatchedArticleId());
                    continue;
                }

                ContentPublishResponse published = publishContent(generated, review, topicSelection);
                if (published != null) {
                    record.setPublishedContentId(published.getId());
                }
                record.setPublishStatus("SUCCESS");
                record.setFinalFailureReason(null);
                return;
            }

            record.setPublishStatus("FAILED");
            if (!"SUCCESS".equals(record.getGenerationStatus())) {
                record.setGenerationStatus("FAILED");
            }
            if ("PENDING".equals(record.getReviewStatus())) {
                record.setReviewStatus("FAILED");
            }
            if (record.getFinalFailureReason() == null || record.getFinalFailureReason().isBlank()) {
                record.setFinalFailureReason("MAX_ATTEMPTS_EXCEEDED");
            }
            meterRegistry.counter("ai_job_failed_total", "reason", record.getFinalFailureReason()).increment();
            record.setRetryCount(record.getRetryCount() + 1);
        } catch (Exception e) {
            log.error("AI job pipeline failed. jobId={}, topic={}", record.getJobId(), requestedTopic, e);
            record.setGenerationStatus("FAILED");
            record.setReviewStatus("FAILED");
            record.setPublishStatus("FAILED");
            record.setFinalFailureReason("PIPELINE_EXCEPTION");
            meterRegistry.counter("ai_job_failed_total", "reason", "PIPELINE_EXCEPTION").increment();
            record.setRetryCount(record.getRetryCount() + 1);
        } finally {
            redisTemplate.delete(LOCK_KEY);
        }
    }

    public JobRecord find(String jobId) {
        return records.get(jobId);
    }

    private TopicSelection selectTopic(String requestedTopic, int attempt, HashSet<String> attemptedTopicKeys) {
        if (attempt == 1 && isManualTopic(requestedTopic)) {
            return topicStrategyService.manualTopic(requestedTopic);
        }
        return topicStrategyService.randomTopic(attemptedTopicKeys);
    }

    private boolean isManualTopic(String requestedTopic) {
        if (requestedTopic == null || requestedTopic.isBlank()) {
            return false;
        }
        return !DEFAULT_TOPIC.equalsIgnoreCase(requestedTopic.trim());
    }

    private AiGenerateResponse generateContent(TopicSelection topicSelection, List<String> recentTitles) {
        AiGenerateRequest generateRequest = new AiGenerateRequest();
        generateRequest.setTopicType(topicSelection.getTopicDisplay());
        generateRequest.setDimension(topicSelection.getDimension());
        generateRequest.setTopicKey(topicSelection.getTopicKey());
        generateRequest.setTopicDisplay(topicSelection.getTopicDisplay());
        generateRequest.setExcludeTitles(recentTitles);
        generateRequest.setSeed(topicSelection.getSeed());
        generateRequest.setMinChars(10000);
        return requireData(aiClient.generate(generateRequest), "ai-service generate");
    }

    private ReviewCheckResponse reviewGeneratedContent(AiGenerateResponse generated, String topicDisplay) {
        ReviewCheckRequest reviewRequest = new ReviewCheckRequest();
        reviewRequest.setTitle(generated.getTitle());
        reviewRequest.setBody(generated.getBody());
        reviewRequest.setTopicType(topicDisplay);
        return requireData(reviewClient.check(reviewRequest), "review-service check");
    }

    private NoveltyCheckResponse checkNovelty(AiGenerateResponse generated, String topicKey) {
        NoveltyCheckRequest noveltyRequest = new NoveltyCheckRequest();
        noveltyRequest.setTitle(generated.getTitle());
        noveltyRequest.setBody(generated.getBody());
        noveltyRequest.setTopicKey(topicKey);
        noveltyRequest.setWindowDays(randomProperties.getWindowDays());
        return requireData(contentClient.checkNovelty(noveltyRequest), "content-service novelty check");
    }

    private ContentPublishResponse publishContent(AiGenerateResponse generated,
                                                  ReviewCheckResponse review,
                                                  TopicSelection topicSelection) {
        ContentPublishRequest publishRequest = new ContentPublishRequest();
        publishRequest.setTitle(generated.getTitle());
        publishRequest.setSummary(generated.getSummary());
        publishRequest.setBody(generated.getBody());
        publishRequest.setTags(topicSelection.getTopicKey() + ",ai,javaweb");
        publishRequest.setTopicDimension(topicSelection.getDimension());
        publishRequest.setTopicKey(topicSelection.getTopicKey());
        publishRequest.setReviewScore(review.getReviewScore());
        return requireData(contentClient.publish(publishRequest), "content-service publish");
    }

    private List<String> fetchRecentTitles() {
        try {
            ApiResponse<List<String>> response = contentClient.recentTitles(
                    randomProperties.getWindowDays(),
                    randomProperties.getRecentTitleSize());
            if (response != null && response.isSuccess() && response.getData() != null) {
                return response.getData();
            }
            return List.of();
        } catch (Exception e) {
            log.warn("fetch recent titles failed: {}", e.getMessage());
            return List.of();
        }
    }

    private <T> T requireData(ApiResponse<T> response, String source) {
        if (response == null || !response.isSuccess() || response.getData() == null) {
            throw new IllegalStateException(source + " returned empty response");
        }
        return response.getData();
    }
}
