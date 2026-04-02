package backend.academy.linktracker.scrapper.services;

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
public class SubscriptionCleanupService {
    private final SubscriptionRepository subscriptionRepository;
    private final LinkRepository linkRepository;

    public void removeAllLinkTrackingByChat(Long tgChatId) {
        List<Subscription> subscriptions = subscriptionRepository.findAllByChatId(tgChatId);
        for (Subscription subscription : subscriptions) {
            removeLinkTracking(subscription);
        }
    }

    public void removeLinkTracking(Subscription subscription) {

        subscriptionRepository.delete(subscription);
        if (!subscriptionRepository.existsByLinkUrl(subscription.getLink().getUrl())) {
            Optional<Link> link = linkRepository.findByUrl(subscription.getLink().getUrl());
            link.ifPresent(linkRepository::delete);
        }
    }
}
