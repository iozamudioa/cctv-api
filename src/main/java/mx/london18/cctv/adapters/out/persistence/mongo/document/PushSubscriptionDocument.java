package mx.london18.cctv.adapters.out.persistence.mongo.document;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "push_subscriptions")
public record PushSubscriptionDocument(
        @Id String subscriberKey,
        String appId,
        String endpoint,
        String p256dh,
        String auth,
        boolean active,
        Instant createdAt,
        Instant updatedAt) {
}

