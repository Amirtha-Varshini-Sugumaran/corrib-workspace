package ie.liffeylabs.reminders.webhooks;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

/** Message delivery state, filled by SMS provider webhooks. Production keeps this in Postgres. */
@Service
public class WebhookService {

    /** msgId -> the event that set its current status */
    private final Map<String, SmsEvent> latest = new ConcurrentHashMap<>();
    /** event ids already processed */
    private final Set<String> seen = ConcurrentHashMap.newKeySet();

    /**
     * LL-60: apply SMS provider events.
     * - ignore event ids already in seen (and add new ones)
     * - keep, per msgId, the event with the LATEST ts
     * Return how many events were applied (not counting duplicates).
     */
    public synchronized int applyEvents(List<SmsEvent> events) {
        int applied = 0;
        for (SmsEvent e : events) {
            if (!seen.add(e.eventId())) {
                continue;
            }
            applied++;
            latest.merge(e.msgId(), e, (old, neu) -> neu.ts() > old.ts() ? neu : old);
        }
        return applied;
    }

    public Optional<String> statusOf(String msgId) {
        return Optional.ofNullable(latest.get(msgId)).map(SmsEvent::status);
    }
}
