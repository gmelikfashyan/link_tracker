package backend.academy.linktracker.bot;

import backend.academy.linktracker.bot.telegram.BotState;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
@RequiredArgsConstructor
public class UserContext {
    private final Long chatId;
    private BotState state = BotState.IDLE;
    private String ulr;
    private List<String> tags;
}
