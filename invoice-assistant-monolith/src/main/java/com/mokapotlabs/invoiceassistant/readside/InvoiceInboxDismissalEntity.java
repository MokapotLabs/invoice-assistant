package com.mokapotlabs.invoiceassistant.readside;

import java.time.Instant;
import java.util.UUID;

/** Disposable UI preference that hides one invoice from the inbox without deleting business history. */
public class InvoiceInboxDismissalEntity {
    public UUID documentId;
    public Instant dismissedAt;

    public InvoiceInboxDismissalEntity() {}
}
