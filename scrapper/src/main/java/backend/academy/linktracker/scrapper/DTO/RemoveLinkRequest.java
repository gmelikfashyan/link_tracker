package backend.academy.linktracker.scrapper.DTO;

import org.hibernate.validator.constraints.URL;

public record RemoveLinkRequest(
    @URL String link
) {
}
