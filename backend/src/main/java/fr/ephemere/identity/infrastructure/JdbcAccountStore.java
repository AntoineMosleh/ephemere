package fr.ephemere.identity.infrastructure;

import fr.ephemere.identity.application.AlreadyRegisteredException;
import fr.ephemere.identity.application.port.AccountStore;
import fr.ephemere.identity.domain.Account;
import fr.ephemere.identity.domain.AccountId;
import fr.ephemere.identity.domain.Department;
import fr.ephemere.identity.domain.EmailAddress;
import fr.ephemere.identity.domain.Sex;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/** Accounts in PostgreSQL, with plain SQL: the schema is the Flyway migrations. */
@Component
class JdbcAccountStore implements AccountStore {

    private final JdbcClient jdbc;

    JdbcAccountStore(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void add(Account account) {
        try {
            jdbc.sql("""
                    INSERT INTO account (id, email, birth_date, sex, department, show_sex_to_interlocutor,
                                         adult_certified_at, terms_accepted_at)
                    VALUES (:id, :email, :birthDate, :sex, :department, :showSex, :adultCertifiedAt, :termsAcceptedAt)
                    """)
                    .param("id", account.id().value())
                    .param("email", account.email().value())
                    .param("birthDate", account.birthDate())
                    .param("sex", account.sex().name())
                    .param("department", account.department().map(Department::code).orElse(null))
                    .param("showSex", account.showSexToInterlocutor())
                    .param("adultCertifiedAt", utc(account.adultCertifiedAt()))
                    .param("termsAcceptedAt", utc(account.termsAcceptedAt()))
                    .update();
        } catch (DuplicateKeyException exception) {
            throw new AlreadyRegisteredException();
        }
    }

    @Override
    public void update(Account account) {
        jdbc.sql("UPDATE account SET department = :department, show_sex_to_interlocutor = :showSex WHERE id = :id")
                .param("department", account.department().map(Department::code).orElse(null))
                .param("showSex", account.showSexToInterlocutor())
                .param("id", account.id().value())
                .update();
    }

    @Override
    public Optional<Account> findByEmail(EmailAddress email) {
        return jdbc.sql("SELECT * FROM account WHERE email = :email")
                .param("email", email.value())
                .query(JdbcAccountStore::account)
                .optional();
    }

    private static Account account(ResultSet row, int rowNumber) throws SQLException {
        return new Account(
                new AccountId(row.getObject("id", UUID.class)),
                new EmailAddress(row.getString("email")),
                row.getObject("birth_date", LocalDate.class),
                Sex.valueOf(row.getString("sex")),
                Optional.ofNullable(row.getString("department")).map(Department::new),
                row.getBoolean("show_sex_to_interlocutor"),
                instant(row, "adult_certified_at"),
                instant(row, "terms_accepted_at"));
    }

    /** The PostgreSQL driver maps timestamptz to OffsetDateTime, not to Instant. */
    private static OffsetDateTime utc(Instant instant) {
        return instant.atOffset(ZoneOffset.UTC);
    }

    private static Instant instant(ResultSet row, String column) throws SQLException {
        return row.getObject(column, OffsetDateTime.class).toInstant();
    }
}
