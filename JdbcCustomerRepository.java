import java.sql.Connection; // one open session with the database
import java.sql.PreparedStatement; // SQL with ? values
import java.sql.ResultSet; // the rows that come back
import java.sql.SQLException; // thrown when the database reports a problem
import java.util.ArrayList;
import java.util.List;

public class JdbcCustomerRepository implements CustomerRepository { // HOW: with SQL
    private final Connection connection;

    public JdbcCustomerRepository(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Customer save(String name, String phone) { // CREATE
        String sql = "INSERT INTO customers (name, phone) VALUES (?, ?)";
        // {"id"} asks the database to give back the ID it created
        try (PreparedStatement ps = connection.prepareStatement(sql, new String[] {"id"})) {
            ps.setString(1, name); // the first ?
            ps.setString(2, phone); // the second ?
            ps.executeUpdate(); // run it: used for INSERT, UPDATE and DELETE

            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next(); // move to the first row
                return new Customer(keys.getInt(1), name, phone);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not save the customer", e);
        }
    }

    @Override
    public List<Customer> findAll() { // READ
        String sql = "SELECT id, name, phone FROM customers ORDER BY id";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            return readCustomers(ps);
        } catch (SQLException e) {
            throw new DataAccessException("Could not read the customers", e);
        }
    }

    @Override
    public List<Customer> findByName(String name) { // READ
        String sql = "SELECT id, name, phone FROM customers WHERE LOWER(name) = LOWER(?) ORDER BY id";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name);
            return readCustomers(ps);
        } catch (SQLException e) {
            throw new DataAccessException("Could not search the customers", e);
        }
    }

    @Override
    public Customer findByPhone(String phone) { // READ
        String sql = "SELECT id, name, phone FROM customers WHERE phone = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, phone);
            List<Customer> found = readCustomers(ps);
            return found.isEmpty() ? null : found.get(0); // phone is UNIQUE: 0 or 1 row
        } catch (SQLException e) {
            throw new DataAccessException("Could not check the phone number", e);
        }
    }

    @Override
    public boolean hasOrders(int customerId) {
        String sql = "SELECT COUNT(*) FROM orders WHERE customer_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next(); // COUNT always returns exactly one row
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not check the customer's orders", e);
        }
    }

    @Override
    public void update(Customer customer) { // UPDATE
        String sql = "UPDATE customers SET name = ?, phone = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, customer.getName());
            ps.setString(2, customer.getPhone());
            ps.setInt(3, customer.getId()); // without WHERE id, EVERY customer would change
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not update the customer", e);
        }
    }

    @Override
    public void delete(int customerId) { // DELETE
        String sql = "DELETE FROM customers WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not delete the customer", e);
        }
    }

    // Runs a SELECT and turns every row into a Customer object
    private List<Customer> readCustomers(PreparedStatement ps) throws SQLException {
        List<Customer> customers = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) { // executeQuery: used for SELECT
            while (rs.next()) { // move to the next row; false when none are left
                customers.add(new Customer(
                        rs.getInt("id"), rs.getString("name"), rs.getString("phone")));
            }
        }
        return customers;
    }
}
