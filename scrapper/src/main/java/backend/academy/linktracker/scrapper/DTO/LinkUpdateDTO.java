package backend.academy.linktracker.scrapper.DTO;

import org.hibernate.validator.constraints.URL;
import java.util.List;

public record LinkUpdateDTO(
    Long id,
    @URL String url,
    String description,
    List<Long> tgChatIds
) {

}
