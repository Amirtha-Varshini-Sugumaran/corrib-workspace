package ie.liffeylabs.reminders.security;

import java.util.List;

/** The signed-in user, read from the bearer token. */
public record ClinicUser(Long user, String role, Long clinicId, String patientId, List<Long> granted) {

    public ClinicUser {
        granted = granted == null ? List.of() : List.copyOf(granted);
    }
}
