import java.time.YearMonth; // a year and a month, such as 2026-12
import java.time.format.DateTimeParseException; // thrown when the text is not a month
import java.util.List;
import java.util.Scanner;

public class ReportMenu { // asks for a month and shows the bills
    private final Scanner scanner;
    private final CustomerMenu customerMenu; // used to choose the customer
    private final ReportService reports;

    public ReportMenu(Scanner scanner, CustomerMenu customerMenu, ReportService reports) {
        this.scanner = scanner;
        this.customerMenu = customerMenu;
        this.reports = reports;
    }

    public void show() { // shows the reports menu until "0. Back"
        boolean open = true;

        while (open) {
            System.out.println();
            System.out.println("--- REPORTS ---");
            System.out.println("1. Monthly bill for one customer");
            System.out.println("2. Monthly bills for all customers");
            System.out.println("0. Back");
            String choice = ask("Choose: ");

            try {
                switch (choice) {
                    case "1" -> billForOne();
                    case "2" -> billsForAll();
                    case "0" -> open = false;
                    default -> System.out.println("Invalid choice");
                }
            } catch (DateTimeParseException e) { // for example "December" or 2026-13
                System.out.println("Please type the month like 2026-12");
            }
        }
    }

    private void billForOne() {
        Customer customer = customerMenu.choose(); // reuse the search in CustomerMenu
        if (customer == null) {
            return;
        }
        YearMonth month = askMonth();
        MonthlyBill bill = reports.billFor(customer, month);
        if (bill == null) {
            System.out.println(customer.getName() + " bought nothing in " + month);
            return;
        }
        bill.print();
    }

    private void billsForAll() {
        YearMonth month = askMonth();
        List<MonthlyBill> bills = reports.billsForEveryone(month);
        if (bills.isEmpty()) {
            System.out.println("No invoices in " + month);
            return;
        }
        for (MonthlyBill bill : bills) {
            bill.print();
        }
    }

    private YearMonth askMonth() {
        String text = ask("Month, like 2026-12 (Enter for this month): ");
        return text.isEmpty() ? YearMonth.now() : YearMonth.parse(text);
    }

    private String ask(String question) {
        System.out.print(question);
        return scanner.nextLine().trim();
    }
}
