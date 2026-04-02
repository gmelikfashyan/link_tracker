package backend.academy.linktracker.scrapper.DTO;

import java.util.List;

public record ListLinksResponse(
    List<LinkResponse> linkResponseList,
    Integer size
) {
}
