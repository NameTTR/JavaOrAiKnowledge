package com.javaorai.ai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.javaorai.ai.model.GenerateRequest;
import com.javaorai.ai.model.GenerateResponse;
import com.javaorai.common.text.TextInspector;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class QwenContentService {

    private final WebClient.Builder builder;

    @Value("${bailian.api-key:}")
    private String apiKey;

    @Value("${bailian.endpoint:https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions}")
    private String endpoint;

    @Value("${bailian.model:qwen3.5-plus}")
    private String model;

    @Value("${ai.prompt.single-focus:true}")
    private boolean singleFocus;

    @Value("${ai.prompt.enforce-novelty:true}")
    private boolean enforceNovelty;

    public QwenContentService(WebClient.Builder builder) {
        this.builder = builder;
    }

    public GenerateResponse generate(GenerateRequest request) {
        String topicDisplay = firstNonBlank(request.getTopicDisplay(), request.getTopicType(), "JavaWeb and AI");
        String dimension = firstNonBlank(request.getDimension(), "FRAMEWORK");
        String topicKey = firstNonBlank(request.getTopicKey(), slug(topicDisplay));
        long seed = request.getSeed() == null ? ThreadLocalRandom.current().nextLong() : request.getSeed();
        int minChars = request.getMinChars() <= 0 ? 10000 : request.getMinChars();
        List<String> excludeTitles = request.getExcludeTitles() == null ? List.of() : request.getExcludeTitles();

        String prompt = buildPrompt(topicDisplay, topicKey, dimension, minChars, excludeTitles, seed);
        String body = callQwen(prompt, seed);
        body = ensureMinLength(body, minChars, topicDisplay, seed);

        String title = "[" + LocalDate.now() + "] " + topicDisplay + " Deep Dive";
        String summary = "Single-focus analysis of one stack/framework/solution with business trade-offs and implementation details.";
        return GenerateResponse.builder()
                .title(title)
                .summary(summary)
                .body(body)
                .modelName(model)
                .wordCountExcludingCode(TextInspector.countNonCodeChars(body))
                .build();
    }

    private String callQwen(String prompt, long seed) {
        if (apiKey == null || apiKey.isBlank()) {
            return fallbackText(prompt, seed);
        }
        try {
            String payload = "{" +
                    "\"model\":\"" + escapeJson(model) + "\"," +
                    "\"temperature\":0.95," +
                    "\"top_p\":0.95," +
                    "\"messages\":[{\"role\":\"user\",\"content\":\"" + escapeJson(prompt) + "\"}]}";

            JsonNode node = builder.build()
                    .post()
                    .uri(endpoint)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(payload)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();

            if (node == null) {
                return fallbackText(prompt, seed);
            }
            JsonNode content = node.path("choices").path(0).path("message").path("content");
            if (content.isMissingNode() || content.asText().isBlank()) {
                return fallbackText(prompt, seed);
            }
            return content.asText();
        } catch (Exception e) {
            return fallbackText(prompt, seed) + "\n\n[remote call failed] " + e.getMessage();
        }
    }

    private String ensureMinLength(String body, int minChars, String topicDisplay, long seed) {
        String current = body == null ? "" : body;
        int guard = 0;
        while (TextInspector.countNonCodeChars(current) < minChars && guard < 8) {
            current = current + "\n\n" + fallbackSection(topicDisplay, guard + 1, seed);
            guard++;
        }
        return current;
    }

    private String buildPrompt(String topicDisplay,
                               String topicKey,
                               String dimension,
                               int minChars,
                               List<String> excludeTitles,
                               long seed) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are a senior Java architect and solution reviewer.\n");
        sb.append("Output language must be Simplified Chinese.\n");
        if (singleFocus) {
            sb.append("Only focus on ONE concrete topic. Do not cover multiple unrelated stacks.\n");
        }
        sb.append("Topic dimension: ").append(dimension).append("\n");
        sb.append("Topic key: ").append(topicKey).append("\n");
        sb.append("Topic display: ").append(topicDisplay).append("\n");
        sb.append("Random seed: ").append(seed).append("\n");
        sb.append("Requirements:\n");
        sb.append("1) Non-code body length >= ").append(minChars).append(" Chinese characters.\n");
        sb.append("2) Must include: architecture design, real business scenario, bottleneck analysis, solution, trade-off, risks, evolution roadmap.\n");
        sb.append("3) Explain technical terms in plain language.\n");
        sb.append("4) Include practical implementation details and measurable indicators.\n");
        sb.append("5) Avoid repeating old titles and old narrative structure.\n");
        if (enforceNovelty && !excludeTitles.isEmpty()) {
            sb.append("Do NOT generate content close to these existing titles:\n");
            for (int i = 0; i < Math.min(excludeTitles.size(), 20); i++) {
                sb.append("- ").append(excludeTitles.get(i)).append("\n");
            }
        }
        sb.append("Return pure markdown article body.\n");
        return sb.toString();
    }

    private String fallbackText(String prompt, long seed) {
        return "# AI Generated Content (Fallback)\n\n" +
                "Prompt snapshot:\n" +
                "```\n" + prompt + "\n```\n\n" +
                fallbackSection("javaweb ai", 1, seed) + "\n\n" +
                fallbackSection("javaweb ai", 2, seed);
    }

    private String fallbackSection(String topicDisplay, int index, long seed) {
        String angle = switch ((int) Math.abs((seed + index) % 5)) {
            case 0 -> "capacity planning and throughput";
            case 1 -> "latency stabilization and tail reduction";
            case 2 -> "failure isolation and degradation";
            case 3 -> "data consistency and compensation";
            default -> "observability and cost optimization";
        };
        List<String> lines = new ArrayList<>();
        lines.add("## Section " + index + ": " + topicDisplay + " - " + angle);
        lines.add("Business context: a mobile-first knowledge product needs stable daily AI content generation with strict quality gates.");
        lines.add("Architecture focus: gateway, auth, scheduler, AI generation, review, and publish services with clear service boundaries.");
        lines.add("Key challenge: balancing freshness, non-duplication, and delivery SLA under retries and model variability.");
        lines.add("Solution strategy: introduce topic randomization, semantic dedup checks, and controlled regenerate attempts.");
        lines.add("Trade-off: stronger dedup means higher compute cost and occasional regeneration delay.");
        lines.add("Risk controls: timeout budgets, fallback templates, and observability dashboards.");
        lines.add("Evolution: move from hash-based dedup to vector-based recall when content volume grows.");
        return String.join("\n", lines);
    }

    private String escapeJson(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "")
                .replace("\n", "\\n");
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return "";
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
