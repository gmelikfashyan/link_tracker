package backend.academy.linktracker.scrapper.DTO;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public record GitHubResponse(
    String full_name,
    String pushed_at,
    String updated_at,
    String html_url
) {
    private static final DateTimeFormatter formatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME;

    public OffsetDateTime getLastUpdatedAt() {
        return formatter.parse(this.updated_at, OffsetDateTime::from);
    }
}
