package backend.academy.linktracker.scrapper.services;

import backend.academy.linktracker.scrapper.exceptions.ChatAlreadyExistsException;
import backend.academy.linktracker.scrapper.exceptions.ChatNotFoundException;
import backend.academy.linktracker.scrapper.models.Chat;
import backend.academy.linktracker.scrapper.repositories.ChatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class ChatService {
    private final ChatRepository chatRepository;
    private final SubscriptionCleanupService subscriptionCleanupService;

    public Chat getChatOrThrow(Long tgChatId) {
        return chatRepository.findById(tgChatId).orElseThrow(
            () -> new ChatNotFoundException(tgChatId)
        );
    }

    public boolean isChatExists(Long tgChatId) {
        return chatRepository.existsById(tgChatId);
    }

    public void registerChat(Long tgChatId) {
        if (isChatExists(tgChatId)) {
            throw new ChatAlreadyExistsException(tgChatId);
        }
        Chat chat = new Chat();
        chat.setChatId(tgChatId);
        chatRepository.save(chat);
    }

    public void removeChat(Long tgChatId) {
        Chat chat = chatRepository.findById(tgChatId).orElseThrow(
            () -> new ChatNotFoundException(tgChatId)
        );
        subscriptionCleanupService.removeAllLinkTrackingByChat(tgChatId);
        chatRepository.delete(chat);
    }

}
