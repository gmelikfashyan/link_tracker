package backend.academy.linktracker.scrapper.models.mappers;

import backend.academy.linktracker.scrapper.models.Link;
import backend.academy.linktracker.scrapper.models.entities.LinkEntity;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class LinkMapper {
    public LinkEntity toEntity(Link link) {
        return new LinkEntity(link.getId(), link.getUrl(), link.getLastUpdatedAt());
    }

    public Link toDomain(LinkEntity linkEntity) {
        return new Link(linkEntity.getId(), linkEntity.getUrl(), linkEntity.getLastUpdatedAt());
    }

    public List<Link> toListDomain(List<LinkEntity> entityList) {
        return entityList.stream().map(this::toDomain).toList();
    }
}
