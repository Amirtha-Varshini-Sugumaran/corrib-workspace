package ie.liffeylabs.reminders.export;

import ie.liffeylabs.reminders.domain.Appointment;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.S3Client;

@Service
public class ExportService {

    /**
     * LL-70: export a clinic's appointments to S3 as CSV for their records.
     * - key: exports/clinic-<clinicId>/<today>.csv
     * - columns, in this order: appointment_id,patient_id,appt_at,status
     * - NO patient names or phone numbers (GDPR data minimisation)
     * - only that clinic's appointments, sorted by apptAt
     * - contentType text/csv, serverSideEncryption AES256
     * Return the key.
     */
    public String exportAppointments(S3Client s3, String bucket, long clinicId,
                                     List<Appointment> appointments, LocalDate today) {
        throw new UnsupportedOperationException("LL-70");
    }
}
