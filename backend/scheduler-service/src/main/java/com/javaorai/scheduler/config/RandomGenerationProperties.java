package com.javaorai.scheduler.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@Data
@ConfigurationProperties(prefix = "schedule.random")
public class RandomGenerationProperties {

    private int windowDays = 14;
    private int maxRegenerateAttempts = 5;
    private int recentTitleSize = 20;

    private Weight weight = new Weight();

    private List<String> techStacks = new ArrayList<>();
    private List<String> frameworks = new ArrayList<>();
    private List<String> businessSolutions = new ArrayList<>();

    @Data
    public static class Weight {
        private int techStack = 30;
        private int framework = 40;
        private int businessSolution = 30;
    }
}
