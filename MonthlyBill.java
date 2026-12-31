import java.math.BigDecimal;
import java.time.YearMonth; // a year and a month, such as 2026-12
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class MonthlyBill { // everything one customer bought in one month
    private static final DateTimeFormatter MONTH_FORMAT =
            DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH); // December 2026
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH); // 29 Dec 2026

    private final Customer customer;
    private final YearMonth month;
    private final List<Invoice> invoices;
    private final BigDecimal subtotal;
    private final BigDecimal cgst;
    private final BigDecimal sgst;
    private final BigDecimal total;

    public MonthlyBill(Customer customer, YearMonth month, List<Invoice> invoices) {
        this.customer = customer;
        this.month = month;
        this.invoices = List.copyOf(invoices);

        // Add up the SAVED amounts. Calculating the tax again could differ by a few paise.
        BigDecimal subtotalSum = BigDecimal.ZERO;
        BigDecimal cgstSum = BigDecimal.ZERO;
        BigDecimal sgstSum = BigDecimal.ZERO;
        BigDecimal totalSum = BigDecimal.ZERO;
        for (Invoice invoice : invoices) {
            subtotalSum = subtotalSum.add(invoice.getSubtotal());
            cgstSum = cgstSum.add(invoice.getCgst());
            sgstSum = sgstSum.add(invoice.getSgst());
            totalSum = totalSum.add(invoice.getTotal());
        }
        this.subtotal = subtotalSum;
        this.cgst = cgstSum;
        this.sgst = sgstSum;
        this.total = totalSum;
    }

    public void print() {
        System.out.println();
        System.out.println("=============== MONTHLY BILL ===============");
        System.out.println("Month      : " + month.format(MONTH_FORMAT));
        System.out.println("Customer   : " + customer.getName());
        System.out.println("Phone      : " + customer.getPhone());
        System.out.println("Invoices   : " + invoices.size());

        for (Invoice invoice : invoices) {
            System.out.println("--------------------------------------------");
            System.out.printf("%-29s %14s%n", "INV-" + invoice.getId(), invoice.getDate().format(DATE_FORMAT));
            invoice.printItems();
            System.out.printf("%-29s %14.2f%n", "Invoice total with GST", invoice.getTotal());
        }

        System.out.println("============================================");
        System.out.printf("%-29s %14.2f%n", "Subtotal", subtotal);
        System.out.printf("%-29s %14.2f%n", "CGST", cgst);
        System.out.printf("%-29s %14.2f%n", "SGST", sgst);
        System.out.printf("%-29s %14.2f%n", "TOTAL FOR THE MONTH", total);
        System.out.println("============================================");
    }
}
