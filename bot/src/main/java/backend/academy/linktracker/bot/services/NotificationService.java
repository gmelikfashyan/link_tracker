package backend.academy.linktracker.bot.services;

import backend.academy.linktracker.bot.DTO.LinkUpdateDTO;
import backend.academy.linktracker.bot.telegram.TelegramBotUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {
    private static final String NOTIFICATION_MESSAGE = "Обнаружены изменения по ссылке %s:%n%s";
    private final TelegramBotUtils telegramBotUtils;

    public void sendNotificationToAllChats(LinkUpdateDTO linkUpdateDTO) {
        log.info("sendNotificationToAllChats");
        String message = getMessage(linkUpdateDTO);
        log.info("sendNotificationToAllChats message: {}", message);
        linkUpdateDTO.tgChatIds().stream().forEach(chatId -> {
            log.info("sendNotificationToAllChats chatId: {}", chatId);
            telegramBotUtils.sendMessage(chatId, message);
        });
    }

    private String getMessage(LinkUpdateDTO linkUpdateDTO) {
        return NOTIFICATION_MESSAGE.formatted(linkUpdateDTO.url(), linkUpdateDTO.description());
    }
}
