package backend.academy.linktracker.scrapper.repositories.impls.InMemory;

import backend.academy.linktracker.scrapper.models.Link;
import backend.academy.linktracker.scrapper.models.Subscription;
import backend.academy.linktracker.scrapper.repositories.SubscriptionRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@Getter
@Setter
@ConditionalOnProperty(name = "spring.access-type", havingValue = "InMemory")
public class InMemorySubscriptionRepository implements SubscriptionRepository {
    List<Subscription> subscriptions = new ArrayList<>();

    @Override
    public List<Subscription> findAllByChatId(Long tgChatId) {
        return subscriptions.stream()
                .filter(subscription -> Objects.equals(subscription.getChat().getChatId(), tgChatId))
                .toList();
    }

    @Override
    public List<Subscription> findAllByChatIdAndTagsIn(Long tgChatId, List<String> tags) {
        return subscriptions.stream()
                .filter(subscription -> Objects.equals(subscription.getChat().getChatId(), tgChatId)
                        && subscription.getTags().stream().anyMatch(tags::contains))
                .toList();
    }

    @Override
    public boolean existsByChatIdAndLinkUrl(Long tgChatId, String url) {
        return subscriptions.stream()
                .anyMatch(subscription -> Objects.equals(subscription.getChat().getChatId(), tgChatId)
                        && subscription.getLink().getUrl().equals(url));
    }

    @Override
    public Subscription save(Subscription subscription) {
        subscriptions.add(subscription);
        return subscriptions.getLast();
    }

    @Override
    public void delete(Subscription subscription) {
        subscriptions.remove(subscription);
    }

    @Override
    public Optional<Subscription> findByChatIdAndLinkUrl(Long tgChatId, String url) {
        return subscriptions.stream()
                .filter(subscription -> Objects.equals(subscription.getChat().getChatId(), tgChatId)
                        && Objects.equals(subscription.getLink().getUrl(), url))
                .findFirst();
    }

    @Override
    public boolean existsByLinkUrl(String url) {
        return subscriptions.stream()
                .anyMatch(subscription -> Objects.equals(subscription.getLink().getUrl(), url));
    }

    @Override
    public List<Long> findAllChatIdsByLink(Link link) {
        return subscriptions.stream()
                .filter(subscription -> Objects.equals(subscription.getLink(), link))
                .map(subscription -> subscription.getChat().getChatId())
                .toList();
    }
}
