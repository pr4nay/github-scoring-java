package com.application.github.scoring;

import com.application.github.scoring.model.Repository;
import com.application.github.scoring.model.ScoredRepository;
import com.application.github.scoring.model.ScoredRepositoryResponse;
import com.application.github.scoring.model.SearchResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.OffsetDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class RepositoryScoreServiceTest {

    @Mock
    private GithubClient githubClient;

    @InjectMocks
    private RepositoryScoreService service;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    private Repository mockRepository() {
        Repository repo = new Repository();
        repo.setId("test-repo");
        repo.setName("test-repo");
        repo.setFullName("user/test-repo");
        repo.setLanguage("Java");
        repo.setStargazersCount(100);
        repo.setForksCount(50);
        repo.setUpdatedAt(OffsetDateTime.now().minusDays(5).toString());
        repo.setCreatedAt(OffsetDateTime.now().minusDays(30).toString());

        return repo;
    }

    @Test
    void testSearchAndScoreValidResults() {
        SearchResponse response = new SearchResponse();
        response.setItems(List.of(mockRepository()));

        when(githubClient.searchRepositories(anyString(), anyInt(), anyInt()))
                .thenReturn(response);

        ScoredRepositoryResponse result =
                service.searchAndScore("Java", "2023-01-01", 1, 50);

        assertNotNull(result);
        assertTrue(!result.getResults().isEmpty());

        ScoredRepository scored = result.getResults().get(0);
        assertEquals("test-repo", scored.getName());
        assertTrue(scored.getScore() > 0);

        verify(githubClient, times(1)).searchRepositories(anyString(), anyInt(), anyInt());
    }

    @Test
    void testSearchAndScorePageLimitExceeded() {
        ScoredRepositoryResponse result =
                service.searchAndScore("Java", "2023-01-01", 15, 100);

        assertNotNull(result);
        assertEquals(0, result.getResults().size());
        assertTrue(result.getMessage().contains("1000 results"));
    }

    @Test
    void testSearchAndScoreEmptyResponse() {
        SearchResponse response = new SearchResponse();
        response.setItems(List.of());

        when(githubClient.searchRepositories(anyString(), anyInt(), anyInt()))
                .thenReturn(response);

        ScoredRepositoryResponse result =
                service.searchAndScore("Python", "2023-01-01", 1, 50);

        assertNotNull(result);
        assertTrue(result.getResults().isEmpty());
    }
}
