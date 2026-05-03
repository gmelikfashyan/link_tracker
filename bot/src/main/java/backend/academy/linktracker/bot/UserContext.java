package backend.academy.linktracker.bot;

import backend.academy.linktracker.bot.telegram.BotState;
import java.util.List;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@RequiredArgsConstructor
public class UserContext {
    private final Long chatId;
    private BotState state = BotState.IDLE;
    private String ulr;
    private List<String> tags;
}
