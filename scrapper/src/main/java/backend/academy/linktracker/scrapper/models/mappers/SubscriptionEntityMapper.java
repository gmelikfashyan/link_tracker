package backend.academy.linktracker.scrapper.models.mappers;

import backend.academy.linktracker.scrapper.models.Chat;
import backend.academy.linktracker.scrapper.models.Link;
import backend.academy.linktracker.scrapper.models.Subscription;
import backend.academy.linktracker.scrapper.models.entities.ChatEntity;
import backend.academy.linktracker.scrapper.models.entities.LinkEntity;
import backend.academy.linktracker.scrapper.models.entities.SubscriptionEntity;
import backend.academy.linktracker.scrapper.models.projections.SubscriptionProjection;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SubscriptionEntityMapper {
    private final ChatMapper chatMapper;
    private final LinkMapper linkMapper;

    public SubscriptionEntity toEntity(Subscription subscription, ChatEntity chatEntity, LinkEntity linkEntity) {
        var subscriptionEntity = new SubscriptionEntity();
        subscriptionEntity.setChat(chatEntity);
        subscriptionEntity.setLink(linkEntity);
        subscriptionEntity.setTags(subscription.getTags());
        return subscriptionEntity;
    }

    public Subscription toDomain(SubscriptionEntity subscriptionEntity) {
        return new Subscription(
                chatMapper.toDomain(subscriptionEntity.getChat()),
                linkMapper.toDomain(subscriptionEntity.getLink()),
                subscriptionEntity.getTags());
    }

    public Subscription toDomainFromProjection(SubscriptionProjection projection) {
        var chat = new Chat(projection.getChatId(), projection.getFirstName());
        var link = new Link();
        link.setId(projection.getLinkId());
        link.setUrl(projection.getUrl());
        link.setLastUpdatedAt(
                projection.getLastUpdatedAt().atOffset(OffsetDateTime.now().getOffset()));
        var tags = Arrays.stream(projection.getTags()).toList();
        return new Subscription(chat, link, tags);
    }

    public List<Subscription> toListDomain(List<SubscriptionEntity> entityList) {
        return entityList.stream().map(this::toDomain).toList();
    }

    public List<Subscription> toListDomainFromProjection(List<SubscriptionProjection> projectionList) {
        return projectionList.stream().map(this::toDomainFromProjection).toList();
    }
}
