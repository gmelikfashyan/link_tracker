package backend.academy.linktracker.scrapper.models.entities;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "subscriptions")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class SubscriptionEntity {
    @EmbeddedId
    private SubscriptionId id = new SubscriptionId();

    @JoinColumn(name = "chat_id", nullable = false)
    @MapsId("chatId")
    @ManyToOne
    private ChatEntity chat;

    @JoinColumn(name = "link_id", nullable = false)
    @MapsId("linkId")
    @ManyToOne
    private LinkEntity link;

    @Column(columnDefinition = "text[]")
    @JdbcTypeCode(SqlTypes.ARRAY)
    private List<String> tags;
}
