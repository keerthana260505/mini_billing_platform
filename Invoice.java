import java.math.BigDecimal;
import java.math.RoundingMode;

public class Invoice {
    private static final BigDecimal TAX_RATE = new BigDecimal("0.09");

    private final Order order;
    private final BigDecimal subtotal;
    private final BigDecimal cgst;
    private final BigDecimal sgst;
    private final BigDecimal total;

    public Invoice(Order order) {
        this.order = order;

        BigDecimal sum = BigDecimal.ZERO;
        for (OrderItem item : order.getItems()) {
            sum = sum.add(item.getAmount());
        }

        this.subtotal = sum;
        this.cgst = calculateTax(sum);
        this.sgst = calculateTax(sum);
        this.total = subtotal.add(cgst).add(sgst);
    }

    private static BigDecimal calculateTax(BigDecimal amount) {
        return amount.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
    }

    public void print() {
        System.out.println();
        System.out.println("================== INVOICE =================");
        System.out.println("Invoice No : INV-" + order.getId());
        System.out.println("Customer   : " + order.getCustomer().getName());
        System.out.println("--------------------------------------------");

        for (OrderItem item : order.getItems()) {
            System.out.printf("%-12s %3d x %10.2f %14.2f%n",
                    item.getProduct().getName(), item.getQuantity(),
                    item.getProduct().getPrice(), item.getAmount());
        }

        System.out.println("--------------------------------------------");
        System.out.printf("%-29s %14.2f%n", "Subtotal", subtotal);
        System.out.printf("%-29s %14.2f%n", "CGST 9%", cgst);
        System.out.printf("%-29s %14.2f%n", "SGST 9%", sgst);
        System.out.printf("%-29s %14.2f%n", "TOTAL", total);
        System.out.println("============================================");
    }
}
