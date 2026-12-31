import java.util.List;

public interface CustomerRepository { // WHAT we can do with stored customers, not HOW
    Customer save(String name, String phone); // returns the customer with its new ID

    List<Customer> findAll();

    List<Customer> findByName(String name); // ignores capitals

    Customer findByPhone(String phone); // null if nobody has this phone

    boolean hasOrders(int customerId);

    void update(Customer customer);

    void delete(int customerId);
}
