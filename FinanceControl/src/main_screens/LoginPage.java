package main_screens;

import java.awt.EventQueue;

import screens_components.LoginPanel;

public class LoginPage extends AuthPage {
    private static final long serialVersionUID = 1L;

    public static void main(String[] args) {
        // O Swing cria a janela na mesma fila que processa os cliques.
        EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                LoginPage window = new LoginPage();
                window.setLocationRelativeTo(null);
                window.setVisible(true);
            }
        });
    }

    public LoginPage() {
        this("");
    }

    public LoginPage(String email) {
        super("FinanceControl - Sign In", new LoginPanel(email));
    }
}
