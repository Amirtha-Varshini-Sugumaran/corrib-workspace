package ie.liffeylabs.reminders.acceptance;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ie.liffeylabs.reminders.domain.Appointment;
import ie.liffeylabs.reminders.security.AccessPolicy;
import ie.liffeylabs.reminders.security.ClinicUser;
import ie.liffeylabs.reminders.security.TokenService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/** LL-53 acceptance: tenant isolation. Other clinics' data looks like "not found". Needs LL-52. */
@SpringBootTest
@AutoConfigureMockMvc
class LL53AcceptanceTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    TokenService tokens;

    @Value("${liffey.secret}")
    String secret;

    final AccessPolicy policy = new AccessPolicy();

    static Appointment appt(long clinicId, String patientId) {
        return new Appointment(99L, clinicId, patientId, "x", "x", LocalDateTime.of(2026, 12, 9, 9, 0), "BOOKED");
    }

    static ClinicUser user(String role, Long clinicId, String patientId, List<Long> granted) {
        return new ClinicUser(1L, role, clinicId, patientId, granted);
    }

    @Test
    void rules() {
        assertThat(policy.canView(user("receptionist", 3L, null, null), appt(3, "P1"))).isTrue();
        assertThat(policy.canView(user("receptionist", 3L, null, null), appt(4, "P1"))).isFalse();
        assertThat(policy.canView(user("clinic_admin", 4L, null, null), appt(4, "P9"))).isTrue();
        assertThat(policy.canView(user("patient", null, "P1", null), appt(3, "P1"))).isTrue();
        assertThat(policy.canView(user("patient", null, "P1", null), appt(3, "P2"))).isFalse();
        assertThat(policy.canView(user("patient", null, null, null), appt(3, null))).isFalse();
        assertThat(policy.canView(user("support", null, null, List.of(7L)), appt(7, "P4"))).isTrue();
        assertThat(policy.canView(user("support", null, null, List.of(3L)), appt(7, "P4"))).isFalse();
        assertThat(policy.canView(user("intern", 3L, null, null), appt(3, "P1"))).isFalse();
    }

    String bearer(String role, long clinicId) {
        return "Bearer " + tokens.sign(Map.of("user", 1, "role", role, "clinicId", clinicId), secret);
    }

    @Test
    void ownClinicIsOk() throws Exception {
        mvc.perform(get("/v1/appointments/2").header("Authorization", bearer("receptionist", 3)))
                .andExpect(status().isOk());
    }

    @Test
    void otherClinicIs404Not403() throws Exception {
        mvc.perform(get("/v1/appointments/3").header("Authorization", bearer("receptionist", 3)))
                .andExpect(status().isNotFound());
    }

    @Test
    void noPersonalFieldsReturned() throws Exception {
        mvc.perform(get("/v1/appointments/1").header("Authorization", bearer("clinic_admin", 3)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phone").doesNotExist())
                .andExpect(jsonPath("$.patientName").doesNotExist());
    }
}
