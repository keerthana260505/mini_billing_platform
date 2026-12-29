import java.math.BigDecimal;//stores decimal money exactly

public class Product {
    private final int id;
    private final String name;
    private final BigDecimal price;//final- cant be reassigned after initialization

    public Product(int id, String name, BigDecimal price) {//constructor- no return type: these r just to initialize newly created obj
        this.id = id;//object created now
        this.name = name;//this.name- field, name-parameter
        this.price = price;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }
}
