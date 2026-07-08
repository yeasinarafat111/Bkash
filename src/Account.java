// Account
public class Account {
    private final String mobileNumber;
    private double balance;
    private String pin;

    public Account(String mobileNumber, double initialBalance, String pin) {
        this.mobileNumber = mobileNumber;
        this.balance = initialBalance;
        this.pin = pin;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }
    public double getBalance() {
        return balance;
    }

    public String getPin() {
        return pin;
    }

    public void validatePin(String inputPin) throws InvalidPinException {
        if (!this.pin.equals(inputPin)) {
            throw new InvalidPinException("Incorrect PIN. Access Denied.");
        }
    }

    public void debit(double amount) throws InsufficientBalanceException, InvalidAmountException {
        if (amount <= 0) {
            throw new InvalidAmountException("Amount must be greater than 0.");
        }
        if (this.balance < amount) {
            throw new InsufficientBalanceException("Insufficient balance. Current balance: BDT " + this.balance);
        }
        this.balance -= amount;
    }

    public void credit(double amount) throws InvalidAmountException {
        if (amount <= 0) {
            throw new InvalidAmountException("Amount must be greater than 0.");
        }
        this.balance += amount;
    }

    public void changePin(String oldPin, String newPin) throws InvalidPinException {
        validatePin(oldPin);
        if (newPin == null || newPin.length() != 5 || !newPin.matches("\\d+")) {
            throw new InvalidPinException("PIN must be exactly 5 digits.");
        }
        this.pin = newPin;
    }
}