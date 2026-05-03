package backend.academy.linktracker.scrapper.repositories;

import static org.assertj.core.api.Assertions.assertThat;

import backend.academy.linktracker.scrapper.TestcontainersConfiguration;
import backend.academy.linktracker.scrapper.models.Link;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

@Import(TestcontainersConfiguration.class)
@Transactional
@TestPropertySource(properties = {"spring.jpa.hibernate.ddl-auto=none"})
public abstract class LinkRepositoryTest {
    protected abstract LinkRepository getRepository();

    protected static final String existingUrl = "https://github.com/user/repo1";
    private Link existingLink;
    private LinkRepository repository;

    @BeforeEach
    void setUp() {
        repository = getRepository();
        existingLink = new Link(existingUrl);
        existingLink = repository.save(existingLink);
    }

    @Test
    void saveLink_whenLinkNotExists_thenSuccessfullyAdded() {
        var newUrl = "https://github.com/user/repoNew";
        var newLink = new Link(newUrl);

        repository.save(newLink);

        assertThat(repository.findAll()).hasSize(2);
        assertThat(repository.existsByUrl(newUrl)).isTrue();
    }

    @Test
    void delete_whenLinkExists_thenSuccessfullyRemoved() {
        repository.delete(existingLink);

        assertThat(repository.existsByUrl(existingLink.getUrl())).isFalse();
    }
}
