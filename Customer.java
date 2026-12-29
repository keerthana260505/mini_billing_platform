public class Customer { // blueprint for one customer
    private final int id; // unique ID; final = can never change
    private String name;  // not final, because we allow updates
    private String phone; // String, because we never do maths on it

    // Constructor: runs when we write new Customer(...)
    public Customer(int id, String name, String phone) {
        this.id = id;  // copy parameter id into the field id
        this.name = name; // copy parameter name into the field name
        this.phone = phone; // copy parameter phone into the field phone
    }

    public int getId() { // getter: lets other classes read the ID basically getter for name
        return id; // send the ID back to the caller
    }

    public String getName() {
        return name;   
    }

    public String getPhone() { 
        return phone;  
    }

    public void setName(String name) {  // setter: lets other classes change the name
        this.name = name; // replace the old name with the new one
    }

    public void setPhone(String phone) { // setter for the phone
        this.phone = phone; // replace the old phone with the new one
    }
}
