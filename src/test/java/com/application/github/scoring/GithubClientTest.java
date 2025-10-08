package com.application.github.scoring;

import com.application.github.scoring.model.SearchResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class GithubClientTest {

    private RestTemplate restTemplate;
    private GithubClient githubClient;

    @BeforeEach
    void setup() {
        restTemplate = mock(RestTemplate.class);
        githubClient = new GithubClient(restTemplate, "https://api.github.com");
    }

    @Test
    void testSearchRepositories() {
        SearchResponse mockResponse = new SearchResponse();
        ResponseEntity<SearchResponse> responseEntity = new ResponseEntity<>(mockResponse, HttpStatus.OK);

        when(restTemplate.exchange(
            anyString(),
            eq(HttpMethod.GET),
            any(HttpEntity.class),
            eq(SearchResponse.class)
        )).thenReturn(responseEntity);

        SearchResponse result = githubClient.searchRepositories("language:Java", 1, 10);

        assertNotNull(result);
        assertEquals(mockResponse, result);

        verify(restTemplate, times(1)).exchange(
            contains("https://api.github.com/search/repositories"),
            eq(HttpMethod.GET),
            any(HttpEntity.class),
            eq(SearchResponse.class)
        );
    }
}
