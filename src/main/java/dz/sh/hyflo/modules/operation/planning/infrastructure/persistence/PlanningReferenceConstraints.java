/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : PlanningReferenceConstraints
 * @CreatedOn   : 11-29-2026
 * @UpdatedOn   : 11-29-2026
 *
 * @Type        : Class
 * @Layer       : Persistence
 * @Module      : Modules / Operation / Planning
 * @Package     : dz.sh.hyflo.modules.operation.planning.infrastructure.persistence
 *
 * @Description : Guards the restrictive scalar foreign key for forecast run provenance.
 */

package dz.sh.hyflo.modules.operation.planning.infrastructure.persistence;

import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.DependsOn;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@DependsOn("entityManagerFactory")
public class PlanningReferenceConstraints implements InitializingBean, DisposableBean {
    private static final String KEY = "T_40_03_08_FK_02";
    private static final String ADD_KEY = """
            ALTER TABLE T_40_03_08 ADD CONSTRAINT T_40_03_08_FK_02
            FOREIGN KEY (F_09) REFERENCES T_60_01_06 (F_00) ON DELETE RESTRICT ON UPDATE RESTRICT
            """;
    private final JdbcTemplate jdbc;
    private final Environment environment;
    private boolean testConstraintManaged;

    public PlanningReferenceConstraints(JdbcTemplate jdbc, Environment environment) {
        this.jdbc = jdbc;
        this.environment = environment;
    }

    @Override
    public void afterPropertiesSet() {
        if (!validColumn("T_40_03_08", "F_09", "YES") || !validColumn("T_60_01_06", "F_00", "NO")
                || !exactTargetPrimaryKey()) {
            throw new IllegalStateException("Invalid forecast provenance columns for " + KEY);
        }
        if (validForeignKey()) {
            return;
        }

        String mode = environment.getProperty("spring.jpa.hibernate.ddl-auto", "validate");
        boolean test = "create-drop".equals(mode) && environment.acceptsProfiles(Profiles.of("test"));
        boolean dev = "update".equals(mode) && environment.acceptsProfiles(Profiles.of("dev"));
        if ((!test && !dev) || declaredKeyCount() != 0L
                || jdbc.queryForObject("SELECT COUNT(*) FROM T_40_03_08", Long.class) != 0L) {
            throw invalidKey();
        }
        jdbc.execute(ADD_KEY);
        testConstraintManaged = test;
        if (!validForeignKey()) {
            throw invalidKey();
        }
    }

    // Numeric table identifiers have a single letter prefix. Fold it only when MySQL stores lowercase names.
    private boolean validColumn(String table, String column, String nullable) {
        return jdbc.queryForObject("""
                SELECT COUNT(*) FROM information_schema.COLUMNS
                WHERE TABLE_SCHEMA=DATABASE()
                    AND BINARY TABLE_NAME=BINARY CONCAT(IF(@@lower_case_table_names=1, 't', 'T'), SUBSTRING(?, 2))
                    AND COLUMN_NAME=? AND IS_NULLABLE=? AND DATA_TYPE='bigint'
                    AND COLUMN_TYPE NOT LIKE '%unsigned%'
                """, Long.class, table, column, nullable) == 1L;
    }

    private boolean exactTargetPrimaryKey() {
        return jdbc.queryForObject("""
                SELECT IF(COUNT(*)=1 AND COALESCE(SUM(COLUMN_NAME='F_00' AND SEQ_IN_INDEX=1 AND NON_UNIQUE=0),0)=1,1,0)
                FROM information_schema.STATISTICS
                WHERE TABLE_SCHEMA=DATABASE() AND BINARY TABLE_NAME=BINARY IF(@@lower_case_table_names=1, 't_60_01_06', 'T_60_01_06') AND INDEX_NAME='PRIMARY'
                """, Long.class) == 1L;
    }

    private long declaredKeyCount() {
        return jdbc.queryForObject("""
                SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS
                WHERE CONSTRAINT_SCHEMA=DATABASE() AND CONSTRAINT_NAME=?
                """, Long.class, KEY);
    }

    private boolean validForeignKey() {
        return declaredKeyCount() == 1L && jdbc.queryForObject("""
                SELECT COUNT(*) FROM information_schema.KEY_COLUMN_USAGE K
                JOIN information_schema.REFERENTIAL_CONSTRAINTS R
                  ON R.CONSTRAINT_SCHEMA=K.CONSTRAINT_SCHEMA AND R.CONSTRAINT_NAME=K.CONSTRAINT_NAME
                  AND R.TABLE_NAME=K.TABLE_NAME
                WHERE K.CONSTRAINT_SCHEMA=DATABASE() AND K.TABLE_SCHEMA=DATABASE()
                  AND BINARY K.TABLE_NAME=BINARY IF(@@lower_case_table_names=1, 't_40_03_08', 'T_40_03_08') AND BINARY K.CONSTRAINT_NAME=BINARY ?
                  AND K.COLUMN_NAME='F_09' AND K.REFERENCED_TABLE_SCHEMA=DATABASE()
                  AND BINARY K.REFERENCED_TABLE_NAME=BINARY IF(@@lower_case_table_names=1, 't_60_01_06', 'T_60_01_06') AND K.REFERENCED_COLUMN_NAME='F_00'
                  AND R.UNIQUE_CONSTRAINT_SCHEMA=DATABASE() AND R.UNIQUE_CONSTRAINT_NAME='PRIMARY'
                  AND R.DELETE_RULE IN ('RESTRICT','NO ACTION') AND R.UPDATE_RULE IN ('RESTRICT','NO ACTION')
                  AND (SELECT COUNT(*) FROM information_schema.KEY_COLUMN_USAGE M
                       WHERE M.CONSTRAINT_SCHEMA=K.CONSTRAINT_SCHEMA AND M.TABLE_NAME=K.TABLE_NAME
                         AND M.CONSTRAINT_NAME=K.CONSTRAINT_NAME)=1
                """, Long.class, KEY) == 1L;
    }

    private static IllegalStateException invalidKey() {
        return new IllegalStateException("Invalid reference constraint " + KEY);
    }

    @Override
    public void destroy() {
        if (testConstraintManaged && validForeignKey()) {
            jdbc.execute("ALTER TABLE T_40_03_08 DROP FOREIGN KEY " + KEY);
            testConstraintManaged = false;
        }
    }
}
