package ie.liffeylabs.reminders.acceptance;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ie.liffeylabs.reminders.security.TokenService;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/** LL-52 acceptance: signed tokens. */
@SpringBootTest
@AutoConfigureMockMvc
class LL52AcceptanceTest {

    @Autowired
    TokenService tokens;

    @Autowired
    MockMvc mvc;

    @Test
    void roundTrip() {
        String t = tokens.sign(Map.of("user", 7, "clinicId", 3), "s3cret");
        assertThat(tokens.verify(t, "s3cret")).containsEntry("user", 7).containsEntry("clinicId", 3);
    }

    @Test
    void formatIsBodyDotHexSignature() {
        String t = tokens.sign(Map.of("b", 2, "a", 1), "k");
        String[] parts = t.split("\\.");
        assertThat(parts).hasSize(2);
        assertThat(parts[1]).hasSize(64).matches("[0-9a-f]+");
        String json = new String(Base64.getUrlDecoder().decode(parts[0]), StandardCharsets.UTF_8);
        assertThat(json).isEqualTo("{\"a\":1,\"b\":2}");
        assertThat(parts[0]).doesNotContain("=");
    }

    @Test
    void wrongSecretTamperedOrMalformedIsNull() {
        assertThat(tokens.verify(tokens.sign(Map.of("a", 1), "k"), "other")).isNull();
        String real = tokens.sign(Map.of("role", "receptionist", "user", 7), "k");
        String fake = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"role\":\"clinic_admin\",\"user\":7}".getBytes(StandardCharsets.UTF_8));
        assertThat(tokens.verify(fake + real.substring(real.indexOf('.')), "k")).isNull();
        assertThat(tokens.verify("not-a-token", "k")).isNull();
        assertThat(tokens.verify("", "k")).isNull();
        assertThat(tokens.verify("abc.def", "k")).isNull();
        assertThat(tokens.verify("a.b.c", "k")).isNull();
    }

    @Test
    void apiRejectsAForgedToken() throws Exception {
        String forged = tokens.sign(Map.of("user", 1, "role", "clinic_admin", "clinicId", 3), "not-the-server-secret");
        mvc.perform(get("/v1/appointments/1").header("Authorization", "Bearer " + forged))
                .andExpect(status().isUnauthorized());
    }
}
