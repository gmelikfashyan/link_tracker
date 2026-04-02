package backend.academy.linktracker.bot;

import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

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
