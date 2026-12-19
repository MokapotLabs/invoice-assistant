package com.mokapotlabs.invoiceassistant.readside;

import java.time.Instant;
import java.util.UUID;
import org.pipelineframework.persistence.annotation.SnapshotColumn;
import org.pipelineframework.persistence.annotation.SnapshotId;
import org.pipelineframework.persistence.annotation.SnapshotTable;

/** Query-shaped audit representation of one completed human confirmation. */
@SnapshotTable("invoice_confirmation")
public class InvoiceConfirmationEntity {
    @SnapshotId
    public UUID reviewId;

    @SnapshotColumn(nullable = false)
    public UUID documentId;

    @SnapshotColumn(nullable = false)
    public Instant confirmedAt;

    @SnapshotColumn(nullable = false)
    public String recommendedPropertyId;

    @SnapshotColumn(nullable = false)
    public String confirmedPropertyId;

    @SnapshotColumn(nullable = false)
    public String propertyStreetNumber;

    @SnapshotColumn(nullable = false)
    public String canonicalFilename;

    @SnapshotColumn(nullable = false)
    public String recommendedSupplier;

    @SnapshotColumn(nullable = false)
    public String confirmedSupplier;

    @SnapshotColumn(nullable = false)
    public boolean supplierCorrected;

    @SnapshotColumn(nullable = false)
    public String recommendedNote;

    @SnapshotColumn(nullable = false)
    public String confirmedNote;

    @SnapshotColumn(nullable = false)
    public boolean noteCorrected;

    public String emailRecipient;
    public String emailSubject;
    public String emailBody;

    public InvoiceConfirmationEntity() {}
}
