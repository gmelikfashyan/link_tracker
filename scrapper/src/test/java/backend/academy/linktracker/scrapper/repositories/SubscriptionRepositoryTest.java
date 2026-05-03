package backend.academy.linktracker.scrapper.repositories;

import static org.assertj.core.api.Assertions.assertThat;

import backend.academy.linktracker.scrapper.TestcontainersConfiguration;
import backend.academy.linktracker.scrapper.models.Chat;
import backend.academy.linktracker.scrapper.models.Link;
import backend.academy.linktracker.scrapper.models.Subscription;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Import(TestcontainersConfiguration.class)
@Transactional
@TestPropertySource(properties = {"spring.jpa.hibernate.ddl-auto=none"})
public abstract class SubscriptionRepositoryTest {
    protected abstract SubscriptionRepository getRepository();

    private final LinkRepository linkRepository;
    private final ChatRepository chatRepository;
    private static final Long existingChatId = 1L;
    private static final String existingUrl = "https://github.com/user/repo1";
    private Subscription existingSub;

    @BeforeEach
    void setUp() {
        var chat1 = chatRepository.save(new Chat(existingChatId, "Leo"));
        var chat2 = chatRepository.save(new Chat(2L, "Jake"));
        var chat3 = chatRepository.save(new Chat(3L, "Adam"));
        var link1 = linkRepository.save(new Link(existingUrl));
        var link2 = linkRepository.save(new Link("https://github.com/user/repo2"));
        existingSub = getRepository().save(new Subscription(chat1, link1, List.of("tag1")));
        getRepository().save(new Subscription(chat2, link1, List.of("tag2")));
        getRepository().save(new Subscription(chat3, link2, List.of("tag3")));
    }

    @Test
    void addLink_whenValidSubAdded_thenSubExists() {
        String url = "https://github.com/user/repo2";
        var chat = chatRepository.save(new Chat(4L, "John"));
        var link = linkRepository.findByUrl(url).orElseGet(() -> linkRepository.save(new Link(url)));
        var sub = new Subscription(chat, link, List.of("tag1"));
        var repository = getRepository();

        var saved = repository.save(sub);

        assertThat(repository.existsByLinkUrl(url)).isTrue();
        assertThat(saved.getChat().getChatId()).isEqualTo(4L);
        assertThat(saved.getLink().getUrl()).isEqualTo(url);
    }

    @Test
    void findAllByChatIdAndTagsIn_whenSubsExisting_thenReturnAllSubs() {
        var repository = getRepository();
        var chatId = existingChatId;
        var tagsWithBothExistAndNot = List.of("tag1", "notexistsTag");

        var subs = repository.findAllByChatIdAndTagsIn(chatId, tagsWithBothExistAndNot);

        assertThat(subs.size()).isEqualTo(1);
        assertThat(subs.getFirst().getChat().getChatId()).isEqualTo(chatId);
        assertThat(subs.getFirst().getTags()).containsAnyElementsOf(tagsWithBothExistAndNot);
    }

    @Test
    void findAllChatIdsByLink_whenSubsWithLinkExists_thenReturnAllRelativeChats() {
        var repository = getRepository();
        var link = linkRepository.findByUrl(existingUrl).orElse(new Link(existingUrl));

        List<Long> ids = repository.findAllChatIdsByLink(link);

        assertThat(ids).hasSize(2);
        assertThat(ids).containsExactlyInAnyOrder(1L, 2L);
    }
}
