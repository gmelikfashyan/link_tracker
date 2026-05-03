package backend.academy.linktracker.scrapper;

import static org.assertj.core.api.Assertions.assertThat;

import backend.academy.linktracker.scrapper.repositories.ChatRepository;
import backend.academy.linktracker.scrapper.repositories.LinkRepository;
import backend.academy.linktracker.scrapper.repositories.SubscriptionRepository;
import backend.academy.linktracker.scrapper.repositories.impls.JDBC.SQLChatRepository;
import backend.academy.linktracker.scrapper.repositories.impls.JDBC.SQLLinkRepository;
import backend.academy.linktracker.scrapper.repositories.impls.JDBC.SQLSubscriptionRepository;
import backend.academy.linktracker.scrapper.repositories.impls.JPA.impls.ORMChatRepository;
import backend.academy.linktracker.scrapper.repositories.impls.JPA.impls.ORMLinkRepository;
import backend.academy.linktracker.scrapper.repositories.impls.JPA.impls.ORMSubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@TestPropertySource(properties = {"spring.jpa.hibernate.ddl-auto=none"})
public class ApplicationTest {
    private final ChatRepository chatRepository;
    private final LinkRepository linkRepository;
    private final SubscriptionRepository subscriptionRepository;

    @Nested
    @TestPropertySource(properties = "spring.access-type=SQL")
    class SQLAccessTypeTest {
        @Test
        void whenAccessTypeIsSQL_thenInstancesAreSql() {
            assertThat(chatRepository).isInstanceOf(SQLChatRepository.class);
            assertThat(linkRepository).isInstanceOf(SQLLinkRepository.class);
            assertThat(subscriptionRepository).isInstanceOf(SQLSubscriptionRepository.class);
        }
    }

    @Nested
    @TestPropertySource(properties = "spring.access-type=ORM")
    class ORMAccessTypeTest {
        @Test
        void whenAccessTypeIsORM_thenInstancesAreORM() {
            assertThat(chatRepository).isInstanceOf(ORMChatRepository.class);
            assertThat(linkRepository).isInstanceOf(ORMLinkRepository.class);
            assertThat(subscriptionRepository).isInstanceOf(ORMSubscriptionRepository.class);
        }
    }
}
