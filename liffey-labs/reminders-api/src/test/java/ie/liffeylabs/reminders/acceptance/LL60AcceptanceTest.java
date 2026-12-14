package ie.liffeylabs.reminders.acceptance;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import ie.liffeylabs.reminders.webhooks.SmsEvent;
import ie.liffeylabs.reminders.webhooks.WebhookService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** LL-60 acceptance: idempotent, order-safe webhooks. */
@SpringBootTest
@AutoConfigureMockMvc
class LL60AcceptanceTest {

    @Autowired
    MockMvc mvc;

    @Test
    void latestWinsAndDuplicatesAreIgnored() {
        WebhookService s = new WebhookService();
        int applied = s.applyEvents(List.of(
                new SmsEvent("e2", "m1", "delivered", 5),
                new SmsEvent("e1", "m1", "sent", 3),
                new SmsEvent("e2", "m1", "delivered", 5),
                new SmsEvent("e3", "m2", "failed", 1)));
        assertThat(applied).isEqualTo(3);
        assertThat(s.statusOf("m1")).contains("delivered");
        assertThat(s.statusOf("m2")).contains("failed");
        assertThat(s.applyEvents(List.of(new SmsEvent("e1", "m1", "sent", 3)))).isZero();
        assertThat(s.statusOf("m1")).contains("delivered");
    }

    @Test
    void sameEventTwiceThroughTheApi() throws Exception {
        String body = "[{\"eventId\":\"api-1\",\"msgId\":\"api-m\",\"status\":\"sent\",\"ts\":10}]";
        mvc.perform(post("/v1/webhooks/sms").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(jsonPath("$.applied").value(1));
        mvc.perform(post("/v1/webhooks/sms").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(jsonPath("$.applied").value(0));
        mvc.perform(get("/v1/messages/api-m")).andExpect(jsonPath("$.status").value("sent"));
    }
}
