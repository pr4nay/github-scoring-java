# GitHub Repository Scorer

A Spring Boot application that fetches GitHub repositories for a given programming language and creation date, calculates a **popularity score**, and returns a paginated, sorted list via a REST API.

---

## Features

- Fetch repositories from GitHub using the official REST API.
- Compute a popularity score for each repository based on:
    - Stars
    - Forks
    - Recency of last push
- Sort repositories by popularity.
- Configurable parameters:
    - Programming language (`language`)
    - Creation date filter (`created_after`)
    - Pagination (`page` and `per_page`)
- In-memory caching (Caffeine) to reduce redundant API calls and improve performance.
- Modular and testable code, with unit tests covering service logic and API controller.

---

## Popularity Scoring

The popularity score is calculated as:
```
score = (normalized_stars * 50) + (normalized_forks * 30) + (recency_score * 20)
```
where:
- `normalized_stars = stars / (stars + forks + 1000)`
- `normalized_forks = forks / (stars + forks + 1000)`
- `recency_score = 1 / (1 + days_since_last_push)`

The score is rounded to 2 decimal places.

---

## API Endpoint

### GET `/api/v1/repos/score`

**Query Parameters**

| Parameter      | Type      | Default    | Description |
|----------------|-----------|------------|-------------|
| language       | string    | Java       | Programming language to filter repositories |
| created_after  | LocalDate | 2025-01-01 | Only repositories created after this date (`YYYY-MM-DD`) |
| page           | int       | 1          | Page number (≥1) |
| per_page       | int       | 50         | Number of repositories per page |

**Response Example**

```json
{
  "message": "Success",
  "results": [
    {
      "id": "test-repo",
      "name": "test-repo",
      "fullName": "user/test-repo",
      "htmlUrl": "https://github.com/user/test-repo",
      "description": "A sample repository",
      "language": "Java",
      "stars": 100,
      "forks": 50,
      "score": 45.67,
      "updatedAt": "2025-09-01T10:20:30Z",
      "createdAt": "2025-08-01T08:15:00Z"
    }
  ]
}
```

---

## Installation
### Requirements
- Java 17+
- Maven 3.8+
- GitHub Personal Access Token (optional, increases rate limits)

### Steps
```
# Clone the repository
git clone https://github.com/pr4nay/github-scoring-java
cd github-scoring

# Build the application
mvn clean install

# Run the application
mvn spring-boot:run
```

---

## Caching
- Implemented using Caffeine.
- Cache key: combination of (query, page, perPage).
- Cache TTL: 8 minutes (configurable in application.yaml).
- Reduces redundant GitHub API calls and improves response time.

---

## Testing
- Unit tests are implemented using JUnit 5 and Mockito.
- Service logic and caching behavior are tested.
- Run tests using:
```
mvn test
```

---

## Scalability & Performance
1. Modular Design:
  - Clear separation of API client, scoring service, and controller allows independent scaling and easier maintenance.
2. Caching:

  - Reduces repeated GitHub API calls for the same queries.
3. Pagination:
  - API supports page and per_page parameters to fetch results in manageable chunks.
4. Rate Limiting Awareness:
  - GitHub API limits to 1000 results per search query. The service handles page limits gracefully and logs warnings for requests beyond the allowed range.

---

## Some Good to Knows
1. GitHub API returns only the first 1000 results per query. To handle large datasets, split queries into smaller date ranges.
2. Popularity scores are computed only for fetched repositories. Repositories beyond the API limit are not considered.
3. Using a GitHub Personal Access Token increases API rate limits. Configure via environment variable:
```
export GITHUB_TOKEN=<your-token>
```

---

## Example Usage

### Request: 
```
http://localhost:8080/api/v1/repos/score?language=Java&created_after=2023-01-01&page=5&per_page=50
```

### Response:
```
{
  "message": "Success",
  "results": [
    {
      "id": "774897575",
      "name": "HUIZHI-ChargeOS-cloud",
      "fullName": "roinli/HUIZHI-ChargeOS-cloud",
      "htmlUrl": "https://github.com/roinli/HUIZHI-ChargeOS-cloud",
      "description": "⚡️慧知开源充电平台全套源码⚡️;⚡️完整业务流程⚡️； ①SpringCloud、MySQL、Netty、uniapp、云快充协议1.5  云快充协议1.6、互联互通协议、多租户、分时计费。 ②小程序、管理后台、多商户、模拟桩。 ③充电平台技术解决方案。",
      "language": "Java",
      "stars": 582,
      "forks": 300,
      "score": 40.24,
      "updatedAt": "2025-10-08T14:26:28Z",
      "createdAt": "2024-03-20T11:55:18Z"
    },
    {
      "id": "788544378",
      "name": "ruoyi-spring-boot-all",
      "fullName": "talkpoin/ruoyi-spring-boot-all",
      "htmlUrl": "https://github.com/talkpoin/ruoyi-spring-boot-all",
      "description": "芋道源码(无遮羞布版)",
      "language": "Java",
      "stars": 594,
      "forks": 198,
      "score": 39.89,
      "updatedAt": "2025-10-07T23:55:08Z",
      "createdAt": "2024-04-18T16:11:43Z"
    },
    {
      "id": "637119886",
      "name": "dslist-backend",
      "fullName": "devsuperior/dslist-backend",
      "htmlUrl": "https://github.com/devsuperior/dslist-backend",
      "description": null,
      "language": "Java",
      "stars": 543,
      "forks": 303,
      "score": 39.63,
      "updatedAt": "2025-10-08T14:22:15Z",
      "createdAt": "2023-05-06T15:11:56Z"
    },
    
    ...
    
    ...
```
---