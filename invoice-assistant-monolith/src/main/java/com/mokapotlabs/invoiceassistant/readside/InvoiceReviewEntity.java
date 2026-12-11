package com.mokapotlabs.invoiceassistant.readside;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.pipelineframework.persistence.annotation.SnapshotColumn;
import org.pipelineframework.persistence.annotation.SnapshotId;
import org.pipelineframework.persistence.annotation.SnapshotTable;

/** Query-shaped persistence representation of the ReviewReady business boundary. */
@SnapshotTable("invoice_review")
public class InvoiceReviewEntity {
    @SnapshotId
    public UUID reviewId;

    @SnapshotColumn(nullable = false)
    public UUID documentId;

    @SnapshotColumn(nullable = false)
    public Instant observedAt;

    @SnapshotColumn(nullable = false)
    public String originalFilename;

    @SnapshotColumn(nullable = false)
    public String evidenceHash;

    @SnapshotColumn(nullable = false)
    public String catalogueHash;

    @SnapshotColumn(nullable = false)
    public String analysisProfile;

    @SnapshotColumn(nullable = false)
    public String supplier;

    @SnapshotColumn(nullable = false)
    public String supplierEvidenceStatus;

    @SnapshotColumn(nullable = false)
    public String invoiceNumber;

    @SnapshotColumn(nullable = false)
    public BigDecimal totalAmount;

    @SnapshotColumn(nullable = false)
    public String diagnostic;

    @SnapshotColumn(nullable = false)
    public String recommendedPropertyId;

    @SnapshotColumn(nullable = false)
    public String recommendationExplanation;

    @SnapshotColumn(nullable = false)
    public String note;

    public InvoiceReviewEntity() {}
}
