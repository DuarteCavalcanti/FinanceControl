package app;

import java.awt.EventQueue;
import java.util.Scanner;
import main_screens.StartPage;
import service.LoginService;

public class LoginConsole {

    public static void main(String[] args) {
        Scanner reader = new Scanner(System.in);
        LoginService loginService = new LoginService();
        boolean running = true;

        while (running) {
            System.out.println();
            System.out.println("1 - Create account");
            System.out.println("2 - Log in");
            System.out.println("0 - Exit");
            System.out.print("Choose an option: ");

            if (!reader.hasNextLine()) {
                break;
            }

            String option = reader.nextLine();

            if (option.equals("1")) {
                System.out.print("Username: ");
                String username = reader.nextLine();

                System.out.print("Password: ");
                String password = reader.nextLine();

                System.out.print("Confirm password: ");
                String confirmPassword = reader.nextLine();

                String message = loginService.register(
                    username, password, confirmPassword
                );

                if (message.length() == 0) {
                    System.out.println("Account created successfully. Log in to continue.");
                } else {
                    System.out.println(message);
                }
            } else if (option.equals("2")) {
                System.out.print("Username: ");
                String username = reader.nextLine();

                System.out.print("Password: ");
                String password = reader.nextLine();

                String message = loginService.login(username, password);

                if (message.length() > 0) {
                    System.out.println(message);
                } else {
                    System.out.println("Logged in as " + loginService.getCurrentUser().getUsername());

                    EventQueue.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            StartPage frame = new StartPage(loginService);
                            frame.setLocationRelativeTo(null);
                            frame.setVisible(true);
                        }
                    });

                    running = false;
                }
            } else if (option.equals("0")) {
                running = false;
            } else {
                System.out.println("Invalid option.");
            }
        }

        reader.close();
    }
}

