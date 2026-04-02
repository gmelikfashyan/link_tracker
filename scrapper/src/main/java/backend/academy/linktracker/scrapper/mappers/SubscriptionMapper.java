package backend.academy.linktracker.scrapper.mappers;

import backend.academy.linktracker.scrapper.DTO.LinkResponse;
import backend.academy.linktracker.scrapper.models.Subscription;
import org.springframework.stereotype.Service;

@Service
public class SubscriptionMapper {
    public LinkResponse toLinkResponse(Subscription subscription) {
        return new LinkResponse(
            subscription.getLink().getId(),
            subscription.getLink().getUrl(),
            subscription.getTags()
        );
    }
}
