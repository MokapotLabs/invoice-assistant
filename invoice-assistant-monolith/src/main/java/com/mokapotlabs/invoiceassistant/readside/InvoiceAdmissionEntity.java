package com.mokapotlabs.invoiceassistant.readside;

import java.time.Instant;
import java.util.UUID;
import org.pipelineframework.persistence.annotation.SnapshotColumn;
import org.pipelineframework.persistence.annotation.SnapshotId;
import org.pipelineframework.persistence.annotation.SnapshotTable;

/** Query-shaped persistence representation of the InvoiceFiles admission boundary. */
@SnapshotTable("invoice_admission")
public class InvoiceAdmissionEntity {
    @SnapshotId
    public UUID admissionId;

    @SnapshotColumn(nullable = false)
    public UUID documentId;

    @SnapshotColumn(nullable = false)
    public Instant observedAt;

    @SnapshotColumn(nullable = false)
    public String originalFilename;

    @SnapshotColumn(nullable = false)
    public String mediaType;

    @SnapshotColumn(nullable = false)
    public long sizeBytes;

    @SnapshotColumn(nullable = false, length = 128)
    public String sha256;

    @SnapshotColumn(nullable = false)
    public byte[] invoiceReference;

    @SnapshotColumn(nullable = false)
    public byte[] catalogueReference;

    @SnapshotColumn(nullable = false, length = 128)
    public String invoiceSourceIdentity;

    @SnapshotColumn(nullable = false, length = 128)
    public String catalogueSourceIdentity;

    public InvoiceAdmissionEntity() {}
}
