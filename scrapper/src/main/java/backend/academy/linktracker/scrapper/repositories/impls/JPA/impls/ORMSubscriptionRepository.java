package backend.academy.linktracker.scrapper.repositories.impls.JPA.impls;

import backend.academy.linktracker.scrapper.models.Link;
import backend.academy.linktracker.scrapper.models.Subscription;
import backend.academy.linktracker.scrapper.models.entities.SubscriptionId;
import backend.academy.linktracker.scrapper.models.mappers.SubscriptionEntityMapper;
import backend.academy.linktracker.scrapper.repositories.SubscriptionRepository;
import backend.academy.linktracker.scrapper.repositories.impls.JPA.JpaChatRepository;
import backend.academy.linktracker.scrapper.repositories.impls.JPA.JpaLinkRepository;
import backend.academy.linktracker.scrapper.repositories.impls.JPA.JpaSubscriptionRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
@ConditionalOnProperty(name = "spring.access-type", havingValue = "ORM")
public class ORMSubscriptionRepository implements SubscriptionRepository {
    private final JpaSubscriptionRepository repository;
    private final JpaChatRepository chatRepository;
    private final JpaLinkRepository linkRepository;
    private final SubscriptionEntityMapper mapper;

    @Override
    public List<Subscription> findAllByChatId(Long tgChatId) {
        return mapper.toListDomain(repository.findAllById_ChatId(tgChatId));
    }

    @Override
    public List<Subscription> findAllByChatIdAndTagsIn(Long tgChatId, List<String> tags) {
        return mapper.toListDomainFromProjection(
                repository.findAllByChatIdAndTagsIn(tgChatId, tags.toArray(new String[0])));
    }

    @Override
    public boolean existsByChatIdAndLinkUrl(Long tgChatId, String url) {
        return repository.existsById_ChatIdAndLinkUrl(tgChatId, url);
    }

    @Override
    public Subscription save(Subscription subscription) {
        var chatEntity = chatRepository.getReferenceById(subscription.getChat().getChatId());
        var linkEntity = linkRepository.getReferenceById(subscription.getLink().getId());
        var entity = mapper.toEntity(subscription, chatEntity, linkEntity);
        repository.save(entity);
        return mapper.toDomain(entity);
    }

    @Override
    public void delete(Subscription subscription) {
        var subscriptionId = new SubscriptionId();
        subscriptionId.setChatId(subscription.getChat().getChatId());
        subscriptionId.setLinkId(subscription.getLink().getId());
        repository.deleteById(subscriptionId);
    }

    @Override
    public Optional<Subscription> findByChatIdAndLinkUrl(Long tgChatId, String url) {
        return repository.findByChatIdAndLinkUrl(tgChatId, url).map(mapper::toDomain);
    }

    @Override
    public boolean existsByLinkUrl(String url) {
        return repository.existsByLinkUrl(url);
    }

    @Override
    public List<Long> findAllChatIdsByLink(Link link) {
        return repository.findAllChatIdsByLinkId(link.getId());
    }
}
