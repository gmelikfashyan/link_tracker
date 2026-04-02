package backend.academy.linktracker.scrapper.DTO;

import org.hibernate.validator.constraints.URL;
import java.util.List;

public record LinkResponse(
    Long id,
    @URL String url,
    List<String> tags
) {
}
