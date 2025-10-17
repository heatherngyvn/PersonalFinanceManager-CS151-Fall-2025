import java.io.IOException;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);

    private static void pause() {
        System.out.println("\nPress ENTER to continue...");
        scanner.nextLine();
    }

    private static boolean isValidDateFormat(String date) {
        // Check basic format: must be exactly 10 characters with hyphens
        if (date.length() != 10) {
            return false;
        }
        if (date.charAt(4) != '-' || date.charAt(7) != '-') {
            return false;
        }
        
        try {
            // Try to parse the parts as numbers
            String yearStr = date.substring(0, 4);
            String monthStr = date.substring(5, 7);
            String dayStr = date.substring(8, 10);
            
            int year = Integer.parseInt(yearStr);
            int month = Integer.parseInt(monthStr);
            int day = Integer.parseInt(dayStr);
            
            // Check if the numbers are in valid ranges
            // TODO: Change year range
            if (year < 1900 || year > 2100) {
                return false;
            }
            if (month < 1 || month > 12) {
                return false;
            }
            if (day < 1 || day > 31) {
                return false;
            }
            
            return true;
        } catch (NumberFormatException e) {
            // If the parsing fails, then the format is wrong
            return false;
        }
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
                    // Full Name validation
                    String name;
                    while (true) {
                        System.out.print("Full Name: ");
                        name = scanner.nextLine().trim();
                        if (name.equalsIgnoreCase("exit"))
                            System.exit(0);
                        if (name.isEmpty()) {
                            System.out.println("Full name cannot be empty. Please try again.");
                            continue;
                        }
                        break;
                    }

                    // Username validation
                    String username;
                    while (true) {
                        System.out.print("Username: ");
                        username = scanner.nextLine().trim();
                        if (username.equalsIgnoreCase("exit"))
                            System.exit(0);
                        if (username.isEmpty()) {
                            System.out.println("Username cannot be empty. Please try again.");
                            continue;
                        }
                        break;
                    }

                    // Password validation
                    String password;
                    while (true) {
                        System.out.print("Password: ");
                        password = scanner.nextLine().trim();
                        if (password.equalsIgnoreCase("exit"))
                            System.exit(0);
                        if (password.isEmpty()) {
                            System.out.println("Password cannot be empty. Please try again.");
                            continue;
                        }
                        break;
                    }

                    // Date of Birth validation
                    String dob;
                    while (true) {
                        System.out.print("Date of Birth (YYYY-MM-DD): ");
                        dob = scanner.nextLine().trim();
                        if (dob.equalsIgnoreCase("exit"))
                            System.exit(0);
                        if (dob.isEmpty()) {
                            System.out.println("Date of birth cannot be empty. Please try again.");
                            continue;
                        }
                        if (!isValidDateFormat(dob)) {
                            System.out.println("Invalid date format. Please use YYYY-MM-DD format (e.g., 2000-01-15).");
                            continue;
                        }
                        break;
                    }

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
        manager.setMonthlyBudget(monthlyBudget);

        // 5) Main menu loop
        while (true) {
            System.out.println("""

                    ============ Main Menu ============
                    1. User Information
                    2. Recommendation Engine
                    3. Budget Planner
                    4. Report Generator
                    5. Loan Tracker (stub)
                    6. Exit
                    """);
            System.out.print("Select an option: ");
            String choice = scanner.nextLine().trim();

            if (choice.equalsIgnoreCase("exit") || "6".equals(choice)) {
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
                    double total = amount / payment;

                    LoanTracker loan = new LoanTracker(loanName, amount, total);
                    loan.projection(amount, payment, total);
                    pause();
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }
}
