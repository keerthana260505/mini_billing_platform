import java.io.IOException;                      // problem reading a settings file
import java.sql.Connection;                      // one open session with the database
import java.sql.SQLException;                    // problem reported by the database
import java.util.Scanner;                        // reads keyboard input

public class BillingApp {                        // the starting class of the program
    public static void main(String[] args) {     // entry point: the JVM starts here
        Scanner scanner = new Scanner(System.in); // System.in = the keyboard

        String database;                         // which database to use
        if (args.length > 0) {                   // "run mysql" puts "mysql" in args[0]
            database = args[0];
        } else {
            System.out.print("Database (mysql or postgresql): ");
            database = scanner.nextLine().trim();
        }

        // try (...) closes the connection automatically when the app ends
        try (Connection connection = DatabaseConfig.load(database).connect()) {
            System.out.println("Connected to " + connection.getMetaData().getDatabaseProductName());
            runMenu(scanner, connection);
        } catch (IOException e) {                // settings file missing or wrong
            System.out.println(e.getMessage());
        } catch (SQLException e) {               // wrong password, server stopped, no driver
            System.out.println("Could not use the database: " + e.getMessage().lines().findFirst().orElse(""));
        }
    }

    private static void runMenu(Scanner scanner, Connection connection) { // the main menu
        // Build the layers from the bottom up: repository -> service -> menu
        CustomerRepository customerRepository = new JdbcCustomerRepository(connection);
        InvoiceRepository invoiceRepository = new JdbcInvoiceRepository(connection);
        CustomerService customerService = new CustomerService(customerRepository);
        CustomerMenu customerMenu = new CustomerMenu(scanner, customerService);
        ProductService productService = new ProductService(new JdbcProductRepository(connection));
        ProductMenu productMenu = new ProductMenu(scanner, productService);
        OrderService orderService = new OrderService(invoiceRepository);
        OrderMenu orderMenu = new OrderMenu(scanner, customerMenu, productMenu, orderService);
        ReportService reportService = new ReportService(customerRepository, invoiceRepository);
        ReportMenu reportMenu = new ReportMenu(scanner, customerMenu, reportService);
        boolean running = true;                  // true = keep the program going

        while (running) {                        // repeat until the user chooses 0
            System.out.println();                // blank line for spacing
            System.out.println("===== MINI BILLING PLATFORM =====");
            System.out.println("1. Customers");
            System.out.println("2. Products");
            System.out.println("3. Orders");
            System.out.println("4. Reports");
            System.out.println("0. Exit");
            System.out.print("Choose: ");        // print = stay on the same line
            String choice = scanner.nextLine().trim(); // read the choice as text

            try {
                switch (choice) {                    // run the action that matches the choice
                    case "1" -> customerMenu.show(); // open the customer menu
                    case "2" -> productMenu.show();  // open the product menu
                    case "3" -> orderMenu.show();    // open the order menu
                    case "4" -> reportMenu.show();   // open the reports menu
                    case "0" -> running = false;     // stop the loop
                    default -> System.out.println("Invalid choice"); // anything else
                }
            } catch (DataAccessException e) {    // a database problem: show it, keep the app open
                System.out.println(e.getMessage());
            }
        }
        System.out.println("=====THANK YOU!====");          // last line before the program ends
    }
}
