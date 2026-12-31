import java.util.List; // a list of customers
import java.util.Scanner; // reads keyboard input

public class CustomerMenu { // asks questions and shows answers about customers
    private final Scanner scanner; // the keyboard reader, given to us by BillingApp
    private final CustomerService customers; // the rules and the saved customers

    public CustomerMenu(Scanner scanner, CustomerService customers) { // constructor
        this.scanner = scanner; // keep it, so every method here can use it
        this.customers = customers;
    }

    public void show() { // shows the customer menu until "0. Back"
        boolean open = true; // true = keep showing this menu

        while (open) { // repeat as long as open is true
            System.out.println();// blank line for spacing
            System.out.println("--- CUSTOMERS ---");
            System.out.println("1. Add");
            System.out.println("2. View all");
            System.out.println("3. Search by name");
            System.out.println("4. Update");
            System.out.println("5. Delete");
            System.out.println("0. Back");
            String choice = ask("Choose: "); // read the user's choice as text

            try {
                switch (choice) { // run the action that matches the choice
                    case "1" -> add(); // Create
                    case "2" -> viewAll(); // Read all
                    case "3" -> search(); // Read by name
                    case "4" -> update(); // Update
                    case "5" -> delete();// Delete
                    case "0" -> open = false;// stop the loop, go back to the main menu
                    default -> System.out.println("Invalid choice"); // anything else
                }
            } catch (IllegalArgumentException e) { // a rule was broken, e.g. a repeated phone
                System.out.println(e.getMessage()); // show why, nothing was saved
            }
        }
    }

    private void add() {// CREATE
        String name = ask("Name: ");// read the name
        String phone = ask("Phone: "); // read the phone

        Customer customer = customers.add(name, phone); // check the rules, then save
        System.out.println("Customer added:");// confirm to the user
        print(customer);// show what was saved
    }

    private void viewAll() {// READ: every customer
        List<Customer> all = customers.findAll(); // read them from the database
        if (all.isEmpty()) {// is the list empty?
            System.out.println("No customers yet");
            return;// nothing to show
        }
        for (Customer customer : all) { // go through every customer
            print(customer);// print this one
        }
    }

    private void search() {// READ: customers with a given name
        String name = ask("Name to search: ");   // read the name to look for
        List<Customer> matches = customers.findByName(name); // every customer with that name

        if (matches.isEmpty()) {// did we find nobody?
            System.out.println("No customer named " + name);
            return;// nothing to show
        }
        for (Customer customer : matches) {// go through the matches
            print(customer);// print this one
        }
    }

    private void update() {// UPDATE
        Customer customer = choose();// ask which customer
        if (customer == null) { // null = no customer was chosen
            return; // go back to the menu
        }

        String name = ask("New name (Enter to keep): ");   // blank = no change
        String phone = ask("New phone (Enter to keep): "); // blank = no change

        Customer updated = customers.update(customer, name, phone); // check, then save
        System.out.println("Customer updated:");
        print(updated);  // show the new details
    }

    private void delete() { // DELETE
        Customer customer = choose(); // ask which customer
        if (customer == null) { // null = no customer was chosen
            return; // go back to the menu
        }

        String answer = ask("Delete " + customer.getName() + "? (yes/no): "); // confirm first
        if (answer.equalsIgnoreCase("yes")) { // accepts yes, YES, Yes
            customers.delete(customer);  // refused if the customer has orders
            System.out.println("Customer deleted");
        } else {// any other answer
            System.out.println("Cancelled"); // nothing is deleted
        }
    }

    public Customer choose() { // finds ONE customer by name; orders use it too
        String name = ask("Customer name: "); // read the name
        List<Customer> matches = customers.findByName(name); // every customer with that name

        if (matches.isEmpty()) { // nobody has that name
            System.out.println("No customer named " + name);
            return null; // null = "no customer"
        }
        if (matches.size() == 1) { // exactly one match
            return matches.get(0); // return it; the first index is 0
        }

        System.out.println(matches.size() + " customers found:"); // several share the name
        for (Customer customer : matches) { // list them so the user can compare phones
            print(customer); // print this one
        }
        String id = ask("Enter ID: ");  // ask which one
        for (Customer customer : matches) { // look only among the matches
            if (id.equals(String.valueOf(customer.getId()))) { // compare ID as text
                return customer;  // found it
            }
        }
        System.out.println("Invalid ID");  // the ID was not in the list
        return null; // null = "no customer"
    }

    private String ask(String question) { // prints a question and reads the answer
        System.out.print(question); // print = stay on the same line
        return scanner.nextLine().trim(); // read the line, remove spaces at both ends
    }

    private void print(Customer customer) {  // prints one customer in columns
        System.out.printf("%-4d %-15s %s%n", // -4d: number, -15s: text, %s: text, %n: new line
                customer.getId(), customer.getName(), customer.getPhone());
    }
}
