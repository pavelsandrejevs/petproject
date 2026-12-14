package pavelsandrejevs.petproject.catalog.messaging;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

import lombok.Getter;

@Entity
@Table(name = "pp_processed_event")
public class ProcessedEvent implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "event_id", nullable = false, updatable = false)
    @Getter
    private UUID eventId;

    @Column(name = "processed_at", nullable = false, updatable = false)
    @Getter
    private Instant processedAt;

    protected ProcessedEvent() {
    }
    public ProcessedEvent(UUID eventId, Instant processedAt) {
        this.eventId = eventId;
        this.processedAt = processedAt;
    }

}
