/**
 * Anti-bot verification offered to the other modules (S9, ticket #96): {@code calls} checks the proof
 * of a call creation with it. Nothing else of {@code identity} is reachable from outside.
 */
@NamedInterface("antibot")
package fr.ephemere.identity.antibot;

import org.springframework.modulith.NamedInterface;
