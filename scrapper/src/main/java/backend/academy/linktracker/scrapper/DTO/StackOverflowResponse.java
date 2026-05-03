package backend.academy.linktracker.scrapper.DTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public record StackOverflowResponse(
        String link,
        String title,
        @JsonProperty("last_activity_date") long updated_at) {
    public OffsetDateTime getLastUpdatedAt() {
        return Instant.ofEpochSecond(updated_at).atOffset(ZoneOffset.UTC);
    }
}
