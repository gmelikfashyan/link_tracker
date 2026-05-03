package backend.academy.linktracker.scrapper.services;

import static net.logstash.logback.argument.StructuredArguments.kv;

import backend.academy.linktracker.scrapper.DTO.AddLinkRequest;
import backend.academy.linktracker.scrapper.DTO.LinkResponse;
import backend.academy.linktracker.scrapper.DTO.ListLinksResponse;
import backend.academy.linktracker.scrapper.DTO.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.exceptions.ChatNotFoundException;
import backend.academy.linktracker.scrapper.exceptions.LinkAlreadyTrackedException;
import backend.academy.linktracker.scrapper.exceptions.TrackingNotFoundException;
import backend.academy.linktracker.scrapper.mappers.SubscriptionMapper;
import backend.academy.linktracker.scrapper.models.Chat;
import backend.academy.linktracker.scrapper.models.Link;
import backend.academy.linktracker.scrapper.models.Subscription;
import backend.academy.linktracker.scrapper.repositories.LinkRepository;
import backend.academy.linktracker.scrapper.repositories.SubscriptionRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.internal.annotation.SuppressFBWarnings;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@SuppressFBWarnings("SLF4J_PLACE_HOLDER_MISMATCH")
@RequiredArgsConstructor
@Service
public class LinkService {
    private final ChatService chatService;
    private final SubscriptionCleanupService subscriptionCleanupService;
    private final LinkRepository linkRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionMapper subscriptionMapper;

    @Transactional(readOnly = true)
    public ListLinksResponse getAllLinks(Long tgChatId, List<String> tags) {
        if (!chatService.isChatExists(tgChatId)) {
            log.warn("Attempt to get links for non-existing chat", kv("chat_id", tgChatId));
            throw new ChatNotFoundException(tgChatId);
        }
        List<LinkResponse> listResponse;
        if (tags == null || tags.isEmpty()) {
            listResponse = subscriptionRepository.findAllByChatId(tgChatId).stream()
                    .map(subscriptionMapper::toLinkResponse)
                    .toList();
        } else {
            listResponse = subscriptionRepository.findAllByChatIdAndTagsIn(tgChatId, tags).stream()
                    .map(subscriptionMapper::toLinkResponse)
                    .toList();
        }

        return new ListLinksResponse(listResponse, listResponse.size());
    }

    @Transactional
    public LinkResponse addLinkTracking(Long tgChatId, AddLinkRequest addLinkRequest) {
        Chat chat = chatService.getChatOrThrow(tgChatId);
        Link link;
        String uri = addLinkRequest.link();
        if (subscriptionRepository.existsByChatIdAndLinkUrl(tgChatId, uri)) {
            log.warn("Attempt to track already tracked link", kv("chat_id", tgChatId), kv("url", uri));
            throw new LinkAlreadyTrackedException(uri, tgChatId);
        }
        if (!linkRepository.existsByUrl(uri)) {
            link = new Link(uri);
            link = linkRepository.save(link);
        } else {
            link = linkRepository.findByUrl(uri).orElseThrow();
        }
        Subscription subscription = new Subscription(chat, link, addLinkRequest.tags());
        subscriptionRepository.save(subscription);
        log.info("Link tracking added", kv("chat_id", tgChatId), kv("url", uri), kv("tags", addLinkRequest.tags()));
        return subscriptionMapper.toLinkResponse(subscription);
    }

    public LinkResponse removeLinkTracking(Long tgChatId, RemoveLinkRequest removeLinkRequest) {
        String url = removeLinkRequest.link();
        Subscription subscription = subscriptionRepository
                .findByChatIdAndLinkUrl(tgChatId, url)
                .orElseThrow(() -> new TrackingNotFoundException(url, tgChatId));
        subscriptionCleanupService.removeLinkTracking(subscription);
        log.info("Link tracking removed", kv("chat_id", tgChatId), kv("url", url));
        return subscriptionMapper.toLinkResponse(subscription);
    }
}
