package com.javaorai.scheduler.service;

import com.javaorai.scheduler.config.RandomGenerationProperties;
import com.javaorai.scheduler.model.TopicSelection;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class TopicStrategyService {

    private static final String HISTORY_PREFIX = "ai:topic:history:";
    private static final DateTimeFormatter DAY_FORMATTER = DateTimeFormatter.BASIC_ISO_DATE;

    private final StringRedisTemplate redisTemplate;
    private final RandomGenerationProperties properties;

    public TopicStrategyService(StringRedisTemplate redisTemplate, RandomGenerationProperties properties) {
        this.redisTemplate = redisTemplate;
        this.properties = properties;
    }

    public TopicSelection manualTopic(String topic) {
        long seed = ThreadLocalRandom.current().nextLong();
        return TopicSelection.builder()
                .dimension("CUSTOM")
                .topicKey(slug(topic))
                .topicDisplay(topic)
                .seed(seed)
                .build();
    }

    public TopicSelection randomTopic(Set<String> excludedTopicKeys) {
        long seed = ThreadLocalRandom.current().nextLong();
        ThreadLocalRandom random = ThreadLocalRandom.current();
        Set<String> blocked = new HashSet<>(readRecentTopicHistory());
        blocked.addAll(excludedTopicKeys);

        List<String> dimensionOrder = randomDimensionOrder(random);
        for (String dimension : dimensionOrder) {
            List<String> pool = topicPoolByDimension(dimension);
            if (pool.isEmpty()) {
                continue;
            }
            List<String> candidates = pool.stream()
                    .filter(topic -> !blocked.contains(slug(topic)))
                    .toList();
            List<String> source = candidates.isEmpty() ? pool : candidates;
            String selected = source.get(random.nextInt(source.size()));
            return TopicSelection.builder()
                    .dimension(dimension)
                    .topicKey(slug(selected))
                    .topicDisplay(selected)
                    .seed(seed)
                    .build();
        }

        return TopicSelection.builder()
                .dimension("FRAMEWORK")
                .topicKey("spring-cloud-alibaba")
                .topicDisplay("Spring Cloud Alibaba")
                .seed(seed)
                .build();
    }

    public void recordTopicHistory(String topicKey) {
        String key = HISTORY_PREFIX + LocalDate.now().format(DAY_FORMATTER);
        redisTemplate.opsForSet().add(key, topicKey);
    }

    private Set<String> readRecentTopicHistory() {
        Set<String> history = new HashSet<>();
        int days = Math.max(1, properties.getWindowDays());
        for (int i = 0; i < days; i++) {
            String key = HISTORY_PREFIX + LocalDate.now().minusDays(i).format(DAY_FORMATTER);
            Set<String> daily = redisTemplate.opsForSet().members(key);
            if (daily != null) {
                history.addAll(daily);
            }
        }
        return history;
    }

    private List<String> randomDimensionOrder(ThreadLocalRandom random) {
        List<String> order = new ArrayList<>();
        int tech = Math.max(0, properties.getWeight().getTechStack());
        int frame = Math.max(0, properties.getWeight().getFramework());
        int biz = Math.max(0, properties.getWeight().getBusinessSolution());
        int total = tech + frame + biz;
        int draw = total > 0 ? random.nextInt(total) : random.nextInt(100);
        String first;
        if (draw < tech) {
            first = "TECH_STACK";
        } else if (draw < tech + frame) {
            first = "FRAMEWORK";
        } else {
            first = "BUSINESS_SOLUTION";
        }
        order.add(first);
        if (!"FRAMEWORK".equals(first)) {
            order.add("FRAMEWORK");
        }
        if (!"TECH_STACK".equals(first)) {
            order.add("TECH_STACK");
        }
        if (!"BUSINESS_SOLUTION".equals(first)) {
            order.add("BUSINESS_SOLUTION");
        }
        return order;
    }

    private List<String> topicPoolByDimension(String dimension) {
        return switch (dimension) {
            case "TECH_STACK" -> properties.getTechStacks();
            case "BUSINESS_SOLUTION" -> properties.getBusinessSolutions();
            case "FRAMEWORK" -> properties.getFrameworks();
            default -> properties.getFrameworks();
        };
    }

    private String slug(String value) {
        String v = value == null ? "topic" : value;
        v = v.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9\\u4e00-\\u9fa5]+", "-")
                .replaceAll("-{2,}", "-")
                .replaceAll("^-|-$", "");
        return v.isBlank() ? "topic" : v;
    }
}
