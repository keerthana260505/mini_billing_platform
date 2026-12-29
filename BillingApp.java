import java.util.Scanner;                        // reads keyboard input

public class BillingApp {                        // the starting class of the program
    public static void main(String[] args) {     // entry point: the JVM starts here
        Scanner scanner = new Scanner(System.in); // System.in = the keyboard
        CustomerMenu customerMenu = new CustomerMenu(scanner); // create the customer part
        ProductMenu productMenu = new ProductMenu(scanner); // create the product part
        OrderMenu orderMenu = new OrderMenu(scanner, customerMenu, productMenu); // orders need both
        boolean running = true;                  // true = keep the program going

        while (running) {                        // repeat until the user chooses 0
            System.out.println();                // blank line for spacing
            System.out.println("===== MINI BILLING PLATFORM =====");
            System.out.println("1. Customers");
            System.out.println("2. Products");
            System.out.println("3. Orders");
            System.out.println("0. Exit");
            System.out.print("Choose: ");        // print = stay on the same line
            String choice = scanner.nextLine().trim(); // read the choice as text

            switch (choice) {                    // run the action that matches the choice
                case "1" -> customerMenu.show(); // open the customer menu
                case "2" -> productMenu.show();  // open the product menu
                case "3" -> orderMenu.show();    // open the order menu
                case "0" -> running = false;     // stop the loop
                default -> System.out.println("Invalid choice"); // anything else
            }
        }
        System.out.println("=====THANK YOU!====");          // last line before the program ends
    }
}
