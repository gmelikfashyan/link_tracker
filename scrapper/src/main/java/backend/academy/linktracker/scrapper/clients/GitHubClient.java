package backend.academy.linktracker.scrapper.clients;

import backend.academy.linktracker.scrapper.DTO.GitHubResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;
import java.util.Optional;

@Component
public class GitHubClient {
    private final RestClient restClient;

    public GitHubClient(@Qualifier("gitHubRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public GitHubResponse getLastChange(String link) {
        String[] parsedLink = link.split("/");
        String owner = parsedLink[parsedLink.length - 2];
        String repo = parsedLink[parsedLink.length - 1];
        return restClient.get()
            .uri("/repos/{owner}/{repo}", owner, repo)
            .retrieve()
            .onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
                throw new HttpClientErrorException(response.getStatusCode(), "Client error");
        })
            .onStatus(HttpStatusCode::is5xxServerError, (request, response) -> {
                throw new HttpServerErrorException(response.getStatusCode(), "Server error");
            })
            .body(GitHubResponse.class);
    }
}
