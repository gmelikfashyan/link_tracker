package backend.academy.linktracker.scrapper.models;

import java.time.OffsetDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(exclude = "lastUpdatedAt")
@Builder
public class Link {
    Long id;
    String url;

    @Builder.Default
    OffsetDateTime lastUpdatedAt = OffsetDateTime.now();

    public Link(String url) {
        this.url = url;
    }
}
