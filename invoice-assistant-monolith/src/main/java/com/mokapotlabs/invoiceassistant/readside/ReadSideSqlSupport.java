package com.mokapotlabs.invoiceassistant.readside;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import javax.sql.DataSource;

/** Shared JDBC read-side row mapping helpers for zero-ORM invoice snapshot tables. */
final class ReadSideSqlSupport {
    private ReadSideSqlSupport() {}

    static UUID readUuid(ResultSet rs, String column) throws SQLException {
        Object value = rs.getObject(column);
        if (value == null) return null;
        if (value instanceof UUID uuid) return uuid;
        return UUID.fromString(value.toString());
    }

    static Instant readInstant(ResultSet rs, String column) throws SQLException {
        Object value = rs.getObject(column);
        if (value == null) return null;
        if (value instanceof Instant instant) return instant;
        if (value instanceof OffsetDateTime odt) return odt.toInstant();
        if (value instanceof Timestamp ts) return ts.toInstant();
        return Instant.parse(value.toString());
    }

    static Optional<InvoiceConfirmationEntity> findConfirmation(DataSource dataSource, UUID reviewId) {
        String sql =
                "SELECT \"review_id\", \"document_id\", \"confirmed_at\", \"recommended_property_id\", "
                        + "\"confirmed_property_id\", \"property_street_number\", \"canonical_filename\", "
                        + "\"recommended_supplier\", \"confirmed_supplier\", \"supplier_corrected\", "
                        + "\"recommended_note\", \"confirmed_note\", \"note_corrected\", "
                        + "\"email_recipient\", \"email_subject\", \"email_body\" "
                        + "FROM \"invoice_confirmation\" WHERE \"review_id\" = ?";
        try (Connection conn = dataSource.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, reviewId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                var entity = new InvoiceConfirmationEntity();
                entity.reviewId = readUuid(rs, "review_id");
                entity.documentId = readUuid(rs, "document_id");
                entity.confirmedAt = readInstant(rs, "confirmed_at");
                entity.recommendedPropertyId = rs.getString("recommended_property_id");
                entity.confirmedPropertyId = rs.getString("confirmed_property_id");
                entity.propertyStreetNumber = rs.getString("property_street_number");
                entity.canonicalFilename = rs.getString("canonical_filename");
                entity.recommendedSupplier = rs.getString("recommended_supplier");
                entity.confirmedSupplier = rs.getString("confirmed_supplier");
                entity.supplierCorrected = rs.getBoolean("supplier_corrected");
                entity.recommendedNote = rs.getString("recommended_note");
                entity.confirmedNote = rs.getString("confirmed_note");
                entity.noteCorrected = rs.getBoolean("note_corrected");
                entity.emailRecipient = rs.getString("email_recipient");
                entity.emailSubject = rs.getString("email_subject");
                entity.emailBody = rs.getString("email_body");
                return Optional.of(entity);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to load invoice confirmation for review " + reviewId, e);
        }
    }

    static List<NotificationOutcomeEntity> notificationOutcomes(DataSource dataSource, UUID reviewId) {
        String sql =
                "SELECT \"effect_id\", \"logical_effect_id\", \"document_id\", \"review_id\", "
                        + "\"observed_at\", \"status\", \"message\", \"external_reference\" "
                        + "FROM \"invoice_notification_outcome\" WHERE \"review_id\" = ? "
                        + "ORDER BY \"observed_at\" ASC";
        var outcomes = new ArrayList<NotificationOutcomeEntity>();
        try (Connection conn = dataSource.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, reviewId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    var entity = new NotificationOutcomeEntity();
                    entity.effectId = rs.getString("effect_id");
                    entity.logicalEffectId = rs.getString("logical_effect_id");
                    entity.documentId = readUuid(rs, "document_id");
                    entity.reviewId = readUuid(rs, "review_id");
                    entity.observedAt = readInstant(rs, "observed_at");
                    entity.status = rs.getString("status");
                    entity.message = rs.getString("message");
                    entity.externalReference = rs.getString("external_reference");
                    outcomes.add(entity);
                }
            }
            return List.copyOf(outcomes);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to load notification outcomes for review " + reviewId, e);
        }
    }

    static Optional<InvoiceDeliveryEntity> findDeliveryByReview(DataSource dataSource, UUID reviewId) {
        String sql =
                "SELECT \"document_id\", \"review_id\", \"observed_at\", \"notification_truth\", "
                        + "\"notification_message\", \"notification_external_reference\" "
                        + "FROM \"invoice_delivery\" WHERE \"review_id\" = ? FETCH FIRST 1 ROWS ONLY";
        try (Connection conn = dataSource.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, reviewId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                var entity = new InvoiceDeliveryEntity();
                entity.documentId = readUuid(rs, "document_id");
                entity.reviewId = readUuid(rs, "review_id");
                entity.observedAt = readInstant(rs, "observed_at");
                entity.notificationTruth = rs.getString("notification_truth");
                entity.notificationMessage = rs.getString("notification_message");
                entity.notificationExternalReference = rs.getString("notification_external_reference");
                return Optional.of(entity);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to load invoice delivery for review " + reviewId, e);
        }
    }
}
