package backend.academy.linktracker.scrapper.repositories.impls.JPA;

import backend.academy.linktracker.scrapper.models.entities.SubscriptionEntity;
import backend.academy.linktracker.scrapper.models.entities.SubscriptionId;
import backend.academy.linktracker.scrapper.models.projections.SubscriptionProjection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaSubscriptionRepository extends JpaRepository<SubscriptionEntity, SubscriptionId> {

    @Query("SELECT s FROM SubscriptionEntity s JOIN FETCH s.link WHERE s.id.chatId = :id")
    List<SubscriptionEntity> findAllById_ChatId(@Param("id") Long id);

    @Query(value = """
SELECT s.chat_id, c.first_name, s.link_id, s.tags, l.url, l.last_updated_at
FROM subscriptions AS s
JOIN chats c ON s.chat_id = c.chat_id
JOIN links l ON s.link_id = l.id
WHERE s.chat_id = :chatId
AND s.tags && CAST(:tags AS text[])
""", nativeQuery = true)
    List<SubscriptionProjection> findAllByChatIdAndTagsIn(@Param("chatId") Long chatId, @Param("tags") String[] tags);

    boolean existsById_ChatIdAndLinkUrl(Long id, String url);

    @Query("SELECT s FROM SubscriptionEntity s JOIN FETCH s.link WHERE s.id.chatId = :chatId AND s.link.url = :url")
    Optional<SubscriptionEntity> findByChatIdAndLinkUrl(@Param("chatId") Long id, @Param("url") String url);

    boolean existsByLinkUrl(String url);

    @Query("SELECT s.id.chatId FROM SubscriptionEntity s WHERE s.link.id = :id")
    List<Long> findAllChatIdsByLinkId(@Param("id") Long id);
}
