package fr.ephemere.identity.domain;

/**
 * The changeable fields of a profile, as received (contract ProfileUpdate). The sex and the birth date
 * are not part of it: a correction goes through the moderator (SPEC §4.1).
 */
public record ProfileUpdate(String department, Boolean showSexToInterlocutor) {
}
