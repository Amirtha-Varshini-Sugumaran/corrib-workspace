package ie.liffeylabs.reminders.security;

import ie.liffeylabs.reminders.domain.Appointment;
import org.springframework.stereotype.Component;

@Component
public class AccessPolicy {

    /**
     * LL-53: deny by default.
     * receptionist / clinic_admin -> own clinic only
     * patient -> own patientId only (never when the user's patientId is null)
     * support -> clinics listed in user.granted()
     */
    public boolean canView(ClinicUser user, Appointment appt) {
        if (user == null || user.role() == null) {
            return false;
        }
        return switch (user.role()) {
            case "receptionist", "clinic_admin" ->
                    user.clinicId() != null && user.clinicId().equals(appt.getClinicId());
            case "patient" -> user.patientId() != null && user.patientId().equals(appt.getPatientId());
            case "support" -> user.granted().contains(appt.getClinicId());
            default -> false;
        };
    }
}
