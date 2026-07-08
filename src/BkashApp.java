// Bkash App
import java.util.Scanner;

public class BkashApp {
    private static final AccountDatabase db = new AccountDatabase();
    private static final Scanner scanner = new Scanner(System.in);
    private static Account currentUser = null;

    public static void main(String[] args) {
        System.out.println("=== Welcome to bKash ===");

        // Logging logic into a specific mobile handset
        while (currentUser == null) {
            System.out.print("Enter your mobile number to load SIM: ");
            String myNumber = scanner.nextLine();
            try {
                currentUser = db.getAccount(myNumber);
                System.out.println("SIM Card loaded successfully.");
            } catch (AccountNotFoundException e) {
                System.out.println("Error: " + e.getMessage() + " Try again.\n");
            }
        }

        //  Main Dialer
        while (true) {
            System.out.print("\nDial bKash USSD code ( *247#): ");
            String ussd = scanner.nextLine();

            if (ussd.equals("*247#")) {
                showMainMenu();
            } else if (ussd.equalsIgnoreCase("exit")) {
                System.out.println("Thank you for using bKash.");
                break;
            } else {
                System.out.println("No service string found or invalid MMI code.");
            }
        }
    }

    private static void showMainMenu() {
        while (true) {
            System.out.println("\nbKash");
            System.out.println("1. Send Money");
            System.out.println("2. Add Money");
            System.out.println("3. Mobile Recharge");
            System.out.println("4. My bKash (Check Balance / PIN Change)");
            System.out.println("0. Exit Menu");
            System.out.print("Choose option: ");

            String choice = scanner.nextLine();
            try {
                switch (choice) {
                    case "1" -> handleSendMoney();
                    case "2" -> handleAddMoney();
                    case "3" -> handleMobileRecharge();
                    case "4" -> handleMyBkash();
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Invalid Menu Option.");
                }
            } catch (UserException e) {
                System.out.println("\n[TRANSACTION FAILED] " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("\n[INPUT ERROR] Invalid numeric entry.");
            }
        }
    }

    private static void handleSendMoney() throws UserException {
        System.out.print("Enter Receiver bKash Account No: ");
        String receiverNum = scanner.nextLine();
        Account receiver = db.getAccount(receiverNum); // Validates existence

        if(receiver.getMobileNumber().equals(currentUser.getMobileNumber())) {
            throw new InvalidAmountException("You cannot send money to your own number.");
        }

        System.out.print("Enter Amount: BDT ");
        double amount = Double.parseDouble(scanner.nextLine());

        System.out.print("Enter PIN: ");
        String pin = scanner.nextLine();

        // Transaction Execution
        currentUser.validatePin(pin);
        currentUser.debit(amount);
        receiver.credit(amount);
        db.saveAllData();

        System.out.printf("\nSuccessfully sent BDT %.2f to %s.%n", amount, receiverNum);
    }

    private static void handleAddMoney() throws UserException {
        System.out.println("\nAdd Money from:");
        System.out.println("1. Bank to bKash");
        System.out.print("Choose source: ");
        String source = scanner.nextLine();

        if (!source.equals("1")) {
            System.out.println("Feature coming soon!");
            return;
        }

        System.out.print("Enter Bank Name: ");
        String bankName = scanner.nextLine();

        System.out.print("Enter Amount to Link: BDT ");
        double amount = Double.parseDouble(scanner.nextLine());

        System.out.print("Enter bKash PIN to confirm: ");
        String pin = scanner.nextLine();

        currentUser.validatePin(pin);
        currentUser.credit(amount);
        db.saveAllData();

        System.out.printf("\nSuccessfully added BDT %.2f from your %s account.%n", amount, bankName);
    }

    private static void handleMobileRecharge() throws UserException {
        System.out.print("Enter Mobile Number: ");
        String targetNum = scanner.nextLine();

        // mobile number length checking
        if (targetNum.length() < 11) {
            throw new AccountNotFoundException("Invalid mobile operator routing length.");
        }

        System.out.print("Enter Amount: BDT ");
        double amount = Double.parseDouble(scanner.nextLine());

        System.out.print("Enter PIN: ");
        String pin = scanner.nextLine();

        currentUser.validatePin(pin);
        currentUser.debit(amount);
        db.saveAllData();

        System.out.printf("\nMobile Recharge of BDT %.2f to %s successful.%n", amount, targetNum);
    }

    private static void handleMyBkash() throws UserException {
        System.out.println("\nMy bKash");
        System.out.println("1. Check Balance");
        System.out.println("2. Change PIN");
        System.out.print("Choose option: ");
        String option = scanner.nextLine();

        if (option.equals("1")) {
            System.out.print("Enter PIN: ");
            String pin = scanner.nextLine();
            currentUser.validatePin(pin);
            System.out.printf("Your Current Balance is: BDT %.2f%n", currentUser.getBalance());
        } else if (option.equals("2")) {
            System.out.print("Enter Old PIN: ");
            String oldPin = scanner.nextLine();
            System.out.print("Enter New 5-digit PIN: ");
            String newPin = scanner.nextLine();

            currentUser.changePin(oldPin, newPin);
            db.saveAllData();
            System.out.println("PIN changed successfully!");
        } else {
            System.out.println("Invalid option.");
        }
    }
}