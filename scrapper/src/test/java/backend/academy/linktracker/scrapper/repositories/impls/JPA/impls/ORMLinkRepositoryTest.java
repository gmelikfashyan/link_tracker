package backend.academy.linktracker.scrapper.repositories.impls.JPA.impls;

import backend.academy.linktracker.scrapper.repositories.LinkRepository;
import backend.academy.linktracker.scrapper.repositories.LinkRepositoryTest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@TestPropertySource(properties = "spring.access-type=ORM")
class ORMLinkRepositoryTest extends LinkRepositoryTest {
    private final LinkRepository repository;

    @Override
    protected LinkRepository getRepository() {
        return repository;
    }
}
