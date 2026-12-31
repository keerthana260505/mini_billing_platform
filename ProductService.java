import java.math.BigDecimal; // exact money
import java.math.RoundingMode; // says how to round
import java.util.List;

public class ProductService { // the business rules for products
    private static final BigDecimal MIN_PRICE = new BigDecimal("0.01");
    private static final BigDecimal MAX_PRICE = new BigDecimal("9999999999.99"); // DECIMAL(12,2)

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public Product add(String name, BigDecimal price) {
        checkName(name);
        return repository.save(name, checkPrice(price));
    }

    public List<Product> findAll() {
        return repository.findAll();
    }

    public Product findById(int id) {
        return repository.findById(id);
    }

    // A blank name or a null price means "keep the old one"
    public Product update(Product product, String newName, BigDecimal newPrice) {
        String name = newName.isEmpty() ? product.getName() : newName;
        BigDecimal price = newPrice == null ? product.getPrice() : newPrice;
        checkName(name);

        // Product has no setters, so we make a new object with the same ID
        Product updated = new Product(product.getId(), name, checkPrice(price));
        repository.update(updated);
        return updated;
    }

    public void delete(Product product) {
        if (repository.isInAnOrder(product.getId())) { // old invoices still need it
            throw new IllegalArgumentException("This product is in an order and cannot be deleted");
        }
        repository.delete(product.getId());
    }

    private void checkName(String name) {
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (name.length() > 100) { // the column is VARCHAR(100)
            throw new IllegalArgumentException("Name can have at most 100 characters");
        }
    }

    private BigDecimal checkPrice(BigDecimal price) { // returns the price with 2 decimals
        if (price.compareTo(MIN_PRICE) < 0) { // compareTo: negative means smaller
            throw new IllegalArgumentException("Price must be more than 0");
        }
        if (price.compareTo(MAX_PRICE) > 0) {
            throw new IllegalArgumentException("Price is too large");
        }
        return price.setScale(2, RoundingMode.HALF_UP);
    }
}
