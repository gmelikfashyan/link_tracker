package backend.academy.linktracker.scrapper.repositories.impls;

import backend.academy.linktracker.scrapper.models.Chat;
import backend.academy.linktracker.scrapper.repositories.ChatRepository;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Component
public class InMemoryChatRepository implements ChatRepository {
    List<Chat> chats = new ArrayList<>();

    @Override
    public Chat save(Chat chat) {
        chats.add(chat);
        return chats.getLast();
    }

    @Override
    public void deleteById(Long id) {
        chats.stream()
            .filter(chat -> Objects.equals(chat.getChatId(), id))
            .findFirst()
            .ifPresent(chat -> chats.remove(chat));
    }

    @Override
    public boolean existsById(Long id) {
       return chats.stream()
            .anyMatch(chat -> Objects.equals(chat.getChatId(), id));
    }

    @Override
    public Optional<Chat> findById(Long id) {
        return chats.stream()
            .filter(chat -> Objects.equals(chat.getChatId(), id))
            .findFirst();
    }

    @Override
    public void delete(Chat chat) {
        chats.remove(chat);
    }
}
