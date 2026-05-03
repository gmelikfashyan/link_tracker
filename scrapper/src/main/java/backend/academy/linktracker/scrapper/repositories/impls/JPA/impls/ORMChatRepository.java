package backend.academy.linktracker.scrapper.repositories.impls.JPA.impls;

import backend.academy.linktracker.scrapper.models.Chat;
import backend.academy.linktracker.scrapper.models.mappers.ChatMapper;
import backend.academy.linktracker.scrapper.repositories.ChatRepository;
import backend.academy.linktracker.scrapper.repositories.impls.JPA.JpaChatRepository;
import java.util.Optional;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
@Getter
@Setter
@ConditionalOnProperty(name = "spring.access-type", havingValue = "ORM")
public class ORMChatRepository implements ChatRepository {
    private final JpaChatRepository repository;
    private final ChatMapper chatMapper;

    @Override
    public Chat save(Chat chat) {
        repository.save(chatMapper.toEntity(chat));
        return chat;
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return repository.existsById(id);
    }

    @Override
    public Optional<Chat> findById(Long id) {
        return repository.findById(id).map(chatMapper::toDomain);
    }

    @Override
    public void delete(Chat chat) {
        repository.delete(chatMapper.toEntity(chat));
    }
}
