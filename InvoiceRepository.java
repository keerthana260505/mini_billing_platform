import java.time.LocalDate;
import java.util.List;

public interface InvoiceRepository { // WHAT we can do with stored orders and invoices
    Invoice save(Invoice invoice); // saves the order, its items and the invoice together

    List<Invoice> findAll();

    // from is included, before is not: 1 December up to, but not including, 1 January
    List<Invoice> findByDates(LocalDate from, LocalDate before);

    List<Invoice> findByCustomerAndDates(int customerId, LocalDate from, LocalDate before);
}
