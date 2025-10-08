package com.application.github.scoring.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ScoredRepository {
    private String id;
    private String name;
    private String fullName;
    private String htmlUrl;
    private String description;
    private String language;
    private long stars;
    private long forks;
    private double score;
    private String updatedAt;
    private String createdAt;
}
