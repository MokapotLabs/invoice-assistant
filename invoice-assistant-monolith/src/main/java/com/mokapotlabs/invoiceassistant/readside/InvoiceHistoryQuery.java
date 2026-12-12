package com.mokapotlabs.invoiceassistant.readside;

import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;
import java.util.UUID;
import javax.sql.DataSource;

/** Direct SQL query over typed persisted invoice boundary representations. */
@ApplicationScoped
public class InvoiceHistoryQuery {
    private final DataSource dataSource;
    private final InvoiceReviewQuery reviews;

    public InvoiceHistoryQuery(DataSource dataSource, InvoiceReviewQuery reviews) {
        this.dataSource = dataSource;
        this.reviews = reviews;
    }

    public InvoiceHistory history(UUID documentId) {
        Optional<InvoiceReviewEntity> review = reviews.latest(documentId);
        if (review.isEmpty()) {
            return new InvoiceHistory(Optional.empty(), Optional.empty(), java.util.List.of(), Optional.empty());
        }
        UUID reviewId = review.orElseThrow().reviewId;
        return new InvoiceHistory(
                review,
                ReadSideSqlSupport.findConfirmation(dataSource, reviewId),
                ReadSideSqlSupport.notificationOutcomes(dataSource, reviewId),
                ReadSideSqlSupport.findDeliveryByReview(dataSource, reviewId));
    }
}
