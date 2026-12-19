package com.mokapotlabs.invoiceassistant.readside;

import java.time.Instant;
import java.util.UUID;
import org.pipelineframework.persistence.annotation.SnapshotId;
import org.pipelineframework.persistence.annotation.SnapshotTable;

/** Typed terminal truth for the email submission. */
@SnapshotTable("invoice_delivery")
public class InvoiceDeliveryEntity {
    @SnapshotId
    public UUID documentId;

    public UUID reviewId;
    public Instant observedAt;
    public String notificationTruth;
    public String notificationMessage;
    public String notificationExternalReference;

    public InvoiceDeliveryEntity() {}
}
