package backend.academy.linktracker.bot.DTO;

import java.util.List;
import org.hibernate.validator.constraints.URL;
import org.jetbrains.annotations.NotNull;

public record LinkResponse(
    Long id,
    @URL String url,
    List<String> tags
) {
    @NotNull
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(url);
        if (tags != null && !tags.isEmpty()) {
            sb.append(", ");
            sb.append(String.join(", ", tags));
        }
        return sb.toString();
    }
}
