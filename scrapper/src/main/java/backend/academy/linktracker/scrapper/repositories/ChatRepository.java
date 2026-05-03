package backend.academy.linktracker.scrapper.repositories;

import backend.academy.linktracker.scrapper.models.Chat;
import java.util.Optional;

public interface ChatRepository {
    Chat save(Chat chat);

    void deleteById(Long id);

    boolean existsById(Long id);

    Optional<Chat> findById(Long id);

    void delete(Chat chat);
}
