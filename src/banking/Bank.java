package banking;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class Bank {

    public static void main(String[] args) {

        BufferedReader sc = new BufferedReader(new InputStreamReader(System.in));

        while (true) {
            System.out.println("\n===============================");
            System.out.println(" Welcome to InBank ");
            System.out.println("===============================");
            System.out.println("1) Create Account");
            System.out.println("2) Login Account");
            System.out.println("3) Exit");

            try {
                System.out.print("Enter Choice: ");
                int ch = Integer.parseInt(sc.readLine());

                switch (ch) {

                    case 1 -> {
                        System.out.print("Enter Username: ");
                        String name = sc.readLine();
                        System.out.print("Enter Password: ");
                        int pass = Integer.parseInt(sc.readLine());

                        BankManagement.createAccount(name, pass);
                    }

                    case 2 -> {
                        System.out.print("Enter Username: ");
                        String name = sc.readLine();
                        System.out.print("Enter Password: ");
                        int pass = Integer.parseInt(sc.readLine());

                        BankManagement.loginAccount(name, pass);
                    }

                    case 3 -> {
                        System.out.println("Thank you for using InBank!");
                        System.exit(0);
                    }

                    default -> System.out.println("Invalid choice!");
                }

            } catch (Exception e) {
                System.out.println("Please enter valid input!");
            }
        }
    }
}