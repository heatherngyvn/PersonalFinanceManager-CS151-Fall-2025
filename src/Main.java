import java.io.IOException;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);

    private static void pause() {
        System.out.println("\nPress ENTER to continue...");
        scanner.nextLine();
    }

    private static double askDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = scanner.nextLine();
            if (s.equalsIgnoreCase("exit")) {
                System.out.println("Thanks for using our Personal Finance Manager!");
                System.exit(0);
            }
            try {
                return Double.parseDouble(s);
            } catch (NumberFormatException nfe) {
                System.out.println("Please enter a number.");
            }
        }
    }

    private static AuthService.AuthResult handleAuth() {
        System.out.println("""
                ========================================
                Welcome to the Personal Finance Manager
                ========================================
                1) Register
                2) Login
                (Enter "exit" anytime to quit)
                """);
        while (true) {
            System.out.print("Choose 1 or 2: ");
            String choice = scanner.nextLine().trim();
            if (choice.equalsIgnoreCase("exit")) {
                System.out.println("Goodbye!");
                System.exit(0);
            }
            switch (choice) {
                case "1" -> {
                    System.out.print("Full Name: ");
                    String name = scanner.nextLine();
                    if (name.equalsIgnoreCase("exit"))
                        System.exit(0);
                    System.out.print("Username: ");
                    String username = scanner.nextLine();
                    if (username.equalsIgnoreCase("exit"))
                        System.exit(0);
                    System.out.print("Password: ");
                    String password = scanner.nextLine();
                    if (password.equalsIgnoreCase("exit"))
                        System.exit(0);
                    System.out.print("Date of Birth (YYYY-MM-DD): ");
                    String dob = scanner.nextLine();
                    if (dob.equalsIgnoreCase("exit"))
                        System.exit(0);

                    var res = AuthService.register(name, username, password, dob);
                    System.out.println(res.message);
                    if (res.success)
                        return res;
                }
                case "2" -> {
                    System.out.print("Username: ");
                    String username = scanner.nextLine();
                    if (username.equalsIgnoreCase("exit"))
                        System.exit(0);
                    System.out.print("Password: ");
                    String password = scanner.nextLine();
                    if (password.equalsIgnoreCase("exit"))
                        System.exit(0);

                    var res = AuthService.login(username, password);
                    System.out.println(res.message);
                    if (res.success)
                        return res;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    public static void main(String[] args) throws IOException {
        // 1) Auth
        var auth = handleAuth();
        User user = auth.user;
        System.out.println();
        user.printUserInfo();

        // 2) Prepare demo DB for this user in resources/ and load it
        FileDb.writeSampleBankDb(user.getIdNumber());
        FileDb.writeSampleCreditDb(user.getIdNumber());

        DataStorage store = new DataStorage();
        FileDb.loadAllInto(store);

        // 3) Create FinanceManager and load accounts/txns
        FinanceManager manager = new FinanceManager(user, store);
        manager.loadUserAccounts();

        // 4) Ask budget
        double monthlyBudget = askDouble("\nEnter your monthly budget: $");
        boolean validInput = false;
        while (!validInput) {
            if (monthlyBudget < 0.0) {
                System.out.println("Budget cannot be negative.");
                monthlyBudget = askDouble("Enter your monthly budget: $");
            } else {
                validInput = true;
                manager.setMonthlyBudget(monthlyBudget);
            }
        }

        // 5) Main menu loop
        while (true) {
            System.out.println("""

                    ============ Main Menu ============
                    1. User Information
                    2. Recommendation Engine
                    3. Budget Planner
                    4. Report Generator
                    5. Loan Tracker (stub)
                    6. Bank Accounts
                    7. Exit
                    """);
            System.out.print("Select an option: ");
            String choice = scanner.nextLine().trim();

            if (choice.equalsIgnoreCase("exit") || "7".equals(choice)) {
                System.out.println("Thanks for using our Personal Finance Manager!");
                break;
            }

            switch (choice) {
                case "1" -> {
                    manager.showUserSummary();
                    pause();
                }
                case "2" -> {
                    manager.runRecommendations();
                    pause();
                }
                case "3" -> {
                    manager.analyzeBudgetAndOptionallyAddExpense(scanner);
                    pause();
                }
                case "4" -> {
                    manager.generateMonthlyReport();
                    pause();
                }
                case "5" -> {
                    System.out.print("Enter loan name: ");
                    String loanName = scanner.nextLine();
                    double amount = askDouble("Enter loan amount: $");
                    double payment = askDouble("Enter monthly payment: $");
                    if (payment <= 0) {
                        System.out.println("Payment must be greater than 0.");
                        break;
                    }
                    double interestRate = askDouble("Enter interest rate (annual %): ");
                    double total = amount / payment;

                    LoanTracker loan = new LoanTracker(loanName, amount, total, interestRate);
                    loan.projection(amount, payment, total, interestRate);
                    pause();
                }
                case "6" -> {
                    System.out.println("\n Bank Accounts");
                    Map<String, BankAccount> accounts = store.getBankAccounts(user.getIdNumber());
                    for (BankAccount a : accounts.values()) {
                        System.out.printf("Account %s | Balance: $%.2f%n", a.getIdNumber(), a.getMoneyValue());
                    }
                    System.out.print("Enter the account ID: ");
                    String accountId = scanner.nextLine().trim();
                    BankAccount selected = accounts.get(accountId);
                    System.out.print("Would you like to Deposit or Withdraw? (D/W): ");
                    String action = scanner.nextLine().trim().toUpperCase();
                    double amount = 0.0;
                    while (true) {
                        System.out.print("Enter amount: $");
                        String s = scanner.nextLine().trim();
                        try {
                            amount = Double.parseDouble(s);
                            break;
                        } catch (NumberFormatException e) {
                            System.out.println("Please enter a valid number.");
                        }
                    }
                    if ("D".equals(action)) {
                        selected.deposit(amount);
                    } else if ("W".equals(action)) {
                        selected.withdraw(amount);
                    } else {
                        System.out.println("Unknown action.");
                        break;
                    }
                    System.out.printf("Current balance: $%.2f%n", selected.getMoneyValue());
                }
            }
        }
    }
}