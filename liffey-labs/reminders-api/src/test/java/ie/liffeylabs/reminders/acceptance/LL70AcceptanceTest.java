package ie.liffeylabs.reminders.acceptance;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import ie.liffeylabs.reminders.domain.Appointment;
import ie.liffeylabs.reminders.export.ExportService;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.ServerSideEncryption;

/** LL-70 acceptance: GDPR-safe CSV export to S3 (S3 mocked with Mockito; ./corrib live LL-70 uses LocalStack). */
class LL70AcceptanceTest {

    static final List<Appointment> DATA = List.of(
            new Appointment(2L, 3L, "P2", "Brian Walsh", "+353861112223", LocalDateTime.of(2026, 12, 9, 15, 30), "BOOKED"),
            new Appointment(3L, 4L, "P3", "Ciara Doyle", "+353851239876", LocalDateTime.of(2026, 12, 10, 9, 15), "BOOKED"),
            new Appointment(1L, 3L, "P1", "Aoife Byrne", "+353871234567", LocalDateTime.of(2026, 12, 9, 14, 0), "BOOKED"));

    @Test
    void exportsOnlyThatClinicWithoutPersonalData() throws Exception {
        S3Client s3 = mock(S3Client.class);
        String key = new ExportService().exportAppointments(s3, "liffey-exports", 3, DATA, LocalDate.of(2026, 12, 5));
        assertThat(key).isEqualTo("exports/clinic-3/2026-12-05.csv");

        ArgumentCaptor<PutObjectRequest> req = ArgumentCaptor.forClass(PutObjectRequest.class);
        ArgumentCaptor<RequestBody> body = ArgumentCaptor.forClass(RequestBody.class);
        verify(s3).putObject(req.capture(), body.capture());
        assertThat(req.getValue().bucket()).isEqualTo("liffey-exports");
        assertThat(req.getValue().key()).isEqualTo(key);
        assertThat(req.getValue().contentType()).startsWith("text/csv");
        assertThat(req.getValue().serverSideEncryption()).isEqualTo(ServerSideEncryption.AES256);

        String csv;
        try (InputStream in = body.getValue().contentStreamProvider().newStream()) {
            csv = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        List<String> rows = csv.lines().toList();
        assertThat(rows.get(0)).isEqualTo("appointment_id,patient_id,appt_at,status");
        assertThat(rows.subList(1, rows.size())).extracting(r -> r.split(",")[0]).containsExactly("1", "2");
        assertThat(csv).doesNotContain("Aoife").doesNotContain("+353");
    }
}
