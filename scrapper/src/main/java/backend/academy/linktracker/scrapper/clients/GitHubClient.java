package backend.academy.linktracker.scrapper.clients;

import static net.logstash.logback.argument.StructuredArguments.kv;

import backend.academy.linktracker.scrapper.DTO.GitHubResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.internal.annotation.SuppressFBWarnings;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

@Slf4j
@SuppressFBWarnings("SLF4J_PLACE_HOLDER_MISMATCH")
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
        return restClient
                .get()
                .uri("/repos/{owner}/{repo}", owner, repo)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
                    log.warn(
                            "GitHub client error",
                            kv("owner", owner),
                            kv("repo", repo),
                            kv("status", response.getStatusCode().value()));
                    throw new HttpClientErrorException(response.getStatusCode(), "Client error");
                })
                .onStatus(HttpStatusCode::is5xxServerError, (request, response) -> {
                    log.error(
                            "GitHub server error",
                            kv("owner", owner),
                            kv("repo", repo),
                            kv("status", response.getStatusCode().value()));
                    throw new HttpServerErrorException(response.getStatusCode(), "Server error");
                })
                .body(GitHubResponse.class);
    }
}
