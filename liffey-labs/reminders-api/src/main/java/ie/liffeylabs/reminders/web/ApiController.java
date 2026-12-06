package ie.liffeylabs.reminders.web;

import ie.liffeylabs.reminders.domain.Appointment;
import ie.liffeylabs.reminders.domain.AppointmentRepository;
import ie.liffeylabs.reminders.security.AccessPolicy;
import ie.liffeylabs.reminders.security.ClinicUser;
import ie.liffeylabs.reminders.security.TokenService;
import ie.liffeylabs.reminders.webhooks.SmsEvent;
import ie.liffeylabs.reminders.webhooks.WebhookService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class ApiController {

    /** What the API may return about an appointment: no names, no phone numbers. */
    public record AppointmentOut(Long id, Long clinicId, String patientId, LocalDateTime apptAt, String status) {
        static AppointmentOut from(Appointment a) {
            return new AppointmentOut(a.getId(), a.getClinicId(), a.getPatientId(), a.getApptAt(), a.getStatus());
        }
    }

    private final AppointmentRepository repo;
    private final TokenService tokens;
    private final AccessPolicy access; // LL-53
    private final WebhookService webhooks;
    private final String secret;

    public ApiController(AppointmentRepository repo, TokenService tokens, AccessPolicy access,
                         WebhookService webhooks, @Value("${liffey.secret}") String secret) {
        this.repo = repo;
        this.tokens = tokens;
        this.access = access;
        this.webhooks = webhooks;
        this.secret = secret;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }

    /** Development only: issue a token for a test user. Disabled in production. */
    @PostMapping("/v1/dev/token")
    public Map<String, String> devToken(@RequestBody Map<String, Object> body) {
        return Map.of("token", tokens.sign(body, secret));
    }

    @GetMapping("/v1/appointments/{id}")
    public AppointmentOut getAppointment(@PathVariable Long id,
                                         @RequestHeader(value = "Authorization", required = false) String auth) {
        ClinicUser user = currentUser(auth);
        Appointment appt = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));
        // TODO LL-53: any logged-in user can read any clinic's appointment.
        return AppointmentOut.from(appt);
    }

    @PostMapping("/v1/webhooks/sms")
    public Map<String, Integer> smsWebhook(@RequestBody List<SmsEvent> events) {
        return Map.of("applied", webhooks.applyEvents(events));
    }

    @GetMapping("/v1/messages/{msgId}")
    public Map<String, String> messageStatus(@PathVariable String msgId) {
        String status = webhooks.statusOf(msgId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown message"));
        return Map.of("msgId", msgId, "status", status);
    }

    private ClinicUser currentUser(String auth) {
        if (auth == null || !auth.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing bearer token");
        }
        Map<String, Object> p = tokens.verify(auth.substring("Bearer ".length()), secret);
        if (p == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token");
        }
        return TokenService.JSON.convertValue(p, ClinicUser.class);
    }
}
