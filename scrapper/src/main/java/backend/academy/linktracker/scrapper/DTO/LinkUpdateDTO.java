package backend.academy.linktracker.scrapper.DTO;

import java.util.List;
import org.hibernate.validator.constraints.URL;

public record LinkUpdateDTO(Long id, @URL String url, String description, List<Long> tgChatIds) {}
