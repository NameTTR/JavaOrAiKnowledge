package com.javaorai.content.model;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class SearchResponse {
    private List<ContentCard> list;
    private int page;
    private int size;
}
