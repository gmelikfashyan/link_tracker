package backend.academy.linktracker.scrapper.repositories.impls.JPA.impls;

import backend.academy.linktracker.scrapper.models.Link;
import backend.academy.linktracker.scrapper.models.mappers.LinkMapper;
import backend.academy.linktracker.scrapper.repositories.LinkRepository;
import backend.academy.linktracker.scrapper.repositories.impls.JPA.JpaLinkRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.repository.core.support.RepositoryMethodInvocationListener;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
@ConditionalOnProperty(name = "spring.access-type", havingValue = "ORM")
public class ORMLinkRepository implements LinkRepository {
    private final JpaLinkRepository repository;
    private final LinkMapper mapper;
    private final RepositoryMethodInvocationListener repositoryMethodInvocationListener;

    @Override
    public Optional<Link> findById(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Link save(Link link) {
        var entity = mapper.toEntity(link);
        entity = repository.save(entity);
        return mapper.toDomain(entity);
    }

    @Override
    public Optional<Link> findByUrl(String url) {
        return repository.findByUrl(url).map(mapper::toDomain);
    }

    @Override
    public boolean existsByUrl(String url) {
        return repository.existsByUrl(url);
    }

    @Override
    public void delete(Link link) {
        repository.delete(mapper.toEntity(link));
    }

    @Override
    public List<Link> findAll() {
        return mapper.toListDomain(repository.findAll());
    }

    @Override
    public List<Link> findAll(int page, int size) {
        return mapper.toListDomain(
                repository.findAll(PageRequest.of(page, size)).getContent());
    }

    @Override
    public void updateLastUpdatedTime(Link link) {
        repository.updateLastUpdatedAt(link.getLastUpdatedAt(), link.getId());
    }
}
