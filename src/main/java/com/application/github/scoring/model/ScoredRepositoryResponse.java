package com.application.github.scoring.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ScoredRepositoryResponse {
    private String message;
    private List<ScoredRepository> results;
}
