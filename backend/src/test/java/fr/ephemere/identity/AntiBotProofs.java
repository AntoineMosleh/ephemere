package fr.ephemere.identity;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/** Fetches challenges from the API and solves them, as the front does before a registration or a call. */
public final class AntiBotProofs {

    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final TypeReference<Map<String, Object>> JSON_OBJECT = new TypeReference<>() {
    };

    private AntiBotProofs() {
    }

    /** A real proof, ready to be sent once. */
    public static String solved(MockMvc mockMvc) throws Exception {
        return AntiBotSolver.solve(challenge(mockMvc));
    }

    /** A challenge content, fetched from a random test address so that tests never share a rate limit. */
    public static Map<String, Object> challenge(MockMvc mockMvc) throws Exception {
        String response = mockMvc.perform(get("/api/anti-bot-challenge").with(request -> {
                    request.setRemoteAddr(randomTestAddress());
                    return request;
                }))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        @SuppressWarnings("unchecked")
        Map<String, Object> challenge = (Map<String, Object>) JSON.readValue(response, JSON_OBJECT).get("challenge");
        return challenge;
    }

    /** An address of the 198.18.0.0/15 range, reserved for tests (RFC 2544): never a real person. */
    public static String randomTestAddress() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        return "198." + (18 + random.nextInt(2)) + "." + random.nextInt(256) + "." + random.nextInt(1, 255);
    }
}
