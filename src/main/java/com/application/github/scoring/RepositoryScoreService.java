package com.application.github.scoring;

import com.application.github.scoring.model.Repository;
import com.application.github.scoring.model.ScoredRepository;
import com.application.github.scoring.model.ScoredRepositoryResponse;
import com.application.github.scoring.model.SearchResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RepositoryScoreService {

    private final GithubClient githubClient;

    public ScoredRepositoryResponse searchAndScore(String language, String createdAfter, int page, int perPage) {
        /*
            GitHub Search API only limits to the first 1000 results
         */
        if (page * perPage > 1000) {
            String msg = "GitHub API only allows access to the first 1000 results. " +
                    "Please request a smaller page number.";
            log.warn(msg);
            return new ScoredRepositoryResponse(msg, List.of());
        }

        StringBuilder query = new StringBuilder();
        if (language != null && !language.isBlank()) query.append("language:").append(language).append(" ");
        if (createdAfter != null && !createdAfter.isBlank()) query.append("created:>=").append(createdAfter);

        SearchResponse response = githubClient.searchRepositories(query.toString().trim(), page, perPage);

        List<Repository> items = response.getItems();
        if (items == null || items.isEmpty()) {
            String msg = "No repositories found for the given criteria.";
            log.info(msg);
            return new ScoredRepositoryResponse(msg, List.of());
        }

        List<ScoredRepository> scored = items.stream()
                .map(this::toScoredRepo)
                .sorted(Comparator.comparingDouble(ScoredRepository::getScore).reversed())
                .toList();

        return new ScoredRepositoryResponse("Success", scored);
    }

    private double calculatePopularity(Repository repo) {
        int stars = repo.getStargazersCount();
        int forks = repo.getForksCount();
        String pushedAt = repo.getUpdatedAt();

        long daysSincePush = 0;
        if (pushedAt != null) {
            Instant pushedInstant = Instant.parse(pushedAt);
            daysSincePush = Duration.between(pushedInstant, Instant.now()).toDays();
        }

        double recency = 1.0 / (1 + daysSincePush);

        double denominator = stars + forks + 1000.0; // to normalize the scores
        double starsNorm = stars / denominator;
        double forksNorm = forks / denominator;

        double score = (starsNorm * 50) + (forksNorm * 30) + (recency * 20);
        return Math.round(score * 100.0) / 100.0;
    }

    private ScoredRepository toScoredRepo(Repository repo) {
        double score = calculatePopularity(repo);
        return ScoredRepository.builder()
            .id(repo.getId())
            .name(repo.getName())
            .fullName(repo.getFullName())
            .htmlUrl(repo.getHtmlUrl())
            .description(repo.getDescription())
            .language(repo.getLanguage())
            .stars(repo.getStargazersCount())
            .forks(repo.getForksCount())
            .score(score)
            .updatedAt(repo.getUpdatedAt())
            .createdAt(repo.getCreatedAt())
            .build();
    }
}
