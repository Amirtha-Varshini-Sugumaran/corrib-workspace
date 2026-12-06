package ie.liffeylabs.reminders.export;

import ie.liffeylabs.reminders.domain.Appointment;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.ServerSideEncryption;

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
        StringBuilder csv = new StringBuilder("appointment_id,patient_id,appt_at,status\n");
        appointments.stream()
                .filter(a -> a.getClinicId() == clinicId)
                .sorted(Comparator.comparing(Appointment::getApptAt))
                .forEach(a -> csv.append(a.getId()).append(',')
                        .append(a.getPatientId() == null ? "" : a.getPatientId()).append(',')
                        .append(a.getApptAt()).append(',')
                        .append(a.getStatus()).append('\n'));
        String key = "exports/clinic-" + clinicId + "/" + today + ".csv";
        s3.putObject(PutObjectRequest.builder()
                        .bucket(bucket)
                        .key(key)
                        .contentType("text/csv")
                        .serverSideEncryption(ServerSideEncryption.AES256)
                        .build(),
                RequestBody.fromString(csv.toString()));
        return key;
    }
}
