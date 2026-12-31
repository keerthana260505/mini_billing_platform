import java.math.BigDecimal; // exact money
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcProductRepository implements ProductRepository { // HOW: with SQL
    private final Connection connection;

    public JdbcProductRepository(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Product save(String name, BigDecimal price) { // CREATE
        String sql = "INSERT INTO products (name, price) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, new String[] {"id"})) {
            ps.setString(1, name);
            ps.setBigDecimal(2, price); // BigDecimal <-> DECIMAL(12,2), no rounding errors
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return new Product(keys.getInt(1), name, price);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not save the product", e);
        }
    }

    @Override
    public List<Product> findAll() { // READ
        String sql = "SELECT id, name, price FROM products ORDER BY id";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            return readProducts(ps);
        } catch (SQLException e) {
            throw new DataAccessException("Could not read the products", e);
        }
    }

    @Override
    public Product findById(int id) { // READ
        String sql = "SELECT id, name, price FROM products WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            List<Product> found = readProducts(ps);
            return found.isEmpty() ? null : found.get(0); // id is unique: 0 or 1 row
        } catch (SQLException e) {
            throw new DataAccessException("Could not find the product", e);
        }
    }

    @Override
    public boolean isInAnOrder(int productId) {
        String sql = "SELECT COUNT(*) FROM order_items WHERE product_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next(); // COUNT always returns exactly one row
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not check the product's orders", e);
        }
    }

    @Override
    public void update(Product product) { // UPDATE
        String sql = "UPDATE products SET name = ?, price = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, product.getName());
            ps.setBigDecimal(2, product.getPrice());
            ps.setInt(3, product.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not update the product", e);
        }
    }

    @Override
    public void delete(int productId) { // DELETE
        String sql = "DELETE FROM products WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, productId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not delete the product", e);
        }
    }

    // Runs a SELECT and turns every row into a Product object
    private List<Product> readProducts(PreparedStatement ps) throws SQLException {
        List<Product> products = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                products.add(new Product(
                        rs.getInt("id"), rs.getString("name"), rs.getBigDecimal("price")));
            }
        }
        return products;
    }
}
