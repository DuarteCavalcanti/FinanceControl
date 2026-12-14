package main_screens;

import java.awt.EventQueue;

import screens_components.SignUpPasswordPanel;

public class SignUpPasswordPage extends AuthPage {
    private static final long serialVersionUID = 1L;

    public static void main(String[] args) {
        // O Swing cria a janela na mesma fila que processa os cliques.
        EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                SignUpPasswordPage window = new SignUpPasswordPage();
                window.setLocationRelativeTo(null);
                window.setVisible(true);
            }
        });
    }

    public SignUpPasswordPage() {
        this("");
    }

    public SignUpPasswordPage(String email) {
        super("FinanceControl - Sign Up", new SignUpPasswordPanel(email));
    }
}
