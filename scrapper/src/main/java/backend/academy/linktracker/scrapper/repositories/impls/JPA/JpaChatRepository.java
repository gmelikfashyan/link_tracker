package backend.academy.linktracker.scrapper.repositories.impls.JPA;

import backend.academy.linktracker.scrapper.models.entities.ChatEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaChatRepository extends JpaRepository<ChatEntity, Long> {}
