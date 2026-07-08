class UserException extends Exception {
    public UserException(String message) { super(message); }
}

class InsufficientBalanceException extends UserException {
    public InsufficientBalanceException(String message) { super(message); }
}

class InvalidPinException extends UserException {
    public InvalidPinException(String message) { super(message); }
}

class AccountNotFoundException extends UserException {
    public AccountNotFoundException(String message) { super(message); }
}

class InvalidAmountException extends UserException {
    public InvalidAmountException(String message) { super(message); }
}