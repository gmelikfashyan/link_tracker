package backend.academy.linktracker.scrapper.repositories;

import backend.academy.linktracker.scrapper.models.Link;
import java.util.List;
import java.util.Optional;

public interface LinkRepository {
    Link save(Link link);
    Optional<Link> findByUrl(String url);
    boolean existsByUrl(String url);
    void delete(Link link);
    List<Link> findAll();
}
