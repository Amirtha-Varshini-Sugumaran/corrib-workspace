package ie.liffeylabs.reminders.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.time.LocalDateTime;

/** An appointment at one clinic. patientName and phone are personal data: never return or log them. */
@Entity
public class Appointment {

    @Id
    private Long id;

    @Column(nullable = false)
    private Long clinicId;

    private String patientId;
    private String patientName;
    private String phone;

    @Column(nullable = false)
    private LocalDateTime apptAt;

    @Column(nullable = false)
    private String status;

    protected Appointment() {
        // for JPA
    }

    public Appointment(Long id, Long clinicId, String patientId, String patientName, String phone,
                       LocalDateTime apptAt, String status) {
        this.id = id;
        this.clinicId = clinicId;
        this.patientId = patientId;
        this.patientName = patientName;
        this.phone = phone;
        this.apptAt = apptAt;
        this.status = status;
    }

    public Long getId() { return id; }
    public Long getClinicId() { return clinicId; }
    public String getPatientId() { return patientId; }
    public String getPatientName() { return patientName; }
    public String getPhone() { return phone; }
    public LocalDateTime getApptAt() { return apptAt; }
    public String getStatus() { return status; }
}
