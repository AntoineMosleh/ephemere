-- Accounts of people who completed their first sign-in (ticket #54, ADR 0009: minimal data).
-- The e-mail is the sign-in identifier; it is never shown to other people.
CREATE TABLE ephemere.account (
    id                        uuid         PRIMARY KEY,
    email                     varchar(254) NOT NULL UNIQUE,
    birth_date                date         NOT NULL,
    sex                       varchar(11)  NOT NULL CHECK (sex IN ('MALE', 'FEMALE', 'UNDISCLOSED')),
    department                varchar(3),
    show_sex_to_interlocutor  boolean      NOT NULL,
    -- Declared adulthood (P7) and consent to the terms, dated by the server.
    adult_certified_at        timestamptz  NOT NULL,
    terms_accepted_at         timestamptz  NOT NULL
);
