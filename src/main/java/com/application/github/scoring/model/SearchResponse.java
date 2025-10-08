package com.application.github.scoring.model;

import lombok.Data;
import java.util.List;

@Data
public class SearchResponse {
    private int totalCount;
    private boolean incompleteResults;
    private List<Repository> items;
}
