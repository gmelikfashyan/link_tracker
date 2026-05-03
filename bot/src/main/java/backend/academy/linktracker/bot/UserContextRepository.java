package backend.academy.linktracker.bot;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class UserContextRepository {
    private final Map<Long, UserContext> userContexts = new ConcurrentHashMap<>();

    public UserContext getOrCreate(Long userId) {
        return userContexts.computeIfAbsent(userId, k -> new UserContext(userId));
    }

    public void save(UserContext userContext) {
        userContexts.put(userContext.getChatId(), userContext);
    }
}
