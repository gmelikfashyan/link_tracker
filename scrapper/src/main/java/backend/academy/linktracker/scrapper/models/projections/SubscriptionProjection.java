package backend.academy.linktracker.scrapper.models.projections;

import java.time.Instant;

public interface SubscriptionProjection {
    Long getChatId();

    String getFirstName();

    Long getLinkId();

    String[] getTags();

    String getUrl();

    Instant getLastUpdatedAt();
}
