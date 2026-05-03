package backend.academy.linktracker.scrapper.repositories.impls.JPA.impls;

import backend.academy.linktracker.scrapper.repositories.ChatRepository;
import backend.academy.linktracker.scrapper.repositories.LinkRepository;
import backend.academy.linktracker.scrapper.repositories.SubscriptionRepository;
import backend.academy.linktracker.scrapper.repositories.SubscriptionRepositoryTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = "spring.access-type=ORM")
class ORMSubscriptionRepositoryTest extends SubscriptionRepositoryTest {
    private final SubscriptionRepository subscriptionRepository;

    @Autowired
    public ORMSubscriptionRepositoryTest(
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
