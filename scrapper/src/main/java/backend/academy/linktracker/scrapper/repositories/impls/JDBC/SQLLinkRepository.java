package backend.academy.linktracker.scrapper.repositories.impls.JDBC;

import backend.academy.linktracker.scrapper.models.Link;
import backend.academy.linktracker.scrapper.repositories.LinkRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
@ConditionalOnProperty(name = "spring.access-type", havingValue = "SQL")
public class SQLLinkRepository implements LinkRepository {
    private final JdbcClient jdbcClient;

    @Override
    public Link save(Link link) {
        var keyHolder = new GeneratedKeyHolder();
        jdbcClient
                .sql("INSERT INTO links (url) VALUES (:url)")
                .paramSource(link)
                .update(keyHolder, new String[] {"id"});

        link.setId(keyHolder.getKeyAs(Long.class));
        return link;
    }

    @Override
    public Optional<Link> findByUrl(String url) {
        return jdbcClient
                .sql("SELECT * FROM links WHERE url = :url")
                .param("url", url)
                .query(Link.class)
                .optional();
    }

    @Override
    public boolean existsByUrl(String url) {
        return jdbcClient
                .sql("SELECT EXISTS(SELECT 1 FROM links WHERE url = :url)")
                .param("url", url)
                .query(Boolean.class)
                .single();
    }

    @Override
    public void delete(Link link) {
        jdbcClient
                .sql("DELETE FROM links WHERE id = :id")
                .param("id", link.getId())
                .update();
    }

    @Override
    public List<Link> findAll(int page, int size) {
        int offset = page * size;
        return jdbcClient
                .sql("SELECT * FROM links LIMIT :size OFFSET :offset")
                .param("size", size)
                .param("offset", offset)
                .query(Link.class)
                .list();
    }

    @Override
    public Optional<Link> findById(Long id) {
        return jdbcClient
                .sql("SELECT * FROM links WHERE id = :id")
                .param("id", id)
                .query(Link.class)
                .optional();
    }

    @Override
    public List<Link> findAll() {
        return jdbcClient.sql("SELECT * FROM links").query(Link.class).list();
    }

    @Override
    public void updateLastUpdatedTime(Link link) {
        jdbcClient
                .sql("""
UPDATE links SET last_updated_at = :lastUpdatedAt WHERE id=:id
""")
                .param("lastUpdatedAt", link.getLastUpdatedAt())
                .param("id", link.getId())
                .update();
    }
}
