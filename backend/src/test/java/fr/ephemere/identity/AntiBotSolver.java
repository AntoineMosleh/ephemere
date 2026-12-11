package fr.ephemere.identity;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import org.altcha.altcha.v2.Altcha;
import tools.jackson.databind.json.JsonMapper;

/** Solves an anti-bot challenge the way the widget does, so that tests send a real proof. */
public final class AntiBotSolver {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    private AntiBotSolver() {
    }

    /** Returns the Base64 proof for the challenge content given by GET /anti-bot-challenge. */
    public static String solve(Map<String, Object> challenge) {
        try {
            Altcha.Challenge parsed = Altcha.parsePayload(encode(challenge, 0, "")).challenge();
            Altcha.Solution solution = Altcha.solveChallenge(parsed, Altcha.pbkdf2());
            return encode(challenge, solution.counter(), solution.derivedKey());
        } catch (Exception exception) {
            throw new IllegalStateException("The test could not solve the challenge", exception);
        }
    }

    /** Returns a well-formed proof for the challenge, with a wrong solution. */
    public static String wrongSolution(Map<String, Object> challenge) {
        return encode(challenge, 1, "00".repeat(32));
    }

    private static String encode(Map<String, Object> challenge, long counter, String derivedKey) {
        String payload = JSON.writeValueAsString(Map.of(
                "challenge", challenge,
                "solution", Map.of("counter", counter, "derivedKey", derivedKey)));
        return Base64.getEncoder().encodeToString(payload.getBytes(StandardCharsets.UTF_8));
    }
}
