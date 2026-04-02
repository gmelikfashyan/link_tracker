package backend.academy.linktracker.scrapper.services;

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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class LinkService {
    private final ChatService chatService;
    private final SubscriptionCleanupService subscriptionCleanupService;
    private final LinkRepository linkRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionMapper subscriptionMapper;

    public ListLinksResponse getAllLinks(Long tgChatId, List<String> tags) {
        if(!chatService.isChatExists(tgChatId)) throw new ChatNotFoundException(tgChatId);
        List<LinkResponse> listResponse;
        if (tags == null || tags.isEmpty()) {
            listResponse = subscriptionRepository.findAllByChatId(tgChatId)
                .stream()
                .map(subscriptionMapper::toLinkResponse)
                .toList();
        }
        else {
            listResponse = subscriptionRepository.findAllByChatIdAndTagsIn(tgChatId, tags)
                .stream()
                .map(subscriptionMapper::toLinkResponse)
                .toList();
        }

        return new ListLinksResponse(listResponse, listResponse.size());
    }

    public LinkResponse addLinkTracking(Long tgChatId, AddLinkRequest addLinkRequest) {
        Chat chat = chatService.getChatOrThrow(tgChatId);
        Link link;
        String uri = addLinkRequest.link();
        if (subscriptionRepository.existsByChatIdAndLinkUrl(tgChatId, uri))
            throw new LinkAlreadyTrackedException(uri, tgChatId);
        if (!linkRepository.existsByUrl(uri)) {
            link = new Link(uri);
            linkRepository.save(link);
        }
        else {
            link = linkRepository.findByUrl(uri).get();
        }
        Subscription subscription = new  Subscription(chat, link, addLinkRequest.tags());
        subscriptionRepository.save(subscription);
        return subscriptionMapper.toLinkResponse(subscription);
    }

    public LinkResponse removeLinkTracking(Long tgChatId, RemoveLinkRequest removeLinkRequest) {
        String url = removeLinkRequest.link();
        Subscription subscription = subscriptionRepository.findByChatIdAndLinkUrl(tgChatId, url).orElseThrow(
            () -> new TrackingNotFoundException(url,  tgChatId)
        );
        subscriptionCleanupService.removeLinkTracking(subscription);
        return subscriptionMapper.toLinkResponse(subscription);
    }
}
