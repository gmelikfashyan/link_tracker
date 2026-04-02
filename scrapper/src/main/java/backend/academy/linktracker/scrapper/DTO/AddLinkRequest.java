package backend.academy.linktracker.scrapper.DTO;

import org.hibernate.validator.constraints.URL;
import java.util.List;

public record AddLinkRequest(
    @URL String link,
    List<String> tags
) {
}
