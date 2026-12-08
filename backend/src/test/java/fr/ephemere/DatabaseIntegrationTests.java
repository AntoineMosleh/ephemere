package fr.ephemere;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class DatabaseIntegrationTests {

    private static final String INSUFFICIENT_PRIVILEGE = "42501";

    private final JdbcTemplate jdbc;

    @Autowired
    DatabaseIntegrationTests(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Test
    void should_connect_as_the_application_account_which_is_not_superuser() {
        assertThat(jdbc.queryForObject("select current_user", String.class)).isEqualTo("ephemere_app");
        assertThat(jdbc.queryForObject("select rolsuper from pg_roles where rolname = current_user", Boolean.class))
                .isFalse();
    }

    @Test
    void should_apply_the_flyway_migrations_at_startup() {
        assertThat(jdbc.queryForObject(
                "select count(*) from ephemere.flyway_schema_history where success", Integer.class))
                .isPositive();
        assertThat(jdbc.queryForObject(
                "select count(*) from ephemere.flyway_schema_history where not success", Integer.class))
                .isZero();
    }

    @Test
    void should_deny_schema_changes_to_the_application_account() {
        assertThatThrownBy(() -> jdbc.execute("create table ephemere.forbidden (id int)"))
                .isInstanceOf(DataAccessException.class)
                .rootCause()
                .isInstanceOfSatisfying(SQLException.class,
                        exception -> assertThat(exception.getSQLState()).isEqualTo(INSUFFICIENT_PRIVILEGE));
    }

    @Test
    void should_let_the_application_account_read_and_write_tables_created_by_migrations() throws SQLException {
        try (Connection migration = DriverManager.getConnection(TestcontainersConfiguration.postgresUrl(),
                "ephemere_migration", TestcontainersConfiguration.MIGRATION_PASSWORD);
             Statement statement = migration.createStatement()) {
            statement.execute("create table ephemere.privilege_probe (id int primary key)");
            try {
                jdbc.update("insert into ephemere.privilege_probe (id) values (1)");
                assertThat(jdbc.queryForObject("select count(*) from ephemere.privilege_probe", Integer.class))
                        .isEqualTo(1);
            } finally {
                statement.execute("drop table ephemere.privilege_probe");
            }
        }
    }
}
