package ie.liffeylabs.reminders.scheduling;

import java.time.LocalDateTime;
import org.springframework.stereotype.Component;

@Component
public class ReminderScheduler {

    /**
     * LL-41: when should the reminder go out?
     * leadHours before the appointment, never in quiet hours (21:00-08:00):
     * - lands at 21:00 or later -> 20:00 the same evening
     * - lands before 08:00 -> 20:00 the evening before
     * - result already before now -> now
     */
    public LocalDateTime sendTime(LocalDateTime apptAt, LocalDateTime now, int leadHours) {
        throw new UnsupportedOperationException("LL-41");
    }
}
