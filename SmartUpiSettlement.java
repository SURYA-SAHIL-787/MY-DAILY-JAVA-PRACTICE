import java.util.*;
import java.math.BigDecimal;

public class SmartUpiSettlement {

    static class User {
        String name;
        String upiId;
        long paid;
        long balance;

        User(String name, String upiId, long paid) {
            this.name = name;
            this.upiId = upiId;
            this.paid = paid;
        }
    }

    static class Transaction {
        String sender;
        String receiver;
        long amount;
        String transactionId;

        Transaction(String sender, String receiver, long amount) {
            this.sender = sender;
            this.receiver = receiver;
            this.amount = amount;
            this.transactionId = UUID.randomUUID().toString();
        }

        void display() {
            System.out.println("-------------------------------");
            System.out.println("Transaction ID: " + transactionId);
            System.out.println("From: " + sender);
            System.out.println("To: " + receiver);
            System.out.println("Amount: Rs." + money(amount));
            System.out.println("Status: PLANNED");
        }
    }

    static ArrayList<User> users = new ArrayList<>();

    static HashSet<String> upiIds = new HashSet<>();

    static List<Transaction> bestPlan = null;

    static String money(long amount) {
        return BigDecimal.valueOf(amount, 2).toPlainString();
    }

    static long readAmount(Scanner sc) {
        while (true) {
            try {
                BigDecimal amount =
                        new BigDecimal(sc.nextLine().trim());

                long paise = amount.movePointRight(2)
                                   .longValueExact();

                if (paise < 0 || paise > 1000000000000L) {
                    throw new IllegalArgumentException();
                }

                return paise;

            } catch (Exception e) {
                System.out.print("Invalid amount. Enter again: ");
            }
        }
    }

    static void calculateBalance() {

        long total = 0;

        for (User user : users) {
            total += user.paid;
        }

        long share = total / users.size();
        long remainder = total % users.size();

        System.out.println("\n===== EXPENSE REPORT =====");

        System.out.println("Total Expense: Rs." + money(total));
        System.out.println("Base Share: Rs." + money(share));

        for (int i = 0; i < users.size(); i++) {

            User user = users.get(i);

            long individualShare = share;

            if (i < remainder) {
                individualShare++;
            }

            user.balance = user.paid - individualShare;

            if (user.balance > 0) {
                System.out.println(
                    user.name + " receives Rs."
                    + money(user.balance)
                );
            } else if (user.balance < 0) {
                System.out.println(
                    user.name + " owes Rs."
                    + money(-user.balance)
                );
            } else {
                System.out.println(user.name + " is settled");
            }
        }
    }

    static void optimizeSettlement(
            long[] balance,
            List<Transaction> currentPlan) {

        if (bestPlan != null &&
                currentPlan.size() >= bestPlan.size()) {
            return;
        }

        int debtors = 0;
        int creditors = 0;

        for (long value : balance) {
            if (value < 0) {
                debtors++;
            } else if (value > 0) {
                creditors++;
            }
        }

        if (debtors == 0 && creditors == 0) {
            bestPlan = new ArrayList<>(currentPlan);
            return;
        }

        int minimumRequired = Math.max(debtors, creditors);

        if (bestPlan != null &&
                currentPlan.size() + minimumRequired
                        >= bestPlan.size()) {
            return;
        }

        for (int i = 0; i < balance.length; i++) {

            if (balance[i] >= 0) {
                continue;
            }

            for (int j = 0; j < balance.length; j++) {

                if (balance[j] <= 0) {
                    continue;
                }

                long amount = Math.min(
                    -balance[i], balance[j]
                );

                balance[i] += amount;
                balance[j] -= amount;

                Transaction transaction = new Transaction(
                    users.get(i).upiId,
                    users.get(j).upiId,
                    amount
                );

                currentPlan.add(transaction);

                optimizeSettlement(balance, currentPlan);

                // Backtracking
                currentPlan.remove(currentPlan.size() - 1);

                balance[i] -= amount;
                balance[j] += amount;
            }
        }
    }

    static void generateSettlement() {

        long[] balance = new long[users.size()];

        for (int i = 0; i < users.size(); i++) {
            balance[i] = users.get(i).balance;
        }

        bestPlan = null;

        optimizeSettlement(balance, new ArrayList<>());

        System.out.println("\n===== OPTIMIZED SETTLEMENT =====");

        if (bestPlan == null || bestPlan.isEmpty()) {
            System.out.println("No transactions required.");
            return;
        }

        long transferred = 0;

        for (Transaction transaction : bestPlan) {
            transaction.display();
            transferred += transaction.amount;
        }

        System.out.println("\n===== FINAL REPORT =====");

        System.out.println(
            "Minimum Transactions: " + bestPlan.size()
        );

        System.out.println(
            "Total Transfer Amount: Rs." + money(transferred)
        );

        System.out.println("Settlement plan generated successfully.");
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.println("================================");
        System.out.println(" SMART UPI SETTLEMENT ENGINE");
        System.out.println("================================");

        int n;

        while (true) {
            try {
                System.out.print("Enter number of users (2-8): ");

                n = Integer.parseInt(sc.nextLine().trim());

                if (n >= 2 && n <= 8) {
                    break;
                }
            } catch (NumberFormatException e) {
                // Retry invalid input
            }

            System.out.println("Enter a number between 2 and 8.");
        }

        for (int i = 0; i < n; i++) {

            System.out.println("\nUser " + (i + 1));

            System.out.print("Enter Name: ");
            String name = sc.nextLine().trim();

            String upiId;

            while (true) {

                System.out.print("Enter UPI ID: ");

                upiId = sc.nextLine()
                          .trim()
                          .toLowerCase(Locale.ROOT);

                if (!upiId.matches("[a-z0-9._-]+@[a-z0-9]+")) {
                    System.out.println("Invalid UPI ID format.");
                } else if (!upiIds.add(upiId)) {
                    System.out.println("Duplicate UPI ID.");
                } else {
                    break;
                }
            }

            System.out.print("Enter Amount Paid: ");

            long paid = readAmount(sc);

            users.add(new User(name, upiId, paid));
        }

        calculateBalance();
        generateSettlement();

        sc.close();
    }
}
