package backend.academy.linktracker.scrapper.repositories.impls.JDBC;

import backend.academy.linktracker.scrapper.models.Chat;
import backend.academy.linktracker.scrapper.models.Link;
import backend.academy.linktracker.scrapper.models.Subscription;
import backend.academy.linktracker.scrapper.repositories.SubscriptionRepository;
import java.sql.Array;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
@ConditionalOnProperty(name = "spring.access-type", havingValue = "SQL")
public class SQLSubscriptionRepository implements SubscriptionRepository {
    private final JdbcClient jdbcClient;

    @Override
    public List<Subscription> findAllByChatId(Long tgChatId) {
        return jdbcClient.sql("""
SELECT s.chat_id, c.first_name, s.link_id, s.tags, l.url, l.last_updated_at
FROM subscriptions s
JOIN chats c ON s.chat_id=c.chat_id
JOIN links l ON s.link_id = l.id
WHERE s.chat_id = :chatId
""").param("chatId", tgChatId).query(this::mapRow).list();
    }

    @Override
    public List<Subscription> findAllByChatIdAndTagsIn(Long tgChatId, List<String> tags) {
        return jdbcClient
                .sql("""
SELECT s.chat_id, c.first_name, s.link_id, s.tags, l.url, l.last_updated_at
FROM subscriptions s
JOIN chats c ON s.chat_id=c.chat_id
JOIN links l ON s.link_id = l.id
WHERE s.chat_id = :chatId
AND s.tags && :tags::text[]
""")
                .param("chatId", tgChatId)
                .param("tags", tags.toArray(new String[0]))
                .query(this::mapRow)
                .list();
    }

    @Override
    public boolean existsByChatIdAndLinkUrl(Long tgChatId, String url) {
        return jdbcClient
                .sql("""
            SELECT EXISTS(
                SELECT 1
                FROM subscriptions s
                JOIN links l ON s.link_id = l.id
                WHERE s.chat_id = :chatId
                AND l.url = :url
            )
            """)
                .param("chatId", tgChatId)
                .param("url", url)
                .query(Boolean.class)
                .single();
    }

    @Override
    public Subscription save(Subscription subscription) {
        jdbcClient
                .sql("INSERT INTO subscriptions (chat_id, link_id, tags) VALUES (:chatId, :linkId, :tags::text[])")
                .param("chatId", subscription.getChat().getChatId())
                .param("linkId", subscription.getLink().getId())
                .param("tags", subscription.getTags().toArray(new String[0]))
                .update();
        return subscription;
    }

    @Override
    public void delete(Subscription subscription) {
        jdbcClient
                .sql("DELETE FROM subscriptions WHERE chat_id = :chatId AND link_id = :linkId")
                .param("chatId", subscription.getChat().getChatId())
                .param("linkId", subscription.getLink().getId())
                .update();
    }

    @Override
    public Optional<Subscription> findByChatIdAndLinkUrl(Long tgChatId, String url) {
        return jdbcClient
                .sql("""
SELECT s.chat_id, c.first_name, s.link_id, s.tags, l.url, l.last_updated_at
FROM subscriptions s
JOIN chats c ON s.chat_id=c.chat_id
JOIN links l ON s.link_id = l.id
WHERE s.chat_id = :chatId
AND l.url = :url
""")
                .param("chatId", tgChatId)
                .param("url", url)
                .query(this::mapRow)
                .optional();
    }

    @Override
    public boolean existsByLinkUrl(String url) {
        return jdbcClient.sql("""
            SELECT EXISTS(
                SELECT 1 FROM subscriptions s
                JOIN links l ON s.link_id = l.id
                WHERE l.url = :url
            )
            """).param("url", url).query(Boolean.class).single();
    }

    @Override
    public List<Long> findAllChatIdsByLink(Link link) {
        return jdbcClient
                .sql("SELECT chat_id FROM subscriptions WHERE link_id = :linkId")
                .param("linkId", link.getId())
                .query(Long.class)
                .list();
    }

    @SuppressWarnings("PMD.UnusedFormalParameter")
    private Subscription mapRow(ResultSet rs, int rowNum) throws SQLException {
        var chat = new Chat(rs.getLong("chat_id"), rs.getString("first_name"));
        var link = new Link(
                rs.getLong("link_id"), rs.getString("url"), rs.getObject("last_updated_at", OffsetDateTime.class));
        Array arr = rs.getArray("tags");
        List<String> tags =
                arr != null ? Arrays.stream((String[]) arr.getArray()).toList() : List.of();
        return new Subscription(chat, link, tags);
    }
}
