import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);
        AuthService auth = new AuthService();
        BankService bank = new BankService();

        int userId = -1;

        while (userId == -1) {
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.print("Choose: ");
            int choice = sc.nextInt();

            if (choice == 1) {
                auth.register();
            } else if (choice == 2) {
                userId = auth.login();
            }
        }

        System.out.print("Enter Your Account Number: ");
        int accNo = sc.nextInt();

        while (true) {
            System.out.println("""
                1. Deposit
                2. Withdraw
                3. Transfer
                4. Transaction History
                5. Exit
            """);

            System.out.print("Choose Option: ");
            int ch = sc.nextInt();

            switch (ch) {
                case 1 -> bank.deposit(accNo);
                case 2 -> bank.withdraw(accNo);
                case 3 -> {
                    System.out.print("Enter Receiver Account No: ");
                    int toAcc = sc.nextInt();
                    bank.transfer(accNo, toAcc);
                }
                case 4 -> bank.viewTransactions(accNo);
                case 5 -> System.exit(0);
                default -> System.out.println("❌ Invalid Option");
            }
        }
    }
}
