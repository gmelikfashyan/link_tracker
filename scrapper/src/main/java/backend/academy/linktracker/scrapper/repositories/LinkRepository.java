package backend.academy.linktracker.scrapper.repositories;

import backend.academy.linktracker.scrapper.models.Link;
import java.util.List;
import java.util.Optional;

public interface LinkRepository {
    Optional<Link> findById(Long id);

    Link save(Link link);

    Optional<Link> findByUrl(String url);

    boolean existsByUrl(String url);

    void delete(Link link);

    List<Link> findAll();

    List<Link> findAll(int page, int size);

    void updateLastUpdatedTime(Link link);
}
