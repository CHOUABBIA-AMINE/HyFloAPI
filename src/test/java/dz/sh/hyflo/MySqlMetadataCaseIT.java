package dz.sh.hyflo;

import dz.sh.hyflo.modules.foundation.identity.infrastructure.persistence.UserEmployeeReferenceConstraint;
import dz.sh.hyflo.modules.operation.planning.infrastructure.persistence.PlanningReferenceConstraints;
import dz.sh.hyflo.modules.operation.telemetry.infrastructure.persistence.TelemetryReferenceConstraints;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Testcontainers
@ActiveProfiles("dev")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "hyflo.identity.jwt-key=AAECAwQFBgcICQoLDA0ODxAREhMUFRYXGBkaGxwdHh8=",
        "spring.jpa.show-sql=false"
})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class MySqlMetadataCaseIT {

    @Container
    static final MySQLContainer MYSQL = new MySQLContainer("mysql:8.4")
            .withCommand("--lower-case-table-names=1")
            .withDatabaseName("hyflo_case_test")
            .withUsername("hyflo_test")
            .withPassword("synthetic-db-password");

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
    }

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    Environment environment;

    @Test
    void startsOnFreshLowercaseMetadataAndPreservesRequiredConstraints() {
        assertThat(jdbc.queryForObject("SELECT @@lower_case_table_names", Integer.class)).isEqualTo(1);
        assertThat(environment.getProperty("spring.jpa.hibernate.ddl-auto")).isEqualTo("update");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM T_10_01_08", Long.class)).isZero();
        assertThat(jdbc.queryForList("""
                SELECT CONCAT(TABLE_NAME, '.', COLUMN_NAME, ':', NON_UNIQUE)
                FROM information_schema.STATISTICS
                WHERE TABLE_SCHEMA=DATABASE() AND BINARY TABLE_NAME='t_10_01_08'
                  AND INDEX_NAME='T_10_01_08_UK_03'
                """, String.class)).containsExactly("t_10_01_08.F_03:0");
        assertThat(jdbc.queryForObject("""
                SELECT IS_NULLABLE FROM information_schema.COLUMNS
                WHERE TABLE_SCHEMA=DATABASE() AND BINARY TABLE_NAME='t_10_01_08' AND COLUMN_NAME='F_03'
                """, String.class)).isEqualTo("YES");
        assertRestrictiveKey("T_10_01_08_FK_04", "t_10_01_08", "F_03", "t_10_02_09");
        assertRestrictiveKey("T_40_01_08_FK_01", "t_40_01_08", "F_09", "t_10_03_12");
        assertRestrictiveKey("T_40_01_11_FK_01", "t_40_01_11", "F_23", "t_10_03_11");
        assertRestrictiveKey("T_40_03_08_FK_02", "t_40_03_08", "F_09", "t_60_01_06");

        var identity = new UserEmployeeReferenceConstraint(jdbc, environment);
        jdbc.execute("ALTER TABLE T_10_01_08 DROP FOREIGN KEY T_10_01_08_FK_04");
        jdbc.execute("ALTER TABLE T_10_01_08 DROP INDEX T_10_01_08_UK_03");
        assertThatThrownBy(identity::afterPropertiesSet).isInstanceOf(IllegalStateException.class)
                .hasMessage("Required employee uniqueness constraint is invalid");
        jdbc.execute("ALTER TABLE T_10_01_08 ADD INDEX T_10_01_08_UK_03 (F_03)");
        assertThatThrownBy(identity::afterPropertiesSet).isInstanceOf(IllegalStateException.class)
                .hasMessage("Required employee uniqueness constraint is invalid");

        var planning = new PlanningReferenceConstraints(jdbc, environment);
        jdbc.execute("ALTER TABLE T_40_03_08 DROP FOREIGN KEY T_40_03_08_FK_02");
        jdbc.execute("""
                ALTER TABLE T_40_03_08 ADD CONSTRAINT T_40_03_08_FK_02
                FOREIGN KEY (F_09) REFERENCES T_10_03_12 (F_00) ON DELETE RESTRICT ON UPDATE RESTRICT
                """);
        assertThatThrownBy(planning::afterPropertiesSet).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("T_40_03_08_FK_02");

        var telemetry = new TelemetryReferenceConstraints(jdbc, environment);
        jdbc.execute("ALTER TABLE T_40_01_11 DROP FOREIGN KEY T_40_01_11_FK_01");
        jdbc.execute("""
                ALTER TABLE T_40_01_11 ADD CONSTRAINT T_40_01_11_FK_01
                FOREIGN KEY (F_23) REFERENCES T_10_03_11 (F_00) ON DELETE CASCADE ON UPDATE RESTRICT
                """);
        assertThatThrownBy(telemetry::afterPropertiesSet).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("T_40_01_11_FK_01");
        jdbc.execute("CREATE TABLE T_40_01_06 (F_00 BIGINT PRIMARY KEY)");
        assertThatThrownBy(telemetry::afterPropertiesSet).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Obsolete Telemetry catalogs");
    }

    private void assertRestrictiveKey(String key, String table, String column, String target) {
        assertThat(jdbc.queryForList("""
                SELECT CONCAT(K.TABLE_NAME,'.',K.COLUMN_NAME,'->',K.REFERENCED_TABLE_NAME,'.',K.REFERENCED_COLUMN_NAME)
                FROM information_schema.KEY_COLUMN_USAGE K
                JOIN information_schema.REFERENTIAL_CONSTRAINTS R
                  ON K.CONSTRAINT_SCHEMA=R.CONSTRAINT_SCHEMA AND K.CONSTRAINT_NAME=R.CONSTRAINT_NAME
                  AND K.TABLE_NAME=R.TABLE_NAME
                WHERE K.CONSTRAINT_SCHEMA=DATABASE() AND K.REFERENCED_TABLE_SCHEMA=DATABASE()
                  AND K.CONSTRAINT_NAME=? AND R.DELETE_RULE IN ('RESTRICT','NO ACTION')
                  AND R.UPDATE_RULE IN ('RESTRICT','NO ACTION')
                """, String.class, key)).containsExactly(table + "." + column + "->" + target + ".F_00");
    }
}
