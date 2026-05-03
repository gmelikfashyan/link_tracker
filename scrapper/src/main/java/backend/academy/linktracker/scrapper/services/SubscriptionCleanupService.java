package backend.academy.linktracker.scrapper.services;

import static net.logstash.logback.argument.StructuredArguments.kv;

import backend.academy.linktracker.scrapper.models.Link;
import backend.academy.linktracker.scrapper.models.Subscription;
import backend.academy.linktracker.scrapper.repositories.LinkRepository;
import backend.academy.linktracker.scrapper.repositories.SubscriptionRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.internal.annotation.SuppressFBWarnings;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@SuppressFBWarnings("SLF4J_PLACE_HOLDER_MISMATCH")
@RequiredArgsConstructor
@Service
public class SubscriptionCleanupService {
    private final SubscriptionRepository subscriptionRepository;
    private final LinkRepository linkRepository;

    @Transactional
    public void removeAllLinkTrackingByChat(Long tgChatId) {
        List<Subscription> subscriptions = subscriptionRepository.findAllByChatId(tgChatId);
        log.info(
                "Removing all link trackings for chat",
                kv("chat_id", tgChatId),
                kv("subscriptions_count", subscriptions.size()));
        for (Subscription subscription : subscriptions) {
            removeLinkTracking(subscription);
        }
    }

    @Transactional
    public void removeLinkTracking(Subscription subscription) {

        subscriptionRepository.delete(subscription);
        if (!subscriptionRepository.existsByLinkUrl(subscription.getLink().getUrl())) {
            Optional<Link> link =
                    linkRepository.findByUrl(subscription.getLink().getUrl());
            link.ifPresent(linkRepository::delete);
        }
    }
}
