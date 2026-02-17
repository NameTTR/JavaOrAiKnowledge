package com.javaorai.content.service;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.javaorai.common.text.TextInspector;
import com.javaorai.content.domain.ContentEntity;
import com.javaorai.content.mapper.ContentMapper;
import com.javaorai.content.model.ContentCard;
import com.javaorai.content.model.NoveltyCheckRequest;
import com.javaorai.content.model.NoveltyCheckResponse;
import com.javaorai.content.model.PublishRequest;
import com.javaorai.content.repository.ContentDocument;
import com.javaorai.content.repository.ContentSearchRepository;
import io.seata.spring.annotation.GlobalTransactional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ContentService {

    private static final int DEFAULT_NOVELTY_CANDIDATE_SIZE = 300;
    private static final int SIMHASH_DUPLICATE_DISTANCE = 3;

    private final ContentMapper contentMapper;
    private final ContentSearchRepository searchRepository;

    public ContentService(ContentMapper contentMapper, ContentSearchRepository searchRepository) {
        this.contentMapper = contentMapper;
        this.searchRepository = searchRepository;
    }

    public List<ContentCard> feed(int page, int size) {
        int offset = Math.max(0, (page - 1) * size);
        LambdaQueryWrapper<ContentEntity> wrapper = new LambdaQueryWrapper<ContentEntity>()
                .orderByDesc(ContentEntity::getId)
                .last("limit " + offset + "," + size);
        return contentMapper.selectList(wrapper).stream().map(item -> ContentCard.builder()
                .id(item.getId())
                .title(item.getTitle())
                .summary(item.getSummary())
                .tags(item.getTags())
                .reviewScore(item.getReviewScore())
                .build()).toList();
    }

    public ContentEntity detail(Long id) {
        return contentMapper.selectById(id);
    }

    @Transactional
    @GlobalTransactional(name = "content-publish-tx", rollbackFor = Exception.class)
    @SentinelResource(value = "publishContent", fallback = "publishFallback")
    public ContentEntity publish(PublishRequest request) {
        String normalizedTitle = ContentFingerprintUtils.normalizeTitle(request.getTitle());
        String normalizedBody = ContentFingerprintUtils.normalizeBody(request.getBody());
        String bodyMd5 = ContentFingerprintUtils.md5Hex(normalizedBody);
        long bodySimhash = ContentFingerprintUtils.simhash64(normalizedBody);

        ContentEntity entity = new ContentEntity();
        entity.setTitle(request.getTitle());
        entity.setTitleNormalized(normalizedTitle);
        entity.setSummary(request.getSummary());
        entity.setBody(request.getBody());
        entity.setBodyMd5(bodyMd5);
        entity.setBodySimhash(bodySimhash);
        entity.setTags(request.getTags());
        entity.setTopicDimension(request.getTopicDimension());
        entity.setTopicKey(request.getTopicKey());
        entity.setReviewScore(request.getReviewScore() == null ? 80 : request.getReviewScore());
        entity.setWordCountExcludingCode(TextInspector.countNonCodeChars(request.getBody()));
        entity.setIndexStatus("PENDING");
        entity.setCreatedAt(LocalDateTime.now());
        entity.setUpdatedAt(LocalDateTime.now());
        contentMapper.insert(entity);

        try {
            searchRepository.save(ContentDocument.builder()
                    .id(String.valueOf(entity.getId()))
                    .title(entity.getTitle())
                    .summary(entity.getSummary())
                    .body(entity.getBody())
                    .tags(entity.getTags())
                    .build());
            entity.setIndexStatus("SUCCESS");
        } catch (Exception e) {
            entity.setIndexStatus("FAILED");
        }
        contentMapper.updateById(entity);
        return entity;
    }

    public ContentEntity publishFallback(PublishRequest request, Throwable ex) {
        ContentEntity fallback = new ContentEntity();
        fallback.setId(-1L);
        fallback.setTitle("sentinel fallback");
        fallback.setSummary(ex.getMessage());
        fallback.setBody(request.getBody());
        fallback.setTags(request.getTags());
        fallback.setReviewScore(0);
        fallback.setWordCountExcludingCode(TextInspector.countNonCodeChars(request.getBody()));
        fallback.setIndexStatus("FAILED");
        return fallback;
    }

    public NoveltyCheckResponse checkNovelty(NoveltyCheckRequest request) {
        int windowDays = request.getWindowDays() <= 0 ? 14 : request.getWindowDays();
        LocalDateTime from = LocalDateTime.now().minusDays(windowDays);
        List<ContentEntity> candidates = contentMapper.selectList(new LambdaQueryWrapper<ContentEntity>()
                .ge(ContentEntity::getCreatedAt, from)
                .orderByDesc(ContentEntity::getId)
                .last("limit " + DEFAULT_NOVELTY_CANDIDATE_SIZE));

        String normalizedTitle = ContentFingerprintUtils.normalizeTitle(request.getTitle());
        String normalizedBody = ContentFingerprintUtils.normalizeBody(request.getBody());
        String bodyMd5 = ContentFingerprintUtils.md5Hex(normalizedBody);
        long simhash = ContentFingerprintUtils.simhash64(normalizedBody);

        for (ContentEntity candidate : candidates) {
            if (normalizedTitle.equals(candidate.getTitleNormalized())) {
                return NoveltyCheckResponse.builder()
                        .duplicate(true)
                        .reason("TITLE_DUPLICATE")
                        .matchedArticleId(candidate.getId())
                        .simhashDistance(0)
                        .build();
            }
            if (bodyMd5.equals(candidate.getBodyMd5())) {
                return NoveltyCheckResponse.builder()
                        .duplicate(true)
                        .reason("EXACT_DUPLICATE")
                        .matchedArticleId(candidate.getId())
                        .simhashDistance(0)
                        .build();
            }

            Long candidateSimhash = candidate.getBodySimhash();
            if (candidateSimhash == null) {
                continue;
            }
            int distance = ContentFingerprintUtils.hammingDistance(simhash, candidateSimhash);
            if (distance <= SIMHASH_DUPLICATE_DISTANCE) {
                return NoveltyCheckResponse.builder()
                        .duplicate(true)
                        .reason("SEMANTIC_DUPLICATE")
                        .matchedArticleId(candidate.getId())
                        .simhashDistance(distance)
                        .build();
            }
        }

        return NoveltyCheckResponse.builder()
                .duplicate(false)
                .reason("UNIQUE")
                .matchedArticleId(null)
                .simhashDistance(null)
                .build();
    }

    public List<String> recentTitles(int windowDays, int size) {
        int safeWindow = windowDays <= 0 ? 14 : windowDays;
        int safeSize = Math.max(1, Math.min(size, 100));
        LocalDateTime from = LocalDateTime.now().minusDays(safeWindow);
        return contentMapper.selectList(new LambdaQueryWrapper<ContentEntity>()
                        .ge(ContentEntity::getCreatedAt, from)
                        .orderByDesc(ContentEntity::getId)
                        .last("limit " + safeSize))
                .stream()
                .map(ContentEntity::getTitle)
                .toList();
    }
}
