package backend.academy.linktracker.scrapper.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.OffsetDateTime;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(exclude = "lastUpdatedAt")
@Builder
public class Link {
    Long id;
    String url;
    OffsetDateTime lastUpdatedAt = OffsetDateTime.now();

    public Link(String url) {
        this.url = url;
    }
}
