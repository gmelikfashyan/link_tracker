package backend.academy.linktracker.scrapper.controllers;

import backend.academy.linktracker.scrapper.DTO.AddLinkRequest;
import backend.academy.linktracker.scrapper.DTO.LinkResponse;
import backend.academy.linktracker.scrapper.DTO.ListLinksResponse;
import backend.academy.linktracker.scrapper.DTO.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.services.LinkService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/links")
public class LinkController {

    private final LinkService linkService;

    @GetMapping
    public ResponseEntity<ListLinksResponse> getAllLinks(
        @RequestHeader("Tg-Chat-Id")  Long tgChatId,
        @RequestParam(required = false) List<String> tags
    ) {
        ListLinksResponse response = linkService.getAllLinks(tgChatId, tags);
        return ResponseEntity.ok().body(response);
    }

    @PostMapping
    public ResponseEntity<LinkResponse> addLink(
        @RequestHeader("Tg-Chat-Id") Long tgChatId,
        @RequestBody AddLinkRequest addLinkRequest) {
        LinkResponse response = linkService.addLinkTracking(tgChatId, addLinkRequest);
        return ResponseEntity.ok().body(response);
    }

    @DeleteMapping
    public ResponseEntity<LinkResponse> removeLink(
        @RequestHeader("Tg-Chat-Id") Long tgChatId,
        @RequestBody RemoveLinkRequest removeLinkRequest
    ) {
        LinkResponse response = linkService.removeLinkTracking(tgChatId, removeLinkRequest);
        return ResponseEntity.ok().body(response);
    }
}
