import java.util.List;

public class CustomerService { // the business rules for customers
    private final CustomerRepository repository; // the interface, so any database works

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    public Customer add(String name, String phone) {
        check(name, phone);
        if (repository.findByPhone(phone) != null) {
            throw new IllegalArgumentException("That phone number is already registered");
        }
        return repository.save(name, phone);
    }

    public List<Customer> findAll() {
        return repository.findAll();
    }

    public List<Customer> findByName(String name) {
        return repository.findByName(name);
    }

    // A blank name or phone means "keep the old one"
    public Customer update(Customer customer, String newName, String newPhone) {
        String name = newName.isEmpty() ? customer.getName() : newName;
        String phone = newPhone.isEmpty() ? customer.getPhone() : newPhone;
        check(name, phone);

        Customer owner = repository.findByPhone(phone); // who has this phone now?
        if (owner != null && owner.getId() != customer.getId()) { // someone else
            throw new IllegalArgumentException("That phone number is already registered");
        }

        Customer updated = new Customer(customer.getId(), name, phone);
        repository.update(updated);
        return updated;
    }

    public void delete(Customer customer) {
        if (repository.hasOrders(customer.getId())) { // their invoices must stay
            throw new IllegalArgumentException("This customer has orders and cannot be deleted");
        }
        repository.delete(customer.getId());
    }

    private void check(String name, String phone) {
        if (name.isEmpty() || phone.isEmpty()) {
            throw new IllegalArgumentException("Name and phone are required");
        }
        if (name.length() > 100) { // the column is VARCHAR(100)
            throw new IllegalArgumentException("Name can have at most 100 characters");
        }
        if (!phone.matches("\\+?[0-9]{1,19}")) { // digits, with an optional + in front
            throw new IllegalArgumentException("Phone can only have digits, with an optional + at the start");
        }
    }
}
