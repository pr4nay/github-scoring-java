package com.application.github.scoring;

import com.application.github.scoring.model.ScoredRepositoryResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/repos")
@RequiredArgsConstructor
@Slf4j
public class RepositoryController {

    private final RepositoryScoreService service;

    @GetMapping("/score")
    public ResponseEntity<ScoredRepositoryResponse> score(
            @RequestParam(required = false) String language,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate created_after,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "30") int per_page) {


        String createdIso = created_after == null ? null : created_after.toString();
        ScoredRepositoryResponse scoredRepos = service.searchAndScore(language, createdIso, page, per_page);
        return ResponseEntity.ok(scoredRepos);
    }
}