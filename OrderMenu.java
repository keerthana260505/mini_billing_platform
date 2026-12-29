import java.util.ArrayList; // growable list
import java.util.List; // interface that ArrayList implements
import java.util.Scanner; // reads keyboard input

public class OrderMenu { // creates orders and prints their invoices
    private final Scanner scanner;
    private final CustomerMenu customerMenu; // used to choose the customer
    private final ProductMenu productMenu; // used to find the products
    private final List<Invoice> invoices = new ArrayList<>(); // every invoice created
    private int nextId = 1; // ID for the next order

    public OrderMenu(Scanner scanner, CustomerMenu customerMenu, ProductMenu productMenu) {
        this.scanner = scanner;
        this.customerMenu = customerMenu;
        this.productMenu = productMenu;
    }

    public void show() { // shows the order menu until "0. Back"
        boolean open = true;

        while (open) {
            System.out.println();
            System.out.println("--- ORDERS ---");
            System.out.println("1. New order");
            System.out.println("2. View all invoices");
            System.out.println("0. Back");
            String choice = ask("Choose: ");

            switch (choice) {
                case "1" -> create();
                case "2" -> viewAll();
                case "0" -> open = false;
                default -> System.out.println("Invalid choice");
            }
        }
    }

    private void create() {
        if (productMenu.isEmpty()) { // nothing to sell yet
            System.out.println("Add a product first");
            return;
        }
        Customer customer = customerMenu.choose(); // reuse the search in CustomerMenu
        if (customer == null) { // null = no customer was chosen
            return;
        }

        Order order = new Order(nextId, customer); // an order with no items yet
        productMenu.viewAll(); // show what can be bought

        while (true) { // keep adding items until the user types 0
            int productId = askNumber("Product ID (0 to finish): ");
            if (productId == 0) {
                break; // leave the loop
            }
            Product product = productMenu.findById(productId);
            if (product == null) { // null = no such ID
                System.out.println("No product with that ID");
                continue; // skip the rest and ask again
            }
            int quantity = askNumber("Quantity: ");
            if (quantity <= 0) {
                System.out.println("Quantity must be 1 or more");
                continue;
            }
            order.addItem(new OrderItem(product, quantity));
            System.out.println("Added " + quantity + " x " + product.getName());
        }

        if (order.getItems().isEmpty()) { // nothing was added
            System.out.println("Order cancelled: no items");
            return; // nextId is not used up
        }

        Invoice invoice = new Invoice(order); // works out subtotal, tax and total
        invoices.add(invoice); // keep it, so we can view it later
        nextId++;
        invoice.print();
    }

    private void viewAll() {
        if (invoices.isEmpty()) {
            System.out.println("No invoices yet");
            return;
        }
        for (Invoice invoice : invoices) {
            invoice.print();
        }
    }

    private int askNumber(String question) { // repeats until a whole number is typed
        while (true) {
            try {
                return Integer.parseInt(ask(question)); // text -> int
            } catch (NumberFormatException e) { // the text was not a whole number
                System.out.println("Please enter a whole number");
            }
        }
    }

    private String ask(String question) {
        System.out.print(question);
        return scanner.nextLine().trim();
    }
}
