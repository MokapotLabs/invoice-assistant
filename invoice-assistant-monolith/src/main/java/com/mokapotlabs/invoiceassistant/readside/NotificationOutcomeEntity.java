package com.mokapotlabs.invoiceassistant.readside;

import java.time.Instant;
import java.util.UUID;
import org.pipelineframework.persistence.annotation.SnapshotColumn;
import org.pipelineframework.persistence.annotation.SnapshotId;
import org.pipelineframework.persistence.annotation.SnapshotTable;

/** Typed business outcome of one notification command attempt. */
@SnapshotTable("invoice_notification_outcome")
public class NotificationOutcomeEntity {
    @SnapshotId
    public String effectId;

    public String logicalEffectId;

    @SnapshotColumn(nullable = false)
    public UUID documentId;

    public UUID reviewId;

    @SnapshotColumn(nullable = false)
    public Instant observedAt;

    @SnapshotColumn(nullable = false)
    public String status;

    @SnapshotColumn(nullable = false)
    public String message;

    public String externalReference;

    public NotificationOutcomeEntity() {}
}
