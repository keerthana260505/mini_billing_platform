import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate; // a date without a time
import java.util.ArrayList;
import java.util.List;

public class JdbcInvoiceRepository implements InvoiceRepository { // HOW: with SQL
    // One row per item. The JOINs bring the 4 tables together in a single query.
    private static final String SELECT_INVOICES = """
            SELECT i.id, i.order_id, i.customer_name, i.invoice_date,
                   i.subtotal, i.cgst_rate, i.sgst_rate, i.cgst, i.sgst, i.total,
                   o.customer_id, c.phone,
                   oi.product_id, oi.product_name, oi.unit_price, oi.quantity
            FROM invoices i
            JOIN orders o       ON o.id = i.order_id
            JOIN customers c    ON c.id = o.customer_id
            JOIN order_items oi ON oi.order_id = o.id
            """;

    private final Connection connection;

    public JdbcInvoiceRepository(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Invoice save(Invoice invoice) { // all or nothing
        try {
            connection.setAutoCommit(false); // start a transaction
            try {
                int orderId = insertOrder(invoice);
                insertItems(orderId, invoice.getOrder().getItems());
                int invoiceId = insertInvoice(orderId, invoice);
                connection.commit(); // everything worked: make it permanent
                return invoice.withIds(invoiceId, orderId);
            } catch (SQLException | RuntimeException e) {
                connection.rollback(); // something failed: undo everything
                throw e;
            } finally {
                connection.setAutoCommit(true); // back to normal for the other queries
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not save the order, nothing was saved", e);
        }
    }

    private int insertOrder(Invoice invoice) throws SQLException {
        String sql = "INSERT INTO orders (customer_id, order_date) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, new String[] {"id"})) {
            ps.setInt(1, invoice.getOrder().getCustomer().getId());
            ps.setObject(2, invoice.getDate()); // LocalDate <-> DATE
            ps.executeUpdate();
            return newId(ps);
        }
    }

    private void insertItems(int orderId, List<OrderItem> items) throws SQLException {
        String sql = "INSERT INTO order_items (order_id, product_id, product_name, unit_price, quantity)"
                + " VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (OrderItem item : items) { // one row for each item
                ps.setInt(1, orderId); // links the item to its order
                ps.setInt(2, item.getProduct().getId());
                ps.setString(3, item.getProduct().getName()); // copy of the name today
                ps.setBigDecimal(4, item.getProduct().getPrice()); // copy of the price today
                ps.setInt(5, item.getQuantity());
                ps.executeUpdate();
            }
        }
    }

    private int insertInvoice(int orderId, Invoice invoice) throws SQLException {
        String sql = "INSERT INTO invoices (order_id, customer_name, invoice_date, subtotal,"
                + " cgst_rate, sgst_rate, cgst, sgst, total) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, new String[] {"id"})) {
            ps.setInt(1, orderId);
            ps.setString(2, invoice.getOrder().getCustomer().getName()); // copy of the name today
            ps.setObject(3, invoice.getDate());
            ps.setBigDecimal(4, invoice.getSubtotal());
            ps.setBigDecimal(5, invoice.getCgstRate());
            ps.setBigDecimal(6, invoice.getSgstRate());
            ps.setBigDecimal(7, invoice.getCgst());
            ps.setBigDecimal(8, invoice.getSgst());
            ps.setBigDecimal(9, invoice.getTotal());
            ps.executeUpdate();
            return newId(ps);
        }
    }

    private int newId(PreparedStatement ps) throws SQLException { // the ID the database created
        try (ResultSet keys = ps.getGeneratedKeys()) {
            keys.next();
            return keys.getInt(1);
        }
    }

    @Override
    public List<Invoice> findAll() {
        try (PreparedStatement ps = connection.prepareStatement(SELECT_INVOICES + "ORDER BY i.id, oi.id")) {
            return readInvoices(ps);
        } catch (SQLException e) {
            throw new DataAccessException("Could not read the invoices", e);
        }
    }

    @Override
    public List<Invoice> findByDates(LocalDate from, LocalDate before) {
        String sql = SELECT_INVOICES + "WHERE i.invoice_date >= ? AND i.invoice_date < ? ORDER BY i.id, oi.id";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setObject(1, from);
            ps.setObject(2, before);
            return readInvoices(ps);
        } catch (SQLException e) {
            throw new DataAccessException("Could not read the month's invoices", e);
        }
    }

    @Override
    public List<Invoice> findByCustomerAndDates(int customerId, LocalDate from, LocalDate before) {
        String sql = SELECT_INVOICES
                + "WHERE o.customer_id = ? AND i.invoice_date >= ? AND i.invoice_date < ? ORDER BY i.id, oi.id";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ps.setObject(2, from);
            ps.setObject(3, before);
            return readInvoices(ps);
        } catch (SQLException e) {
            throw new DataAccessException("Could not read the customer's invoices", e);
        }
    }

    // An invoice with 3 items comes back as 3 rows. This puts them back into 1 Invoice.
    private List<Invoice> readInvoices(PreparedStatement ps) throws SQLException {
        List<Invoice> invoices = new ArrayList<>();
        Invoice current = null; // the invoice we are filling now
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                if (current == null || current.getId() != rs.getInt("id")) { // a new invoice starts
                    current = readInvoice(rs);
                    invoices.add(current);
                }
                Product product = new Product( // the name and price when it was sold
                        rs.getInt("product_id"), rs.getString("product_name"), rs.getBigDecimal("unit_price"));
                current.getOrder().addItem(new OrderItem(product, rs.getInt("quantity")));
            }
        }
        return invoices;
    }

    private Invoice readInvoice(ResultSet rs) throws SQLException {
        Customer customer = new Customer( // the name when it was sold
                rs.getInt("customer_id"), rs.getString("customer_name"), rs.getString("phone"));
        Order order = new Order(rs.getInt("order_id"), customer);
        BigDecimal cgstRate = rs.getBigDecimal("cgst_rate");
        BigDecimal sgstRate = rs.getBigDecimal("sgst_rate");
        return new Invoice(rs.getInt("id"), order, rs.getObject("invoice_date", LocalDate.class),
                rs.getBigDecimal("subtotal"), cgstRate, sgstRate,
                rs.getBigDecimal("cgst"), rs.getBigDecimal("sgst"), rs.getBigDecimal("total"));
    }
}
