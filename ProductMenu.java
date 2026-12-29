import java.math.BigDecimal; // stores decimal money exactly
import java.math.RoundingMode; // says how to round
import java.util.HashMap; // stores key -> value pairs
import java.util.Map; // interface that HashMap implements
import java.util.Scanner; // reads keyboard input

public class ProductMenu { // handles everything about products
    private final Scanner scanner; // the keyboard reader, given to us by BillingApp
    private final Map<Integer, Product> products = new HashMap<>(); // ID -> Product
    private int nextId = 1; // ID for the next product

    public ProductMenu(Scanner scanner) { // constructor: receives the shared scanner
        this.scanner = scanner;
    }

    public void show() { // shows the product menu until "0. Back"
        boolean open = true;

        while (open) {
            System.out.println();
            System.out.println("--- PRODUCTS ---");
            System.out.println("1. Add");
            System.out.println("2. View all");
            System.out.println("0. Back");
            String choice = ask("Choose: ");

            switch (choice) {
                case "1" -> add();
                case "2" -> viewAll();
                case "0" -> open = false;
                default -> System.out.println("Invalid choice");
            }
        }
    }

    private void add() { // CREATE
        String name = ask("Product name: ");
        if (name.isEmpty()) {
            System.out.println("Name is required");
            return; // stop here, nothing is saved
        }

        BigDecimal price;
        try {
            // new BigDecimal("abc") throws NumberFormatException
            price = new BigDecimal(ask("Price: ")).setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            System.out.println("Price must be a number");
            return;
        }
        if (price.signum() <= 0) { // signum: -1 negative, 0 zero, 1 positive
            System.out.println("Price must be more than 0");
            return;
        }

        Product product = new Product(nextId, name, price); // create the object
        products.put(nextId, product); // store it in the map under its ID
        nextId++; // the next product gets a new ID
        System.out.println("Product added:");
        print(product);
    }

    public void viewAll() { // public, because OrderMenu shows the products too
        if (products.isEmpty()) {
            System.out.println("No products yet");
            return;
        }
        for (Product product : products.values()) {
            print(product);
        }
    }

    public boolean isEmpty() { // true if no product has been added
        return products.isEmpty();
    }

    public Product findById(int id) { // returns null if the ID does not exist
        return products.get(id);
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
