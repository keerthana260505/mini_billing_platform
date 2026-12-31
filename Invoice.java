import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate; // a date without a time
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Invoice {
    private static final BigDecimal TAX_RATE = new BigDecimal("0.09");
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH); // 29 Dec 2026

    private final int id; // 0 = not saved yet
    private final Order order;
    private final LocalDate date;
    private final BigDecimal subtotal;
    private final BigDecimal cgstRate; // 9.00 means 9%
    private final BigDecimal sgstRate;
    private final BigDecimal cgst;
    private final BigDecimal sgst;
    private final BigDecimal total;

    // A NEW invoice: work out the amounts from the order
    public Invoice(Order order, LocalDate date) {
        this.id = 0;
        this.order = order;
        this.date = date;

        BigDecimal sum = BigDecimal.ZERO;
        for (OrderItem item : order.getItems()) {
            sum = sum.add(item.getAmount());
        }

        this.subtotal = sum;
        this.cgstRate = TAX_RATE.movePointRight(2).setScale(2); // 0.09 -> 9.00
        this.sgstRate = cgstRate;
        this.cgst = calculateTax(sum);
        this.sgst = calculateTax(sum);
        this.total = subtotal.add(cgst).add(sgst);
    }

    // A SAVED invoice: use the amounts exactly as they were stored, never recalculate
    public Invoice(int id, Order order, LocalDate date, BigDecimal subtotal, BigDecimal cgstRate,
                   BigDecimal sgstRate, BigDecimal cgst, BigDecimal sgst, BigDecimal total) {
        this.id = id;
        this.order = order;
        this.date = date;
        this.subtotal = subtotal;
        this.cgstRate = cgstRate;
        this.sgstRate = sgstRate;
        this.cgst = cgst;
        this.sgst = sgst;
        this.total = total;
    }

    // The same invoice, with the IDs the database created
    public Invoice withIds(int invoiceId, int orderId) {
        Order savedOrder = new Order(orderId, order.getCustomer());
        for (OrderItem item : order.getItems()) {
            savedOrder.addItem(item);
        }
        return new Invoice(invoiceId, savedOrder, date, subtotal, cgstRate, sgstRate, cgst, sgst, total);
    }

    private static BigDecimal calculateTax(BigDecimal amount) {
        return amount.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
    }

    public int getId() {
        return id;
    }

    public Order getOrder() {
        return order;
    }

    public LocalDate getDate() {
        return date;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getCgstRate() {
        return cgstRate;
    }

    public BigDecimal getSgstRate() {
        return sgstRate;
    }

    public BigDecimal getCgst() {
        return cgst;
    }

    public BigDecimal getSgst() {
        return sgst;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void print() {
        System.out.println();
        System.out.println("================== INVOICE =================");
        System.out.println("Invoice No : INV-" + id);
        System.out.println("Date       : " + date.format(DATE_FORMAT));
        System.out.println("Customer   : " + order.getCustomer().getName());
        System.out.println("--------------------------------------------");

        printItems();

        System.out.println("--------------------------------------------");
        System.out.printf("%-29s %14.2f%n", "Subtotal", subtotal);
        System.out.printf("%-29s %14.2f%n", "CGST " + percent(cgstRate), cgst);
        System.out.printf("%-29s %14.2f%n", "SGST " + percent(sgstRate), sgst);
        System.out.printf("%-29s %14.2f%n", "TOTAL", total);
        System.out.println("============================================");
    }

    public void printItems() { // one line per item, also used by the monthly bill
        for (OrderItem item : order.getItems()) {
            System.out.printf("%-12s %3d x %10.2f %14.2f%n",
                    item.getProduct().getName(), item.getQuantity(),
                    item.getProduct().getPrice(), item.getAmount());
        }
    }

    private static String percent(BigDecimal rate) { // 9.00 -> 9%
        return rate.stripTrailingZeros().toPlainString() + "%";
    }
}
