package backend.academy.linktracker.scrapper.models.mappers;

import backend.academy.linktracker.scrapper.models.Chat;
import backend.academy.linktracker.scrapper.models.entities.ChatEntity;
import org.springframework.stereotype.Component;

@Component
public class ChatMapper {
    public ChatEntity toEntity(Chat chat) {
        return new ChatEntity(chat.getChatId(), chat.getFirstName());
    }

    public Chat toDomain(ChatEntity chatEntity) {
        return new Chat(chatEntity.getChatId(), chatEntity.getFirstName());
    }
}
