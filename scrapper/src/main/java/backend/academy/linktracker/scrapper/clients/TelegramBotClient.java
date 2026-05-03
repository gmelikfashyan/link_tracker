package backend.academy.linktracker.scrapper.clients;

import static net.logstash.logback.argument.StructuredArguments.kv;

import backend.academy.linktracker.scrapper.DTO.LinkUpdateDTO;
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
public class TelegramBotClient {
    private final RestClient restClient;

    public TelegramBotClient(@Qualifier("telegramBotRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public void postLinkUpdate(LinkUpdateDTO linkUpdateDTO) {
        restClient
                .post()
                .uri("/updates")
                .body(linkUpdateDTO)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
                    log.warn(
                            "Telegram bot client error",
                            kv("link_id", linkUpdateDTO.id()),
                            kv("url", linkUpdateDTO.url()),
                            kv("status", response.getStatusCode().value()));
                    throw new HttpClientErrorException(response.getStatusCode(), "Client error");
                })
                .onStatus(HttpStatusCode::is5xxServerError, (request, response) -> {
                    log.error(
                            "Telegram bot server error",
                            kv("link_id", linkUpdateDTO.id()),
                            kv("url", linkUpdateDTO.url()),
                            kv("status", response.getStatusCode().value()),
                            kv("body", response.getBody().read()));
                    throw new HttpServerErrorException(response.getStatusCode(), "Server error");
                })
                .toBodilessEntity();
    }
}
