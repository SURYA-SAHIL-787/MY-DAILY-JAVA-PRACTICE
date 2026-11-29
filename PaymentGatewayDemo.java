// 1. Custom Exception Hierarchy
class PaymentException extends Exception {
    public PaymentException(String message) {
        super(message);
    }
}

class InvalidCredentialsException extends PaymentException {
    public InvalidCredentialsException(String message) {
        super(message);
    }
}

class InsufficientFundsException extends PaymentException {
    public InsufficientFundsException(String message) {
        super(message);
    }
}

class GatewayTimeoutException extends PaymentException {
    public GatewayTimeoutException(String message) {
        super(message);
    }
}

// 2. Payment Strategy Interface
interface PaymentMethod {
    void validate() throws InvalidCredentialsException;
    void processPayment(double amount) throws PaymentException;
}

// 3A. Payment Type 1: UPI
class UpiPayment implements PaymentMethod {
    private String upiId;
    private String pin;

    public UpiPayment(String upiId, String pin) {
        this.upiId = upiId;
        this.pin = pin;
    }

    @Override
    public void validate() throws InvalidCredentialsException {
        if (upiId == null || !upiId.contains("@")) {
            throw new InvalidCredentialsException("Invalid UPI ID format. Must contain '@'.");
        }
        if (pin == null || pin.length() != 4) {
            throw new InvalidCredentialsException("UPI PIN must be exactly 4 digits.");
        }
    }

    @Override
    public void processPayment(double amount) throws PaymentException {
        validate();
        if (amount > 100000) {
            throw new InsufficientFundsException("UPI daily transaction limit of ₹1,00,000 exceeded.");
        }
        System.out.println("Processing UPI payment of ₹" + amount + " via " + upiId + "...");
    }
}

// 3B. Payment Type 2: Cryptocurrency Wallet
class CryptoPayment implements PaymentMethod {
    private String walletAddress;
    private double walletBalanceInUsd;

    public CryptoPayment(String walletAddress, double walletBalanceInUsd) {
        this.walletAddress = walletAddress;
        this.walletBalanceInUsd = walletBalanceInUsd;
    }

    @Override
    public void validate() throws InvalidCredentialsException {
        if (walletAddress == null || !walletAddress.startsWith("0x") || walletAddress.length() != 42) {
            throw new InvalidCredentialsException("Invalid Ethereum/Web3 wallet address.");
        }
    }

    @Override
    public void processPayment(double amount) throws PaymentException {
        validate();
        if (amount < 5.0) {
            throw new GatewayTimeoutException("Transaction amount too low to cover network gas fees.");
        }
        if (amount > walletBalanceInUsd) {
            throw new InsufficientFundsException("Insufficient crypto balance in wallet: " + walletAddress);
        }
        walletBalanceInUsd -= amount;
        System.out.println("Broadcasted blockchain transaction of $" + amount + " from " + walletAddress);
    }
}

// 3C. Payment Type 3: Buy Now, Pay Later (BNPL)
class BnplPayment implements PaymentMethod {
    private String userId;
    private int creditScore;
    private double approvedCreditLimit;

    public BnplPayment(String userId, int creditScore, double approvedCreditLimit) {
        this.userId = userId;
        this.creditScore = creditScore;
        this.approvedCreditLimit = approvedCreditLimit;
    }

    @Override
    public void validate() throws InvalidCredentialsException {
        if (creditScore < 650) {
            throw new InvalidCredentialsException("User " + userId + " does not meet minimum credit score (650) for BNPL.");
        }
    }

    @Override
    public void processPayment(double amount) throws PaymentException {
        validate();
        if (amount > approvedCreditLimit) {
            throw new InsufficientFundsException("Amount exceeds approved BNPL credit limit of $" + approvedCreditLimit);
        }
        double installment = amount / 4.0;
        System.out.printf("BNPL Approved for %s! 4 interest-free installments of $%.2f scheduled.%n", userId, installment);
    }
}

// 4. Central Payment Gateway Processor
class PaymentGateway {
    public void executeTransaction(PaymentMethod method, double amount) {
        System.out.println("\n--- Initiating Transaction ---");
        try {
            if (amount <= 0) {
                throw new IllegalArgumentException("Payment amount must be greater than zero.");
            }
            method.processPayment(amount);
            System.out.println("STATUS: Transaction Successful!");

        } catch (InvalidCredentialsException e) {
            System.err.println("AUTH ERROR: " + e.getMessage() + " Please verify your details.");
        } catch (InsufficientFundsException e) {
            System.err.println("DECLINED: " + e.getMessage() + " Try another payment method.");
        } catch (GatewayTimeoutException e) {
            System.err.println("NETWORK ERROR: " + e.getMessage() + " Retrying automatically...");
        } catch (PaymentException e) {
            System.err.println("PAYMENT FAILED: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.err.println("INPUT ERROR: " + e.getMessage());
        } finally {
            System.out.println("--- Transaction Log Closed ---");
        }
    }
}

// 5. Main Class (Must match file name: PaymentGatewayDemo.java)
public class PaymentGatewayDemo {
    public static void main(String[] args) {
        PaymentGateway gateway = new PaymentGateway();

        // Case 1: Valid UPI Payment
        PaymentMethod upi = new UpiPayment("surya@okicici", "1234");
        gateway.executeTransaction(upi, 2500.00);

        // Case 2: Crypto Payment with Insufficient Funds Error
        PaymentMethod crypto = new CryptoPayment("0x71C7656EC7ab88b098defB751B7401B5f6d8976F", 150.00);
        gateway.executeTransaction(crypto, 500.00);

        // Case 3: BNPL Payment with Low Credit Score Error
        PaymentMethod bnplInvalid = new BnplPayment("USR_902", 580, 1000.00);
        gateway.executeTransaction(bnplInvalid, 300.00);

        // Case 4: Valid BNPL Payment
        PaymentMethod bnplValid = new BnplPayment("USR_101", 750, 2000.00);
        gateway.executeTransaction(bnplValid, 800.00);
    }
}
