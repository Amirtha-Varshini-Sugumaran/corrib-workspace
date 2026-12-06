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
        return false;
    }
}
