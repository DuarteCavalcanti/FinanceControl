package main_screens;

import java.awt.EventQueue;

import screens_components.ResetPasswordPanel;

public class ResetPasswordPage extends AuthPage {
    private static final long serialVersionUID = 1L;

    public static void main(String[] args) {
        // O Swing cria a janela na mesma fila que processa os cliques.
        EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                ResetPasswordPage window = new ResetPasswordPage();
                window.setLocationRelativeTo(null);
                window.setVisible(true);
            }
        });
    }

    public ResetPasswordPage() {
        this("");
    }

    public ResetPasswordPage(String email) {
        super("FinanceControl - Reset Password", new ResetPasswordPanel(email));
    }
}
