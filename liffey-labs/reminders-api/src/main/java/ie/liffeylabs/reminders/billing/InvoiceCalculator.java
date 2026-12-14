package ie.liffeylabs.reminders.billing;

/**
 * LL-80: monthly SMS invoice for a clinic.
 * - STARTER: first 100 SMS free, then €0.08 each. PRO: first 1000 free, then €0.06 each.
 * - Plan names are case-insensitive. Unknown plan or negative count: IllegalArgumentException.
 * - VAT 23% on the net amount, rounded HALF_UP to the cent. total = net + vat.
 * - Money is BigDecimal with scale 2. Never double.
 *
 * A teammate generated a first version with an AI assistant: branch ai/LL-80-copilot-draft.
 * Review it, fix it, and test it before it is merged.
 */
public class InvoiceCalculator {

    public Invoice monthlyInvoice(int smsSent, String plan) {
        throw new UnsupportedOperationException("LL-80");
    }
}
