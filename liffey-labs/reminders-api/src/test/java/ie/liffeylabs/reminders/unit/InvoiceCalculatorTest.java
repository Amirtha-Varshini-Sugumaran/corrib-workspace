package ie.liffeylabs.reminders.unit;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ie.liffeylabs.reminders.billing.Invoice;
import ie.liffeylabs.reminders.billing.InvoiceCalculator;
import org.junit.jupiter.api.Test;

/** Tests generated with an AI coding assistant. */
class InvoiceCalculatorTest {

    @Test
    void calculatesInvoice() {
        Invoice invoice = new InvoiceCalculator().monthlyInvoice(150, "STARTER");
        assertNotNull(invoice);
    }

    @Test
    void totalIsPositive() {
        Invoice invoice = new InvoiceCalculator().monthlyInvoice(1250, "PRO");
        assertTrue(invoice.total().doubleValue() > 0);
    }
}
