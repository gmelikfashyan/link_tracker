package backend.academy.linktracker.bot.DTO;

import org.hibernate.validator.constraints.URL;

public record RemoveLinkRequest(
    @URL String link
) {
}
