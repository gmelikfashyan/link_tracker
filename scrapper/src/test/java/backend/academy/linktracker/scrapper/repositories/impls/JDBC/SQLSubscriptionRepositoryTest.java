package backend.academy.linktracker.scrapper.repositories.impls.JDBC;

import backend.academy.linktracker.scrapper.repositories.ChatRepository;
import backend.academy.linktracker.scrapper.repositories.LinkRepository;
import backend.academy.linktracker.scrapper.repositories.SubscriptionRepository;
import backend.academy.linktracker.scrapper.repositories.SubscriptionRepositoryTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = "spring.access-type=SQL")
class SQLSubscriptionRepositoryTest extends SubscriptionRepositoryTest {
    private final SubscriptionRepository subscriptionRepository;

    @Autowired
    public SQLSubscriptionRepositoryTest(
            LinkRepository linkRepository,
            SubscriptionRepository subscriptionRepository,
            ChatRepository chatRepository) {
        super(linkRepository, chatRepository);
        this.subscriptionRepository = subscriptionRepository;
    }

    @Override
    protected SubscriptionRepository getRepository() {
        return subscriptionRepository;
    }
}
