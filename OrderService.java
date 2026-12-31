import java.time.LocalDate;
import java.util.List;

public class OrderService { // the business rules for orders and invoices
    private final InvoiceRepository repository;

    public OrderService(InvoiceRepository repository) {
        this.repository = repository;
    }

    public Invoice placeOrder(Order order) { // returns the saved invoice with its number
        if (order.getItems().isEmpty()) {
            throw new IllegalArgumentException("An order needs at least one item");
        }
        Invoice invoice = new Invoice(order, LocalDate.now()); // works out tax and total
        return repository.save(invoice);
    }

    public List<Invoice> findAllInvoices() {
        return repository.findAll();
    }
}
