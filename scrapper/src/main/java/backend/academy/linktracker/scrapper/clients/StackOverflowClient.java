package backend.academy.linktracker.scrapper.clients;

import static net.logstash.logback.argument.StructuredArguments.kv;

import backend.academy.linktracker.scrapper.DTO.StackOverflowResponse;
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
public class StackOverflowClient {
    private final RestClient restClient;

    public StackOverflowClient(@Qualifier("stackoverflowRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public StackOverflowResponse getLastChange(String link) {
        return restClient
                .get()
                .uri(link)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
                    log.warn(
                            "StackOverflow client error",
                            kv("url", link),
                            kv("status", response.getStatusCode().value()));
                    throw new HttpClientErrorException(response.getStatusCode(), "Client error");
                })
                .onStatus(HttpStatusCode::is5xxServerError, (request, response) -> {
                    log.error(
                            "StackOverflow server error",
                            kv("url", link),
                            kv("status", response.getStatusCode().value()));
                    throw new HttpServerErrorException(response.getStatusCode(), "Server error");
                })
                .body(StackOverflowResponse.class);
    }
}
