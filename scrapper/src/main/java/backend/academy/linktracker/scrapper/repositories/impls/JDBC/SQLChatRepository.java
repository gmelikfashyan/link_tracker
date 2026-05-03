package backend.academy.linktracker.scrapper.repositories.impls.JDBC;

import backend.academy.linktracker.scrapper.models.Chat;
import backend.academy.linktracker.scrapper.repositories.ChatRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
@ConditionalOnProperty(name = "spring.access-type", havingValue = "SQL")
public class SQLChatRepository implements ChatRepository {
    private final JdbcClient jdbcClient;

    @Override
    public Chat save(Chat chat) {
        jdbcClient
                .sql("INSERT INTO chats (chat_id, first_name) VALUES (:chatId, :firstName)")
                .paramSource(chat)
                .update();
        return chat;
    }

    @Override
    public boolean existsById(Long id) {
        return jdbcClient
                .sql("SELECT EXISTS(SELECT 1 FROM chats WHERE chat_id = :id)")
                .param("id", id)
                .query(Boolean.class)
                .single();
    }

    @Override
    public void deleteById(Long id) {
        jdbcClient.sql("DELETE FROM chats WHERE chat_id = :id").param("id", id).update();
    }

    @Override
    public Optional<Chat> findById(Long id) {
        return jdbcClient
                .sql("SELECT * FROM chats WHERE chat_id = :id")
                .param("id", id)
                .query(Chat.class)
                .optional();
    }

    @Override
    public void delete(Chat chat) {
        deleteById(chat.getChatId());
    }
}
