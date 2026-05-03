package backend.academy.linktracker.scrapper.repositories.impls.JPA;

import backend.academy.linktracker.scrapper.models.entities.LinkEntity;
import java.time.OffsetDateTime;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface JpaLinkRepository extends JpaRepository<LinkEntity, Long> {
    Optional<LinkEntity> findByUrl(String url);

    boolean existsByUrl(String url);

    @Transactional
    @Modifying
    @Query("UPDATE LinkEntity l SET l.lastUpdatedAt = :lastUpdatedAt WHERE l.id = :id")
    void updateLastUpdatedAt(@Param("lastUpdatedAt") OffsetDateTime lastUpdatedAt, @Param("id") Long id);
}
