package backend.academy.linktracker.scrapper.DTO;

import java.util.List;
import org.hibernate.validator.constraints.URL;

public record LinkResponse(Long id, @URL String url, List<String> tags) {}
