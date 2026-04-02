package backend.academy.linktracker.scrapper.clients;

import backend.academy.linktracker.scrapper.DTO.GitHubResponse;
import backend.academy.linktracker.scrapper.DTO.StackOverflowResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

@Component
public class StackOverflowClient {
    private final RestClient restClient;

    public StackOverflowClient(@Qualifier("stackoverflowRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public StackOverflowResponse getLastChange(String link) {
        return restClient.get()
            .uri(link)
            .retrieve()
            .onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
                throw new HttpClientErrorException(response.getStatusCode(), "Client error");
            })
            .onStatus(HttpStatusCode::is5xxServerError, (request, response) -> {
                throw new HttpServerErrorException(response.getStatusCode(), "Server error");
            })
            .body(StackOverflowResponse.class);
    }
}
