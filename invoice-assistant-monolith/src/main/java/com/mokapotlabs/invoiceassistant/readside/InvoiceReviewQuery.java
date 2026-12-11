package com.mokapotlabs.invoiceassistant.readside;

import jakarta.enterprise.context.ApplicationScoped;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.UUID;
import javax.sql.DataSource;

/** Direct typed read-side query for persisted invoice reviews. */
@ApplicationScoped
public class InvoiceReviewQuery {
    private final DataSource dataSource;

    public InvoiceReviewQuery(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public Optional<InvoiceReviewEntity> latest(UUID documentId) {
        String sql =
                "SELECT \"review_id\", \"document_id\", \"observed_at\", \"original_filename\", "
                        + "\"evidence_hash\", \"catalogue_hash\", \"analysis_profile\", \"supplier\", "
                        + "\"supplier_evidence_status\", \"invoice_number\", \"total_amount\", "
                        + "\"diagnostic\", \"recommended_property_id\", \"recommendation_explanation\", \"note\" "
                        + "FROM \"invoice_review\" WHERE \"document_id\" = ? "
                        + "ORDER BY \"observed_at\" DESC, \"review_id\" DESC FETCH FIRST 1 ROWS ONLY";
        try (Connection conn = dataSource.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, documentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                var entity = new InvoiceReviewEntity();
                entity.reviewId = ReadSideSqlSupport.readUuid(rs, "review_id");
                entity.documentId = ReadSideSqlSupport.readUuid(rs, "document_id");
                entity.observedAt = ReadSideSqlSupport.readInstant(rs, "observed_at");
                entity.originalFilename = rs.getString("original_filename");
                entity.evidenceHash = rs.getString("evidence_hash");
                entity.catalogueHash = rs.getString("catalogue_hash");
                entity.analysisProfile = rs.getString("analysis_profile");
                entity.supplier = rs.getString("supplier");
                entity.supplierEvidenceStatus = rs.getString("supplier_evidence_status");
                entity.invoiceNumber = rs.getString("invoice_number");
                BigDecimal amount = rs.getBigDecimal("total_amount");
                entity.totalAmount = amount == null ? null : amount.setScale(2, RoundingMode.HALF_UP);
                entity.diagnostic = rs.getString("diagnostic");
                entity.recommendedPropertyId = rs.getString("recommended_property_id");
                entity.recommendationExplanation = rs.getString("recommendation_explanation");
                entity.note = rs.getString("note");
                return Optional.of(entity);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to load latest invoice review for " + documentId, e);
        }
    }
}
