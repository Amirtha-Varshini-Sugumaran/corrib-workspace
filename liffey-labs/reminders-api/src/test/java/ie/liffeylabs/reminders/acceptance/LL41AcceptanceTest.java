package ie.liffeylabs.reminders.acceptance;

import static org.assertj.core.api.Assertions.assertThat;

import ie.liffeylabs.reminders.scheduling.ReminderScheduler;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/** LL-41 acceptance: quiet hours. */
class LL41AcceptanceTest {

    final ReminderScheduler s = new ReminderScheduler();
    final LocalDateTime now = at(1, 9, 0);

    static LocalDateTime at(int day, int h, int m) {
        return LocalDateTime.of(2026, 12, day, h, m);
    }

    @Test
    void normalDaytime() {
        assertThat(s.sendTime(at(9, 14, 0), now, 24)).isEqualTo(at(8, 14, 0));
    }

    @Test
    void lateEveningMovesTo20() {
        assertThat(s.sendTime(at(9, 22, 30), now, 24)).isEqualTo(at(8, 20, 0));
    }

    @Test
    void earlyMorningMovesToTheEveningBefore() {
        assertThat(s.sendTime(at(9, 7, 15), now, 24)).isEqualTo(at(7, 20, 0));
    }

    @Test
    void boundaries() {
        assertThat(s.sendTime(at(9, 21, 0), now, 24)).isEqualTo(at(8, 20, 0));
        assertThat(s.sendTime(at(9, 8, 0), now, 24)).isEqualTo(at(8, 8, 0));
    }

    @Test
    void bookedLateSendsNow() {
        assertThat(s.sendTime(at(1, 15, 0), at(1, 10, 5), 24)).isEqualTo(at(1, 10, 5));
    }

    @Test
    void customLeadTime() {
        assertThat(s.sendTime(at(9, 14, 0), now, 2)).isEqualTo(at(9, 12, 0));
    }
}
