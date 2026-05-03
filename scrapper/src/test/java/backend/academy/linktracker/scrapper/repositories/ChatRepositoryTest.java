package backend.academy.linktracker.scrapper.repositories;

import static org.assertj.core.api.Assertions.assertThat;

import backend.academy.linktracker.scrapper.TestcontainersConfiguration;
import backend.academy.linktracker.scrapper.models.Chat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

@Import(TestcontainersConfiguration.class)
@Transactional
@TestPropertySource(properties = {"spring.jpa.hibernate.ddl-auto=none"})
public abstract class ChatRepositoryTest {
    protected abstract ChatRepository getRepository();

    private ChatRepository repository;
    static final Chat existingChat = new Chat(1L, "Gev");

    @BeforeEach
    void setUp() {
        repository = getRepository();
        repository.save(existingChat);
    }

    @Test
    void save_whenChatNotExists_thenSuccessfullyAdded() {
        var chat = new Chat(2L, "Adam");

        repository.save(chat);

        assertThat(repository.existsById(chat.getChatId())).isTrue();
    }

    @Test
    void delete_whenChatExists_thenSeccessfullyRempved() {
        repository.delete(existingChat);

        assertThat(repository.existsById(existingChat.getChatId())).isFalse();
    }
}
