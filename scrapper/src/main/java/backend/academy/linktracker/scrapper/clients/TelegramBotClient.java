package backend.academy.linktracker.scrapper.clients;

import backend.academy.linktracker.scrapper.DTO.LinkUpdateDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
public class TelegramBotClient {
    private final RestClient restClient;

    public TelegramBotClient(@Qualifier("telegramBotRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public void postLinkUpdate(LinkUpdateDTO linkUpdateDTO) {
        restClient.post()
            .uri("/updates")
            .body(linkUpdateDTO)
            .retrieve()
            .onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
                throw new HttpClientErrorException(response.getStatusCode(), "Client error");})
            .onStatus(HttpStatusCode::is5xxServerError, (request, response) -> {
                log.error("Telegram bot error: status={}, body={}",
                    response.getStatusCode(), response.getBody().read());
                throw new HttpServerErrorException(response.getStatusCode(), "Server error");
            })
            .toBodilessEntity();
    }
}
