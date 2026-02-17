package com.javaorai.content.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("content_article")
public class ContentEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    @TableField("title_normalized")
    private String titleNormalized;
    private String summary;
    private String body;
    @TableField("body_md5")
    private String bodyMd5;
    @TableField("body_simhash")
    private Long bodySimhash;
    private String tags;
    @TableField("topic_dimension")
    private String topicDimension;
    @TableField("topic_key")
    private String topicKey;
    @TableField("review_score")
    private Integer reviewScore;
    @TableField("word_count_excluding_code")
    private Integer wordCountExcludingCode;
    @TableField("index_status")
    private String indexStatus;
    @TableField("created_at")
    private LocalDateTime createdAt;
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
