package backend.academy.linktracker.scrapper.controllers;

import static net.logstash.logback.argument.StructuredArguments.kv;

import backend.academy.linktracker.scrapper.DTO.AddLinkRequest;
import backend.academy.linktracker.scrapper.DTO.LinkResponse;
import backend.academy.linktracker.scrapper.DTO.ListLinksResponse;
import backend.academy.linktracker.scrapper.DTO.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.services.LinkService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.internal.annotation.SuppressFBWarnings;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@SuppressFBWarnings("SLF4J_PLACE_HOLDER_MISMATCH")
@RequiredArgsConstructor
@RestController
@RequestMapping("/links")
public class LinkController {

    private final LinkService linkService;

    @GetMapping
    public ResponseEntity<ListLinksResponse> getAllLinks(
            @RequestHeader("Tg-Chat-Id") Long tgChatId, @RequestParam(required = false) List<String> tags) {
        log.info("Received request to get all links", kv("chat_id", tgChatId), kv("tags", tags));
        ListLinksResponse response = linkService.getAllLinks(tgChatId, tags);
        return ResponseEntity.ok().body(response);
    }

    @PostMapping
    public ResponseEntity<LinkResponse> addLink(
            @RequestHeader("Tg-Chat-Id") Long tgChatId, @Valid @RequestBody AddLinkRequest addLinkRequest) {
        log.info("Received request to add link", kv("chat_id", tgChatId), kv("url", addLinkRequest.link()));
        LinkResponse response = linkService.addLinkTracking(tgChatId, addLinkRequest);
        return ResponseEntity.ok().body(response);
    }

    @DeleteMapping
    public ResponseEntity<LinkResponse> removeLink(
            @RequestHeader("Tg-Chat-Id") Long tgChatId, @RequestBody RemoveLinkRequest removeLinkRequest) {
        log.info("Received request to remove link", kv("chat_id", tgChatId), kv("url", removeLinkRequest.link()));
        LinkResponse response = linkService.removeLinkTracking(tgChatId, removeLinkRequest);
        return ResponseEntity.ok().body(response);
    }
}
