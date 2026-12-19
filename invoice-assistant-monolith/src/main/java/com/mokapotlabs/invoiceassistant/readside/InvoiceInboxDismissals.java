package com.mokapotlabs.invoiceassistant.readside;

import io.quarkus.runtime.StartupEvent;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.interceptor.Interceptor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import javax.sql.DataSource;

/** UI-only dismissal projection; it is never consulted by pipeline execution. */
@ApplicationScoped
public class InvoiceInboxDismissals {
    private static final String CREATE_TABLE_DDL =
            "CREATE TABLE IF NOT EXISTS \"invoice_inbox_dismissal\" ("
                    + "\"document_id\" UUID NOT NULL PRIMARY KEY, "
                    + "\"dismissed_at\" TIMESTAMP WITH TIME ZONE NOT NULL)";

    private final DataSource dataSource;
    private volatile boolean initialized;

    public InvoiceInboxDismissals(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    void initSchema(@Observes @Priority(Interceptor.Priority.APPLICATION + 560) StartupEvent ignored) {
        ensureTable();
    }

    private void ensureTable() {
        if (initialized) {
            return;
        }
        synchronized (this) {
            if (initialized) {
                return;
            }
            try (Connection conn = dataSource.getConnection();
                    Statement stmt = conn.createStatement()) {
                stmt.execute(CREATE_TABLE_DDL);
                initialized = true;
            } catch (SQLException e) {
                throw new IllegalStateException("Failed to initialize invoice_inbox_dismissal table", e);
            }
        }
    }

    public Set<UUID> documentIds() {
        ensureTable();
        String sql = "SELECT \"document_id\" FROM \"invoice_inbox_dismissal\"";
        var ids = new LinkedHashSet<UUID>();
        try (Connection conn = dataSource.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                UUID id = ReadSideSqlSupport.readUuid(rs, "document_id");
                if (id != null) {
                    ids.add(id);
                }
            }
            return Set.copyOf(ids);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to load dismissed invoice ids", e);
        }
    }

    public void dismiss(UUID documentId) {
        ensureTable();
        String sql =
                "MERGE INTO \"invoice_inbox_dismissal\" (\"document_id\", \"dismissed_at\") "
                        + "KEY (\"document_id\") VALUES (?, ?)";
        try (Connection conn = dataSource.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, documentId);
            ps.setObject(2, OffsetDateTime.ofInstant(Instant.now(), ZoneOffset.UTC));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to record invoice dismissal for " + documentId, e);
        }
    }
}
