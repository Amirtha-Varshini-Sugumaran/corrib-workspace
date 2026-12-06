package ie.liffeylabs.reminders.webhooks;

/** One delivery event from the SMS provider. */
public record SmsEvent(String eventId, String msgId, String status, long ts) {}
