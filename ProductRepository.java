import java.math.BigDecimal;
import java.util.List;

public interface ProductRepository { // WHAT we can do with stored products
    Product save(String name, BigDecimal price); // returns the product with its new ID

    List<Product> findAll();

    Product findById(int id); // null if the ID does not exist

    boolean isInAnOrder(int productId);

    void update(Product product);

    void delete(int productId);
}
