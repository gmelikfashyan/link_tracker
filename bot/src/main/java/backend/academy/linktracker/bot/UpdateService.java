package backend.academy.linktracker.bot;

import backend.academy.linktracker.bot.command.CommandDispatcher;
import backend.academy.linktracker.bot.telegram.BotState;
import com.pengrad.telegrambot.model.Update;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UpdateService {
    private final CommandDispatcher commandDispatcher;
    private final TrackLinkService trackLinkService;

    public void processUpdate(Update update) {
        UserContext context = trackLinkService.getOrCreateUserContext(update.message().chat().id());
        String text = update.message().text();
        switch (context.getState()) {
            case IDLE:
                if (text.startsWith("/")) {
                    commandDispatcher.dispatch(update);
                }
                break;
            case WAITING_FOR_URL:
                trackLinkService.addLinkUrl(context, update);
                break;
            case WAITING_FOR_TAGS:
                trackLinkService.addTagsAndFinish(context, update);
                break;
        }
    }

}
