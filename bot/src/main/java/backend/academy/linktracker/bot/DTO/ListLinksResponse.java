package backend.academy.linktracker.bot.DTO;

import backend.academy.linktracker.bot.DTO.LinkResponse;
import org.jetbrains.annotations.NotNull;
import java.util.List;

public record ListLinksResponse(
    List<LinkResponse> linkResponseList,
    Integer size
) {
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < linkResponseList.size(); i++) {
            sb.append(i + 1 + ". ")
                .append(linkResponseList.get(i).toString());
            if (i < linkResponseList.size() - 1) {
                sb.append("\n");
            }
        }
        return sb.toString();
    }
}
