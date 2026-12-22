package com.assessment.service;

import com.assessment.exception.*;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Service
public class AuthorHistoryService {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    @Value("${author-history.base-url}")
    private String baseUrl;

    @Value("${author-history.request-timeout}")
    private Duration requestTimeout;

    public AuthorHistoryService() {
        this.httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        this.objectMapper = new ObjectMapper();
    }


    public List<String> getAuthorHistory(String author) throws IOException, InterruptedException {
        List<String> history = new ArrayList();
        if (author == null || author.isBlank()) {
            return history;
        }

        String encodedAuthor = URLEncoder.encode(author, StandardCharsets.UTF_8);
        fetchAuthorInformation(encodedAuthor, history);
        fetchArticles(encodedAuthor, history);
        return history;

    }


    private void fetchArticles(String author, List<String> history) throws IOException, InterruptedException {
        int page = 1;
        int totalPages;

        do {
            String url = baseUrl + "articles?author=" + author + "&page=" + page;
            JsonNode response = fetchData(url);
            totalPages = response.path("total_pages").asInt();

            for (JsonNode article : response.path("data")) {
                String title = extractTitle(article);

                if (!title.isBlank()) {
                    history.add(title);
                }
            }
            page++;
        } while (page <= totalPages);

    }


    private String extractTitle(JsonNode article) {
        if (article != null && article.isObject() == false) {
            return "";
        }
        JsonNode jsonTitle = article.path("title");
        String title = jsonTitle.isTextual() ? jsonTitle.asText() : "";
        if (title.isBlank()) {
            jsonTitle = article.path("story_title");
            title = jsonTitle.isTextual() ? jsonTitle.asText() : "";
        }

        return title;
    }

    private void fetchAuthorInformation(String author, List<String> history) throws IOException, InterruptedException {
        int page = 1;
        int totalPages;

        do {
            String url = baseUrl + "article_users?username=" + author + "&page=" + page;
            JsonNode response = fetchData(url);
            totalPages = response.path("total_pages").asInt();
            for (JsonNode article : response.path("data")) {
                JsonNode jsonTitle = article.path("about");
                String about = jsonTitle.isTextual() ? jsonTitle.asText() : "";
                if (!about.isBlank()) {
                    history.add(about);
                }
            }
            page++;

        } while (page <= totalPages);

    }

    private JsonNode fetchData(String url) throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).timeout(this.requestTimeout)
                .header("Accept", "application/jos")
                .GET().build();

        HttpResponse<String> response;

        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (HttpTimeoutException httpTimeoutException) {
            throw new ApiTimeOutException("API request time out: " + url, httpTimeoutException);
        } catch (IOException ioException) {
            throw new ApiConnectionException("Unable to connect to API: " + url, ioException);
        }

        if (response.statusCode() != 200) {
            throw new ApiResponseException("API Request failed with status code:" + response.statusCode(), response.statusCode());
        }

        JsonNode result;

        try {
            result = objectMapper.readTree(response.body());
        } catch (JsonMappingException jsonMappingException) {
            throw new ApiParseException("Invalid Json Response from API:" + url, jsonMappingException);
        }
        validateResponse(result, url);

        return result;

    }


    private void validateResponse(JsonNode response, String url) {
        if (response != null && response.isObject() == false) {
            throw new ApiValidationException("Invalid API response structure:" + url);
        }

        JsonNode totalPages = response.path("total_pages");
        if (totalPages.asInt() < 0) {
            throw new ApiValidationException("Invalid or missing total_pages:" + url);
        }

    }

}
