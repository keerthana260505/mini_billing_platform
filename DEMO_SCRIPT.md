# Demo script: Mini Billing with MySQL

Order: say what it is, show it working, show the database, show the code, say what is next.
Lines starting with **Say** are for you to speak. Use your own words.

## Before you start

- [ ] Close any old copy of the app.
- [ ] Open VS Code in `C:\Users\dell\mini-billing`, with a terminal.
- [ ] Open MySQL Workbench and connect.
- [ ] Have your `billing_app` password ready.
- [ ] Do the whole demo once by yourself.

---

## 1. Introduction

**Say:** "This is a billing app that runs in the terminal. It manages customers and products, takes orders, and makes invoices with GST. Before, the data was in memory, so everything was lost when the app closed. Now it is saved in MySQL, so old orders are still there when the app opens again."

## 2. Show it working

```
.\run mysql
```

**Say:** "It asks for the password and hides it. The password is not in the code."

| Do this | Type |
|---|---|
| Add a customer | `1`, `1`, `Asha`, a phone number you have not used, then `0` |
| Add two products | `2`, `1`, `Notebook`, `100.50`, then `1`, `Pen`, `19.99`, then `0` |
| Make an order | `3`, `1`, `Asha`, the Notebook ID, `2`, the Pen ID, `3`, then `0` |

If there is already an Asha, use another name. The total should be **307.95**.

**Say:** "The subtotal is 260.97. CGST is 9 percent and SGST is 9 percent, 23.49 each. The total is 307.95."

## 3. The most important moment: close it and open it again

1. Press `0`, then `0`. The app closes.
2. Run `.\run mysql` again.
3. Choose `3`, then `2`. **The old invoice is there.**

**Say:** "The Java objects were destroyed when the app closed. The rows are still in MySQL, so the app reads them and builds the objects again."

## 4. Show the monthly bill

Go back with `0`, then choose `4`, `2`, and press Enter for this month.

**Say:** "This is each customer's bill for the month: every invoice, and one total."

## 5. Show the same data in MySQL

In Workbench:

```sql
SELECT * FROM billing.customers;
SELECT * FROM billing.invoices;
```

**Say:** "This is the same data, seen from another program. There are five tables: customers, products, orders, order items and invoices."

---

## 6. Show the code

First draw or say this:

```
Menu  ->  Service  ->  Repository  ->  JDBC  ->  MySQL
asks      rules        SQL             driver     data
```

**Say:** "Each layer has one job. I will follow one action, adding a customer, from top to bottom."

| # | Open | Line | Say |
|---|---|---|---|
| 1 | `DatabaseConfig.java` | 41 | "This opens the connection. The address comes from a settings file." |
| 2 | `CustomerMenu.java` | 47 | "The menu only asks questions. It gives the answers to the service." |
| 3 | `CustomerService.java` | 10 to 15 | "These are the rules. If the phone is already used, it is refused." |
| 4 | `CustomerRepository.java` | 3 | "This interface says what can be done, not how." |
| 5 | `JdbcCustomerRepository.java` | 17 to 22 | "This is the SQL. The question marks are filled in safely." |
| 6 | `JdbcInvoiceRepository.java` | 32 to 43 | "This is the transaction, the most important part." |

### The three most important pieces of code

**1. Safe SQL** (`JdbcCustomerRepository.java`, line 17)

```java
String sql = "INSERT INTO customers (name, phone) VALUES (?, ?)";
ps.setString(1, name);
ps.setString(2, phone);
ps.executeUpdate();
```

**Say:** "I use a PreparedStatement. What the user types is treated only as a value, so it cannot change the SQL. This stops SQL injection."

**2. All or nothing** (`JdbcInvoiceRepository.java`, line 32)

```java
connection.setAutoCommit(false);
// save the order, its items and the invoice
connection.commit();      // all worked
connection.rollback();    // something failed: undo everything
```

**Say:** "An order is saved in several inserts. They all succeed, or none of them do. So there is never half an order."

**3. Rows back into objects** (`JdbcCustomerRepository.java`, line 108)

```java
while (rs.next()) {
    customers.add(new Customer(rs.getInt("id"), rs.getString("name"), rs.getString("phone")));
}
```

**Say:** "Each row becomes a Customer object. This is how old data comes back."

---

## 7. What is next

**Say:** "MySQL is working. PostgreSQL is next. The menus and rules should stay the same, because the SQL is only in the repositories. After that I will learn Hibernate and compare it with JDBC."

Change this part once PostgreSQL works.

---

## Questions you may be asked

| Question | Short answer |
|---|---|
| What is JDBC? | Java's standard way to talk to databases. |
| What is the driver? | The JAR in `lib`. It speaks MySQL's own language. |
| Class and object? | A class is a blueprint, like `Customer`. An object is one real customer. |
| Why did you use layers? | A change in one place does not break the others. SQL is only in the repositories. |
| Why an interface? | So we can add another version, such as Hibernate, without changing the rules. |
| What if saving fails halfway? | The transaction is rolled back. Nothing is saved. |
| What if a price changes later? | Old invoices keep the old price. It is copied when the order is made. |
| Why BigDecimal? | It stores money exactly. `double` can be wrong by a small amount. |
| Why not log in as root? | `billing_app` can only read and change billing data. It cannot delete tables. |
| Is the monthly bill a table? | No. It is worked out from the invoices, so it always matches them. |
| How do you change to PostgreSQL? | A new driver, a new settings file and a new table script. Then test everything. |
| Did you write this yourself? | Be honest: "I built it with an AI assistant, and I can explain how it works." |

**If you do not know an answer, say:** "I am not sure. I will check and tell you."

## If something goes wrong

| You see | Do this |
|---|---|
| `Access denied` | Type the password again, slowly. It is the `billing_app` one, not root. |
| `Communications link failure` | MySQL is stopped. Open Windows Services and start `MySQL80`. |
| `That phone number is already registered` | Use another phone number. |
| `run` is not recognized | Go to the folder first: `cd C:\Users\dell\mini-billing` |

## Questions to ask your manager

1. Must invoice numbers have no gaps? After a failed order, a number can be skipped.
2. Should the project use Maven?
