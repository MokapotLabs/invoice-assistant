package com.mokapotlabs.invoiceassistant.readside;

import com.mokapotlabs.invoiceassistant.domain.InvoiceDocument;
import com.mokapotlabs.invoiceassistant.domain.InvoiceFiles;
import jakarta.enterprise.context.ApplicationScoped;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import javax.sql.DataSource;
import org.pipelineframework.proto.PayloadReferenceProtobufCodec;

/** Typed admission read side used by the UI and separate analysis redrives. */
@ApplicationScoped
public class InvoiceAdmissionQuery {
    private static final String SELECT_COLUMNS =
            "SELECT \"admission_id\", \"document_id\", \"observed_at\", \"original_filename\", "
                    + "\"media_type\", \"size_bytes\", \"sha256\", \"invoice_reference\", "
                    + "\"catalogue_reference\", \"invoice_source_identity\", \"catalogue_source_identity\" "
                    + "FROM \"invoice_admission\" ";

    private final DataSource dataSource;
    private final InvoiceAdmissionPersistenceMapper mapper;

    public InvoiceAdmissionQuery(DataSource dataSource, InvoiceAdmissionPersistenceMapper mapper) {
        this.dataSource = dataSource;
        this.mapper = mapper;
    }

    public List<InvoiceAdmissionEntity> all() {
        String sql = SELECT_COLUMNS + "ORDER BY \"observed_at\" DESC";
        var rows = new ArrayList<InvoiceAdmissionEntity>();
        try (Connection conn = dataSource.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(mapRow(rs));
            }
            return List.copyOf(rows);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to list invoice admissions", e);
        }
    }

    public Optional<InvoiceAdmissionEntity> find(UUID documentId) {
        String sql = SELECT_COLUMNS
                + "WHERE \"document_id\" = ? ORDER BY \"observed_at\" DESC FETCH FIRST 1 ROWS ONLY";
        try (Connection conn = dataSource.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, documentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to find invoice admission for " + documentId, e);
        }
    }

    public Optional<InvoiceDocument> findDocumentBySha256(String sha256) {
        String sql = SELECT_COLUMNS
                + "WHERE \"sha256\" = ? ORDER BY \"observed_at\" ASC FETCH FIRST 1 ROWS ONLY";
        try (Connection conn = dataSource.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sha256);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(document(mapRow(rs))) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to find invoice admission by sha256", e);
        }
    }

    public InvoiceFiles files(InvoiceAdmissionEntity entity) {
        return mapper.fromExternal(entity);
    }

    public InvoiceDocument document(InvoiceAdmissionEntity entity) {
        return new InvoiceDocument(
                entity.documentId,
                entity.originalFilename,
                entity.mediaType,
                entity.sizeBytes,
                entity.sha256,
                entity.observedAt,
                PayloadReferenceProtobufCodec.decode(entity.invoiceReference));
    }

    private static InvoiceAdmissionEntity mapRow(ResultSet rs) throws SQLException {
        var entity = new InvoiceAdmissionEntity();
        entity.admissionId = ReadSideSqlSupport.readUuid(rs, "admission_id");
        entity.documentId = ReadSideSqlSupport.readUuid(rs, "document_id");
        entity.observedAt = ReadSideSqlSupport.readInstant(rs, "observed_at");
        entity.originalFilename = rs.getString("original_filename");
        entity.mediaType = rs.getString("media_type");
        entity.sizeBytes = rs.getLong("size_bytes");
        entity.sha256 = rs.getString("sha256");
        entity.invoiceReference = rs.getBytes("invoice_reference");
        entity.catalogueReference = rs.getBytes("catalogue_reference");
        entity.invoiceSourceIdentity = rs.getString("invoice_source_identity");
        entity.catalogueSourceIdentity = rs.getString("catalogue_source_identity");
        return entity;
    }
}
