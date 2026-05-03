package backend.academy.linktracker.scrapper.repositories;

import backend.academy.linktracker.scrapper.models.Link;
import backend.academy.linktracker.scrapper.models.Subscription;
import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository {
    List<Subscription> findAllByChatId(Long tgChatId);

    List<Subscription> findAllByChatIdAndTagsIn(Long tgChatId, List<String> tags);

    boolean existsByChatIdAndLinkUrl(Long tgChatId, String url);

    Subscription save(Subscription subscription);

    void delete(Subscription subscription);

    Optional<Subscription> findByChatIdAndLinkUrl(Long tgChatId, String url);

    boolean existsByLinkUrl(String url);

    List<Long> findAllChatIdsByLink(Link link);
}
