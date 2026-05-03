package backend.academy.linktracker.scrapper.repositories.impls.InMemory;

import backend.academy.linktracker.scrapper.models.Link;
import backend.academy.linktracker.scrapper.repositories.LinkRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "spring.access-type", havingValue = "InMemory")
public class InMemoryLinkRepository implements LinkRepository {
    List<Link> links = new ArrayList<>();

    @Override
    public void updateLastUpdatedTime(Link link) {
        Optional<Link> existing =
                links.stream().filter(link1 -> link1.equals(link)).findFirst();
        existing.ifPresentOrElse(found -> links.set(links.indexOf(found), link), () -> links.add(link));
    }

    @Override
    public Optional<Link> findById(Long id) {
        return links.stream().filter(link -> link.getId().equals(id)).findFirst();
    }

    @Override
    public List<Link> findAll(int page, int size) {
        return links.stream().skip((long) size * page).limit(size).toList();
    }

    @Override
    public Link save(Link link) {
        Optional<Link> existing =
                links.stream().filter(link1 -> link1.equals(link)).findFirst();
        existing.ifPresentOrElse(found -> links.set(links.indexOf(found), link), () -> links.add(link));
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
