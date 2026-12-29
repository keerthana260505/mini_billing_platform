import java.util.ArrayList; // growable list
import java.util.HashMap; // stores key -> value pairs
import java.util.List; // interface that ArrayList implements
import java.util.Map; // interface that HashMap implements
import java.util.Scanner; // reads keyboard input

public class CustomerMenu { // handles everything about customers
    private final Scanner scanner; // the keyboard reader, given to us by BillingApp
    private final Map<Integer, Customer> customers = new HashMap<>(); // ID -> Customer
    private int nextId = 1; // ID for the next customer

    public CustomerMenu(Scanner scanner) { // constructor: receives the shared scanner
        this.scanner = scanner; // keep it, so every method here can use it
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

            switch (choice) { // run the action that matches the choice
                case "1" -> add(); // Create
                case "2" -> viewAll(); // Read all
                case "3" -> search(); // Read by name
                case "4" -> update(); // Update
                case "5" -> delete();// Delete
                case "0" -> open = false;// stop the loop, go back to the main menu
                default -> System.out.println("Invalid choice"); // anything else
            }
        }
    }

    private void add() {// CREATE
        String name = ask("Name: ");// read the name
        String phone = ask("Phone: "); // read the phone

        if (name.isEmpty() || phone.isEmpty()) { // || means OR: is either one blank?
            System.out.println("Name and phone are required");
            return;// stop here, nothing is saved
        }
        if (phoneExists(phone)) {// is this phone already registered?
            System.out.println("That phone number is already registered");
            return;// stop here, nothing is saved
        }

        Customer customer = new Customer(nextId, name, phone); // create the object
        customers.put(nextId, customer);// store it in the map under its ID
        nextId++;// the next customer gets a new ID
        System.out.println("Customer added:");// confirm to the user
        print(customer);// show what was saved
    }

    private void viewAll() {// READ: every customer
        if (customers.isEmpty()) {// is the map empty?
            System.out.println("No customers yet");
            return;// nothing to show
        }
        for (Customer customer : customers.values()) { // go through every customer
            print(customer);// print this one
        }
    }

    private void search() {// READ: customers with a given name
        String name = ask("Name to search: ");   // read the name to look for
        List<Customer> matches = findByName(name); // get every customer with that name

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

        // && means AND, ! means NOT: a new phone was typed, and someone already has it
        if (!phone.equals(customer.getPhone()) && phoneExists(phone)) {
            System.out.println("That phone number is already registered");
            return; // stop here, nothing is changed
        }
        if (!name.isEmpty()) { // was a new name typed?
                customer.setName(name); // change the name
        }
        if (!phone.isEmpty()) { // was a new phone typed?
            customer.setPhone(phone); // change the phone
        }
        System.out.println("Customer updated:");
        print(customer);  // show the new details
    }

    private void delete() { // DELETE
        Customer customer = choose(); // ask which customer
        if (customer == null) { // null = no customer was chosen
            return; // go back to the menu
        }

        String answer = ask("Delete " + customer.getName() + "? (yes/no): "); // confirm first
        if (answer.equalsIgnoreCase("yes")) { // accepts yes, YES, Yes
            customers.remove(customer.getId());  // remove the entry with this ID
            System.out.println("Customer deleted");
        } else {// any other answer
            System.out.println("Cancelled"); // nothing is deleted
        }
    }

    public Customer choose() { // finds ONE customer by name; orders will use it too
        String name = ask("Customer name: "); // read the name
        List<Customer> matches = findByName(name); // get every customer with that name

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

    private List<Customer> findByName(String name) { // returns every customer with this name
        List<Customer> matches = new ArrayList<>(); // start with an empty list
        for (Customer customer : customers.values()) { // check every customer
            if (customer.getName().equalsIgnoreCase(name)) { // same name, ignoring capitals?
                matches.add(customer); // keep this one
            }
        }
        return matches; // may hold 0, 1 or many customers
    }

    private boolean phoneExists(String phone) {  // true if any customer has this phone
        for (Customer customer : customers.values()) { // check every customer
            if (customer.getPhone().equals(phone)) { // compare the text with equals, not ==
                return true; // found it, no need to check the rest
            }
        }
        return false;  // checked everyone, nobody has it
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