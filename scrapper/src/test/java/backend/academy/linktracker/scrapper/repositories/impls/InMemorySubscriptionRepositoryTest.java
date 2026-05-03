package backend.academy.linktracker.scrapper.repositories.impls;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import backend.academy.linktracker.scrapper.models.Chat;
import backend.academy.linktracker.scrapper.models.Link;
import backend.academy.linktracker.scrapper.models.Subscription;
import backend.academy.linktracker.scrapper.repositories.impls.InMemory.InMemorySubscriptionRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class InMemorySubscriptionRepositoryTest {
    InMemorySubscriptionRepository repository = new InMemorySubscriptionRepository();

    @BeforeEach
    void setUp() {
        List<Subscription> subscriptions = List.of(
                Subscription.builder()
                        .chat(Chat.builder().chatId(1L).firstName("Alice").build())
                        .link(Link.builder()
                                .id(1L)
                                .url("https://example.com/link1")
                                .build())
                        .tags(List.of("news", "tech"))
                        .build(),
                Subscription.builder()
                        .chat(Chat.builder().chatId(2L).firstName("Bob").build())
                        .link(Link.builder()
                                .id(2L)
                                .url("https://example.com/link2")
                                .build())
                        .tags(List.of("sports"))
                        .build(),
                Subscription.builder()
                        .chat(Chat.builder().chatId(3L).firstName("Charlie").build())
                        .link(Link.builder()
                                .id(3L)
                                .url("https://example.com/link3")
                                .build())
                        .tags(List.of())
                        .build());

        repository.setSubscriptions(subscriptions);
    }

    @Test
    void existsByChatIdAndLinkUrl_whenSubscriptionAlreadyExists_thenReturnTrue() {
        Long existingChatId = 1L;
        String existingLinkUrl = "https://example.com/link1";

        assertTrue(repository.existsByChatIdAndLinkUrl(existingChatId, existingLinkUrl));
    }

    @Test
    void existsByChatIdAndLinkUrl_whenSubscriptionNotExists_thenReturnFalse() {
        Long existingChatId = 5L;
        String existingLinkUrl = "https://example.com/link1";

        assertFalse(repository.existsByChatIdAndLinkUrl(existingChatId, existingLinkUrl));
    }
}
