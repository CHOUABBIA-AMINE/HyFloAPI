/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : TelemetryReferenceConstraints
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Persistence
 * @Module      : Modules / Operation / Telemetry
 * @Package     : dz.sh.hyflo.modules.operation.telemetry.infrastructure.persistence
 *
 * @Description : Preserves the two existing Telemetry foreign keys across Reference ownership transfer.
 */

package dz.sh.hyflo.modules.operation.telemetry.infrastructure.persistence;

import java.util.List;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.DependsOn;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@DependsOn("entityManagerFactory")
public class TelemetryReferenceConstraints implements InitializingBean, DisposableBean {
    private record Key(String table, String column, String name, String target, String nullable) { }
    private static final List<Key> KEYS = List.of(
            new Key("T_40_01_08", "F_09", "T_40_01_08_FK_01", "T_10_03_12", "NO"),
            new Key("T_40_01_11", "F_23", "T_40_01_11_FK_01", "T_10_03_11", "YES"));
    private final JdbcTemplate jdbc;
    private final Environment environment;
    private boolean testConstraintManaged;

    public TelemetryReferenceConstraints(JdbcTemplate jdbc, Environment environment) {
        this.jdbc = jdbc;
        this.environment = environment;
    }

    @Override
    public void afterPropertiesSet() {
        String mode = environment.getProperty("spring.jpa.hibernate.ddl-auto", "validate");
        boolean test = "create-drop".equals(mode) && environment.acceptsProfiles(Profiles.of("test"));
        boolean dev = "update".equals(mode) && environment.acceptsProfiles(Profiles.of("dev"));
        // The owner approved only a fresh schema. Never silently admit the old layout.
        if (jdbc.queryForObject("""
                SELECT COUNT(*) FROM information_schema.TABLES
                WHERE TABLE_SCHEMA=DATABASE() AND BINARY TABLE_NAME IN (
                    BINARY IF(@@lower_case_table_names=1, 't_40_01_06', 'T_40_01_06'),
                    BINARY IF(@@lower_case_table_names=1, 't_40_01_07', 'T_40_01_07'))
                """, Long.class) != 0L) {
            throw new IllegalStateException("Obsolete Telemetry catalogs require a reviewed schema transition");
        }
        for (Key key : KEYS) {
            if (!validColumn(key)) throw new IllegalStateException("Invalid reference column " + key.name());
            if (!validForeignKey(key)) {
                if ((!test && !dev) || nameCount(key) != 0
                        || jdbc.queryForObject("SELECT COUNT(*) FROM " + key.table(), Long.class) != 0L) {
                    throw new IllegalStateException("Invalid reference constraint " + key.name());
                }
                jdbc.execute("ALTER TABLE " + key.table() + " ADD CONSTRAINT " + key.name()
                        + " FOREIGN KEY (" + key.column() + ") REFERENCES " + key.target()
                        + "(F_00) ON DELETE RESTRICT ON UPDATE RESTRICT");
            }
            if (!validForeignKey(key)) throw new IllegalStateException("Invalid reference constraint " + key.name());
        }
        testConstraintManaged = test;
    }

    // Numeric table identifiers have a single letter prefix. Fold it only when MySQL stores lowercase names.
    private boolean validColumn(Key key) {
        return jdbc.queryForObject("""
                SELECT COUNT(*) FROM information_schema.COLUMNS
                WHERE TABLE_SCHEMA=DATABASE()
                    AND BINARY TABLE_NAME=BINARY CONCAT(IF(@@lower_case_table_names=1, 't', 'T'), SUBSTRING(?, 2))
                    AND COLUMN_NAME=? AND IS_NULLABLE=? AND DATA_TYPE='bigint'
                """, Long.class, key.table(), key.column(), key.nullable()) == 1L;
    }

    private long nameCount(Key key) {
        return jdbc.queryForObject("""
                SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS
                WHERE CONSTRAINT_SCHEMA=DATABASE()
                    AND BINARY TABLE_NAME=BINARY CONCAT(IF(@@lower_case_table_names=1, 't', 'T'), SUBSTRING(?, 2))
                    AND CONSTRAINT_NAME=?
                """, Long.class, key.table(), key.name());
    }

    private boolean validForeignKey(Key key) {
        return nameCount(key) == 1L
                && jdbc.queryForObject("""
                    SELECT COUNT(*) FROM information_schema.KEY_COLUMN_USAGE
                    WHERE CONSTRAINT_SCHEMA=DATABASE()
                        AND BINARY TABLE_NAME=BINARY CONCAT(IF(@@lower_case_table_names=1, 't', 'T'), SUBSTRING(?, 2))
                        AND CONSTRAINT_NAME=?
                    """, Long.class, key.table(), key.name()) == 1L
                && jdbc.queryForObject("""
                    SELECT COUNT(*) FROM information_schema.KEY_COLUMN_USAGE
                    WHERE CONSTRAINT_SCHEMA=DATABASE()
                        AND BINARY TABLE_NAME=BINARY CONCAT(IF(@@lower_case_table_names=1, 't', 'T'), SUBSTRING(?, 2))
                        AND CONSTRAINT_NAME=?
                        AND COLUMN_NAME=? AND REFERENCED_TABLE_SCHEMA=DATABASE()
                        AND BINARY REFERENCED_TABLE_NAME=BINARY CONCAT(IF(@@lower_case_table_names=1, 't', 'T'), SUBSTRING(?, 2)) AND REFERENCED_COLUMN_NAME='F_00'
                    """, Long.class, key.table(), key.name(), key.column(), key.target()) == 1L
                && jdbc.queryForObject("""
                    SELECT COUNT(*) FROM information_schema.REFERENTIAL_CONSTRAINTS
                    WHERE CONSTRAINT_SCHEMA=DATABASE()
                        AND BINARY TABLE_NAME=BINARY CONCAT(IF(@@lower_case_table_names=1, 't', 'T'), SUBSTRING(?, 2))
                        AND CONSTRAINT_NAME=?
                        AND DELETE_RULE IN ('RESTRICT','NO ACTION') AND UPDATE_RULE IN ('RESTRICT','NO ACTION')
                    """, Long.class, key.table(), key.name()) == 1L;
    }

    @Override
    public void destroy() {
        if (testConstraintManaged) {
            for (Key key : KEYS) {
                if (validForeignKey(key)) {
                    jdbc.execute("ALTER TABLE " + key.table() + " DROP FOREIGN KEY " + key.name());
                }
            }
        }
    }
}
