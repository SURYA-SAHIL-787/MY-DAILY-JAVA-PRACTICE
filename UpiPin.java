import java.util.Scanner;

public class UpiPin {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        String correctPin = "1234";

        System.out.print("Enter UPI PIN: ");
        String pin = sc.next();

        if (pin.equals(correctPin)) {
            System.out.println("PIN Verified Successfully");
        } else {
            System.out.println("Incorrect UPI PIN");
        }

        sc.close();
    }
}
