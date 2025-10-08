package com.application.github.scoring;

import com.application.github.scoring.model.SearchResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@Slf4j
public class GithubClient {

    private final RestTemplate restTemplate;

    private final String baseUrl;

    @Value("${app.github.token:}")
    private String githubToken;

    public GithubClient(RestTemplate restTemplate, @Value("${app.github.base-url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    @Cacheable(value = "githubSearchCache", key = "#query + '-' + #page + '-' + #perPage")
    public SearchResponse searchRepositories(String query, int page, int perPage) {
        log.info("Fetching data from GitHub API for query={}, page={}, perPage={}", query, page, perPage);
        String url = baseUrl + "/search/repositories"
                + "?q=" + query.replace(" ", "+")
                + "&sort=stars"
                + "&order=desc"
                + "&page=" + page
                + "&per_page=" + perPage;

        log.info("Requesting GitHub API: {}", url);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Accept", "application/json");

        if (githubToken != null && !githubToken.isBlank()) {
            headers.set("Authorization", "Bearer " + githubToken);
        }

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<SearchResponse> response =
                restTemplate.exchange(url, HttpMethod.GET, entity, SearchResponse.class);

        return response.getBody();
    }
}
