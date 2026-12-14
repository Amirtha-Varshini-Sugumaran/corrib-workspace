package ie.liffeylabs.reminders.billing;

import java.math.BigDecimal;

/** A clinic's monthly SMS invoice, in euro with 2 decimal places. */
public record Invoice(BigDecimal net, BigDecimal vat, BigDecimal total) {}
