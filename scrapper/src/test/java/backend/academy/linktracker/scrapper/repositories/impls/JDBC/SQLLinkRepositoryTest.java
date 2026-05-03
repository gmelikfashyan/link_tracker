package backend.academy.linktracker.scrapper.repositories.impls.JDBC;

import static org.junit.jupiter.api.Assertions.assertThrows;

import backend.academy.linktracker.scrapper.models.Link;
import backend.academy.linktracker.scrapper.repositories.LinkRepository;
import backend.academy.linktracker.scrapper.repositories.LinkRepositoryTest;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@TestPropertySource(properties = "spring.access-type=SQL")
class SQLLinkRepositoryTest extends LinkRepositoryTest {
    private final LinkRepository repository;

    @Override
    protected LinkRepository getRepository() {
        return repository;
    }

    @Test
    void saveLink_whenLinkAlreadyExists_thenJDBCThrowsException() {
        var link = new Link(existingUrl);

        assertThrows(DuplicateKeyException.class, () -> repository.save(link));
    }
}
