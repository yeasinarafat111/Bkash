import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class AccountDatabase {
    private final Map<String, Account> accounts;
    private static final String FILE_NAME = "database.txt";

    public AccountDatabase() {
        this.accounts = new HashMap<>();
        loadDataFromFile(); // Loads saved data on startup
    }

    public Account getAccount(String mobileNumber) throws AccountNotFoundException {
        Account account = accounts.get(mobileNumber);
        if (account == null) {
            throw new AccountNotFoundException("bKash wallet not found for: " + mobileNumber);
        }
        return account;
    }

    public void saveAllData() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Account acc : accounts.values()) {
                writer.println(acc.getMobileNumber() + "," + acc.getBalance() + "," + acc.getPin());
            }
        } catch (IOException e) {
            System.out.println("System Error: Could not save data to disk.");
        }
    }

    private void loadDataFromFile() {
        File file = new File(FILE_NAME);

        if (!file.exists()) {
            accounts.put("01711111111", new Account("01711111111", 5000.0, "12345"));
            accounts.put("01922222222", new Account("01922222222", 500.0, "54321"));
            saveAllData(); // Create the physical file
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    String mobile = parts[0];
                    double balance = Double.parseDouble(parts[1]);
                    String pin = parts[2];
                    accounts.put(mobile, new Account(mobile, balance, pin));
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error loading existing database file. Starting fresh.");
        }
    }
}