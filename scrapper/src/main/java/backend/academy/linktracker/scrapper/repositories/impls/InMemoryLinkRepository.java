package backend.academy.linktracker.scrapper.repositories.impls;

import backend.academy.linktracker.scrapper.models.Link;
import backend.academy.linktracker.scrapper.repositories.LinkRepository;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Component
public class InMemoryLinkRepository implements LinkRepository {
    List<Link> links = new ArrayList<>();

    @Override
    public Link save(Link link) {
        Optional<Link> existing = links.stream()
                .filter(link1 -> link1.equals(link))
            .findFirst();
        existing.ifPresentOrElse(
            found -> links.set(links.indexOf(found), link),
            () -> links.add(link)
        );
        return links.getLast();
    }

    @Override
    public Optional<Link> findByUrl(String url) {
        return links.stream().filter(link -> link.getUrl().equals(url)).findFirst();
    }

    @Override
    public boolean existsByUrl(String url) {
        return links.stream().anyMatch(link -> link.getUrl().equals(url));
    }

    @Override
    public void delete(Link link) {
        links.remove(link);
    }

    @Override
    public List<Link> findAll() {
        return links;
    }
}
