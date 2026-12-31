import java.math.BigDecimal; // stores decimal money exactly
import java.util.List; // a list of products
import java.util.Scanner; // reads keyboard input

public class ProductMenu { // asks questions and shows answers about products
    private final Scanner scanner; // the keyboard reader, given to us by BillingApp
    private final ProductService products; // the rules and the saved products

    public ProductMenu(Scanner scanner, ProductService products) { // constructor
        this.scanner = scanner;
        this.products = products;
    }

    public void show() { // shows the product menu until "0. Back"
        boolean open = true;

        while (open) {
            System.out.println();
            System.out.println("--- PRODUCTS ---");
            System.out.println("1. Add");
            System.out.println("2. View all");
            System.out.println("3. Update");
            System.out.println("4. Delete");
            System.out.println("0. Back");
            String choice = ask("Choose: ");

            try {
                switch (choice) {
                    case "1" -> add();
                    case "2" -> viewAll();
                    case "3" -> update();
                    case "4" -> delete();
                    case "0" -> open = false;
                    default -> System.out.println("Invalid choice");
                }
            } catch (NumberFormatException e) { // the price or ID was not a number
                System.out.println("Please enter a number");
            } catch (IllegalArgumentException e) { // a rule was broken
                System.out.println(e.getMessage());
            }
        }
    }

    private void add() { // CREATE
        String name = ask("Product name: ");
        BigDecimal price = new BigDecimal(ask("Price: ")); // "abc" throws NumberFormatException

        Product product = products.add(name, price); // check the rules, then save
        System.out.println("Product added:");
        print(product);
    }

    public void viewAll() { // READ. Public, because OrderMenu shows the products too
        List<Product> all = products.findAll();
        if (all.isEmpty()) {
            System.out.println("No products yet");
            return;
        }
        for (Product product : all) {
            print(product);
        }
    }

    private void update() { // UPDATE
        Product product = choose();
        if (product == null) {
            return;
        }
        String name = ask("New name (Enter to keep): ");
        String priceText = ask("New price (Enter to keep): ");
        BigDecimal price = priceText.isEmpty() ? null : new BigDecimal(priceText); // null = keep

        Product updated = products.update(product, name, price);
        System.out.println("Product updated:");
        print(updated);
    }

    private void delete() { // DELETE
        Product product = choose();
        if (product == null) {
            return;
        }
        String answer = ask("Delete " + product.getName() + "? (yes/no): ");
        if (answer.equalsIgnoreCase("yes")) {
            products.delete(product); // refused if the product is in an order
            System.out.println("Product deleted");
        } else {
            System.out.println("Cancelled");
        }
    }

    private Product choose() { // shows the products and asks for an ID
        if (isEmpty()) {
            System.out.println("No products yet");
            return null;
        }
        viewAll();
        Product product = findById(Integer.parseInt(ask("Product ID: ")));
        if (product == null) {
            System.out.println("No product with that ID");
        }
        return product;
    }

    public boolean isEmpty() { // true if no product has been added
        return products.findAll().isEmpty();
    }

    public Product findById(int id) { // returns null if the ID does not exist
        return products.findById(id);
    }

    private String ask(String question) { // prints a question and reads the answer
        System.out.print(question);
        return scanner.nextLine().trim();
    }

    private void print(Product product) { // prints one product in columns
        System.out.printf("%-4d %-15s %10.2f%n",
                product.getId(), product.getName(), product.getPrice());
    }
}
