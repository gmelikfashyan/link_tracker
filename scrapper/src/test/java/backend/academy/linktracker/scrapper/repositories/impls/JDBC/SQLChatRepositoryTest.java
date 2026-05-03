package backend.academy.linktracker.scrapper.repositories.impls.JDBC;

import backend.academy.linktracker.scrapper.repositories.ChatRepository;
import backend.academy.linktracker.scrapper.repositories.ChatRepositoryTest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@TestPropertySource(properties = "spring.access-type=SQL")
class SQLChatRepositoryTest extends ChatRepositoryTest {
    private final ChatRepository repository;

    @Override
    protected ChatRepository getRepository() {
        return repository;
    }
}
