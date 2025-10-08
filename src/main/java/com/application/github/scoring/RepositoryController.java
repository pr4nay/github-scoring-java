package com.application.github.scoring;

import com.application.github.scoring.model.ScoredRepositoryResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/repos")
@RequiredArgsConstructor
@Slf4j
public class RepositoryController {

    private final RepositoryScoreService service;

    @GetMapping("/score")
    public ResponseEntity<ScoredRepositoryResponse> score(
            @RequestParam(defaultValue = "Java") String language,
            @RequestParam(defaultValue = "2025-01-01") String created_after,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "30") int per_page) {

        ScoredRepositoryResponse scoredRepos = service.searchAndScore(language, created_after, page, per_page);
        return ResponseEntity.ok(scoredRepos);
    }
}