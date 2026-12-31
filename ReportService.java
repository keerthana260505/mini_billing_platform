import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReportService { // builds the monthly bills
    private final CustomerRepository customers;
    private final InvoiceRepository invoices;

    public ReportService(CustomerRepository customers, InvoiceRepository invoices) {
        this.customers = customers;
        this.invoices = invoices;
    }

    // One customer's bill, or null if they bought nothing that month
    public MonthlyBill billFor(Customer customer, YearMonth month) {
        List<Invoice> found = invoices.findByCustomerAndDates(
                customer.getId(), month.atDay(1), month.plusMonths(1).atDay(1));
        return found.isEmpty() ? null : new MonthlyBill(customer, month, found);
    }

    // A bill for every customer who bought something that month
    public List<MonthlyBill> billsForEveryone(YearMonth month) {
        // Sort the month's invoices into one list per customer: customer ID -> invoices
        Map<Integer, List<Invoice>> byCustomer = new HashMap<>();
        for (Invoice invoice : invoices.findByDates(month.atDay(1), month.plusMonths(1).atDay(1))) {
            int customerId = invoice.getOrder().getCustomer().getId();
            byCustomer.computeIfAbsent(customerId, id -> new ArrayList<>()).add(invoice);
        }

        List<MonthlyBill> bills = new ArrayList<>();
        for (Customer customer : customers.findAll()) {
            List<Invoice> theirs = byCustomer.get(customer.getId());
            if (theirs != null) { // null = bought nothing this month
                bills.add(new MonthlyBill(customer, month, theirs));
            }
        }
        return bills;
    }
}
