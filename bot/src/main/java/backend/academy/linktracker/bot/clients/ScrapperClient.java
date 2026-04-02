package backend.academy.linktracker.bot.clients;

import backend.academy.linktracker.bot.DTO.AddLinkRequest;
import backend.academy.linktracker.bot.DTO.ApiErrorResponse;
import backend.academy.linktracker.bot.DTO.LinkResponse;
import backend.academy.linktracker.bot.DTO.ListLinksResponse;
import backend.academy.linktracker.bot.DTO.RemoveLinkRequest;
import backend.academy.linktracker.bot.command.exception.ScrapperApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Component
public class ScrapperClient {
    private final RestClient restClient;

    public void registerChat(Long chatId) {
        restClient.post()
            .uri("/tg-chat/{chatId}", chatId)
            .retrieve()
            .onStatus(HttpStatusCode::isError, (request, response) -> {
                throw new ScrapperApiException(toApiErrorResponse(response));
            })
            .toBodilessEntity();
    }

    public void removeChat(Long chatId) {
        restClient.delete()
            .uri("/tg-chat/{chatId}", chatId)
            .retrieve()
            .onStatus(HttpStatusCode::isError, (request, response) -> {
                throw new ScrapperApiException(toApiErrorResponse(response));
            })
            .toBodilessEntity();
    }

    public ListLinksResponse getAllLinks(Long tgChatId, List<String> tags) {
        return restClient.get()
            .uri(uriBuilder -> uriBuilder
                .path("/links")
                .queryParamIfPresent("tag", Optional.ofNullable(
                    tags != null && !tags.isEmpty() ? tags : null
                ))
                .build()
            )
            .header("Tg-Chat-Id", tgChatId.toString())
            .retrieve()
            .onStatus(HttpStatusCode::isError, (request, response) -> {
                throw new ScrapperApiException(toApiErrorResponse(response));
            })
            .body(ListLinksResponse.class);
    }

    public LinkResponse addLink(Long tgChatId, AddLinkRequest addLinkRequest) {
        return restClient.post()
            .uri("/links")
            .header("Tg-Chat-Id", tgChatId.toString())
            .body(addLinkRequest)
            .retrieve()
            .onStatus(HttpStatusCode::isError, (request, response) -> {
                throw new ScrapperApiException(toApiErrorResponse(response));
            })
            .body(LinkResponse.class);
    }

    public LinkResponse removeLink(Long tgChatId, RemoveLinkRequest removeLinkRequest) {
        return restClient.method(HttpMethod.DELETE)
            .uri("/links")
            .header("Tg-Chat-Id", tgChatId.toString())
            .body(removeLinkRequest)
            .retrieve()
            .onStatus(HttpStatusCode::isError, (request, response) -> {
                throw new ScrapperApiException(toApiErrorResponse(response));
            })
            .body(LinkResponse.class);
    }

    private ApiErrorResponse toApiErrorResponse(ClientHttpResponse response) throws IOException {
        return new ObjectMapper().readValue(response.getBody(), ApiErrorResponse.class);
    }
}
