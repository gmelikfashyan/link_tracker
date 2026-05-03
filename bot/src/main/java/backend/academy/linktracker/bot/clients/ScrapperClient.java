package backend.academy.linktracker.bot.clients;

import static net.logstash.logback.argument.StructuredArguments.kv;

import backend.academy.linktracker.bot.DTO.AddLinkRequest;
import backend.academy.linktracker.bot.DTO.ApiErrorResponse;
import backend.academy.linktracker.bot.DTO.LinkResponse;
import backend.academy.linktracker.bot.DTO.ListLinksResponse;
import backend.academy.linktracker.bot.DTO.RemoveLinkRequest;
import backend.academy.linktracker.bot.command.exception.ScrapperApiException;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.internal.annotation.SuppressFBWarnings;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@SuppressFBWarnings("SLF4J_PLACE_HOLDER_MISMATCH")
@RequiredArgsConstructor
@Component
public class ScrapperClient {
    private final RestClient restClient;

    public void registerChat(Long chatId) {
        restClient
                .post()
                .uri("/tg-chat/{chatId}", chatId)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    log.error(
                            "Scrapper API error on registerChat",
                            kv("chat_id", chatId),
                            kv("status", response.getStatusCode().value()));
                    throw new ScrapperApiException(toApiErrorResponse(response));
                })
                .toBodilessEntity();
    }

    public void removeChat(Long chatId) {
        restClient
                .delete()
                .uri("/tg-chat/{chatId}", chatId)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    log.error(
                            "Scrapper API error on removeChat",
                            kv("chat_id", chatId),
                            kv("status", response.getStatusCode().value()));
                    throw new ScrapperApiException(toApiErrorResponse(response));
                })
                .toBodilessEntity();
    }

    public ListLinksResponse getAllLinks(Long tgChatId, List<String> tags) {
        return restClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/links")
                        .queryParamIfPresent("tags", Optional.ofNullable(tags != null && !tags.isEmpty() ? tags : null))
                        .build())
                .header("Tg-Chat-Id", tgChatId.toString())
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    log.error(
                            "Scrapper API error on getAllLinks",
                            kv("chat_id", tgChatId),
                            kv("status", response.getStatusCode().value()));
                    throw new ScrapperApiException(toApiErrorResponse(response));
                })
                .body(ListLinksResponse.class);
    }

    public LinkResponse addLink(Long tgChatId, AddLinkRequest addLinkRequest) {
        return restClient
                .post()
                .uri("/links")
                .header("Tg-Chat-Id", tgChatId.toString())
                .body(addLinkRequest)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    log.error(
                            "Scrapper API error on addLink",
                            kv("chat_id", tgChatId),
                            kv("url", addLinkRequest.link()),
                            kv("status", response.getStatusCode().value()));
                    throw new ScrapperApiException(toApiErrorResponse(response));
                })
                .body(LinkResponse.class);
    }

    public LinkResponse removeLink(Long tgChatId, RemoveLinkRequest removeLinkRequest) {
        return restClient
                .method(HttpMethod.DELETE)
                .uri("/links")
                .header("Tg-Chat-Id", tgChatId.toString())
                .body(removeLinkRequest)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    log.error(
                            "Scrapper API error on removeLink",
                            kv("chat_id", tgChatId),
                            kv("url", removeLinkRequest.link()),
                            kv("status", response.getStatusCode().value()));
                    throw new ScrapperApiException(toApiErrorResponse(response));
                })
                .body(LinkResponse.class);
    }

    private ApiErrorResponse toApiErrorResponse(ClientHttpResponse response) throws IOException {
        return new ObjectMapper().readValue(response.getBody(), ApiErrorResponse.class);
    }
}
