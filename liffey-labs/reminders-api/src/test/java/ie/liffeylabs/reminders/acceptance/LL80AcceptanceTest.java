package ie.liffeylabs.reminders.acceptance;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ie.liffeylabs.reminders.billing.Invoice;
import ie.liffeylabs.reminders.billing.InvoiceCalculator;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/** LL-80 acceptance: the AI-drafted invoice calculator, reviewed, fixed and properly tested. */
class LL80AcceptanceTest {

    final InvoiceCalculator calc = new InvoiceCalculator();

    static void money(Invoice i, String net, String vat, String total) {
        assertThat(i.net()).isEqualTo(new BigDecimal(net));
        assertThat(i.vat()).isEqualTo(new BigDecimal(vat));
        assertThat(i.total()).isEqualTo(new BigDecimal(total));
    }

    @Test
    void freeAllowanceIsFree() {
        money(calc.monthlyInvoice(100, "STARTER"), "0.00", "0.00", "0.00");
        money(calc.monthlyInvoice(1000, "PRO"), "0.00", "0.00", "0.00");
    }

    @Test
    void chargesOnlyAboveTheAllowance() {
        money(calc.monthlyInvoice(150, "STARTER"), "4.00", "0.92", "4.92");
        money(calc.monthlyInvoice(1250, "PRO"), "15.00", "3.45", "18.45");
    }

    @Test
    void vatIsRoundedHalfUpToTheCent() {
        money(calc.monthlyInvoice(101, "STARTER"), "0.08", "0.02", "0.10");
        money(calc.monthlyInvoice(1001, "PRO"), "0.06", "0.01", "0.07");
    }

    @Test
    void planNamesAreCaseInsensitive() {
        money(calc.monthlyInvoice(1250, "pro"), "15.00", "3.45", "18.45");
    }

    @Test
    void rejectsBadInput() {
        assertThatThrownBy(() -> calc.monthlyInvoice(10, "GOLD")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> calc.monthlyInvoice(-1, "STARTER")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> calc.monthlyInvoice(10, null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void yourOwnUnitTestsAreReal() throws Exception {
        String t = Files.readString(Path.of("src/test/java/ie/liffeylabs/reminders/unit/InvoiceCalculatorTest.java"));
        assertThat(t.split("@Test", -1).length - 1).as("at least 5 tests").isGreaterThanOrEqualTo(5);
        assertThat(t).as("tests check values, not just 'not null'").containsAnyOf("assertThat(", "assertEquals(");
        assertThat(t).as("an edge case at the allowance boundary").containsAnyOf("101", "1001");
    }

    @Test
    void reviewIsWrittenDown() throws Exception {
        String r = Files.readString(Path.of("../../docs/ai-review/LL-80.md")).toLowerCase();
        assertThat(r).contains("## prompt", "## what i checked", "## problems found", "## what i changed");
        assertThat(r.split("\n- ", -1).length - 1).as("list at least 4 problems").isGreaterThanOrEqualTo(4);
    }
}
