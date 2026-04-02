package backend.academy.linktracker.bot;

import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.utility.BotUtils;

public class TestUpdateFactory {
    private static final String UPDATE_JSON_TEMPLATE = """
        {
            "update_id": %d,
            "message": {
                "message_id": %d,
                "from": {
                    "id": %d,
                    "is_bot": false,
                    "first_name": "%s",
                    "username": "%s"
                },
                "chat": {
                    "id": %d,
                    "type": "private"
                },
                "date": 1234567890,
                "text": "%s"
            }
        }
        """;

    public static Update createUpdate(
            long updateId, long messageId, long fromId, String firstName, String username, long chatId, String text) {
        String updateTemplate =
                UPDATE_JSON_TEMPLATE.formatted(updateId, messageId, fromId, firstName, username, chatId, text);
        return BotUtils.parseUpdate(updateTemplate);
    }
}
